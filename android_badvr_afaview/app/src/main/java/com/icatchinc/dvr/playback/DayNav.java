package com.icatchinc.dvr.playback;

import java.util.Locale;

import java.util.Calendar;

/**
 * Pure helpers for day-by-day playback navigation. Extracted from
 * PlaybackControlHandler.shiftDay so the "won't cross today" rule and
 * the date arithmetic can be unit tested without an Activity.
 */
public final class DayNav {

    private DayNav() {}

    /** Result tuple: 1-based month (1..12). */
    public static final class Ymd {
        public final int year, month, day;
        public Ymd(int y, int m, int d) { year = y; month = m; day = d; }
    }

    /**
     * Compute the target day after applying {@code delta} days to (y, m1, d).
     * Returns {@code null} if the target falls strictly after {@code today}
     * (we never let playback navigate into the future).
     *
     * @param month1Based 1..12
     */
    public static Ymd shift(int year, int month1Based, int day, int delta, Calendar today) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month1Based - 1, day, 0, 0, 0);
        cal.add(Calendar.DAY_OF_MONTH, delta);

        Calendar todayMidnight = (Calendar) today.clone();
        todayMidnight.set(Calendar.HOUR_OF_DAY, 23);
        todayMidnight.set(Calendar.MINUTE, 59);
        todayMidnight.set(Calendar.SECOND, 59);
        todayMidnight.set(Calendar.MILLISECOND, 999);
        if (cal.after(todayMidnight)) return null;

        return new Ymd(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * Format a day label as YYYY/MM/DD (matches PlaybackControlHandler.updateDayLabel).
     */
    public static String formatLabel(int year, int month1Based, int day) {
        return String.format(Locale.US, "%04d/%02d/%02d", year, month1Based, day);
    }
}
