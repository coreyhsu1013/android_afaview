package com.icatchinc.dvr.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

public class PowerfulImageView extends androidx.appcompat.widget.AppCompatImageView {
    public interface DispatchTouchEvent {
        boolean dispatchTouchEvent(PowerfulImageView powerfulImageView, MotionEvent event);
    }

    private DispatchTouchEvent mDispatchTouchEvent;

    public void setDispatchTouchEvent(DispatchTouchEvent mDispatchTouchEvent) {
        this.mDispatchTouchEvent = mDispatchTouchEvent;
    }

    public PowerfulImageView(Context context) {
        super(context);
    }

    public PowerfulImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }


    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (mDispatchTouchEvent != null) {
            return mDispatchTouchEvent.dispatchTouchEvent(this, event);
        }
        return super.dispatchTouchEvent(event);
    }
}

