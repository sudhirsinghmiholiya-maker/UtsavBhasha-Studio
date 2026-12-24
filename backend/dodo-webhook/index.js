"use strict";

const { onRequest } = require("firebase-functions/v2/https");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const {
  sanitizeFirestoreDocId,
  verifyStandardWebhookSignature,
  resolveDodoApiBaseUrl,
  isAllowedDodoApiBaseUrl,
  computeEntitlementUpdate,
} = require("./webhookCore");

admin.initializeApp();

const DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-utsavbha-c28677bb-c9f3-4a64-9195-bfec90c149a4";

function getDb() {
  return getFirestore(admin.app(), DATABASE_ID);
}

async function resolveFirebaseUidForEvent(data, db) {
  const meta = data?.metadata && typeof data.metadata === "object" ? data.metadata : {};
  const metaUid = String(meta.firebase_uid || meta.metadata_firebase_uid || "").trim();
  if (/^[a-zA-Z0-9_-]{6,128}$/.test(metaUid)) {
    return metaUid;
  }
  const email = String(data?.customer?.email || "").trim().toLowerCase();
  if (email && email.includes("@")) {
    const snap = await db.collection("users").where("email", "==", email).limit(1).get();
    if (!snap.empty) {
      return snap.docs[0].id;
    }
  }
  return null;
}

async function applyVerifiedEntitlement({ eventId, eventType, data, db }) {
  const uid = await resolveFirebaseUidForEvent(data, db);
  if (!uid) {
    logger.warn("Dodo event skipped: unable to resolve Firebase UID", { eventId, eventType });
    return { applied: false, reason: "uid_not_found" };
  }

  const safeEventId = sanitizeFirestoreDocId(eventId, `evt_${Date.now()}`);
  const userRef = db.collection("users").doc(uid);
  const receiptRef = userRef.collection("verifiedPayments").doc(safeEventId);
  const configRef = db.collection("app_config").doc("global");

  const configSnap = await configRef.get();
  const globalConfig = configSnap.exists ? configSnap.data() : {};

  return db.runTransaction(async (tx) => {
    const existingReceipt = await tx.get(receiptRef);
    if (existingReceipt.exists) {
      return { applied: false, reason: "duplicate_event", uid };
    }

    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) {
      logger.warn("User document missing for verified payment", { uid, eventId });
      return { applied: false, reason: "user_doc_missing", uid };
    }

    const decision = computeEntitlementUpdate({
      eventType,
      data,
      existingUserData: userSnap.data() || {},
      globalConfig,
    });

    if (decision.action === "ignore") {
      return { applied: false, reason: decision.reason, uid };
    }

    if (decision.fields) {
      tx.update(userRef, {
        ...decision.fields,
        updatedAt: FieldValue.serverTimestamp(),
      });
    }

    if (decision.action === "grant_operator" && decision.operatorFields) {
      const opEntitlementRef = userRef.collection("operatorEntitlement").doc("active");
      tx.set(opEntitlementRef, {
        ...decision.operatorFields,
        updatedAt: FieldValue.serverTimestamp(),
      }, { merge: true });
    }

    tx.set(receiptRef, {
      eventId: safeEventId,
      eventType: String(eventType || "").slice(0, 60),
      paymentId: String(data?.payment_id || data?.subscription_id || data?.id || "").slice(0, 80),
      action: decision.action,
      status: String(decision.summary?.status || "unknown").slice(0, 40),
      tierId: String(decision.summary?.tier || "").slice(0, 30),
      cycleId: String(decision.summary?.cycle || "").slice(0, 10),
      deviceSeats: Number(decision.summary?.deviceSeats || 0),
      periodEndMillis: Number(decision.summary?.periodEndMillis || 0),
      verifiedAt: FieldValue.serverTimestamp(),
    });

    return { applied: true, action: decision.action, uid, summary: decision.summary };
  });
}

/**
 * 1. Public Dodo Payments Webhook receiver (strictly authenticated via Svix HMAC-SHA256).
 * Configure this HTTPS URL in Dodo Dashboard -> Developer -> Webhooks.
 */
exports.dodoWebhook = onRequest(
  {
    region: "asia-south1",
    maxInstances: 10,
    secrets: ["DODO_WEBHOOK_SECRET"],
  },
  async (req, res) => {
    if (req.method !== "POST") {
      res.status(405).json({ error: "Method Not Allowed" });
      return;
    }

    const webhookSecret = process.env.DODO_WEBHOOK_SECRET || "";
    const verification = verifyStandardWebhookSignature({
      rawBody: req.rawBody,
      headers: req.headers,
      secret: webhookSecret,
    });

    if (!verification.valid) {
      logger.warn("Rejected invalid Dodo webhook signature", { reason: verification.reason });
      res.status(401).json({ error: "Invalid webhook signature" });
      return;
    }

    let event;
    try {
      event = req.body && typeof req.body === "object"
        ? req.body
        : JSON.parse(req.rawBody.toString("utf8"));
    } catch {
      res.status(400).json({ error: "Invalid JSON body" });
      return;
    }

    try {
      const result = await applyVerifiedEntitlement({
        eventId: verification.eventId,
        eventType: event?.type,
        data: event?.data,
        db: getDb(),
      });
      res.status(200).json({ received: true, ...result });
    } catch (err) {
      logger.error("Dodo webhook processing failed", { error: err?.message });
      res.status(500).json({ error: "Webhook processing failed" });
    }
  }
);

/**
 * 2. Authenticated instant verification endpoint called by the Android app after browser return.
 * Requires Firebase Auth ID token and fetches payment status directly from Dodo API.
 */
exports.verifyDodoPayment = onRequest(
  {
    region: "asia-south1",
    maxInstances: 10,
    secrets: ["DODO_API_KEY"],
  },
  async (req, res) => {
    if (req.method !== "POST") {
      res.status(405).json({ error: "Method Not Allowed" });
      return;
    }

    const authHeader = String(req.headers.authorization || "");
    if (!authHeader.startsWith("Bearer ")) {
      res.status(401).json({ error: "Missing Firebase ID token" });
      return;
    }

    let decoded;
    try {
      decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    } catch {
      res.status(401).json({ error: "Invalid Firebase ID token" });
      return;
    }

    const paymentId = String(req.body?.paymentId || "").trim();
    const subscriptionId = String(req.body?.subscriptionId || "").trim();
    const targetId = paymentId || subscriptionId;
    const isSubscription = Boolean(!paymentId && subscriptionId);

    if (!/^[a-zA-Z0-9_-]{4,80}$/.test(targetId)) {
      res.status(400).json({ error: "Invalid payment or subscription ID" });
      return;
    }

    const apiKey = process.env.DODO_API_KEY || "";
    const baseUrl = resolveDodoApiBaseUrl(process.env.DODO_ENV || "live");
    if (!apiKey || !isAllowedDodoApiBaseUrl(baseUrl)) {
      res.status(500).json({ error: "Server payment verification is not configured" });
      return;
    }

    const endpoint = isSubscription
      ? `${baseUrl}/subscriptions/${encodeURIComponent(targetId)}`
      : `${baseUrl}/payments/${encodeURIComponent(targetId)}`;

    try {
      const apiRes = await fetch(endpoint, {
        method: "GET",
        headers: {
          Authorization: `Bearer ${apiKey}`,
          Accept: "application/json",
        },
      });
      if (!apiRes.ok) {
        res.status(404).json({ verified: false, error: "Payment not found at Dodo Payments" });
        return;
      }

      const dodoData = await apiRes.json();
      const status = String(dodoData?.status || "").trim().toLowerCase();
      if (status !== "succeeded" && status !== "active") {
        res.status(200).json({ verified: false, status });
        return;
      }

      const metaUid = String(
        dodoData?.metadata?.firebase_uid || dodoData?.metadata?.metadata_firebase_uid || ""
      ).trim();
      const customerEmail = String(dodoData?.customer?.email || "").trim().toLowerCase();
      const tokenEmail = String(decoded.email || "").trim().toLowerCase();

      const uidMatches = metaUid && metaUid === decoded.uid;
      const emailMatches = !metaUid && decoded.email_verified && tokenEmail && customerEmail === tokenEmail;
      if (!uidMatches && !emailMatches) {
        res.status(403).json({ verified: false, error: "Payment belongs to a different account" });
        return;
      }

      const result = await applyVerifiedEntitlement({
        eventId: `verify_${targetId}`,
        eventType: isSubscription ? "subscription.active" : "payment.succeeded",
        data: {
          ...dodoData,
          metadata: {
            ...(dodoData?.metadata || {}),
            firebase_uid: decoded.uid,
          },
        },
        db: getDb(),
      });

      res.status(200).json({ verified: true, ...result });
    } catch (err) {
      logger.error("verifyDodoPayment failed", { error: err?.message });
      res.status(500).json({ error: "Verification failed" });
    }
  }
);
