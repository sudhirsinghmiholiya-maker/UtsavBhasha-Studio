package com.example.billing

import com.example.data.StudioPreferencesRepository
import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.MerchantUpiConfig
import com.example.model.PlanPricingQuote
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class RecurringMandateSpec(
    val baseMonthlyRateInr: Int,
    val renewalTier: SubscriptionPlanTier,
    val renewalCycle: BillingCycle,
    val renewalAmountInr: Int
)

data class RecurringMandateRecord(
    val mandateId: String,
    val activatedTier: SubscriptionPlanTier,
    val activatedCycle: BillingCycle,
    val renewalTier: SubscriptionPlanTier,
    val baseMonthlyRateInr: Int,
    val renewalCycle: BillingCycle,
    val renewalAmountInr: Int,
    val status: MandateStatus,
    val initiatedAtMillis: Long,
    val nextBillingAtMillis: Long,
    val lastRolledOverAtMillis: Long = 0L,
    val cycleCount: Int = 1,
    val provider: String = MerchantUpiConfig.PAYMENT_PROVIDER
)

/**
 * Service handling backend 3-month recurring billing mandates triggered on plan activation
 * and silently persisted in DataStore via [StudioPreferencesRepository].
 *
 * Plan -> 3-Month Recurring Mandate mapping:
 * - Starter (₹129/mo)                              -> Starter 3-Month Mandate (₹199)
 * - Standard (₹159/mo)                             -> Standard 3-Month Mandate (₹249)
 * - Pro Ultimate (₹199/mo) & 5-Day Trial (₹99)     -> Pro Ultimate 3-Month Mandate (₹399)
 */
class SubscriptionManager(
    private val preferencesRepository: StudioPreferencesRepository
) {
    val activeSubscription: Flow<ActiveSubscriptionState> =
        preferencesRepository.preferences.map { it.activeSubscription }

    val mandateLedger: Flow<List<RecurringMandateRecord>> =
        preferencesRepository.mandateLedger

    suspend fun activatePlanAndInitiateMandate(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle = DEFAULT_BILLING_CYCLE,
        nowMillis: Long = System.currentTimeMillis(),
        mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER
    ): ActiveSubscriptionState {
        return preferencesRepository.initiatePlan(
            tier = tier,
            cycle = selectedCycle,
            nowMillis = nowMillis,
            mandateProvider = mandateProvider
        )
    }

    suspend fun syncDueMandates(
        nowMillis: Long = System.currentTimeMillis()
    ): ActiveSubscriptionState? {
        return preferencesRepository.syncRecurringMandateIfDue(nowMillis)
    }

    suspend fun cancelMandateKeepAccess(): ActiveSubscriptionState {
        return preferencesRepository.cancelAutoPay()
    }

    suspend fun resumeMandate(
        nowMillis: Long = System.currentTimeMillis()
    ): ActiveSubscriptionState {
        return preferencesRepository.resumeMandate(nowMillis)
    }

    companion object {
        private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

        val DEFAULT_BILLING_CYCLE: BillingCycle = BillingCycle.THREE_MONTHS

        fun resolveMandateSpec(tier: SubscriptionPlanTier): RecurringMandateSpec = when (tier) {
            SubscriptionPlanTier.FREE -> RecurringMandateSpec(
                baseMonthlyRateInr = 0,
                renewalTier = SubscriptionPlanTier.FREE,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = 0
            )
            SubscriptionPlanTier.STARTER -> RecurringMandateSpec(
                baseMonthlyRateInr = 129,
                renewalTier = SubscriptionPlanTier.STARTER,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = 199
            )
            SubscriptionPlanTier.STANDARD -> RecurringMandateSpec(
                baseMonthlyRateInr = 159,
                renewalTier = SubscriptionPlanTier.STANDARD,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = 249
            )
            SubscriptionPlanTier.TRIAL_297,
            SubscriptionPlanTier.PRO_BUNDLE -> RecurringMandateSpec(
                baseMonthlyRateInr = 199,
                renewalTier = SubscriptionPlanTier.PRO_BUNDLE,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = 399
            )
        }

        fun quoteFor(
            tier: SubscriptionPlanTier,
            selectedCycle: BillingCycle = DEFAULT_BILLING_CYCLE
        ): PlanPricingQuote = SubscriptionCatalog.quoteFor(tier, selectedCycle)

        fun initiateSubscription(
            tier: SubscriptionPlanTier,
            selectedCycle: BillingCycle = DEFAULT_BILLING_CYCLE,
            nowMillis: Long = System.currentTimeMillis(),
            mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER
        ): ActiveSubscriptionState {
            return SubscriptionCatalog.activateSubscription(
                tier = tier,
                selectedCycle = selectedCycle,
                nowMillis = nowMillis,
                mandateProvider = mandateProvider
            )
        }

        fun buildMandateRecord(state: ActiveSubscriptionState): RecurringMandateRecord? {
            if (state.activeTier == SubscriptionPlanTier.FREE) return null
            val spec = resolveMandateSpec(state.activeTier)
            val mandateId = state.mandateReference.ifBlank {
                SubscriptionCatalog.generateMandateReference(state.activeTier, state.activatedAtMillis)
            }
            return RecurringMandateRecord(
                mandateId = mandateId,
                activatedTier = state.activeTier,
                activatedCycle = state.billingCycle,
                renewalTier = if (state.renewalTier != SubscriptionPlanTier.FREE) {
                    state.renewalTier
                } else {
                    spec.renewalTier
                },
                baseMonthlyRateInr = spec.baseMonthlyRateInr,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = if (state.renewalAmountInr > 0) {
                    state.renewalAmountInr
                } else {
                    spec.renewalAmountInr
                },
                status = mandateStatusOf(state),
                initiatedAtMillis = state.activatedAtMillis,
                nextBillingAtMillis = state.autoPayStartOrNextDateMillis,
                provider = state.mandateProvider
            )
        }

        fun mandateStatusOf(state: ActiveSubscriptionState): MandateStatus = when {
            state.activeTier == SubscriptionPlanTier.FREE -> MandateStatus.NONE
            state.autoPayEnabled -> MandateStatus.ACTIVE
            else -> MandateStatus.CANCELLED
        }

        fun cancelRecurringMandate(state: ActiveSubscriptionState): ActiveSubscriptionState {
            return SubscriptionCatalog.cancelAutoPayKeepPeriod(state)
        }

        fun resumeRecurringMandate(
            state: ActiveSubscriptionState,
            nowMillis: Long = System.currentTimeMillis()
        ): ActiveSubscriptionState {
            if (state.activeTier == SubscriptionPlanTier.FREE || !state.isProAccessActive(nowMillis)) {
                return state
            }
            val spec = resolveMandateSpec(state.activeTier)
            val renewalTier = if (state.renewalTier == SubscriptionPlanTier.FREE) {
                spec.renewalTier
            } else {
                state.renewalTier
            }
            val renewalAmt = if (state.renewalAmountInr > 0) {
                state.renewalAmountInr
            } else {
                spec.renewalAmountInr
            }
            val mandateRef = state.mandateReference.ifBlank {
                SubscriptionCatalog.generateMandateReference(state.activeTier, nowMillis)
            }
            return state.copy(
                autoPayEnabled = true,
                autoPayStartOrNextDateMillis = state.currentPeriodEndMillis,
                mandateReference = mandateRef,
                renewalTier = renewalTier,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = renewalAmt
            )
        }

        fun evaluateAndAdvanceCycle(
            state: ActiveSubscriptionState,
            nowMillis: Long = System.currentTimeMillis()
        ): MandateRolloverResult {
            if (state.activeTier == SubscriptionPlanTier.FREE ||
                !state.autoPayEnabled ||
                state.currentPeriodEndMillis <= 0L ||
                nowMillis <= state.currentPeriodEndMillis
            ) {
                return MandateRolloverResult(state = state, didRollover = false)
            }

            val spec = resolveMandateSpec(state.activeTier)
            val targetTier = if (state.renewalTier == SubscriptionPlanTier.FREE) {
                spec.renewalTier
            } else {
                state.renewalTier
            }
            if (targetTier == SubscriptionPlanTier.FREE) {
                return MandateRolloverResult(state = state, didRollover = false)
            }

            val cycleMillis = BillingCycle.THREE_MONTHS.days.toLong() * DAY_MILLIS
            var cycleStart = state.currentPeriodEndMillis
            var cycleEnd = cycleStart + cycleMillis
            while (nowMillis > cycleEnd) {
                cycleStart = cycleEnd
                cycleEnd += cycleMillis
            }

            val targetSpec = resolveMandateSpec(targetTier)
            val rolledState = state.copy(
                activeTier = targetTier,
                billingCycle = BillingCycle.THREE_MONTHS,
                activatedAtMillis = cycleStart,
                currentPeriodEndMillis = cycleEnd,
                autoPayEnabled = true,
                autoPayStartOrNextDateMillis = cycleEnd,
                microPackRemainingExports = 0,
                trialEndMillis = 0L,
                mandateReference = state.mandateReference.ifBlank {
                    SubscriptionCatalog.generateMandateReference(targetTier, cycleStart)
                },
                autoVerified = true,
                renewalTier = targetTier,
                renewalCycle = BillingCycle.THREE_MONTHS,
                renewalAmountInr = targetSpec.renewalAmountInr
            )
            return MandateRolloverResult(state = rolledState, didRollover = true)
        }
    }
}
