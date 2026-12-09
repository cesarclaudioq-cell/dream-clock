import test from "node:test";
import assert from "node:assert/strict";
import { PRODUCTS, productForPurchase, stateForPurchase, isValidPurchaseToken, isVoidedPurchaseRecord } from "../src/catalog.js";

test("the single Premium pack grants exactly the four advertised entitlements", () => {
  assert.deepEqual(PRODUCTS.pack_premium_dream_clock, [
    "premium_pets", "premium_themes", "premium_accessories", "custom_alarm_videos"
  ]);
  assert.equal(productForPurchase({ productLineItem: [{ productId: "other" }] }), null);
  assert.equal(productForPurchase({ productLineItem: [{ productId: "pack_premium_dream_clock" }] }), "pack_premium_dream_clock");
});

test("rejects multi-item purchase payloads for this non-consumable catalog", () => {
  assert.equal(productForPurchase({ productLineItem: [
    { productId: "pack_premium_dream_clock" }, { productId: "pack_premium_dream_clock" }
  ] }), null);
});

test("purchase states fail closed", () => {
  assert.equal(stateForPurchase({ purchaseStateContext: { purchaseState: "PENDING" } }), "PENDING");
  assert.equal(stateForPurchase({}), "PURCHASE_STATE_UNSPECIFIED");
});

test("purchase tokens are opaque printable ASCII strings", () => {
  assert.equal(isValidPurchaseToken("opaque-token/with+punctuation=="), true);
  assert.equal(isValidPurchaseToken("x"), true);
  assert.equal(isValidPurchaseToken(""), false);
  assert.equal(isValidPurchaseToken("contains space"), false);
  assert.equal(isValidPurchaseToken("contains\nnewline"), false);
  assert.equal(isValidPurchaseToken("x".repeat(4097)), false);
  assert.equal(isValidPurchaseToken(null), false);
});

test("voided purchase tombstones are terminal, including records without a product binding", () => {
  assert.equal(isVoidedPurchaseRecord({ purchaseState: "VOIDED" }), true);
  assert.equal(isVoidedPurchaseRecord({ purchaseState: "PURCHASED" }), false);
  assert.equal(isVoidedPurchaseRecord({}), false);
  assert.equal(isVoidedPurchaseRecord(null), false);
});
