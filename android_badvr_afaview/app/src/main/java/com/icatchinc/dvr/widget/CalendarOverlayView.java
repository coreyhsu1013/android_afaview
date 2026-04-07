package com.icatchinc.dvr.widget;

import java.util.Locale;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.gridlayout.widget.GridLayout;

import com.icatchinc.dvr.R;

import java.util.Calendar;

import remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList;

/**
 * Phase 5: Calendar overlay for picking a playback day.
 *
 * - Shows current month grid (7 cols × 6 rows)
 * - Marks days that have recordings with a dot, via PeerRecordList.getRecordedDaysOfMonth
 * - Caches the recording-day bitmask in SharedPrefs (cross-day expiry)
 * - Tapping a recorded day selects it; tapping a non-recorded day toasts and ignores
 * - Confirm fires the listener with the chosen Calendar
 *
 * Designed to be inflated as an overlay on top of the playback area; the
 * background is semi-transparent so the video remains visible behind.
 */
public class CalendarOverlayView extends FrameLayout {

    public interface OnDateSelectedListener {
        void onDateSelected(Calendar cal);
    }

    private static final String PREFS = CalendarRecordingDayCache.PREFS;

    private final Calendar mViewMonth = Calendar.getInstance();
    private final Calendar mSelectedDay = Calendar.getInstance();
    private boolean mHasSelection = false;
    private int[] mRecordingDays = new int[0];
    private OnDateSelectedListener mListener;
    private long mDvrId = 0;
    private int mRequestGen = 0;
    private final Handler mMain = new Handler(Looper.getMainLooper());

    private TextView mMonthLabel;
    private GridLayout mDayGrid;
    private ProgressBar mLoadingPb;

    public CalendarOverlayView(Context context) { super(context); init(); }
    public CalendarOverlayView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        LayoutInflater.from(getContext()).inflate(R.layout.view_calendar_overlay, this, true);

        mMonthLabel = findViewById(R.id.cal_month_label_tv);
        mDayGrid = findViewById(R.id.cal_day_grid);
        mLoadingPb = findViewById(R.id.cal_loading_pb);

        ImageButton prev = findViewById(R.id.cal_prev_month_ib);
        ImageButton next = findViewById(R.id.cal_next_month_ib);
        Button cancel = findViewById(R.id.cal_cancel_btn);
        Button confirm = findViewById(R.id.cal_confirm_btn);

        prev.setOnClickListener(v -> shiftMonth(-1));
        next.setOnClickListener(v -> shiftMonth(+1));
        cancel.setOnClickListener(v -> hide());
        confirm.setOnClickListener(v -> {
            if (mHasSelection && mListener != null) {
                mListener.onDateSelected((Calendar) mSelectedDay.clone());
            }
            hide();
        });

        // Click outside the card = cancel
        setOnClickListener(v -> hide());
        // Prevent click-through inside the card
        ViewGroup card = (ViewGroup) ((ViewGroup) getChildAt(0));
        if (card != null) card.setOnClickListener(v -> {});

        buildWeekdayHeader();
    }

    private void buildWeekdayHeader() {
        LinearLayout weekRow = findViewById(R.id.cal_weekday_ll);
        if (weekRow == null) return;
        weekRow.removeAllViews();
        String[] labels = {"日", "一", "二", "三", "四", "五", "六"};
        for (String s : labels) {
            TextView tv = new TextView(getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT);
            lp.weight = 1;
            tv.setLayoutParams(lp);
            tv.setGravity(Gravity.CENTER);
            tv.setText(s);
            tv.setTextColor(Color.parseColor("#80CBC4"));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            weekRow.addView(tv);
        }
    }

    public void show(Calendar initialDay, long dvrId, OnDateSelectedListener listener) {
        mDvrId = dvrId;
        mListener = listener;
        mHasSelection = true;
        mSelectedDay.setTimeInMillis(initialDay.getTimeInMillis());
        mViewMonth.setTimeInMillis(initialDay.getTimeInMillis());
        mViewMonth.set(Calendar.DAY_OF_MONTH, 1);
        setVisibility(VISIBLE);
        loadMonth();
    }

    public void hide() {
        setVisibility(GONE);
    }

    private void shiftMonth(int delta) {
        if (com.icatchinc.dvr.playback.CalendarMonthNav.isFutureMonth(
                mViewMonth, Calendar.getInstance(), delta)) {
            return; // no future months
        }
        mViewMonth.add(Calendar.MONTH, delta);
        loadMonth();
    }

    private void loadMonth() {
        int year = mViewMonth.get(Calendar.YEAR);
        int month = mViewMonth.get(Calendar.MONTH) + 1;
        mMonthLabel.setText(String.format(Locale.US, "%04d 年 %02d 月", year, month));

        // try cache
        int[] cached = readCache(year, month);
        if (cached != null) {
            mRecordingDays = cached;
            renderGrid();
            return;
        }

        // empty grid + spinner, then async fetch
        mRecordingDays = new int[0];
        renderGrid();
        mLoadingPb.setVisibility(VISIBLE);
        final int gen = ++mRequestGen;
        new Thread(() -> {
            try {
                PeerRecordList rl = new PeerRecordList();
                // 必須先註冊到 peer，否則 native list 為 null
                remotedvr.swiftconnection.dvr.DVRApplication app =
                        (remotedvr.swiftconnection.dvr.DVRApplication) ((android.app.Activity) getContext()).getApplication();
                if (app.getPeer() != null) {
                    app.getPeer().createRecordList(rl);
                }
                int[] days = rl.getRecordedDaysOfMonth(year, month);
                if (days == null) days = new int[0];
                final int[] result = days;
                writeCache(year, month, result);
                mMain.post(() -> {
                    if (gen != mRequestGen) return; // stale
                    mLoadingPb.setVisibility(GONE);
                    mRecordingDays = result;
                    renderGrid();
                });
            } catch (Throwable t) {
                android.util.Log.e("CalendarOverlay",
                        "getRecordedDaysOfMonth failed for " + year + "/" + month, t);
                mMain.post(() -> {
                    if (gen != mRequestGen) return;
                    mLoadingPb.setVisibility(GONE);
                    Toast.makeText(getContext(), R.string.msg_calendar_query_failed, Toast.LENGTH_SHORT).show();
                });
            }
        }, "calendar-load").start();
    }

    private void renderGrid() {
        mDayGrid.removeAllViews();
        Calendar firstOfMonth = (Calendar) mViewMonth.clone();
        firstOfMonth.set(Calendar.DAY_OF_MONTH, 1);
        int firstWeekday = firstOfMonth.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun
        int daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar today = Calendar.getInstance();
        int year = mViewMonth.get(Calendar.YEAR);
        int month = mViewMonth.get(Calendar.MONTH) + 1;

        int totalCells = 42;
        for (int i = 0; i < totalCells; i++) {
            int dayNum = i - firstWeekday + 1;
            View cell = buildDayCell(year, month, dayNum, daysInMonth, today);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = dpToPx(40);
            lp.columnSpec = GridLayout.spec(i % 7, 1, 1f);
            lp.rowSpec = GridLayout.spec(i / 7);
            mDayGrid.addView(cell, lp);
        }
    }

    private View buildDayCell(int year, int month, int dayNum, int daysInMonth, Calendar today) {
        FrameLayout box = new FrameLayout(getContext());
        if (dayNum < 1 || dayNum > daysInMonth) {
            return box;
        }

        boolean hasRec = false;
        for (int d : mRecordingDays) if (d == dayNum) { hasRec = true; break; }
        final boolean hasRecording = hasRec;

        boolean isFuture = com.icatchinc.dvr.playback.CalendarMonthNav.isFutureDay(
                year, month, dayNum, today);

        boolean isSelected = mHasSelection
                && mSelectedDay.get(Calendar.YEAR) == year
                && mSelectedDay.get(Calendar.MONTH) + 1 == month
                && mSelectedDay.get(Calendar.DAY_OF_MONTH) == dayNum;

        TextView tv = new TextView(getContext());
        tv.setText(String.valueOf(dayNum));
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTextColor(isFuture ? Color.parseColor("#55FFFFFF") : Color.WHITE);
        if (isSelected) tv.setBackgroundColor(Color.parseColor("#80CBC4"));
        FrameLayout.LayoutParams tvlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        box.addView(tv, tvlp);

        if (hasRecording) {
            View dot = new View(getContext());
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(dpToPx(5), dpToPx(5));
            dlp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            dlp.bottomMargin = dpToPx(3);
            dot.setLayoutParams(dlp);
            dot.setBackgroundColor(Color.parseColor("#FFAB40"));
            box.addView(dot);
        }

        if (!isFuture) {
            box.setClickable(true);
            box.setBackgroundResource(android.R.drawable.list_selector_background);
            box.setOnClickListener(v -> {
                if (!hasRecording) {
                    Toast.makeText(getContext(), R.string.msg_no_recording_today, Toast.LENGTH_SHORT).show();
                    return;
                }
                mSelectedDay.set(year, month - 1, dayNum, 0, 0, 0);
                mHasSelection = true;
                renderGrid();
            });
        }
        return box;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    // ---- Cache ----

    private SharedPreferences prefs() {
        return getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private int[] readCache(int year, int month) {
        return CalendarRecordingDayCache.read(prefs(), mDvrId, year, month, System.currentTimeMillis());
    }

    private void writeCache(int year, int month, int[] days) {
        CalendarRecordingDayCache.write(prefs(), mDvrId, year, month, days, System.currentTimeMillis());
    }
}
