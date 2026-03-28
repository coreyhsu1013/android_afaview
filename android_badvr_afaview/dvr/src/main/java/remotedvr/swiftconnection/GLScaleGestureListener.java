package remotedvr.swiftconnection;

import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import android.view.ScaleGestureDetector;
import android.view.ScaleGestureDetector.SimpleOnScaleGestureListener;

import java.sql.Timestamp;

import remotedvr.swiftconnection.Native.DisplayActivity;
import remotedvr.swiftconnection.Type.Size;


public class GLScaleGestureListener extends SimpleOnScaleGestureListener{
    public static final String TAG = GLScaleGestureListener.class.getName();

    DisplayActivity mContext;

    private ZoomState mState;
    private PointF    mCenter = new PointF();
    
    private boolean mZooming;
    //Andi139+ live zoomable
    Timestamp m_CurrentTimestamp = new Timestamp(0);

    public GLScaleGestureListener(DisplayActivity context) {

        mContext = context;
        //Andi139+ live zoomable
        mZooming = false;
    }
    
    public GLScaleGestureListener(DisplayActivity context, ZoomState state) {

        mContext = context;
        mState   = state;
        //Andi139+ live zoomable
        mZooming = false;
        
    }

    
    @Override
    public boolean onScale(ScaleGestureDetector detector) {

        //Log.i(TAG, "onScale");
        //Log.i(TAG, "span=" + (detector.getCurrentSpan() - detector.getPreviousSpan()));

        float span = detector.getCurrentSpan() - detector.getPreviousSpan();
        
        if (span == 0.0f)
            return true;

        float scaleFactor = (float) Math.sqrt(detector.getScaleFactor());
        //Log.i(TAG, "scale factor=" + scaleFactor);
        RectF zoomView = mState.getZoomView();
        Size zoomDemension = mState.getZoomDemision();
  
        float xx = Math.abs(1 - scaleFactor);
        float ratio = span > 0 ? 1 - xx : 1 + xx;
        
        float w = zoomView.width() * ratio;
        float h = w * zoomDemension.getHeight() / zoomDemension.getWidth();
        
        if (w > zoomDemension.getWidth())
            w = zoomDemension.getWidth();
        if (h > zoomDemension.getHeight())
            h = zoomDemension.getHeight();
        
        if (!mZooming)
        {
        	Log.d(TAG, "scale start2");
            mCenter.x = zoomView.left + detector.getFocusX() * zoomView.width() / zoomDemension.getWidth();
            mCenter.y = zoomView.top + detector.getFocusY() * zoomView.height() / zoomDemension.getHeight();
            mZooming = true;
        }

        float dx = mCenter.x * w / zoomDemension.getWidth();
        float dy = mCenter.y * h / zoomDemension.getHeight();
        int x = (int) (mCenter.x - dx);
        int y = (int) (mCenter.y - dy);
        
        float pdx = detector.getFocusX() * w / zoomDemension.getWidth();
        float pdy = detector.getFocusY() * h / zoomDemension.getHeight();

        //Andi014 - Remove unnecessary code
        /*
        float pointX = x + pdx;
        float pointY = y + pdy;*/
        
        x -= (int) (pdx - dx);
        y -= (int) (pdy - dy);
        
        //Log.i(TAG, "x=" + x + ", y=" + y + ", w=" + w + ", h=" + h + ", zoomDemension.w=" + zoomDemension.width 
        //        + ", zoomDemension.h=" + zoomDemension.height);
        //Log.i(TAG, "center.x=" + mCenter.x + ", center.y=" + mCenter.y + ", dx=" + dx + ", dy=" + dy
        //        + ", rx1=" + (dx * zoomDemension.width) + ", rx2=" + (mCenter.x* w)
        //        + ", ry1=" + (dy * zoomDemension.height) + ", ry2=" + (mCenter.y * h));

        
        mState.setZoomView(x, y, w, h);
        
        //((ZoomActivity) mContext).updateRect(new float[] {x, y, w, h, (int)(x + dx), (int)(y + dy), (int)pointX, (int)pointY});
        
        return true;
    }
    
    @Override
    public boolean onScaleBegin(ScaleGestureDetector detector) {
    	//Andi139- live zoomable
        //mZooming = false;
    	Log.d(TAG, "scale start1");
        return true;
    }

    @Override
    public void onScaleEnd(ScaleGestureDetector detector) {
        //Andi139+ live zoomable
    	Log.d(TAG, "scale end");
        mZooming = false;
        //Andi139+ live zoomable
        m_CurrentTimestamp = new Timestamp(System.currentTimeMillis());
    }
    
    public void setZoomState(ZoomState state) {
        
        mState = state;
    }

    /*Andi139+ S live zoomable*/
    public boolean getZooming(){
    	return mZooming;
    }
    public boolean canChChannel(){
        Timestamp CurrentTimestamp = new Timestamp(System.currentTimeMillis());
        //can change channel after finish zoom ~800ms
        boolean bRes = (CurrentTimestamp.getTime() - m_CurrentTimestamp.getTime()) > 800;
        m_CurrentTimestamp = CurrentTimestamp;
        return bRes;
    }
    /*Andi139+ S live zoomable*/
}
