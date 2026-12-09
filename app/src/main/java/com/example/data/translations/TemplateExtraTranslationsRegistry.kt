package com.example.data.translations

import com.example.model.LocalizedTemplateCopy
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage

internal object TemplateExtraTranslationsRegistry {
    private val extraByTemplateId: Map<String, Map<StudioLanguage, LocalizedTemplateCopy>> by lazy {
        val merged = linkedMapOf<String, Map<StudioLanguage, LocalizedTemplateCopy>>()
        val sources = listOf(
            TemplateTranslationsCore1.entries,
            TemplateTranslationsCore2.entries,
            TemplateTranslationsBusinessShop.entries,
            TemplateTranslationsCelebrationInvites.entries,
            TemplateTranslationsCelebrationBhakti.entries,
            TemplateTranslationsGlobalPack.entries
        )
        for (source in sources) {
            for ((templateId, langMap) in source) {
                val existing = merged[templateId]
                merged[templateId] = if (existing == null) langMap else existing + langMap
            }
        }
        merged
    }

    fun enrich(templates: List<PosterTemplate>): List<PosterTemplate> =
        templates.map { template ->
            val extra = extraByTemplateId[template.id]
            if (extra.isNullOrEmpty()) {
                template
            } else {
                // Keep primary pack translations authoritative while filling every remaining language natively
                template.copy(copies = extra + template.copies)
            }
        }
}
