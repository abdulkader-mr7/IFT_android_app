package com.tamilquran.ift.model.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.tamilquran.ift.constants.DbConstants;
import com.tamilquran.ift.model.entity.BookEntity;
import com.tamilquran.ift.model.entity.SamarasamEntity;
import com.tamilquran.ift.model.entity.SuraHeaderEntity;
import com.tamilquran.ift.model.entity.VerseEntity;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Direct SQLite access for the legacy pre-built {@code alquran.mp3} database.
 * Room cannot validate this schema (NUMERIC columns, extra fields), so we
 * query it the same way the original IFT app did.
 */
public final class QuranDatabase {

    private static volatile QuranDatabase instance;

    private final Context appContext;
    private SQLiteDatabase readableDb;
    private SQLiteDatabase writableDb;

    private QuranDatabase(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public static QuranDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (QuranDatabase.class) {
                if (instance == null) {
                    File dbFile = context.getApplicationContext()
                            .getDatabasePath(DbConstants.DB_NAME);
                    if (!DatabaseBootstrap.isDatabaseReady(dbFile)) {
                        throw new IllegalStateException(
                                "Quran database is not ready. Run DatabaseBootstrap first.");
                    }
                    instance = new QuranDatabase(context);
                }
            }
        }
        return instance;
    }

    public static void resetInstance() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    private void close() {
        if (readableDb != null && readableDb.isOpen()) {
            readableDb.close();
        }
        if (writableDb != null && writableDb.isOpen()) {
            writableDb.close();
        }
        readableDb = null;
        writableDb = null;
    }

    private synchronized SQLiteDatabase getReadableDatabase() {
        if (readableDb == null || !readableDb.isOpen()) {
            File dbFile = appContext.getDatabasePath(DbConstants.DB_NAME);
            readableDb = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
        }
        return readableDb;
    }

    private synchronized SQLiteDatabase getWritableDatabase() {
        if (writableDb == null || !writableDb.isOpen()) {
            File dbFile = appContext.getDatabasePath(DbConstants.DB_NAME);
            writableDb = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
        }
        return writableDb;
    }

    public List<SuraHeaderEntity> getAllSuraHeaders() {
        List<SuraHeaderEntity> headers = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT surano, name, suratype, versecnt, bismi, bismi_arabic, name_arabic " +
                        "FROM alquran_head ORDER BY surano", null);
        try {
            while (cursor.moveToNext()) {
                headers.add(mapSuraHeader(cursor));
            }
        } finally {
            cursor.close();
        }
        return headers;
    }

    public SuraHeaderEntity getSuraHeader(int suraNo) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT surano, name, suratype, versecnt, bismi, bismi_arabic, name_arabic " +
                        "FROM alquran_head WHERE surano = ? LIMIT 1",
                new String[]{String.valueOf(suraNo)});
        try {
            if (cursor.moveToFirst()) {
                return mapSuraHeader(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<VerseEntity> getVersesForSura(int sura) {
        List<VerseEntity> verses = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT _id, sura, ayah, iftcontent, acontent, liked " +
                        "FROM alquran WHERE sura = ? ORDER BY _id",
                new String[]{String.valueOf(sura)});
        try {
            while (cursor.moveToNext()) {
                verses.add(mapVerse(cursor));
            }
        } finally {
            cursor.close();
        }
        return verses;
    }

    public VerseEntity getVerse(int sura, int ayah) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT _id, sura, ayah, iftcontent, acontent, liked " +
                        "FROM alquran WHERE sura = ? AND ayah = ? LIMIT 1",
                new String[]{String.valueOf(sura), String.valueOf(ayah)});
        try {
            if (cursor.moveToFirst()) {
                return mapVerse(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<VerseEntity> getFavorites() {
        List<VerseEntity> verses = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT _id, sura, ayah, iftcontent, acontent, liked " +
                        "FROM alquran WHERE liked = 1 ORDER BY _id", null);
        try {
            while (cursor.moveToNext()) {
                verses.add(mapVerse(cursor));
            }
        } finally {
            cursor.close();
        }
        return verses;
    }

    public int countSearch(String query) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM alquran WHERE iftcontent LIKE ?",
                new String[]{"%" + query + "%"});
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } finally {
            cursor.close();
        }
    }

    public List<VerseEntity> searchVerses(String query, int offset, int limit) {
        List<VerseEntity> verses = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT _id, sura, ayah, iftcontent, acontent, liked " +
                        "FROM alquran WHERE iftcontent LIKE ? ORDER BY sura, ayah LIMIT ? OFFSET ?",
                new String[]{"%" + query + "%", String.valueOf(limit), String.valueOf(offset)});
        try {
            while (cursor.moveToNext()) {
                verses.add(mapVerse(cursor));
            }
        } finally {
            cursor.close();
        }
        return verses;
    }

    public void updateLiked(int sura, int ayah, int liked) {
        getWritableDatabase().execSQL(
                "UPDATE alquran SET liked = ? WHERE sura = ? AND ayah = ?",
                new Object[]{liked, sura, ayah});
    }

    public List<BookEntity> getIftBooks() {
        return loadBooks("iftbooks");
    }

    public List<SamarasamEntity> getSamarasamBooks() {
        List<SamarasamEntity> books = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT sno, bookfilename, booktitle, cat, author, size FROM samarasam ORDER BY sno DESC",
                null);
        try {
            while (cursor.moveToNext()) {
                SamarasamEntity entity = new SamarasamEntity();
                entity.sno = cursor.getInt(0);
                entity.bookFilename = cursor.getString(1);
                entity.bookTitle = cursor.getString(2);
                entity.category = cursor.getString(3);
                entity.author = cursor.getString(4);
                entity.size = cursor.getInt(5);
                books.add(entity);
            }
        } finally {
            cursor.close();
        }
        return books;
    }

    public int getMaxIftBookSno() {
        return getMaxSno("iftbooks");
    }

    public int getMaxSamarasamSno() {
        return getMaxSno("samarasam");
    }

    public void insertIftBook(BookEntity book) {
        getWritableDatabase().execSQL(
                "INSERT OR REPLACE INTO iftbooks (sno, bookfilename, booktitle, cat, author, size) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                new Object[]{book.sno, book.bookFilename, book.bookTitle,
                        book.category, book.author, book.size});
    }

    public void insertSamarasam(SamarasamEntity book) {
        getWritableDatabase().execSQL(
                "INSERT OR REPLACE INTO samarasam (sno, bookfilename, booktitle, cat, author, size) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                new Object[]{book.sno, book.bookFilename, book.bookTitle,
                        book.category, book.author, book.size});
    }

    private List<BookEntity> loadBooks(String table) {
        List<BookEntity> books = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT sno, bookfilename, booktitle, cat, author, size FROM " + table +
                        " ORDER BY sno DESC", null);
        try {
            while (cursor.moveToNext()) {
                BookEntity entity = new BookEntity();
                entity.sno = cursor.getInt(0);
                entity.bookFilename = cursor.getString(1);
                entity.bookTitle = cursor.getString(2);
                entity.category = cursor.getString(3);
                entity.author = cursor.getString(4);
                entity.size = cursor.getInt(5);
                books.add(entity);
            }
        } finally {
            cursor.close();
        }
        return books;
    }

    private int getMaxSno(String table) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE(MAX(sno), 0) FROM " + table, null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } finally {
            cursor.close();
        }
    }

    private static SuraHeaderEntity mapSuraHeader(Cursor cursor) {
        SuraHeaderEntity entity = new SuraHeaderEntity();
        entity.suraNo = cursor.getInt(0);
        entity.name = cursor.getString(1);
        entity.suraType = cursor.getString(2);
        entity.verseCount = cursor.getInt(3);
        entity.bismi = cursor.getString(4);
        entity.bismiArabic = cursor.getString(5);
        entity.nameArabic = cursor.getString(6);
        return entity;
    }

    private static VerseEntity mapVerse(Cursor cursor) {
        VerseEntity entity = new VerseEntity();
        entity.id = cursor.getInt(0);
        entity.sura = cursor.getInt(1);
        entity.ayah = cursor.getInt(2);
        entity.tamilContent = cursor.getString(3);
        entity.arabicContent = cursor.getString(4);
        entity.liked = cursor.getInt(5);
        return entity;
    }
}
