package com.northfield.hangcraft.data.billing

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object HangCraftProducts {
    const val PRO_MONTHLY = "hangcraft_pro_monthly"
    const val PRO_YEARLY = "hangcraft_pro_yearly"
    const val PRO_LIFETIME = "hangcraft_pro_lifetime"
}

data class BillingPlanOffer(
    val productId: String,
    val title: String,
    val priceLabel: String,
    val subtitle: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

data class BillingUiState(
    val isBillingConnected: Boolean = false,
    val hasActiveEntitlement: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val activeProductId: String? = null,
    val offers: List<BillingPlanOffer> = defaultOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        fun defaultOffers(): List<BillingPlanOffer> = listOf(
            BillingPlanOffer(
                productId = HangCraftProducts.PRO_YEARLY,
                title = "Annual Studio",
                priceLabel = "$29.99 / year",
                subtitle = "Save 50% · Best value for active galleries",
                isSubscription = true,
                isBestValue = true,
            ),
            BillingPlanOffer(
                productId = HangCraftProducts.PRO_MONTHLY,
                title = "Monthly Studio",
                priceLabel = "$4.99 / month",
                subtitle = "Flexible monthly Gemini Curator & PDF templates",
                isSubscription = true,
            ),
            BillingPlanOffer(
                productId = HangCraftProducts.PRO_LIFETIME,
                title = "Lifetime Curatorial",
                priceLabel = "$49.99 once",
                subtitle = "Permanent Pro unlock across all future updates",
                isSubscription = false,
            ),
        )
    }
}

class PlayBillingManager(
    context: Context,
) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isBillingConnected = true, statusMessage = null) }
                            queryCatalogAndPurchases()
                        } else {
                            _state.update {
                                it.copy(
                                    isBillingConnected = false,
                                    statusMessage = "Play Store unavailable (${billingResult.debugMessage}).",
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isBillingConnected = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isBillingConnected = false) }
        }
    }

    fun onResumeReconcile() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            _state.update { it.copy(statusMessage = "Connecting to Google Play to restore purchases...") }
            return
        }
        queryActivePurchases(userInitiated = true)
    }

    fun launchPurchase(
        activity: Activity,
        productId: String,
    ) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage =
                        "Google Play product catalog is offline in this environment. " +
                        "Use Pro Preview in Settings to test Pro features.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update { it.copy(statusMessage = "Checkout cancelled or unavailable (${result.debugMessage}).") }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                processPurchases(purchases.orEmpty(), userInitiated = true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                _state.update { it.copy(statusMessage = "Play Billing error: ${billingResult.debugMessage}") }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        queryProducts(
            listOf(HangCraftProducts.PRO_YEARLY, HangCraftProducts.PRO_MONTHLY),
            BillingClient.ProductType.SUBS,
        )
        queryProducts(
            listOf(HangCraftProducts.PRO_LIFETIME),
            BillingClient.ProductType.INAPP,
        )
        queryActivePurchases()
    }

    private fun queryProducts(
        ids: List<String>,
        productType: String,
    ) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                ids.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(productType)
                        .build()
                },
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                result.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                refreshOfferLabels()
            }
        }
    }

    private fun refreshOfferLabels() {
        _state.update { current ->
            val updated = current.offers.map { offer ->
                val details = productDetailsMap[offer.productId] ?: return@map offer
                val livePrice = when (details.productType) {
                    BillingClient.ProductType.SUBS -> {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    }
                    else -> details.oneTimePurchaseOfferDetails?.formattedPrice
                }
                if (livePrice != null) offer.copy(priceLabel = livePrice) else offer
            }
            current.copy(offers = updated)
        }
    }

    private fun queryActivePurchases(userInitiated: Boolean = false) {
        val combined = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        ) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                combined += subsPurchases
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            ) { inappResult, inappPurchases ->
                if (inappResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    combined += inappPurchases
                }
                processPurchases(combined, userInitiated = userInitiated)
            }
        }
    }

    private fun processPurchases(
        purchases: List<Purchase>,
        userInitiated: Boolean,
    ) {
        val knownIds = setOf(
            HangCraftProducts.PRO_MONTHLY,
            HangCraftProducts.PRO_YEARLY,
            HangCraftProducts.PRO_LIFETIME,
        )
        val matching = purchases.filter { p -> p.products.any { it in knownIds } }
        val purchased = matching.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        if (purchased != null && !purchased.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchased.purchaseToken)
                .build()
            scope.launch {
                billingClient.acknowledgePurchase(ackParams) { }
            }
        }

        _state.update { current ->
            val message = when {
                purchased != null -> if (userInitiated) "HangCraft Pro unlocked." else current.statusMessage
                pending -> "Purchase is pending Google Play confirmation."
                userInitiated -> "No active HangCraft Pro purchases found."
                else -> current.statusMessage
            }
            current.copy(
                hasActiveEntitlement = purchased != null,
                isPendingPurchase = pending,
                activeProductId = purchased?.products?.firstOrNull(),
                statusMessage = message,
            )
        }
    }

    fun destroy() {
        runCatching { billingClient.endConnection() }
    }
}
