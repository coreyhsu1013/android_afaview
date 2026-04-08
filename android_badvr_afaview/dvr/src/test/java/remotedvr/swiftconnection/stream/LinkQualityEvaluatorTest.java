package remotedvr.swiftconnection.stream;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import remotedvr.swiftconnection.stream.LinkQualityEvaluator.Quality;

public class LinkQualityEvaluatorTest {

    @Test
    public void healthyLink_isGood() {
        assertEquals(Quality.GOOD, LinkQualityEvaluator.evaluate(0.05, 500));
    }

    @Test
    public void exactly10PercentDrop_isGood() {
        assertEquals(Quality.GOOD, LinkQualityEvaluator.evaluate(0.10, 500));
    }

    @Test
    public void slightlyOver10PercentDrop_isUnstable() {
        assertEquals(Quality.UNSTABLE, LinkQualityEvaluator.evaluate(0.101, 500));
    }

    @Test
    public void exactly2sLatency_isGood() {
        assertEquals(Quality.GOOD, LinkQualityEvaluator.evaluate(0.0, 2000));
    }

    @Test
    public void over2sLatency_isUnstable() {
        assertEquals(Quality.UNSTABLE, LinkQualityEvaluator.evaluate(0.0, 2001));
    }

    @Test
    public void bothBad_isUnstable() {
        assertEquals(Quality.UNSTABLE, LinkQualityEvaluator.evaluate(0.5, 5000));
    }

    @Test
    public void zeroes_areGood() {
        assertEquals(Quality.GOOD, LinkQualityEvaluator.evaluate(0.0, 0));
    }
}
