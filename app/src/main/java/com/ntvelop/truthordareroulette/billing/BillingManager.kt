package com.ntvelop.truthordareroulette.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class CoffeePurchaseState {
    IDLE,
    PURCHASED,
    UNAVAILABLE
}

/**
 * Manages the €2 "Buy Us a Coffee" one-time in-app product via Google Play Billing.
 * Configure product ID [COFFEE_PRODUCT_ID] (€2.00) in Google Play Console before release.
 */
class BillingManager(context: Context) : PurchasesUpdatedListener {

    companion object {
        const val COFFEE_PRODUCT_ID = "support_coffee_2eur"
    }

    private val _purchaseState = MutableStateFlow(CoffeePurchaseState.IDLE)
    val purchaseState: StateFlow<CoffeePurchaseState> = _purchaseState.asStateFlow()

    private var coffeeProductDetails: ProductDetails? = null

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    init {
        connectAndQueryProduct()
    }

    private fun connectAndQueryProduct() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryCoffeeProduct()
                }
            }

            override fun onBillingServiceDisconnected() {
                coffeeProductDetails = null
            }
        })
    }

    private fun queryCoffeeProduct() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(COFFEE_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                coffeeProductDetails = productDetailsList.firstOrNull()
            }
        }
    }

    fun launchCoffeePurchase(activity: Activity) {
        val details = coffeeProductDetails
        if (details == null || !billingClient.isReady) {
            _purchaseState.value = CoffeePurchaseState.UNAVAILABLE
            if (!billingClient.isReady) {
                connectAndQueryProduct()
            }
            return
        }

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    fun resetState() {
        _purchaseState.value = CoffeePurchaseState.IDLE
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            purchases.forEach { purchase ->
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    consumePurchase(purchase)
                    _purchaseState.value = CoffeePurchaseState.PURCHASED
                }
            }
        }
    }

    private fun consumePurchase(purchase: Purchase) {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.consumeAsync(consumeParams) { _, _ -> }
    }

    fun destroy() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
