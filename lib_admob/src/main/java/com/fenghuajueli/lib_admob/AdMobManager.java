package com.fenghuajueli.lib_admob;

import android.app.Activity;
import android.content.Context;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback;

public class AdMobManager {

    private static AdMobManager instance;
    private boolean initialized = false;

    // Ad Unit IDs (replace with real IDs before production)
    private String bannerAdUnitId = "ca-app-pub-3940256099942544/6300978111";   // Test
    private String interstitialAdUnitId = "ca-app-pub-3940256099942544/1033173712"; // Test
    private String rewardedAdUnitId = "ca-app-pub-3940256099942544/5224354917"; // Test
    private String nativeAdUnitId = "ca-app-pub-3940256099942544/2247696110"; // Test

    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;
    private RewardedInterstitialAd rewardedInterstitialAd;

    public interface BannerListener {
        void onAdLoaded();
        void onAdFailedToLoad(String error);
    }

    public interface InterstitialListener {
        void onAdDismissed();
        void onAdFailed(String error);
    }

    public interface RewardedListener {
        void onUserEarnedReward();
        void onAdDismissed();
        void onAdFailed(String error);
    }

    private AdMobManager() {}

    public static AdMobManager getInstance() {
        if (instance == null) {
            instance = new AdMobManager();
        }
        return instance;
    }

    public void init(Context context) {
        if (initialized) return;
        MobileAds.initialize(context, initializationStatus -> {
            initialized = true;
        });
    }

    public void setBannerAdUnitId(String id) { this.bannerAdUnitId = id; }
    public void setInterstitialAdUnitId(String id) { this.interstitialAdUnitId = id; }
    public void setRewardedAdUnitId(String id) { this.rewardedAdUnitId = id; }
    public void setNativeAdUnitId(String id) { this.nativeAdUnitId = id; }

    // === Banner ===
    public void loadBanner(Context context, ViewGroup container, AdSize adSize) {
        AdView adView = new AdView(context);
        adView.setAdUnitId(bannerAdUnitId);
        adView.setAdSize(adSize);
        container.addView(adView);
        AdRequest request = new AdRequest.Builder().build();
        adView.loadAd(request);
    }

    // === Interstitial ===
    public void loadInterstitial(Context context, InterstitialListener listener) {
        AdRequest request = new AdRequest.Builder().build();
        InterstitialAd.load(context, interstitialAdUnitId, request,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd ad) {
                        interstitialAd = ad;
                        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                if (listener != null) listener.onAdDismissed();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                if (listener != null) listener.onAdFailed(adError.getMessage());
                            }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        interstitialAd = null;
                        if (listener != null) listener.onAdFailed(loadAdError.getMessage());
                    }
                });
    }

    public void showInterstitial(Activity activity) {
        if (interstitialAd != null) {
            interstitialAd.show(activity);
            interstitialAd = null;
        }
    }

    public boolean isInterstitialLoaded() {
        return interstitialAd != null;
    }

    // === Rewarded ===
    public void loadRewarded(Context context, RewardedListener listener) {
        AdRequest request = new AdRequest.Builder().build();
        RewardedAd.load(context, rewardedAdUnitId, request,
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(RewardedAd ad) {
                        rewardedAd = ad;
                        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                if (listener != null) listener.onAdDismissed();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                if (listener != null) listener.onAdFailed(adError.getMessage());
                            }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        rewardedAd = null;
                        if (listener != null) listener.onAdFailed(loadAdError.getMessage());
                    }
                });
    }

    public void showRewarded(Activity activity) {
        if (rewardedAd != null) {
            rewardedAd.show(activity, rewardItem -> {
                if (rewardedListener != null) rewardedListener.onUserEarnedReward();
            });
        }
    }

    public boolean isRewardedLoaded() {
        return rewardedAd != null;
    }

    private RewardedListener rewardedListener;
    public void showRewarded(Activity activity, RewardedListener listener) {
        if (rewardedAd != null) {
            this.rewardedListener = listener;
            rewardedAd.show(activity, rewardItem -> {
                if (listener != null) listener.onUserEarnedReward();
            });
            rewardedAd = null;
        } else {
            if (listener != null) listener.onAdFailed("No loaded rewarded ad");
        }
    }
}