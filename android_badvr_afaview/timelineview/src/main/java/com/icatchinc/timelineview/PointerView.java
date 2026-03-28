package com.icatchinc.timelineview;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathEffect;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.View;

public class PointerView extends View {
    private Paint mLinePaint = new Paint();
    private Path mTrianglePath = new Path();
    private Point mAOfTrianglePoint = new Point(0, 0);
    private Point mBOfTrianglePoint = new Point();
    private Point mCOfTrianglePoint = new Point();

    public PointerView(Context context) {
        super(context);
        this.mTrianglePath.setFillType(Path.FillType.EVEN_ODD);
    }

    public PointerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
        this.mTrianglePath.setFillType(Path.FillType.EVEN_ODD);
    }

    private void init(AttributeSet attrs) {
        TypedArray typedArray = getContext().obtainStyledAttributes(attrs, R.styleable.PointerView);
        typedArray.recycle();

        this.initLinePaint();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        // Width and height to determine the final view through a systematic approach to decision-making
        int widthSize = resolveSizeAndState(0, widthMeasureSpec, 0);
        int heightSize = resolveSizeAndState(0, heightMeasureSpec, 0);

        setMeasuredDimension(widthSize, heightSize);

//        initPointerForTimeline();
    }
    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
//        initPointerForTimeline();
    }

    private void initLinePaint() {
        this.mLinePaint.setAlpha(0);
        this.mLinePaint.setAntiAlias(true);
        this.mLinePaint.setColor(Color.RED);
        this.mLinePaint.setStrokeWidth(1);
        this.mLinePaint.setStyle(Paint.Style.FILL);
        this.mLinePaint.setPathEffect(new PathEffect());

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int longOfTriangle = 15;
        int xOfA = (getWidth() - longOfTriangle) / 2;
        this.mAOfTrianglePoint.set(xOfA, 0);
        this.mBOfTrianglePoint.set(xOfA + longOfTriangle, 0);
        this.mCOfTrianglePoint.set(getWidth() / 2, longOfTriangle);

        this.mTrianglePath.reset();
        this.mTrianglePath.lineTo(this.mBOfTrianglePoint.x, this.mBOfTrianglePoint.y);
        this.mTrianglePath.lineTo(this.mCOfTrianglePoint.x, this.mCOfTrianglePoint.y);
        this.mTrianglePath.lineTo(this.mAOfTrianglePoint.x, this.mAOfTrianglePoint.y);
        this.mTrianglePath.close();

        canvas.drawPath(this.mTrianglePath, this.mLinePaint);
        canvas.drawLine( (getWidth() / (float) 2.0) - (float) 0.5, (float) this.mCOfTrianglePoint.y,(getWidth() / (float) 2.0) - (float) 0.5, getHeight(), this.mLinePaint);
    }
}
