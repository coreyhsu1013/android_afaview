package com.icatchinc.dvr.playback;

import java.util.Calendar;

/**
 * Pure helpers for calendar overlay month navigation. Extracted so the
 * "can move to month" / "is future day" rules can be unit tested without
 * inflating views.
 */
public final class CalendarMonthNav {

    private CalendarMonthNav() {}

    /**
     * @return true if applying {@code delta} months to {@code viewMonth} would
     * land on a month strictly after {@code today}'s month. Day-of-month is
     * ignored — both calendars are normalized to day=1 first.
     */
    public static boolean isFutureMonth(Calendar viewMonth, Calendar today, int delta) {
        Calendar next = (Calendar) viewMonth.clone();
        next.set(Calendar.DAY_OF_MONTH, 1);
        next.add(Calendar.MONTH, delta);
        Calendar todayMonth = (Calendar) today.clone();
        todayMonth.set(Calendar.DAY_OF_MONTH, 1);
        return next.after(todayMonth);
    }

    /**
     * @return true if (year, month, dayNum) is strictly after today.
     * Used by the day-cell builder to grey-out future cells.
     */
    public static boolean isFutureDay(int year, int month, int dayNum, Calendar today) {
        int ty = today.get(Calendar.YEAR);
        int tm = today.get(Calendar.MONTH) + 1;
        int td = today.get(Calendar.DAY_OF_MONTH);
        if (year > ty) return true;
        if (year < ty) return false;
        if (month > tm) return true;
        if (month < tm) return false;
        return dayNum > td;
    }
}
