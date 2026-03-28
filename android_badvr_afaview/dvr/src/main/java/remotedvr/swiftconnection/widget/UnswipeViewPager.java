package remotedvr.swiftconnection.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.viewpager.widget.ViewPager;

public class UnswipeViewPager extends ViewPager {
    private boolean isSwipeable = false;

    public UnswipeViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return isSwipeable && super.onTouchEvent(event);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return isSwipeable && super.onInterceptTouchEvent(event);
    }

    public void setSwipeable(boolean value) {
        isSwipeable = value;
    }
}
