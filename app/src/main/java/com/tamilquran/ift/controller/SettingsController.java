package com.tamilquran.ift.controller;

import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.model.preference.ThemePreferences;
import com.tamilquran.ift.audio.AudioReciter;
import com.tamilquran.ift.audio.AudioSettings;

import java.util.List;

public class SettingsController {

    private final PreferencesRepository repository;

    public SettingsController(PreferencesRepository repository) {
        this.repository = repository;
    }

    public PreferencesRepository.DisplaySettings loadSettings() {
        return repository.getDisplaySettings();
    }

    public void setArabicVisible(boolean visible) {
        PreferencesRepository.DisplaySettings current = repository.getDisplaySettings();
        if (!visible && !current.showTamil) {
            repository.setTamilVisible(true);
        }
        repository.setArabicVisible(visible);
    }

    public void setTamilVisible(boolean visible) {
        PreferencesRepository.DisplaySettings current = repository.getDisplaySettings();
        if (!visible && !current.showArabic) {
            repository.setArabicVisible(true);
        }
        repository.setTamilVisible(visible);
    }

    public void setTamilFontSize(int size) {
        repository.setTamilFontSize(Math.max(10, size));
    }

    public void setArabicFontSize(int size) {
        repository.setArabicFontSize(Math.max(10, size));
    }

    public ThemePreferences getThemePreferences() {
        return repository.getThemePreferences();
    }

    public AudioSettings getAudioSettings() {
        return repository.getAudioSettings();
    }

    public List<AudioReciter> getAudioReciters() {
        return AudioReciter.all();
    }

    public void setAudioReciterFolder(String folder) {
        repository.setAudioReciterFolder(folder);
    }

    public void setAudioPlaybackMode(String mode) {
        repository.setAudioPlaybackMode(mode);
    }

    public void setThemeMode(String mode) {
        repository.getThemePreferences().setThemeMode(mode);
    }
}
