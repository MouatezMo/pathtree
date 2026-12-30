package com.mo.pathtree.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class PrefHelper {

    private static final String PREF_NAME = "pathtree_prefs";
    private static final String KEY_LAST_PATH = "last_path";
    private static final String KEY_CHIPS = "chips";
    private static final String KEY_PRUNED_ONCE = "has_pruned_once";
    private static final String KEY_BROWSED_ONCE = "has_browsed_once";

    private SharedPreferences prefs;

    public PrefHelper(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setHasBrowsedOnce(boolean value) {
        prefs.edit().putBoolean(KEY_BROWSED_ONCE, value).apply();
    }

    public boolean hasBrowsedOnce() {
        return prefs.getBoolean(KEY_BROWSED_ONCE, false);
    }

    public void saveLastPath(String path) {
        prefs.edit().putString(KEY_LAST_PATH, path).apply();
    }

    public String getLastPath() {
        return prefs.getString(KEY_LAST_PATH, "");
    }

    public void saveChips(List<String> chips) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chips.size(); i++) {
            sb.append(chips.get(i));
            if (i < chips.size() - 1) sb.append("|||");
        }
        prefs.edit().putString(KEY_CHIPS, sb.toString()).apply();
    }

    public List<String> getChips() {
        String raw = prefs.getString(KEY_CHIPS, "");
        List<String> list = new ArrayList<>();
        if (raw.isEmpty()) return list;
        String[] parts = raw.split("\\|\\|\\|");
        for (String p : parts) {
            if (!p.trim().isEmpty()) list.add(p.trim());
        }
        return list;
    }

    public boolean hasChipsSaved() {
        return prefs.contains(KEY_CHIPS);
    }

    public void setHasPrunedOnce(boolean value) {
        prefs.edit().putBoolean(KEY_PRUNED_ONCE, value).apply();
    }

    public boolean hasPrunedOnce() {
        return prefs.getBoolean(KEY_PRUNED_ONCE, false);
    }
    
    private static final String KEY_UPDATE_AVAILABLE = "update_available";
    private static final String KEY_LATEST_VERSION = "latest_version";
    private static final String KEY_UPDATE_URL = "update_url";
    private static final String KEY_UPDATE_MESSAGE = "update_message";

    public void setUpdateAvailable(boolean available) {
        prefs.edit().putBoolean(KEY_UPDATE_AVAILABLE, available).apply();
    }

    public boolean isUpdateAvailable() {
        return prefs.getBoolean(KEY_UPDATE_AVAILABLE, false);
    }

    private static final String KEY_FORCE_UPDATE = "force_update";

    public void saveUpdateInfo(String version, String url, String message, boolean forceUpdate) {
        prefs.edit()
            .putString(KEY_LATEST_VERSION, version)
            .putString(KEY_UPDATE_URL, url)
            .putString(KEY_UPDATE_MESSAGE, message != null ? message : "")
            .putBoolean(KEY_UPDATE_AVAILABLE, true)
            .putBoolean(KEY_FORCE_UPDATE, forceUpdate)
            .apply();
    }

    public boolean isForceUpdate() {
        return prefs.getBoolean(KEY_FORCE_UPDATE, false);
    }

    public String getLatestVersion() { return prefs.getString(KEY_LATEST_VERSION, ""); }
    public String getUpdateUrl() { return prefs.getString(KEY_UPDATE_URL, ""); }
    public String getUpdateMessage() { return prefs.getString(KEY_UPDATE_MESSAGE, ""); }
}
