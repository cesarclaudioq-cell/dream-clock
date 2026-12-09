export const PACKAGE_NAME = "com.cesarclaudioq.dreamclock";

export const PRODUCTS = Object.freeze({
  // The single non-consumable product created by the owner in Play Console.
  pack_premium_dream_clock: Object.freeze([
    "premium_pets",
    "premium_themes",
    "premium_accessories",
    "custom_alarm_videos"
  ])
});

export function productForPurchase(purchase) {
  const lines = purchase?.productLineItem ?? [];
  if (lines.length !== 1) return null;
  const productId = lines[0]?.productId;
  return Object.hasOwn(PRODUCTS, productId) ? productId : null;
}

export function stateForPurchase(purchase) {
  return purchase?.purchaseStateContext?.purchaseState ?? "PURCHASE_STATE_UNSPECIFIED";
}

export function isValidPurchaseToken(token) {
  // Treat Play purchase tokens as opaque printable ASCII; do not assume URL-safe characters.
  return typeof token === "string" && token.length > 0 && token.length <= 4096 && /^[\x21-\x7E]+$/.test(token);
}
export function isVoidedPurchaseRecord(record) {
  return record?.purchaseState === "VOIDED";
}
