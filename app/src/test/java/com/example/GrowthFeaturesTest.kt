package com.example

import com.example.billing.OccasionReminderScheduler
import com.example.model.ActiveSubscriptionState
import com.example.model.PhotoShapeMode
import com.example.model.PosterDraft
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import com.example.ui.components.DailyFeedCatalog
import com.example.ui.components.DailyFeedCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GrowthFeaturesTest {

    @Test
    fun `daily feed catalog generates rotating Good Morning, Suvichar and Special Day cards`() {
        DailyFeedCategory.entries.forEach { category ->
            val itemDay0 = DailyFeedCatalog.feedItemFor(category, dayOfYear = 0)
            val itemDay1 = DailyFeedCatalog.feedItemFor(category, dayOfYear = 1)
            assertTrue(itemDay0.title.isNotBlank())
            assertTrue(itemDay0.message.isNotBlank())
            assertTrue(itemDay0.templateId.isNotBlank())
            assertTrue(itemDay0.title != itemDay1.title)
        }
    }

    @Test
    fun `golden photo frames and personalized customer price offer formatting work cleanly`() {
        assertEquals(PhotoShapeMode.GOLDEN_ROUND, PhotoShapeMode.fromId("golden_round"))
        assertEquals(PhotoShapeMode.GOLDEN_ORNAMENTAL, PhotoShapeMode.fromId("golden_ornament"))
        assertEquals(PhotoShapeMode.CIRCLE, PhotoShapeMode.fromId("unknown"))

        val draft = PosterDraft(
            templateId = "flash_sale_offer",
            category = TemplateCategory.BUSINESS,
            badge = "बंपर छूट",
            title = "त्योहार स्पेशल सेल",
            message = "आज ही आएं",
            ownerOrShopName = "शर्मा स्टोर",
            phone = "9876543210",
            addressOrTagline = "जयपुर",
            photoShapeMode = PhotoShapeMode.GOLDEN_ORNAMENTAL,
            recipientCustomerName = "रमेश वर्मा",
            originalPriceStrike = "₹499",
            offerPrice = "₹299",
            discountTag = "40% OFF"
        )

        assertTrue(draft.hasPriceOffer())
        assertEquals("₹499 → ₹299 (40% OFF)", draft.formattedPriceTag())
        assertEquals("रमेश वर्मा", draft.recipientCustomerName)
    }

    @Test
    fun `viral referral activates 3 days watermark-free Pro and ad-free access`() {
        val freeUser = ActiveSubscriptionState(activeTier = SubscriptionPlanTier.FREE)
        assertFalse(freeUser.isProAccessActive())
        assertFalse(freeUser.isReferralProActive())
        assertFalse(freeUser.isAdFreeActive())

        val rewarded = SubscriptionCatalog.activateReferralBonus(freeUser, days = 3)
        assertTrue(rewarded.isReferralProActive())
        assertTrue(rewarded.isProAccessActive())
        assertTrue(rewarded.isAdFreeActive())
        assertEquals(1, rewarded.referralSharesCount)

        // Sharing a second friend stacks +3 more days cleanly
        val rewardedTwice = SubscriptionCatalog.activateReferralBonus(rewarded, days = 3)
        assertEquals(2, rewardedTwice.referralSharesCount)
        assertTrue(rewardedTwice.referralBonusExpiryMillis > rewarded.referralBonusExpiryMillis)
    }

    @Test
    fun `2-day advance festival alert messages exist in OccasionReminderScheduler`() {
        val alert0 = OccasionReminderScheduler.pickReminderMessage(0)
        assertTrue(alert0.isTwoDayAdvance)
        assertTrue(alert0.title.contains("2 दिन"))
        assertTrue(alert0.templateId.isNotBlank())
    }
}
