package com.icatchinc.dvr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Calendar;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class NotificationFilterTest {

    private NotificationFilter f;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        ctx.getSharedPreferences(NotificationFilter.PREFS, Context.MODE_PRIVATE)
                .edit().clear().commit();
        f = new NotificationFilter(ctx);
    }

    private static long epochAtHour(int hour) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, 30);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    // ---- isQuietHour pure ----

    @Test public void quiet_normalRange() {
        assertTrue(NotificationFilter.isQuietHour(8, 8, 17));
        assertTrue(NotificationFilter.isQuietHour(16, 8, 17));
        assertFalse(NotificationFilter.isQuietHour(17, 8, 17)); // end exclusive
        assertFalse(NotificationFilter.isQuietHour(7, 8, 17));
    }

    @Test public void quiet_wrapAround() {
        // 22:00 → 07:00 covers 22, 23, 0..6
        assertTrue(NotificationFilter.isQuietHour(22, 22, 7));
        assertTrue(NotificationFilter.isQuietHour(23, 22, 7));
        assertTrue(NotificationFilter.isQuietHour(0, 22, 7));
        assertTrue(NotificationFilter.isQuietHour(6, 22, 7));
        assertFalse(NotificationFilter.isQuietHour(7, 22, 7));
        assertFalse(NotificationFilter.isQuietHour(12, 22, 7));
    }

    @Test public void quiet_emptyWindow() {
        // start == end → never quiet
        assertFalse(NotificationFilter.isQuietHour(0, 5, 5));
        assertFalse(NotificationFilter.isQuietHour(5, 5, 5));
        assertFalse(NotificationFilter.isQuietHour(23, 5, 5));
    }

    // ---- CSV helpers ----

    @Test public void csv_emptyParse() {
        assertTrue(NotificationFilter.parseDeviceCsv("").isEmpty());
        assertTrue(NotificationFilter.parseDeviceCsv(null).isEmpty());
    }

    @Test public void csv_parseAndFormatRoundTrip() {
        java.util.Set<Long> in = new java.util.TreeSet<>();
        in.add(1L); in.add(7L); in.add(42L);
        String csv = NotificationFilter.formatDeviceCsv(in);
        assertEquals(in, NotificationFilter.parseDeviceCsv(csv));
    }

    @Test public void csv_skipsGarbage() {
        java.util.Set<Long> out = NotificationFilter.parseDeviceCsv("1, ,abc,7");
        assertEquals(2, out.size());
        assertTrue(out.contains(1L));
        assertTrue(out.contains(7L));
    }

    // ---- Prefs round-trip ----

    @Test public void globalMute_roundTrip() {
        assertFalse(f.isGlobalMute());
        f.setGlobalMute(true);
        assertTrue(f.isGlobalMute());
    }

    @Test public void quietHours_roundTrip() {
        assertFalse(f.isQuietEnabled());
        // Defaults still readable even when disabled
        assertEquals(22, f.getQuietStartHour());
        assertEquals(7, f.getQuietEndHour());

        f.setQuietHours(true, 23, 6);
        assertTrue(f.isQuietEnabled());
        assertEquals(23, f.getQuietStartHour());
        assertEquals(6, f.getQuietEndHour());
    }

    @Test public void deviceMute_roundTrip() {
        assertFalse(f.isDeviceMuted(1L));
        f.setDeviceMuted(1L, true);
        f.setDeviceMuted(2L, true);
        assertTrue(f.isDeviceMuted(1L));
        assertTrue(f.isDeviceMuted(2L));
        f.setDeviceMuted(1L, false);
        assertFalse(f.isDeviceMuted(1L));
        assertTrue(f.isDeviceMuted(2L));
    }

    @Test public void channelMute_perDevice() {
        f.setChannelMuted(1L, 3, true);
        assertTrue(f.isChannelMuted(1L, 3));
        // Different device
        assertFalse(f.isChannelMuted(2L, 3));
        // Different channel
        assertFalse(f.isChannelMuted(1L, 4));

        f.setChannelMuted(1L, 3, false);
        assertFalse(f.isChannelMuted(1L, 3));
    }

    // ---- shouldSuppress integration ----

    @Test public void shouldSuppress_defaultsToFalse() {
        assertFalse(f.shouldSuppress(null, 1L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_globalMute() {
        f.setGlobalMute(true);
        assertTrue(f.shouldSuppress(null, 1L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_deviceMute() {
        f.setDeviceMuted(1L, true);
        assertTrue(f.shouldSuppress(null, 1L, 1, epochAtHour(12)));
        // Other device unaffected
        assertFalse(f.shouldSuppress(null, 2L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_channelMute() {
        f.setChannelMuted(1L, 3, true);
        assertTrue(f.shouldSuppress(null, 1L, 3, epochAtHour(12)));
        assertFalse(f.shouldSuppress(null, 1L, 4, epochAtHour(12)));
    }

    @Test public void shouldSuppress_channelMute_ignoredWhenChannelMissing() {
        f.setChannelMuted(1L, 0, true);
        // channel <= 0 means "no channel"; should NOT consult per-channel mute
        assertFalse(f.shouldSuppress(null, 1L, -1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_quietHours_inside() {
        f.setQuietHours(true, 22, 7);
        assertTrue(f.shouldSuppress(null, 1L, 1, epochAtHour(23)));
        assertTrue(f.shouldSuppress(null, 1L, 1, epochAtHour(3)));
    }

    @Test public void shouldSuppress_quietHours_outside() {
        f.setQuietHours(true, 22, 7);
        assertFalse(f.shouldSuppress(null, 1L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_quietHours_disabled() {
        f.setQuietHours(false, 22, 7);
        assertFalse(f.shouldSuppress(null, 1L, 1, epochAtHour(23)));
    }

    // ---- category mute ----

    @Test public void shouldSuppress_categoryMute_human() {
        f.setCategoryMuted(EventTypeClassifier.Category.HUMAN, true);
        assertTrue(f.shouldSuppress("Human detected", 1L, 1, epochAtHour(12)));
        assertFalse(f.shouldSuppress("Motion detected", 1L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_categoryMute_motion() {
        f.setCategoryMuted(EventTypeClassifier.Category.MOTION, true);
        assertTrue(f.shouldSuppress("移動偵測", 1L, 1, epochAtHour(12)));
        assertFalse(f.shouldSuppress("Human detected", 1L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_categoryMute_abnormal() {
        f.setCategoryMuted(EventTypeClassifier.Category.ABNORMAL, true);
        assertTrue(f.shouldSuppress("Camera offline", 1L, 1, epochAtHour(12)));
        assertTrue(f.shouldSuppress("異常警報", 1L, 1, epochAtHour(12)));
    }

    @Test public void shouldSuppress_categoryMute_other_default() {
        f.setCategoryMuted(EventTypeClassifier.Category.OTHER, true);
        assertTrue(f.shouldSuppress(null, 1L, 1, epochAtHour(12)));
        assertTrue(f.shouldSuppress("ding", 1L, 1, epochAtHour(12)));
    }
}
