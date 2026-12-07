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
    // Mantener desactivadas las compras hasta configurar productos reales y validar
    // el flujo completo (incluida la verificación de compra) en Google Play.
    private static final boolean PURCHASES_ENABLED = false;
    private static final String[] IDS = {
        "dreamclock_pets_pack", "dreamclock_themes_pack",
        "dreamclock_accessories_pack", "dreamclock_alarm_video"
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

    private void setStatus(String message) {
        prefs().edit().putString("billing_status", message).apply();
        callback.onChanged();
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
                    setStatus("Google Play no está disponible: " + result.getDebugMessage());
                }
            }
            @Override public void onBillingServiceDisconnected() {
                connecting = false;
                setStatus("Conexión con Google Play interrumpida.");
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
                for (ProductDetails detail : response.getProductDetailsList()) {
                    if (Arrays.asList(IDS).contains(detail.getProductId())) {
                        products.put(detail.getProductId(), detail);
                    }
                }
                setStatus(products.isEmpty()
                    ? "Tienda preparada; faltan activar los productos en Google Play Console."
                    : "Catálogo de Google Play consultado. Las compras siguen en preparación.");
            } else {
                setStatus("No se pudieron cargar los productos: " + result.getDebugMessage());
            }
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
        String[] labels = {"Paquete de mascotas", "Paquete de escenarios",
            "Paquete de accesorios", "Videos personalizados de alarma"};
        for (int i = 0; i < IDS.length; i++) {
            ProductDetails detail = products.get(IDS[i]);
            JSONObject item = new JSONObject();
            try {
                ProductDetails.OneTimePurchaseOfferDetails offer = getOffer(detail);
                boolean available = detail != null && offer != null;
                item.put("id", IDS[i]);
                item.put("title", labels[i]);
                item.put("available", available);
                item.put("canPurchase", PURCHASES_ENABLED && available && client.isReady());
                if (detail != null) {
                    item.put("name", detail.getName());
                    item.put("description", detail.getDescription());
                    if (offer != null) item.put("price", offer.getFormattedPrice());
                }
                array.put(item);
            } catch (Exception ignored) {}
        }
        return array.toString();
    }

    public boolean buy(String id) {
        if (!PURCHASES_ENABLED) {
            setStatus("Las compras se habilitarán después de configurar y validar los productos premium.");
            return false;
        }
        if (!client.isReady()) {
            setStatus("Conectando con Google Play. Intentá nuevamente en unos segundos.");
            connect();
            return false;
        }
        ProductDetails detail = products.get(id);
        ProductDetails.OneTimePurchaseOfferDetails offer = getOffer(detail);
        if (detail == null || !Arrays.asList(IDS).contains(id) || offer == null
                || offer.getOfferToken() == null || offer.getOfferToken().isEmpty()) {
            setStatus("Este producto todavía no está disponible en Google Play.");
            queryProducts();
            return false;
        }
        BillingFlowParams.ProductDetailsParams productParams =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(detail)
                // Los productos únicos con opciones de compra requieren el token
                // de la oferta devuelta por queryProductDetailsAsync().
                .setOfferToken(offer.getOfferToken())
                .build();
        BillingFlowParams flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(Collections.singletonList(productParams))
            .build();
        BillingResult result = client.launchBillingFlow(activity, flowParams);
        if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) {
            setStatus("No se pudo iniciar la compra: " + result.getDebugMessage());
            return false;
        }
        setStatus("Google Play abrió el proceso de compra.");
        return true;
    }

    @Override public void onPurchasesUpdated(BillingResult result, List<Purchase> purchases) {
        if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) process(purchase);
        } else if (result.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            setStatus("Compra cancelada. No se realizó ningún cobro.");
        } else {
            setStatus("Google Play informó: " + result.getDebugMessage());
        }
    }

    private void grantPurchase(Purchase purchase) {
        SharedPreferences.Editor editor = prefs().edit();
        for (String id : purchase.getProducts()) {
            if (Arrays.asList(IDS).contains(id)) editor.putBoolean("owned_" + id, true);
        }
        editor.putString("billing_status", "Compra confirmada por Google Play.");
        editor.apply();
        callback.onChanged();
    }

    private void process(Purchase purchase) {
        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
            setStatus("Compra pendiente: el contenido no se habilitará hasta la confirmación de Google Play.");
            return;
        }
        if (purchase.isAcknowledged()) {
            grantPurchase(purchase);
            return;
        }
        AcknowledgePurchaseParams params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.getPurchaseToken()).build();
        client.acknowledgePurchase(params, result -> {
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                grantPurchase(purchase);
            } else {
                setStatus("Google Play todavía no confirmó el registro de la compra. El contenido no se habilitó.");
            }
        });
    }

    public void restore() {
        if (!client.isReady()) { connect(); return; }
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP).build();
        client.queryPurchasesAsync(params, (result, purchases) -> {
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                // Reconciliar el estado local con las compras que Google Play devuelve activas.
                SharedPreferences.Editor editor = prefs().edit();
                for (String id : IDS) editor.putBoolean("owned_" + id, false);
                editor.apply();
                if (purchases != null) {
                    for (Purchase purchase : purchases) process(purchase);
                }
                if (purchases == null || purchases.isEmpty()) {
                    setStatus("No hay compras anteriores para restaurar.");
                }
            } else {
                setStatus("No se pudieron restaurar las compras: " + result.getDebugMessage());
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