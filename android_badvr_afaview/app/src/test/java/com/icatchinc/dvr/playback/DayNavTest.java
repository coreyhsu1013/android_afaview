package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Calendar;

public class DayNavTest {

    private static Calendar today(int y, int m1, int d) {
        Calendar c = Calendar.getInstance();
        c.set(y, m1 - 1, d, 12, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    // ---- shift ----

    @Test
    public void backOneDay_simple() {
        DayNav.Ymd r = DayNav.shift(2026, 4, 7, -1, today(2026, 4, 7));
        assertNotNull(r);
        assertEquals(2026, r.year);
        assertEquals(4, r.month);
        assertEquals(6, r.day);
    }

    @Test
    public void forwardToToday_allowed() {
        DayNav.Ymd r = DayNav.shift(2026, 4, 6, +1, today(2026, 4, 7));
        assertNotNull(r);
        assertEquals(7, r.day);
    }

    @Test
    public void forwardPastToday_blocked() {
        assertNull(DayNav.shift(2026, 4, 7, +1, today(2026, 4, 7)));
    }

    @Test
    public void crossesMonthBackward() {
        DayNav.Ymd r = DayNav.shift(2026, 4, 1, -1, today(2026, 4, 7));
        assertNotNull(r);
        assertEquals(2026, r.year);
        assertEquals(3, r.month);
        assertEquals(31, r.day);
    }

    @Test
    public void crossesYearBackward() {
        DayNav.Ymd r = DayNav.shift(2026, 1, 1, -1, today(2026, 4, 7));
        assertNotNull(r);
        assertEquals(2025, r.year);
        assertEquals(12, r.month);
        assertEquals(31, r.day);
    }

    @Test
    public void crossesMonthForward() {
        DayNav.Ymd r = DayNav.shift(2026, 3, 31, +1, today(2026, 4, 7));
        assertNotNull(r);
        assertEquals(4, r.month);
        assertEquals(1, r.day);
    }

    @Test
    public void leapDayMath() {
        DayNav.Ymd r = DayNav.shift(2024, 2, 28, +1, today(2026, 4, 7));
        assertNotNull(r);
        assertEquals(2, r.month);
        assertEquals(29, r.day);
    }

    @Test
    public void multiDayJumpBackward() {
        DayNav.Ymd r = DayNav.shift(2026, 4, 7, -7, today(2026, 4, 7));
        assertEquals(2026, r.year);
        assertEquals(3, r.month);
        assertEquals(31, r.day);
    }

    @Test
    public void zeroDelta_returnsSameDay() {
        DayNav.Ymd r = DayNav.shift(2026, 4, 7, 0, today(2026, 4, 7));
        assertEquals(7, r.day);
    }

    @Test
    public void today_includesEndOfDay() {
        // Even if today's clock is early morning, "today" still counts
        Calendar earlyMorning = today(2026, 4, 7);
        earlyMorning.set(Calendar.HOUR_OF_DAY, 1);
        DayNav.Ymd r = DayNav.shift(2026, 4, 7, 0, earlyMorning);
        assertNotNull(r);
    }

    // ---- formatLabel ----

    @Test
    public void formatLabel_zeroPads() {
        assertEquals("2026/04/07", DayNav.formatLabel(2026, 4, 7));
    }

    @Test
    public void formatLabel_twoDigitMonthDay() {
        assertEquals("2026/12/31", DayNav.formatLabel(2026, 12, 31));
    }

    @Test
    public void formatLabel_padsYear() {
        assertEquals("0099/01/02", DayNav.formatLabel(99, 1, 2));
    }
}
