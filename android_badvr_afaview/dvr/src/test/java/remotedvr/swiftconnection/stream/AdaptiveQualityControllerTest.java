package remotedvr.swiftconnection.stream;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import remotedvr.swiftconnection.stream.AdaptiveQualityController.Quality;

public class AdaptiveQualityControllerTest {

    @Test
    public void downgrade_afterThreeLowSamples() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.HQ);
        assertEquals(Quality.HQ, c.onSample(400));
        assertEquals(Quality.HQ, c.onSample(400));
        assertEquals(Quality.LQ, c.onSample(400));
    }

    @Test
    public void downgrade_resetsOnGoodSample() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.HQ);
        c.onSample(400);
        c.onSample(400);
        c.onSample(800); // reset
        assertEquals(Quality.HQ, c.onSample(400));
        assertEquals(Quality.HQ, c.onSample(400));
        assertEquals(Quality.LQ, c.onSample(400));
    }

    @Test
    public void upgrade_afterFiveHighSamples() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.LQ);
        assertEquals(Quality.LQ, c.onSample(2000));
        assertEquals(Quality.LQ, c.onSample(2000));
        assertEquals(Quality.LQ, c.onSample(2000));
        assertEquals(Quality.LQ, c.onSample(2000));
        assertEquals(Quality.HQ, c.onSample(2000));
    }

    @Test
    public void upgrade_resetsOnBadSample() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.LQ);
        c.onSample(2000);
        c.onSample(2000);
        c.onSample(2000);
        c.onSample(2000);
        c.onSample(1000); // reset (not > HIGH)
        assertEquals(Quality.LQ, c.onSample(2000));
    }

    @Test
    public void boundary_exactly500_isNotLow() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.HQ);
        c.onSample(500);
        c.onSample(500);
        assertEquals(Quality.HQ, c.onSample(500));
    }

    @Test
    public void boundary_exactly1500_isNotHigh() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.LQ);
        c.onSample(1500);
        c.onSample(1500);
        c.onSample(1500);
        c.onSample(1500);
        assertEquals(Quality.LQ, c.onSample(1500));
    }

    @Test
    public void midRangeSamples_neverFlip() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.HQ);
        for (int i = 0; i < 20; i++) {
            assertEquals(Quality.HQ, c.onSample(900));
        }
    }

    @Test
    public void countersResetOnFlip() {
        AdaptiveQualityController c = new AdaptiveQualityController(Quality.HQ);
        c.onSample(400);
        c.onSample(400);
        c.onSample(400); // flip to LQ
        assertEquals(0, c.lowStreak());
        assertEquals(0, c.highStreak());
    }
}
