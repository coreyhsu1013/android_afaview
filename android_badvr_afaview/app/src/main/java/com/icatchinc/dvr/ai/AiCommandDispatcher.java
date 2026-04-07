package com.icatchinc.dvr.ai;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Factory for creating the appropriate AiCommandService based on settings.
 * Falls back to LocalCommandParser when no remote endpoint is configured.
 */
public class AiCommandDispatcher {
    private static final String PREFS_NAME = "ai_settings";
    private static final String KEY_ENDPOINT = "llm_endpoint";
    private static final String KEY_API_KEY = "llm_api_key";

    // DeepSeek defaults
    public static final String DEFAULT_ENDPOINT = "https://api.deepseek.com/v1";
    public static final String DEFAULT_API_KEY = "sk-42e1b59bcd944205ac3855c0fc5fe38c";

    /**
     * Get the active AiCommandService.
     * If a remote endpoint is configured, use RemoteLlmService.
     * Otherwise, fall back to local parser.
     */
    public static AiCommandService getService(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String endpoint = prefs.getString(KEY_ENDPOINT, DEFAULT_ENDPOINT);
        String apiKey = prefs.getString(KEY_API_KEY, DEFAULT_API_KEY);
        if (endpoint != null && !endpoint.trim().isEmpty()) {
            return new RemoteLlmService(endpoint.trim(), apiKey != null ? apiKey.trim() : "");
        }
        return new LocalCommandParser();
    }

    public static String getEndpoint(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_ENDPOINT, DEFAULT_ENDPOINT);
    }

    public static void setEndpoint(Context context, String endpoint) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_ENDPOINT, endpoint).apply();
    }

    public static String getApiKey(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_API_KEY, DEFAULT_API_KEY);
    }

    public static void setApiKey(Context context, String apiKey) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_API_KEY, apiKey).apply();
    }
}
