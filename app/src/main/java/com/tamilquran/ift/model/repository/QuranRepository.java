package com.tamilquran.ift.model.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.tamilquran.ift.controller.ReadingHistoryController;
import com.tamilquran.ift.model.Callback;
import com.tamilquran.ift.model.database.QuranDatabase;
import com.tamilquran.ift.model.entity.SuraHeader;
import com.tamilquran.ift.model.entity.SuraHeaderEntity;
import com.tamilquran.ift.model.entity.VerseEntity;
import com.tamilquran.ift.model.entity.VerseRow;
import com.tamilquran.ift.model.preference.BookmarkNameStore;
import com.tamilquran.ift.model.preference.PreferencesRepository;
import com.tamilquran.ift.utils.VerseFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;

public class QuranRepository {

    private static final String TAG = "QuranRepository";

    private final QuranDatabase database;
    private final PreferencesRepository preferencesRepository;
    private final ExecutorService executor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ReadingHistoryController readingHistoryController;

    public QuranRepository(Context context, ExecutorService executor) {
        this.database = QuranDatabase.getInstance(context);
        this.preferencesRepository = new PreferencesRepository(context);
        this.executor = executor;
    }

    public PreferencesRepository getPreferencesRepository() {
        return preferencesRepository;
    }

    public ReadingHistoryController getReadingHistoryController() {
        if (readingHistoryController == null) {
            readingHistoryController = new ReadingHistoryController(
                    preferencesRepository.getReadingHistoryStore());
        }
        return readingHistoryController;
    }

    public List<SuraHeader> getSuraHeaders() {
        List<SuraHeaderEntity> entities = database.getAllSuraHeaders();
        List<SuraHeader> headers = new ArrayList<>();
        for (SuraHeaderEntity entity : entities) {
            headers.add(new SuraHeader(
                    entity.suraNo, entity.name, entity.nameArabic, entity.suraType, entity.verseCount));
        }
        return headers;
    }

    public SuraHeader getSuraHeader(int suraNo) {
        SuraHeaderEntity entity = database.getSuraHeader(suraNo);
        if (entity == null) {
            return null;
        }
        return new SuraHeader(
                entity.suraNo, entity.name, entity.nameArabic, entity.suraType, entity.verseCount);
    }

    public List<VerseRow> getSuraVerses(int suraNo) {
        PreferencesRepository.DisplaySettings settings = preferencesRepository.getDisplaySettings();
        List<VerseEntity> entities = database.getVersesForSura(suraNo);
        return VerseFormatter.formatSuraVerses(entities, suraNo, settings);
    }

    public List<VerseRow> getFavorites() {
        return getBookmarks();
    }

    public List<VerseRow> getBookmarks() {
        PreferencesRepository.DisplaySettings settings = preferencesRepository.getDisplaySettings();
        BookmarkNameStore bookmarkNames = preferencesRepository.getBookmarkNameStore();
        List<VerseEntity> entities = database.getFavorites();
        List<VerseRow> rows = new ArrayList<>();
        for (VerseEntity entity : entities) {
            String tamil = settings.showTamil
                    ? entity.sura + ":" + entity.ayah + ". " + entity.tamilContent : "";
            String arabic = settings.showArabic
                    ? entity.arabicContent + "  ﴿" + entity.sura + ":" + entity.ayah + "﴾" : "";
            String bookmarkName = bookmarkNames.getName(entity.sura, entity.ayah);
            rows.add(new VerseRow(entity.sura, entity.ayah, tamil, arabic, false, true,
                    bookmarkName.isEmpty() ? null : bookmarkName));
        }
        return rows;
    }

    public boolean isBookmarked(int sura, int ayah) {
        VerseEntity entity = database.getVerse(sura, ayah);
        return entity != null && entity.liked == 1;
    }

    public boolean addBookmark(int sura, int ayah) {
        if (isBookmarked(sura, ayah)) {
            return false;
        }
        setFavorite(sura, ayah, true);
        return true;
    }

    public void removeBookmark(int sura, int ayah) {
        setFavorite(sura, ayah, false);
        preferencesRepository.getBookmarkNameStore().removeName(sura, ayah);
    }

    public void setBookmarkName(int sura, int ayah, String name) {
        preferencesRepository.getBookmarkNameStore().setName(sura, ayah, name);
    }

    public int countSearchResults(String query) {
        return database.countSearch(query);
    }

    public List<VerseRow> searchVerses(String query, int offset, int limit) {
        PreferencesRepository.DisplaySettings settings = preferencesRepository.getDisplaySettings();
        List<VerseEntity> entities = database.searchVerses(query, offset, limit);
        List<VerseRow> rows = new ArrayList<>();
        for (VerseEntity entity : entities) {
            String tamil = entity.sura + ":" + entity.ayah + ". " + entity.tamilContent;
            String arabic = settings.showArabic
                    ? entity.arabicContent + "  ﴿" + entity.sura + ":" + entity.ayah + "﴾" : "";
            rows.add(new VerseRow(entity.sura, entity.ayah, tamil, arabic, false, entity.liked == 1));
        }
        return rows;
    }

    public void setFavorite(int sura, int ayah, boolean liked) {
        database.updateLiked(sura, ayah, liked ? 1 : 0);
    }

    public String getCopyText(int sura, int ayah) {
        PreferencesRepository.DisplaySettings settings = preferencesRepository.getDisplaySettings();
        VerseEntity entity = database.getVerse(sura, ayah);
        return VerseFormatter.buildCopyText(entity, sura, ayah, settings);
    }

    public void runOnBackground(Runnable runnable) {
        executor.execute(runnable);
    }

    public <T> void runAsync(Callable<T> task, Callback<T> callback) {
        executor.execute(() -> {
            try {
                T result = task.call();
                mainHandler.post(() -> callback.onResult(result));
            } catch (Exception e) {
                Log.e(TAG, "Background query failed", e);
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }
}
