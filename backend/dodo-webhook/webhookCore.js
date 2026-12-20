"use strict";

const crypto = require("node:crypto");

const ALLOWED_TIERS = new Set(["trial_297", "starter", "standard", "pro_bundle"]);
const ALLOWED_CYCLES = new Set(["1m", "3m", "1y"]);
const DAY_MS = 24 * 60 * 60 * 1000;

const DEFAULT_RENEWAL_AMOUNT_INR = {
  trial_297: 407,
  starter: 269,
  standard: 328,
  pro_bundle: 407,
};

function sanitizeFirestoreDocId(raw, fallback = "evt_unknown") {
  const cleaned = String(raw || "")
    .trim()
    .replace(/[^a-zA-Z0-9_-]/g, "_")
    .slice(0, 120);
  return cleaned.length > 0 ? cleaned : fallback;
}

function getHeader(headers, name) {
  if (!headers) return "";
  const lower = name.toLowerCase();
  for (const [k, v] of Object.entries(headers)) {
    if (k.toLowerCase() === lower) {
      return Array.isArray(v) ? String(v[0] || "") : String(v || "");
    }
  }
  return "";
}

/**
 * Verifies Standard Webhooks (Svix) signature used by Dodo Payments.
 * Headers: webhook-id, webhook-timestamp, webhook-signature (space-separated "v1,<base64>").
 */
function verifyStandardWebhookSignature({
  rawBody,
  headers,
  secret,
  nowSeconds = Math.floor(Date.now() / 1000),
  maxSkewSeconds = 300,
}) {
  if (!secret || typeof secret !== "string") {
    return { valid: false, reason: "missing_secret" };
  }
  const msgId = getHeader(headers, "webhook-id").trim();
  const msgTimestamp = getHeader(headers, "webhook-timestamp").trim();
  const msgSignature = getHeader(headers, "webhook-signature").trim();

  if (!msgId || !msgTimestamp || !msgSignature) {
    return { valid: false, reason: "missing_headers" };
  }

  const tsNum = Number(msgTimestamp);
  if (!Number.isFinite(tsNum) || Math.floor(tsNum) !== tsNum) {
    return { valid: false, reason: "invalid_timestamp" };
  }
  if (Math.abs(nowSeconds - tsNum) > maxSkewSeconds) {
    return { valid: false, reason: "timestamp_out_of_range" };
  }

  const keyRaw = secret.startsWith("whsec_") ? secret.slice(6) : secret;
  const keyBytes = Buffer.from(keyRaw, "base64");
  if (keyBytes.length === 0) {
    return { valid: false, reason: "invalid_secret" };
  }

  const bodyText = Buffer.isBuffer(rawBody) ? rawBody.toString("utf8") : String(rawBody || "");
  const signedContent = `${msgId}.${msgTimestamp}.${bodyText}`;
  const expected = crypto.createHmac("sha256", keyBytes).update(signedContent, "utf8").digest();

  const candidates = msgSignature
    .split(/\s+/)
    .map((part) => part.trim())
    .filter((part) => part.startsWith("v1,"));

  for (const part of candidates) {
    const providedB64 = part.slice(3);
    const provided = Buffer.from(providedB64, "base64");
    if (provided.length === expected.length && crypto.timingSafeEqual(provided, expected)) {
      return { valid: true, eventId: msgId };
    }
  }

  return { valid: false, reason: "signature_mismatch" };
}

function resolveDodoApiBaseUrl(envName) {
  const normalized = String(envName || "live").trim().toLowerCase();
  if (normalized === "test" || normalized === "sandbox") {
    return "https://test.dodopayments.com";
  }
  return "https://live.dodopayments.com";
}

function isAllowedDodoApiBaseUrl(urlStr) {
  try {
    const parsed = new URL(urlStr);
    return (
      parsed.protocol === "https:" &&
      (parsed.hostname === "live.dodopayments.com" || parsed.hostname === "test.dodopayments.com")
    );
  } catch {
    return false;
  }
}

function parseProductMapFromConfigString(raw) {
  const map = new Map();
  if (!raw || typeof raw !== "string") return map;
  const entries = raw.split(/[;,]/).map((s) => s.trim()).filter(Boolean);
  for (const entry of entries) {
    const sepIdx = entry.search(/[:=]/);
    if (sepIdx <= 0) continue;
    const key = entry.slice(0, sepIdx).trim().toLowerCase();
    const productId = entry.slice(sepIdx + 1).trim();
    if (!productId) continue;
    let tier = null;
    if (key === "trial" || key === "trial_297") tier = "trial_297";
    else if (key === "starter") tier = "starter";
    else if (key === "standard") tier = "standard";
    else if (key === "pro" || key === "pro_bundle" || key === "ultimate") tier = "pro_bundle";
    if (tier) {
      map.set(productId, tier);
    }
  }
  return map;
}

function resolveTierAndCycle(metadata, productId, globalConfig) {
  const meta = metadata && typeof metadata === "object" ? metadata : {};
  let tier = String(meta.tier || meta.metadata_tier || "").trim().toLowerCase();
  let cycle = String(meta.cycle || meta.metadata_cycle || "").trim().toLowerCase();

  const planCombo = String(meta.plan || meta.metadata_plan || "").trim().toLowerCase();
  if ((!ALLOWED_TIERS.has(tier) || !ALLOWED_CYCLES.has(cycle)) && planCombo.includes("_")) {
    const lastUnderscore = planCombo.lastIndexOf("_");
    const comboTier = planCombo.slice(0, lastUnderscore);
    const comboCycle = planCombo.slice(lastUnderscore + 1);
    if (!ALLOWED_TIERS.has(tier) && ALLOWED_TIERS.has(comboTier)) tier = comboTier;
    if (!ALLOWED_CYCLES.has(cycle) && ALLOWED_CYCLES.has(comboCycle)) cycle = comboCycle;
  }

  if (!ALLOWED_TIERS.has(tier) && productId && globalConfig) {
    const inrMap = parseProductMapFromConfigString(globalConfig.merchantUpiId);
    const usdMap = parseProductMapFromConfigString(globalConfig.dodoUsdPaymentId);
    tier = inrMap.get(productId) || usdMap.get(productId) || "";
  }

  if (!ALLOWED_TIERS.has(tier)) return null;
  if (!ALLOWED_CYCLES.has(cycle)) {
    cycle = tier === "trial_297" ? "3m" : "3m";
  }
  if (tier === "trial_297") {
    cycle = "3m";
  }
  return { tier, cycle };
}

function cycleDurationDays(tier, cycle) {
  if (tier === "trial_297") return 5;
  if (cycle === "1m") return 30;
  if (cycle === "1y") return 365;
  return 90;
}

function computeEntitlementUpdate({
  eventType,
  data,
  existingUserData,
  globalConfig,
  nowMillis = Date.now(),
}) {
  const payload = data && typeof data === "object" ? data : {};
  const metadata = payload.metadata && typeof payload.metadata === "object" ? payload.metadata : {};
  const productId = String(
    payload.product_id ||
      (Array.isArray(payload.product_cart) && payload.product_cart[0]
        ? payload.product_cart[0].product_id
        : "") ||
      ""
  ).trim();
  const referenceId = String(
    payload.payment_id || payload.subscription_id || payload.id || ""
  ).trim().slice(0, 80);

  const normalizedType = String(eventType || "").trim().toLowerCase();
  const existingPeriodEnd = Number(existingUserData?.periodEndMillis || 0);

  if (
    normalizedType === "payment.succeeded" ||
    normalizedType === "subscription.active" ||
    normalizedType === "subscription.renewed"
  ) {
    const resolved = resolveTierAndCycle(metadata, productId, globalConfig);
    if (!resolved) {
      return { action: "ignore", reason: "unrecognized_tier_or_product" };
    }
    const { tier, cycle } = resolved;
    const durationDays = cycleDurationDays(tier, cycle);
    const nextBillingTs = payload.next_billing_date ? Date.parse(payload.next_billing_date) : NaN;
    const baseStart =
      normalizedType === "subscription.renewed" && existingPeriodEnd > nowMillis
        ? existingPeriodEnd
        : nowMillis;
    const computedEnd =
      Number.isFinite(nextBillingTs) && nextBillingTs > nowMillis
        ? nextBillingTs
        : baseStart + durationDays * DAY_MS;

    const renewalTier = tier === "trial_297" ? "pro_bundle" : tier;
    const renewalAmountInr = Math.max(
      0,
      Math.min(50000, DEFAULT_RENEWAL_AMOUNT_INR[tier] || 0)
    );

    return {
      action: "grant",
      fields: {
        activeTierId: tier,
        billingCycleId: cycle,
        periodEndMillis: Math.round(computedEnd),
        renewalTierId: renewalTier,
        renewalAmountInr,
        mandateActive: normalizedType !== "payment.succeeded" || tier === "trial_297" || Boolean(payload.subscription_id),
        mandateReference: referenceId,
      },
      summary: {
        tier,
        cycle,
        periodEndMillis: Math.round(computedEnd),
        referenceId,
        status: "succeeded",
      },
    };
  }

  if (
    normalizedType === "subscription.cancelled" ||
    normalizedType === "subscription.on_hold"
  ) {
    return {
      action: "pause_mandate",
      fields: {
        mandateActive: false,
      },
      summary: {
        referenceId,
        status: normalizedType,
      },
    };
  }

  if (normalizedType === "subscription.expired") {
    return {
      action: "revoke",
      fields: {
        activeTierId: "free",
        periodEndMillis: 0,
        renewalTierId: "free",
        renewalAmountInr: 0,
        mandateActive: false,
        mandateReference: "",
      },
      summary: {
        referenceId,
        status: "expired",
      },
    };
  }

  if (normalizedType === "payment.failed") {
    return {
      action: "record_only",
      fields: null,
      summary: {
        referenceId,
        status: "failed",
      },
    };
  }

  return { action: "ignore", reason: "unhandled_event_type" };
}

module.exports = {
  ALLOWED_TIERS,
  ALLOWED_CYCLES,
  sanitizeFirestoreDocId,
  verifyStandardWebhookSignature,
  resolveDodoApiBaseUrl,
  isAllowedDodoApiBaseUrl,
  parseProductMapFromConfigString,
  resolveTierAndCycle,
  computeEntitlementUpdate,
};
