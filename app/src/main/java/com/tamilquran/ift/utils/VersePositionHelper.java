package com.tamilquran.ift.utils;

/**
 * Converts between RecyclerView list positions and Quran ayah numbers.
 * Sura list rows include a synthetic bismillah row (ayah 0) for all suras except 1 and 9.
 */
public final class VersePositionHelper {

    private VersePositionHelper() {
    }

    public static int ayahToListPosition(int sura, int ayah) {
        if (ayah <= 0) {
            return 0;
        }
        if (sura == 1 || sura == 9) {
            return ayah - 1;
        }
        return ayah;
    }

    public static int listPositionToAyah(int sura, int position) {
        if (position <= 0) {
            return 0;
        }
        if (sura == 1 || sura == 9) {
            return position + 1;
        }
        return position;
    }
}
