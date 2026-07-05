package com.tamilquran.ift.model.preference;

import android.content.SharedPreferences;

import com.tamilquran.ift.constants.PrefsKeys;

public class ThemePreferences {

    public static final String MODE_SYSTEM = "system";
    public static final String MODE_LIGHT = "light";
    public static final String MODE_DARK = "dark";

    private final SharedPreferences preferences;

    public ThemePreferences(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public String getThemeMode() {
        return preferences.getString(PrefsKeys.THEME_MODE, MODE_SYSTEM);
    }

    public void setThemeMode(String mode) {
        preferences.edit().putString(PrefsKeys.THEME_MODE, mode).apply();
    }

    public String getCustomPrimaryHex() {
        return preferences.getString(PrefsKeys.CUSTOM_COLOR_PRIMARY, "");
    }

    public String getCustomSecondaryHex() {
        return preferences.getString(PrefsKeys.CUSTOM_COLOR_SECONDARY, "");
    }

    public String getCustomBackgroundHex() {
        return preferences.getString(PrefsKeys.CUSTOM_COLOR_BACKGROUND, "");
    }

    public void setCustomPrimaryHex(String hex) {
        preferences.edit().putString(PrefsKeys.CUSTOM_COLOR_PRIMARY, normalizeHex(hex)).apply();
    }

    public void setCustomSecondaryHex(String hex) {
        preferences.edit().putString(PrefsKeys.CUSTOM_COLOR_SECONDARY, normalizeHex(hex)).apply();
    }

    public void setCustomBackgroundHex(String hex) {
        preferences.edit().putString(PrefsKeys.CUSTOM_COLOR_BACKGROUND, normalizeHex(hex)).apply();
    }

    public void clearCustomColors() {
        preferences.edit()
                .remove(PrefsKeys.CUSTOM_COLOR_PRIMARY)
                .remove(PrefsKeys.CUSTOM_COLOR_SECONDARY)
                .remove(PrefsKeys.CUSTOM_COLOR_BACKGROUND)
                .apply();
    }

    public boolean hasCustomColors() {
        return !getCustomPrimaryHex().isEmpty()
                || !getCustomSecondaryHex().isEmpty()
                || !getCustomBackgroundHex().isEmpty();
    }

    private static String normalizeHex(String hex) {
        if (hex == null) {
            return "";
        }
        String trimmed = hex.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.startsWith("#") ? trimmed.toUpperCase() : ("#" + trimmed.toUpperCase());
    }
}
