package remotedvr.swiftconnection.dvr;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlaybackSpeedGuardTest {

    private static final double EPS = 1e-9;

    @Test
    public void nullObj_returnsLastKnown() {
        assertEquals(2.0, PlaybackSpeedGuard.resolve(null, 2.0), EPS);
    }

    @Test
    public void nullObj_zeroLastKnown_returnsDefault() {
        assertEquals(1.0, PlaybackSpeedGuard.resolve(null, 0.0), EPS);
    }

    @Test
    public void nullObj_nanLastKnown_returnsDefault() {
        assertEquals(1.0, PlaybackSpeedGuard.resolve(null, Double.NaN), EPS);
    }

    @Test
    public void validDouble_passthrough() {
        assertEquals(4.0, PlaybackSpeedGuard.resolve(Double.valueOf(4.0), 1.0), EPS);
    }

    @Test
    public void negativeDouble_passthrough_forRewind() {
        assertEquals(-2.0, PlaybackSpeedGuard.resolve(Double.valueOf(-2.0), 1.0), EPS);
    }

    @Test
    public void integerBoxed_convertedToDouble() {
        assertEquals(8.0, PlaybackSpeedGuard.resolve(Integer.valueOf(8), 1.0), EPS);
    }

    @Test
    public void nanDouble_fallsBackToLastKnown() {
        assertEquals(2.0, PlaybackSpeedGuard.resolve(Double.valueOf(Double.NaN), 2.0), EPS);
    }

    @Test
    public void infiniteDouble_fallsBackToLastKnown() {
        assertEquals(2.0,
                PlaybackSpeedGuard.resolve(Double.valueOf(Double.POSITIVE_INFINITY), 2.0), EPS);
    }

    @Test
    public void nonNumericObj_returnsLastKnown() {
        assertEquals(4.0, PlaybackSpeedGuard.resolve("bogus", 4.0), EPS);
    }
}
