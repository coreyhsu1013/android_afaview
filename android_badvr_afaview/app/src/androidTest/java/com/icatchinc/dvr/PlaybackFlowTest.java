package com.icatchinc.dvr;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import java.io.File;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Phase B: drive the redesigned playback flow on a connected device.
 * Relies on auto-connect (debug) so we just wait, then tap "回放".
 */
@RunWith(AndroidJUnit4.class)
public class PlaybackFlowTest {

    private static final String PKG = "remote.iWatchDVR.AFA";
    private static final long LAUNCH_TIMEOUT_MS = 5_000;
    private static final long CONNECT_WAIT_MS = 25_000;
    private static final long UI_TIMEOUT_MS = 10_000;

    private UiDevice mDevice;

    @Before
    public void launchApp() {
        mDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        mDevice.pressHome();
        Context ctx = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(PKG);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ctx.startActivity(intent);
        mDevice.wait(Until.hasObject(By.pkg(PKG).depth(0)), LAUNCH_TIMEOUT_MS);
        // Allow auto-connect + initial frames
        SystemClock.sleep(CONNECT_WAIT_MS);
    }

    @Test
    public void openPlaybackAndShowCalendar() throws Exception {
        // Step 1: tap "連線" to open ManageDvrActivity → debug auto-pick fires
        UiObject2 connectFn = mDevice.wait(Until.findObject(By.text("連線")), UI_TIMEOUT_MS);
        assertNotNull("'連線' function should exist on main", connectFn);
        connectFn.click();
        // Auto-pick + handshake
        SystemClock.sleep(15_000);

        // Step 2: tap "回放" function (label from playback_title string)
        UiObject2 playback = mDevice.wait(Until.findObject(By.text("回放")), UI_TIMEOUT_MS);
        if (playback == null) {
            mDevice.dumpWindowHierarchy(new File("/sdcard/ui_no_playback.xml"));
        }
        assertNotNull("Playback function button should exist", playback);
        playback.click();

        // After enterPlaybackAtMostRecent + auto-seek, day_label_tv should appear
        UiObject2 dayLabel = mDevice.wait(
                Until.findObject(By.res(PKG, "day_label_tv")), 15_000);
        if (dayLabel == null) {
            android.util.Log.e("PlaybackFlowTest", "=== UI DUMP BEGIN ===");
            for (UiObject2 o : mDevice.findObjects(By.pkg(PKG))) {
                String rid = o.getResourceName();
                CharSequence txt = o.getText();
                if (rid != null || (txt != null && txt.length() > 0)) {
                    android.util.Log.e("PlaybackFlowTest",
                            "id=" + rid + " text=" + txt + " visible=" + o.getVisibleBounds());
                }
            }
            android.util.Log.e("PlaybackFlowTest", "=== UI DUMP END ===");
        }
        assertNotNull("day_label_tv should be visible after entering playback", dayLabel);
        String label = dayLabel.getText();
        assertTrue("day_label should be yyyy/MM/dd, got: " + label,
                label != null && label.matches("\\d{4}/\\d{2}/\\d{2}"));

        // Tap the date label → calendar overlay should appear
        dayLabel.click();
        UiObject2 calMonth = mDevice.wait(
                Until.findObject(By.res(PKG, "cal_month_label_tv")), UI_TIMEOUT_MS);
        assertNotNull("Calendar overlay (cal_month_label_tv) should appear", calMonth);

        // Cancel out of the calendar
        UiObject2 cancel = mDevice.findObject(By.res(PKG, "cal_cancel_btn"));
        if (cancel != null) cancel.click();
    }
}
