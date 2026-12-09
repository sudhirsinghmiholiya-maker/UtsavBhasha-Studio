package com.example.data

import com.example.ai.FestivalQuickPresets
import com.example.model.GalleryFilterCategory
import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterBackdropStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

internal object AllFestivalsTemplatePack {

    private val alreadyInCoreFestivals = setOf(
        "diwali",
        "holi",
        "eid_ul_fitr",
        "independence_day",
        "republic_day"
    )

    internal val defaultShopByLang = mapOf(
        StudioLanguage.HINDI to ("आपका अपना प्रतिष्ठान" to "सदर बाज़ार, मुख्य रोड"),
        StudioLanguage.ENGLISH to ("Your Shop & Family" to "Main Market Road"),
        StudioLanguage.MARATHI to ("आपले स्नेही प्रतिष्ठान" to "मुख्य बाजारपेठ"),
        StudioLanguage.BENGALI to ("আপনার বিশ্বস্ত প্রতিষ্ঠান" to "মেইন মার্কেট রোড"),
        StudioLanguage.TAMIL to ("உங்கள் நம்பிக்கையான கடை" to "மெயின் மார்க்கெட் ரோடு"),
        StudioLanguage.TELUGU to ("మీ నమ్మకమైన షాప్" to "మెయిన్ బజార్ రోడ్"),
        StudioLanguage.GUJARATI to ("આપનું વિશ્વસનીય સ્ટોર" to "મેઇન બજાર રોડ"),
        StudioLanguage.KANNADA to ("ನಿಮ್ಮ ನೆಚ್ಚಿನ ಮಳಿಗೆ" to "ಮೇನ್ ಮಾರ್ಕೆಟ್ ರೋಡ್"),
        StudioLanguage.MALAYALAM to ("നിങ്ങളുടെ സ്വന്തം സ്ഥാപനം" to "മെയിൻ മാർക്കറ്റ് റോഡ്"),
        StudioLanguage.PUNJABI to ("ਤੁਹਾਡਾ ਆਪਣਾ ਸਟੋਰ" to "ਮੇਨ ਬਾਜ਼ਾਰ ਰੋਡ"),
        StudioLanguage.ODIA to ("ଆପଣଙ୍କ ପ୍ରିୟ ପ୍ରତିଷ୍ଠାନ" to "ମେନ୍ ମାର୍କେଟ୍ ରୋଡ୍"),
        StudioLanguage.ASSAMESE to ("আপোনাৰ বিশ্বাসী প্ৰতিষ্ঠান" to "মেইন বজাৰ ৰোড"),
        StudioLanguage.SPANISH to ("Tu Tienda de Confianza" to "Calle Principal"),
        StudioLanguage.ARABIC to ("متجركم المفضل" to "الشارع الرئيسي"),
        StudioLanguage.FRENCH to ("Votre Boutique Locale" to "Rue Principale"),
        StudioLanguage.PORTUGUESE to ("Sua Loja de Confiança" to "Avenida Principal"),
        StudioLanguage.INDONESIAN to ("Toko Pilihan Anda" to "Jalan Utama"),
        StudioLanguage.GERMAN to ("Ihr Lieblingsgeschäft" to "Hauptstraße"),
        StudioLanguage.ITALIAN to ("Il Tuo Negozio" to "Via Principale"),
        StudioLanguage.RUSSIAN to ("Ваш Магазин" to "Центральная улица"),
        StudioLanguage.TURKISH to ("Güvenilir Mağazanız" to "Ana Cadde"),
        StudioLanguage.CHINESE to ("您的品牌名店" to "中心商业街"),
        StudioLanguage.JAPANESE to ("あなたのショップ" to "メインストリート"),
        StudioLanguage.KOREAN to ("우리 동네 베스트 샵" to "메인 거리"),
        StudioLanguage.MALAY to ("Kedai Pilihan Anda" to "Jalan Utama"),
        StudioLanguage.THAI to ("ร้านค้าคุณภาพของคุณ" to "ถนนสายหลัก"),
        StudioLanguage.VIETNAMESE to ("Cửa Hàng Của Bạn" to "Đường Trung Tâm")
    )

    private val converted22Festivals: List<PosterTemplate> = FestivalQuickPresets.all
        .filterNot { it.id in alreadyInCoreFestivals }
        .map { preset ->
            val enName = preset.copyFor(StudioLanguage.ENGLISH).chipLabel
            val hiName = preset.copyFor(StudioLanguage.HINDI).chipLabel
            PosterTemplate(
                id = preset.id,
                category = TemplateCategory.FESTIVALS,
                emoji = preset.emoji,
                defaultThemeId = preset.themeId,
                defaultBackdrop = preset.backdropStyle,
                galleryTags = setOf(
                    GalleryFilterCategory.FESTIVALS,
                    GalleryFilterCategory.SOCIAL_POSTS
                ),
                searchKeywords = "festival tyohar wish $enName $hiName ${preset.id.replace('_', ' ')}",
                copies = StudioLanguage.entries.associateWith { lang ->
                    val copy = preset.copyFor(lang)
                    val (shopName, addr) = defaultShopByLang[lang]
                        ?: ("UtsavBhasha Store" to "Main Market")
                    LocalizedTemplateCopy(
                        badge = copy.badge,
                        title = copy.headline,
                        message = copy.message,
                        defaultName = shopName,
                        defaultPhone = "+91 98765 43210",
                        defaultAddress = addr
                    )
                }
            )
        }

    private val bonusFestivals: List<PosterTemplate> = listOf(
        // Pongal
        PosterTemplate(
            id = "pongal",
            category = TemplateCategory.FESTIVALS,
            emoji = "🌾",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.FESTIVALS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "pongal harvest makar sankranti thai pongal tamil festival",
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy("🌾 पोंगल शुभकामनाएं", "पोंगल के पावन पर्व की हार्दिक बधाई!", "नई फसल, मीठा गुड़ और समृद्धि आपके घर-आंगन में खुशहाली भर दे।", "आपका अपना प्रतिष्ठान", "+91 98765 43210", "सदर बाज़ार, मुख्य रोड"),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy("🌾 Happy Pongal", "Warm Pongal & Harvest Wishes!", "May this joyful harvest season overflow with abundance, gratitude, and bright smiles.", "Your Shop & Family", "+91 98765 43210", "Main Market Road"),
                StudioLanguage.TAMIL to LocalizedTemplateCopy("🌾 இனிய பொங்கல்", "தை பொங்கல் நல்வாழ்த்துக்கள்!", "பொங்கலோ பொங்கல்! உங்கள் இல்லத்தில் மகிழ்ச்சி, வளம் மற்றும் நலம் பொங்கட்டும்.", "உங்கள் நம்பிக்கையான கடை", "+91 98765 43210", "மெயின் மார்க்கெட் ரோடு"),
                StudioLanguage.TELUGU to LocalizedTemplateCopy("🌾 శుభ పొంగల్", "పొంగల్ పండుగ శుభాకాంక్షలు!", "కొత్త పంటలు మరియు ఆనందాలతో మీ ఇల్లు కళకళలాడాలని కోరుకుంటున్నాము.", "మీ నమ్మకమైన షాప్", "+91 98765 43210", "మెయిన్ బజార్ రోడ్")
            )
        ),
        // Lohri
        PosterTemplate(
            id = "lohri",
            category = TemplateCategory.FESTIVALS,
            emoji = "🔥",
            defaultThemeId = "kumkum_gold",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.FESTIVALS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "lohri punjabi festival bonfire rewri moongfali",
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy("🔥 शुभ लोहड़ी", "लोहड़ी की लख-लख बधाइयां!", "मूंगफली, रेवड़ी और ढोल की थाप के साथ आपके जीवन में खुशियों की गर्माहट बनी रहे।", "आपका अपना प्रतिष्ठान", "+91 98765 43210", "सदर बाज़ार, मुख्य रोड"),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy("🔥 Happy Lohri", "Joyful Lohri Celebrations!", "May the warmth of the Lohri bonfire bless your family with prosperity, music, and cheer.", "Your Shop & Family", "+91 98765 43210", "Main Market Road"),
                StudioLanguage.PUNJABI to LocalizedTemplateCopy("🔥 ਲੱਖ-ਲੱਖ ਵਧਾਈਆਂ", "ਸਭ ਨੂੰ ਲੋਹੜੀ ਦੀਆਂ ਲੱਖ-ਲੱਖ ਵਧਾਈਆਂ!", "ਲੋਹੜੀ ਦੀ ਪਵਿੱਤਰ ਅੱਗ ਤੁਹਾਡੇ ਘਰ ਵਿੱਚ ਸੁੱਖ, ਖੁਸ਼ਹਾਲੀ ਅਤੇ ਚੜ੍ਹਦੀ ਕਲਾ ਲੈ ਕੇ ਆਵੇ।", "ਤੁਹਾਡਾ ਆਪਣਾ ਸਟੋਰ", "+91 98765 43210", "ਮੇਨ ਬਾਜ਼ਾਰ ਰੋਡ")
            )
        ),
        // Hanuman Jayanti
        PosterTemplate(
            id = "hanuman_jayanti",
            category = TemplateCategory.FESTIVALS,
            emoji = "🚩",
            defaultThemeId = "marigold_saffron",
            defaultBackdrop = PosterBackdropStyle.MANDALA_FRAME,
            galleryTags = setOf(GalleryFilterCategory.FESTIVALS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "hanuman jayanti bajrangbali devotional bhakti festival",
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy("🚩 श्री हनुमान जयंती", "हनुमान जयंती की हार्दिक शुभकामनाएं!", "संकट मोचन श्री हनुमान जी आपको शक्ति, साहस, बुद्धि और निडरता प्रदान करें।", "आपका अपना प्रतिष्ठान", "+91 98765 43210", "सदर बाज़ार, मुख्य रोड"),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy("🚩 Hanuman Jayanti", "Blessed Hanuman Jayanti!", "May Lord Hanuman bless you with boundless courage, strength, devotion, and peace.", "Your Shop & Family", "+91 98765 43210", "Main Market Road"),
                StudioLanguage.MARATHI to LocalizedTemplateCopy("🚩 हनुमान जयंती", "हनुमान जयंतीच्या मंगलमय शुभेच्छा!", "बजरंगबलीच्या कृपेने तुम्हाला उत्तम आरोग्य, धैर्य आणि यश लाभो.", "आपले स्नेही प्रतिष्ठान", "+91 98765 43210", "मुख्य बाजारपेठ"),
                StudioLanguage.GUJARATI to LocalizedTemplateCopy("🚩 હનુમાન જયંતી", "હનુમાન જયંતીની હાર્દિક શુભેચ્છાઓ!", "સંકટમોચન હનુમાનજી આપના પરિવારનું સદા રક્ષણ અને કલ્યાણ કરે.", "આપનું વિશ્વસનીય સ્ટોર", "+91 98765 43210", "મેઇન બજાર રોડ")
            )
        ),
        // Happy New Year
        PosterTemplate(
            id = "happy_new_year",
            category = TemplateCategory.FESTIVALS,
            emoji = "🎆",
            defaultThemeId = "neon_pop",
            defaultBackdrop = PosterBackdropStyle.FESTIVE_BANNER,
            galleryTags = setOf(GalleryFilterCategory.FESTIVALS, GalleryFilterCategory.GREETINGS, GalleryFilterCategory.SOCIAL_POSTS),
            searchKeywords = "new year nav varsh 2027 celebration wishes",
            copies = mapOf(
                StudioLanguage.HINDI to LocalizedTemplateCopy("🎆 नव वर्ष मंगलमय", "नए साल की हार्दिक शुभकामनाएं!", "नया वर्ष आपके और आपके परिवार के लिए नई उम्मीदें, सफलता और खुशियां लेकर आए।", "आपका अपना प्रतिष्ठान", "+91 98765 43210", "सदर बाज़ार, मुख्य रोड"),
                StudioLanguage.ENGLISH to LocalizedTemplateCopy("🎆 Happy New Year", "Wishing You a Bright New Year!", "Here is to fresh beginnings, good health, growing success, and cherished moments together!", "Your Shop & Family", "+91 98765 43210", "Main Market Road"),
                StudioLanguage.MARATHI to LocalizedTemplateCopy("🎆 नवीन वर्ष शुभेच्छा", "नवीन वर्षाच्या हार्दिक शुभेच्छा!", "हे नवे वर्ष तुमच्या आयुष्यात सुख, समृद्धि आणि उत्तम यश घेऊन येवो.", "आपले स्नेही प्रतिष्ठान", "+91 98765 43210", "मुख्य बाजारपेठ"),
                StudioLanguage.BENGALI to LocalizedTemplateCopy("🎆 শুভ নববর্ষ", "নতুন বছরের আন্তরিক শুভেচ্ছা!", "নতুন বছর আপনার জীবনে আনন্দ, সুস্বাস্থ্য ও সাফল্য বয়ে আনুক।", "আপনার বিশ্বস্ত প্রতিষ্ঠান", "+91 98765 43210", "মেইন মার্কেট রোড")
            )
        )
    )

    val list: List<PosterTemplate> = converted22Festivals + bonusFestivals
}
