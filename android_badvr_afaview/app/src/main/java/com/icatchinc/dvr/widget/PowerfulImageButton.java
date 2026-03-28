package com.icatchinc.dvr.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

public class PowerfulImageButton extends androidx.appcompat.widget.AppCompatImageButton {
    public interface DispatchTouchEvent {
        boolean dispatchTouchEvent(PowerfulImageButton powerfulImageButton, MotionEvent event);
    }

    private DispatchTouchEvent mDispatchTouchEvent;

    public void setDispatchTouchEvent(DispatchTouchEvent mDispatchTouchEvent) {
        this.mDispatchTouchEvent = mDispatchTouchEvent;
    }

    public PowerfulImageButton(Context context) {
        super(context);
    }

    public PowerfulImageButton(Context context, AttributeSet attrs) {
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
