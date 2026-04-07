package com.icatchinc.dvr.widget;

import android.content.SharedPreferences;

import java.util.Calendar;

/**
 * Pure-logic helper for {@link CalendarOverlayView}'s recording-day cache.
 *
 * Extracted so the read/write/expiry rules can be unit-tested without
 * spinning up the View. Behaviour:
 *
 *  - key:  "rec_{dvrId}_{year}_{month}" (+ "_ts" for the write timestamp)
 *  - value: comma-separated day numbers, "" means "no recordings that month"
 *  - expiry: a cached entry is considered stale once the wall-clock day rolls
 *    over, so the dot markers refresh at least daily
 */
public final class CalendarRecordingDayCache {

    public static final String PREFS = "calendar_recording_days";

    private CalendarRecordingDayCache() {}

    public static String cacheKey(long dvrId, int year, int month) {
        return "rec_" + dvrId + "_" + year + "_" + month;
    }

    /** @return cached days, or {@code null} if missing or stale. */
    public static int[] read(SharedPreferences prefs, long dvrId, int year, int month, long nowMillis) {
        String key = cacheKey(dvrId, year, month);
        String csv = prefs.getString(key, null);
        if (csv == null) return null;

        long ts = prefs.getLong(key + "_ts", 0);
        Calendar cached = Calendar.getInstance();
        cached.setTimeInMillis(ts);
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(nowMillis);
        if (cached.get(Calendar.YEAR) != now.get(Calendar.YEAR)
                || cached.get(Calendar.DAY_OF_YEAR) != now.get(Calendar.DAY_OF_YEAR)) {
            return null;
        }

        if (csv.isEmpty()) return new int[0];
        String[] parts = csv.split(",");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ignore) {
                // leave 0 — corrupt entry, but don't crash the calendar render
            }
        }
        return out;
    }

    public static void write(SharedPreferences prefs, long dvrId, int year, int month,
                             int[] days, long nowMillis) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < days.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(days[i]);
        }
        String key = cacheKey(dvrId, year, month);
        prefs.edit()
                .putString(key, sb.toString())
                .putLong(key + "_ts", nowMillis)
                .apply();
    }
}
