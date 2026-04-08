package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ClipDurationValidatorTest {

    @Test
    public void exactly30min_isValid() {
        assertTrue(ClipDurationValidator.isValid(1800));
    }

    @Test
    public void over30min_isInvalid() {
        assertFalse(ClipDurationValidator.isValid(1801));
        assertFalse(ClipDurationValidator.isValid(3600));
    }

    @Test
    public void zeroAndNegative_areInvalid() {
        assertFalse(ClipDurationValidator.isValid(0));
        assertFalse(ClipDurationValidator.isValid(-1));
    }

    @Test
    public void oneSecond_isValid() {
        assertTrue(ClipDurationValidator.isValid(1));
    }

    @Test
    public void clamp_clipsTo30min() {
        assertEquals(1800, ClipDurationValidator.clamp(9999));
    }

    @Test
    public void clamp_raisesToMin() {
        assertEquals(1, ClipDurationValidator.clamp(0));
        assertEquals(1, ClipDurationValidator.clamp(-10));
    }

    @Test
    public void clamp_passesThroughValid() {
        assertEquals(60, ClipDurationValidator.clamp(60));
        assertEquals(1800, ClipDurationValidator.clamp(1800));
    }
}
