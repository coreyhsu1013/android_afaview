package com.icatchinc.dvr.widget;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Calendar;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CalendarRecordingDayCacheTest {

    private SharedPreferences prefs;
    private long now;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        prefs = ctx.getSharedPreferences(CalendarRecordingDayCache.PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();

        // Pin "now" to noon on 2026-04-07 so the test is deterministic.
        Calendar c = Calendar.getInstance();
        c.set(2026, Calendar.APRIL, 7, 12, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        now = c.getTimeInMillis();
    }

    @Test
    public void cacheKeyIncludesAllDimensions() {
        assertEquals("rec_42_2026_4", CalendarRecordingDayCache.cacheKey(42L, 2026, 4));
        assertEquals("rec_99_2025_12", CalendarRecordingDayCache.cacheKey(99L, 2025, 12));
    }

    @Test
    public void readMissingReturnsNull() {
        assertNull(CalendarRecordingDayCache.read(prefs, 1L, 2026, 4, now));
    }

    @Test
    public void writeThenReadSameDayReturnsValues() {
        int[] days = {1, 5, 7, 28};
        CalendarRecordingDayCache.write(prefs, 1L, 2026, 4, days, now);
        assertArrayEquals(days, CalendarRecordingDayCache.read(prefs, 1L, 2026, 4, now));
    }

    @Test
    public void emptyArrayRoundTrips() {
        CalendarRecordingDayCache.write(prefs, 1L, 2026, 4, new int[0], now);
        assertArrayEquals(new int[0], CalendarRecordingDayCache.read(prefs, 1L, 2026, 4, now));
    }

    @Test
    public void cachedYesterdayExpires() {
        CalendarRecordingDayCache.write(prefs, 1L, 2026, 4, new int[]{3}, now);
        long tomorrow = now + 24 * 60 * 60 * 1000L;
        assertNull("entry stored 'yesterday' must be treated as stale",
                CalendarRecordingDayCache.read(prefs, 1L, 2026, 4, tomorrow));
    }

    @Test
    public void differentDvrIdsDoNotCollide() {
        CalendarRecordingDayCache.write(prefs, 1L, 2026, 4, new int[]{1, 2}, now);
        CalendarRecordingDayCache.write(prefs, 2L, 2026, 4, new int[]{9}, now);
        assertArrayEquals(new int[]{1, 2}, CalendarRecordingDayCache.read(prefs, 1L, 2026, 4, now));
        assertArrayEquals(new int[]{9},   CalendarRecordingDayCache.read(prefs, 2L, 2026, 4, now));
    }

    @Test
    public void corruptCsvSurvivesAsZeros() {
        prefs.edit()
                .putString(CalendarRecordingDayCache.cacheKey(1L, 2026, 4), "1,bogus,5")
                .putLong(CalendarRecordingDayCache.cacheKey(1L, 2026, 4) + "_ts", now)
                .commit();
        // Corrupt slot becomes 0; we don't crash the calendar render.
        assertArrayEquals(new int[]{1, 0, 5},
                CalendarRecordingDayCache.read(prefs, 1L, 2026, 4, now));
    }
}
