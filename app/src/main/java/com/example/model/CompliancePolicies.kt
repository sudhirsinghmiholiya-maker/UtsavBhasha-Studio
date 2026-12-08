package com.example.model

data class PolicyDocumentContent(
    val title: String,
    val lastUpdated: String,
    val body: String
)

object CompliancePolicies {
    const val MERCHANT_BRAND = "UtsavBhasha Studio"
    const val PROPRIETOR_NAME = MerchantUpiConfig.LOCKED_MERCHANT_NAME
    const val SUPPORT_EMAIL = "sudhirsinghmiholiya@gmail.com"
    const val SUPPORT_HOURS = "Monday to Saturday, 10:00 AM – 6:00 PM IST"
    const val LAST_UPDATED = "December 05, 2026"

    fun privacyPolicy(upiId: String = MerchantUpiConfig.LOCKED_UPI_ID): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Privacy Policy",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                App / Platform: $MERCHANT_BRAND
                Operated By: $PROPRIETOR_NAME
                Grievance & Support Email: $SUPPORT_EMAIL

                1. Information Stored on Your Device
                $MERCHANT_BRAND generates Indian festival posters, shop offer banners, greetings, and invitations locally on your device. Brand Kit settings (shop/brand name, phone number, tagline, selected colors, and saved poster drafts) and plan status are stored privately on-device using Android DataStore.

                2. Zero-Permission Media Selection
                When you choose a logo or photo for a poster, the app uses the official Android Photo Picker. We never ask for broad storage permissions or background access to your gallery.

                3. AI Text & Caption Suggestions
                When you tap "Generate Lines with AI", only the short topic prompt, selected tone/language, and optional brand name you enter are sent securely over HTTPS to generate poster text suggestions. Built-in presets and offline suggestions work 100% locally.

                4. Payments & UPI Security
                All paid plan transactions are initiated over verified UPI / PhonePe flows to $PROPRIETOR_NAME ($upiId). $MERCHANT_BRAND never collects, reads, or stores your UPI PIN, bank account password, or card CVV.

                5. Data Sharing & Deletion
                We do not sell or rent user data to third-party advertisers. Exported PNG/JPG images are saved locally to Pictures/$MERCHANT_BRAND. You can clear app data or uninstall the app anytime to delete all local preferences, or email $SUPPORT_EMAIL for assistance.

                6. Contact & Grievance Officer
                Name: $PROPRIETOR_NAME
                Email: $SUPPORT_EMAIL
                Hours: $SUPPORT_HOURS
            """.trimIndent()
        )

    fun termsOfUse(upiId: String = MerchantUpiConfig.LOCKED_UPI_ID): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Terms & Conditions",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                Service Name: $MERCHANT_BRAND
                Merchant / Proprietor: $PROPRIETOR_NAME
                Support Email: $SUPPORT_EMAIL

                1. Acceptance & Scope
                By downloading or using $MERCHANT_BRAND, you agree to these Terms & Conditions. The app provides 83+ digital poster templates (festivals + global business packs), 17 Indian & Global language fonts (including RTL Arabic), on-device Background Remover, QR sticker tools, Animated HD MP4 Reels export, Brand Kit tools, and multi-poster export features for personal and business promotional use.

                2. Subscription Plans & Dual-Market Pricing (India INR & Global USD)
                India & Value Markets (INR):
                • Free Mode: ₹0 — Export standard posters with a small badge and non-intrusive bottom banner.
                • 5-Day Ultimate Trial: ₹99 upfront for 5 full days of Pro Ultimate access (Ad-Free, Bulk Create 3–10, Custom 2160px HD, 30fps HD Reels, 4-Shop Brand Kit), continuing into Pro Ultimate 3-Month plan (₹399) unless cancelled beforehand.
                • Starter: ₹129 (1 Month) | ₹199 (3 Months) | ₹399 (1 Year) — Watermark-free HD PNG/JPG, 83+ templates, BG Remover & QR Sticker (with bottom banner ad).
                • Standard: ₹159 (1 Month) | ₹249 (3 Months) | ₹799 (1 Year) — Starter features + 100% Ad-Free + 30fps Animated MP4 Reels + 4-Shop Brand Kit Switcher + Unlimited Drafts.
                • Pro Ultimate: ₹199 (1 Month) | ₹399 (3 Months) | ₹1,199 (1 Year) — Standard features + Bulk Create (3–10 posters) + Custom 2160px Ultra-HD export.
                Global Markets (USD — 50% Lower Than $120/yr Global Competitors):
                • 5-Day Ultimate Trial: $2.99 upfront → $17.99 / 3 Months Pro Ultimate.
                • Starter: $3.99 (1 Month) | $8.99 (3 Months) | $24.99 (1 Year).
                • Standard: $5.99 (1 Month) | $12.99 (3 Months) | $39.99 (1 Year).
                • Pro Ultimate: $7.99 (1 Month) | $17.99 (3 Months) | $59.99 (1 Year — 50% lower than $120/yr design tools).
                Once a plan is purchased or activated, there is no in-app cancellation and no refund; future renewals can only be stopped directly via your PhonePe / UPI app Mandates section or Google Play Subscriptions. Merchant UPI: $upiId.

                3. User Content & Acceptable Use
                You are solely responsible for logos, images, business phone numbers, and offer claims placed in your posters. Content that is unlawful, defamatory, deceptive, or infringes third-party trademarks/copyrights is prohibited.

                4. Intellectual Property
                App software, UI, bundled templates, and design layouts remain the property of $MERCHANT_BRAND ($PROPRIETOR_NAME). You receive a non-exclusive license to share exported posters and MP4 Reels for personal greetings and legitimate business marketing.

                5. Limitation of Liability & Governing Law
                These terms are governed by the laws of India. Any dispute shall be subject to the jurisdiction of competent courts in India. For support or compliance queries, contact $SUPPORT_EMAIL.
            """.trimIndent()
        )

    fun refundAndCancellation(upiId: String = MerchantUpiConfig.LOCKED_UPI_ID): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Refund & Cancellation Policy",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                Merchant: $PROPRIETOR_NAME ($MERCHANT_BRAND)
                Verified UPI: $upiId
                Billing Support Email: $SUPPORT_EMAIL

                1. Strict No-In-App Cancellation & Direct UPI Mandate Control
                • Once any plan or trial is purchased/activated inside $MERCHANT_BRAND, there is NO cancel button or cancellation option inside the app.
                • To stop future recurring renewals before the next billing date, you must directly cancel your recurring mandate inside your PhonePe / UPI app's Mandates / Subscriptions section. Only when you directly cancel the mandate in your UPI / PhonePe app will future renewals stop.

                2. Strict No-Refund Policy
                • $MERCHANT_BRAND provides instant digital software unlocks (watermark removal, Ad-Free studio, 30fps HD Reels, Brand Kit, Bulk Create). Once a plan or pack is purchased or activated, ALL SALES ARE FINAL AND NON-REFUNDABLE.

                3. Technical Activation Assistance
                • If funds were debited at $upiId and your plan failed to unlock inside the app, email $SUPPORT_EMAIL with your Transaction Reference ID, UTR number, and payment screenshot within 7 days for technical activation support.
            """.trimIndent()
        )

    fun digitalDeliveryPolicy(): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Digital Delivery & Service Fulfillment",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                Service Provider: $PROPRIETOR_NAME ($MERCHANT_BRAND)
                Contact Email: $SUPPORT_EMAIL

                1. No Physical Shipping
                $MERCHANT_BRAND is a 100% digital Android mobile application. There are no physical goods, printed posters, or courier shipments.

                2. Instant Digital Fulfillment
                • Upon successful payment confirmation or trial activation, all entitled features (watermark-free HD PNG/JPG downloads, 30fps MP4 Reels, Ad-Free experience, Brand Kit auto-apply, and Bulk Create 3–10 poster generation) are unlocked immediately inside the app.
                • Exported posters and MP4 videos are generated instantaneously on-device and saved directly to your phone's Pictures/$MERCHANT_BRAND or Movies/$MERCHANT_BRAND directory or shared directly to WhatsApp, Instagram Reels, and social apps.

                3. Delays or Activation Issues
                In case payment is debited and your plan status does not update immediately inside the "जानकारी व प्रो" tab, please contact $SUPPORT_EMAIL with your transaction reference / UTR ID. Activation issues are resolved within 24 business hours.
            """.trimIndent()
        )

    fun contactAndSupport(upiId: String = MerchantUpiConfig.LOCKED_UPI_ID): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Contact Us & Help Guide",
            lastUpdated = LAST_UPDATED,
            body = """
                Merchant / Proprietor: $PROPRIETOR_NAME
                Application: $MERCHANT_BRAND
                Support & Grievance Email: $SUPPORT_EMAIL
                Verified Merchant UPI: $upiId
                Support Hours: $SUPPORT_HOURS
                Response SLA: Within 24–48 business hours

                Quick Start Guide:
                • Switch Languages: Tap any of the 17 languages at the top of the Templates screen (11 Indian regional languages, English, Spanish, Arabic RTL, French, Portuguese, and Indonesian).
                • 1-Click BG Remover & QR Sticker: Upload any product/person photo in Studio and tap BG Remove, or add a WhatsApp/Shop link QR Sticker and drag or pinch-zoom on the canvas.
                • Animated Reels Export: Pick Festive Sparkle, Confetti, Zoom Glow, or Slide Reveal and export a 30fps HD MP4 Reel for WhatsApp Status or Instagram Reels.
                • Bulk Create: Tap "Bulk Create (एक साथ कई पोस्टर)" on the Templates screen to select 3–10 festivals/occasions, auto-apply your Brand Kit, and download or share all ready-made posters.
                • Save Brand Kit: Define your primary & secondary colors, font style, shop info, and logo in the Brand Kit tab for 1-tap branding everywhere.
                • Plans & Renewals: Switch between India (INR) & Global (USD) pricing, pick 1 Month, 3 Months, or 1 Year in Info & Pro, and complete secure payment. Once activated, plans are non-refundable and cannot be cancelled inside the app; manage or cancel future renewals directly from your PhonePe / UPI app's Mandates section.
            """.trimIndent()
        )
}
