package com.fenghuajueli.lib_firebase;

import android.os.Bundle;

import androidx.annotation.NonNull;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import android.content.Context;public class FirebaseAnalyticsHelper {

    private static FirebaseAnalyticsHelper instance;
    private FirebaseAnalytics analytics;
    private boolean enabled = true;

    private FirebaseAnalyticsHelper() {}

    public static FirebaseAnalyticsHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseAnalyticsHelper();
        }
        return instance;
    }

    public void init(Context context) {
        analytics = FirebaseAnalytics.getInstance(context);

        // Initialize Crashlytics
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true);

        // Initialize Remote Config
        FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build();
        remoteConfig.setConfigSettingsAsync(configSettings);
        // Remote config defaults loaded separately
        remoteConfig.fetchAndActivate();
    }

    /**
     * Log a standard event
     */
    public void logEvent(String eventName, Bundle params) {
        if (!enabled) return;
        if (analytics != null) {
            analytics.logEvent(eventName, params);
        }
    }

    /**
     * Log a simple click event
     */
    public void logClick(String elementName) {
        Bundle params = new Bundle();
        params.putString("element", elementName);
        logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, params);
    }

    /**
     * Log a screen view
     */
    public void logScreenView(String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName);
        logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    /**
     * Log purchase event (for billing tracking)
     */
    public void logPurchase(String productId, double price, String currency) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.ITEM_ID, productId);
        params.putDouble(FirebaseAnalytics.Param.VALUE, price);
        params.putString(FirebaseAnalytics.Param.CURRENCY, currency);
        logEvent(FirebaseAnalytics.Event.PURCHASE, params);
    }

    /**
     * Log an error to Firebase Crashlytics
     */
    public void logError(String tag, String message, Throwable throwable) {
        FirebaseCrashlytics.getInstance().log(tag + ": " + message);
        if (throwable != null) {
            FirebaseCrashlytics.getInstance().recordException(throwable);
        }
    }

    /**
     * Record a non-fatal exception
     */
    public void recordException(Throwable throwable) {
        FirebaseCrashlytics.getInstance().recordException(throwable);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Set user property (e.g., VIP status)
     */
    public void setUserProperty(String name, String value) {
        if (analytics != null) {
            analytics.setUserProperty(name, value);
        }
    }

    /**
     * Get remote config value
     */
    public boolean getBooleanConfig(String key, boolean defaultValue) {
        return FirebaseRemoteConfig.getInstance().getBoolean(key);
    }

    public String getStringConfig(String key, String defaultValue) {
        return FirebaseRemoteConfig.getInstance().getString(key);
    }

    public long getLongConfig(String key, long defaultValue) {
        return FirebaseRemoteConfig.getInstance().getLong(key);
    }
}