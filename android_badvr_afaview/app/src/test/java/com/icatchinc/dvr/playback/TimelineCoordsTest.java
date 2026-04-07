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

    @Test
    public void hourMinuteSecondAreIndependentDigits() {
        // 7h 23m 45s = 26625 sec → at pxPerSec=1, x=26625
        assertArrayEquals(new int[]{7, 23, 45},
                TimelineCoords.pixelToHms(26625, 0, 1f));
    }
}
