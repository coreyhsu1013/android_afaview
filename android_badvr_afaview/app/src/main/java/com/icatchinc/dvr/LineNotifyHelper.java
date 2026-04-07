package com.icatchinc.dvr;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.IOException;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Phase 3: LINE Notify integration.
 * Sends push notification messages to LINE via LINE Notify API.
 * User stores their LINE Notify token in SharedPreferences.
 */
public class LineNotifyHelper {
    private static final String TAG = "LineNotifyHelper";
    private static final String LINE_NOTIFY_URL = "https://notify-api.line.me/api/notify";
    private static final String PREFS_NAME = "line_notify_prefs";
    private static final String KEY_TOKEN = "line_token";
    private static final String KEY_ENABLED = "line_enabled";

    private final SharedPreferences prefs;
    private final OkHttpClient client;

    public LineNotifyHelper(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.client = new OkHttpClient();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, "");
    }

    public void setToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
        // Email-pipeline: mirror to RTDB so the VPS parser can also push to LINE.
        try {
            com.icatchinc.dvr.sync.DeviceSyncService.uploadLineNotifyToken(token);
        } catch (Throwable t) {
            android.util.Log.e("LineNotifyHelper", "[token upload] " + t);
        }
    }

    public boolean isEnabled() {
        return prefs.getBoolean(KEY_ENABLED, false);
    }

    public void setEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public boolean hasToken() {
        String token = getToken();
        return token != null && !token.trim().isEmpty();
    }

    /**
     * Send a notification message to LINE Notify.
     * Must be called from a background thread.
     *
     * @param message The notification message text
     * @return true if sent successfully
     */
    public boolean sendNotification(String message) {
        if (!isEnabled() || !hasToken()) {
            return false;
        }

        RequestBody body = new FormBody.Builder()
                .add("message", message)
                .build();

        Request request = new Request.Builder()
                .url(LINE_NOTIFY_URL)
                .addHeader("Authorization", "Bearer " + getToken().trim())
                .post(body)
                .build();

        try {
            Response response = client.newCall(request).execute();
            boolean success = response.isSuccessful();
            if (!success) {
                Log.e(TAG, "LINE Notify failed: " + response.code() + " " + response.message());
            }
            response.close();
            return success;
        } catch (IOException e) {
            Log.e(TAG, "LINE Notify error", e);
            return false;
        }
    }

    /**
     * Send notification on a background thread (fire-and-forget).
     */
    public void sendNotificationAsync(String message) {
        if (!isEnabled() || !hasToken()) return;
        new Thread(() -> sendNotification(message)).start();
    }
}
