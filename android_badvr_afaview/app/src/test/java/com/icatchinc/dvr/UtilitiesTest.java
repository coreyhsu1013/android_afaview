package com.icatchinc.dvr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.Bundle;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.HashMap;

import remotedvr.swiftconnection.dvr.DVRHosts;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class UtilitiesTest {

    private Context ctx;

    @Before
    public void setUp() {
        ctx = ApplicationProvider.getApplicationContext();
        // Reset per-package prefs used by Utilities
        ctx.getSharedPreferences(ctx.getPackageName(), Context.MODE_PRIVATE).edit().clear().commit();
    }

    // ---- getStringFormatStorageSize (pure math) ----

    @Test
    public void storageSize_bytes() {
        assertEquals("0 bytes", Utilities.getStringFormatStorageSize(0));
        assertEquals("512 bytes", Utilities.getStringFormatStorageSize(512));
        assertEquals("1023 bytes", Utilities.getStringFormatStorageSize(1023));
    }

    @Test
    public void storageSize_kilobytes() {
        assertTrue(Utilities.getStringFormatStorageSize(1024).endsWith("KB"));
        assertTrue(Utilities.getStringFormatStorageSize(500L * 1024).endsWith("KB"));
    }

    @Test
    public void storageSize_megabytes() {
        assertTrue(Utilities.getStringFormatStorageSize(1024L * 1024).endsWith("MB"));
        assertTrue(Utilities.getStringFormatStorageSize(500L * 1024 * 1024).endsWith("MB"));
    }

    @Test
    public void storageSize_gigabytes() {
        assertTrue(Utilities.getStringFormatStorageSize(1024L * 1024 * 1024).endsWith("GB"));
        assertTrue(Utilities.getStringFormatStorageSize(500L * 1024 * 1024 * 1024).endsWith("GB"));
    }

    @Test
    public void storageSize_overflow_returnsDashes() {
        // Values above 1024 GB fall through to "--"
        long huge = 2L * 1024 * 1024 * 1024 * 1024; // 2 TB
        assertEquals("--", Utilities.getStringFormatStorageSize(huge));
    }

    // ---- getChannelBits ----
    // Contract: map key 0 is the "select all" sentinel set by ChannelsHandler,
    // keys 1..N are real channels. Loop `i < size - 1` correctly skips the
    // sentinel. Channel k (1-based) maps to bit (k-1).

    @Test
    public void channelBits_oneChannel_selected() {
        HashMap<Integer, Boolean> map = new HashMap<>();
        map.put(0, true); // sentinel
        map.put(1, true);
        assertEquals(0b0001, Utilities.getChannelBits(map));
    }

    @Test
    public void channelBits_oneChannel_deselected() {
        HashMap<Integer, Boolean> map = new HashMap<>();
        map.put(0, false);
        map.put(1, false);
        assertEquals(0, Utilities.getChannelBits(map));
    }

    @Test
    public void channelBits_fourChannels_allSelected() {
        HashMap<Integer, Boolean> map = new HashMap<>();
        map.put(0, true);
        map.put(1, true);
        map.put(2, true);
        map.put(3, true);
        map.put(4, true);
        assertEquals(0b1111, Utilities.getChannelBits(map));
    }

    @Test
    public void channelBits_fourChannels_mixed() {
        HashMap<Integer, Boolean> map = new HashMap<>();
        map.put(0, false);
        map.put(1, true);   // bit0
        map.put(2, false);
        map.put(3, true);   // bit2
        map.put(4, false);
        assertEquals(0b0101, Utilities.getChannelBits(map));
    }

    @Test
    public void channelBits_eightChannels_highBits() {
        HashMap<Integer, Boolean> map = new HashMap<>();
        map.put(0, false);
        for (int i = 1; i <= 8; i++) map.put(i, false);
        map.put(8, true); // bit 7
        assertEquals(0b10000000, Utilities.getChannelBits(map));
    }

    // ---- Default connection info (SharedPreferences round-trip) ----

    @Test
    public void defaultConnection_unsaved_returnsNull() {
        assertNull(Utilities.getDefaultConnectionInfo(ctx));
    }

    @Test
    public void defaultConnection_saveAndLoad_roundTrip() {
        Bundle b = new Bundle();
        b.putString(DVRHosts.DVR._ID, "7");
        b.putString(DVRHosts.DVR.NAME, "home");
        b.putString(DVRHosts.DVR.HOST, "192.168.1.2");
        b.putString(DVRHosts.DVR.PORT, "8080");
        b.putString(DVRHosts.DVR.USER, "admin");
        b.putString(DVRHosts.DVR.PASSWORD, "pass");
        Utilities.saveDefaultConnectionInfo(ctx, b);

        Bundle loaded = Utilities.getDefaultConnectionInfo(ctx);
        assertNotNull(loaded);
        assertEquals("7", loaded.getString(DVRHosts.DVR._ID));
        assertEquals("home", loaded.getString(DVRHosts.DVR.NAME));
        assertEquals("192.168.1.2", loaded.getString(DVRHosts.DVR.HOST));
        assertEquals("8080", loaded.getString(DVRHosts.DVR.PORT));
        assertEquals("admin", loaded.getString(DVRHosts.DVR.USER));
        assertEquals("pass", loaded.getString(DVRHosts.DVR.PASSWORD));
    }

    @Test
    public void defaultConnection_missingAnyField_getReturnsNull() {
        Bundle b = new Bundle();
        b.putString(DVRHosts.DVR._ID, "1");
        b.putString(DVRHosts.DVR.NAME, "x");
        b.putString(DVRHosts.DVR.HOST, "h");
        b.putString(DVRHosts.DVR.PORT, "80");
        b.putString(DVRHosts.DVR.USER, "u");
        b.putString(DVRHosts.DVR.PASSWORD, ""); // empty — should invalidate
        Utilities.saveDefaultConnectionInfo(ctx, b);

        assertNull(Utilities.getDefaultConnectionInfo(ctx));
    }

    @Test
    public void defaultConnection_deleteRemoves() {
        Bundle b = new Bundle();
        b.putString(DVRHosts.DVR._ID, "1");
        b.putString(DVRHosts.DVR.NAME, "x");
        b.putString(DVRHosts.DVR.HOST, "h");
        b.putString(DVRHosts.DVR.PORT, "80");
        b.putString(DVRHosts.DVR.USER, "u");
        b.putString(DVRHosts.DVR.PASSWORD, "p");
        Utilities.saveDefaultConnectionInfo(ctx, b);
        assertNotNull(Utilities.getDefaultConnectionInfo(ctx));

        Utilities.deleteDefaultConnectionInfo(ctx);
        assertNull(Utilities.getDefaultConnectionInfo(ctx));
    }

    // ---- Simple prefs helpers ----

    @Test
    public void lastAdUpdateDate_defaultEmpty() {
        assertEquals("", Utilities.getLastAdUpdateDate(ctx));
    }

    @Test
    public void lastAdUpdateDate_roundTrip() {
        Utilities.saveLastAdUpdateDate(ctx, "2026-04-07");
        assertEquals("2026-04-07", Utilities.getLastAdUpdateDate(ctx));
    }

    @Test
    public void executingMode_defaultZero() {
        assertEquals(0, Utilities.getExecutingMode(ctx));
    }

    @Test
    public void executingMode_roundTrip() {
        Utilities.updateExecutingMode(ctx, 3);
        assertEquals(3, Utilities.getExecutingMode(ctx));
    }

    @Test
    public void promptTextSwitch_defaultFalse() {
        assertFalse(Utilities.getPromptTextSwitch(ctx));
    }

    @Test
    public void promptTextSwitch_roundTrip() {
        Utilities.setPromptTextSwitch(ctx, true);
        assertTrue(Utilities.getPromptTextSwitch(ctx));
        Utilities.setPromptTextSwitch(ctx, false);
        assertFalse(Utilities.getPromptTextSwitch(ctx));
    }

    @Test
    public void showingPTZPrompt_defaultTrue() {
        // default value is true
        assertTrue(Utilities.getShowingPTZPrompt(ctx));
    }

    @Test
    public void showingPTZPrompt_roundTrip() {
        Utilities.setShowingPTZPrompt(ctx, false);
        assertFalse(Utilities.getShowingPTZPrompt(ctx));
    }
}
