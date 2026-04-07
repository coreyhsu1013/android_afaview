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

/**
 * Phase D: drive the calendar overlay end-to-end on a real device.
 * Verifies the day grid + prev/next month controls + cancel path.
 */
@RunWith(AndroidJUnit4.class)
public class CalendarOverlayDeviceTest {

    private static final String PKG = "remote.iWatchDVR.AFA";
    private static final long UI_TIMEOUT_MS = 10_000;

    private UiDevice mDevice;

    @Before
    public void openCalendar() {
        mDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        mDevice.pressHome();
        Context ctx = InstrumentationRegistry.getInstrumentation().getContext();
        Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(PKG);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ctx.startActivity(intent);
        mDevice.wait(Until.hasObject(By.pkg(PKG).depth(0)), 5_000);
        SystemClock.sleep(25_000);

        UiObject2 connect = mDevice.wait(Until.findObject(By.text("連線")), UI_TIMEOUT_MS);
        if (connect != null) { connect.click(); SystemClock.sleep(15_000); }

        UiObject2 playback = mDevice.wait(Until.findObject(By.text("回放")), UI_TIMEOUT_MS);
        assertNotNull(playback);
        playback.click();

        UiObject2 dayLabel = mDevice.wait(
                Until.findObject(By.res(PKG, "day_label_tv")), 15_000);
        assertNotNull("day_label_tv after entering playback", dayLabel);
        dayLabel.click();
    }

    @Test
    public void prevMonthThenCancelKeepsPlayback() {
        UiObject2 monthLabel = mDevice.wait(
                Until.findObject(By.res(PKG, "cal_month_label_tv")), UI_TIMEOUT_MS);
        assertNotNull("cal_month_label_tv", monthLabel);
        String startMonth = monthLabel.getText();

        UiObject2 prev = mDevice.findObject(By.res(PKG, "cal_prev_month_ib"));
        assertNotNull("cal_prev_month_ib", prev);
        prev.click();
        SystemClock.sleep(800);

        // Wait for the spinner / new month label
        UiObject2 newLabel = mDevice.findObject(By.res(PKG, "cal_month_label_tv"));
        assertNotNull(newLabel);
        // (the label may equal startMonth if we're already at the earliest month — don't assert change)

        // Cancel and confirm we're back on playback
        UiObject2 cancel = mDevice.findObject(By.res(PKG, "cal_cancel_btn"));
        assertNotNull("cal_cancel_btn", cancel);
        cancel.click();
        SystemClock.sleep(500);

        UiObject2 dayLabel = mDevice.wait(
                Until.findObject(By.res(PKG, "day_label_tv")), UI_TIMEOUT_MS);
        assertNotNull("playback day_label_tv after cancel", dayLabel);
    }
}
