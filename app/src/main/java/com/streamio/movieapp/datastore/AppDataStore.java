package com.streamio.movieapp.datastore;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

public class AppDataStore {

    private static final String PREFS_NAME = "moviestreaming_prefs";
    private static final String KEY_SUBSCRIPTION_TIER = "subscription_tier";
    private static final String KEY_USER_DISPLAY_NAME = "user_display_name";
    private static final String KEY_USER_PHOTO_URL = "user_photo_url";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_PLAYBACK_QUALITY = "playback_quality";

    private static volatile AppDataStore instance;
    private final SharedPreferences prefs;

    private AppDataStore(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static AppDataStore getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDataStore.class) {
                if (instance == null) {
                    instance = new AppDataStore(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    @Nullable
    public String getSubscriptionTier() {
        return prefs.getString(KEY_SUBSCRIPTION_TIER, null);
    }

    public void setSubscriptionTier(String tier) {
        prefs.edit().putString(KEY_SUBSCRIPTION_TIER, tier).apply();
    }

    @Nullable
    public String getUserDisplayName() {
        return prefs.getString(KEY_USER_DISPLAY_NAME, null);
    }

    public void setUserDisplayName(String name) {
        prefs.edit().putString(KEY_USER_DISPLAY_NAME, name).apply();
    }

    @Nullable
    public String getUserPhotoUrl() {
        return prefs.getString(KEY_USER_PHOTO_URL, null);
    }

    public void setUserPhotoUrl(String url) {
        prefs.edit().putString(KEY_USER_PHOTO_URL, url).apply();
    }

    public boolean getDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, true);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    @Nullable
    public String getPlaybackQuality() {
        return prefs.getString(KEY_PLAYBACK_QUALITY, "auto");
    }

    public void setPlaybackQuality(String quality) {
        prefs.edit().putString(KEY_PLAYBACK_QUALITY, quality).apply();
    }
}
