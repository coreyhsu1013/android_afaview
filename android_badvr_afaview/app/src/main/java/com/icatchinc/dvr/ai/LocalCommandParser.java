package com.icatchinc.dvr.ai;

import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Local (offline) command parser — the "陽春 LLM".
 * Handles common Chinese natural language commands with regex.
 * Will be replaced by a real LLM endpoint in the future.
 */
public class LocalCommandParser implements AiCommandService {

    @Override
    public void parseCommand(String userText, CommandCallback callback) {
        if (userText == null || userText.trim().isEmpty()) {
            callback.onError("沒有收到語音內容");
            return;
        }

        String text = userText.trim();
        AiCommand cmd = new AiCommand();
        cmd.rawText = text;

        // Try each parser in order
        if (tryParsePlayback(text, cmd)) {
            callback.onResult(cmd);
        } else if (tryParseSwitchCamera(text, cmd)) {
            callback.onResult(cmd);
        } else if (tryParseRelay(text, cmd)) {
            callback.onResult(cmd);
        } else if (tryParseLive(text, cmd)) {
            callback.onResult(cmd);
        } else if (tryParseSnapshot(text, cmd)) {
            callback.onResult(cmd);
        } else if (tryParseDownload(text, cmd)) {
            callback.onResult(cmd);
        } else {
            cmd.errorMessage = "無法理解「" + text + "」，請試試：\n" +
                    "• 播放昨天下午3點\n" +
                    "• 切到第2台攝影機\n" +
                    "• 開門\n" +
                    "• 截圖";
            callback.onResult(cmd);
        }
    }

    // ---- Playback: time-based recording search ----

    private boolean tryParsePlayback(String text, AiCommand cmd) {
        // Keywords that indicate playback intent
        if (!containsAny(text, "播放", "回放", "看", "找", "查", "調", "點", "時")) {
            return false;
        }

        Calendar cal = Calendar.getInstance();
        boolean hasTime = false;

        // Parse relative day (check longer patterns first to avoid substring match)
        if (text.contains("大前天")) {
            cal.add(Calendar.DAY_OF_MONTH, -3);
            hasTime = true;
        } else if (text.contains("前天")) {
            cal.add(Calendar.DAY_OF_MONTH, -2);
            hasTime = true;
        } else if (text.contains("昨天") || text.contains("昨日")) {
            cal.add(Calendar.DAY_OF_MONTH, -1);
            hasTime = true;
        } else if (text.contains("今天") || text.contains("今日")) {
            // today, no change
            hasTime = true;
        }

        // Parse "X天前"
        Matcher dayAgo = Pattern.compile("(\\d+)\\s*天前").matcher(text);
        if (dayAgo.find()) {
            cal.add(Calendar.DAY_OF_MONTH, -Integer.parseInt(dayAgo.group(1)));
            hasTime = true;
        }

        // Parse "上禮拜X" / "上週X"
        Matcher lastWeek = Pattern.compile("上[禮週周]?[拜]?([一二三四五六日天])").matcher(text);
        if (lastWeek.find()) {
            int targetDow = parseDayOfWeek(lastWeek.group(1));
            cal.add(Calendar.WEEK_OF_YEAR, -1);
            cal.set(Calendar.DAY_OF_WEEK, targetDow);
            hasTime = true;
        }

        // Parse time of day period
        int periodHour = -1;
        if (containsAny(text, "凌晨", "半夜")) {
            periodHour = 2;
        } else if (containsAny(text, "早上", "早晨", "上午")) {
            periodHour = 9;
        } else if (text.contains("中午")) {
            periodHour = 12;
        } else if (containsAny(text, "下午", "午後")) {
            periodHour = 14;
        } else if (containsAny(text, "傍晚", "黃昏")) {
            periodHour = 17;
        } else if (containsAny(text, "晚上", "晚間", "夜間", "夜裡")) {
            periodHour = 20;
        }

        // Parse specific hour: "3點" "15點" "3點半" "3點30"
        Matcher hourMatch = Pattern.compile("(\\d{1,2})\\s*[點時]\\s*(半|(\\d{1,2})\\s*分?)?").matcher(text);
        if (hourMatch.find()) {
            int hour = Integer.parseInt(hourMatch.group(1));
            int minute = 0;
            if (hourMatch.group(2) != null) {
                if (hourMatch.group(2).equals("半")) {
                    minute = 30;
                } else if (hourMatch.group(3) != null) {
                    minute = Integer.parseInt(hourMatch.group(3));
                }
            }
            // Adjust for AM/PM based on period
            if (hour < 12 && periodHour >= 12 && !containsAny(text, "凌晨", "半夜", "早上", "早晨", "上午", "中午")) {
                hour += 12;
            }
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, 0);
            hasTime = true;
        } else if (periodHour >= 0) {
            cal.set(Calendar.HOUR_OF_DAY, periodHour);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            hasTime = true;
        }

        // Parse "X小時前" / "X分鐘前" (only if no specific day/time already set)
        if (!hasTime) {
            Matcher hoursAgo = Pattern.compile("(\\d+)\\s*[個]?小時前").matcher(text);
            if (hoursAgo.find()) {
                cal = Calendar.getInstance();
                cal.add(Calendar.HOUR_OF_DAY, -Integer.parseInt(hoursAgo.group(1)));
                hasTime = true;
            }
        }
        if (!hasTime) {
            Matcher minsAgo = Pattern.compile("(\\d+)\\s*分[鐘]?前").matcher(text);
            if (minsAgo.find()) {
                cal = Calendar.getInstance();
                cal.add(Calendar.MINUTE, -Integer.parseInt(minsAgo.group(1)));
                hasTime = true;
            }
        }

        if (!hasTime) return false;

        cmd.action = AiCommand.Action.PLAYBACK;
        cmd.datetime = cal.getTimeInMillis();

        // Phase 4 semantic event search: phrases like "有人來 / 有動作 / 異常" turn this
        // into a "find nearest event" jump after the seek completes.
        if (containsAny(text, "有人", "人來", "有動作", "動作", "事件", "異常", "警報", "可疑")) {
            cmd.searchEvent = true;
        }

        // Parse camera number if mentioned
        Matcher camMatch = Pattern.compile("第?\\s*(\\d+)\\s*[號台]?\\s*[攝鏡]").matcher(text);
        if (camMatch.find()) {
            cmd.camera = Integer.parseInt(camMatch.group(1));
        }

        return true;
    }

    // ---- Switch camera ----

    private boolean tryParseSwitchCamera(String text, AiCommand cmd) {
        Matcher m = Pattern.compile("切[到換]?\\s*第?\\s*(\\d+)\\s*[號台]?\\s*[攝鏡]?").matcher(text);
        if (!m.find()) {
            m = Pattern.compile("第?\\s*(\\d+)\\s*[號台]\\s*[攝鏡]").matcher(text);
            if (!m.find()) return false;
        }
        cmd.action = AiCommand.Action.SWITCH_CAMERA;
        cmd.camera = Integer.parseInt(m.group(1));
        return true;
    }

    // ---- Relay / gate ----

    private boolean tryParseRelay(String text, AiCommand cmd) {
        if (containsAny(text, "開門", "開鐵捲門", "開閘門", "開大門", "啟動門")) {
            cmd.action = AiCommand.Action.RELAY_ACTIVATE;
            return true;
        }
        return false;
    }

    // ---- Live ----

    private boolean tryParseLive(String text, AiCommand cmd) {
        if (containsAny(text, "即時", "實時", "直播", "現場", "live", "LIVE")) {
            cmd.action = AiCommand.Action.LIVE;
            return true;
        }
        return false;
    }

    // ---- Snapshot ----

    private boolean tryParseSnapshot(String text, AiCommand cmd) {
        if (containsAny(text, "截圖", "拍照", "擷取", "存圖", "螢幕截圖")) {
            cmd.action = AiCommand.Action.SNAPSHOT;
            return true;
        }
        return false;
    }

    // ---- Download ----

    private boolean tryParseDownload(String text, AiCommand cmd) {
        if (containsAny(text, "下載", "存檔", "備份", "匯出")) {
            cmd.action = AiCommand.Action.DOWNLOAD;
            return true;
        }
        return false;
    }

    // ---- Helpers ----

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private int parseDayOfWeek(String ch) {
        switch (ch) {
            case "一": return Calendar.MONDAY;
            case "二": return Calendar.TUESDAY;
            case "三": return Calendar.WEDNESDAY;
            case "四": return Calendar.THURSDAY;
            case "五": return Calendar.FRIDAY;
            case "六": return Calendar.SATURDAY;
            case "日": case "天": return Calendar.SUNDAY;
            default: return Calendar.MONDAY;
        }
    }
}
