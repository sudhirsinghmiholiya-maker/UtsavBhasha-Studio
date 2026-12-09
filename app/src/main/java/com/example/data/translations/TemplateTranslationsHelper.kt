package com.example.data.translations

import com.example.data.AllFestivalsTemplatePack
import com.example.model.LocalizedTemplateCopy
import com.example.model.StudioLanguage

internal fun tCopy(
    lang: StudioLanguage,
    badge: String,
    title: String,
    message: String,
    phone: String = "+91 98765 43210",
    name: String? = null,
    address: String? = null
): Pair<StudioLanguage, LocalizedTemplateCopy> {
    val (shopName, shopAddr) = AllFestivalsTemplatePack.defaultShopByLang[lang]
        ?: ("UtsavBhasha Studio" to "Main Market Road")
    return lang to LocalizedTemplateCopy(
        badge = badge,
        title = title,
        message = message,
        defaultName = name ?: shopName,
        defaultPhone = phone,
        defaultAddress = address ?: shopAddr
    )
}
