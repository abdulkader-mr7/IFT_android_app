package com.tamilquran.ift.audio;

public final class AudioPlaybackMode {

    public static final String STREAM_CACHE = "stream_cache";
    public static final String STREAM_ONLY = "stream_only";
    public static final String DEFAULT = STREAM_CACHE;

    private AudioPlaybackMode() {
    }

    public static boolean isSupported(String mode) {
        return STREAM_CACHE.equals(mode) || STREAM_ONLY.equals(mode);
    }

    public static String normalize(String mode) {
        return isSupported(mode) ? mode : DEFAULT;
    }

    public static boolean usesCache(String mode) {
        return STREAM_CACHE.equals(normalize(mode));
    }
}
