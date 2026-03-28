package com.icatchinc.timelineview;

import android.content.Context;
import android.content.res.Resources;
import android.util.Size;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

class Utils {

    public static int dpToPx(float dp, Context context) {
        return dpToPx(dp, context.getResources());
    }

    private static int dpToPx(float dp, Resources resources) {
        float px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.getDisplayMetrics());
        return (int) px;
    }

    public static Size getSizeOfText(Context context, String text, int textSize, int textUnit) {
        TextView textView = new TextView(context);
        textView.setText(text);
        textView.setTextSize(textUnit, textSize);
        int widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int heightMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        textView.measure(widthMeasureSpec, heightMeasureSpec);
        return new Size(textView.getMeasuredWidth(), textView.getMeasuredHeight());
    }
}
