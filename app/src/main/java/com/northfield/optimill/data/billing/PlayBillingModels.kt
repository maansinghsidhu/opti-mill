package com.northfield.optimill.data.billing

enum class AppTier {
    FREE,
    PRO,
}

enum class ProPlanType(
    val productId: String,
    val fallbackPrice: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean,
) {
    MONTHLY("optimill_pro_monthly", "$3.99/mo", isSubscription = true, isBestValue = false),
    YEARLY("optimill_pro_yearly", "$24.99/yr", isSubscription = true, isBestValue = true),
    LIFETIME("optimill_pro_lifetime", "$49.99", isSubscription = false, isBestValue = false),
}

data class ProOfferUi(
    val planType: ProPlanType,
    val formattedPrice: String,
    val isAvailableFromPlay: Boolean,
)

data class BillingState(
    val activeTier: AppTier = AppTier.FREE,
    val hasLivePlayPurchase: Boolean = false,
    val isDebugPreviewActive: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isStoreConnected: Boolean = false,
    val offers: List<ProOfferUi> = ProPlanType.entries.map {
        ProOfferUi(planType = it, formattedPrice = it.fallbackPrice, isAvailableFromPlay = false)
    },
    val statusMessage: String = "",
)

object BillingEntitlementEvaluator {
    data class PurchaseSnapshot(
        val productIds: List<String>,
        val isPurchased: Boolean,
        val isPending: Boolean,
    )

    fun evaluate(
        purchases: List<PurchaseSnapshot>,
        debugPreviewEnabled: Boolean,
    ): Pair<Boolean, Boolean> {
        val validIds = ProPlanType.entries.map { it.productId }.toSet()
        val matching = purchases.filter { snap -> snap.productIds.any { it in validIds } }
        val hasConfirmed = matching.any { it.isPurchased }
        val hasPending = matching.any { it.isPending }
        val isPro = hasConfirmed || debugPreviewEnabled
        return isPro to hasPending
    }
}
