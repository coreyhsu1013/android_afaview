package remotedvr.swiftconnection;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Message;
import android.util.Log;
import android.view.GestureDetector.SimpleOnGestureListener;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Toast;

import com.icatchinc.dvr.library.R;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class GLTouchGestureListener extends SimpleOnGestureListener implements OnTouchListener {

    public static final String TAG = "__GLGestureListener__";
    protected boolean mPTZMoving = false;
    
    protected RemoteDVRActivity mContext;
    protected GLPanel mGLView;

    /*Andi030+ S double tab+fling logic*/
    public int m_nPrevDivide = 4;
    public int m_nNowDivide = 4;
    public int m_nPrevVisualID = 0;
    public int m_nNowVisualID = 0;
    /*Andi030+ E double tab+fling logic*/
    
    private ZoomState mState;
    public boolean mSrolling = false;
    
    //Andi139+ live zoomable
    private int m_nWidth = 450;

    public boolean isStoppingClicking = false;
    
    public enum ControlMode {
        NONE,
        ZOOM,
        PTZ,
    }
    
    protected ControlMode mMode = ControlMode.NONE;
    
    public GLTouchGestureListener(RemoteDVRActivity context, GLPanel glview) {
//        if (context instanceof PTZActivity)
//            mMode = ControlMode.PTZ;
//        else if (context instanceof ZoomActivity)
//            mMode = ControlMode.ZOOM;
        mContext = context;
        mGLView = glview;
    }

    public GLTouchGestureListener(RemoteDVRActivity context, ZoomState state) {
//        if (context instanceof PTZActivity)
//            mMode = ControlMode.PTZ;
//        else if (context instanceof ZoomActivity)
//            mMode = ControlMode.ZOOM;
        mContext = context;
        mState = state;
    }
    
    @Override
    public boolean onDown(MotionEvent e) {
        
        /**
         * must return true for detect onFling and onScroll
         */
        return true; 
    }

    @Override
    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
//        Log.d(TAG, "[onFling] e1: " + e1.getX() + ", " + e1.getY()
//                + ",  e2: " + e2.getX() + ", " + e2.getY()
//                + ", velocityX: " + velocityX + ", velocityY: " + velocityY);
        DVRApplication app = (DVRApplication) mContext.getApplication();
        if (app == null || !app.m_bConnected) {
            return true;
        }

        if (RemoteDVRActivity.isShowingPtz) {
            return true;
        }

        if (isStoppingClicking) {
            return true;
        }

    	if (mMode == ControlMode.NONE && Math.abs( (e1.getX()-e2.getX())) > (m_nWidth/4)){
            this.mContext.sendBroadcast(new Intent(Meta.START_DECODE_STREAM_VIEW));

            // left to right
            if (e1.getX() < e2.getX()) {
                if ((velocityX > 1000)) {
                    if (m_nNowVisualID == 0) {
                        m_nNowVisualID = app.getPeer().getChannels().length / m_nNowDivide;
                        if (app.getPeer().getChannels().length % m_nNowDivide == 0) {
                            m_nNowVisualID--;
                        }
                        mContext.gotoNextVisual(m_nNowDivide, m_nNowVisualID);
                    }
                    else {
                        mContext.gotoNextVisual(m_nNowDivide, --m_nNowVisualID);
                    }
                    if (m_nPrevDivide > m_nNowDivide)
                        m_nPrevVisualID = m_nNowVisualID / m_nPrevDivide;
                }
                else {
                    this.mContext.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
                }
                // otherwise do pan/tilt, NOT change channel
            }
            // right to left
            else {
                if ((velocityX < -1000)) {
                    if ((m_nNowVisualID + 1) * m_nNowDivide >= app.getPeer().getChannels().length) {
                        m_nNowVisualID = 0;
                        mContext.gotoNextVisual(m_nNowDivide, m_nNowVisualID);
                    }
                    else {
                        mContext.gotoNextVisual(m_nNowDivide, ++m_nNowVisualID);
                    }
                    if (m_nPrevDivide > m_nNowDivide)
                        m_nPrevVisualID = m_nNowVisualID / m_nPrevDivide;
                }
                else {
                    this.mContext.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
                }
                // otherwise do pan/tilt, NOT change channel
            }

//            // left to right
//            if (e1.getX() < e2.getX()) {
//                if ((velocityX > 1000)) {
//                    if (m_nNowVisualID == 0) {
//                        m_nNowVisualID = Meta.MAX_DIVIDE_AMOUNT - 1;
//                        mContext.gotoNextVisual(m_nNowDivide, m_nNowVisualID);
//                    }
//                    else {
//                        mContext.gotoNextVisual(m_nNowDivide, --m_nNowVisualID);
//                    }
//                    if (m_nPrevDivide > m_nNowDivide)
//                        m_nPrevVisualID = m_nNowVisualID / m_nPrevDivide;
//                }
//                else {
//                    this.mContext.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
//                }
//                // otherwise do pan/tilt, NOT change channel
//            }
//            // right to left
//            else {
//                if ((velocityX < -1000)) {
//                    if (m_nNowVisualID == Meta.MAX_DIVIDE_AMOUNT - 1) {
//                        m_nNowVisualID = 0;
//                        mContext.gotoNextVisual(m_nNowDivide, m_nNowVisualID);
//                    }
//                    else {
//                        mContext.gotoNextVisual(m_nNowDivide, ++m_nNowVisualID);
//                    }
//                    if (m_nPrevDivide > m_nNowDivide)
//                        m_nPrevVisualID = m_nNowVisualID / m_nPrevDivide;
//                }
//                else {
//                    this.mContext.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
//                }
//                // otherwise do pan/tilt, NOT change channel
//            }
    	}
    	/*Andi030+ E swipe channel*/
        return true;
    }

    @Override
    public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX,
            float distanceY) {

        if (mMode == ControlMode.PTZ)
        {
            mPTZMoving = true;

//            DVRApplication app = (DVRApplication) mContext.getApplication();
//            Event event = app.getEvent();
//            if (event == null)
//                return true;
//
//            float distance = (float) Math.sqrt(distanceX*distanceX + distanceY*distanceY);
//            float dx = distanceX / distance;
//            float dy = distanceY / distance;
//
//            // adjust coordinate
//            dx = -dx;
//            //andi092 ptz y reverse problem
//            dy = -dy;
//
//            Message msg = Message.obtain();
//            msg.what = Event.PEERPTZ_MOVE;
//            msg.obj = new PointF(dx, dy);
//            event.sendMessage(msg);
            return true;
        }

        try {
            if (mGLView.isZoomable() && null != mState) {
                final float dx = distanceX / mState.getZoomDemision().getWidth() * mState.getZoomView().width();
                final float dy = distanceY / mState.getZoomDemision().getHeight() * mState.getZoomView().height();
                //Log.i(TAG, "dx=" + dx + ", dy=" + dy);

                mState.setZoomViewPanTile(dx, dy);
            }
        } catch (NullPointerException e) {
            Log.e(TAG, "[onScroll] " +e.getMessage());
        }

        return true;
    }

    @Override
    public boolean onDoubleTap (MotionEvent e) {
//        if (mContext.isShowingPtz) {
//            return true;
//        }

        if (isStoppingClicking) {
            return true;
        }

        isStoppingClicking = true;
        DVRApplication app = (DVRApplication) mContext.getApplication();
        if (mContext != null && mContext.getApplication() != null) {
            if (!app.m_bConnected) {
                isStoppingClicking = false;
                return true;
            }
        }
        else {
            isStoppingClicking = false;
            return true;
        }
        
        if (mMode == ControlMode.ZOOM) {
            isStoppingClicking = false;
            return true;
        }
        
        /*andi111+ S ptz double tap to go preset 127*/
        if (mMode == ControlMode.PTZ) {
            Message msg = Message.obtain();
            msg.what = Event.PEERPTZ_GOPRESET;
            msg.arg1 = Meta.PTZ_OF_UTC_ENTER;
            app.getEvent().sendMessage(msg);
            String sEnter = "Doing UTC Enter, Please wait...";
            Toast.makeText(this.mContext, sEnter, Toast.LENGTH_SHORT).show();
            isStoppingClicking = false;
            return true;
        }
        /*andi111+ E ptz double tap to go preset 127*/
        
        //andi100+anti crash
        if(null != mContext) {
            int ch = mContext.getOnTouchChannel((int) e.getX(), (int) e.getY());
            if (ch < 0) {
                /*andi029+ S add new feature, double tap on single channel will go back into previous division */
                if(m_nPrevDivide != m_nNowDivide) {
                    this.mContext.sendBroadcast(new Intent(Meta.START_DECODE_STREAM_VIEW));
                    mContext.gotoNextVisual(m_nPrevDivide, m_nPrevVisualID);
                }
                /*andi029+ E add new feature, double tap on single channel will go back into previous division */
                return true;
            }

            this.mContext.sendBroadcast(new Intent(Meta.START_DECODE_STREAM_VIEW));
            mContext.gotoNextVisual(1, ch);
        }

//        if (null != mContext) {
//	        int ch = mContext.getOnTouchChannel((int) e.getX(), (int) e.getY());
//	        if (ch < 0) {
//	        	/*andi029+ S add new feature, double tap on single channel will go back into previous division */
//	        	if(m_nNowDivide != Meta.MAX_DIVIDE_AMOUNT) {
//                    this.mContext.sendBroadcast(new Intent(Meta.START_DECODE_STREAM_VIEW));
//		            mContext.gotoNextVisual(Meta.MAX_DIVIDE_AMOUNT, m_nPrevVisualID);
//	        	}
//	        	/*andi029+ E add new feature, double tap on single channel will go back into previous division */
//	            return true;
//	        }
//
//            this.mContext.sendBroadcast(new Intent(Meta.START_DECODE_STREAM_VIEW));
//	        mContext.gotoNextVisual(1, ch);
//        }
        return true;
    }

    @Override
    public boolean onSingleTapConfirmed(MotionEvent e) {
        if (RemoteDVRActivity.isShowingPtz) {
            return true;
        }

        if (isStoppingClicking) {
            return true;
        }
        
        if (mMode == ControlMode.ZOOM)
            return true;

        mContext.sendBroadcast(new Intent(Meta.CLICK_SINGLE_TAP_ON_GLPANEL));
        
        int orientation = mContext.getResources().getConfiguration().orientation;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            
            View actionbar = mContext.findViewById(R.id.actionbar);
//            View panel = mContext.findViewById(R.id.panel);
            /*andi076- S Avoid crash*/
            /*actionbar.setVisibility(actionbar.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);
            panel.setVisibility(panel.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);*/
            /*andi076- E Avoid crash*/

            if(null != actionbar) {
                actionbar.setVisibility(actionbar.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);
                actionbar.bringToFront();
            }

            /*andi076+ S Avoid crash*/
//            if(null != actionbar) actionbar.setVisibility(actionbar.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);
//            if(null != panel) panel.setVisibility(panel.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);
            /*andi076- E Avoid crash*/

            /*andi046+ andi074+ S tap and hide zwave panel*/
            /*if(mContext.GetZWaveState().equals("True") || mContext.GetZWaveState().equals("False")){
	            View zWave = mContext.findViewById(R.id.panelzwave);
	            zWave.setVisibility(zWave.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE);
            }*/
            /*andi046+ andi074+ E tap and hide zwave panel*/
        }
        
        return true;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (mMode == ControlMode.PTZ) {
            Intent intent = new Intent(Meta.HANDLE_ON_TOUCH_FOR_PTZ);
            intent.putExtra(Meta.MOTION_EVENT_FIRST_KEY, event);
            mContext.sendBroadcast(intent);

//            if (mPTZMoving) {
//                switch (event.getAction()) {
//                    case MotionEvent.ACTION_UP:
//                    DVRApplication app = (DVRApplication) mContext.getApplication();
//                    app.getEvent().sendEmptyMessage(Event.PEERPTZ_STOP);
//                    return true;
//                }
//            }
        }
        else if (mMode == ControlMode.ZOOM)
        {
            //Andi014 - Remove unnecessary code
        	/*
            final float x = event.getX();
            final float y = event.getY();*/


            switch (event.getAction()) {
            case MotionEvent.ACTION_UP: 
                {
                    /*
                    if (mSrolling)
                    {
                        Log.i(TAG, "ACTION_UP");
                        GLPanel glView = (GLPanel) v;
                        
                        int width = glView.zoomView().width();
                        int height = glView.zoomView().height();
                        int l = glView.zoomView().left;
                        int t = glView.zoomView().top;
                        
                        if (l < 0)
                            l = 0;
                        if (t < 0)
                            t = 0;
                        if (l + width > glView.zoomDimension().width)
                            l = glView.zoomDimension().width - width;
                        if (t + height > glView.zoomDimension().height)
                            t = glView.zoomDimension().height - height;
                        
                        mState.setZoomView(l, t, l + width, t + height);
                        mSrolling = false;
                    }
                    */
                }
                break;
            
            }
        }

        return false;
    }
    
    public void setZoomState(ZoomState state) {
        
        mState = state;
    }
    
    public ZoomState getZoomState() {
        
        return mState;
    }

    /*Andi139+ S livezoomable*/
    public void SetWidth(int nWidth){
    	m_nWidth = nWidth;
    }
    /*Andi139+ E livezoomable*/
}
