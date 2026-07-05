package com.tamilquran.ift.model.preference;

import android.content.SharedPreferences;

import com.tamilquran.ift.constants.PrefsKeys;

public class BookmarkNameStore {

    private final SharedPreferences preferences;

    public BookmarkNameStore(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public String getName(int sura, int ayah) {
        return preferences.getString(key(sura, ayah), "");
    }

    public void setName(int sura, int ayah, String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            removeName(sura, ayah);
            return;
        }
        preferences.edit().putString(key(sura, ayah), trimmed).apply();
    }

    public void removeName(int sura, int ayah) {
        preferences.edit().remove(key(sura, ayah)).apply();
    }

    private static String key(int sura, int ayah) {
        return PrefsKeys.BOOKMARK_NAME_PREFIX + sura + "_" + ayah;
    }
}
