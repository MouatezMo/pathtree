package com.mo.pathtree.app.core;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateChecker {

    public interface UpdateCallback {
        void onUpdateAvailable(String versionName, int versionCode,
                               String downloadUrl, String message, boolean forceUpdate);
        void onNoUpdate();
        void onError(String message);
    }

    private static final String UPDATE_URL = "https://raw.githubusercontent.com/MouatezMo/PathTree/main/update.json";

    private int currentVersionCode;
    private Handler mainHandler;

    public UpdateChecker(int currentVersionCode) {
        this.currentVersionCode = currentVersionCode;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void check(final UpdateCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(UPDATE_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);

                    int code = conn.getResponseCode();
                    if (code != 200) {
                        postError(callback, "Server returned " + code);
                        return;
                    }

                    BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();

                    JSONObject json = new JSONObject(sb.toString());
                    final int remoteVersionCode = json.getInt("versionCode");
                    final String remoteVersionName = json.getString("versionName");
                    final String downloadUrl = json.getString("downloadUrl");
                    final String rawMessage = json.optString("updateMessage", "null");
                    final boolean forceUpdate = json.optBoolean("isForceUpdate", false);

                    // null أو "null" = استخدم الرسالة الافتراضية
                    final String message = (rawMessage.equals("null") || rawMessage.isEmpty())
                        ? null : rawMessage;

                    if (remoteVersionCode > currentVersionCode) {
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                callback.onUpdateAvailable(
                                    remoteVersionName, remoteVersionCode,
                                    downloadUrl, message, forceUpdate);
                            }
                        });
                    } else {
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() { callback.onNoUpdate(); }
                        });
                    }
                } catch (final Exception e) {
                    postError(callback, e.getMessage());
                }
            }
        }).start();
    }

    private void postError(final UpdateCallback callback, final String msg) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() { callback.onError(msg); }
        });
    }
}