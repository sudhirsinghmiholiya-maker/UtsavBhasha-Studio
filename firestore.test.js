const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_sudhir";
const ADMIN_EMAIL = "sudhirsinghmiholiya@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserAccountPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Sudhir Singh",
    email: ADMIN_EMAIL,
    phoneNumber: "+91 9876543210",
    shopName: "Utsav Sweets",
    address: "Jaipur, Rajasthan",
    preferredLanguage: "hi",
    activeTierId: "trial_297",
    billingCycleId: "3m",
    periodEndMillis: Date.now() + 5 * 86400000,
    renewalTierId: "pro_bundle",
    renewalAmountInr: 399,
    mandateActive: true,
    mandateReference: "UB-UPI-TRIAL-12345",
    createdAt: now,
    updatedAt: now,
  };
}

function validFreeUserAccountPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Sudhir Singh",
    email: "alice@example.com",
    phoneNumber: "+91 9876543210",
    shopName: "Utsav Sweets",
    address: "Jaipur, Rajasthan",
    preferredLanguage: "hi",
    activeTierId: "free",
    billingCycleId: "3m",
    periodEndMillis: 0,
    renewalTierId: "free",
    renewalAmountInr: 0,
    mandateActive: false,
    mandateReference: "",
    createdAt: now,
    updatedAt: now,
  };
}

function validBrandProfilePayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    brandName: "Utsav Sweets",
    phone: "+91 9876543210",
    addressOrTagline: "MG Road, Jaipur",
    primaryColorArgb: 0xff8e1c1a,
    secondaryColorArgb: 0xfffbbf24,
    preferredFontStyleId: "classic",
    logoPlaceholderIconId: "diya",
    usePlaceholderLogo: true,
    businessTypeId: "sweets",
    createdAt: now,
    updatedAt: now,
  };
}

function validDraftPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    savedTitle: "Diwali Special Offer",
    templateId: "diwali",
    categoryId: "festivals",
    languageCode: "hi",
    badge: "शुभ दीपावली",
    title: "दीपावली महा बचत ऑफर",
    message: "सभी मिठाइयों पर विशेष छूट।",
    ownerOrShopName: "Utsav Sweets",
    phone: "+91 9876543210",
    addressOrTagline: "Jaipur",
    themeId: "kumkum_gold",
    fontStyleId: "classic",
    backdropStyleId: "mandala_frame",
    aspectRatioId: "square",
    offerStamp: "20% छूट",
    ctaBannerText: "आज ही ऑर्डर करें",
    brandKitApplied: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validGlobalConfigPayload() {
  const now = new Date(Date.now() - 2000);
  return {
    bannerAdsEnabled: true,
    aiGeneratorEnabled: true,
    freeTrialEnabled: true,
    maintenanceBannerEnabled: true,
    announcementBannerText: "Diwali Mega Update: 83 Templates Ready!",
    merchantUpiId: "sudhir@upi",
    updatedByEmail: ADMIN_EMAIL,
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserAccountPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("brandProfiles").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("savedDrafts").get()
  );
  await assertFails(unauthDb.collection("app_config").doc("global").get());
  await assertFails(
    unauthDb.collection("app_config").doc("global").set(validGlobalConfigPayload())
  );
});

test("Owner starts on Free and can only update profile fields; entitlement spoofing & verifiedPayments writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Regular user CANNOT self-assign paid tier on account creation
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validUserAccountPayload(ALICE_UID))
  );

  // Regular user CAN create initial Free account
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validFreeUserAccountPayload(ALICE_UID))
  );

  // Partial profile update preserving userId and createdAt
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        phoneNumber: "+91 9454174724",
        shopName: "Maharaja Sweets",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Regular user CANNOT spoof a paid subscription upgrade
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        activeTierId: "pro_bundle",
        periodEndMillis: Date.now() + 365 * 86400000,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Regular user CANNOT write fake verifiedPayments record
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("verifiedPayments")
      .doc("fake_pay_1")
      .set({ eventId: "fake_pay_1", status: "succeeded" })
  );

  // Server Admin SDK can write verifiedPayments; owner can read own receipt
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("verifiedPayments")
      .doc("evt_real_1")
      .set({ eventId: "evt_real_1", paymentId: "pay_real_1", status: "succeeded" });
  });
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("verifiedPayments").doc("evt_real_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("verifiedPayments").doc("evt_real_1").get()
  );

  // Shadow update with ghost field fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        isAdmin: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Future timestamp spoofing fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        phoneNumber: "+91 9000000000",
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Cross-user PII read and write blocked; unfiltered list blocked for non-admin
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      shopName: "Hijacked Shop",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can list/create/update/delete brandProfiles and savedDrafts; cross-user and invalid IDs fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("brandProfiles")
      .doc("shop_1")
      .set(validBrandProfilePayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("brandProfiles")
      .get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedDrafts")
      .doc("draft_1")
      .set(validDraftPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedDrafts")
      .get()
  );

  // Reject @DocumentId 'id' leakage inside written payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("brandProfiles")
      .doc("shop_2")
      .set({
        id: "shop_2",
        ...validBrandProfilePayload(ALICE_UID),
      })
  );

  // Cross-user subcollection isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("brandProfiles").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedDrafts")
      .doc("draft_1")
      .delete()
  );
});

test("Admin Panel rules: only verified Admin Gmail can write app_config/global and list users", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set(validUserAccountPayload(ALICE_UID));
  });

  // 1. Spoofed / unverified admin email MUST fail
  const unverifiedAdminDb = testEnv.authenticatedContext("spoof_admin", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(unverifiedAdminDb.collection("users").get());
  await assertFails(unverifiedAdminDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unverifiedAdminDb.collection("app_config").doc("global").set(validGlobalConfigPayload())
  );

  // 2. Different verified Gmail MUST fail admin write & user listing
  const otherUserDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "otheruser@gmail.com",
    email_verified: true,
  }).firestore();
  await assertFails(otherUserDb.collection("users").get());
  await assertFails(
    otherUserDb.collection("app_config").doc("global").set(validGlobalConfigPayload())
  );

  // 3. Verified Admin Gmail CAN create/update app_config/global and list users
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("app_config").doc("global").set(validGlobalConfigPayload())
  );
  await assertSucceeds(
    adminDb.collection("app_config").doc("global").update({
      bannerAdsEnabled: false,
      announcementBannerText: "Ads Paused by Admin",
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(adminDb.collection("users").get());

  // 4. Signed-in regular user CAN get app_config/global, CANNOT list app_config, CANNOT delete or update
  await assertSucceeds(otherUserDb.collection("app_config").doc("global").get());
  await assertFails(otherUserDb.collection("app_config").get());
  await assertFails(
    otherUserDb.collection("app_config").doc("global").update({
      bannerAdsEnabled: false,
      updatedByEmail: "otheruser@gmail.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 5. Reject oversized string or ghost field even for admin
  await assertFails(
    adminDb.collection("app_config").doc("global").update({
      ghostFlag: true,
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    adminDb.collection("app_config").doc("global").update({
      announcementBannerText: "X".repeat(300),
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 6. Dual-market mode & future-proof flag fields work once-and-for-all for Admin
  for (const mode of ["auto", "inr_only", "usd_only"]) {
    await assertSucceeds(
      adminDb.collection("app_config").doc("global").update({
        marketMode: mode,
        merchantUpiId: "trial:pdt_in_1;starter:pdt_in_2;".padEnd(300, "x"),
        dodoUsdPaymentId: "trial:pdt_us_1;starter:pdt_us_2;".padEnd(300, "y"),
        planPricingJson: "hide=usd:starter;inr:std:1y=999",
        extraFlagsJson: '{"futurePromoEnabled":true}',
        updatedByEmail: ADMIN_EMAIL,
        updatedAt: new Date(Date.now() - 1000),
      })
    );
  }

  // Reject invalid marketMode & oversized dual-market/flag payloads
  await assertFails(
    adminDb.collection("app_config").doc("global").update({
      marketMode: "eur_only",
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    adminDb.collection("app_config").doc("global").update({
      dodoUsdPaymentId: "Z".repeat(301),
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    adminDb.collection("app_config").doc("global").update({
      extraFlagsJson: "F".repeat(2001),
      updatedByEmail: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    otherUserDb.collection("app_config").doc("global").update({
      marketMode: "inr_only",
      updatedByEmail: "otheruser@gmail.com",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
