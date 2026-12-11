package com.dreamclock.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import com.android.billingclient.api.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DreamClockBilling implements PurchasesUpdatedListener {
    public interface Callback { void onChanged(); }

    private static final String PREFS = "dream_clock_store";
    // Mantener desactivadas las compras hasta configurar productos reales y validar
    // el flujo completo (incluida la verificación de compra) en Google Play.
    private static final boolean PURCHASES_ENABLED = BuildConfig.DREAM_CLOCK_PURCHASES_ENABLED
        && !BuildConfig.DEBUG
        && "com.cesarclaudioq.dreamclock".equals(BuildConfig.APPLICATION_ID);
    // Set only after deploying and testing backend/premium. Never point this at an untrusted host.
    private static final String PREMIUM_BACKEND_URL = BuildConfig.PREMIUM_BACKEND_URL;
    // One non-consumable Play Console product unlocks every Premium entitlement.
    private static final String[] IDS = { "pack_premium_dream_clock" };
    private static final String[] ENTITLEMENTS = {
        "dreamclock_pets_pack", "dreamclock_themes_pack",
        "dreamclock_accessories_pack", "dreamclock_alarm_video"
    };

    private final Activity activity;
    private final Callback callback;
    private final BillingClient client;
    private final Map<String, ProductDetails> products = new HashMap<>();
    private final ExecutorService verificationExecutor = Executors.newSingleThreadExecutor();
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
                List<ProductDetails> fetched = response.getProductDetailsList();
                if (fetched != null) {
                    for (ProductDetails detail : fetched) {
                        if (Arrays.asList(IDS).contains(detail.getProductId())) {
                            products.put(detail.getProductId(), detail);
                        }
                    }
                }
                String unfetched = describeUnfetchedProducts(response);
                if (products.isEmpty()) {
                    setStatus("Google Play Billing respondió correctamente, pero no devolvió la ficha de "
                        + IDS[0] + ". " + (unfetched.isEmpty()
                            ? "No llegó un motivo detallado. Verificá que la app esté instalada desde Google Play, en Alpha, con la cuenta inscrita."
                            : unfetched));
                } else {
                    ProductDetails detail = products.get(IDS[0]);
                    if (detail == null) {
                        setStatus("Google Play devolvió una ficha distinta del producto solicitado. " + unfetched);
                    } else if (getOffer(detail) == null) {
                        setStatus("Google Play encontró " + IDS[0]
                            + " pero no devolvió una opción de compra con precio para esta cuenta. "
                            + (unfetched.isEmpty()
                                ? "Revisá la disponibilidad y el país de la cuenta de Google Play."
                                : unfetched));
                    } else if (PURCHASES_ENABLED) {
                        setStatus("Google Play devolvió el producto y el precio. La tienda está lista para una compra de prueba.");
                    } else {
                        setStatus("Google Play devolvió el producto y el precio. Las compras permanecen desactivadas hasta completar la verificación del servidor seguro.");
                    }
                }
            } else {
                setStatus("Google Play Billing devolvió código " + result.getResponseCode()
                    + ": " + result.getDebugMessage());
            }
        });
    }

    /** Return the reason Google Play gives when a requested product could not be fetched. */
    private String describeUnfetchedProducts(QueryProductDetailsResult response) {
        List<UnfetchedProduct> missing = response.getUnfetchedProductList();
        if (missing == null || missing.isEmpty()) return "";
        StringBuilder detail = new StringBuilder("Diagnóstico de Google Play: ");
        for (UnfetchedProduct item : missing) {
            if (detail.length() > 24) detail.append("; ");
            int code = item.getStatusCode();
            String reason;
            switch (code) {
                case 2: reason = "formato de ID de producto inválido"; break;
                case 3: reason = "producto no encontrado o aún no propagado"; break;
                case 4: reason = "no hay una opción de compra elegible para esta cuenta o región"; break;
                case 5: reason = "producto no habilitado para venta cruzada"; break;
                default: reason = "motivo desconocido"; break;
            }
            detail.append(item.getProductId()).append(": ").append(reason)
                .append(" (código ").append(code).append(")");
        }
        return detail.toString();
    }

    /** Re-query product details when the user opens the store or requests a refresh. */
    public void refreshProducts() {
        if (client.isReady()) {
            setStatus("Actualizando el precio y la disponibilidad en Google Play...");
            queryProducts();
        } else {
            setStatus("Reconectando con Google Play para consultar el precio...");
            connect();
        }
    }

    private ProductDetails.OneTimePurchaseOfferDetails getOffer(ProductDetails detail) {
        if (detail == null) return null;
        List<ProductDetails.OneTimePurchaseOfferDetails> offers = detail.getOneTimePurchaseOfferDetailsList();
        if (offers != null && !offers.isEmpty()) return offers.get(0);
        return detail.getOneTimePurchaseOfferDetails();
    }

    public String productsJson() {
        JSONArray array = new JSONArray();
        String[] labels = {"Pack Premium DREAM CLOCK"};
        for (int i = 0; i < IDS.length; i++) {
            ProductDetails detail = products.get(IDS[i]);
            JSONObject item = new JSONObject();
            try {
                ProductDetails.OneTimePurchaseOfferDetails offer = getOffer(detail);
                boolean available = detail != null && offer != null;
                item.put("id", IDS[i]);
                item.put("title", labels[i]);
                item.put("available", available);
                boolean officialPackage = "com.cesarclaudioq.dreamclock".equals(BuildConfig.APPLICATION_ID);
                item.put("testBuild", BuildConfig.DEBUG || !officialPackage);
                item.put("purchaseEnabled", PURCHASES_ENABLED);
                item.put("billingClientReady", client.isReady());
                item.put("canPurchase", PURCHASES_ENABLED && available && client.isReady());
                item.put("diagnostic", prefs().getString("billing_status", ""));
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
        if (!PURCHASES_ENABLED || PREMIUM_BACKEND_URL == null || PREMIUM_BACKEND_URL.trim().isEmpty()) {
            setStatus("Las compras están en preparación: falta habilitar el servidor seguro y validar el producto en Google Play.");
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

    /**
     * Remove locally cached Premium access only after Google Play reports that
     * there is no active purchase, or the verification service confirms a void.
     */
    private void clearEntitlements() {
        SharedPreferences.Editor editor = prefs().edit();
        for (String id : ENTITLEMENTS) editor.putBoolean("owned_" + id, false);
        for (String id : IDS) editor.putBoolean("owned_" + id, false);
        editor.apply();
        callback.onChanged();
    }

    private void grantVerifiedPurchase(String productId) {
        if (!Arrays.asList(IDS).contains(productId)) return;
        SharedPreferences.Editor editor = prefs().edit();
        for (String entitlement : ENTITLEMENTS) {
            editor.putBoolean("owned_" + entitlement, true);
        }
        editor.putBoolean("owned_" + productId, true);
        editor.putString("billing_status", "Pack Premium verificado por el servidor de DREAM CLOCK.");
        editor.apply();
        callback.onChanged();
    }

    /**
     * Client-side Billing callbacks are not trusted as proof of entitlement.
     * The server checks the token with Google Play and acknowledges it only
     * after the server has confirmed PURCHASED. Empty endpoint keeps this
     * fail-closed until the owner deploys and tests the backend.
     */
    private void verifyWithBackend(Purchase purchase, String productId) {
        if (PREMIUM_BACKEND_URL == null || PREMIUM_BACKEND_URL.trim().isEmpty()) {
            setStatus("Compras en preparación: falta conectar el servidor seguro de verificación.");
            return;
        }
        verificationExecutor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(PREMIUM_BACKEND_URL + "/v1/verify");
                if (!"https".equalsIgnoreCase(url.getProtocol())) {
                    throw new IllegalStateException("El servidor de compras debe usar HTTPS.");
                }
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                JSONObject body = new JSONObject();
                body.put("packageName", "com.cesarclaudioq.dreamclock");
                body.put("productId", productId);
                body.put("purchaseToken", purchase.getPurchaseToken());
                byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(payload.length);
                try (OutputStream out = connection.getOutputStream()) { out.write(payload); }
                int code = connection.getResponseCode();
                java.io.InputStream stream = code >= 200 && code < 400
                    ? connection.getInputStream() : connection.getErrorStream();
                String responseText = "";
                if (stream != null) {
                    try (java.io.InputStream in = stream; ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
                        byte[] chunk = new byte[4096]; int count;
                        while ((count = in.read(chunk)) != -1) buffer.write(chunk, 0, count);
                        responseText = buffer.toString(StandardCharsets.UTF_8.name());
                    }
                }
                JSONObject response = responseText.isEmpty() ? new JSONObject() : new JSONObject(responseText);
                boolean verified = code == HttpURLConnection.HTTP_OK
                    && response.optBoolean("verified", false)
                    && productId.equals(response.optString("productId", ""));
                boolean revoked = code == HttpURLConnection.HTTP_ACCEPTED
                    && "VOIDED".equals(response.optString("state", ""));
                final boolean accepted = verified;
                final boolean purchaseRevoked = revoked;
                activity.runOnUiThread(() -> {
                    if (accepted) {
                        grantVerifiedPurchase(productId);
                    } else if (purchaseRevoked) {
                        clearEntitlements();
                        setStatus("Google Play confirmó que la compra fue anulada. El contenido Premium quedó bloqueado.");
                    } else {
                        setStatus("Google Play todavía no confirmó esta compra en el servidor. No se habilitó el contenido.");
                    }
                });
            } catch (Exception error) {
                android.util.Log.w("DREAMCLOCK_BILLING", "Verificación remota no disponible", error);
                activity.runOnUiThread(() ->
                    setStatus("No se pudo verificar la compra. No se habilitó el contenido; podés intentar restaurarla más tarde."));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void process(Purchase purchase) {
        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED) {
            setStatus("Compra pendiente: el contenido no se habilitará hasta la confirmación de Google Play.");
            return;
        }
        List<String> purchasedProducts = purchase.getProducts();
        if (purchasedProducts == null || purchasedProducts.size() != 1
                || !Arrays.asList(IDS).contains(purchasedProducts.get(0))) {
            setStatus("La compra no coincide con un producto Premium admitido.");
            return;
        }
        verifyWithBackend(purchase, purchasedProducts.get(0));
    }

    public void restore() {
        if (!client.isReady()) { connect(); return; }
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP).build();
        client.queryPurchasesAsync(params, (result, purchases) -> {
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                // Keep a previously server-verified entitlement during a temporary
                // backend outage while Google Play still reports the purchase as PURCHASED.
                boolean hasActivePremiumPurchase = false;
                if (purchases != null) {
                    for (Purchase purchase : purchases) {
                        List<String> productIds = purchase.getProducts();
                        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED
                                && productIds != null && productIds.size() == 1
                                && Arrays.asList(IDS).contains(productIds.get(0))) {
                            hasActivePremiumPurchase = true;
                            break;
                        }
                    }
                }

                // A successful Play query with no active Premium purchase is authoritative:
                // clear stale local access. A temporary verification failure is not.
                if (!hasActivePremiumPurchase) clearEntitlements();

                if (purchases != null) {
                    for (Purchase purchase : purchases) process(purchase);
                }
                // No previous purchase is normal for a first-time tester.
                // Preserve the product-query diagnostic instead of overwriting it.
            } else {
                setStatus("No se pudieron restaurar las compras: " + result.getDebugMessage());
            }
            callback.onChanged();
        });
    }

    public String entitlementsJson() {
        JSONObject result = new JSONObject();
        try {
            for (String id : ENTITLEMENTS) result.put(id, prefs().getBoolean("owned_" + id, false));
            result.put("status", prefs().getString("billing_status", "Conectando con Google Play..."));
        } catch (Exception ignored) {}
        return result.toString();
    }

    public void close() { verificationExecutor.shutdownNow(); client.endConnection(); }
}