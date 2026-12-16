package com.example.data

import com.example.model.StudioLanguage
import java.util.Calendar

data class UpcomingOccasionItem(
    val id: String,
    val templateId: String,
    val emoji: String,
    val title: String,
    val tag: String
)

object UpcomingFestivalCalendar {

    fun occasionsFor(
        language: StudioLanguage,
        monthZeroBased: Int = Calendar.getInstance().get(Calendar.MONTH)
    ): List<UpcomingOccasionItem> {
        val resolvedIds: List<String> = when (monthZeroBased) {
            Calendar.JANUARY -> listOf("makar_sankranti", "pongal", "lohri", "republic_day", "basant_panchami")
            Calendar.FEBRUARY -> listOf("basant_panchami", "maha_shivratri", "engagement_ring_invite", "shubh_vivah_invite")
            Calendar.MARCH -> listOf("holi", "ugadi_gudi_padwa", "ram_navami", "mahavir_jayanti")
            Calendar.APRIL -> listOf("baisakhi", "hanuman_jayanti", "eid", "jewellery_festive_offer")
            Calendar.MAY -> listOf("buddha_purnima", "shubh_vivah_invite", "engagement_ring_invite", "coaching_admission_open")
            Calendar.JUNE -> listOf("rath_yatra", "guru_purnima", "coaching_admission_open", "mahadev_bhakti_morning")
            Calendar.JULY -> listOf("guru_purnima", "mahadev_bhakti_morning", "raksha_bandhan", "independence_day")
            Calendar.AUGUST -> listOf("raksha_bandhan", "independence_day", "janmashtami", "ganesh_chaturthi")
            Calendar.SEPTEMBER -> listOf("ganesh_chaturthi", "onam", "navratri", "garments_fashion_sale")
            Calendar.OCTOBER -> listOf("navratri", "dussehra", "karwa_chauth", "dhanteras", "diwali")
            Calendar.NOVEMBER -> listOf("diwali", "bhai_dooj", "chhath_puja", "guru_nanak_jayanti", "shubh_vivah_invite")
            else -> listOf("christmas", "happy_new_year", "engagement_ring_invite", "shubh_vivah_invite", "anniversary_party_invite")
        }

        // Always keep core life-event & business crowd-favorites easily reachable right beside festivals
        val combinedIds = (resolvedIds + listOf(
            "engagement_ring_invite",
            "shubh_vivah_invite",
            "anniversary_romantic_wish",
            "anniversary_party_invite",
            "mahadev_bhakti_morning",
            "flash_sale_offer"
        )).distinct()

        return combinedIds.map { id ->
            val template = TemplateCatalog.findById(id)
            val copy = template.copyFor(language)
            val seasonTag = if (id in resolvedIds) {
                seasonalTagFor(language)
            } else {
                popularTagFor(language)
            }
            UpcomingOccasionItem(
                id = id,
                templateId = template.id,
                emoji = template.emoji,
                title = copy.badge,
                tag = seasonTag
            )
        }
    }

    private fun seasonalTagFor(language: StudioLanguage): String = when (language) {
        StudioLanguage.HINDI -> "सीज़न स्पेशल"
        StudioLanguage.MARATHI -> "हंगामी खास"
        StudioLanguage.BENGALI -> "মৌসুমি বিশেষ"
        StudioLanguage.TAMIL -> "சீசன் சிறப்பு"
        StudioLanguage.TELUGU -> "సీజన్ స్పెషల్"
        StudioLanguage.GUJARATI -> "સીઝન સ્પેશિયલ"
        StudioLanguage.KANNADA -> "ಸೀಸನ್ ವಿಶೇಷ"
        StudioLanguage.MALAYALAM -> "സീസൺ സ്പെഷ്യൽ"
        StudioLanguage.PUNJABI -> "ਸੀਜ਼ਨ ਸਪੈਸ਼ਲ"
        StudioLanguage.ODIA -> "ଋତୁ ସ୍ପେଶାଲ୍"
        StudioLanguage.ASSAMESE -> "বতৰ বিশেষ"
        StudioLanguage.ENGLISH -> "Seasonal Pick"
        StudioLanguage.SPANISH -> "De Temporada"
        StudioLanguage.ARABIC -> "مختار للموسم"
        StudioLanguage.FRENCH -> "Sélection Saison"
        StudioLanguage.PORTUGUESE -> "Destaque Sazonal"
        StudioLanguage.GERMAN -> "Saison-Tipp"
        StudioLanguage.ITALIAN -> "Scelta Stagionale"
        StudioLanguage.RUSSIAN -> "Выбор Сезона"
        StudioLanguage.TURKISH -> "Sezon Seçimi"
        StudioLanguage.CHINESE -> "当季精选"
        StudioLanguage.JAPANESE -> "季節のおすすめ"
        StudioLanguage.KOREAN -> "시즌 추천"
        StudioLanguage.INDONESIAN -> "Pilihan Musiman"
        StudioLanguage.MALAY -> "Pilihan Musim"
        StudioLanguage.THAI -> "แนะนำตามฤดูกาล"
        StudioLanguage.VIETNAMESE -> "Gợi Ý Theo Mùa"
    }

    private fun popularTagFor(language: StudioLanguage): String = when (language) {
        StudioLanguage.HINDI -> "लोकप्रिय"
        StudioLanguage.MARATHI -> "लोकप्रिय"
        StudioLanguage.BENGALI -> "জনপ্রিয়"
        StudioLanguage.TAMIL -> "பிரபலம்"
        StudioLanguage.TELUGU -> "పాపులర్"
        StudioLanguage.GUJARATI -> "લોકપ્રિય"
        StudioLanguage.KANNADA -> "ಜನಪ್ರಿಯ"
        StudioLanguage.MALAYALAM -> "ജനപ്രിയം"
        StudioLanguage.PUNJABI -> "ਲੋਕਪ੍ਰਿਯ"
        StudioLanguage.ODIA -> "ଲୋକପ୍ରିୟ"
        StudioLanguage.ASSAMESE -> "জনপ্ৰিয়"
        StudioLanguage.ENGLISH -> "Popular"
        StudioLanguage.SPANISH -> "Popular"
        StudioLanguage.ARABIC -> "شائع"
        StudioLanguage.FRENCH -> "Populaire"
        StudioLanguage.PORTUGUESE -> "Popular"
        StudioLanguage.GERMAN -> "Beliebt"
        StudioLanguage.ITALIAN -> "Popolare"
        StudioLanguage.RUSSIAN -> "Популярное"
        StudioLanguage.TURKISH -> "Popüler"
        StudioLanguage.CHINESE -> "热门"
        StudioLanguage.JAPANESE -> "人気"
        StudioLanguage.KOREAN -> "인기"
        StudioLanguage.INDONESIAN -> "Populer"
        StudioLanguage.MALAY -> "Popular"
        StudioLanguage.THAI -> "ยอดนิยม"
        StudioLanguage.VIETNAMESE -> "Phổ Biến"
    }

    /**
     * Builds 5 distinct IndianQuickPresets IDs for a 1-tap Weekly 5-Poster Pack:
     * 1) Daily Suvichar / Good Morning, 2) Work / Bhakti Motivation,
     * 3) Seasonal Festival wish, 4) Business / Shop Offer matched to businessType,
     * 5) Second promotional or celebration poster.
     */
    fun buildWeeklyAutoPackIds(
        businessType: com.example.model.ShopBusinessType = com.example.model.ShopBusinessType.GENERAL,
        monthZeroBased: Int = Calendar.getInstance().get(Calendar.MONTH)
    ): List<String> {
        val seasonalFestivalId = when (monthZeroBased) {
            Calendar.JANUARY -> "makar_sankranti"
            Calendar.FEBRUARY, Calendar.MARCH -> "holi"
            Calendar.APRIL -> "eid_ul_fitr"
            Calendar.MAY, Calendar.JUNE, Calendar.JULY -> "raksha_bandhan"
            Calendar.AUGUST -> "ganesh_chaturthi"
            Calendar.SEPTEMBER -> "navratri"
            Calendar.OCTOBER, Calendar.NOVEMBER -> "diwali"
            else -> "christmas"
        }

        val shopOfferPrimary = when (businessType) {
            com.example.model.ShopBusinessType.KIRANA,
            com.example.model.ShopBusinessType.SWEETS,
            com.example.model.ShopBusinessType.MEDICAL,
            com.example.model.ShopBusinessType.RESTAURANT -> "shop_free_delivery"
            com.example.model.ShopBusinessType.CLOTHING,
            com.example.model.ShopBusinessType.JEWELLERY,
            com.example.model.ShopBusinessType.SALON -> "shop_new_arrival"
            else -> "shop_mega_sale"
        }

        val candidates = listOf(
            "mot_shubh_prabhat",
            "mot_karma_success",
            seasonalFestivalId,
            shopOfferPrimary,
            "shop_mega_sale",
            "shop_new_arrival",
            "invite_grand_opening"
        )
        return candidates.distinct().take(5)
    }
}
