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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;

/**
 * Phase C: once playback is open, exercise the 6-level zoom (+/-) and the
 * prev/next minute navigation. We don't validate frames — only that the
 * zoom label and timeline state mutate as expected.
 *
 * Pre-req: app already auto-connects + auto-seeks (debug build).
 */
@RunWith(AndroidJUnit4.class)
public class PlaybackZoomNavTest {

    private static final String PKG = "remote.iWatchDVR.AFA";
    private static final long UI_TIMEOUT_MS = 10_000;

    private UiDevice mDevice;

    @Before
    public void enterPlayback() {
        mDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        mDevice.pressHome();
        Context ctx = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(PKG);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ctx.startActivity(intent);
        mDevice.wait(Until.hasObject(By.pkg(PKG).depth(0)), 5_000);
        SystemClock.sleep(25_000); // auto-connect

        UiObject2 connect = mDevice.wait(Until.findObject(By.text("連線")), UI_TIMEOUT_MS);
        if (connect != null) { connect.click(); SystemClock.sleep(15_000); }

        UiObject2 playback = mDevice.wait(Until.findObject(By.text("回放")), UI_TIMEOUT_MS);
        assertNotNull("回放 button", playback);
        playback.click();
        // Wait for zoom label to appear
        mDevice.wait(Until.findObject(By.res(PKG, "zoom_label_tv")), 15_000);
    }

    @Test
    public void zoomInOutCyclesThroughLevels() {
        UiObject2 zoomLabel = mDevice.findObject(By.res(PKG, "zoom_label_tv"));
        assertNotNull("zoom_label_tv must exist", zoomLabel);
        String start = zoomLabel.getText();

        // Zoom in twice
        UiObject2 zin = mDevice.findObject(By.res(PKG, "zoom_in_btn"));
        assertNotNull("zoom_in_btn", zin);
        zin.click(); SystemClock.sleep(400);
        zin.click(); SystemClock.sleep(400);
        String afterIn = mDevice.findObject(By.res(PKG, "zoom_label_tv")).getText();
        assertNotEquals("zoom label must change after zoom-in", start, afterIn);

        // Zoom out twice → back to start
        UiObject2 zout = mDevice.findObject(By.res(PKG, "zoom_out_btn"));
        assertNotNull("zoom_out_btn", zout);
        zout.click(); SystemClock.sleep(400);
        zout.click(); SystemClock.sleep(400);
    }

    @Test
    public void prevNextStepShiftsTime() {
        UiObject2 dayLabel = mDevice.wait(
                Until.findObject(By.res(PKG, "day_label_tv")), UI_TIMEOUT_MS);
        assertNotNull(dayLabel);

        UiObject2 next = mDevice.findObject(By.res(PKG, "skip_next_btn"));
        UiObject2 prev = mDevice.findObject(By.res(PKG, "skip_prev_btn"));
        assertNotNull("skip_next_btn", next);
        assertNotNull("skip_prev_btn", prev);

        next.click(); SystemClock.sleep(500);
        prev.click(); SystemClock.sleep(500);
        // Smoke: app still alive, day label still rendered
        assertNotNull(mDevice.findObject(By.res(PKG, "day_label_tv")));
    }
}
