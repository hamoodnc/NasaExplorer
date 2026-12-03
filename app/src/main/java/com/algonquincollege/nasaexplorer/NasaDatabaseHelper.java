package com.algonquincollege.nasaexplorer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Data-access layer for persistent APOD favourites. */
public class NasaDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "nasa_explorer.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE = "favourites";

    /** Creates the database helper. */
    public NasaDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "image_date TEXT NOT NULL UNIQUE," +
                "image_url TEXT NOT NULL," +
                "hd_url TEXT," +
                "explanation TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    /** Inserts an item and returns its new ID, or -1 if it is already saved. */
    public long addFavourite(NasaItem item) {
        ContentValues values = toValues(item);
        long id = getWritableDatabase().insertWithOnConflict(
                TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        if (id != -1) item.setId(id);
        return id;
    }

    /** Returns all saved items with newest dates first. */
    public List<NasaItem> getAllFavourites() {
        List<NasaItem> items = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE, null, null, null,
                null, null, "image_date DESC")) {
            while (cursor.moveToNext()) items.add(fromCursor(cursor));
        }
        return items;
    }

    /** Returns one saved item, or null when it does not exist. */
    public NasaItem getFavourite(long id) {
        try (Cursor cursor = getReadableDatabase().query(TABLE, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return cursor.moveToFirst() ? fromCursor(cursor) : null;
        }
    }

    /** Deletes the saved item and returns true if a row was removed. */
    public boolean deleteFavourite(long id) {
        return getWritableDatabase().delete(TABLE, "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }

    private ContentValues toValues(NasaItem item) {
        ContentValues values = new ContentValues();
        values.put("title", item.getTitle());
        values.put("image_date", item.getDate());
        values.put("image_url", item.getImageUrl());
        values.put("hd_url", item.getHdUrl());
        values.put("explanation", item.getExplanation());
        return values;
    }

    private NasaItem fromCursor(Cursor cursor) {
        return new NasaItem(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("image_date")),
                cursor.getString(cursor.getColumnIndexOrThrow("image_url")),
                cursor.getString(cursor.getColumnIndexOrThrow("hd_url")),
                cursor.getString(cursor.getColumnIndexOrThrow("explanation")));
    }
}
