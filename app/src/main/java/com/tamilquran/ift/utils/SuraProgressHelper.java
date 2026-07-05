package com.tamilquran.ift.utils;

public final class SuraProgressHelper {

    private SuraProgressHelper() {
    }

    public static float computeFraction(int sura, int listPosition, int verseCount) {
        if (verseCount <= 0) {
            return 0f;
        }
        int ayah = VersePositionHelper.listPositionToAyah(sura, listPosition);
        if (ayah <= 0) {
            return 0f;
        }
        return Math.min(1f, ayah / (float) verseCount);
    }
}
