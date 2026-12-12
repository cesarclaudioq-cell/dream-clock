# DREAM CLOCK 5.2.15 — Candidate status (2026-12-12)

## Branch and protection

- Candidate branch: `dream-clock-5.2.15-stable-premium-candidate`.
- Base: `dream-clock-5.2.14-working-app-monetization`, the Preview2 lineage identified as the better-preserved working app.
- This branch is isolated. It does not update `main`, the Alpha/tester branch, or the installed Preview2 package.
- Native alarm engine files (AlarmActivity, AlarmReceiver, AlarmStore, AlarmScheduler, AlarmSoundService, AlarmBootReceiver, AlarmStopReceiver, AlarmSnoozeReceiver and TimerReceiver) are intentionally not edited.

## Changes prepared

- Candidate version: versionCode 30, versionName 5.2.15.
- Retains the 38-entry Premium pet catalogue and all corresponding selector options from the stable base.
- Resolves the two bundled free-video aliases to their private on-device files when saving alarms, while leaving user-selected video paths unchanged.
- Adds a native refresh hook for the Google Play product query.
- Incorporates the later Play Billing product diagnostics and refresh method.
- Incorporates adult-only ad eligibility, delayed UMP initialization, privacy-options state refresh and bounded banner retry behavior.
- Prevents the Mobile Ads provider from auto-initializing before the neutral age screen and adult UMP consent flow.
- Adds a CI assertion that all 38 Premium pets have both a selector option and an existing image asset.

## Build/deployment safety

- Android build pushes keep purchases disabled by default.
- Ad requests use Google's test banner ID by default; going live requires an explicit workflow choice after consent/policy review.
- The Worker workflow runs tests and a dry-run bundle validation automatically. Actual Cloudflare deployment still requires the explicit `DEPLOY_DREAM_CLOCK_PREMIUM` selection and configured owner secrets.
- The Android workflow only enables purchases after an explicit License Tester build request and successful `/ready` and `/play-product-check` checks.
- No production app has been uploaded or published by this candidate.

## Remaining external release gates

1. Deploy the Cloudflare Worker using the owner's GitHub Actions secrets: `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID`, and `GOOGLE_SERVICE_ACCOUNT_JSON`. Do not place secret values in chat.
2. Ensure the Play product `pack_premium_dream_clock` is active with an active one-time purchase option and regional prices for the countries in which it will be sold. The current automated release gate checks AR.
3. Run one real Play License Tester purchase from an installation downloaded through the eligible Google Play test track; confirm price display, successful purchase verification, all Premium entitlements, restore, and refund/void handling.
4. Complete the live device checks for notification permission, exact alarms, full-screen alarm UI, audio picker, free-video playback and Stop/Snooze with the owner/tester device.
5. Complete the final Play Console Data safety, target-audience/families, ads, content rating, privacy policy and store listing declarations against the actual SDK behavior.
6. Switch from AdMob test banner IDs to production IDs only after UMP consent, age gate, privacy options, AdMob configuration and Play declarations have been reviewed and verified.

This file is a preparation record, not a claim that Premium purchases or public release are already live.
