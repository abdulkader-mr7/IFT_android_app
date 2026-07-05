package com.tamilquran.ift.model.preference;

import android.content.SharedPreferences;
import android.util.Log;

import com.tamilquran.ift.constants.PrefsKeys;
import com.tamilquran.ift.model.entity.ReadingHistory;
import com.tamilquran.ift.model.entity.SuraProgress;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

public class ReadingHistoryStore {

    private static final String TAG = "ReadingHistoryStore";

    private final SharedPreferences preferences;

    public ReadingHistoryStore(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public ReadingHistory load() {
        ReadingHistory history = new ReadingHistory();
        String json = preferences.getString(PrefsKeys.READING_HISTORY_JSON, null);
        if (json != null && !json.isEmpty()) {
            parseJson(json, history);
            return history;
        }
        migrateLegacyLastRead(history);
        return history;
    }

    public void save(ReadingHistory history) {
        try {
            JSONObject root = new JSONObject();
            if (history.primary != null) {
                root.put("primary", toJson(history.primary));
            }
            JSONArray refs = new JSONArray();
            for (SuraProgress ref : history.references) {
                refs.put(toJson(ref));
            }
            root.put("references", refs);
            JSONObject progress = new JSONObject();
            for (Map.Entry<Integer, SuraProgress> entry : history.progressBySura.entrySet()) {
                progress.put(String.valueOf(entry.getKey()), toJson(entry.getValue()));
            }
            root.put("progressBySura", progress);
            preferences.edit().putString(PrefsKeys.READING_HISTORY_JSON, root.toString()).commit();
        } catch (JSONException e) {
            Log.e(TAG, "Failed to save reading history", e);
        }
    }

    private void migrateLegacyLastRead(ReadingHistory history) {
        int sura = preferences.getInt(PrefsKeys.SURA_NO, 0);
        int position = preferences.getInt(PrefsKeys.AYAH_NO, 0);
        if (sura <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        SuraProgress progress = new SuraProgress(sura, position, now);
        history.primary = progress.copy();
        history.progressBySura.put(sura, progress.copy());
        save(history);
    }

    private static void parseJson(String json, ReadingHistory history) {
        try {
            JSONObject root = new JSONObject(json);
            if (root.has("primary") && !root.isNull("primary")) {
                history.primary = fromJson(root.getJSONObject("primary"));
            }
            JSONArray refs = root.optJSONArray("references");
            if (refs != null) {
                for (int i = 0; i < refs.length(); i++) {
                    history.references.add(fromJson(refs.getJSONObject(i)));
                }
            }
            JSONObject progress = root.optJSONObject("progressBySura");
            if (progress != null) {
                Iterator<String> keys = progress.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    history.progressBySura.put(
                            Integer.parseInt(key),
                            fromJson(progress.getJSONObject(key)));
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Failed to parse reading history", e);
        }
    }

    private static JSONObject toJson(SuraProgress progress) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("sura", progress.sura);
        obj.put("listPosition", progress.listPosition);
        obj.put("updatedAt", progress.updatedAt);
        return obj;
    }

    private static SuraProgress fromJson(JSONObject obj) throws JSONException {
        return new SuraProgress(
                obj.getInt("sura"),
                obj.getInt("listPosition"),
                obj.optLong("updatedAt", System.currentTimeMillis()));
    }
}
