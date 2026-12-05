package com.example.billing

import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.PlanPricingQuote
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier

enum class MandateStatus {
    NONE,
    ACTIVE,
    CANCELLED
}

data class MandateRolloverResult(
    val state: ActiveSubscriptionState,
    val didRollover: Boolean
)

/**
 * Silent backend manager for recurring 3-month subscription mandates.
 *
 * Handles:
 * - Defaulting recurring billing to 3 months (BillingCycle.THREE_MONTHS)
 * - Exact tier pricing: Starter (₹49/mo, ₹129/3m, ₹399/1y), Standard (₹99/mo, ₹249/3m, ₹799/1y),
 *   Pro Bundle (₹199/mo, ₹399/3m, ₹1,199/1y), Micro-Pack (₹9 -> 3m Starter ₹129),
 *   5-Day Trial (₹0 -> 3m Standard ₹249)
 * - Silent cycle advancement when an initial pack/trial/billing period completes
 * - Non-destructive mandate cancellation preserving the paid/trial period until expiry
 */
object AutoPaySubscriptionManager {

    val defaultBillingCycle: BillingCycle = SubscriptionManager.DEFAULT_BILLING_CYCLE

    fun defaultRenewalTierFor(tier: SubscriptionPlanTier): SubscriptionPlanTier =
        SubscriptionManager.resolveMandateSpec(tier).renewalTier

    fun defaultRenewalAmountFor(tier: SubscriptionPlanTier): Int =
        SubscriptionManager.resolveMandateSpec(tier).renewalAmountInr

    fun quoteFor(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle = defaultBillingCycle
    ): PlanPricingQuote = SubscriptionManager.quoteFor(tier, selectedCycle)

    fun initiateSubscription(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle = defaultBillingCycle,
        nowMillis: Long = System.currentTimeMillis(),
        mandateProvider: String = "UPI / PhonePe"
    ): ActiveSubscriptionState = SubscriptionManager.initiateSubscription(
        tier = tier,
        selectedCycle = selectedCycle,
        nowMillis = nowMillis,
        mandateProvider = mandateProvider
    )

    fun mandateStatusOf(state: ActiveSubscriptionState): MandateStatus =
        SubscriptionManager.mandateStatusOf(state)

    fun cancelRecurringMandate(state: ActiveSubscriptionState): ActiveSubscriptionState =
        SubscriptionManager.cancelRecurringMandate(state)

    fun resumeRecurringMandate(
        state: ActiveSubscriptionState,
        nowMillis: Long = System.currentTimeMillis()
    ): ActiveSubscriptionState = SubscriptionManager.resumeRecurringMandate(state, nowMillis)

    fun evaluateAndAdvanceCycle(
        state: ActiveSubscriptionState,
        nowMillis: Long = System.currentTimeMillis()
    ): MandateRolloverResult = SubscriptionManager.evaluateAndAdvanceCycle(state, nowMillis)
}
