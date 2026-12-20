# Dodo Payments Webhook Setup (1-Time Deployment)

This folder contains the server-side Dodo Payments Webhook (`dodoWebhook`) and authenticated instant payment verifier (`verifyDodoPayment`) for **UtsavBhasha Studio**.

## Security Guarantees
- Clients **cannot** spoof paid upgrades via deep links (`utsavbhasha://checkout/return`) or direct Firestore writes.
- `firestore.rules` blocks non-admin clients from modifying `activeTierId`, `periodEndMillis`, `mandateActive`, or writing to `verifiedPayments`.
- Every webhook payload is verified using **Standard Webhooks (Svix) HMAC-SHA256** (`webhook-id`, `webhook-timestamp`, `webhook-signature`) with a 5-minute replay window.

## Deploy Steps (Run Once)
1. Install dependencies:
   ```bash
   cd backend/dodo-webhook && npm install
   ```
2. Set server secrets in Firebase Functions (never put these inside the Android app):
   ```bash
   firebase functions:secrets:set DODO_WEBHOOK_SECRET
   firebase functions:secrets:set DODO_API_KEY
   ```
3. Deploy the two HTTPS functions:
   ```bash
   firebase deploy --only functions:dodoWebhook,functions:verifyDodoPayment
   ```
4. Connect in **Dodo Payments Dashboard → Developer → Webhooks**:
   - Paste the deployed **`dodoWebhook`** HTTPS URL.
   - Subscribe to: `payment.succeeded`, `payment.failed`, `subscription.active`, `subscription.renewed`, `subscription.on_hold`, `subscription.cancelled`, `subscription.expired`.
   - Copy the signing secret (`whsec_...`) into `DODO_WEBHOOK_SECRET` from Step 2.
5. In the **UtsavBhasha App → Admin Panel → Plans & Test**:
   - Paste your **INR Dodo Product IDs** (`trial:pdt_1;starter:pdt_2;standard:pdt_3;pro:pdt_4`).
   - Paste your **USD Dodo Product IDs**.
   - Paste the deployed **`verifyDodoPayment`** HTTPS URL into **Server Verify Endpoint** (saved inside `extraFlagsJson`, zero rules changes needed!).
