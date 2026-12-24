"use strict";

const { test } = require("node:test");
const assert = require("node:assert/strict");
const crypto = require("node:crypto");
const {
  verifyStandardWebhookSignature,
  isAllowedDodoApiBaseUrl,
  computeEntitlementUpdate,
} = require("./webhookCore");

function signWebhook(secret, msgId, timestamp, body) {
  const key = Buffer.from(secret.slice(6), "base64");
  const sig = crypto
    .createHmac("sha256", key)
    .update(`${msgId}.${timestamp}.${body}`, "utf8")
    .digest("base64");
  return `v1,${sig}`;
}

test("verifyStandardWebhookSignature accepts valid Svix signature and rejects tampered or stale payloads", () => {
  const secret = "whsec_" + crypto.randomBytes(24).toString("base64");
  const nowSec = 1766150000;
  const body = JSON.stringify({ type: "payment.succeeded", data: { payment_id: "pay_123" } });
  const msgId = "msg_test_001";
  const validSig = signWebhook(secret, msgId, String(nowSec), body);

  assert.equal(
    verifyStandardWebhookSignature({
      rawBody: Buffer.from(body, "utf8"),
      headers: {
        "webhook-id": msgId,
        "webhook-timestamp": String(nowSec),
        "webhook-signature": `v1,badhash ${validSig}`,
      },
      secret,
      nowSeconds: nowSec + 30,
    }).valid,
    true
  );

  // Tampered body must fail
  assert.equal(
    verifyStandardWebhookSignature({
      rawBody: Buffer.from(body.replace("pay_123", "pay_999"), "utf8"),
      headers: {
        "webhook-id": msgId,
        "webhook-timestamp": String(nowSec),
        "webhook-signature": validSig,
      },
      secret,
      nowSeconds: nowSec,
    }).valid,
    false
  );

  // Replay older than 5 minutes must fail
  assert.equal(
    verifyStandardWebhookSignature({
      rawBody: Buffer.from(body, "utf8"),
      headers: {
        "webhook-id": msgId,
        "webhook-timestamp": String(nowSec - 360),
        "webhook-signature": signWebhook(secret, msgId, String(nowSec - 360), body),
      },
      secret,
      nowSeconds: nowSec,
    }).valid,
    false
  );
});

test("computeEntitlementUpdate grants, renews, pauses, and revokes strictly per verified event", () => {
  const now = 1766150000000;
  const day = 86400000;

  // 1. 5-Day Trial grant
  const trialRes = computeEntitlementUpdate({
    eventType: "payment.succeeded",
    data: {
      payment_id: "pay_trl_1",
      metadata: { firebase_uid: "u1", tier: "trial_297", cycle: "3m" },
    },
    existingUserData: {},
    nowMillis: now,
  });
  assert.equal(trialRes.action, "grant");
  assert.equal(trialRes.fields.activeTierId, "trial_297");
  assert.equal(trialRes.fields.periodEndMillis, now + 5 * day);
  assert.equal(trialRes.fields.renewalTierId, "pro_bundle");
  assert.equal(trialRes.fields.renewalAmountInr, 407);
  assert.equal(trialRes.fields.mandateActive, true);

  // 2. Fallback product ID mapping from Admin's app_config/global
  const fallbackRes = computeEntitlementUpdate({
    eventType: "payment.succeeded",
    data: {
      payment_id: "pay_usd_1",
      product_id: "pdt_usd_pro_99",
      metadata: { firebase_uid: "u1", cycle: "1y" },
    },
    globalConfig: {
      merchantUpiId: "starter:pdt_in_str",
      dodoUsdPaymentId: "pro:pdt_usd_pro_99",
    },
    existingUserData: {},
    nowMillis: now,
  });
  assert.equal(fallbackRes.action, "grant");
  assert.equal(fallbackRes.fields.activeTierId, "pro_bundle");
  assert.equal(fallbackRes.fields.billingCycleId, "1y");
  assert.equal(fallbackRes.fields.periodEndMillis, now + 365 * day);

  // 3. Renewal extends from existing future periodEndMillis
  const renewRes = computeEntitlementUpdate({
    eventType: "subscription.renewed",
    data: {
      subscription_id: "sub_std_1",
      metadata: { firebase_uid: "u1", plan: "standard_3m" },
    },
    existingUserData: { periodEndMillis: now + 10 * day },
    nowMillis: now,
  });
  assert.equal(renewRes.action, "grant");
  assert.equal(renewRes.fields.periodEndMillis, now + 100 * day);

  // 4. Cancellation pauses mandate without stripping remaining paid days
  const cancelRes = computeEntitlementUpdate({
    eventType: "subscription.cancelled",
    data: { subscription_id: "sub_std_1" },
    existingUserData: { periodEndMillis: now + 10 * day },
    nowMillis: now,
  });
  assert.equal(cancelRes.action, "pause_mandate");
  assert.deepEqual(cancelRes.fields, { mandateActive: false });

  // 5. Expiry drops cleanly to free
  const expireRes = computeEntitlementUpdate({
    eventType: "subscription.expired",
    data: { subscription_id: "sub_std_1" },
    existingUserData: {},
    nowMillis: now,
  });
  assert.equal(expireRes.action, "revoke");
  assert.equal(expireRes.fields.activeTierId, "free");
  assert.equal(expireRes.fields.periodEndMillis, 0);

  // 6. Failed payment does not grant Pro
  const failRes = computeEntitlementUpdate({
    eventType: "payment.failed",
    data: { payment_id: "pay_fail_1" },
    existingUserData: {},
    nowMillis: now,
  });
  assert.equal(failRes.action, "record_only");
  assert.equal(failRes.fields, null);
});

test("isAllowedDodoApiBaseUrl strictly permits only official Dodo HTTPS hosts", () => {
  assert.equal(isAllowedDodoApiBaseUrl("https://live.dodopayments.com"), true);
  assert.equal(isAllowedDodoApiBaseUrl("https://test.dodopayments.com"), true);
  assert.equal(isAllowedDodoApiBaseUrl("http://live.dodopayments.com"), false);
  assert.equal(isAllowedDodoApiBaseUrl("https://evil.example.com"), false);
});

test("computeEntitlementUpdate resolves per-cycle customer IDs and Print Operator multi-device plans from extraFlagsJson", () => {
  const now = 1766150000000;
  const day = 86400000;
  const globalConfig = {
    merchantUpiId: "starter:pdt_str_legacy",
    dodoUsdPaymentId: "",
    extraFlagsJson: JSON.stringify({
      dInrC: "starter_1m:pdt_str_1m;standard_1y:pdt_std_1y;pro_1m:pdt_pro_1m",
      dUsdC: "pro_3m:pdt_usd_pro_3m",
      opDodo: "op1:pdt_op_1;op3_3m:pdt_op_3_3m;op5_1y:pdt_op_5_1y",
    }),
  };

  // Exact customer 1m cycle resolves over legacy tier fallback
  const str1m = computeEntitlementUpdate({
    eventType: "payment.succeeded",
    data: {
      payment_id: "pay_str_1m",
      product_id: "pdt_str_1m",
      metadata: { firebase_uid: "u1" },
    },
    globalConfig,
    nowMillis: now,
  });
  assert.equal(str1m.action, "grant");
  assert.equal(str1m.fields.activeTierId, "starter");
  assert.equal(str1m.fields.billingCycleId, "1m");
  assert.equal(str1m.fields.periodEndMillis, now + 30 * day);

  // Exact USD 3m cycle
  const usdPro3m = computeEntitlementUpdate({
    eventType: "subscription.active",
    data: {
      subscription_id: "sub_usd_3m",
      product_id: "pdt_usd_pro_3m",
      metadata: { firebase_uid: "u2" },
    },
    globalConfig,
    nowMillis: now,
  });
  assert.equal(usdPro3m.action, "grant");
  assert.equal(usdPro3m.fields.activeTierId, "pro_bundle");
  assert.equal(usdPro3m.fields.billingCycleId, "3m");
  assert.equal(usdPro3m.fields.periodEndMillis, now + 90 * day);

  // Operator 3-device quarterly plan via product ID
  const op3 = computeEntitlementUpdate({
    eventType: "payment.succeeded",
    data: {
      payment_id: "pay_op3",
      product_id: "pdt_op_3_3m",
      metadata: { firebase_uid: "op_uid" },
    },
    globalConfig,
    nowMillis: now,
  });
  assert.equal(op3.action, "grant_operator");
  assert.equal(op3.fields, null);
  assert.equal(op3.operatorFields.roleId, "print_operator");
  assert.equal(op3.operatorFields.deviceSeats, 3);
  assert.equal(op3.operatorFields.billingCycleId, "3m");
  assert.equal(op3.operatorFields.periodEndMillis, now + 90 * day);

  // Operator 5-device yearly plan via metadata
  const op5Meta = computeEntitlementUpdate({
    eventType: "subscription.active",
    data: {
      subscription_id: "sub_op5",
      metadata: { firebase_uid: "op_uid2", role: "print_operator", device_seats: "5", cycle: "1y" },
    },
    globalConfig,
    nowMillis: now,
  });
  assert.equal(op5Meta.action, "grant_operator");
  assert.equal(op5Meta.operatorFields.deviceSeats, 5);
  assert.equal(op5Meta.operatorFields.billingCycleId, "1y");
  assert.equal(op5Meta.operatorFields.periodEndMillis, now + 365 * day);
});

