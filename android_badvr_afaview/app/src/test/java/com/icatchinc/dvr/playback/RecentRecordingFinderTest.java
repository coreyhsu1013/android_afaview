package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class RecentRecordingFinderTest {

    /** Pin "today" so the lookback is deterministic. */
    private static Calendar today() {
        Calendar c = Calendar.getInstance();
        c.set(2026, Calendar.APRIL, 15, 12, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** key = "y-m" */
    private static String k(int y, int m) { return y + "-" + m; }

    private static RecentRecordingFinder.MonthDayProvider stub(Map<String, int[]> data) {
        return (y, m) -> data.get(k(y, m));
    }

    @Test
    public void todayHasRecording_picksToday() {
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2026, 4), new int[]{1, 7, 15});
        assertArrayEquals(new int[]{2026, 4, 15},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void currentMonthIgnoresFutureDays() {
        // Today is the 15th — recording on 30 must be ignored even though SDK returned it
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2026, 4), new int[]{10, 30});
        assertArrayEquals(new int[]{2026, 4, 10},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void emptyCurrentMonthFallsBackToPriorMonth() {
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2026, 4), new int[0]);
        d.put(k(2026, 3), new int[]{5, 28});
        assertArrayEquals(new int[]{2026, 3, 28},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void priorMonthsAllowFullDayRange() {
        // March 30 is "after" today's day-of-month (15) but it's a prior month → valid
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2026, 3), new int[]{30});
        assertArrayEquals(new int[]{2026, 3, 30},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void crossesYearBoundary() {
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2025, 11), new int[]{20});
        assertArrayEquals(new int[]{2025, 11, 20},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void noRecordingsReturnsNull() {
        assertNull(RecentRecordingFinder.findMostRecent(today(), stub(new HashMap<>())));
    }

    @Test
    public void exactly12MonthsBackIsLastChance() {
        // 12 months back from April 2026 = May 2025 (lookback covers months i=0..11
        // i.e. April..May going backward inclusive)
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2025, 5), new int[]{1});
        assertArrayEquals(new int[]{2025, 5, 1},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void thirteenMonthsBackIsTooFar() {
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2025, 4), new int[]{1});
        assertNull(RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void nullProviderReturnsNull() {
        assertNull(RecentRecordingFinder.findMostRecent(today(), null));
    }

    @Test
    public void nullDaysArrayIsTreatedAsEmpty() {
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2026, 4), null);
        d.put(k(2026, 3), new int[]{15});
        assertArrayEquals(new int[]{2026, 3, 15},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }

    @Test
    public void corruptDayValuesAreSkipped() {
        // 0 and 32 should be ignored; only valid 1..31 considered
        Map<String, int[]> d = new HashMap<>();
        d.put(k(2026, 4), new int[]{0, 32, 7});
        assertArrayEquals(new int[]{2026, 4, 7},
                RecentRecordingFinder.findMostRecent(today(), stub(d)));
    }
}
