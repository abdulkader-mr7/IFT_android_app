package com.tamilquran.ift.utils;

public final class SuraNameHelper {

    private SuraNameHelper() {
    }

    /** Removes parenthetical translation, e.g. "அல்-பகரா (The Cow)" → "அல்-பகரா". */
    public static String displayName(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        return name.replaceAll("\\s*\\([^)]*\\)", "").trim();
    }
}
