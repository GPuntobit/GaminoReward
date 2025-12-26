package com.rewardgaming.app.core

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.android.billingclient.api.*

class BillingManager(private val context: Context) : PurchasesUpdatedListener {
    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    var premiumDetails: ProductDetails? = null
    private val premiumProductId = "premium_monthly"

    fun startConnection(onReady: () -> Unit, onError: (Throwable) -> Unit) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProduct(onReady, onError)
                } else onError(IllegalStateException("Billing setup failed: ${billingResult.debugMessage}"))
            }
            override fun onBillingServiceDisconnected() { /* retry later */ }
        })
    }

    private fun queryProduct(onReady: () -> Unit, onError: (Throwable) -> Unit) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(premiumProductId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            )).build()
        billingClient.queryProductDetailsAsync(params) { result, products ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK && products.isNotEmpty()) {
                premiumDetails = products.first()
                onReady()
            } else onError(IllegalStateException("Product not found or error: ${result.debugMessage}"))
        }
    }

    fun launchPremiumPurchase(activity: Activity, obfuscatedAccountId: String?) {
        val details = premiumDetails ?: return
        val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: return
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()
        val paramsBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
        
        obfuscatedAccountId?.let {
            paramsBuilder.setObfuscatedAccountId(it)
        }
        
        val params = paramsBuilder.build()
        billingClient.launchBillingFlow(activity, params)
    }

    fun openManageSubscription(activity: Activity) {
        val uri = Uri.parse("https://play.google.com/store/account/subscriptions?sku=$premiumProductId&package=${context.packageName}")
        activity.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri))
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            // TODO: Acknowledge purchase and notify backend to grant premium
            purchases.forEach { purchase ->
                val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
                billingClient.acknowledgePurchase(params) { /* handle */ }
            }
        }
    }
}
