package com.example.data

import com.example.model.PosterDraft
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory

object TemplateCatalog {
    val allTemplates: List<PosterTemplate> =
        GreetingTemplates.list + FestivalTemplates.list + BusinessAndInviteTemplates.list

    fun templatesFor(category: TemplateCategory?): List<PosterTemplate> =
        if (category == null) allTemplates else allTemplates.filter { it.category == category }

    fun findById(id: String): PosterTemplate =
        allTemplates.firstOrNull { it.id == id } ?: allTemplates.first()

    fun createDraftFromTemplate(
        template: PosterTemplate,
        language: StudioLanguage,
        savedName: String,
        savedPhone: String,
        savedAddress: String,
        savedLogoUri: String?,
        isProUnlocked: Boolean
    ): PosterDraft {
        val copy = template.copyFor(language)
        return PosterDraft(
            templateId = template.id,
            category = template.category,
            badge = copy.badge,
            title = copy.title,
            message = copy.message,
            ownerOrShopName = savedName.ifBlank { copy.defaultName },
            phone = savedPhone.ifBlank { copy.defaultPhone },
            addressOrTagline = savedAddress.ifBlank { copy.defaultAddress },
            photoUri = savedLogoUri,
            themeId = template.defaultThemeId,
            backdropStyle = template.defaultBackdrop,
            showWatermark = !isProUnlocked
        )
    }
}
