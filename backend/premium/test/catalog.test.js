import test from "node:test";
import assert from "node:assert/strict";
import { PRODUCTS, productForPurchase, stateForPurchase, isValidPurchaseToken } from "../src/catalog.js";

test("only allowlisted products map to one entitlement", () => {
  assert.equal(PRODUCTS.dreamclock_pets_pack, "premium_pets");
  assert.equal(PRODUCTS.dreamclock_themes_pack, "premium_themes");
  assert.equal(PRODUCTS.dreamclock_accessories_pack, "premium_accessories");
  assert.equal(PRODUCTS.dreamclock_alarm_video, "custom_alarm_videos");
  assert.equal(productForPurchase({ productLineItem: [{ productId: "other" }] }), null);
  assert.equal(productForPurchase({ productLineItem: [{ productId: "dreamclock_pets_pack" }] }), "dreamclock_pets_pack");
});

test("rejects multi-item purchase payloads for this non-consumable catalog", () => {
  assert.equal(productForPurchase({ productLineItem: [
    { productId: "dreamclock_pets_pack" }, { productId: "dreamclock_themes_pack" }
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
