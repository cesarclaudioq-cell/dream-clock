package com.dreamclock.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.AgeRestrictedTreatment;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;

/**
 * Banner and consent management for DREAM CLOCK.
 *
 * Production safety defaults:
 * - Only adults (18+) can request ads. Under-18 and unknown/declined age bands never request ads.
 * - Google UMP is refreshed on launch and gates ad requests.
 * - BuildConfig controls serving; CI defaults to Google's test banner ID.
 * - UMP consent and the adult-only age gate are checked before each eligible ad request.
 * - AlarmActivity never contains an ad view.
 */
public final class DreamClockAds {
    private static final String PREFS = "dream_clock_ads";
    private static final String KEY_AGE_GROUP = "age_group_verified_v2";
    private static final boolean ADS_ENABLED_BY_OWNER = BuildConfig.DREAM_CLOCK_ADS_ENABLED;
    private static final String TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741";
    private static final String PRODUCTION_BANNER_AD_UNIT_ID = "ca-app-pub-6618967415887389/3299718110";

    private String getBannerAdUnitId() {
        boolean debugBuild = (activity.getApplicationInfo().flags
            & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        boolean previewBuild = activity.getPackageName().endsWith(".preview2");
        return (BuildConfig.DREAM_CLOCK_ADS_TEST_MODE || debugBuild || previewBuild)
            ? TEST_BANNER_AD_UNIT_ID : PRODUCTION_BANNER_AD_UNIT_ID;
    }

    private final Activity activity;
    private final FrameLayout host;
    // Created only after the neutral age screen has identified an adult (18+).
    private ConsentInformation consentInformation;
    private final Runnable privacyOptionsStateListener;
    private AdView adView;
    private boolean initializing;
    private boolean initialized;
    private boolean destroyed;
    private boolean adLoaded;
    private boolean consentStarted;
    private boolean consentReady;
    private boolean activityResumed;
    private boolean retryScheduled;
    private int adLoadAttempts;
    private static final int MAX_AD_LOAD_ATTEMPTS = 3;
    private static final long AD_RETRY_DELAY_MS = 15000L;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable retryBannerLoad = new Runnable() {
        @Override public void run() {
            retryScheduled = false;
            if (destroyed || !activityResumed || adView == null || adLoaded
                    || consentInformation == null || !mayRequestAds() || !consentReady
                    || !consentInformation.canRequestAds() || adLoadAttempts >= MAX_AD_LOAD_ATTEMPTS) return;
            adLoadAttempts++;
            android.util.Log.i("DREAMCLOCK_ADS", "Retrying eligible test/production banner request, attempt " + adLoadAttempts);
            adView.loadAd(new AdRequest.Builder().build());
        }
    };

    public DreamClockAds(Activity activity, FrameLayout host, Runnable privacyOptionsStateListener) {
        this.activity = activity;
        this.host = host;
        this.privacyOptionsStateListener = privacyOptionsStateListener;
        host.setVisibility(View.GONE);
    }

    /** Do not instantiate UMP until the local age screen has admitted an adult. */
    private synchronized ConsentInformation consentInfo() {
        if (consentInformation == null) {
            consentInformation = UserMessagingPlatform.getConsentInformation(activity);
        }
        return consentInformation;
    }

    private void notifyPrivacyOptionsStateChanged() {
        if (privacyOptionsStateListener != null) {
            activity.runOnUiThread(privacyOptionsStateListener);
        }
    }

    public boolean isPrivacyOptionsRequired() {
        if (!ageAllowsAds() || consentInformation == null) return false;
        return consentInformation.getPrivacyOptionsRequirementStatus()
            == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
    }

    private SharedPreferences prefs() {
        return activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Only adults (18+) are eligible for banners. Minors and unknown ages never receive ads. */
    private boolean ageAllowsAds() {
        return "adult".equals(prefs().getString(KEY_AGE_GROUP, "unset"));
    }

    private boolean mayRequestAds() {
        return ADS_ENABLED_BY_OWNER && ageAllowsAds();
    }

    public static boolean setAgeGroup(Context context, String ageGroup) {
        if (!"under13".equals(ageGroup) && !"teen".equals(ageGroup)
                && !"adult".equals(ageGroup) && !"unknown".equals(ageGroup)) return false;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_AGE_GROUP, ageGroup).apply();
        return true;
    }

    public static String getAgeGroup(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_AGE_GROUP, "unset");
    }

    /** Re-evaluate age eligibility and consent after the user changes the age band. */
    public void refresh() {
        if (destroyed) return;
        destroyAdView();
        initialized = false;
        initializing = false;
        onResume();
    }

    public void onResume() {
        activityResumed = true;
        if (destroyed) return;
        // Do not initialize advertising consent flows before an age band is
        // selected, or for anyone under 18 / unknown who never receives ad requests.
        // Only users who declare 18+ can proceed to UMP and an eligible banner.
        if (!ageAllowsAds()) {
            host.setVisibility(View.GONE);
            return;
        }
        // This is the first point at which UMP is instantiated: the local gate
        // has already established that the user belongs to the adult age band.
        consentInfo();
        // UMP consent state and privacy-options availability are refreshed on
        // the first eligible app session, independently of serving ads.
        if (!consentStarted) {
            requestConsent();
            return;
        }
        // Consent collection is independent from serving ads. Keep the banner
        // hidden until the owner enables ads and the age/consent gates pass.
        if (!mayRequestAds()) {
            host.setVisibility(View.GONE);
            return;
        }
        if (!consentReady || !consentInformation.canRequestAds()) {
            host.setVisibility(View.GONE);
            return;
        }
        if (adView != null) {
            adView.resume();
            host.setVisibility(adLoaded ? View.VISIBLE : View.GONE);
            if (!adLoaded) scheduleBannerRetry(1000L);
            return;
        }
        initializeAndLoad();
    }

    private void requestConsent() {
        if (consentStarted || destroyed) return;
        consentStarted = true;
        ConsentInformation info = consentInfo();
        ConsentRequestParameters parameters = new ConsentRequestParameters.Builder().build();
        info.requestConsentInfoUpdate(
            activity,
            parameters,
            () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, formError -> {
                if (destroyed || activity.isFinishing()) return;
                consentReady = info.canRequestAds();
                android.util.Log.i("DREAMCLOCK_ADS", "UMP consent update completed; ads eligible by consent=" + consentReady);
                notifyPrivacyOptionsStateChanged();
                if (consentReady) onResume();
                else host.setVisibility(View.GONE);
            }),
            requestError -> {
                if (destroyed || activity.isFinishing()) return;
                // UMP may retain a valid previous-session consent choice after a network error.
                consentReady = info.canRequestAds();
                android.util.Log.w("DREAMCLOCK_ADS", "UMP consent update failed: "
                    + requestError.getErrorCode() + " " + requestError.getMessage()
                    + "; using prior consent state, ads eligible=" + consentReady);
                notifyPrivacyOptionsStateChanged();
                if (consentReady) onResume();
                else host.setVisibility(View.GONE);
            }
        );
    }

    /** Entry point for the app's visible privacy-options control. */
    public void showPrivacyOptions() {
        if (destroyed) return;
        if (!ageAllowsAds()) {
            Toast.makeText(activity, "Las opciones de privacidad publicitaria no están disponibles para este grupo de edad.", Toast.LENGTH_LONG).show();
            return;
        }
        ConsentInformation info = consentInfo();
        if (info.getPrivacyOptionsRequirementStatus()
                != ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
            Toast.makeText(activity, "No hay opciones adicionales de privacidad publicitaria para cambiar en este momento.", Toast.LENGTH_LONG).show();
            return;
        }
        UserMessagingPlatform.showPrivacyOptionsForm(activity, formError -> {
            if (destroyed) return;
            consentReady = info.canRequestAds();
            notifyPrivacyOptionsStateChanged();
            if (consentReady && mayRequestAds()) refresh();
            else {
                destroyAdView();
                host.setVisibility(View.GONE);
            }
        });
    }

    private void initializeAndLoad() {
        ConsentInformation info = consentInfo();
        if (initializing || initialized || destroyed || !consentReady
                || !info.canRequestAds() || !mayRequestAds()) return;
        initializing = true;

        RequestConfiguration configuration = new RequestConfiguration.Builder()
            .setAgeRestrictedTreatment(AgeRestrictedTreatment.UNSPECIFIED)
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            .build();
        MobileAds.setRequestConfiguration(configuration);
        MobileAds.initialize(activity, status -> activity.runOnUiThread(() -> {
            initializing = false;
            if (destroyed || activity.isFinishing()) return;
            loadConfiguredBanner();
        }));
    }

    private void loadConfiguredBanner() {
        if (destroyed || !mayRequestAds() || !consentReady
                || !consentInfo().canRequestAds()) return;
        int widthDp = Math.max(1, Math.round(
            host.getResources().getDisplayMetrics().widthPixels
                / host.getResources().getDisplayMetrics().density));

        adLoadAttempts = 1;
        adView = new AdView(activity);
        adView.setAdUnitId(getBannerAdUnitId());
        android.util.Log.i("DREAMCLOCK_ADS", "Requesting anchored adaptive banner with configured ad unit; testMode="
            + BuildConfig.DREAM_CLOCK_ADS_TEST_MODE);
        adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
            activity, widthDp));
        adView.setAdListener(new AdListener() {
            @Override public void onAdLoaded() {
                adLoaded = true;
                adLoadAttempts = 0;
                retryScheduled = false;
                mainHandler.removeCallbacks(retryBannerLoad);
                android.util.Log.i("DREAMCLOCK_ADS", "Banner loaded successfully.");
                if (!destroyed && mayRequestAds() && consentInfo().canRequestAds()) {
                    host.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onAdFailedToLoad(LoadAdError error) {
                adLoaded = false;
                host.setVisibility(View.GONE);
                android.util.Log.w("DREAMCLOCK_ADS", "Banner failed to load: code="
                    + error.getCode() + ", domain=" + error.getDomain()
                    + ", message=" + error.getMessage());
                scheduleBannerRetry(AD_RETRY_DELAY_MS);
            }
        });
        host.removeAllViews();
        host.addView(adView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT));
        host.setVisibility(View.GONE);
        adView.loadAd(new AdRequest.Builder().build());
        initialized = true;
    }

    private void scheduleBannerRetry(long delayMs) {
        if (retryScheduled || destroyed || !activityResumed || adLoaded
                || adLoadAttempts >= MAX_AD_LOAD_ATTEMPTS) return;
        retryScheduled = true;
        mainHandler.postDelayed(retryBannerLoad, delayMs);
    }

    private void destroyAdView() {
        mainHandler.removeCallbacks(retryBannerLoad);
        retryScheduled = false;
        if (adView != null) {
            host.removeView(adView);
            adView.destroy();
            adView = null;
        }
        adLoaded = false;
        adLoadAttempts = 0;
        host.setVisibility(View.GONE);
    }

    public void onPause() {
        activityResumed = false;
        mainHandler.removeCallbacks(retryBannerLoad);
        retryScheduled = false;
        if (adView != null) adView.pause();
        host.setVisibility(View.GONE);
    }

    public void destroy() {
        activityResumed = false;
        destroyed = true;
        destroyAdView();
        host.removeAllViews();
        host.setVisibility(View.GONE);
    }
}
