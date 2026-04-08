package com.icatchinc.dvr.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import com.icatchinc.dvr.playback.RecordingBandMerger;
import remotedvr.swiftconnection.dvr.EventLogParser;

/**
 * Task 2.3: thin color bar shown beneath the playback timeline. Maps each
 * motion / sensor event to a small mark spanning its minute-of-day position
 * across a fixed 24h horizontal range. Non-invasive — does not touch
 * Timeline2Adapter.
 */
public class EventColorBarView extends View {

    private static final int COLOR_SENSOR = 0xFFF44336;
    private static final int COLOR_MOTION = 0xFFFF9800;
    private static final int COLOR_RECORDING = 0xFF2196F3;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<EventLogParser.EventRecord> mEvents;
    private List<int[]> mRecordingBands = Collections.emptyList();
    private int mYear, mMonth, mDay;

    public EventColorBarView(Context context) {
        super(context);
    }

    public EventColorBarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public EventColorBarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Set the events to display and the current playback day. Pass the full
     * cache; this view filters to the day itself.
     */
    public void setEvents(List<EventLogParser.EventRecord> all, int year, int month, int day) {
        this.mEvents = (all == null) ? null : EventLogParser.forDay(all, year, month, day);
        this.mYear = year;
        this.mMonth = month;
        this.mDay = day;
        invalidate();
    }

    public void clearEvents() {
        this.mEvents = null;
        invalidate();
    }

    /**
     * Spec 1.2.1: blue recording band layer. Pass minute-of-day values
     * (0..1439) for minutes that have recording. Pass null / empty to clear.
     */
    public void setRecordingMinutes(int[] minutes) {
        this.mRecordingBands = RecordingBandMerger.merge(minutes);
        invalidate();
    }

    public void clearRecordingBands() {
        this.mRecordingBands = Collections.emptyList();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Layer 1: blue recording bands (spec 1.2.1)
        if (!mRecordingBands.isEmpty()) {
            mPaint.setColor(COLOR_RECORDING);
            for (int[] band : mRecordingBands) {
                float left = (band[0] / 1440f) * w;
                float right = (band[1] / 1440f) * w;
                if (right - left < 1f) right = left + 1f;
                canvas.drawRect(left, 0, right, h, mPaint);
            }
        }

        if (mEvents == null || mEvents.isEmpty()) return;

        Calendar cal = Calendar.getInstance();
        float minMarkWidth = Math.max(2f, w / 720f); // ≥ 2px, ~2-min slot
        for (EventLogParser.EventRecord r : mEvents) {
            cal.setTimeInMillis(r.timeMs);
            int secOfDay = cal.get(Calendar.HOUR_OF_DAY) * 3600
                    + cal.get(Calendar.MINUTE) * 60
                    + cal.get(Calendar.SECOND);
            float cx = (secOfDay / 86400f) * w;

            int color;
            if (r.color == EventLogParser.COLOR_SENSOR) color = COLOR_SENSOR;
            else if (r.color == EventLogParser.COLOR_MOTION) color = COLOR_MOTION;
            else continue;
            mPaint.setColor(color);

            float left = cx - minMarkWidth / 2f;
            float right = cx + minMarkWidth / 2f;
            if (left < 0) { left = 0; right = minMarkWidth; }
            if (right > w) { right = w; left = w - minMarkWidth; }
            canvas.drawRect(left, 0, right, h, mPaint);
        }
    }
}
