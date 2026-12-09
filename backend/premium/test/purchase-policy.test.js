import test from "node:test";
import assert from "node:assert/strict";
import { evaluatePurchase, purchaseNeedsAcknowledgement } from "../src/purchase-policy.js";

const PURCHASED = {
  productLineItem: [{ productId: "pack_premium_dream_clock" }],
  purchaseStateContext: { purchaseState: "PURCHASED" },
  acknowledgementState: "ACKNOWLEDGEMENT_STATE_PENDING"
};

test("a verified one-time purchase grants exactly the four server-owned entitlements", () => {
  const result = evaluatePurchase(PURCHASED, "pack_premium_dream_clock");
  assert.equal(result.verified, true);
  assert.equal(result.state, "PURCHASED");
  assert.equal(result.productId, "pack_premium_dream_clock");
  assert.deepEqual(result.entitlements, [
    "premium_pets", "premium_themes", "premium_accessories", "custom_alarm_videos"
  ]);
  assert.equal(result.shouldAcknowledge, true);
});

test("already acknowledged purchases are not acknowledged a second time", () => {
  const purchase = {
    ...PURCHASED,
    acknowledgementState: "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED"
  };
  assert.equal(purchaseNeedsAcknowledgement(purchase), false);
  assert.equal(evaluatePurchase(purchase, "pack_premium_dream_clock").shouldAcknowledge, false);
});

test("pending purchases never grant entitlements or get acknowledged", () => {
  const purchase = {
    ...PURCHASED,
    purchaseStateContext: { purchaseState: "PENDING" }
  };
  const result = evaluatePurchase(purchase, "pack_premium_dream_clock");
  assert.equal(result.verified, false);
  assert.equal(result.reason, "PURCHASE_NOT_COMPLETED");
  assert.equal(result.state, "PENDING");
  assert.equal(purchaseNeedsAcknowledgement(purchase), false);
});

test("cancelled and unspecified purchases fail closed", () => {
  for (const state of ["CANCELLED", "PURCHASE_STATE_UNSPECIFIED"]) {
    const result = evaluatePurchase({
      ...PURCHASED,
      purchaseStateContext: { purchaseState: state }
    }, "pack_premium_dream_clock");
    assert.equal(result.verified, false);
    assert.equal(result.reason, "PURCHASE_NOT_COMPLETED");
    assert.equal(result.shouldAcknowledge, false);
  }
});

test("unknown product IDs and product mismatches never grant", () => {
  const unknown = evaluatePurchase(PURCHASED, "other_product");
  assert.equal(unknown.verified, false);
  assert.equal(unknown.reason, "PRODUCT_NOT_ALLOWED");

  const mismatch = evaluatePurchase({
    ...PURCHASED,
    productLineItem: [{ productId: "different_product" }]
  }, "pack_premium_dream_clock");
  assert.equal(mismatch.verified, false);
  assert.equal(mismatch.reason, "PRODUCT_MISMATCH");
});

test("ambiguous multi-product purchase responses are rejected", () => {
  const result = evaluatePurchase({
    ...PURCHASED,
    productLineItem: [
      { productId: "pack_premium_dream_clock" },
      { productId: "pack_premium_dream_clock" }
    ]
  }, "pack_premium_dream_clock");
  assert.equal(result.verified, false);
  assert.equal(result.reason, "PRODUCT_MISMATCH");
});
