package com.tamilquran.ift.audio;

import java.util.Locale;

public final class AyahAudioUrlBuilder {

    public static final String BASE_URL = "https://everyayah.com/data/";

    private AyahAudioUrlBuilder() {
    }

    public static String buildUrl(int suraNo, int ayahNo) {
        return buildUrl(AudioReciter.DEFAULT_FOLDER, suraNo, ayahNo);
    }

    public static String buildUrl(String reciterFolder, int suraNo, int ayahNo) {
        validate(suraNo, ayahNo);
        return BASE_URL + AudioReciter.findByFolder(reciterFolder).getFolder() + "/"
                + String.format(Locale.US, "%03d%03d.mp3", suraNo, ayahNo);
    }

    public static String buildCacheKey(String reciterFolder, int suraNo, int ayahNo) {
        validate(suraNo, ayahNo);
        return AudioReciter.findByFolder(reciterFolder).getFolder()
                + "/" + String.format(Locale.US, "%03d%03d.mp3", suraNo, ayahNo);
    }

    private static void validate(int suraNo, int ayahNo) {
        if (suraNo < 1 || suraNo > 114) {
            throw new IllegalArgumentException("Sura number must be between 1 and 114.");
        }
        if (ayahNo < 0 || ayahNo > 286) {
            throw new IllegalArgumentException("Ayah number must be between 0 and 286.");
        }
    }
}
