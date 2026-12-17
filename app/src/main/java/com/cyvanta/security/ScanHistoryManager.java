
package com.cyvanta.security;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ScanHistoryManager {

    public static void deleteScan(Context context, int displayPosition) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String savedData = preferences.getString(KEY_HISTORY, "[]");

        try {
            JSONArray history = new JSONArray(savedData);

            int actualPosition = history.length() - 1 - displayPosition;

            if (actualPosition >= 0 && actualPosition < history.length()) {

                history.remove(actualPosition);

                preferences.edit()
                        .putString(KEY_HISTORY, history.toString())
                        .apply();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final String PREF_NAME = "CyvantaHistory";
    private static final String KEY_HISTORY = "scan_records";

    public static void saveScan(Context context, String type,
                                String scannedItem, String riskLevel,
                                String score) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String oldData = preferences.getString(KEY_HISTORY, "[]");

        try {
            JSONArray history = new JSONArray(oldData);

            String date = new SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a",
                    Locale.getDefault()
            ).format(new Date());

            String record = type + "\n"
                    + "Item: " + scannedItem + "\n"
                    + "Risk: " + riskLevel + "\n"
                    + "Score: " + score + "\n"
                    + "Date: " + date;

            history.put(record);

            preferences.edit()
                    .putString(KEY_HISTORY, history.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<String> getHistory(Context context) {

        ArrayList<String> records = new ArrayList<>();

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String savedData = preferences.getString(KEY_HISTORY, "[]");

        try {
            JSONArray history = new JSONArray(savedData);

            for (int i = history.length() - 1; i >= 0; i--) {
                records.add(history.getString(i));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public static void clearHistory(Context context) {

        SharedPreferences preferences =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        preferences.edit()
                .remove(KEY_HISTORY)
                .apply();
    }
}
