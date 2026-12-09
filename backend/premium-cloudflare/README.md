# DREAM CLOCK Premium — Cloudflare Worker (candidate)

This is an isolated hosting candidate. It does not change the stable Android release or the Cloud Run implementation.

## Important deployment gates

- Create a Cloudflare Workers + D1 free account only; do not select a paid plan.
- Create the D1 database and apply `schema.sql`.
- Replace the D1 database ID in `wrangler.toml`.
- Configure secrets `GOOGLE_SERVICE_ACCOUNT_JSON` (service-account JSON with Android Publisher API access). Never commit this secret or paste it into chat.
- Configure the RTDN push service account email and exact Worker URL audience.
- Configure the Google Play RTDN Pub/Sub push subscription to target `/v1/rtdn` with OIDC authentication.
- Grant the service account the required Play Console app permissions.
- Only after end-to-end tests should Android candidate configuration point to this Worker URL.

## Current implementation status

The Worker implements health, server-side ProductPurchaseV2 verification, purchase acknowledgement, D1 token-hash storage, and authenticated RTDN processing. It is a candidate, not production-ready.

The scheduled trigger now queries Google's voided-purchases API for a rolling 29-day window and revokes matching known token hashes. This still requires real Cloudflare Cron/D1 and Play API integration tests. The RTDN OIDC verification currently uses Google's tokeninfo endpoint; validate its claims and operational suitability with real Pub/Sub push test messages. Add automated unit/integration tests and run a Wrangler dry-run before deployment.

No billing, paid Cloudflare plan, Play Console settings, Android build, or production deployment is changed by these files.
