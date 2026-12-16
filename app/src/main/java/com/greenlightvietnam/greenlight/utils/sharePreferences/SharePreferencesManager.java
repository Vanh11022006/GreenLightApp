package com.greenlightvietnam.greenlight.utils.sharePreferences;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.Nullable;
import java.util.Objects;

public final class SharePreferencesManager {
    private static SharePreferencesManager instance;
    private final SharedPreferences preferences;

    public SharePreferencesManager(Context context) {
        preferences = context.getSharedPreferences("greenlight", Context.MODE_PRIVATE);
    }

    public static synchronized void initializeInstance(@Nullable Context context) {
        if (instance == null) instance = new SharePreferencesManager(Objects.requireNonNull(context));
    }

    public static synchronized SharePreferencesManager getInstance() {
        if (instance == null) throw new IllegalStateException("Call initializeInstance before accessing preferences.");
        return instance;
    }

    public void setValue(SPKeyEnum key, String value) {
        preferences.edit().putString(key.name(), value).apply();
    }

    public void setValue(SPKeyEnum key, int value) {
        preferences.edit().putInt(key.name(), value).apply();
    }

    public void setValue(SPKeyEnum key, long value) {
        preferences.edit().putLong(key.name(), value).apply();
    }

    public void setValue(SPKeyEnum key, Boolean value) {
        setValueBool(key, value);
    }

    public String getValue(SPKeyEnum key, @Nullable String fallback) {
        return String.valueOf(preferences.getString(key.name(), fallback));
    }

    public int getValue(SPKeyEnum key, int fallback) {
        return preferences.getInt(key.name(), fallback);
    }

    public long getValue(SPKeyEnum key, long fallback) {
        return preferences.getLong(key.name(), fallback);
    }

    public boolean getValue(SPKeyEnum key, boolean fallback) {
        return preferences.getBoolean(key.name(), fallback);
    }

    public Boolean getBoolean(SPKeyEnum key, Boolean fallback) {
        return preferences.getBoolean(key.name(), fallback);
    }

    public Long getLong(SPKeyEnum key, Long fallback) {
        return preferences.getLong(key.name(), fallback);
    }

    @Nullable
    public String getValue(SPKeyEnum key) {
        return preferences.getString(key.name(), "");
    }

    public void setValueBool(SPKeyEnum key, boolean value) {
        preferences.edit().putBoolean(key.name(), value).apply();
    }

    public boolean getValueBool(SPKeyEnum key) {
        return preferences.getBoolean(key.name(), false);
    }

    public void remove(SPKeyEnum key) {
        preferences.edit().remove(key.name()).apply();
    }

    public boolean hasOnboardingRecord() {
        return preferences.contains(SPKeyEnum.ON_BOARDING_VIEW.name());
    }

    public void clearLoginSession() {
        preferences.edit()
                .remove(SPKeyEnum.TOKEN.name())
                .remove(SPKeyEnum.REFRESH_TOKEN.name())
                .remove(SPKeyEnum.ACCOUNT.name())
                .remove(SPKeyEnum.TRANSACTION_CACHE.name())
                .apply();
    }

    public boolean clear() {
        return preferences.edit().clear().commit();
    }
}
