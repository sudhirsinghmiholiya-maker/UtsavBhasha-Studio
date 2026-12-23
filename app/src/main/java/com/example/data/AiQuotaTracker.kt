package com.example.data

import android.content.Context
import com.example.model.AiDailyUsageSnapshot
import com.example.model.AiDesignerQuotaPolicy

/**
 * Lightweight, synchronous daily AI usage tracker backed by SharedPreferences.
 * Automatically resets counters on each new local calendar date (`yyyy-MM-dd`).
 */
object AiQuotaTracker {
    private const val PREFS_NAME = "utsav_ai_quota_tracker"
    private const val KEY_DATE = "date_key"
    private const val KEY_FREE_TEXT_USED = "free_text_used"
    private const val KEY_FREE_AD_BONUS = "free_ad_bonus"
    private const val KEY_PAID_TEXT_USED = "paid_text_used"
    private const val KEY_PAID_IMAGE_USED = "paid_image_used"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun snapshot(
        context: Context,
        todayKey: String = AiDesignerQuotaPolicy.todayKey()
    ): AiDailyUsageSnapshot {
        val p = prefs(context)
        val savedDate = p.getString(KEY_DATE, "").orEmpty()
        if (savedDate != todayKey) {
            return AiDailyUsageSnapshot(dateKey = todayKey)
        }
        return AiDailyUsageSnapshot(
            dateKey = todayKey,
            freeTextUsed = p.getInt(KEY_FREE_TEXT_USED, 0).coerceAtLeast(0),
            freeAdBonusEarned = p.getInt(KEY_FREE_AD_BONUS, 0).coerceAtLeast(0),
            paidTextUsed = p.getInt(KEY_PAID_TEXT_USED, 0).coerceAtLeast(0),
            paidImageUsed = p.getInt(KEY_PAID_IMAGE_USED, 0).coerceAtLeast(0)
        )
    }

    fun recordTextUsage(context: Context, isPaidOrOperator: Boolean): AiDailyUsageSnapshot {
        val today = AiDesignerQuotaPolicy.todayKey()
        val current = snapshot(context, today)
        val updated = if (isPaidOrOperator) {
            current.copy(paidTextUsed = current.paidTextUsed + 1)
        } else {
            current.copy(freeTextUsed = current.freeTextUsed + 1)
        }
        persist(context, updated)
        return updated
    }

    fun recordImageUsage(context: Context): AiDailyUsageSnapshot {
        val today = AiDesignerQuotaPolicy.todayKey()
        val current = snapshot(context, today)
        val updated = current.copy(paidImageUsed = current.paidImageUsed + 1)
        persist(context, updated)
        return updated
    }

    fun grantAdRewardBonus(context: Context, bonusCount: Int): AiDailyUsageSnapshot {
        val today = AiDesignerQuotaPolicy.todayKey()
        val current = snapshot(context, today)
        val safeBonus = bonusCount.coerceIn(1, 5)
        val updated = current.copy(freeAdBonusEarned = current.freeAdBonusEarned + safeBonus)
        persist(context, updated)
        return updated
    }

    private fun persist(context: Context, snap: AiDailyUsageSnapshot) {
        prefs(context).edit()
            .putString(KEY_DATE, snap.dateKey)
            .putInt(KEY_FREE_TEXT_USED, snap.freeTextUsed)
            .putInt(KEY_FREE_AD_BONUS, snap.freeAdBonusEarned)
            .putInt(KEY_PAID_TEXT_USED, snap.paidTextUsed)
            .putInt(KEY_PAID_IMAGE_USED, snap.paidImageUsed)
            .apply()
    }
}
