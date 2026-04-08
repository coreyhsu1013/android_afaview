package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;

import com.icatchinc.dvr.Handlers.PlaybackControlHandler;

import org.junit.Test;

public class TimelineZoomTierTest {

    @Test
    public void classify_fullDay_isL1() {
        assertEquals(TimelineZoomTier.L1, TimelineZoomTier.classify(1440));
    }

    @Test
    public void classify_4h_isL2() {
        assertEquals(TimelineZoomTier.L2, TimelineZoomTier.classify(240));
    }

    @Test
    public void classify_2h_isL2() {
        assertEquals(TimelineZoomTier.L2, TimelineZoomTier.classify(120));
    }

    @Test
    public void classify_1h_isL2() {
        assertEquals(TimelineZoomTier.L2, TimelineZoomTier.classify(60));
    }

    @Test
    public void classify_30m_isL3() {
        assertEquals(TimelineZoomTier.L3, TimelineZoomTier.classify(30));
    }

    @Test
    public void classify_10m_isL3() {
        assertEquals(TimelineZoomTier.L3, TimelineZoomTier.classify(10));
    }

    @Test
    public void classify_1m_isL3() {
        assertEquals(TimelineZoomTier.L3, TimelineZoomTier.classify(1));
    }

    @Test
    public void classify_59m_isL3() {
        assertEquals(TimelineZoomTier.L3, TimelineZoomTier.classify(59));
    }

    @Test
    public void classify_720m_isL1_clamp() {
        assertEquals(TimelineZoomTier.L1, TimelineZoomTier.classify(720));
    }

    @Test
    public void minTickSeconds_matchesSpec() {
        assertEquals(3600, TimelineZoomTier.L1.minTickSeconds());
        assertEquals(300,  TimelineZoomTier.L2.minTickSeconds());
        assertEquals(1,    TimelineZoomTier.L3.minTickSeconds());
    }

    @Test
    public void allRealZoomLevels_classifyToExpectedTier() {
        TimelineZoomTier[] expected = {
                TimelineZoomTier.L1,
                TimelineZoomTier.L2, TimelineZoomTier.L2, TimelineZoomTier.L2,
                TimelineZoomTier.L3, TimelineZoomTier.L3,
        };
        int i = 0;
        for (int z : PlaybackControlHandler.ZOOM_MINUTES) {
            assertEquals("zoom=" + z, expected[i++], TimelineZoomTier.classify(z));
        }
    }
}
