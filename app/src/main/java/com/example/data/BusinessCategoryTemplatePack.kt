package com.example.data

import com.example.model.GalleryFilterCategory
import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object BusinessCategoryTemplatePack {

    private fun localizedShop(
        hi: LocalizedTemplateCopy,
        en: LocalizedTemplateCopy,
        mr: LocalizedTemplateCopy? = null,
        gu: LocalizedTemplateCopy? = null
    ): Map<StudioLanguage, LocalizedTemplateCopy> = mapOf(
        StudioLanguage.HINDI to hi,
        StudioLanguage.ENGLISH to en,
        StudioLanguage.MARATHI to (mr ?: hi),
        StudioLanguage.BENGALI to en,
        StudioLanguage.TAMIL to en,
        StudioLanguage.TELUGU to en,
        StudioLanguage.GUJARATI to (gu ?: hi),
        StudioLanguage.KANNADA to en,
        StudioLanguage.MALAYALAM to en,
        StudioLanguage.PUNJABI to hi,
        StudioLanguage.ODIA to en,
        StudioLanguage.ASSAMESE to en
    )

    val list: List<PosterTemplate> = listOf(
        // 1. Kirana & Ration Rate Card
        PosterTemplate(
            id = "kirana_rate_list",
            category = TemplateCategory.BUSINESS,
            emoji = "🛒",
            defaultThemeId = "emerald_gold",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "kirana grocery ration rate card supermarket monthly offer delivery",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("🛒 किराना महा बचत", "मासिक राशन पैक व ताज़ा किराना पर बंपर छूट!", "शुद्ध आटा, दाल, सरसों तेल और घरेलू सामान होलसेल रेट पर — ₹500+ पर फ़्री होम डिलीवरी!", "शिवम किराना & जनरल स्टोर", "+91 98765 43210", "सुबह 7 से रात 10 • WhatsApp लिस्ट भेजें"),
                en = LocalizedTemplateCopy("🛒 Grocery & Ration Offer", "Monthly Ration Combo & Wholesale Prices!", "Fresh grains, cold-pressed oils & daily essentials at best rates — Free home delivery on ₹500+!", "Shivam Kirana & Mart", "+91 98765 43210", "Send List on WhatsApp")
            )
        ),

        // 2. Garments, Saree & Fashion Showroom
        PosterTemplate(
            id = "garments_fashion_sale",
            category = TemplateCategory.BUSINESS,
            emoji = "👗",
            defaultThemeId = "gulal_rose",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.BANNERS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "clothing garments saree lehenga kurta fashion showroom boutique sale",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("👗 नया फ़ैशन कलेक्शन", "डिज़ाइनर साड़ियां, लहंगा व मेन्स वियर — 20% से 40% छूट!", "शादी व त्योहार शॉपिंग के लिए लेटेस्ट ट्रेंडी डिज़ाइन्स — सपरिवार पधारकर ट्राय करें।", "आराध्या साड़ी & फ़ैशन मॉल", "+91 98765 43210", "सदर बाज़ार, कपड़ा मार्केट"),
                en = LocalizedTemplateCopy("👗 Fashion & Saree Sale", "Wedding & Festive Collection — Up to 40% Off!", "Handpicked designer sarees, ethnic sets, and menswear now in stock at unbeatable prices.", "Aaradhya Fashion Mall", "+91 98765 43210", "Main Textile Market")
            )
        ),

        // 3. Jewellery & Hallmark Gold Offer
        PosterTemplate(
            id = "jewellery_festive_offer",
            category = TemplateCategory.BUSINESS,
            emoji = "💍",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.FESTIVALS),
            searchKeywords = "jewellers gold silver diamond hallmark making charges bridal jewellery",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("💍 100% HUID हॉलमार्क", "मेकिंग चार्ज पर भारी छूट — शुभ अवसर विशेष!", "शादी व धनतेरस के लिए सोने-चांदी के आकर्षक आभूषण — 100% शुद्धता की पक्की गारंटी।", "अलंकार ज्वेलर्स", "+91 98765 43210", "सराफा बाज़ार, मुख्य रोड"),
                en = LocalizedTemplateCopy("💍 Hallmark Gold & Silver", "Special Making-Charge Discount on Bridal Sets!", "Discover certified HUID hallmark gold & diamond designs crafted with trusted purity.", "Alankar Jewellers", "+91 98765 43210", "Sarafa Bazaar, Main Road")
            )
        ),

        // 4. Mobile, Electronics & EMI Deal
        PosterTemplate(
            id = "mobile_electronics_deal",
            category = TemplateCategory.BUSINESS,
            emoji = "📱",
            defaultThemeId = "neon_pop",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS, GalleryFilterCategory.BANNERS),
            searchKeywords = "mobile phone smartphone laptop tv repair emi finance zero down payment",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("📱 0% आसान किश्तें", "नया 5G स्मार्टफोन लें — ₹0 डाउन पेमेंट और एक्सचेंज बोनस!", "सभी ब्रांड के मोबाइल, टीवी, फ्रिज व तुरंत रिपेयर सेवा — पुराने फोन पर बेस्ट एक्सचेंज दाम।", "जय हिंद मोबाइल & इलेक्ट्रॉनिक्स", "+91 98765 43210", "बजाज व सभी कार्ड पर 0% EMI"),
                en = LocalizedTemplateCopy("📱 Zero-Cost EMI Offer", "Upgrade to 5G Today — Instant Exchange Bonus!", "Latest smartphones, smart TVs, accessories & 30-min express repair under one trusted roof.", "Jai Hind Electronics", "+91 98765 43210", "Easy 0% EMI Available")
            )
        ),

        // 5. Sweets, Namkeen & Bakery
        PosterTemplate(
            id = "sweets_bakery_fresh",
            category = TemplateCategory.BUSINESS,
            emoji = "🍬",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.FESTIVALS),
            searchKeywords = "sweets mithai cake bakery dry fruits gift box laddu kaju katli",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("🍬 100% शुद्ध देसी घी", "ताज़ी मिठाइयां, काजू कतली व कस्टम बर्थडे केक!", "शादी-पार्टी और त्योहारों के लिए सुंदर गिफ्ट बॉक्स पैकिंग — अभी बल्क ऑर्डर बुक करें।", "बीकानेर स्वीट्स & बेकर्स", "+91 98765 43210", "ताज़ा स्वाद • होम डिलीवरी"),
                en = LocalizedTemplateCopy("🍬 Pure Ghee Sweets & Cakes", "Fresh Festive Mithai Boxes & Custom Party Cakes!", "Hygienically prepared traditional sweets and dry-fruit hampers ready for bulk & retail orders.", "Bikaner Sweets & Bakers", "+91 98765 43210", "Fresh Daily • Party Orders")
            )
        ),

        // 6. Salon & Beauty Parlour Combo
        PosterTemplate(
            id = "salon_parlour_combo",
            category = TemplateCategory.BUSINESS,
            emoji = "💇",
            defaultThemeId = "velvet_crimson",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "salon beauty parlour bridal makeup haircut facial spa package",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("💇 फ़ेस्टिव ब्यूटी कॉम्बो", "ब्राइडल मेकअप, फ़ेशियल व हेयर स्पा पर 30% छूट!", "अनुभवी मेकअप आर्टिस्ट और ब्रांडेड प्रोडक्ट्स — शादी व पार्टी बुकिंग आज ही कन्फ़र्म करें।", "रॉयल ग्लो सैलून & स्टूडियो", "+91 98765 43210", "कॉल करके स्लॉट बुक करें"),
                en = LocalizedTemplateCopy("💇 Festive Beauty Combo", "Bridal Makeup, Facial & Hair Spa — Flat 30% Off!", "Pamper yourself with certified stylists and genuine salon care. Book your slot today!", "Royal Glow Salon Studio", "+91 98765 43210", "Call to Book Appointment")
            )
        ),

        // 7. Coaching, Tuition & Computer Institute
        PosterTemplate(
            id = "coaching_admission_open",
            category = TemplateCategory.BUSINESS,
            emoji = "📚",
            defaultThemeId = "midnight_diya",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            defaultAspectRatio = PosterAspectRatio.PORTRAIT,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "coaching tuition admission batch classes school computer competitive exam",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("📚 नया बैच • एडमिशन ओपन", "बेहतर रिजल्ट और पक्की सफलता की शुरुआत — 3 दिन फ़्री डेमो!", "कक्षा 9 से 12, कंप्यूटर व प्रतियोगी परीक्षाओं के नए बैच शुरू। सीमित सीटें उपलब्ध।", "संकल्प कोचिंग क्लासेस", "+91 98765 43210", "प्रातः व सायं बैच उपलब्ध"),
                en = LocalizedTemplateCopy("📚 Admissions Open", "New Batch Starting — Free 3-Day Demo Classes!", "Expert faculty, weekly tests, and personal attention for Board & Competitive exams.", "Sankalp Coaching Academy", "+91 98765 43210", "Limited Seats • Enroll Today")
            )
        ),

        // 8. Medical Store & Clinic Healthcare
        PosterTemplate(
            id = "medical_clinic_service",
            category = TemplateCategory.BUSINESS,
            emoji = "🩺",
            defaultThemeId = "turquoise_festive",
            defaultBackdrop = PosterBackdropStyle.MINIMAL_BORDER,
            galleryTags = setOf(GalleryFilterCategory.BUSINESS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "medical pharmacy clinic doctor health checkup medicine discount delivery",
            copies = localizedShop(
                hi = LocalizedTemplateCopy("🩺 जनसेवा मेडिकल & क्लिनिक", "सभी दवाइयों पर 15% तक छूट व फ़्री होम डिलीवरी!", "अनुभवी डॉक्टर परामर्श, ब्लड शुगर/बीपी जांच और असली दवाइयां — पर्चा WhatsApp करें।", "संजीवनी मेडिकल & हेल्थ केयर", "+91 98765 43210", "पर्चा WhatsApp करें • तुरंत सेवा"),
                en = LocalizedTemplateCopy("🩺 Pharmacy & Health Care", "Flat 15% Savings on Medicines + Fast Delivery!", "Genuine medicines, BP/Sugar checkup & daily doctor consultation. WhatsApp your prescription!", "Sanjeevani Medical Care", "+91 98765 43210", "WhatsApp Prescription Now")
            )
        )
    )
}
