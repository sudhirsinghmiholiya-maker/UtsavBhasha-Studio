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
        val seasonalIds = when (monthZeroBased) {
            Calendar.JANUARY -> listOf("makar_sankranti", "pongal", "lohri", "republic_day", "basant_panchami")
            Calendar.FEBRUARY -> listOf("basant_panchami", "maha_shivratri", "engagement_ring_invite", "shubh_vivah_invite")
            Calendar.MARCH -> listOf("holi", "ugadi_gudi_padwa", "ram_navami", "mahavir_jayanti")
            Calendar.APRIL -> listOf("baisakhi", "hanuman_jayanti", "eid", "akshaya_tritiya_promo" to "jewellery_festive_offer")
            Calendar.MAY -> listOf("buddha_purnima", "shubh_vivah_invite", "engagement_ring_invite", "coaching_admission_open")
            Calendar.JUNE -> listOf("rath_yatra", "guru_purnima", "coaching_admission_open", "mahadev_bhakti_morning")
            Calendar.JULY -> listOf("guru_purnima", "mahadev_bhakti_morning", "raksha_bandhan", "independence_day")
            Calendar.AUGUST -> listOf("raksha_bandhan", "independence_day", "janmashtami", "ganesh_chaturthi")
            Calendar.SEPTEMBER -> listOf("ganesh_chaturthi", "onam", "navratri", "garments_fashion_sale")
            Calendar.OCTOBER -> listOf("navratri", "dussehra", "karwa_chauth", "dhanteras", "diwali")
            Calendar.NOVEMBER -> listOf("diwali", "bhai_dooj", "chhath_puja", "guru_nanak_jayanti", "shubh_vivah_invite")
            else -> listOf("christmas", "happy_new_year", "engagement_ring_invite", "shubh_vivah_invite", "anniversary_party_invite")
        }

        val resolvedIds = seasonalIds.map { entry ->
            when (entry) {
                is String -> entry
                is Pair<*, *> -> entry.second as String
                else -> "diwali"
            }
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
                if (language == StudioLanguage.ENGLISH) "Seasonal Pick" else "सीज़न स्पेशल"
            } else {
                if (language == StudioLanguage.ENGLISH) "Popular" else "लोकप्रिय"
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
}
