package com.icatchinc.dvr;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/**
 * Client-side notification suppression. Filters incoming FCM messages by:
 *   - global mute (panic switch)
 *   - quiet hours (start/end in 24h, wrap-around supported)
 *   - per-device mute
 *   - per-(device,channel) mute
 *
 * Pure logic methods are package-visible / static for unit testing without
 * SharedPreferences. The {@link #shouldSuppress(long, int, long)} entry point
 * pulls all settings from prefs at call time.
 */
public class NotificationFilter {

    static final String PREFS = "notif_filter";
    static final String KEY_GLOBAL_MUTE = "global_mute";
    static final String KEY_QUIET_ENABLED = "quiet_enabled";
    static final String KEY_QUIET_START_HOUR = "quiet_start_hour"; // 0..23
    static final String KEY_QUIET_END_HOUR = "quiet_end_hour";     // 0..23
    static final String KEY_MUTED_DEVICES = "muted_devices";       // CSV of long
    static final String KEY_MUTED_CHANNELS = "muted_channels";     // CSV of "dvrId:channel"
    static final String KEY_TYPE_MUTE_PREFIX = "type_mute_";       // + Category.name()

    private final SharedPreferences prefs;

    public NotificationFilter(Context ctx) {
        this.prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---- Pure logic (unit tested) ----

    /**
     * @return true if {@code hour} falls inside the quiet window [start, end).
     *         When start == end, the window is empty (never quiet).
     *         Wraps midnight: start=22, end=6 covers 22,23,0..5.
     */
    static boolean isQuietHour(int hour, int startHour, int endHour) {
        if (startHour == endHour) return false;
        if (startHour < endHour) {
            return hour >= startHour && hour < endHour;
        }
        // wrap-around
        return hour >= startHour || hour < endHour;
    }

    static Set<Long> parseDeviceCsv(String csv) {
        Set<Long> out = new HashSet<>();
        if (csv == null || csv.isEmpty()) return out;
        for (String tok : csv.split(",")) {
            tok = tok.trim();
            if (tok.isEmpty()) continue;
            try { out.add(Long.parseLong(tok)); } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    static String formatDeviceCsv(Set<Long> ids) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Long id : ids) {
            if (!first) sb.append(',');
            sb.append(id);
            first = false;
        }
        return sb.toString();
    }

    static String channelKey(long dvrId, int channel) {
        return dvrId + ":" + channel;
    }

    // ---- Prefs accessors ----

    public boolean isGlobalMute() {
        return prefs.getBoolean(KEY_GLOBAL_MUTE, false);
    }

    public void setGlobalMute(boolean mute) {
        prefs.edit().putBoolean(KEY_GLOBAL_MUTE, mute).apply();
    }

    public boolean isQuietEnabled() {
        return prefs.getBoolean(KEY_QUIET_ENABLED, false);
    }

    public int getQuietStartHour() {
        return prefs.getInt(KEY_QUIET_START_HOUR, 22);
    }

    public int getQuietEndHour() {
        return prefs.getInt(KEY_QUIET_END_HOUR, 7);
    }

    public void setQuietHours(boolean enabled, int startHour, int endHour) {
        prefs.edit()
                .putBoolean(KEY_QUIET_ENABLED, enabled)
                .putInt(KEY_QUIET_START_HOUR, startHour)
                .putInt(KEY_QUIET_END_HOUR, endHour)
                .apply();
    }

    public boolean isDeviceMuted(long dvrId) {
        return parseDeviceCsv(prefs.getString(KEY_MUTED_DEVICES, "")).contains(dvrId);
    }

    public void setDeviceMuted(long dvrId, boolean muted) {
        Set<Long> set = parseDeviceCsv(prefs.getString(KEY_MUTED_DEVICES, ""));
        if (muted) set.add(dvrId); else set.remove(dvrId);
        prefs.edit().putString(KEY_MUTED_DEVICES, formatDeviceCsv(set)).apply();
    }

    public boolean isChannelMuted(long dvrId, int channel) {
        String csv = prefs.getString(KEY_MUTED_CHANNELS, "");
        if (csv == null || csv.isEmpty()) return false;
        String key = channelKey(dvrId, channel);
        for (String tok : csv.split(",")) {
            if (tok.trim().equals(key)) return true;
        }
        return false;
    }

    public void setChannelMuted(long dvrId, int channel, boolean muted) {
        String csv = prefs.getString(KEY_MUTED_CHANNELS, "");
        Set<String> set = new HashSet<>();
        if (csv != null && !csv.isEmpty()) {
            for (String tok : csv.split(",")) {
                String t = tok.trim();
                if (!t.isEmpty()) set.add(t);
            }
        }
        String key = channelKey(dvrId, channel);
        if (muted) set.add(key); else set.remove(key);
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String s : set) {
            if (!first) sb.append(',');
            sb.append(s);
            first = false;
        }
        prefs.edit().putString(KEY_MUTED_CHANNELS, sb.toString()).apply();
    }

    public boolean isCategoryMuted(EventTypeClassifier.Category cat) {
        return prefs.getBoolean(KEY_TYPE_MUTE_PREFIX + cat.name(), false);
    }

    public void setCategoryMuted(EventTypeClassifier.Category cat, boolean muted) {
        prefs.edit().putBoolean(KEY_TYPE_MUTE_PREFIX + cat.name(), muted).apply();
    }

    /**
     * Single decision point used by {@link com.icatchinc.dvr.Services.BaseFCMService}.
     *
     * @param alert      raw FCM title/alert text used for category classification
     * @param dvrId      local DVR row id from DVRProvider
     * @param channel    1-based channel from FCM payload (-1 if none)
     * @param epochMs    notification timestamp in ms (uses Calendar default tz)
     * @return true if the notification should be silently dropped
     */
    public boolean shouldSuppress(String alert, long dvrId, int channel, long epochMs) {
        if (isGlobalMute()) return true;
        if (isDeviceMuted(dvrId)) return true;
        if (channel > 0 && isChannelMuted(dvrId, channel)) return true;
        EventTypeClassifier.Category cat = EventTypeClassifier.classify(alert);
        if (isCategoryMuted(cat)) return true;
        if (isQuietEnabled()) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(epochMs);
            int hour = cal.get(Calendar.HOUR_OF_DAY);
            if (isQuietHour(hour, getQuietStartHour(), getQuietEndHour())) return true;
        }
        return false;
    }
}
