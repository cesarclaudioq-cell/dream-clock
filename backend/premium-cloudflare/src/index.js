const PRODUCT_ID = "pack_premium_dream_clock";
const ENTITLEMENTS = ["premium_pets", "premium_themes", "premium_accessories", "custom_alarm_videos"];
const PLAY_SCOPE = "https://www.googleapis.com/auth/androidpublisher";
const TOKEN_URL = "https://oauth2.googleapis.com/token";
const PLAY_API = "https://androidpublisher.googleapis.com/androidpublisher/v3";

function json(data, status = 200) {
  return new Response(JSON.stringify(data), { status, headers: { "content-type": "application/json", "cache-control": "no-store" } });
}
function b64url(bytes) {
  let binary = "";
  for (const b of new Uint8Array(bytes)) binary += String.fromCharCode(b);
  return btoa(binary).replace(/=/g, "").replace(/\+/g, "-").replace(/\//g, "_");
}
function enc(value) { return new TextEncoder().encode(value); }
async function sha256(value) {
  const digest = await crypto.subtle.digest("SHA-256", enc(value));
  return [...new Uint8Array(digest)].map(x => x.toString(16).padStart(2, "0")).join("");
}
async function accessToken(env) {
  const key = JSON.parse(env.GOOGLE_SERVICE_ACCOUNT_JSON);
  const now = Math.floor(Date.now() / 1000);
  const header = b64url(enc(JSON.stringify({ alg: "RS256", typ: "JWT" })));
  const claim = b64url(enc(JSON.stringify({ iss: key.client_email, scope: PLAY_SCOPE, aud: TOKEN_URL, iat: now, exp: now + 3600 })));
  const unsigned = header + "." + claim;
  const pem = key.private_key.replace(/-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\s/g, "");
  const binary = Uint8Array.from(atob(pem), c => c.charCodeAt(0));
  const privateKey = await crypto.subtle.importKey("pkcs8", binary, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["sign"]);
  const signature = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", privateKey, enc(unsigned));
  const assertion = unsigned + "." + b64url(signature);
  const response = await fetch(TOKEN_URL, { method: "POST", headers: { "content-type": "application/x-www-form-urlencoded" }, body: new URLSearchParams({ grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer", assertion }) });
  if (!response.ok) throw new Error("GOOGLE_AUTH_FAILED");
  return (await response.json()).access_token;
}
async function playRequest(env, path, options = {}) {
  const token = await accessToken(env);
  const response = await fetch(PLAY_API + path, { ...options, headers: { authorization: "Bearer " + token, ...(options.headers || {}) } });
  if (!response.ok) throw new Error("PLAY_API_" + response.status);
  return response.status === 204 ? null : response.json();
}
function validToken(token) { return typeof token === "string" && token.length > 0 && token.length <= 4096 && /^[\x21-\x7E]+$/.test(token); }
async function verifyPurchase(env, purchaseToken) {
  const data = await playRequest(env, "/applications/" + encodeURIComponent(env.PACKAGE_NAME) + "/purchases/productsv2/tokens/" + encodeURIComponent(purchaseToken));
  const lines = data.productLineItem || [];
  const state = data.purchaseStateContext?.purchaseState || "PURCHASE_STATE_UNSPECIFIED";
  return { data, state, productId: lines.length === 1 ? lines[0].productId : null };
}
async function acknowledge(env, purchaseToken, productId, data) {
  if (data.acknowledgementState === "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED") return;
  const token = await accessToken(env);
  const url = PLAY_API + "/applications/" + encodeURIComponent(env.PACKAGE_NAME) + "/purchases/products/" + encodeURIComponent(productId) + "/tokens/" + encodeURIComponent(purchaseToken) + ":acknowledge";
  const response = await fetch(url, { method: "POST", headers: { authorization: "Bearer " + token, "content-type": "application/json" }, body: JSON.stringify({ developerPayload: "dream-clock-server-verified" }) });
  if (!response.ok) throw new Error("PLAY_ACK_FAILED_" + response.status);
}
async function verifyRtdn(request, env) {
  const auth = request.headers.get("authorization") || "";
  const match = auth.match(/^Bearer (.+)$/);
  if (!match) return false;
  const response = await fetch("https://oauth2.googleapis.com/tokeninfo?id_token=" + encodeURIComponent(match[1]));
  if (!response.ok) return false;
  const p = await response.json();
  return p.aud === env.RTDN_AUDIENCE && p.email === env.RTDN_SERVICE_ACCOUNT_EMAIL && (p.email_verified === true || p.email_verified === "true");
}
async function verifyHandler(request, env) {
  const body = await request.json().catch(() => ({}));
  if (body.packageName !== env.PACKAGE_NAME || body.productId !== PRODUCT_ID || !validToken(body.purchaseToken)) return json({ verified: false, error: "INVALID_REQUEST" }, 400);
  try {
    const { data, state, productId } = await verifyPurchase(env, body.purchaseToken);
    if (productId !== PRODUCT_ID) return json({ verified: false, error: "PRODUCT_MISMATCH" }, 403);
    if (state !== "PURCHASED") return json({ verified: false, state, entitlements: {} }, 202);
    await acknowledge(env, body.purchaseToken, productId, data);
    const hash = await sha256(body.purchaseToken);
    const prior = await env.DB.prepare("SELECT purchase_state FROM premium_purchases WHERE token_hash = ?").bind(hash).first();
    if (prior?.purchase_state === "VOIDED") return json({ verified: false, state: "VOIDED", entitlements: {} }, 202);
    await env.DB.prepare("INSERT INTO premium_purchases(token_hash,product_id,package_name,purchase_state,active,order_id,updated_at) VALUES(?,?,?,?,1,?,CURRENT_TIMESTAMP) ON CONFLICT(token_hash) DO UPDATE SET purchase_state=excluded.purchase_state,active=1,order_id=excluded.order_id,updated_at=CURRENT_TIMESTAMP WHERE premium_purchases.purchase_state != 'VOIDED'")
      .bind(hash, productId, env.PACKAGE_NAME, state, data.orderId || null).run();
    const finalState = await env.DB.prepare("SELECT purchase_state,active FROM premium_purchases WHERE token_hash=?").bind(hash).first();
    if (!finalState || finalState.purchase_state === "VOIDED" || finalState.active !== 1) return json({ verified: false, state: "VOIDED", entitlements: {} }, 202);
    return json({ verified: true, productId, entitlement: ENTITLEMENTS, entitlements: Object.fromEntries(ENTITLEMENTS.map(x => [x, true])), state });
  } catch (e) {
    console.error("purchase verification failed", e.message);
    return json({ verified: false, error: "VERIFICATION_UNAVAILABLE" }, 503);
  }
}
async function rtdnHandler(request, env) {
  if (!await verifyRtdn(request, env)) return json({ error: "UNAUTHORIZED" }, 401);
  const body = await request.json().catch(() => ({}));
  if (!body.message?.data) return json({ error: "INVALID_MESSAGE" }, 400);
  let event;
  try { event = JSON.parse(atob(body.message.data)); } catch { return json({ error: "INVALID_MESSAGE" }, 400); }
  if (event.packageName !== env.PACKAGE_NAME) return new Response(null, { status: 204 });
  const n = event.oneTimeProductNotification;
  const v = event.voidedPurchaseNotification;
  const purchaseToken = n?.purchaseToken || v?.purchaseToken;
  if (!validToken(purchaseToken)) return new Response(null, { status: 204 });
  const hash = await sha256(purchaseToken);
  if (v?.purchaseToken) {
    if (Number(v.productType) === 2) {
      await env.DB.prepare("INSERT INTO premium_purchases(token_hash,product_id,package_name,purchase_state,active,updated_at,voided_at) VALUES(?,?,?,'VOIDED',0,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP) ON CONFLICT(token_hash) DO UPDATE SET purchase_state='VOIDED',active=0,updated_at=CURRENT_TIMESTAMP,voided_at=CURRENT_TIMESTAMP")
        .bind(hash, PRODUCT_ID, env.PACKAGE_NAME).run();
    }
    return new Response(null, { status: 204 });
  }
  if (!n || ![1,2].includes(Number(n.notificationType))) return new Response(null, { status: 204 });
  const { data, state, productId } = await verifyPurchase(env, purchaseToken);
  if (productId !== PRODUCT_ID || (n.sku && n.sku !== productId)) return new Response(null, { status: 204 });
  if (state === "PURCHASED") await acknowledge(env, purchaseToken, productId, data);
  const prior = await env.DB.prepare("SELECT purchase_state FROM premium_purchases WHERE token_hash=?").bind(hash).first();
  if (prior?.purchase_state === "VOIDED") return new Response(null, { status: 204 });
  await env.DB.prepare("INSERT INTO premium_purchases(token_hash,product_id,package_name,purchase_state,active,order_id,updated_at) VALUES(?,?,?,?,?,?,CURRENT_TIMESTAMP) ON CONFLICT(token_hash) DO UPDATE SET purchase_state=excluded.purchase_state,active=excluded.active,order_id=excluded.order_id,updated_at=CURRENT_TIMESTAMP WHERE premium_purchases.purchase_state != 'VOIDED'")
    .bind(hash, productId, env.PACKAGE_NAME, state, state === "PURCHASED" ? 1 : 0, data.orderId || null).run();
  return new Response(null, { status: 204 });
}
export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") return json({ ok: true, service: "dream-clock-premium-verifier" });
    if (request.method === "POST" && url.pathname === "/v1/verify") return verifyHandler(request, env);
    if (request.method === "POST" && url.pathname === "/v1/rtdn") return rtdnHandler(request, env);
    return json({ error: "NOT_FOUND" }, 404);
  },
  async scheduled(_event, env, ctx) {
    ctx.waitUntil((async () => {
      // Google exposes a rolling 30-day voided-purchase window. Reconcile the
      // latest 29 days and revoke only tokens already known to this service.
      const startTime = String(Date.now() - 29 * 24 * 60 * 60 * 1000);
      let pageToken;
      let pages = 0;
      do {
        const query = new URLSearchParams({ startTime, maxResults: "1000", type: "0" });
        if (pageToken) query.set("token", pageToken);
        const result = await playRequest(env,
          "/applications/" + encodeURIComponent(env.PACKAGE_NAME) +
          "/purchases/voidedpurchases?" + query.toString());
        for (const item of result.voidedPurchases || []) {
          if (!validToken(item.purchaseToken)) continue;
          const hash = await sha256(item.purchaseToken);
          await env.DB.prepare("UPDATE premium_purchases SET purchase_state='VOIDED',active=0,updated_at=CURRENT_TIMESTAMP,voided_at=CURRENT_TIMESTAMP WHERE token_hash=?")
            .bind(hash).run();
        }
        pageToken = result.tokenPagination?.nextPageToken || undefined;
        pages += 1;
      } while (pageToken && pages < 100);
      if (pageToken) throw new Error("VOIDED_PURCHASE_RECONCILIATION_PAGE_LIMIT");
    })());
  }
};
