import test from "node:test";
import assert from "node:assert/strict";
import { generateKeyPairSync } from "node:crypto";
import worker, { parsePlayPurchase, sha256, validPurchaseToken } from "../src/index.js";

const PACKAGE = "com.cesarclaudioq.dreamclock";
const PRODUCT = "pack_premium_dream_clock";
const API = "https://androidpublisher.googleapis.com/androidpublisher/v3";
const { privateKey } = generateKeyPairSync("rsa", {
  modulusLength: 2048,
  privateKeyEncoding: { type: "pkcs8", format: "pem" },
  publicKeyEncoding: { type: "spki", format: "pem" }
});
const baseEnv = () => ({
  PACKAGE_NAME: PACKAGE,
  GOOGLE_SERVICE_ACCOUNT_JSON: JSON.stringify({
    type: "service_account",
    client_email: "dream-clock@example.iam.gserviceaccount.com",
    private_key_id: "test-key-id",
    private_key: privateKey
  }),
  DB: new FakeD1()
});

class FakeD1 {
  constructor() { this.rows = new Map(); }
  prepare(sql) {
    let values = [];
    const statement = {
      bind(...args) { values = args; return statement; },
      async first() {
        if (sql.includes("sqlite_master")) return { name: "premium_purchases" };
        const row = this.db.rows.get(values[0]);
        return row ? { ...row } : null;
      },
      async run() {
        const [hash, productId, packageName] = values;
        const previous = this.db.rows.get(hash);
        if (sql.includes("VALUES(?,?,?,'VOIDED'")) {
          this.db.rows.set(hash, {
            purchase_state: "VOIDED", active: 0,
            product_id: productId, package_name: packageName,
            order_id: values[3] || previous?.order_id || null
          });
        } else if (!previous || previous.purchase_state !== "VOIDED") {
          this.db.rows.set(hash, {
            purchase_state: values[3], active: 1,
            product_id: productId, package_name: packageName,
            order_id: values[4] || null
          });
        }
        return { meta: { changes: 1 } };
      },
      db: this
    };
    return statement;
  }
}

function installGoogleMock({ purchase, voidedPages = [], oneTimeProducts = [{ productId: PRODUCT, purchaseOptions: [] }], catalogStatus = 200 }) {
  const calls = [];
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async (input, options = {}) => {
    const url = String(input);
    calls.push({ url, options });
    if (url === "https://oauth2.googleapis.com/token") {
      return new Response(JSON.stringify({ access_token: "test-access-token" }), { status: 200 });
    }
    if (url.includes("/oneTimeProducts?")) {
      return new Response(JSON.stringify({ oneTimeProducts }), { status: catalogStatus });
    }
    if (url.includes("/purchases/productsv2/tokens/")) {
      return new Response(JSON.stringify(purchase), { status: 200 });
    }
    if (url.includes(":acknowledge")) return new Response(null, { status: 204 });
    if (url.includes("/purchases/voidedpurchases?")) {
      const page = new URL(url).searchParams.get("token") ? 2 : 1;
      const result = voidedPages[page - 1] || { voidedPurchases: [] };
      return new Response(JSON.stringify(result), { status: 200 });
    }
    throw new Error("Unexpected fetch: " + url);
  };
  return { calls, restore: () => { globalThis.fetch = originalFetch; } };
}

function verifyRequest(token = "purchase-token-123", overrides = {}) {
  return new Request("https://example.workers.dev/v1/verify", {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({
      packageName: PACKAGE, productId: PRODUCT, purchaseToken: token, ...overrides
    })
  });
}

test("health endpoint reports service identity without secrets", async () => {
  const response = await worker.fetch(new Request("https://example.workers.dev/health"), baseEnv());
  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), { ok: true, service: "dream-clock-premium-verifier" });
});

test("ready endpoint verifies D1, OAuth, Google Play API read access and Premium product", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {},
    oneTimeProducts: [{
      productId: PRODUCT,
      purchaseOptions: [{
        purchaseOptionId: "buy",
        state: "ACTIVE",
        buyOption: { legacyCompatible: true },
        regionalPricingAndAvailabilityConfigs: [{ regionCode: "US", availability: "AVAILABLE" }]
      }]
    }]
  });
  try {
    const response = await worker.fetch(
      new Request("https://example.workers.dev/ready"), env
    );
    assert.equal(response.status, 200);
    assert.deepEqual(await response.json(), {
      ok: true,
      ready: true,
      checks: {
        database: "ok",
        googleServiceAccountOAuth: "ok",
        googlePlayDeveloperApiRead: "ok"
      },
      premiumProduct: { id: PRODUCT, found: true, purchaseOptions: 1, activeBuyOptions: 1 },
      licensedPurchaseVerification: "not_yet_tested"
    });
    assert.equal(mock.calls.filter(x => x.url === "https://oauth2.googleapis.com/token").length, 1);
    assert.equal(mock.calls.filter(x => x.url.includes("/oneTimeProducts?pageSize=1000")).length, 1);
  } finally { mock.restore(); }
});

test("ready endpoint reports when the Premium one-time product is not configured yet", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({ purchase: {}, oneTimeProducts: [] });
  try {
    const response = await worker.fetch(
      new Request("https://example.workers.dev/ready"), env
    );
    const body = await response.json();
    assert.equal(response.status, 200);
    assert.equal(body.checks.googlePlayDeveloperApiRead, "ok");
    assert.deepEqual(body.premiumProduct, {
      id: PRODUCT, found: false, purchaseOptions: 0, activeBuyOptions: 0
    });
  } finally { mock.restore(); }
});

test("ready endpoint distinguishes an existing draft product from an active purchasable option", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {},
    oneTimeProducts: [{
      productId: PRODUCT,
      purchaseOptions: [{
        purchaseOptionId: "buy",
        state: "DRAFT",
        buyOption: { legacyCompatible: true },
        regionalPricingAndAvailabilityConfigs: [{ regionCode: "US", availability: "AVAILABLE" }]
      }]
    }]
  });
  try {
    const response = await worker.fetch(
      new Request("https://example.workers.dev/ready"), env
    );
    const body = await response.json();
    assert.equal(response.status, 200);
    assert.deepEqual(body.premiumProduct, {
      id: PRODUCT, found: true, purchaseOptions: 1, activeBuyOptions: 0
    });
  } finally { mock.restore(); }
});

test("ready endpoint fails closed when Google Play rejects the service-account permission", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {}, catalogStatus: 403, oneTimeProducts: []
  });
  try {
    const response = await worker.fetch(
      new Request("https://example.workers.dev/ready"), env
    );
    assert.equal(response.status, 503);
    assert.equal((await response.json()).error, "GOOGLE_PLAY_READINESS_FAILED");
  } finally { mock.restore(); }
});

test("ready endpoint fails closed if the Google service secret is missing", async () => {
  const env = baseEnv();
  delete env.GOOGLE_SERVICE_ACCOUNT_JSON;
  const response = await worker.fetch(
    new Request("https://example.workers.dev/ready"), env
  );
  assert.equal(response.status, 503);
  assert.equal((await response.json()).ready, false);
});

test("unknown routes and methods are rejected", async () => {
  const response = await worker.fetch(new Request("https://example.workers.dev/nope"), baseEnv());
  assert.equal(response.status, 404);
  const method = await worker.fetch(new Request("https://example.workers.dev/v1/verify"), baseEnv());
  assert.equal(method.status, 404);
});

test("purchase tokens accept printable ASCII and reject empty, spaces and non-ASCII", () => {
  assert.equal(validPurchaseToken("Abc-123_._~"), true);
  assert.equal(validPurchaseToken(""), false);
  assert.equal(validPurchaseToken("two words"), false);
  assert.equal(validPurchaseToken("á-token"), false);
  assert.equal(validPurchaseToken("x".repeat(4097)), false);
});

test("Play response parser rejects ambiguous multiple products", () => {
  assert.deepEqual(parsePlayPurchase({
    productLineItem: [{ productId: PRODUCT }],
    purchaseStateContext: { purchaseState: "PURCHASED" }
  }), { state: "PURCHASED", productId: PRODUCT });
  assert.equal(parsePlayPurchase({
    productLineItem: [{ productId: PRODUCT }, { productId: PRODUCT }]
  }).productId, null);
});

test("verification rejects bad package, product or token before contacting Google", async () => {
  const env = baseEnv();
  const cases = [
    { packageName: "wrong.package" },
    { productId: "other_product" },
    { purchaseToken: "" },
    { purchaseToken: "contains space" }
  ];
  for (const overrides of cases) {
    const response = await worker.fetch(verifyRequest("valid-token", overrides), env);
    assert.equal(response.status, 400);
    assert.equal((await response.json()).verified, false);
  }
});

test("server grants only after Google confirms PURCHASED and acknowledges it", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {
      productLineItem: [{ productId: PRODUCT }],
      purchaseStateContext: { purchaseState: "PURCHASED" },
      acknowledgementState: "ACKNOWLEDGEMENT_STATE_PENDING",
      orderId: "GPA.test-order"
    }
  });
  try {
    const response = await worker.fetch(verifyRequest(), env);
    assert.equal(response.status, 200);
    const body = await response.json();
    assert.equal(body.verified, true);
    assert.equal(body.productId, PRODUCT);
    assert.deepEqual(body.entitlements, {
      premium_pets: true, premium_themes: true,
      premium_accessories: true, custom_alarm_videos: true
    });
    assert.equal(mock.calls.filter(x => x.url.includes(":acknowledge")).length, 1);
    assert.equal(env.DB.rows.size, 1);
    assert.equal([...env.DB.rows.values()][0].active, 1);
  } finally { mock.restore(); }
});

test("pending Play purchases never grant or acknowledge Premium", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {
      productLineItem: [{ productId: PRODUCT }],
      purchaseStateContext: { purchaseState: "PENDING" }
    }
  });
  try {
    const response = await worker.fetch(verifyRequest(), env);
    assert.equal(response.status, 202);
    assert.equal((await response.json()).verified, false);
    assert.equal(mock.calls.some(x => x.url.includes(":acknowledge")), false);
    assert.equal(env.DB.rows.size, 0);
  } finally { mock.restore(); }
});

test("wrong Play product never grants Premium", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {
      productLineItem: [{ productId: "another_product" }],
      purchaseStateContext: { purchaseState: "PURCHASED" }
    }
  });
  try {
    const response = await worker.fetch(verifyRequest(), env);
    assert.equal(response.status, 403);
    assert.equal(env.DB.rows.size, 0);
    assert.equal(mock.calls.some(x => x.url.includes(":acknowledge")), false);
  } finally { mock.restore(); }
});

test("previously voided purchase can never be reactivated", async () => {
  const env = baseEnv();
  const token = "refunded-purchase-token";
  env.DB.rows.set(await sha256(token), { purchase_state: "VOIDED", active: 0 });
  const mock = installGoogleMock({
    purchase: {
      productLineItem: [{ productId: PRODUCT }],
      purchaseStateContext: { purchaseState: "PURCHASED" },
      acknowledgementState: "ACKNOWLEDGEMENT_STATE_PENDING"
    }
  });
  try {
    const response = await worker.fetch(verifyRequest(token), env);
    assert.equal(response.status, 202);
    assert.equal((await response.json()).state, "VOIDED");
    assert.equal(mock.calls.some(x => x.url.includes(":acknowledge")), false);
    assert.equal(env.DB.rows.get(await sha256(token)).active, 0);
  } finally { mock.restore(); }
});

test("daily reconciliation creates a terminal tombstone even before first verification", async () => {
  const env = baseEnv();
  const token = "voided-before-first-verify";
  const mock = installGoogleMock({
    purchase: {},
    voidedPages: [{
      voidedPurchases: [{ purchaseToken: token, orderId: "GPA.refund-order" }]
    }]
  });
  try {
    let task;
    await worker.scheduled({}, env, { waitUntil(promise) { task = promise; } });
    await task;
    const row = env.DB.rows.get(await sha256(token));
    assert.equal(row.purchase_state, "VOIDED");
    assert.equal(row.active, 0);
  } finally { mock.restore(); }
});

test("daily reconciliation follows Google page tokens", async () => {
  const env = baseEnv();
  const mock = installGoogleMock({
    purchase: {},
    voidedPages: [
      { voidedPurchases: [{ purchaseToken: "voided-page-one" }], tokenPagination: { nextPageToken: "page-two" } },
      { voidedPurchases: [{ purchaseToken: "voided-page-two" }] }
    ]
  });
  try {
    let task;
    await worker.scheduled({}, env, { waitUntil(promise) { task = promise; } });
    await task;
    assert.equal(env.DB.rows.size, 2);
    assert.equal(mock.calls.filter(x => x.url.includes("/purchases/voidedpurchases?")).length, 2);
  } finally { mock.restore(); }
});
