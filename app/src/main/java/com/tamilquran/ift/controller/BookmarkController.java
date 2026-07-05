package com.tamilquran.ift.controller;

import com.tamilquran.ift.model.Callback;
import com.tamilquran.ift.model.entity.VerseRow;
import com.tamilquran.ift.model.repository.QuranRepository;

import java.util.List;

public class BookmarkController {

    private final QuranRepository repository;
    private final SuraController suraController;

    public BookmarkController(QuranRepository repository) {
        this.repository = repository;
        this.suraController = new SuraController(repository);
    }

    public void loadBookmarksAsync(Callback<List<VerseRow>> callback) {
        repository.runAsync(repository::getBookmarks, callback);
    }

    public void addBookmarkAsync(int sura, int ayah, Callback<Boolean> callback) {
        repository.runAsync(() -> repository.addBookmark(sura, ayah), callback);
    }

    public void removeBookmarkAsync(int sura, int ayah, Callback<Void> callback) {
        repository.runAsync(() -> {
            repository.removeBookmark(sura, ayah);
            return null;
        }, callback);
    }

    public void updateBookmarkNameAsync(int sura, int ayah, String name, Callback<Void> callback) {
        repository.runAsync(() -> {
            repository.setBookmarkName(sura, ayah, name);
            return null;
        }, callback);
    }

    public SuraController.QuickGotoResult validateManualBookmark(String suraText, String ayahText) {
        return suraController.validateFavoriteAyah(suraText, ayahText);
    }

    public void getCopyTextAsync(int sura, int ayah, Callback<String> callback) {
        repository.runAsync(() -> repository.getCopyText(sura, ayah), callback);
    }
}
