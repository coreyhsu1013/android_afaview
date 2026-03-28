package com.icatchinc.dvr.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.RelativeLayout;

public class InterceptGroup extends RelativeLayout {
    public boolean isEnableIntercepted = true;

    public InterceptGroup(Context context) {
        super(context);
    }

    public InterceptGroup(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setEnableIntercepted(boolean enableIntercepted) {
        this.isEnableIntercepted = enableIntercepted;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return false;
    }
}

