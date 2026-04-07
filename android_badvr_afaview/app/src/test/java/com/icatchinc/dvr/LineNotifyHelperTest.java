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

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LineNotifyHelperTest {

    private LineNotifyHelper helper;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        ctx.getSharedPreferences("line_notify_prefs", Context.MODE_PRIVATE).edit().clear().commit();
        helper = new LineNotifyHelper(ctx);
    }

    @Test
    public void defaults_emptyTokenAndDisabled() {
        assertEquals("", helper.getToken());
        assertFalse(helper.isEnabled());
        assertFalse(helper.hasToken());
    }

    @Test
    public void setToken_roundTrip() {
        helper.setToken("abc123");
        assertEquals("abc123", helper.getToken());
        assertTrue(helper.hasToken());
    }

    @Test
    public void setEnabled_roundTrip() {
        helper.setEnabled(true);
        assertTrue(helper.isEnabled());
        helper.setEnabled(false);
        assertFalse(helper.isEnabled());
    }

    @Test
    public void hasToken_whitespaceOnlyIsEmpty() {
        helper.setToken("   ");
        assertFalse(helper.hasToken());
    }

    @Test
    public void hasToken_emptyStringIsEmpty() {
        helper.setToken("");
        assertFalse(helper.hasToken());
    }

    @Test
    public void persistence_acrossInstances() {
        helper.setToken("tok");
        helper.setEnabled(true);

        LineNotifyHelper other = new LineNotifyHelper(ApplicationProvider.getApplicationContext());
        assertEquals("tok", other.getToken());
        assertTrue(other.isEnabled());
    }

    @Test
    public void sendNotification_noopWhenDisabled() {
        helper.setToken("tok");
        helper.setEnabled(false);
        // Should return false without making a network call
        assertFalse(helper.sendNotification("hi"));
    }

    @Test
    public void sendNotification_noopWhenNoToken() {
        helper.setToken("");
        helper.setEnabled(true);
        assertFalse(helper.sendNotification("hi"));
    }
}
