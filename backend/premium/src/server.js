import express from "express";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import { Firestore, FieldValue } from "@google-cloud/firestore";
import { google } from "googleapis";
import { OAuth2Client } from "google-auth-library";
import { createHash } from "node:crypto";
import { PACKAGE_NAME, PRODUCTS, productForPurchase, stateForPurchase, isValidPurchaseToken, isVoidedPurchaseRecord } from "./catalog.js";
import { evaluatePurchase, purchaseNeedsAcknowledgement } from "./purchase-policy.js";

const PORT = Number(process.env.PORT || 8080);
const PROJECT_ID = process.env.GOOGLE_CLOUD_PROJECT;
const SERVICE_URL = process.env.SERVICE_URL;
const RTDN_SERVICE_ACCOUNT = process.env.RTDN_SERVICE_ACCOUNT_EMAIL;
const RECONCILE_SERVICE_ACCOUNT = process.env.RECONCILE_SERVICE_ACCOUNT_EMAIL;
const db = new Firestore(PROJECT_ID ? { projectId: PROJECT_ID } : undefined);
const auth = new google.auth.GoogleAuth({ scopes: ["https://www.googleapis.com/auth/androidpublisher"] });
const publisher = google.androidpublisher({ version: "v3", auth });
const oidc = new OAuth2Client();

const app = express();
app.disable("x-powered-by");
app.set("trust proxy", 1);
app.use(helmet());
app.use(express.json({ limit: "32kb", type: "application/json" }));
app.use("/v1/verify", rateLimit({ windowMs: 60_000, limit: 20, standardHeaders: true, legacyHeaders: false }));

const tokenHash = token => createHash("sha256").update(token, "utf8").digest("hex");
const entitlements = productId => Object.fromEntries(
  (PRODUCTS[productId] ?? []).map(entitlement => [entitlement, true])
);

function validToken(token) { return isValidPurchaseToken(token); }

async function readPlayPurchase(token) {
  const { data } = await publisher.purchases.productsv2.getproductpurchasev2({
    packageName: PACKAGE_NAME,
    token
  });
  return data;
}

async function storeVerifiedPurchase(token, purchase, productId) {
  const digest = tokenHash(token);
  const ref = db.collection("premiumPurchases").doc(digest);
  const state = stateForPurchase(purchase);
  const verified = state === "PURCHASED" && productForPurchase(purchase) === productId;
  let permanentlyVoided = false;
  await db.runTransaction(async tx => {
    const old = await tx.get(ref);
    // A trusted Voided Purchase notification is terminal even when it arrived
    // before the first client verification and the tombstone has no productId.
    // Check this before product binding so a later retry can never revive access.
    if (old.exists && isVoidedPurchaseRecord(old.data())) {
      permanentlyVoided = true;
      return;
    }
    if (old.exists && old.get("productId") && old.get("productId") !== productId) {
      throw new Error("PURCHASE_TOKEN_PRODUCT_CONFLICT");
    }
    tx.set(ref, {
      packageName: PACKAGE_NAME,
      productId,
      entitlement: PRODUCTS[productId],
      purchaseState: state,
      active: verified,
      orderId: purchase.orderId ?? null,
      regionCode: purchase.regionCode ?? null,
      purchaseCompletionTime: purchase.purchaseCompletionTime ?? null,
      acknowledgementState: purchase.acknowledgementState ?? null,
      tokenHash: digest,
      updatedAt: FieldValue.serverTimestamp(),
      createdAt: old.exists ? old.get("createdAt") : FieldValue.serverTimestamp()
    }, { merge: true });
  });
  const granted = verified && !permanentlyVoided;
  return { verified: granted, state: permanentlyVoided ? "VOIDED" : state,
    entitlement: granted ? PRODUCTS[productId] : null };
}

async function acknowledgeIfNeeded(token, productId, purchase) {
  if (!purchaseNeedsAcknowledgement(purchase)) return;
  await publisher.purchases.products.acknowledge({
    packageName: PACKAGE_NAME,
    productId,
    token,
    requestBody: { developerPayload: "dream-clock-server-verified" }
  });
}

app.get("/health", (_req, res) => res.status(200).json({ ok: true, service: "dream-clock-premium-verifier" }));

app.post("/v1/verify", async (req, res) => {
  const { packageName, productId, purchaseToken } = req.body ?? {};
  if (packageName !== PACKAGE_NAME || !Object.hasOwn(PRODUCTS, productId) || !validToken(purchaseToken)) {
    return res.status(400).json({ verified: false, error: "INVALID_REQUEST" });
  }
  try {
    const purchase = await readPlayPurchase(purchaseToken);
    const decision = evaluatePurchase(purchase, productId);
    if (decision.reason === "PRODUCT_MISMATCH" || decision.reason === "PRODUCT_NOT_ALLOWED") {
      return res.status(403).json({ verified: false, error: decision.reason });
    }
    // Acknowledge before persisting an active entitlement. If acknowledgement fails,
    // fail closed; the client can retry and Google Play will report the pending ack.
    await acknowledgeIfNeeded(purchaseToken, productId, purchase);
    const result = await storeVerifiedPurchase(purchaseToken, purchase, productId);
    if (!result.verified) {
      return res.status(202).json({ verified: false, state: result.state, entitlements: {} });
    }
    return res.status(200).json({
      verified: true,
      productId,
      entitlement: result.entitlement,
      entitlements: entitlements(productId),
      state: result.state
    });
  } catch (error) {
    if (error.message === "PURCHASE_TOKEN_PRODUCT_CONFLICT") {
      return res.status(409).json({ verified: false, error: "TOKEN_ALREADY_BOUND" });
    }
    // Fail closed. Never grant from client claims or local SharedPreferences.
    console.error("purchase verification failed", { code: error.code ?? "UNKNOWN" });
    return res.status(503).json({ verified: false, error: "VERIFICATION_UNAVAILABLE" });
  }
});

async function verifyRtdnIdentity(req) {
  if (!SERVICE_URL || !RTDN_SERVICE_ACCOUNT) throw new Error("RTDN_NOT_CONFIGURED");
  const header = req.headers.authorization ?? "";
  const match = header.match(/^Bearer (.+)$/);
  if (!match) throw new Error("RTDN_AUTH_MISSING");
  const ticket = await oidc.verifyIdToken({ idToken: match[1], audience: SERVICE_URL });
  const payload = ticket.getPayload();
  if (!payload || payload.email !== RTDN_SERVICE_ACCOUNT || payload.email_verified !== true) {
    throw new Error("RTDN_AUTH_INVALID");
  }
}

app.post("/v1/rtdn", async (req, res) => {
  try {
    await verifyRtdnIdentity(req);
    const message = req.body?.message;
    if (!message?.data) return res.status(400).json({ error: "INVALID_PUBSUB_MESSAGE" });
    const event = JSON.parse(Buffer.from(message.data, "base64").toString("utf8"));
    if (event.packageName !== PACKAGE_NAME) return res.status(204).end();
    const notification = event.oneTimeProductNotification;
    const voided = event.voidedPurchaseNotification;
    const purchaseToken = notification?.purchaseToken ?? voided?.purchaseToken;
    if (!validToken(purchaseToken)) return res.status(204).end();

    // This service handles one-time products only. Ignore subscription voids.
    if (voided?.purchaseToken && voided.productType !== 2) return res.status(204).end();

    // A verified Voided Purchase notification is a revocation signal. Mark the
    // known token inactive immediately; do not rely on the product state endpoint
    // to represent a refund after the fact.
    if (voided?.purchaseToken) {
      const digest = tokenHash(purchaseToken);
      const ref = db.collection("premiumPurchases").doc(digest);
      await db.runTransaction(async tx => {
        const snapshot = await tx.get(ref);
        // Persist a tombstone even if the voided notification arrives before the
        // client ever calls /v1/verify. Otherwise a later retry could grant it.
        tx.set(ref, {
          ...(snapshot.exists ? {} : {
            packageName: PACKAGE_NAME,
            tokenHash: digest,
            createdAt: FieldValue.serverTimestamp()
          }),
          active: false,
          purchaseState: "VOIDED",
          voidedAt: FieldValue.serverTimestamp(),
          updatedAt: FieldValue.serverTimestamp()
        }, { merge: true });
      });
      return res.status(204).end();
    }

    // The current RTDN schema calls the product field "sku". Verify it against
    // the authoritative Play API response; never grant from the notification body.
    if (notification && ![1, 2].includes(Number(notification.notificationType))) {
      return res.status(204).end();
    }
    // Re-query Play; acknowledge a valid purchase here too, so a device that
    // loses connectivity cannot leave a successful purchase unacknowledged.
    const purchase = await readPlayPurchase(purchaseToken);
    const productId = productForPurchase(purchase);
    if (!productId) return res.status(204).end();
    if (notification?.sku && notification.sku !== productId) return res.status(204).end();
    await acknowledgeIfNeeded(purchaseToken, productId, purchase);
    await storeVerifiedPurchase(purchaseToken, purchase, productId);
    return res.status(204).end();
  } catch (error) {
    console.error("RTDN processing failed", { code: error.code ?? error.message ?? "UNKNOWN" });
    return res.status(500).json({ error: "RTDN_RETRY" });
  }
});



async function verifyServiceAccountIdentity(req, expectedEmail) {
  if (!SERVICE_URL || !expectedEmail) throw new Error("SERVICE_IDENTITY_NOT_CONFIGURED");
  const header = req.headers.authorization ?? "";
  const match = header.match(/^Bearer (.+)$/);
  if (!match) throw new Error("SERVICE_AUTH_MISSING");
  const ticket = await oidc.verifyIdToken({ idToken: match[1], audience: SERVICE_URL });
  const payload = ticket.getPayload();
  if (!payload || payload.email !== expectedEmail || payload.email_verified !== true) {
    throw new Error("SERVICE_AUTH_INVALID");
  }
}

async function revokeKnownPurchaseToken(token, voidedPurchase) {
  if (!validToken(token)) return false;
  const digest = tokenHash(token);
  const ref = db.collection("premiumPurchases").doc(digest);
  return db.runTransaction(async tx => {
    const snapshot = await tx.get(ref);
    if (!snapshot.exists) return false;
    tx.set(ref, {
      active: false,
      purchaseState: "VOIDED",
      voidedAt: FieldValue.serverTimestamp(),
      voidedReason: voidedPurchase?.voidedReason ?? null,
      voidedSource: voidedPurchase?.voidedSource ?? null,
      updatedAt: FieldValue.serverTimestamp()
    }, { merge: true });
    return true;
  });
}

// Daily Cloud Scheduler reconciliation is a backstop for missed Pub/Sub RTDN events.
// Google exposes only the most recent 30 days; the endpoint intentionally scans a
// rolling 29-day window and revokes only tokens already known to this service.
app.post("/internal/reconcile-voided", async (req, res) => {
  try {
    await verifyServiceAccountIdentity(req, RECONCILE_SERVICE_ACCOUNT);
    const startTime = String(Date.now() - 29 * 24 * 60 * 60 * 1000);
    let pageToken;
    let pages = 0;
    let revoked = 0;
    let scanned = 0;
    do {
      const { data } = await publisher.purchases.voidedpurchases.list({
        packageName: PACKAGE_NAME,
        startTime,
        maxResults: 1000,
        type: 0,
        ...(pageToken ? { token: pageToken } : {})
      });
      const items = data.voidedPurchases ?? [];
      for (const item of items) {
        scanned += 1;
        if (await revokeKnownPurchaseToken(item.purchaseToken, item)) revoked += 1;
      }
      pageToken = data.tokenPagination?.nextPageToken ?? undefined;
      pages += 1;
    } while (pageToken && pages < 100);
    return res.status(200).json({
      ok: true, scanned, revoked, pages,
      morePagesPending: Boolean(pageToken),
      windowDays: 29
    });
  } catch (error) {
    console.error("voided purchase reconciliation failed", { code: error.code ?? error.message ?? "UNKNOWN" });
    return res.status(500).json({ error: "RECONCILIATION_FAILED" });
  }
});

app.use((error, _req, res, _next) => {
  if (error?.type === "entity.too.large") return res.status(413).json({ error: "PAYLOAD_TOO_LARGE" });
  console.error("request failed", { code: error.code ?? "UNKNOWN" });
  return res.status(400).json({ error: "INVALID_REQUEST" });
});

app.listen(PORT, "0.0.0.0", () => {
  console.log(`DREAM CLOCK premium verifier listening on ${PORT}`);
});