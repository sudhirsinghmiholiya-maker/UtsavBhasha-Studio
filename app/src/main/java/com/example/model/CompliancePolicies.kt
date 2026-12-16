package com.example.model

data class PolicyDocumentContent(
    val title: String,
    val lastUpdated: String,
    val body: String
)

object CompliancePolicies {
    const val MERCHANT_BRAND = "UtsavBhasha Studio"
    const val PROPRIETOR_NAME = MerchantUpiConfig.MERCHANT_NAME
    const val PAYMENT_PARTNER = MerchantUpiConfig.PAYMENT_PROVIDER
    const val SUPPORT_EMAIL = "sudhirsinghmiholiya@gmail.com"
    const val SUPPORT_HOURS = "Monday to Saturday, 10:00 AM – 6:00 PM IST"
    const val LAST_UPDATED = "December 08, 2026"

    fun privacyPolicy(upiId: String = MerchantUpiConfig.PAYMENT_PROVIDER): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Privacy Policy",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                App / Platform: $MERCHANT_BRAND
                Operated By: $PROPRIETOR_NAME
                Grievance & Support Email: $SUPPORT_EMAIL

                1. Information Stored on Your Device
                $MERCHANT_BRAND generates festival posters, business offer banners, greetings, invitations, and animated reels locally on your device. Brand Kit settings (business name, phone number, tagline, selected colors, and saved drafts) and subscription status are stored securely.

                2. Zero-Permission Media Selection
                When you choose a logo or photo for a poster, the app uses the official Android Photo Picker. We never ask for broad storage permissions or background access to your gallery.

                3. AI Text & Caption Suggestions
                When you tap "Generate Lines with AI", only the short topic prompt, selected tone/language, and optional brand name you enter are sent securely over HTTPS to generate poster text suggestions. Built-in presets and offline suggestions work 100% locally.

                4. Payments & Checkout Security
                Paid subscription checkout is handled via $PAYMENT_PARTNER ($upiId). $MERCHANT_BRAND never collects, reads, or stores your UPI PIN, bank account password, or card CVV.

                5. Data Sharing & Deletion
                We do not sell or rent user data to third-party advertisers. Exported PNG/JPG images and MP4 reels are saved locally to your device Pictures/Movies folders. You can clear app data or email $SUPPORT_EMAIL for assistance.

                6. Contact & Grievance Officer
                Name: $PROPRIETOR_NAME
                Email: $SUPPORT_EMAIL
                Hours: $SUPPORT_HOURS
            """.trimIndent()
        )

    fun termsOfUse(
        upiId: String = MerchantUpiConfig.PAYMENT_PROVIDER,
        region: PricingRegion = PricingRegion.INDIA_INR
    ): PolicyDocumentContent {
        val pricingSection = if (region == PricingRegion.GLOBAL_USD) {
            """
                2. Subscription Plans & Transparent Pricing (USD)
                • Free Mode: $0 — Preview and export standard posters with a small badge and non-intrusive bottom banner.
                • 5-Day Ultimate Trial: $2.99 upfront for 5 full days of Pro Ultimate access (Ad-Free, Bulk Create 3–10, Custom 2160px HD, 30fps HD Reels, 4-Brand Kit), continuing into Pro Ultimate 3-Month plan ($17.99) unless cancelled beforehand.
                • Creator Starter: $3.99 (1 Month) | $8.99 (3 Months) | $24.99 (1 Year) — Watermark-free HD PNG/JPG, 83+ templates, BG Remover & QR Sticker (with bottom banner ad).
                • Business Standard: $5.99 (1 Month) | $12.99 (3 Months) | $39.99 (1 Year) — Starter features + 100% Ad-Free + 30fps Animated MP4 Reels + 4-Brand Kit Switcher + Unlimited Drafts.
                • Pro Ultimate: $7.99 (1 Month) | $17.99 (3 Months) | $59.99 (1 Year) — Standard features + Bulk Create (3–10 posters) + Custom 2160px Ultra-HD export.
                All prices shown for your region are in US Dollars (USD). Payments & renewals are processed via $PAYMENT_PARTNER ($upiId).
            """.trimIndent()
        } else {
            """
                2. Subscription Plans & Transparent Pricing (INR)
                • Free Mode: ₹0 — Preview and export standard posters with a small badge and non-intrusive bottom banner.
                • 5-Day Ultimate Trial: ₹99 upfront for 5 full days of Pro Ultimate access (Ad-Free, Bulk Create 3–10, Custom 2160px HD, 30fps HD Reels, 4-Shop Brand Kit), continuing into Pro Ultimate 3-Month plan (₹407) unless cancelled beforehand.
                • Starter: ₹129 (1 Month) | ₹269 (3 Months) | ₹899 (1 Year) — Watermark-free HD PNG/JPG, 83+ templates, BG Remover & QR Sticker (with bottom banner ad).
                • Standard: ₹159 (1 Month) | ₹328 (3 Months) | ₹1,099 (1 Year) — Starter features + 100% Ad-Free + 30fps Animated MP4 Reels + 4-Shop Brand Kit Switcher + Unlimited Drafts.
                • Pro Ultimate: ₹199 (1 Month) | ₹407 (3 Months) | ₹1,399 (1 Year) — Standard features + Bulk Create (3–10 posters) + Custom 2160px Ultra-HD export.
                All prices shown for your region are in Indian Rupees (INR). Payments & renewals are processed via $PAYMENT_PARTNER ($upiId).
            """.trimIndent()
        }

        return PolicyDocumentContent(
            title = "Terms & Conditions",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                Service Name: $MERCHANT_BRAND
                Merchant / Proprietor: $PROPRIETOR_NAME
                Support Email: $SUPPORT_EMAIL

                1. Acceptance & Scope
                By downloading or using $MERCHANT_BRAND, you agree to these Terms & Conditions. The app provides 83+ digital poster templates (festivals + global business packs), 27 Indian & Global language fonts (including RTL Arabic, CJK, Cyrillic, Thai & European), on-device Background Remover, QR sticker tools, Animated HD MP4 Reels export, Brand Kit tools, and multi-poster export features for personal and business promotional use.

                $pricingSection
                Once a plan is purchased or activated, there is no in-app cancellation and no refund; future renewals can only be stopped directly via your payment provider / Google Play / UPI Mandates section.

                3. User Content & Acceptable Use
                You are solely responsible for logos, images, business phone numbers, and offer claims placed in your posters. Content that is unlawful, defamatory, deceptive, or infringes third-party trademarks/copyrights is prohibited.

                4. Intellectual Property
                App software, UI, bundled templates, and design layouts remain the property of $MERCHANT_BRAND ($PROPRIETOR_NAME). You receive a non-exclusive license to share exported posters and MP4 Reels for personal greetings and legitimate business marketing.

                5. Limitation of Liability & Governing Law
                These terms are governed by the laws of India. Any dispute shall be subject to the jurisdiction of competent courts in India. For support or compliance queries, contact $SUPPORT_EMAIL.
            """.trimIndent()
        )
    }

    fun refundAndCancellation(upiId: String = MerchantUpiConfig.PAYMENT_PROVIDER): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Refund & Cancellation Policy",
            lastUpdated = LAST_UPDATED,
            body = """
                Effective Date: $LAST_UPDATED
                Merchant: $PROPRIETOR_NAME ($MERCHANT_BRAND)
                Payment Partner: $upiId
                Billing Support Email: $SUPPORT_EMAIL

                1. Strict No-In-App Cancellation & Billing Control
                • Once any plan or trial is purchased/activated inside $MERCHANT_BRAND, there is NO cancel button or cancellation option inside the app.
                • To stop future recurring renewals before the next billing date, you must directly cancel your subscription or mandate inside your payment provider ($PAYMENT_PARTNER / Google Play / UPI Mandates section).

                2. Strict No-Refund Policy
                • $MERCHANT_BRAND provides instant digital software unlocks (watermark removal, Ad-Free studio, 30fps HD Reels, Brand Kit, Bulk Create). Once a plan or pack is purchased or activated, ALL SALES ARE FINAL AND NON-REFUNDABLE.

                3. Technical Activation Assistance
                • If payment was debited via $upiId and your plan failed to unlock inside the app, email $SUPPORT_EMAIL with your Transaction Reference ID and receipt within 7 days for technical activation support.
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
                In case payment is debited and your plan status does not update immediately inside the "जानकारी व प्रो" tab, please contact $SUPPORT_EMAIL with your transaction reference ID. Activation issues are resolved within 24 business hours.
            """.trimIndent()
        )

    fun contactAndSupport(upiId: String = MerchantUpiConfig.PAYMENT_PROVIDER): PolicyDocumentContent =
        PolicyDocumentContent(
            title = "Contact Us & Help Guide",
            lastUpdated = LAST_UPDATED,
            body = """
                Merchant / Proprietor: $PROPRIETOR_NAME
                Application: $MERCHANT_BRAND
                Support & Grievance Email: $SUPPORT_EMAIL
                Payment Gateway: $upiId
                Support Hours: $SUPPORT_HOURS
                Response SLA: Within 24–48 business hours

                Quick Start Guide:
                • Switch Languages: Tap any of the 27 languages at the top of the Templates screen (11 Indian languages under Hindi & 16 major International languages under English).
                • 1-Click BG Remover & QR Sticker: Upload any product/person photo in Studio and tap BG Remove, or add a WhatsApp/Shop link QR Sticker and drag or pinch-zoom on the canvas.
                • Animated Reels Export: Pick Festive Sparkle, Confetti, Zoom Glow, or Slide Reveal and export a 30fps HD MP4 Reel for WhatsApp Status or Instagram Reels.
                • Bulk Create: Tap "Bulk Create (एक साथ कई पोस्टर)" on the Templates screen to select 3–10 festivals/occasions, auto-apply your Brand Kit, and download or share all ready-made posters.
                • Save Brand Kit: Define your primary & secondary colors, font style, shop info, and logo in the Brand Kit tab for 1-tap branding everywhere.
                • Plans & Renewals: Local region pricing is shown automatically in Info & Pro. Once activated, plans are non-refundable and cannot be cancelled inside the app; manage or cancel future renewals directly from your payment provider's subscription section.
            """.trimIndent()
        )
}
