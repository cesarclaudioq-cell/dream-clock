# DREAM CLOCK 5.2.15 — Candidate status (2026-12-12)

## Branch and protection

- Candidate branch: `dream-clock-5.2.15-stable-premium-candidate`.
- Base: `dream-clock-5.2.14-working-app-monetization`, the Preview2 lineage identified as the better-preserved working app.
- This branch is isolated. It does not update `main`, the Alpha/tester branch, or the installed Preview2 package.
- Native alarm engine files (AlarmActivity, AlarmReceiver, AlarmStore, AlarmScheduler, AlarmSoundService, AlarmBootReceiver, AlarmStopReceiver, AlarmSnoozeReceiver and TimerReceiver) were not edited.

## Changes prepared

- Candidate version: versionCode 30, versionName 5.2.15.
- Retains the 38-entry Premium pet catalogue and all corresponding selector options from the stable base.
- Resolves the two bundled free-video aliases to their private on-device files when saving alarms, while leaving user-selected video paths unchanged.
- Adds a native refresh hook for the Google Play product query.
- Incorporates updated Play Billing product diagnostics and a safe product refresh method.
- Incorporates adult-only ad eligibility, delayed UMP initialization, privacy-options state refresh and bounded banner retry behavior. The age value is explicitly a self-declared choice, not a verified identity.
- Prevents the Mobile Ads provider from auto-initializing before the neutral age screen and adult UMP consent flow.
- The candidate privacy policy discloses Android Auto Backup, which remains enabled.
- Adds a CI assertion that all 38 Premium pets have both a selector option and an existing image asset.

## Backend and monetization status

- The existing Worker and D1 were deployed/reused on 2026-12-11 in GitHub Actions run #78 (ID `48800478472`). That run confirmed `/health`, `/ready`, D1, Google service-account OAuth, and the one-time product with an active legacy-compatible option and AR among priced regions.
- The `/play-product-check` response confirms regional availability, not the localized price amount shown to an individual user.
- The deployed Worker still uses legacy entitlement response keys. The Android client uses `dreamclock_*` keys. Candidate Worker source and tests have been aligned, but the live Worker still needs a protected manual redeploy from this branch.
- Android push builds keep purchases disabled. The Android workflow only allows an enabled License Tester build after explicit dispatch and successful Worker checks.
- Ads are enabled only behind the adult age choice and UMP; all automatic CI builds use Google's test banner ID.
- No production app has been uploaded or published by this candidate.

## Current automated checks

- Premium Cloudflare candidate run #86 completed successfully: **15/15 Worker unit tests passed**, JavaScript syntax and Wrangler dry-run passed. Actual deploy was skipped by design.
- Android run #595 produced the signed candidate APK/AAB and verified code 30 / versionName 5.2.15 and official package identity, but stopped at a CI guard because the stable store UI did not yet expose the re-query control/purchase-gate status.
- That missing UI was added in commit `e9027bcb5ee4fd379406aca3e83846db018b86c1`. Android run #596 is rebuilding that corrected source; final success and artifacts are still pending.
- `DATA-SAFETY-DRAFT-CODE30.md`, `PLAY-CONSOLE-DECLARATIONS-ES.md`, and `PLAY-STORE-LISTING-DRAFT.md` are preparation drafts, not completed Play Console submissions.
- Public Pages privacy source was updated on `dream-clock-produccion-preparacion`. GitHub Pages deployment run ID `48935169868` completed successfully. The URL could not be independently opened from this session, so external content visibility still needs a quick browser check.
- A CI green result verifies static/package checks; it does not prove behavior on a physical phone, a real Billing purchase, or Play policy approval.

## Remaining external release gates

1. From GitHub Actions, run `DREAM CLOCK Premium Cloudflare Candidate Checks` on this candidate branch and choose `DEPLOY_DREAM_CLOCK_PREMIUM`. This updates the existing Worker only; it must not recreate D1.
2. After the Worker is redeployed, run the Android workflow with `ENABLE_FOR_LICENSE_TEST_AFTER_WORKER_DEPLOYED` and ads mode TEST.
3. Upload that AAB to the Alpha/closed test track, install it from Google Play and make a License Tester purchase. Verify displayed localized price, `verified=true`, four Premium entitlements, restore, pending/cancelled states and refund/void handling.
4. Complete device checks for notification permission, exact alarms, full-screen alarm UI, native audio picker, free-video playback and Stop/Snooze.
5. Record the actual foreground-service demo video required by Play Console declarations.
6. Decide whether to keep Android Auto Backup or exclude private media folders using tested backup rules. Do not change this automatically because it may affect alarm/media restore.
7. Complete Data safety, target audience/Families, ads, content rating, privacy policy, store listing and publish UMP consent messages in AdMob.
8. Switch from test banner IDs to production IDs only after consent, age gate, privacy options, AdMob setup and Play declarations are reviewed and tested.

This is a preparation record, not a claim that Premium sales or public release are live.
