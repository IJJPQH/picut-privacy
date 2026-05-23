package com.fenghuajueli.lib_billing;

import android.app.Activity;
import android.content.Context;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.ArrayList;
import java.util.List;

public class BillingManager implements PurchasesUpdatedListener {

    private BillingClient billingClient;
    private BillingListener listener;
    private List<ProductDetails> productDetailsList = new ArrayList<>();
    private boolean isConnected = false;

    public interface BillingListener {
        void onConnected();
        void onDisconnected();
        void onProductsLoaded(List<ProductDetails> details);
        void onPurchaseSuccess(String productId, String purchaseToken);
        void onPurchaseFailed(String errorMessage);
        void onPurchaseConsumed(String productId);
    }

    public BillingManager(Context context) {
        billingClient = BillingClient.newBuilder(context)
                .enablePendingPurchases()
                .setListener(this)
                .build();
    }

    public void setListener(BillingListener listener) {
        this.listener = listener;
    }

    public void startConnection() {
        if (billingClient.isReady()) {
            isConnected = true;
            if (listener != null) listener.onConnected();
            return;
        }
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    isConnected = true;
                    if (listener != null) listener.onConnected();
                } else {
                    if (listener != null) listener.onPurchaseFailed("Billing setup failed: " + billingResult.getDebugMessage());
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                isConnected = false;
                if (listener != null) listener.onDisconnected();
            }
        });
    }

    public void queryProducts(List<String> productIds, @BillingClient.ProductType String productType) {
        if (!billingClient.isReady()) {
            if (listener != null) listener.onPurchaseFailed("Billing client not ready");
            return;
        }
        List<QueryProductDetailsParams.Product> products = new ArrayList<>();
        for (String id : productIds) {
            products.add(QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(productType)
                    .build());
        }
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList1) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                productDetailsList.clear();
                productDetailsList.addAll(productDetailsList1);
                if (listener != null) listener.onProductsLoaded(productDetailsList);
            } else {
                if (listener != null) listener.onPurchaseFailed("Query products failed: " + billingResult.getDebugMessage());
            }
        });
    }

    public void purchase(Activity activity, String productId, String offerToken) {
        if (!billingClient.isReady()) {
            if (listener != null) listener.onPurchaseFailed("Billing client not ready");
            return;
        }

        // Find matching offer token
        String token = offerToken;
        if (token == null || token.isEmpty()) {
            ProductDetails detail = findProductById(productId);
            if (detail != null) {
                List<ProductDetails.SubscriptionOfferDetails> offers = detail.getSubscriptionOfferDetails();
                if (offers != null && !offers.isEmpty()) {
                    token = offers.get(0).getOfferToken();
                }
            }
        }

        BillingFlowParams.ProductDetailsParams.Builder paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder();
        ProductDetails detail = findProductById(productId);
        if (detail != null) {
            paramsBuilder.setProductDetails(detail);
            if (token != null && !token.isEmpty()) {
                paramsBuilder.setOfferToken(token);
            }
            BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(List.of(paramsBuilder.build()))
                    .build();
            billingClient.launchBillingFlow(activity, flowParams);
        } else {
            if (listener != null) listener.onPurchaseFailed("Product not found: " + productId);
        }
    }

    private ProductDetails findProductById(String productId) {
        for (ProductDetails d : productDetailsList) {
            if (d.getProductId().equals(productId)) return d;
        }
        return null;
    }

    @Override
    public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            if (listener != null) listener.onPurchaseFailed("User cancelled");
        } else {
            if (listener != null) listener.onPurchaseFailed("Purchase error: " + billingResult.getDebugMessage());
        }
    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged()) {
                AcknowledgePurchaseParams params = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.getPurchaseToken())
                        .build();
                billingClient.acknowledgePurchase(params, billingResult -> {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        if (listener != null) listener.onPurchaseSuccess(
                                purchase.getProducts().get(0), purchase.getPurchaseToken());
                    }
                });
            } else {
                if (listener != null) listener.onPurchaseSuccess(
                        purchase.getProducts().get(0), purchase.getPurchaseToken());
            }
        }
    }

    public void queryPurchases(@BillingClient.ProductType String productType) {
        if (!billingClient.isReady()) return;
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
                .setProductType(productType)
                .build();
        billingClient.queryPurchasesAsync(params, (billingResult, purchases) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                for (Purchase purchase : purchases) {
                    if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        if (listener != null) listener.onPurchaseSuccess(
                                purchase.getProducts().get(0), purchase.getPurchaseToken());
                    }
                }
            }
        });
    }

    public void disconnect() {
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }
}