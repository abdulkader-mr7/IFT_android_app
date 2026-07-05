package com.tamilquran.ift.controller;

import com.tamilquran.ift.model.Callback;
import com.tamilquran.ift.model.entity.SuraHeader;
import com.tamilquran.ift.model.entity.VerseRow;
import com.tamilquran.ift.model.repository.QuranRepository;
import com.tamilquran.ift.utils.VersePositionHelper;

import java.util.List;

public class SuraController {

    private final QuranRepository repository;
    private final ReadingHistoryController readingHistoryController;

    public SuraController(QuranRepository repository) {
        this.repository = repository;
        this.readingHistoryController = repository.getReadingHistoryController();
    }

    public ReadingHistoryController getReadingHistoryController() {
        return readingHistoryController;
    }

    public void loadSuraHeadersAsync(Callback<List<SuraHeader>> callback) {
        repository.runAsync(repository::getSuraHeaders, callback);
    }

    public void loadSuraVersesAsync(int suraNo, Callback<List<VerseRow>> callback) {
        repository.runAsync(() -> repository.getSuraVerses(suraNo), callback);
    }

    public void getSuraHeaderAsync(int suraNo, Callback<SuraHeader> callback) {
        repository.runAsync(() -> repository.getSuraHeader(suraNo), callback);
    }

    public void getCopyTextAsync(int sura, int ayah, Callback<String> callback) {
        repository.runAsync(() -> repository.getCopyText(sura, ayah), callback);
    }

    public void addFavorite(int sura, int ayah) {
        repository.runOnBackground(() -> repository.setFavorite(sura, ayah, true));
    }

    public void saveLastRead(int sura, int listPosition) {
        ReadingHistoryController.ReadingSession session =
                new ReadingHistoryController.ReadingSession(System.currentTimeMillis(), listPosition);
        readingHistoryController.onSuraPaused(sura, listPosition, session);
    }

    public ReadingHistoryController.ReadingSession onSuraOpened(int sura, int intentListPosition) {
        return readingHistoryController.onSuraOpened(sura, intentListPosition);
    }

    public ReadingHistoryController.ContinueOffer getContinueOffer(int sura, int intentListPosition) {
        return readingHistoryController.getContinueOffer(sura, intentListPosition);
    }

    public void onSuraPaused(int sura, int listPosition,
                             ReadingHistoryController.ReadingSession session) {
        readingHistoryController.onSuraPaused(sura, listPosition, session);
    }

    public List<ReadingHistoryController.HomeSlot> getHomeReadingSlots() {
        return readingHistoryController.getHomeSlots();
    }

    public int[] getLastRead() {
        List<ReadingHistoryController.HomeSlot> slots = getHomeReadingSlots();
        if (slots.isEmpty()) {
            return new int[]{0, 0};
        }
        ReadingHistoryController.HomeSlot primary = slots.get(0);
        return new int[]{primary.sura, primary.listPosition};
    }

    public void saveLastReadAyah(int sura, int ayah) {
        if (ayah <= 0) {
            return;
        }
        saveLastRead(sura, VersePositionHelper.ayahToListPosition(sura, ayah));
    }

    public QuickGotoResult validateQuickGoto(String suraText, String ayahText) {
        int sura = parseIntOrDefault(suraText, 0);
        int ayah = parseIntOrDefault(ayahText, 1);
        if (sura <= 0 || sura > 114) {
            return QuickGotoResult.error("Sura No. must be from 1 to 114.");
        }
        if (ayah <= 0) {
            return QuickGotoResult.error("Ayah No. must be at least 1.");
        }
        SuraHeader header = repository.getSuraHeader(sura);
        if (header != null && ayah > header.verseCount) {
            return QuickGotoResult.error("Invalid Ayah No. for this sura.");
        }
        int listPosition = com.tamilquran.ift.utils.VersePositionHelper.ayahToListPosition(sura, ayah);
        return QuickGotoResult.success(sura, listPosition);
    }

    public QuickGotoResult validateFavoriteAyah(String suraText, String ayahText) {
        int sura = parseIntOrDefault(suraText, 0);
        int ayah = parseIntOrDefault(ayahText, 1);
        if (sura <= 0 || sura > 114) {
            return QuickGotoResult.error("Sura No. must be from 1 to 114.");
        }
        if (ayah <= 0) {
            return QuickGotoResult.error("Ayah No. must be at least 1.");
        }
        SuraHeader header = repository.getSuraHeader(sura);
        if (header != null && ayah > header.verseCount) {
            return QuickGotoResult.error("Invalid Ayah No. for this sura.");
        }
        return QuickGotoResult.success(sura, ayah);
    }

    public void addFavoriteAsync(int sura, int ayah, Callback<Void> callback) {
        repository.runAsync(() -> {
            repository.setFavorite(sura, ayah, true);
            return null;
        }, callback);
    }

    public void removeFavoriteAsync(int sura, int ayah, Callback<Void> callback) {
        repository.runAsync(() -> {
            repository.setFavorite(sura, ayah, false);
            return null;
        }, callback);
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int parseOrDefault(String value, int defaultValue) {
        return parseIntOrDefault(value, defaultValue);
    }

    public static final class QuickGotoResult {
        public final boolean valid;
        public final int sura;
        public final int ayah;
        public final String error;

        private QuickGotoResult(boolean valid, int sura, int ayah, String error) {
            this.valid = valid;
            this.sura = sura;
            this.ayah = ayah;
            this.error = error;
        }

        public static QuickGotoResult success(int sura, int ayah) {
            return new QuickGotoResult(true, sura, ayah, null);
        }

        public static QuickGotoResult error(String error) {
            return new QuickGotoResult(false, 0, 0, error);
        }
    }
}
