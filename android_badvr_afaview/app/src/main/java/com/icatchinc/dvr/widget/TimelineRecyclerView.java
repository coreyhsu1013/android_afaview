package com.icatchinc.dvr.widget;

import android.content.Context;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.BuildConfig;

import java.util.Calendar;

public class TimelineRecyclerView extends RecyclerView {
    public float mContentWidth;
    private float mOneDistanceOfSecond;
    public int offsetX = 0;
    public int offsetY = 0;
    public boolean isDragging = false;

    public int mCurrentYear = 0;
    public int mCurrentMonth = 0;
    public int mCurrentDay = 0;

    private Handler mHandler;
    private Runnable mExecuteNextPlaytime;

    // Task 2.1: pinch-to-zoom gesture
    private ScaleGestureDetector mScaleDetector;
    private float mAccumScale = 1f;
    private boolean mInScale = false;

    public TimelineRecyclerView(@NonNull Context context) {
        super(context);
        this.init(context);
    }

    public TimelineRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.init(context);
    }

    private void init(@NonNull Context context) {
        this.mContentWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 100, getResources().getDisplayMetrics()) * 24;
        this.mOneDistanceOfSecond = this.mContentWidth / (24 * 60 * 60);
        this.mHandler = new Handler();
        this.mExecuteNextPlaytime = new Runnable() {
            @Override
            public void run() {
                float secondsOfScrolled = (float) TimelineRecyclerView.this.offsetX / TimelineRecyclerView.this.mOneDistanceOfSecond;
                int second = (int) secondsOfScrolled % 60;
                int hour = (int) secondsOfScrolled / 60;
                int minute = hour % 60;
                hour = hour / 60;

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.YEAR, TimelineRecyclerView.this.mCurrentYear);
                cal.set(Calendar.MONTH, TimelineRecyclerView.this.mCurrentMonth - 1);
                cal.set(Calendar.DAY_OF_MONTH, TimelineRecyclerView.this.mCurrentDay);
                cal.set(Calendar.HOUR_OF_DAY, hour);
                cal.set(Calendar.MINUTE, minute);
                cal.set(Calendar.SECOND, second);
                if (getContext() instanceof com.icatchinc.dvr.Activities.MainActivity) {
                    TimelineRecyclerView.this.getRecycledViewPool().clear();
                    MainActivity ma = (MainActivity) getContext();
                    ma.goToTheDateForPlaying(cal);
                    // Bug fix: seek rebuilds the playback stream but
                    // leaves the event color bar blank until the next
                    // day-change — repaint it against the current cache.
                    if (ma.mPlaybackControlHandler != null) {
                        ma.mPlaybackControlHandler.refreshEventColorBar();
                    }
                }
            }
        };

        // Task 2.1: Pinch-to-zoom — translate scale gesture into zoom level steps
        this.mScaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                mInScale = true;
                mAccumScale = 1f;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                mAccumScale *= detector.getScaleFactor();
                if (!(getContext() instanceof MainActivity)) return true;
                MainActivity ma = (MainActivity) getContext();
                if (ma.mPlaybackControlHandler == null) return true;
                if (mAccumScale > 1.4f) {
                    ma.mPlaybackControlHandler.applyPinchZoom(true);
                    mAccumScale = 1f;
                } else if (mAccumScale < 0.7f) {
                    ma.mPlaybackControlHandler.applyPinchZoom(false);
                    mAccumScale = 1f;
                }
                return true;
            }

            @Override
            public void onScaleEnd(ScaleGestureDetector detector) {
                mInScale = false;
                mAccumScale = 1f;
            }
        });
    }

    @Override
    public void onScrolled(int dx, int dy) {
        super.onScrolled(dx, dy);
        this.offsetX += dx;
        this.offsetY += dy;
    }

    @Override
    public void onScrollStateChanged(int state) {
        super.onScrollStateChanged(state);

        switch (state) {
            //開始Scrolling
            case RecyclerView.SCROLL_STATE_DRAGGING:
                break;

            //結束Scrolling
            case RecyclerView.SCROLL_STATE_IDLE:
                break;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        // Task 2.1: forward touches to scale detector first; consume scroll while pinching
        if (mScaleDetector != null) {
            mScaleDetector.onTouchEvent(e);
            if (mInScale) return true;
        }
        switch (BuildConfig.FLAVOR) {
            case "badvr": {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        this.isDragging = true;
                        this.mHandler.removeCallbacks(this.mExecuteNextPlaytime);
                        break;
                    case MotionEvent.ACTION_UP:
                        this.mHandler.postDelayed(this.mExecuteNextPlaytime, 800);
                        break;
                }
                break;
            }
        }
        return super.onTouchEvent(e);
    }

    public void scrollToTheDate(long dateTime) {
        if (this.isDragging) {
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateTime);
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH) + 1;
        int currentDay = cal.get(Calendar.DAY_OF_MONTH);

        if (currentYear != this.mCurrentYear
                || currentMonth != this.mCurrentMonth
                || currentDay != this.mCurrentDay) {
            this.mCurrentYear = currentYear;
            this.mCurrentMonth = currentMonth;
            this.mCurrentDay = currentDay;
            if (getContext() instanceof com.icatchinc.dvr.Activities.MainActivity) {
//                Log.e("scrollToTheDate", String.format("scrollToTheDate dateTime = %d, currentYear = %d, currentMonth = %d, currentDay = %d", dateTime, currentYear, currentMonth, currentDay));
                ((MainActivity) getContext()).setSpanData(this.mOneDistanceOfSecond, getHeight(), this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay, true);
            }
        }

        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int second = cal.get(Calendar.SECOND);

        long theDateTimeInSecond = hour * 60 * 60 + minute * 60 + second;
        float theX = this.mOneDistanceOfSecond * theDateTimeInSecond;
        //scrollBy會從上次Offset位置移動，所以需要先減去當前Offset位置
        this.scrollBy((int) theX - this.offsetX, 0);
    }
}
