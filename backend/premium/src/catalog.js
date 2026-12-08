export const PACKAGE_NAME = "com.cesarclaudioq.dreamclock";

export const PRODUCTS = Object.freeze({
  dreamclock_pets_pack: "premium_pets",
  dreamclock_themes_pack: "premium_themes",
  dreamclock_accessories_pack: "premium_accessories",
  dreamclock_alarm_video: "custom_alarm_videos"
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

export function tokenDigest(token, crypto = globalThis.crypto) {
  // The caller supplies a Node crypto-compatible implementation in production.
  return crypto.createHash("sha256").update(token, "utf8").digest("hex");
}