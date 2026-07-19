package com.tamilquran.ift.audio;

import androidx.annotation.Nullable;

public final class AudioPlaybackState {

    public enum Status {
        IDLE,
        LOADING,
        PLAYING,
        PAUSED,
        ERROR
    }

    private final Status status;
    private final int sura;
    private final int ayah;
    @Nullable
    private final String errorMessage;

    private AudioPlaybackState(Status status, int sura, int ayah, @Nullable String errorMessage) {
        this.status = status;
        this.sura = sura;
        this.ayah = ayah;
        this.errorMessage = errorMessage;
    }

    public static AudioPlaybackState idle() {
        return new AudioPlaybackState(Status.IDLE, 0, -1, null);
    }

    public static AudioPlaybackState loading(int sura, int ayah) {
        return new AudioPlaybackState(Status.LOADING, sura, ayah, null);
    }

    public AudioPlaybackState playing() {
        return new AudioPlaybackState(Status.PLAYING, sura, ayah, null);
    }

    public AudioPlaybackState paused() {
        return new AudioPlaybackState(Status.PAUSED, sura, ayah, null);
    }

    public AudioPlaybackState error(String message) {
        return new AudioPlaybackState(Status.ERROR, sura, ayah, message);
    }

    public Status getStatus() {
        return status;
    }

    public int getSura() {
        return sura;
    }

    public int getAyah() {
        return ayah;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isActive() {
        return status == Status.LOADING
                || status == Status.PLAYING
                || status == Status.PAUSED;
    }

    public boolean isFor(int sura, int ayah) {
        return this.sura == sura && this.ayah == ayah;
    }
}
