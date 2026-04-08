package com.icatchinc.dvr;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.icatchinc.dvr.Handlers.PlaybackControlHandler;

import org.junit.Test;

/**
 * Pin the 6-level zoom spec agreed during the playback redesign.
 * If anyone changes ZOOM_MINUTES this test should force a conversation.
 */
public class PlaybackZoomTest {

    @Test
    public void zoomLevelsMatchSpec() {
        // Spec 1.1.1 three-tier: L1=1440, L2={240,120,60}, L3={30,10}.
        assertArrayEquals(
                new int[]{1440, 240, 120, 60, 30, 10},
                PlaybackControlHandler.ZOOM_MINUTES);
    }

    @Test
    public void zoomLevelsAreStrictlyDecreasing() {
        int[] z = PlaybackControlHandler.ZOOM_MINUTES;
        for (int i = 1; i < z.length; i++) {
            assertTrue("ZOOM_MINUTES must decrease: index " + i,
                    z[i] < z[i - 1]);
        }
    }

    @Test
    public void zoomLevelsCoverDayDownTo10Minutes() {
        int[] z = PlaybackControlHandler.ZOOM_MINUTES;
        assertEquals("widest must be 24h", 1440, z[0]);
        assertEquals("narrowest must be 10m", 10, z[z.length - 1]);
    }
}
