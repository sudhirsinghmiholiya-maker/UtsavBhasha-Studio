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
                By downloading or using $MERCHANT_BRAND, you agree to these Terms & Conditions. The app provides digital poster design templates, 12 Indian language fonts, Brand Kit tools, and multi-poster export features for personal and small-business promotional use.

                2. Subscription Plans & Transparent Pricing (INR)
                • Free Starter: ₹0 — Preview and export standard posters with a small badge and non-intrusive bottom banner.
                • Micro-Pack: ₹9 — 24-hour pass for up to 5 watermark-free HD exports.
                • 5-Day Trial: ₹0 upfront for 5 days, continuing into Standard 3-Month plan (₹249).
                • Starter: ₹49 (1 Month) | ₹129 (3 Months) | ₹399 (1 Year) — Watermark-free HD PNG/JPG, 27+ festivals, Magic Remix.
                • Standard: ₹99 (1 Month) | ₹249 (3 Months) | ₹799 (1 Year) — Starter features + Ad-Free + Brand Kit auto-apply.
                • Pro Bundle: ₹199 (1 Month) | ₹399 (3 Months) | ₹1,199 (1 Year) — Standard features + Bulk Create (3–10 posters) + Priority HD export.
                All prices are listed in Indian Rupees (INR). Applicable payment rules apply per selected cycle; merchant UPI: $upiId.

                3. User Content & Acceptable Use
                You are solely responsible for logos, images, business phone numbers, and offer claims placed in your posters. Content that is unlawful, defamatory, deceptive, or infringes third-party trademarks/copyrights is prohibited.

                4. Intellectual Property
                App software, UI, bundled templates, and design layouts remain the property of $MERCHANT_BRAND ($PROPRIETOR_NAME). You receive a non-exclusive license to share exported posters for personal greetings and legitimate business marketing.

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
                UPI / Billing Support Email: $SUPPORT_EMAIL

                1. Cancellation Policy (Stop Future Renewals Anytime)
                • Users may cancel an active subscription renewal or trial anytime prior to the next billing date using "रिन्यूअल बंद करें" inside the "जानकारी व प्रो" (Info & Pro) tab, or directly via PhonePe / UPI Mandates.
                • Upon cancellation, no future renewal charge will be billed, and your paid/trial features continue uninterrupted until the end of your current active period.

                2. Digital Product Refund Policy
                • $MERCHANT_BRAND provides instant digital software unlocks (watermark removal, Ad-Free studio, Brand Kit, Bulk Create). Once a plan or pack is activated and digital features/downloads are unlocked, purchases are generally non-refundable.

                3. Exceptions — Full Refund Eligibility (100% Protection)
                You are eligible for a full refund if:
                a) Money was debited from your bank/UPI ($upiId) more than once for the same order (duplicate payment), OR
                b) Amount was debited during checkout but the plan failed to activate due to a verified technical error and remains unresolved within 24 hours of reporting.

                4. Refund Processing Timeline
                • To request a refund for a duplicate or failed transaction, email $SUPPORT_EMAIL within 7 days with your transaction reference number, UTR, registered phone/email, and payment screenshot.
                • Approved refunds are processed back to the original UPI / bank payment method within 5–7 business days.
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
                • Upon successful payment confirmation or trial activation, all entitled features (watermark-free HD PNG/JPG downloads, Ad-Free experience, Brand Kit auto-apply, and Bulk Create 3–10 poster generation) are unlocked immediately inside the app.
                • Exported posters are generated instantaneously on-device and saved directly to your phone's Pictures/$MERCHANT_BRAND directory or shared directly to WhatsApp and social apps.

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
                • Switch Languages: Tap any of the 12 Indian languages at the top of the Templates screen (Hindi, English, Marathi, Bengali, Tamil, Telugu, Gujarati, Kannada, Malayalam, Punjabi, Odia, Assamese).
                • Bulk Create: Tap "Bulk Create (एक साथ कई पोस्टर)" on the Templates screen to select 3–10 festivals/occasions, auto-apply your Brand Kit, and download or share all ready-made posters.
                • Save Brand Kit: Define your primary & secondary colors, font style, shop info, and logo in the Brand Kit tab for 1-tap branding everywhere.
                • AI Text & Fun Shayari: Choose a tone (including Fun & Shayari) or tap one of 27+ festival Quick Presets in Studio.
                • Plans & Support: Pick 1 महीना, 3 महीने, or 1 साल in Info & Pro, complete secure UPI payment, or use "रिन्यूअल बंद करें" anytime.
            """.trimIndent()
        )
}
