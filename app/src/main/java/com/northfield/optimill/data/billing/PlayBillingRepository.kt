package com.northfield.optimill.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PlayBillingRepository(context: Context) {
    private val appContext = context.applicationContext
    private val mutableState = MutableStateFlow(BillingState())
    val state: StateFlow<BillingState> = mutableState.asStateFlow()

    private val cachedProducts = mutableMapOf<String, ProductDetails>()
    private var debugPreviewEnabled: Boolean = false
    private var lastConfirmedPlayPurchase: Boolean = false
    private var lastPendingPlayPurchase: Boolean = false

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutableState.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                mutableState.update {
                    it.copy(statusMessage = billingResult.debugMessage.ifBlank { "Play Store unavailable." })
                }
            }
        }
    }

    private var billingClient: BillingClient? = null

    fun initialize() {
        if (billingClient != null) return
        runCatching {
            val client = BillingClient.newBuilder(appContext)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .enablePrepaidPlans()
                        .build(),
                )
                .build()
            billingClient = client
            startConnection(client)
        }
    }

    private fun startConnection(client: BillingClient) {
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        mutableState.update { it.copy(isStoreConnected = true) }
                        queryCatalog()
                        refreshPurchases()
                    } else {
                        mutableState.update { it.copy(isStoreConnected = false) }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    mutableState.update { it.copy(isStoreConnected = false) }
                }
            },
        )
    }

    fun setDebugPreviewEnabled(enabled: Boolean) {
        debugPreviewEnabled = enabled
        recomputeTier()
    }

    fun refreshPurchases() {
        val client = billingClient
        if (client == null) {
            initialize()
            return
        }
        if (!client.isReady) {
            startConnection(client)
            return
        }
        val collected = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        client.queryPurchasesAsync(subsParams) { subsResult, subsList ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(subsList)
            }
            val inAppParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            client.queryPurchasesAsync(inAppParams) { inAppResult, inAppList ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected.addAll(inAppList)
                }
                handlePurchases(collected)
            }
        }
    }

    fun restorePurchases() {
        refreshPurchases()
        mutableState.update {
            it.copy(statusMessage = "Checked Google Play entitlements.")
        }
    }

    fun launchPurchase(activity: Activity, planType: ProPlanType) {
        val client = billingClient
        val details = cachedProducts[planType.productId]
        if (client == null || !client.isReady || details == null) {
            mutableState.update {
                it.copy(
                    statusMessage = "Google Play Billing product unavailable offline. " +
                        "Use Test Pro Preview in Lab Settings for offline verification.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (planType.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        client.launchBillingFlow(activity, flowParams)
    }

    private fun queryCatalog() {
        val client = billingClient ?: return
        val subsProducts = ProPlanType.entries
            .filter { it.isSubscription }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }
        if (subsProducts.isNotEmpty()) {
            val subsParams = QueryProductDetailsParams.newBuilder()
                .setProductList(subsProducts)
                .build()
            client.queryProductDetailsAsync(subsParams) { result, detailsResult ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    detailsResult.productDetailsList.forEach { cachedProducts[it.productId] = it }
                    updateOffersFromCache()
                }
            }
        }

        val inAppProducts = ProPlanType.entries
            .filter { !it.isSubscription }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }
        if (inAppProducts.isNotEmpty()) {
            val inAppParams = QueryProductDetailsParams.newBuilder()
                .setProductList(inAppProducts)
                .build()
            client.queryProductDetailsAsync(inAppParams) { result, detailsResult ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    detailsResult.productDetailsList.forEach { cachedProducts[it.productId] = it }
                    updateOffersFromCache()
                }
            }
        }
    }

    private fun updateOffersFromCache() {
        val updated = ProPlanType.entries.map { plan ->
            val details = cachedProducts[plan.productId]
            val price = when {
                details == null -> plan.fallbackPrice
                plan.isSubscription ->
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: plan.fallbackPrice
                else -> details.oneTimePurchaseOfferDetails?.formattedPrice ?: plan.fallbackPrice
            }
            ProOfferUi(
                planType = plan,
                formattedPrice = price,
                isAvailableFromPlay = details != null,
            )
        }
        mutableState.update { it.copy(offers = updated) }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        val client = billingClient
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                client?.acknowledgePurchase(ackParams) { }
            }
        }
        val snapshots = purchases.map { purchase ->
            BillingEntitlementEvaluator.PurchaseSnapshot(
                productIds = purchase.products,
                isPurchased = purchase.purchaseState == Purchase.PurchaseState.PURCHASED,
                isPending = purchase.purchaseState == Purchase.PurchaseState.PENDING,
            )
        }
        val (_, pending) = BillingEntitlementEvaluator.evaluate(snapshots, debugPreviewEnabled = false)
        val (liveConfirmed, _) = BillingEntitlementEvaluator.evaluate(
            snapshots,
            debugPreviewEnabled = false,
        )
        lastConfirmedPlayPurchase = liveConfirmed
        lastPendingPlayPurchase = pending
        recomputeTier()
    }

    private fun recomputeTier() {
        val tier = if (lastConfirmedPlayPurchase || debugPreviewEnabled) AppTier.PRO else AppTier.FREE
        mutableState.update {
            it.copy(
                activeTier = tier,
                hasLivePlayPurchase = lastConfirmedPlayPurchase,
                isDebugPreviewActive = debugPreviewEnabled,
                hasPendingPurchase = lastPendingPlayPurchase,
            )
        }
    }

    fun endConnection() {
        billingClient?.endConnection()
        billingClient = null
    }
}
