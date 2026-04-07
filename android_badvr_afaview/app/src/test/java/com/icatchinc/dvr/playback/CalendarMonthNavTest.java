package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;

public class CalendarMonthNavTest {

    private static Calendar at(int y, int m1, int d) {
        Calendar c = Calendar.getInstance();
        c.set(y, m1 - 1, d, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    // ---- isFutureMonth ----

    @Test
    public void prevMonth_alwaysAllowed() {
        Calendar view = at(2026, 4, 7);
        Calendar today = at(2026, 4, 7);
        assertFalse(CalendarMonthNav.isFutureMonth(view, today, -1));
    }

    @Test
    public void sameMonth_notFuture() {
        Calendar view = at(2026, 4, 7);
        Calendar today = at(2026, 4, 30);
        assertFalse(CalendarMonthNav.isFutureMonth(view, today, 0));
    }

    @Test
    public void nextMonth_blocked() {
        Calendar view = at(2026, 4, 7);
        Calendar today = at(2026, 4, 30);
        assertTrue(CalendarMonthNav.isFutureMonth(view, today, +1));
    }

    @Test
    public void crossYearBackward_allowed() {
        Calendar view = at(2026, 1, 15);
        Calendar today = at(2026, 4, 7);
        assertFalse(CalendarMonthNav.isFutureMonth(view, today, -1));
    }

    @Test
    public void crossYearForward_blocked() {
        Calendar view = at(2026, 12, 1);
        Calendar today = at(2026, 12, 31);
        assertTrue(CalendarMonthNav.isFutureMonth(view, today, +1));
    }

    @Test
    public void doesNotMutateInputs() {
        Calendar view = at(2026, 4, 7);
        Calendar today = at(2026, 4, 7);
        long viewBefore = view.getTimeInMillis();
        long todayBefore = today.getTimeInMillis();
        CalendarMonthNav.isFutureMonth(view, today, +1);
        org.junit.Assert.assertEquals(viewBefore, view.getTimeInMillis());
        org.junit.Assert.assertEquals(todayBefore, today.getTimeInMillis());
    }

    // ---- isFutureDay ----

    @Test
    public void today_isNotFuture() {
        Calendar today = at(2026, 4, 7);
        assertFalse(CalendarMonthNav.isFutureDay(2026, 4, 7, today));
    }

    @Test
    public void yesterday_isNotFuture() {
        Calendar today = at(2026, 4, 7);
        assertFalse(CalendarMonthNav.isFutureDay(2026, 4, 6, today));
    }

    @Test
    public void tomorrow_isFuture() {
        Calendar today = at(2026, 4, 7);
        assertTrue(CalendarMonthNav.isFutureDay(2026, 4, 8, today));
    }

    @Test
    public void priorYear_notFuture() {
        Calendar today = at(2026, 4, 7);
        assertFalse(CalendarMonthNav.isFutureDay(2025, 12, 31, today));
    }

    @Test
    public void nextYear_isFuture() {
        Calendar today = at(2026, 4, 7);
        assertTrue(CalendarMonthNav.isFutureDay(2027, 1, 1, today));
    }

    @Test
    public void priorMonthSameYear_notFuture() {
        Calendar today = at(2026, 4, 7);
        assertFalse(CalendarMonthNav.isFutureDay(2026, 3, 31, today));
    }

    @Test
    public void nextMonthSameYear_isFuture() {
        Calendar today = at(2026, 4, 7);
        assertTrue(CalendarMonthNav.isFutureDay(2026, 5, 1, today));
    }
}
