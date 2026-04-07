package com.icatchinc.dvr.ai;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Remote LLM service — calls DeepSeek (or any OpenAI-compatible) API directly.
 * Sends user voice text to LLM and parses structured JSON response.
 */
public class RemoteLlmService implements AiCommandService {
    private static final String TAG = "RemoteLlmService";
    private static final MediaType JSON_TYPE = MediaType.get("application/json; charset=utf-8");

    private final String endpoint;
    private final String apiKey;
    private final OkHttpClient client;

    public RemoteLlmService(String endpoint, String apiKey) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }

    private String buildSystemPrompt() {
        Calendar cal = Calendar.getInstance();
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss (EEEE)", Locale.TAIWAN).format(cal.getTime());

        return "你是 DVR 監控 App 的語音助手。用戶會用中文語音指令操作監控系統。\n" +
                "現在時間: " + now + "\n\n" +
                "請將用戶的語音指令解析為 JSON 格式回應。只回傳 JSON，不要其他文字。\n\n" +
                "支援的動作:\n" +
                "1. playback - 回放錄影。需要 datetime (ISO 8601 格式)\n" +
                "   例: {\"action\":\"playback\",\"datetime\":\"2026-03-28T15:00:00\",\"camera\":-1}\n" +
                "2. live - 回到即時畫面\n" +
                "   例: {\"action\":\"live\"}\n" +
                "3. switch_camera - 切換鏡頭。camera 為頻道編號 (1-based)\n" +
                "   例: {\"action\":\"switch_camera\",\"camera\":2}\n" +
                "4. snapshot - 截圖\n" +
                "   例: {\"action\":\"snapshot\"}\n" +
                "5. download - 下載錄影\n" +
                "   例: {\"action\":\"download\"}\n" +
                "6. relay_activate - 開門/啟動繼電器\n" +
                "   例: {\"action\":\"relay_activate\"}\n\n" +
                "如果無法理解，回傳: {\"action\":\"unknown\",\"error\":\"無法理解指令\"}\n\n" +
                "注意:\n" +
                "- 「前天」「昨天」「大前天」等相對日期要換算成實際日期\n" +
                "- 「下午3點」= 15:00，「凌晨2點」= 02:00\n" +
                "- camera=-1 表示不切換頻道";
    }

    @Override
    public void parseCommand(String userText, CommandCallback callback) {
        new Thread(() -> {
            try {
                JSONObject reqBody = new JSONObject();
                reqBody.put("model", "deepseek-chat");

                JSONArray messages = new JSONArray();
                JSONObject systemMsg = new JSONObject();
                systemMsg.put("role", "system");
                systemMsg.put("content", buildSystemPrompt());
                messages.put(systemMsg);

                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", userText);
                messages.put(userMsg);

                reqBody.put("messages", messages);
                reqBody.put("temperature", 0.1);
                reqBody.put("max_tokens", 200);

                // Ensure endpoint ends with /chat/completions
                String url = endpoint;
                if (!url.endsWith("/chat/completions")) {
                    if (!url.endsWith("/")) url += "/";
                    url += "chat/completions";
                }

                RequestBody body = RequestBody.create(reqBody.toString(), JSON_TYPE);
                Request.Builder requestBuilder = new Request.Builder()
                        .url(url)
                        .post(body)
                        .addHeader("Content-Type", "application/json");

                if (apiKey != null && !apiKey.isEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer " + apiKey);
                }

                Request request = requestBuilder.build();
                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    String errBody = response.body() != null ? response.body().string() : "";
                    response.close();
                    callback.onError("AI 伺服器回應錯誤: " + response.code() + " " + errBody);
                    return;
                }

                String responseBody = response.body() != null ? response.body().string() : "";
                response.close();

                // Parse OpenAI-compatible response
                JSONObject respObj = new JSONObject(responseBody);
                JSONArray choices = respObj.optJSONArray("choices");
                if (choices == null || choices.length() == 0) {
                    callback.onError("AI 無回應");
                    return;
                }

                String content = choices.getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                        .trim();

                // Strip markdown code block if present
                if (content.startsWith("```json")) {
                    content = content.substring(7);
                }
                if (content.startsWith("```")) {
                    content = content.substring(3);
                }
                if (content.endsWith("```")) {
                    content = content.substring(0, content.length() - 3);
                }
                content = content.trim();

                AiCommand cmd = parseResponse(content, userText);
                callback.onResult(cmd);

            } catch (IOException e) {
                Log.e(TAG, "Network error", e);
                callback.onError("無法連線到 AI 伺服器");
            } catch (Exception e) {
                Log.e(TAG, "Parse error", e);
                callback.onError("AI 回應格式錯誤: " + e.getMessage());
            }
        }).start();
    }

    // Package-private for unit testing
    AiCommand parseResponse(String json, String originalText) throws Exception {
        JSONObject obj = new JSONObject(json);
        AiCommand cmd = new AiCommand();
        cmd.rawText = originalText;

        String action = obj.optString("action", "unknown");
        switch (action) {
            case "playback":
                cmd.action = AiCommand.Action.PLAYBACK;
                String dt = obj.optString("datetime", "");
                if (!dt.isEmpty()) {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                        Date date = sdf.parse(dt);
                        if (date != null) cmd.datetime = date.getTime();
                    } catch (Exception ignored) {}
                }
                break;
            case "live":
                cmd.action = AiCommand.Action.LIVE;
                break;
            case "switch_camera":
                cmd.action = AiCommand.Action.SWITCH_CAMERA;
                break;
            case "download":
                cmd.action = AiCommand.Action.DOWNLOAD;
                break;
            case "relay_activate":
                cmd.action = AiCommand.Action.RELAY_ACTIVATE;
                break;
            case "snapshot":
                cmd.action = AiCommand.Action.SNAPSHOT;
                break;
            default:
                cmd.action = AiCommand.Action.UNKNOWN;
                cmd.errorMessage = obj.optString("error", "無法理解指令");
                break;
        }

        cmd.camera = obj.optInt("camera", -1);
        cmd.durationSec = obj.optInt("duration", 0);
        return cmd;
    }
}
