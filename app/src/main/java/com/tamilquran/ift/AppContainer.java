package com.tamilquran.ift;

import android.content.Context;

import com.tamilquran.ift.model.repository.BookCatalogRepository;
import com.tamilquran.ift.model.repository.QuranRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AppContainer {

    private static AppContainer instance;

    private final Context appContext;
    private final ExecutorService ioExecutor;
    private QuranRepository quranRepository;
    private BookCatalogRepository bookCatalogRepository;

    private AppContainer(Context context) {
        this.appContext = context.getApplicationContext();
        ioExecutor = Executors.newSingleThreadExecutor();
    }

    public static synchronized AppContainer getInstance(Context context) {
        if (instance == null) {
            instance = new AppContainer(context.getApplicationContext());
        }
        return instance;
    }

    public ExecutorService getIoExecutor() {
        return ioExecutor;
    }

    public QuranRepository getQuranRepository() {
        if (quranRepository == null) {
            quranRepository = new QuranRepository(appContext, ioExecutor);
        }
        return quranRepository;
    }

    public BookCatalogRepository getBookCatalogRepository() {
        if (bookCatalogRepository == null) {
            bookCatalogRepository = new BookCatalogRepository(appContext);
        }
        return bookCatalogRepository;
    }
}
