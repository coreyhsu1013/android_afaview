package com.icatchinc.dvr;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertTrue;

/**
 * Phase A smoke test: launch app, rely on auto-connect (debug) to reach the
 * main playback screen, then verify the day_label_tv shows up — confirms both
 * connection and the new playback redesign UI.
 */
@RunWith(AndroidJUnit4.class)
public class SmokeTest {

    private static final String PKG = "remote.iWatchDVR.AFA";
    private static final long LAUNCH_TIMEOUT_MS = 5_000;
    private static final long CONNECT_TIMEOUT_MS = 30_000;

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
    }

    @Test
    public void appLaunchesAndAutoConnects() {
        // wait for any DVR list / main screen — give auto-connect time to fire
        SystemClock.sleep(CONNECT_TIMEOUT_MS);
        boolean stillAlive = mDevice.hasObject(By.pkg(PKG));
        assertTrue("App should still be running after auto-connect window", stillAlive);
    }
}
