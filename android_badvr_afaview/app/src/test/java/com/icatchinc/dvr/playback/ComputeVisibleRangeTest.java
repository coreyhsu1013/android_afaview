package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertArrayEquals;

import com.icatchinc.dvr.Handlers.PlaybackControlHandler;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ComputeVisibleRangeTest {

    @Test
    public void fullDay_returnsFullRange() {
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(12 * 60, 1440));
    }

    @Test
    public void fullDay_ignoresCenter() {
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(0, 1440));
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(1439, 2000));
    }

    @Test
    public void centeredAtNoon_30minWindow() {
        // 12:00 ± 15 → [11:45, 12:15)
        assertArrayEquals(new int[]{12 * 60 - 15, 12 * 60 + 15},
                PlaybackControlHandler.computeVisibleRange(12 * 60, 30));
    }

    @Test
    public void centeredAtNoon_120minWindow() {
        assertArrayEquals(new int[]{11 * 60, 13 * 60},
                PlaybackControlHandler.computeVisibleRange(12 * 60, 120));
    }

    @Test
    public void clampsAtStartOfDay() {
        // center=10min, window=60 → would be [-20, 40], clamps start to 0 → [0, 60]
        assertArrayEquals(new int[]{0, 60},
                PlaybackControlHandler.computeVisibleRange(10, 60));
    }

    @Test
    public void clampsAtStartOfDay_zero() {
        assertArrayEquals(new int[]{0, 30},
                PlaybackControlHandler.computeVisibleRange(0, 30));
    }

    @Test
    public void clampsAtEndOfDay() {
        // center=23:50 (1430), window=60 → would be [1400, 1460], clamps to [1380, 1440]
        assertArrayEquals(new int[]{1380, 1440},
                PlaybackControlHandler.computeVisibleRange(1430, 60));
    }

    @Test
    public void clampsAtEndOfDay_lastMinute() {
        assertArrayEquals(new int[]{1410, 1440},
                PlaybackControlHandler.computeVisibleRange(1439, 30));
    }

    @Test
    public void allZoomLevels_produceWindowOfRequestedWidth() {
        for (int z : PlaybackControlHandler.ZOOM_MINUTES) {
            int[] r = PlaybackControlHandler.computeVisibleRange(12 * 60, z);
            int width = r[1] - r[0];
            int expected = Math.min(z, 1440);
            org.junit.Assert.assertEquals("zoom=" + z, expected, width);
        }
    }

    @Test
    public void window60_atMidpoint() {
        assertArrayEquals(new int[]{12 * 60 - 30, 12 * 60 + 30},
                PlaybackControlHandler.computeVisibleRange(12 * 60, 60));
    }
}
