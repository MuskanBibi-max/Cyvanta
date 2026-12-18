
package com.cyvanta.security;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Cyvanta.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_HISTORY = "scan_history";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_RECORD = "record";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_HISTORY + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RECORD + " TEXT NOT NULL)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        // Add future database upgrade logic here.
    }

    // Save a scan record
    public void insertScan(String record) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD, record);

        db.insert(TABLE_HISTORY, null, values);
        db.close();
    }

    // Get all records, newest first
    public ArrayList<String> getAllScans() {

        ArrayList<String> records = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_RECORD +
                        " FROM " + TABLE_HISTORY +
                        " ORDER BY " + COLUMN_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                records.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return records;
    }

    // Get all records with their database IDs for sync
    public ArrayList<String[]> getAllScansForSync() {

        ArrayList<String[]> records = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_ID + ", " + COLUMN_RECORD +
                        " FROM " + TABLE_HISTORY +
                        " ORDER BY " + COLUMN_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String id = String.valueOf(cursor.getInt(0));
                String record = cursor.getString(1);
                records.add(new String[]{id, record});
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return records;
    }

    // Delete one record using its displayed position
    public void deleteScan(int displayPosition) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_ID +
                        " FROM " + TABLE_HISTORY +
                        " ORDER BY " + COLUMN_ID + " DESC LIMIT 1 OFFSET ?",
                new String[]{String.valueOf(displayPosition)}
        );

        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);

            db.delete(
                    TABLE_HISTORY,
                    COLUMN_ID + "=?",
                    new String[]{String.valueOf(id)}
            );
        }

        cursor.close();
        db.close();
    }

    // Delete all scan records
    public void clearAllScans() {

        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_HISTORY, null, null);

        db.close();
    }

    // Check whether the database contains records
    public boolean hasScans() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_HISTORY,
                null
        );

        boolean result = false;

        if (cursor.moveToFirst()) {
            result = cursor.getInt(0) > 0;
        }

        cursor.close();
        db.close();

        return result;
    }
}
