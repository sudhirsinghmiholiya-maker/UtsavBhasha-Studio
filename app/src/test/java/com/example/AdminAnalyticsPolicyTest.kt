package com.example

import com.example.model.AdminAccessPolicy
import com.example.model.CompetitorSuperiorityCatalog
import com.example.model.StudioLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminAnalyticsPolicyTest {

    @Test
    fun `verified Admin Gmail gate strictly requires exact email and email_verified true`() {
        assertTrue(
            AdminAccessPolicy.isVerifiedAdmin(
                email = "sudhirsinghmiholiya@gmail.com",
                isEmailVerified = true
            )
        )
        assertTrue(
            AdminAccessPolicy.isVerifiedAdmin(
                email = "  SudhirSinghMiholiya@GMAIL.com ",
                isEmailVerified = true
            )
        )
        assertFalse(
            AdminAccessPolicy.isVerifiedAdmin(
                email = "sudhirsinghmiholiya@gmail.com",
                isEmailVerified = false
            )
        )
        assertFalse(
            AdminAccessPolicy.isVerifiedAdmin(
                email = "otheruser@gmail.com",
                isEmailVerified = true
            )
        )
        assertFalse(
            AdminAccessPolicy.isVerifiedAdmin(
                email = null,
                isEmailVerified = true
            )
        )
        assertFalse(
            AdminAccessPolicy.isVerifiedAdmin(
                email = "",
                isEmailVerified = false
            )
        )
    }

    @Test
    fun `12 Indian languages superiority metrics cover all 12 core languages and show clear lead`() {
        val coreLanguages = CompetitorSuperiorityCatalog.twelveCoreIndianLanguages
        assertEquals(12, coreLanguages.size)
        assertEquals(
            listOf(
                StudioLanguage.HINDI,
                StudioLanguage.ENGLISH,
                StudioLanguage.MARATHI,
                StudioLanguage.BENGALI,
                StudioLanguage.TAMIL,
                StudioLanguage.TELUGU,
                StudioLanguage.GUJARATI,
                StudioLanguage.KANNADA,
                StudioLanguage.MALAYALAM,
                StudioLanguage.PUNJABI,
                StudioLanguage.ODIA,
                StudioLanguage.ASSAMESE
            ),
            coreLanguages
        )

        val metrics = CompetitorSuperiorityCatalog.twelveLanguageMetrics(totalTemplates = 83)
        assertEquals(12, metrics.size)
        assertEquals(coreLanguages, metrics.map { it.language })
        metrics.forEach { metric ->
            assertEquals(83, metric.templatesCount)
            assertTrue("Expected non-blank script for ${metric.language}", metric.scriptName.isNotBlank())
            assertTrue("Expected non-blank keyAdvantage for ${metric.language}", metric.keyAdvantage.isNotBlank())
            assertTrue(
                "Expected UtsavBhasha Studio to lead competitors in ${metric.language}",
                metric.superiorityLeadPoints > 0
            )
        }

        val summary = CompetitorSuperiorityCatalog.summarize(metrics)
        assertEquals(12, summary.totalLanguagesCompared)
        assertEquals(83, summary.templatesPerLanguage)
        assertTrue(summary.utsavAvg > summary.craftoAvg)
        assertTrue(summary.utsavAvg > summary.adBanaoAvg)
        assertTrue(summary.utsavAvg > summary.canvaAvg)
        assertEquals(8, CompetitorSuperiorityCatalog.featureMatrix.size)
    }
}
