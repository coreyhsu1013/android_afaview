package com.icatchinc.dvr.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * 24-hour day timeline bar.
 * Shows colored segments for recording periods and event markers.
 * User taps on the bar to select a time.
 */
public class DayTimelineView extends View {

    private static final int TOTAL_SECONDS = 24 * 3600;
    private static final int COLOR_BACKGROUND = 0xFF2C2C2C;
    private static final int COLOR_RECORDING = 0xFF4CAF50;  // green
    private static final int COLOR_EVENT = 0xFFFF9800;       // orange
    private static final int COLOR_POINTER = 0xFFFFFFFF;     // white
    private static final int COLOR_HOUR_LINE = 0x40FFFFFF;
    private static final int COLOR_HOUR_TEXT = 0xAAFFFFFF;

    private Paint bgPaint, recPaint, eventPaint, pointerPaint, hourLinePaint, hourTextPaint;
    private List<TimeSegment> recordings = new ArrayList<>();
    private List<TimeSegment> events = new ArrayList<>();
    private int selectedSecond = -1;  // -1 means no selection
    private OnTimeSelectedListener listener;

    public interface OnTimeSelectedListener {
        void onTimeSelected(int hour, int minute, int second);
    }

    public static class TimeSegment {
        public int startSecond;  // seconds from midnight (0-86399)
        public int endSecond;

        public TimeSegment(int startSecond, int endSecond) {
            this.startSecond = startSecond;
            this.endSecond = endSecond;
        }
    }

    public DayTimelineView(Context context) {
        super(context);
        init();
    }

    public DayTimelineView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(COLOR_BACKGROUND);

        recPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        recPaint.setColor(COLOR_RECORDING);

        eventPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eventPaint.setColor(COLOR_EVENT);

        pointerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointerPaint.setColor(COLOR_POINTER);
        pointerPaint.setStrokeWidth(3f);

        hourLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hourLinePaint.setColor(COLOR_HOUR_LINE);
        hourLinePaint.setStrokeWidth(1f);

        hourTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hourTextPaint.setColor(COLOR_HOUR_TEXT);
        hourTextPaint.setTextSize(24f);
        hourTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setOnTimeSelectedListener(OnTimeSelectedListener listener) {
        this.listener = listener;
    }

    public void setRecordings(List<TimeSegment> segments) {
        this.recordings = segments != null ? segments : new ArrayList<>();
        invalidate();
    }

    public void setEvents(List<TimeSegment> segments) {
        this.events = segments != null ? segments : new ArrayList<>();
        invalidate();
    }

    public void setSelectedTime(int hour, int minute) {
        this.selectedSecond = hour * 3600 + minute * 60;
        invalidate();
    }

    public void clearSelection() {
        this.selectedSecond = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        int textAreaH = 28;
        int barTop = 0;
        int barBottom = h - textAreaH;
        int barH = barBottom - barTop;

        // Background
        canvas.drawRect(0, barTop, w, barBottom, bgPaint);

        // Recording segments (green)
        for (TimeSegment seg : recordings) {
            float left = (float) seg.startSecond / TOTAL_SECONDS * w;
            float right = (float) seg.endSecond / TOTAL_SECONDS * w;
            canvas.drawRect(left, barTop, right, barBottom, recPaint);
        }

        // Event segments (orange, drawn on top as thin bars at the top)
        for (TimeSegment seg : events) {
            float left = (float) seg.startSecond / TOTAL_SECONDS * w;
            float right = Math.max((float) seg.endSecond / TOTAL_SECONDS * w, left + 4);
            canvas.drawRect(left, barTop, right, barTop + barH / 3, eventPaint);
        }

        // Hour lines and labels
        for (int hour = 0; hour <= 24; hour += 3) {
            float x = (float) hour / 24 * w;
            canvas.drawLine(x, barTop, x, barBottom, hourLinePaint);
            if (hour < 24) {
                String label = String.format("%02d", hour);
                canvas.drawText(label, x + ((float) 3 / 48 * w), h - 6, hourTextPaint);
            }
        }

        // Selection pointer (white vertical line)
        if (selectedSecond >= 0) {
            float x = (float) selectedSecond / TOTAL_SECONDS * w;
            canvas.drawLine(x, barTop, x, barBottom, pointerPaint);
            // Time label above pointer
            int hh = selectedSecond / 3600;
            int mm = (selectedSecond % 3600) / 60;
            String timeStr = String.format("%02d:%02d", hh, mm);
            Paint timePaint = new Paint(hourTextPaint);
            timePaint.setColor(Color.WHITE);
            timePaint.setTextSize(28f);
            float textX = Math.max(40, Math.min(x, w - 40));
            canvas.drawText(timeStr, textX, barTop + 20, timePaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
            float x = event.getX();
            int w = getWidth();
            if (w <= 0) return true;

            float ratio = Math.max(0, Math.min(x / w, 1.0f));
            selectedSecond = (int) (ratio * TOTAL_SECONDS);
            if (selectedSecond >= TOTAL_SECONDS) selectedSecond = TOTAL_SECONDS - 1;
            invalidate();
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            if (selectedSecond >= 0 && listener != null) {
                int hh = selectedSecond / 3600;
                int mm = (selectedSecond % 3600) / 60;
                int ss = selectedSecond % 60;
                listener.onTimeSelected(hh, mm, ss);
            }
        }
        return true;
    }
}
