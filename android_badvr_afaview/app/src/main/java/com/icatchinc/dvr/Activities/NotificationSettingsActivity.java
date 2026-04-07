package com.icatchinc.dvr.Activities;

import java.util.Locale;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.appcompat.widget.SwitchCompat;

import com.icatchinc.dvr.EventTypeClassifier;
import com.icatchinc.dvr.NotificationFilter;
import com.icatchinc.dvr.R;

import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;

/**
 * Phase 2: client-side notification filter settings.
 * Edits {@link NotificationFilter} prefs. Auto-saves on change.
 */
public class NotificationSettingsActivity extends BaseActivity {

    private NotificationFilter mFilter;
    private SwitchCompat mGlobalMuteSw;
    private SwitchCompat mQuietEnabledSw;
    private TextView mQuietStartTv;
    private TextView mQuietEndTv;
    private LinearLayout mQuietRangeLl;
    private LinearLayout mPerDeviceLl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_settings);
        mFilter = new NotificationFilter(this);

        findViewById(R.id.back_iv).setOnClickListener(v -> finish());

        mGlobalMuteSw = findViewById(R.id.global_mute_sw);
        mQuietEnabledSw = findViewById(R.id.quiet_enabled_sw);
        mQuietStartTv = findViewById(R.id.quiet_start_tv);
        mQuietEndTv = findViewById(R.id.quiet_end_tv);
        mQuietRangeLl = findViewById(R.id.quiet_range_ll);
        mPerDeviceLl = findViewById(R.id.per_device_ll);

        mGlobalMuteSw.setChecked(mFilter.isGlobalMute());
        mGlobalMuteSw.setOnCheckedChangeListener((b, checked) -> mFilter.setGlobalMute(checked));

        mQuietEnabledSw.setChecked(mFilter.isQuietEnabled());
        mQuietEnabledSw.setOnCheckedChangeListener((b, checked) -> {
            mFilter.setQuietHours(checked, mFilter.getQuietStartHour(), mFilter.getQuietEndHour());
            updateQuietRangeVisibility();
        });

        mQuietStartTv.setText(formatHour(mFilter.getQuietStartHour()));
        mQuietEndTv.setText(formatHour(mFilter.getQuietEndHour()));
        mQuietStartTv.setOnClickListener(v -> pickHour(true));
        mQuietEndTv.setOnClickListener(v -> pickHour(false));

        updateQuietRangeVisibility();
        bindCategorySwitch(R.id.cat_human_sw, EventTypeClassifier.Category.HUMAN);
        bindCategorySwitch(R.id.cat_motion_sw, EventTypeClassifier.Category.MOTION);
        bindCategorySwitch(R.id.cat_abnormal_sw, EventTypeClassifier.Category.ABNORMAL);
        bindCategorySwitch(R.id.cat_other_sw, EventTypeClassifier.Category.OTHER);
        buildDeviceList();
    }

    private void bindCategorySwitch(int id, EventTypeClassifier.Category cat) {
        SwitchCompat sw = findViewById(id);
        sw.setChecked(mFilter.isCategoryMuted(cat));
        sw.setOnCheckedChangeListener((b, checked) -> mFilter.setCategoryMuted(cat, checked));
    }

    private void updateQuietRangeVisibility() {
        mQuietRangeLl.setVisibility(mQuietEnabledSw.isChecked() ? View.VISIBLE : View.GONE);
    }

    private static String formatHour(int hour) {
        return String.format(Locale.US, "%02d:00", hour);
    }

    private void pickHour(boolean isStart) {
        NumberPicker picker = new NumberPicker(this);
        picker.setMinValue(0);
        picker.setMaxValue(23);
        picker.setValue(isStart ? mFilter.getQuietStartHour() : mFilter.getQuietEndHour());
        new AlertDialog.Builder(this)
                .setTitle(isStart ? R.string.notif_quiet_start : R.string.notif_quiet_end)
                .setView(picker)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    int v = picker.getValue();
                    int s = isStart ? v : mFilter.getQuietStartHour();
                    int e = isStart ? mFilter.getQuietEndHour() : v;
                    mFilter.setQuietHours(mFilter.isQuietEnabled(), s, e);
                    mQuietStartTv.setText(formatHour(s));
                    mQuietEndTv.setText(formatHour(e));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void buildDeviceList() {
        mPerDeviceLl.removeAllViews();
        DVRApplication app = (DVRApplication) getApplication();
        Cursor c = getContentResolver().query(app.getURI(), null, null, null,
                DVRHosts.DVR.INSIDE_ID + " ASC");
        if (c == null) return;
        try {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(DVRHosts.DVR._ID));
                String name = c.getString(c.getColumnIndex(DVRHosts.DVR.NAME));
                mPerDeviceLl.addView(buildDeviceRow(id, name));
            }
        } finally {
            c.close();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Email-pipeline: snapshot the current settings to RTDB so the VPS
        // parser can honor the same mute / quiet-hours rules server-side.
        try {
            java.util.Map<String, Object> prefs = new java.util.HashMap<>();
            boolean muted = mFilter.isGlobalMute();
            prefs.put("muted", muted);
            prefs.put("enabled", !muted);
            prefs.put("human_enabled", !mFilter.isCategoryMuted(EventTypeClassifier.Category.HUMAN));
            prefs.put("motion_enabled", !mFilter.isCategoryMuted(EventTypeClassifier.Category.MOTION));
            prefs.put("sensor_enabled", !mFilter.isCategoryMuted(EventTypeClassifier.Category.ABNORMAL));
            prefs.put("other_enabled", !mFilter.isCategoryMuted(EventTypeClassifier.Category.OTHER));

            java.util.Map<String, Object> tw = new java.util.HashMap<>();
            tw.put("all_day", !mFilter.isQuietEnabled());
            tw.put("start", String.format(Locale.US, "%02d:00", mFilter.getQuietStartHour()));
            tw.put("end", String.format(Locale.US, "%02d:00", mFilter.getQuietEndHour()));
            prefs.put("time_window", tw);
            prefs.put("updatedAt", System.currentTimeMillis());

            com.icatchinc.dvr.sync.DeviceSyncService.uploadNotificationPrefs(prefs);
        } catch (Throwable t) {
            android.util.Log.e("NotifSettings", "[prefs upload] " + t);
        }
    }

    private View buildDeviceRow(long dvrId, String name) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padV = (int) (12 * getResources().getDisplayMetrics().density);
        row.setPadding(0, padV, 0, padV);

        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tv.setLayoutParams(lp);
        tv.setText(name == null ? ("#" + dvrId) : name);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(15);
        row.addView(tv);

        SwitchCompat sw = new SwitchCompat(this);
        sw.setChecked(mFilter.isDeviceMuted(dvrId));
        sw.setOnCheckedChangeListener((b, checked) -> mFilter.setDeviceMuted(dvrId, checked));
        row.addView(sw);
        return row;
    }
}
