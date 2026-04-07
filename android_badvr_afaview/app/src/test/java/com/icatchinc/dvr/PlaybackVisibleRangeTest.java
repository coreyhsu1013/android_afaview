package com.icatchinc.dvr;

import static org.junit.Assert.assertArrayEquals;

import com.icatchinc.dvr.Handlers.PlaybackControlHandler;

import org.junit.Test;

/**
 * Pin the [startMin, endMin) clamp logic for the 6-level zoom timeline.
 * Pure function — no Robolectric, no Activity.
 *
 * Width sequence: 1440 / 720 / 360 / 120 / 60 / 30
 */
public class PlaybackVisibleRangeTest {

    @Test
    public void fullDayAlwaysReturnsZeroTo1440() {
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(0, 1440));
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(720, 1440));
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(1439, 1440));
    }

    @Test
    public void widerThanDayStillClampsToWholeDay() {
        // Defensive: caller could pass anything; we never want > 1440
        assertArrayEquals(new int[]{0, 1440},
                PlaybackControlHandler.computeVisibleRange(720, 9999));
    }

    @Test
    public void centeredWindowSplitsEqually() {
        // 12:00 with a 2h window → 11:00..13:00
        assertArrayEquals(new int[]{660, 780},
                PlaybackControlHandler.computeVisibleRange(720, 120));
        // 12:00 with a 30m window → 11:45..12:15
        assertArrayEquals(new int[]{705, 735},
                PlaybackControlHandler.computeVisibleRange(720, 30));
    }

    @Test
    public void clampLeftEdgeAtMidnight() {
        // 00:10 with a 2h window: ideal start = -50, must clamp to 0
        assertArrayEquals(new int[]{0, 120},
                PlaybackControlHandler.computeVisibleRange(10, 120));
        // 00:00 with a 30m window
        assertArrayEquals(new int[]{0, 30},
                PlaybackControlHandler.computeVisibleRange(0, 30));
    }

    @Test
    public void clampRightEdgeBeforeMidnight() {
        // 23:50 with a 2h window: end would overflow, must shift left
        assertArrayEquals(new int[]{1320, 1440},
                PlaybackControlHandler.computeVisibleRange(1430, 120));
        // 23:59 with a 30m window
        assertArrayEquals(new int[]{1410, 1440},
                PlaybackControlHandler.computeVisibleRange(1439, 30));
    }

    @Test
    public void windowWidthIsAlwaysExactWhenNotFullDay() {
        int[] widths = {720, 360, 120, 60, 30};
        for (int w : widths) {
            for (int center = 0; center <= 1440; center += 17) {
                int[] r = PlaybackControlHandler.computeVisibleRange(center, w);
                int actual = r[1] - r[0];
                org.junit.Assert.assertEquals(
                        "width must equal visibleMinutes for w=" + w + " center=" + center,
                        w, actual);
                org.junit.Assert.assertTrue("startMin >= 0", r[0] >= 0);
                org.junit.Assert.assertTrue("endMin <= 1440", r[1] <= 1440);
            }
        }
    }
}
