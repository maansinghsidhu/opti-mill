package com.northfield.optimill.data.billing

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingEntitlementEvaluatorTest {
    @Test
    fun `pending purchase does not unlock pro entitlement`() {
        val (isPro, isPending) = BillingEntitlementEvaluator.evaluate(
            purchases = listOf(
                BillingEntitlementEvaluator.PurchaseSnapshot(
                    productIds = listOf(ProPlanType.YEARLY.productId),
                    isPurchased = false,
                    isPending = true,
                ),
            ),
            debugPreviewEnabled = false,
        )
        assertFalse(isPro)
        assertTrue(isPending)
    }

    @Test
    fun `confirmed play purchase or debug preview unlocks pro`() {
        val (livePro, _) = BillingEntitlementEvaluator.evaluate(
            purchases = listOf(
                BillingEntitlementEvaluator.PurchaseSnapshot(
                    productIds = listOf(ProPlanType.LIFETIME.productId),
                    isPurchased = true,
                    isPending = false,
                ),
            ),
            debugPreviewEnabled = false,
        )
        assertTrue(livePro)

        val (previewPro, _) = BillingEntitlementEvaluator.evaluate(
            purchases = emptyList(),
            debugPreviewEnabled = true,
        )
        assertTrue(previewPro)
    }

    @Test
    fun `unknown product id never grants entitlement`() {
        val (isPro, isPending) = BillingEntitlementEvaluator.evaluate(
            purchases = listOf(
                BillingEntitlementEvaluator.PurchaseSnapshot(
                    productIds = listOf("unrelated_sku"),
                    isPurchased = true,
                    isPending = false,
                ),
            ),
            debugPreviewEnabled = false,
        )
        assertFalse(isPro)
        assertFalse(isPending)
    }
}
