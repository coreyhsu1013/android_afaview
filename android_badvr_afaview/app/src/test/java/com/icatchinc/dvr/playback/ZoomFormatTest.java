package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;

import com.icatchinc.dvr.Handlers.PlaybackControlHandler;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ZoomFormatTest {

    // ---- label ----

    @Test
    public void label_fullDay() {
        assertEquals("24H", ZoomFormat.label(1440));
    }

    @Test
    public void label_12h() {
        assertEquals("12H", ZoomFormat.label(720));
    }

    @Test
    public void label_1h() {
        assertEquals("1H", ZoomFormat.label(60));
    }

    @Test
    public void label_30min() {
        assertEquals("30M", ZoomFormat.label(30));
    }

    @Test
    public void label_45min_notWholeHour() {
        assertEquals("45M", ZoomFormat.label(45));
    }

    @Test
    public void label_allRealZoomLevels() {
        // Each level in PlaybackControlHandler.ZOOM_MINUTES must produce a non-empty label.
        // Spec 1.1.1: L1=1440, L2={240,120,60}, L3={30,10}.
        String[] expected = {"24H", "4H", "2H", "1H", "30M", "10M"};
        int i = 0;
        for (int z : PlaybackControlHandler.ZOOM_MINUTES) {
            assertEquals(expected[i++], ZoomFormat.label(z));
        }
    }

    // ---- pxPerSecond ----

    @Test
    public void pxPerSecond_fullDay_1080width() {
        // (1080 - 0 - 0) / (1440*60) = 0.0125
        assertEquals(0.0125f,
                ZoomFormat.pxPerSecond(1080, 0, 0, 1440), 1e-6f);
    }

    @Test
    public void pxPerSecond_subtractsMargins() {
        // (1080 - 40 - 40) / (60*60) = 1000/3600 ≈ 0.2778
        assertEquals(1000f / 3600f,
                ZoomFormat.pxPerSecond(1080, 40, 40, 60), 1e-6f);
    }

    @Test
    public void pxPerSecond_30minZoom_1pxPerSec() {
        // 1800px / (30*60) = 1.0
        assertEquals(1.0f,
                ZoomFormat.pxPerSecond(1800, 0, 0, 30), 1e-6f);
    }

    @Test
    public void pxPerSecond_zeroWidth_returnsZero() {
        assertEquals(0f,
                ZoomFormat.pxPerSecond(0, 0, 0, 60), 1e-6f);
    }

    @Test
    public void pxPerSecond_marginsExceedWidth_returnsZero() {
        assertEquals(0f,
                ZoomFormat.pxPerSecond(100, 60, 60, 60), 1e-6f);
    }

    @Test
    public void pxPerSecond_zeroVisibleMinutes_returnsZero() {
        assertEquals(0f,
                ZoomFormat.pxPerSecond(1080, 0, 0, 0), 1e-6f);
    }
}
