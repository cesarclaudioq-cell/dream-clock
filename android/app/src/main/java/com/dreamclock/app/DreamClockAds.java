package com.dreamclock.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;


/**
 * Banner infrastructure for the release-preparation branch.
 *
 * Safety defaults:
 * - No request is made until a neutral age screen has explicitly stored a result.
 * - Ads are disabled unless the owner explicitly enables the ads preference.
 * - Only Google's demo banner unit is present here; replace it before production.
 * - This view exists only in MainActivity. AlarmActivity never contains an ad view.
 */
public final class DreamClockAds {
    private static final String PREFS = "dream_clock_ads";
    private static final String KEY_AGE_GATE = "neutral_age_gate_completed";
    private static final String KEY_CHILD_OR_UNKNOWN = "child_or_unknown";
    private static final String KEY_ADS_ENABLED = "ads_enabled";

    // Google demo app / banner IDs. Never publish these as the app's commercial IDs.
    private static final String TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741";

    private final Activity activity;
    private final FrameLayout host;
    private AdView adView;
    private boolean initializing;
    private boolean initialized;
    private boolean destroyed;
    private boolean adLoaded;

    public DreamClockAds(Activity activity, FrameLayout host) {
        this.activity = activity;
        this.host = host;
        host.setVisibility(View.GONE);
    }

    private SharedPreferences prefs() {
        return activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /**
     * Call only after a neutral, non-coercive age screen has been completed.
     * A child/unknown result is always treated as child-directed.
     * The age-screen UI and the legal age threshold must be finalized before release.
     */
    public static void recordAudienceChoice(Context context, boolean childOrUnknown) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_AGE_GATE, true)
            .putBoolean(KEY_CHILD_OR_UNKNOWN, childOrUnknown)
            .apply();
    }

    /** Ads remain off until the owner has configured AdMob and explicitly enables them. */
    public static void setAdsEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ADS_ENABLED, enabled).apply();
    }

    private boolean mayRequestAds() {
        SharedPreferences p = prefs();
        return p.getBoolean(KEY_AGE_GATE, false)
            && p.getBoolean(KEY_ADS_ENABLED, false);
    }

    public void onResume() {
        if (destroyed) return;
        if (!mayRequestAds()) {
            host.setVisibility(View.GONE);
            return;
        }
        if (adView != null) {
            adView.resume();
            host.setVisibility(adLoaded ? View.VISIBLE : View.GONE);
            return;
        }
        initializeAndLoad();
    }

    private void initializeAndLoad() {
        if (initializing || initialized || destroyed) return;
        initializing = true;

        boolean childOrUnknown = prefs().getBoolean(KEY_CHILD_OR_UNKNOWN, true);
        RequestConfiguration.Builder configuration = new RequestConfiguration.Builder();
        if (childOrUnknown) {
            configuration
                .setTagForChildDirectedTreatment(
                    RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G);
        }
        MobileAds.setRequestConfiguration(configuration.build());
        MobileAds.initialize(activity, status -> activity.runOnUiThread(() -> {
            initializing = false;
            if (destroyed || activity.isFinishing()) return;
            loadTestBanner();
        }));
    }

    private void loadTestBanner() {
        if (destroyed || !mayRequestAds()) return;
        int widthDp = Math.max(1, Math.round(
            host.getResources().getDisplayMetrics().widthPixels
                / host.getResources().getDisplayMetrics().density));

        adView = new AdView(activity);
        adView.setAdUnitId(TEST_BANNER_ID);
        adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
            activity, widthDp));
        adView.setAdListener(new AdListener() {
            @Override public void onAdLoaded() {
                adLoaded = true;
                if (!destroyed && mayRequestAds()) host.setVisibility(View.VISIBLE);
            }
            @Override public void onAdFailedToLoad(LoadAdError error) {
                adLoaded = false;
                host.setVisibility(View.GONE);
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

    public void onPause() {
        if (adView != null) adView.pause();
        host.setVisibility(View.GONE);
    }

    public void destroy() {
        destroyed = true;
        if (adView != null) {
            adView.destroy();
            adView = null;
        }
        host.removeAllViews();
        host.setVisibility(View.GONE);
    }
}
