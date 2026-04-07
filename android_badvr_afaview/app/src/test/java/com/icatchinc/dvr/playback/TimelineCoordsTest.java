package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class TimelineCoordsTest {

    /** Full-day zoom: 1080px wide → 1080/86400 px per sec ≈ 0.0125 */
    private static final float PX_PER_SEC_FULL_DAY = 1080f / 86400f;

    @Test
    public void zeroDistanceMapsToMidnight() {
        assertArrayEquals(new int[]{0, 0, 0},
                TimelineCoords.pixelToHms(0, 0, PX_PER_SEC_FULL_DAY));
    }

    @Test
    public void exactlyAtStartingX() {
        assertArrayEquals(new int[]{0, 0, 0},
                TimelineCoords.pixelToHms(100, 100, PX_PER_SEC_FULL_DAY));
    }

    @Test
    public void noonInFullDayLayout() {
        // 12:00 is half the day → halfway across 1080px (offset 540)
        // 540 / (1080/86400) = 43200 sec = 12:00:00
        assertArrayEquals(new int[]{12, 0, 0},
                TimelineCoords.pixelToHms(540, 0, PX_PER_SEC_FULL_DAY));
    }

    @Test
    public void endOfDayInFullDayLayout() {
        // Just before midnight: 86399 sec
        float px = 86399f * PX_PER_SEC_FULL_DAY;
        int[] hms = TimelineCoords.pixelToHms(px, 0, PX_PER_SEC_FULL_DAY);
        // float rounding may put us at 23:59:58 or 23:59:59 — accept either
        org.junit.Assert.assertEquals(23, hms[0]);
        org.junit.Assert.assertEquals(59, hms[1]);
        org.junit.Assert.assertTrue("second was " + hms[2], hms[2] >= 58 && hms[2] <= 59);
    }

    @Test
    public void honorsStartingXOffset() {
        // pxPerSec = 1, startingX = 200
        // leftMargin 200 → 0sec, leftMargin 3661+200=3861 → 01:01:01
        assertArrayEquals(new int[]{0, 0, 0},
                TimelineCoords.pixelToHms(200, 200, 1f));
        assertArrayEquals(new int[]{1, 1, 1},
                TimelineCoords.pixelToHms(3861, 200, 1f));
    }

    @Test
    public void leftOfStartingXClampsToZero() {
        // pointer dragged before the timeline range — should not go negative
        assertArrayEquals(new int[]{0, 0, 0},
                TimelineCoords.pixelToHms(50, 200, 1f));
    }

    @Test
    public void truncatesFractionalSeconds() {
        // 90.7 sec → 00:01:30 (truncate, not round)
        assertArrayEquals(new int[]{0, 1, 30},
                TimelineCoords.pixelToHms(90.7f, 0, 1f));
    }

    @Test
    public void zoomedInLayout_30Min() {
        // 30-minute window in 1800px → 1px = 1sec
        // pointer at 600px → 10:00 elapsed within the window
        assertArrayEquals(new int[]{0, 10, 0},
                TimelineCoords.pixelToHms(600, 0, 1f));
    }

    @Test
    public void invalidPxPerSecReturnsZero() {
        assertArrayEquals(new int[]{0, 0, 0},
                TimelineCoords.pixelToHms(500, 0, 0f));
        assertArrayEquals(new int[]{0, 0, 0},
                TimelineCoords.pixelToHms(500, 0, -0.5f));
    }

    // ---- formatClock / formatDate ----

    @Test
    public void formatClock_zeroPads() {
        org.junit.Assert.assertEquals("00:00:00", TimelineCoords.formatClock(0, 0, 0));
        org.junit.Assert.assertEquals("01:02:03", TimelineCoords.formatClock(1, 2, 3));
        org.junit.Assert.assertEquals("23:59:59", TimelineCoords.formatClock(23, 59, 59));
    }

    @Test
    public void formatDate_zeroPads() {
        org.junit.Assert.assertEquals("2026-04-07", TimelineCoords.formatDate(2026, 4, 7));
        org.junit.Assert.assertEquals("2026-12-31", TimelineCoords.formatDate(2026, 12, 31));
        org.junit.Assert.assertEquals("0099-01-02", TimelineCoords.formatDate(99, 1, 2));
    }

    // ---- hmsToPixel (inverse) ----

    @Test
    public void hmsToPixel_midnightAtStartingX() {
        org.junit.Assert.assertEquals(100,
                TimelineCoords.hmsToPixel(0, 0, 0, 0, 100, 1f));
    }

    @Test
    public void hmsToPixel_noonInFullDayLayout() {
        // 12:00 = 43200 sec; pxPerSec=1080/86400; startingX=0; startMin=0
        // expected = 540
        org.junit.Assert.assertEquals(540,
                TimelineCoords.hmsToPixel(12, 0, 0, 0, 0, PX_PER_SEC_FULL_DAY));
    }

    @Test
    public void hmsToPixel_zoomedWindow_startMinOffset() {
        // window starts at 11:00 (660 min), pointer at 11:30:00, pxPerSec=1, startingX=200
        // offset = 1800 sec → x = 200 + 1800 = 2000
        org.junit.Assert.assertEquals(2000,
                TimelineCoords.hmsToPixel(11, 30, 0, 660, 200, 1f));
    }

    @Test
    public void hmsToPixel_pixelToHms_roundTrip() {
        // Pick arbitrary clock time, ensure round-trip is stable at pxPerSec=1
        int[] hms = TimelineCoords.pixelToHms(
                TimelineCoords.hmsToPixel(7, 23, 45, 0, 0, 1f),
                0, 1f);
        assertArrayEquals(new int[]{7, 23, 45}, hms);
    }

    @Test
    public void hmsToPixel_negativeOffsetAllowed() {
        // current time before window start: caller is expected to clamp,
        // helper itself just does math
        org.junit.Assert.assertEquals(100 - 60,
                TimelineCoords.hmsToPixel(10, 59, 0, 660, 100, 1f));
    }

    @Test
    public void hourMinuteSecondAreIndependentDigits() {
        // 7h 23m 45s = 26625 sec → at pxPerSec=1, x=26625
        assertArrayEquals(new int[]{7, 23, 45},
                TimelineCoords.pixelToHms(26625, 0, 1f));
    }
}
