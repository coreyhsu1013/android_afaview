package com.icatchinc.dvr;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.icatchinc.dvr.EventTypeClassifier.Category;

public class NotificationThrottleTest {

    @Test
    public void firstEvent_passes() {
        NotificationThrottle t = new NotificationThrottle();
        assertFalse(t.shouldDrop(1, 1, Category.HUMAN, 0));
    }

    @Test
    public void human_dropWithin30s() {
        NotificationThrottle t = new NotificationThrottle();
        t.shouldDrop(1, 1, Category.HUMAN, 0);
        assertTrue(t.shouldDrop(1, 1, Category.HUMAN, 15_000));
        assertTrue(t.shouldDrop(1, 1, Category.HUMAN, 29_999));
    }

    @Test
    public void human_passAt30s() {
        NotificationThrottle t = new NotificationThrottle();
        t.shouldDrop(1, 1, Category.HUMAN, 0);
        assertFalse(t.shouldDrop(1, 1, Category.HUMAN, 30_000));
    }

    @Test
    public void motion_dropWithin60s() {
        NotificationThrottle t = new NotificationThrottle();
        t.shouldDrop(1, 1, Category.MOTION, 0);
        assertTrue(t.shouldDrop(1, 1, Category.MOTION, 59_999));
        assertFalse(t.shouldDrop(1, 1, Category.MOTION, 60_000));
    }

    @Test
    public void differentChannels_independent() {
        NotificationThrottle t = new NotificationThrottle();
        assertFalse(t.shouldDrop(1, 1, Category.HUMAN, 0));
        assertFalse(t.shouldDrop(1, 2, Category.HUMAN, 0));
    }

    @Test
    public void differentDevices_independent() {
        NotificationThrottle t = new NotificationThrottle();
        assertFalse(t.shouldDrop(1, 1, Category.HUMAN, 0));
        assertFalse(t.shouldDrop(2, 1, Category.HUMAN, 0));
    }

    @Test
    public void differentCategories_independent() {
        NotificationThrottle t = new NotificationThrottle();
        assertFalse(t.shouldDrop(1, 1, Category.HUMAN, 0));
        assertFalse(t.shouldDrop(1, 1, Category.MOTION, 0));
    }

    @Test
    public void clear_resetsState() {
        NotificationThrottle t = new NotificationThrottle();
        t.shouldDrop(1, 1, Category.HUMAN, 0);
        t.clear();
        assertFalse(t.shouldDrop(1, 1, Category.HUMAN, 1000));
    }
}
