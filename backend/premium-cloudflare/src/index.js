const PRODUCT_ID = "pack_premium_dream_clock";
const ENTITLEMENTS = ["dreamclock_pets_pack", "dreamclock_themes_pack", "dreamclock_accessories_pack", "dreamclock_alarm_video"];
const PLAY_SCOPE = "https://www.googleapis.com/auth/androidpublisher";
const TOKEN_URL = "https://oauth2.googleapis.com/token";
const PLAY_API = "https://androidpublisher.googleapis.com/androidpublisher/v3";
const VOIDED_WINDOW_MS = 29 * 24 * 60 * 60 * 1000;

function json(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "content-type": "application/json", "cache-control": "no-store" }
  });
}
function b64url(bytes) {
  let binary = "";
  for (const b of new Uint8Array(bytes)) binary += String.fromCharCode(b);
  return btoa(binary).replace(/=/g, "").replace(/\+/g, "-").replace(/\//g, "_");
}
function enc(value) { return new TextEncoder().encode(value); }

export async function sha256(value) {
  const digest = await crypto.subtle.digest("SHA-256", enc(value));
  return [...new Uint8Array(digest)].map(x => x.toString(16).padStart(2, "0")).join("");
}
export function validPurchaseToken(token) {
  return typeof token === "string" && token.length > 0 && token.length <= 4096
    && /^[\x21-\x7E]+$/.test(token);
}
export function parsePlayPurchase(data) {
  const lines = data?.productLineItem ?? [];
  return {
    state: data?.purchaseStateContext?.purchaseState ?? "PURCHASE_STATE_UNSPECIFIED",
    productId: lines.length === 1 ? lines[0]?.productId ?? null : null
  };
}

async function accessToken(env) {
  if (!env.GOOGLE_SERVICE_ACCOUNT_JSON) throw new Error("GOOGLE_SERVICE_ACCOUNT_SECRET_MISSING");
  const key = JSON.parse(env.GOOGLE_SERVICE_ACCOUNT_JSON);
  if (!key.client_email || !key.private_key) throw new Error("GOOGLE_SERVICE_ACCOUNT_SECRET_INVALID");
  const now = Math.floor(Date.now() / 1000);
  const header = b64url(enc(JSON.stringify({ alg: "RS256", typ: "JWT", kid: key.private_key_id })));
  const claim = b64url(enc(JSON.stringify({
    iss: key.client_email,
    scope: PLAY_SCOPE,
    aud: TOKEN_URL,
    iat: now,
    exp: now + 3600
  })));
  const unsigned = header + "." + claim;
  const pem = key.private_key.replace(/-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\s/g, "");
  const binary = Uint8Array.from(atob(pem), c => c.charCodeAt(0));
  const privateKey = await crypto.subtle.importKey(
    "pkcs8", binary, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["sign"]
  );
  const signature = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", privateKey, enc(unsigned));
  const assertion = unsigned + "." + b64url(signature);
  const response = await fetch(TOKEN_URL, {
    method: "POST",
    headers: { "content-type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion
    })
  });
  if (!response.ok) throw new Error("GOOGLE_AUTH_FAILED_" + response.status);
  const result = await response.json();
  if (!result.access_token) throw new Error("GOOGLE_ACCESS_TOKEN_MISSING");
  return result.access_token;
}

async function playRequest(env, path, options = {}) {
  const token = await accessToken(env);
  const response = await fetch(PLAY_API + path, {
    ...options,
    headers: { authorization: "Bearer " + token, ...(options.headers || {}) }
  });
  if (!response.ok) throw new Error("PLAY_API_" + response.status);
  return response.status === 204 ? null : response.json();
}

async function readPlayPurchase(env, purchaseToken) {
  const path = "/applications/" + encodeURIComponent(env.PACKAGE_NAME)
    + "/purchases/productsv2/tokens/" + encodeURIComponent(purchaseToken);
  const data = await playRequest(env, path);
  return { data, ...parsePlayPurchase(data) };
}

async function readPlayProduct(env) {
  const path = "/applications/" + encodeURIComponent(env.PACKAGE_NAME)
    + "/oneTimeProducts/" + encodeURIComponent(PRODUCT_ID);
  return playRequest(env, path);
}

async function productCheckHandler(env) {
  try {
    const product = await readPlayProduct(env);
    if (!product || product.productId !== PRODUCT_ID) {
      return json({
        ok: true,
        productExists: false,
        productId: PRODUCT_ID,
        error: "PRODUCT_NOT_FOUND"
      });
    }
    const purchaseOptions = Array.isArray(product.purchaseOptions) ? product.purchaseOptions : [];
    const activeLegacyBuyOptions = purchaseOptions.filter(option =>
      option.state === "ACTIVE" && option.buyOption?.legacyCompatible === true
    );
    const pricedRegions = [...new Set(activeLegacyBuyOptions.flatMap(option =>
      (option.regionalPricingAndAvailabilityConfigs || [])
        .filter(region => region.availability === "AVAILABLE" && region.price)
        .map(region => region.regionCode)
    ))];
    return json({
      ok: true,
      productExists: true,
      productId: product.productId || PRODUCT_ID,
      activePurchaseOptionCount: purchaseOptions.filter(option => option.state === "ACTIVE").length,
      activeLegacyCompatiblePurchase: activeLegacyBuyOptions.length > 0,
      pricedRegions
    });
  } catch (error) {
    if (error.message === "PLAY_API_404") {
      return json({
        ok: true,
        productExists: false,
        productId: PRODUCT_ID,
        error: "PRODUCT_NOT_FOUND"
      });
    }
    if (error.message === "PLAY_API_403") {
      return json({
        ok: false,
        productExists: null,
        error: "PLAY_API_PERMISSION_DENIED"
      }, 403);
    }
    console.error("Play product check failed", error.message);
    return json({ ok: false, productExists: null, error: "PRODUCT_CHECK_FAILED" }, 503);
  }
}


async function acknowledgeIfNeeded(env, purchaseToken, productId, data) {
  if (data.acknowledgementState === "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED") return;
  const token = await accessToken(env);
  const url = PLAY_API + "/applications/" + encodeURIComponent(env.PACKAGE_NAME)
    + "/purchases/products/" + encodeURIComponent(productId)
    + "/tokens/" + encodeURIComponent(purchaseToken) + ":acknowledge";
  const response = await fetch(url, {
    method: "POST",
    headers: { authorization: "Bearer " + token, "content-type": "application/json" },
    body: JSON.stringify({ developerPayload: "dream-clock-server-verified" })
  });
  if (!response.ok) throw new Error("PLAY_ACK_FAILED_" + response.status);
}

async function verifyHandler(request, env) {
  const rawBody = await request.text();
  if (enc(rawBody).byteLength > 8192) return json({ verified: false, error: "PAYLOAD_TOO_LARGE" }, 413);
  let body;
  try { body = JSON.parse(rawBody); } catch { return json({ verified: false, error: "INVALID_JSON" }, 400); }
  if (!body || body.packageName !== env.PACKAGE_NAME || body.productId !== PRODUCT_ID
      || !validPurchaseToken(body.purchaseToken)) {
    return json({ verified: false, error: "INVALID_REQUEST" }, 400);
  }
  try {
    const { data, state, productId } = await readPlayPurchase(env, body.purchaseToken);
    if (productId !== PRODUCT_ID) return json({ verified: false, error: "PRODUCT_MISMATCH" }, 403);
    if (state !== "PURCHASED") {
      return json({ verified: false, state, entitlements: {} }, 202);
    }

    // A previously recorded void is terminal. Check before acknowledgement or grant.
    const hash = await sha256(body.purchaseToken);
    const prior = await env.DB.prepare(
      "SELECT purchase_state FROM premium_purchases WHERE token_hash = ?"
    ).bind(hash).first();
    if (prior?.purchase_state === "VOIDED") {
      return json({ verified: false, state: "VOIDED", entitlements: {} }, 202);
    }

    await acknowledgeIfNeeded(env, body.purchaseToken, productId, data);
    await env.DB.prepare(
      "INSERT INTO premium_purchases(token_hash,product_id,package_name,purchase_state,active,order_id,updated_at) " +
      "VALUES(?,?,?,?,1,?,CURRENT_TIMESTAMP) " +
      "ON CONFLICT(token_hash) DO UPDATE SET purchase_state=excluded.purchase_state,active=1," +
      "order_id=excluded.order_id,updated_at=CURRENT_TIMESTAMP " +
      "WHERE premium_purchases.purchase_state != 'VOIDED'"
    ).bind(hash, productId, env.PACKAGE_NAME, state, data.orderId || null).run();

    // Read back after write to ensure a concurrent refund/cron cannot be overwritten.
    const finalState = await env.DB.prepare(
      "SELECT purchase_state,active FROM premium_purchases WHERE token_hash = ?"
    ).bind(hash).first();
    if (!finalState || finalState.purchase_state === "VOIDED" || Number(finalState.active) !== 1) {
      return json({ verified: false, state: "VOIDED", entitlements: {} }, 202);
    }
    return json({
      verified: true,
      productId,
      entitlements: Object.fromEntries(ENTITLEMENTS.map(x => [x, true])),
      state
    });
  } catch (error) {
    console.error("purchase verification failed", error.message);
    return json({ verified: false, error: "VERIFICATION_UNAVAILABLE" }, 503);
  }
}

async function reconcileVoidedPurchases(env) {
  const startTime = String(Date.now() - VOIDED_WINDOW_MS);
  let pageToken;
  let pages = 0;
  let scanned = 0;
  let revoked = 0;
  do {
    const query = new URLSearchParams({ startTime, maxResults: "1000", type: "0" });
    if (pageToken) query.set("token", pageToken);
    const result = await playRequest(
      env,
      "/applications/" + encodeURIComponent(env.PACKAGE_NAME)
        + "/purchases/voidedpurchases?" + query.toString()
    );
    for (const item of result?.voidedPurchases ?? []) {
      if (!validPurchaseToken(item.purchaseToken)) continue;
      scanned += 1;
      const hash = await sha256(item.purchaseToken);
      // Insert a tombstone too, including when a refund arrives before first verify.
      const write = await env.DB.prepare(
        "INSERT INTO premium_purchases(token_hash,product_id,package_name,purchase_state,active,order_id,updated_at,voided_at) " +
        "VALUES(?,?,?,'VOIDED',0,?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP) " +
        "ON CONFLICT(token_hash) DO UPDATE SET purchase_state='VOIDED',active=0," +
        "order_id=COALESCE(excluded.order_id,premium_purchases.order_id)," +
        "updated_at=CURRENT_TIMESTAMP,voided_at=CURRENT_TIMESTAMP"
      ).bind(hash, PRODUCT_ID, env.PACKAGE_NAME, item.orderId || null).run();
      if (write?.meta?.changes !== 0) revoked += 1;
    }
    pageToken = result?.tokenPagination?.nextPageToken || undefined;
    pages += 1;
  } while (pageToken && pages < 100);
  if (pageToken) throw new Error("VOIDED_PURCHASE_RECONCILIATION_PAGE_LIMIT");
  return { scanned, revoked, pages, windowDays: 29 };
}

async function readinessHandler(env) {
  try {
    if (!env.DB || !env.GOOGLE_SERVICE_ACCOUNT_JSON) {
      return json({ ok: false, ready: false, error: "SERVICE_CONFIGURATION_INCOMPLETE" }, 503);
    }
    const table = await env.DB.prepare(
      "SELECT name FROM sqlite_master WHERE type='table' AND name='premium_purchases'"
    ).first();
    if (!table) {
      return json({ ok: false, ready: false, error: "DATABASE_SCHEMA_MISSING" }, 503);
    }
    // This confirms the service-account key can mint an OAuth token.
    // Play Console application permissions still require a real purchase test.
    await accessToken(env);
    return json({
      ok: true,
      ready: true,
      checks: { database: "ok", googleServiceAccountOAuth: "ok" },
      playDeveloperApiPermissions: "not_yet_tested"
    });
  } catch (error) {
    console.error("readiness check failed", error.message);
    return json({ ok: false, ready: false, error: "SERVICE_NOT_READY" }, 503);
  }
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") {
      return json({ ok: true, service: "dream-clock-premium-verifier" });
    }
    if (request.method === "GET" && url.pathname === "/ready") {
      return readinessHandler(env);
    }
    if (request.method === "GET" && url.pathname === "/play-product-check") {
      return productCheckHandler(env);
    }
    if (request.method === "POST" && url.pathname === "/v1/verify") {
      if (!request.headers.get("content-type")?.includes("application/json")) {
        return json({ verified: false, error: "JSON_REQUIRED" }, 415);
      }
      return verifyHandler(request, env);
    }
    return json({ error: "NOT_FOUND" }, 404);
  },
  async scheduled(_event, env, ctx) {
    ctx.waitUntil((async () => {
      try {
        const result = await reconcileVoidedPurchases(env);
        console.log("DREAM CLOCK voided purchase reconciliation completed", result);
      } catch (error) {
        console.error("DREAM CLOCK voided purchase reconciliation failed", error.message);
        throw error;
      }
    })());
  }
};
