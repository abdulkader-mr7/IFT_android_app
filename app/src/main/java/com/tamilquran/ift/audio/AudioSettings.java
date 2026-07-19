package com.tamilquran.ift.audio;

public final class AudioSettings {

    public final String reciterFolder;
    public final String playbackMode;

    public AudioSettings(String reciterFolder, String playbackMode) {
        this.reciterFolder = AudioReciter.findByFolder(reciterFolder).getFolder();
        this.playbackMode = AudioPlaybackMode.normalize(playbackMode);
    }

    public static AudioSettings defaults() {
        return new AudioSettings(AudioReciter.DEFAULT_FOLDER, AudioPlaybackMode.DEFAULT);
    }

    public boolean usesCache() {
        return AudioPlaybackMode.usesCache(playbackMode);
    }
}
