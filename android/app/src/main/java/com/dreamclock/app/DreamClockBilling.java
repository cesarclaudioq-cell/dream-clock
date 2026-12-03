package com.dreamclock.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import com.android.billingclient.api.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

public final class DreamClockBilling implements PurchasesUpdatedListener {
    public interface Callback { void onChanged(); }
    private static final String PREFS = "dream_clock_store";
    private static final String[] IDS = {
        "dreamclock_pets_pack", "dreamclock_themes_pack",
        "dreamclock_accessories_pack", "dreamclock_remove_ads"
    };
    private final Activity activity;
    private final Callback callback;
    private final BillingClient client;
    private final Map<String, ProductDetails> products = new HashMap<>();
    private boolean connecting;

    public DreamClockBilling(Activity activity, Callback callback) {
        this.activity = activity;
        this.callback = callback;
        client = BillingClient.newBuilder(activity).setListener(this)
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .enableAutoServiceReconnection()
            .build();
        connect();
    }

    private SharedPreferences prefs() {
        return activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void connect() {
        if (client.isReady() || connecting) return;
        connecting = true;
        client.startConnection(new BillingClientStateListener() {
            @Override public void onBillingSetupFinished(BillingResult result) {
                connecting = false;
                if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryProducts();
                    restore();
                } else {
                    prefs().edit().putString("billing_status", "Google Play no está disponible: " + result.getDebugMessage()).apply();
                    callback.onChanged();
                }
            }
            @Override public void onBillingServiceDisconnected() {
                connecting = false;
                prefs().edit().putString("billing_status", "Conexión con Google Play interrumpida.").apply();
                callback.onChanged();
            }
        });
    }

    private void queryProducts() {
        List<QueryProductDetailsParams.Product> list = new ArrayList<>();
        for (String id : IDS) list.add(QueryProductDetailsParams.Product.newBuilder()
            .setProductId(id).setProductType(BillingClient.ProductType.INAPP).build());
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder().setProductList(list).build();
        client.queryProductDetailsAsync(params, (result, response) -> {
            products.clear();
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && response != null) {
                for (ProductDetails detail : response.getProductDetailsList()) products.put(detail.getProductId(), detail);
                prefs().edit().putString("billing_status", products.isEmpty()
                    ? "Tienda preparada; faltan publicar los productos en Google Play Console."
                    : "Productos de Google Play cargados.").apply();
            } else {
                prefs().edit().putString("billing_status", "No se pudieron cargar los productos: " + result.getDebugMessage()).apply();
            }
            callback.onChanged();
        });
    }

    private ProductDetails.OneTimePurchaseOfferDetails getOffer(ProductDetails detail) {
        if (detail == null) return null;
        List<ProductDetails.OneTimePurchaseOfferDetails> offers = detail.getOneTimePurchaseOfferDetailsList();
        if (offers != null && !offers.isEmpty()) return offers.get(0);
        return detail.getOneTimePurchaseOfferDetails();
    }

    public String productsJson() {
        JSONArray array = new JSONArray();
        String[] labels = {"Paquete de mascotas", "Paquete de escenarios", "Paquete de accesorios", "Eliminar publicidad"};
        for (int i = 0; i < IDS.length; i++) {
            ProductDetails detail = products.get(IDS[i]);
            JSONObject item = new JSONObject();
            try {
                item.put("id", IDS[i]);
                item.put("title", labels[i]);
                item.put("available", detail != null && getOffer(detail) != null);\n                item.put("canPurchase", false); // Bloqueado hasta habilitar contenido premium real y validarlo en pruebas.
                if (detail != null) {
                    item.put("name", detail.getName());
                    item.put("description", detail.getDescription());
                    ProductDetails.OneTimePurchaseOfferDetails offer = getOffer(detail);
                    if (offer != null) item.put("price", offer.getFormattedPrice());
                }
                array.put(item);
            } catch (Exception ignored) {}
        }
        return array.toString();
    }

    public boolean buy(String id) {
        if (!client.isReady()) { connect(); return false; }
        ProductDetails detail = products.get(id);
        ProductDetails.OneTimePurchaseOfferDetails offer = getOffer(detail);
        if (offer == null) return false;
        BillingFlowParams.ProductDetailsParams.Builder productBuilder =
            BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(detail);
        String token = offer.getOfferToken();
        if (token != null && !token.isEmpty()) productBuilder.setOfferToken(token);
        BillingFlowParams flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(Collections.singletonList(productBuilder.build())).build();
        BillingResult result = client.launchBillingFlow(activity, flow);
        prefs().edit().putString("billing_status", result.getResponseCode() == BillingClient.BillingResponseCode.OK
            ? "Compra iniciada en Google Play." : "No se pudo iniciar la compra: " + result.getDebugMessage()).apply();
        callback.onChanged();
        return result.getResponseCode() == BillingClient.BillingResponseCode.OK;
    }

    @Override public void onPurchasesUpdated(BillingResult result, List<Purchase> purchases) {
        if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) process(purchase);
        } else if (result.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            prefs().edit().putString("billing_status", "Compra cancelada. No se realizó ningún cobro.").apply();
        } else {
            prefs().edit().putString("billing_status", "Google Play informó: " + result.getDebugMessage()).apply();
        }
        callback.onChanged();
    }

    private void process(Purchase purchase) {
        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
            prefs().edit().putString("billing_status", "Compra pendiente: todavía no se habilitó el contenido.").apply();
            return;
        }
        SharedPreferences.Editor editor = prefs().edit();
        for (String id : purchase.getProducts()) {
            if (Arrays.asList(IDS).contains(id)) editor.putBoolean("owned_" + id, true);
        }
        editor.putString("billing_status", "Compra confirmada por Google Play.").apply();
        if (!purchase.isAcknowledged()) {
            AcknowledgePurchaseParams params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken()).build();
            client.acknowledgePurchase(params, result -> {
                if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                    prefs().edit().putString("billing_status", "Compra recibida; falta confirmar el registro con Google Play.").apply();
                }
                callback.onChanged();
            });
        }
    }

    public void restore() {
        if (!client.isReady()) { connect(); return; }
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP).build();
        client.queryPurchasesAsync(params, (result, purchases) -> {
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                for (Purchase purchase : purchases) process(purchase);
                prefs().edit().putString("billing_status", "Compras revisadas y restauradas.").apply();
            }
            callback.onChanged();
        });
    }

    public String entitlementsJson() {
        JSONObject result = new JSONObject();
        try {
            for (String id : IDS) result.put(id, prefs().getBoolean("owned_" + id, false));
            result.put("status", prefs().getString("billing_status", "Conectando con Google Play..."));
        } catch (Exception ignored) {}
        return result.toString();
    }

    public void close() { client.endConnection(); }
}
