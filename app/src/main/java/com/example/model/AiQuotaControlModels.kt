package com.example.model

/**
 * Live Admin-configurable AI quota, Rewarded Ad bonus & fair-use safety cap policy.
 * Stored compactly inside `AdminGlobalConfigState.extraFlagsJson` under key `"aiQ"`.
 */
data class AiQuotaControlConfig(
    val freeDailyTextLimit: Int = DEFAULT_FREE_DAILY_TEXT_LIMIT,
    val adRewardTextBonus: Int = DEFAULT_AD_REWARD_TEXT_BONUS,
    val freeBgImageLocked: Boolean = true,
    val paidDailyTextCap: Int = DEFAULT_PAID_DAILY_TEXT_CAP,
    val paidDailyImageCap: Int = DEFAULT_PAID_DAILY_IMAGE_CAP
) {
    fun sanitized(): AiQuotaControlConfig = copy(
        freeDailyTextLimit = freeDailyTextLimit.coerceIn(0, 20),
        adRewardTextBonus = adRewardTextBonus.coerceIn(1, 5),
        paidDailyTextCap = paidDailyTextCap.coerceIn(10, 500),
        paidDailyImageCap = paidDailyImageCap.coerceIn(1, 100)
    )

    fun encodeCompact(): String {
        val s = sanitized()
        return "${s.freeDailyTextLimit}|${s.adRewardTextBonus}|${if (s.freeBgImageLocked) 1 else 0}|${s.paidDailyTextCap}|${s.paidDailyImageCap}"
    }

    companion object {
        const val DEFAULT_FREE_DAILY_TEXT_LIMIT = 2
        const val DEFAULT_AD_REWARD_TEXT_BONUS = 1
        const val DEFAULT_PAID_DAILY_TEXT_CAP = 100
        const val DEFAULT_PAID_DAILY_IMAGE_CAP = 20

        val DEFAULT = AiQuotaControlConfig()

        fun decodeCompact(raw: String?): AiQuotaControlConfig {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isBlank()) return DEFAULT
            val parts = trimmed.split('|')
            if (parts.size < 5) return DEFAULT
            return AiQuotaControlConfig(
                freeDailyTextLimit = parts[0].toIntOrNull() ?: DEFAULT_FREE_DAILY_TEXT_LIMIT,
                adRewardTextBonus = parts[1].toIntOrNull() ?: DEFAULT_AD_REWARD_TEXT_BONUS,
                freeBgImageLocked = parts[2] != "0",
                paidDailyTextCap = parts[3].toIntOrNull() ?: DEFAULT_PAID_DAILY_TEXT_CAP,
                paidDailyImageCap = parts[4].toIntOrNull() ?: DEFAULT_PAID_DAILY_IMAGE_CAP
            ).sanitized()
        }
    }
}

sealed interface AiUsageCheckResult {
    data object Allowed : AiUsageCheckResult
    data class NeedsRewardedAdOrUpgrade(val bonusPerAd: Int, val freeLimit: Int) : AiUsageCheckResult
    data object BgImageLockedForFree : AiUsageCheckResult
    data class FairUseCapReached(val cap: Int, val isImage: Boolean) : AiUsageCheckResult
}

data class AiDailyUsageSnapshot(
    val dateKey: String,
    val freeTextUsed: Int = 0,
    val freeAdBonusEarned: Int = 0,
    val paidTextUsed: Int = 0,
    val paidImageUsed: Int = 0
) {
    fun freeTextTotalAllowed(config: AiQuotaControlConfig): Int =
        config.freeDailyTextLimit + freeAdBonusEarned

    fun freeTextRemaining(config: AiQuotaControlConfig): Int =
        (freeTextTotalAllowed(config) - freeTextUsed).coerceAtLeast(0)

    fun paidTextRemaining(config: AiQuotaControlConfig): Int =
        (config.paidDailyTextCap - paidTextUsed).coerceAtLeast(0)

    fun paidImageRemaining(config: AiQuotaControlConfig): Int =
        (config.paidDailyImageCap - paidImageUsed).coerceAtLeast(0)
}

object AiQuotaDecisionEngine {
    fun checkTextUsage(
        isPaidOrOperator: Boolean,
        isVerifiedAdmin: Boolean,
        config: AiQuotaControlConfig,
        usage: AiDailyUsageSnapshot
    ): AiUsageCheckResult {
        if (isVerifiedAdmin) return AiUsageCheckResult.Allowed
        val safe = config.sanitized()
        return if (isPaidOrOperator) {
            if (usage.paidTextUsed < safe.paidDailyTextCap) AiUsageCheckResult.Allowed
            else AiUsageCheckResult.FairUseCapReached(cap = safe.paidDailyTextCap, isImage = false)
        } else {
            if (usage.freeTextRemaining(safe) > 0) AiUsageCheckResult.Allowed
            else AiUsageCheckResult.NeedsRewardedAdOrUpgrade(
                bonusPerAd = safe.adRewardTextBonus,
                freeLimit = safe.freeDailyTextLimit
            )
        }
    }

    fun checkBgImageUsage(
        isPaidOrOperator: Boolean,
        isVerifiedAdmin: Boolean,
        config: AiQuotaControlConfig,
        usage: AiDailyUsageSnapshot
    ): AiUsageCheckResult {
        if (isVerifiedAdmin) return AiUsageCheckResult.Allowed
        val safe = config.sanitized()
        if (!isPaidOrOperator && safe.freeBgImageLocked) {
            return AiUsageCheckResult.BgImageLockedForFree
        }
        return if (usage.paidImageUsed < safe.paidDailyImageCap) {
            AiUsageCheckResult.Allowed
        } else {
            AiUsageCheckResult.FairUseCapReached(cap = safe.paidDailyImageCap, isImage = true)
        }
    }
}
