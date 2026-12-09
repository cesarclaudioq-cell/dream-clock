import test from "node:test";
import assert from "node:assert/strict";
import worker from "../src/index.js";

const env = {
  PACKAGE_NAME: "com.cesarclaudioq.dreamclock",
  RTDN_AUDIENCE: "https://example.workers.dev/v1/rtdn",
  RTDN_SERVICE_ACCOUNT_EMAIL: "push@example.iam.gserviceaccount.com"
};

test("health endpoint reports service identity without secrets", async () => {
  const response = await worker.fetch(new Request("https://example.workers.dev/health"), env);
  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), { ok: true, service: "dream-clock-premium-verifier" });
});

test("unknown paths are rejected", async () => {
  const response = await worker.fetch(new Request("https://example.workers.dev/not-found"), env);
  assert.equal(response.status, 404);
});

test("verification rejects wrong package, product and missing token before calling Google", async () => {
  const cases = [
    { packageName: "wrong.package", productId: "pack_premium_dream_clock", purchaseToken: "token" },
    { packageName: env.PACKAGE_NAME, productId: "other_product", purchaseToken: "token" },
    { packageName: env.PACKAGE_NAME, productId: "pack_premium_dream_clock", purchaseToken: "" },
    { packageName: env.PACKAGE_NAME, productId: "pack_premium_dream_clock", purchaseToken: "contains space" }
  ];
  for (const body of cases) {
    const response = await worker.fetch(new Request("https://example.workers.dev/v1/verify", {
      method: "POST", headers: { "content-type": "application/json" }, body: JSON.stringify(body)
    }), env);
    assert.equal(response.status, 400);
    assert.equal((await response.json()).verified, false);
  }
});

test("RTDN rejects requests without an OIDC bearer token", async () => {
  const response = await worker.fetch(new Request("https://example.workers.dev/v1/rtdn", {
    method: "POST", headers: { "content-type": "application/json" }, body: JSON.stringify({ message: { data: "e30=" } })
  }), env);
  assert.equal(response.status, 401);
});

test("RTDN rejects malformed Pub/Sub envelopes after identity is absent", async () => {
  const response = await worker.fetch(new Request("https://example.workers.dev/v1/rtdn", {
    method: "POST", headers: { "content-type": "application/json" }, body: "{}"
  }), env);
  assert.equal(response.status, 401);
});
