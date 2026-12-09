import { PRODUCTS, productForPurchase, stateForPurchase } from "./catalog.js";

export function purchaseNeedsAcknowledgement(purchase) {
  return stateForPurchase(purchase) === "PURCHASED"
    && purchase?.acknowledgementState !== "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED";
}

/**
 * Evaluates Google Play's authoritative ProductPurchaseV2 response.
 * Client and notification payloads are never treated as purchase proof.
 */
export function evaluatePurchase(purchase, requestedProductId) {
  if (typeof requestedProductId !== "string" || !Object.hasOwn(PRODUCTS, requestedProductId)) {
    return { verified: false, reason: "PRODUCT_NOT_ALLOWED", state: stateForPurchase(purchase) };
  }

  const actualProductId = productForPurchase(purchase);
  if (actualProductId !== requestedProductId) {
    return { verified: false, reason: "PRODUCT_MISMATCH", state: stateForPurchase(purchase) };
  }

  const state = stateForPurchase(purchase);
  if (state !== "PURCHASED") {
    return {
      verified: false,
      reason: "PURCHASE_NOT_COMPLETED",
      state,
      productId: actualProductId,
      entitlements: [],
      shouldAcknowledge: false
    };
  }

  return {
    verified: true,
    reason: null,
    state,
    productId: actualProductId,
    entitlements: [...PRODUCTS[actualProductId]],
    shouldAcknowledge: purchaseNeedsAcknowledgement(purchase)
  };
}
