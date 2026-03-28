package remotedvr.swiftconnection;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.TedPermission;

import java.util.List;
import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.locks.ReentrantLock;

import androidx.annotation.RequiresApi;
import remotedvr.swiftconnection.Native.ICatchScreenshotConfig;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel.PeerChannel;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.SimpleVisualDrawing;
import remotedvr.swiftconnection.Type.Size;
import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;


public class GLPanel extends SurfaceView implements SurfaceHolder.Callback, Observer {

    public static final String TAG = GLPanel.class.getName();
    public static final int RENDER = 0x60;


    public NativeGLRender mRender;
    public Visuals mVisuals;
    protected RemoteDVRActivity mContext;
    protected SimpleVisualDrawing mDrawing = new SimpleVisualDrawing();

    protected GestureDetector        mTouchDetector;
    public GLTouchGestureListener mTouchGestureListener;

    protected ScaleGestureDetector   mZoomScaleDetector;
    protected GLScaleGestureListener mZoomScaleGestureListener;
    protected boolean                mZoom = false;
    private ZoomState mZoomState;

    final ReentrantLock mLock = new ReentrantLock();

    public    boolean  mIsFirstRender = false;
    private   boolean  mNeedDrawLine  = true;

    //andi003+ solve draw line bug
    private   int  	   m_nDivide  = 0;
    private   boolean  m_bMustDrawLine = false;

    public boolean isCreatedSurface = false;

    public static String[] storge_permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    public static String[] storge_permissions_33 = {
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_VIDEO
    };

    public static String[] permissions() {
        String[] p;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            p = storge_permissions_33;
        } else {
            p = storge_permissions;
        }
        return p;
    }

    public GLPanel(Context context) {
        super(context);
        mContext = (RemoteDVRActivity) context;
        mRender = new NativeGLRender(this, context);

        mTouchGestureListener = new GLTouchGestureListener(mContext, this);
        mTouchDetector = new GestureDetector(mContext, mTouchGestureListener);

        getHolder().addCallback(this);
        setOnTouchListener(mTouchGestureListener);
        setBackgroundColor(Color.BLACK);
    }

//    public GLPanel(Context context, AttributeSet attrs) {
//        super(context, attrs);
//        mContext = (DisplayActivity) context;
//
//        mRender = new NativeGLRender(this, context);
//
//        mTouchGestureListener = new GLTouchGestureListener(mContext, this);
//        mTouchDetector = new GestureDetector(mContext, mTouchGestureListener);
//
//        getHolder().addCallback(this);
//        setOnTouchListener(mTouchGestureListener);
//    }

    @Override
    protected void finalize() throws Throwable {

        super.finalize();
        //num--;
        //Log.i(TAG, mContext.getLocalClassName() + "....GLPanel finalize=" + num);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mZoom)
            mZoomScaleDetector.onTouchEvent(event);

        //andi048- crash avoidance
        //return mTouchDetector.onTouchEvent(event);
        //andi048+ crash avoidance
        return mTouchDetector != null && mTouchDetector.onTouchEvent(event);
    }

    /**
     * surfaceCreated --> surfaceChanged --> render.onSurfaceCreated --> redner.onSurfaceChanged
     * --> (rotation) --> surfaceDestroyed --> surfaceCreated --> surfaceChanged --> 
     * --> render.onSurfaceCreated --> render.onSurfaceCreated....
     */
    @Override
    public void surfaceCreated(SurfaceHolder holder) {

        //Andi003+ reset divide when surface first created
        isCreatedSurface = true;
        m_bMustDrawLine = true;
        m_nDivide = 0;
//        System.gc();
//        Log.i(TAG, "surfaceCreated");

        mRender.onSurfaceCreated(holder);

//        if (mContext.getEvent() == null) {
//            Log.w(TAG, "[surfaceCreated] context's Event is null");
//            return;
//        }
//
//        if (mContext.getMeidaDispatcher() == null) {
//            Log.w(TAG, "[surfaceCreated] context's MeidaDispathcer is null");
//            return;
//        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder,int format, int width, int height) {
        int orientation = getResources().getConfiguration().orientation;
//        Log.i(TAG, "[surfaceChanged] to call render.onSurfaceChanged: "
//                + orientation + ", w="
//                + getWidth() + ", h= "
//                + getHeight()
//                + toString());

        // keep and check orientation and surface changed state to avoid to
        // call render.onSurfaceChanged TWICE on Android 8.0 !!!!!
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            mRender.onSurfaceChanged(holder, width, height);
        } else if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            mRender.onSurfaceChanged(holder, width, height);
        } else {
            Log.w(TAG, "[surfaceChanged] call twice, return");
            return;
        }


        //Andi003+ reset divide when surface first created
        m_bMustDrawLine = true;

        {
            // ZoomState
            if (mZoomState == null)
            {
                Rect zoomView = new Rect(getLeft(),
                        getTop(),
                        getWidth(),
                        getHeight());

                // need to change height for portrait because portrait not full screen
                if (orientation == Configuration.ORIENTATION_PORTRAIT) // portrait
                    zoomView.bottom = zoomView.width() * 3 / 4;

                Size zoomDemension = new Size(getWidth(), getHeight());
                setZoomState(new ZoomState(zoomView, zoomDemension));

                //Andi139+ live zoomable
                if(null != mTouchGestureListener) mTouchGestureListener.SetWidth(getWidth());
            }

            // Gesture
            if (mZoomScaleDetector == null)
            {
                mZoomScaleGestureListener = new GLScaleGestureListener(mContext, mZoomState);
                mZoomScaleDetector = new ScaleGestureDetector(mContext, mZoomScaleGestureListener);
            }

            if (mTouchGestureListener != null)
                mTouchGestureListener.setZoomState(mZoomState);
        }

        DVRApplication app = (DVRApplication) mContext.getApplication();
        Peer peer = app.getPeer();
        if (peer == null || mContext.Preparing()) {
            Log.w(TAG, "[surfaceChanged] , peer is not ready yet");
            reset();
            return;
        }

        PeerChannel[] channels = peer.getChannels();
        if (channels != null && channels.length != 0) {
            initializeVisual(channels.length, app.getPreference().getDivide(), app.getPreference().getVideoChbits());
            if (mZoom) {
                if (app.getPreference().getDivide() > 1)
                    nextVisual(1, 0);
            }

            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (app.getDispatcher() == null) {
                    Log.e(TAG, "[surfaceChanged]  MediaDispatcher is not ready....");
                    return;
                }
//                app.getDispatcher().setGLView(this);
            }
            else {
                if (RemoteDVRActivity.mDispatcherForPlayingMode == null) {
                    Log.e(TAG, "[surfaceChanged]  MediaDispatcher is not ready....");
                    return;
                }
//                RemoteDVRActivity.mDispatcherForPlayingMode.setGLView(this);
            }
        }
    }

    public void DoResetZoomView(){
        if (mZoomState == null) {
            Log.w(TAG, "[DoResetZoomView] zoomState is NULL");
            return;
        }

        Rect zoomView = new Rect(getLeft(),
                getTop(),
                getWidth(),
                getHeight());

        int orientation = getResources().getConfiguration().orientation;
        if (orientation == Configuration.ORIENTATION_PORTRAIT) { // portrait
            zoomView.bottom = zoomView.width() * 3 / 4;
        }
        mZoomState.setZoomView(getLeft(), getTop(), zoomView.width(), getHeight());
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isCreatedSurface = false;
        mRender.onSurfaceDestroyed(holder);
        //////

        DVRApplication app = (DVRApplication) mContext.getApplication();
        if (app.getEvent() == null) {
            Log.i(TAG, "context get events is null");
            return;
        }
    }


    public synchronized void reset() {
        mIsFirstRender = false;

    }

    public NativeGLRender getRender() {
        return mRender;
    }

    public void changeBackgroundColor(final int color)
    {
        if (mContext != null) {
            mContext.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    setBackgroundColor(color);
                }
            });
        }
    }

    public void doRender() {
        if (mContext != null) {
            mContext.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    setBackgroundColor(Color.TRANSPARENT);
                }
            });
        }
//        boolean needDrawLine = mNeedDrawLine;
        //Andi003- S solve draw line bug
        //if (needDrawLine) { 

        /*andi003+ S solve draw line bug*/
//        DVRApplication app = (DVRApplication) mContext.getApplication();
//        int nTempDivide = app.getPreference().getDivide();
        //判斷畫白框線
//        if( (app.getPreference() != null && m_nDivide != nTempDivide ) || m_bMustDrawLine || mNeedDrawLine){
//            try{
//                needDrawLine = drawLine();
//                mNeedDrawLine = !needDrawLine;
//                m_nDivide = nTempDivide;
//                m_bMustDrawLine = false;
//            }
//            catch(Exception e){
//                e.printStackTrace();
//            }
//            /*andi003+ E solve draw line bug*/
//        }
        mRender.requestRender();
    }

    public void nextVisual(int divide) {
        if (mVisuals == null) {
            Log.i(TAG, "[nextVisual]  visuals is null.... -_-");
            return;
        }

        if (mZoomScaleGestureListener == null) {
            Log.i(TAG, "[nextVisual]  mZoomScaleGestureListener is null.... -_-");
            return;
        }

        /*Andi139+ S live zoomable still zoom, and just finish zoom, don't change channel*/
        if(mZoomScaleGestureListener.getZooming() || !(mZoomScaleGestureListener.canChChannel())){
            Log.w(TAG, "[nextVisual]  is zooming, can NOT go next visual");
            return;
        }

        if(null != mTouchGestureListener) mTouchGestureListener.SetWidth(getWidth());
        /*Andi139+ E live zoomable still zoom, don't change channel*/

        mLock.lock();

        DecideDrawLine(divide);

        switch (divide) {
            case 1:
                mVisuals.next1x1Visual();
                break;
            case 4:
                mVisuals.next2x2Visual();
                break;
            case 9:
                mVisuals.next3x3Visual();
                break;
            case 16:
                mVisuals.next4x4Visual();
                break;
            default:
                Log.i(TAG, "Upsupported divide: " + divide);
                break;
        }

        final DVRApplication mApp = (DVRApplication) mContext.getApplication();
        mRender.setVisual(mApp.getPreference().getVisualID(), mVisuals.getVisual(), mZoomState, divide == 1);
        if (AppUtility.getBooleanForTryOpenHWdecoder(mContext)
                && !AppUtility.getBooleanForNeedingFilterHardwareDecoding(mContext)) {
            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() != null)
                {
                    mApp.getDispatcher().setUsingHardwareDecoding(true, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                }
            }
            else
            {
                if (RemoteDVRActivity.mDispatcherForPlayingMode != null)
                {
                    RemoteDVRActivity.mDispatcherForPlayingMode.setUsingHardwareDecoding(true, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                }
            }
        }
        else
        {
            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() != null)
                {
                    mApp.getDispatcher().setUsingHardwareDecoding(false, null);
                }
            }
            else
            {
                if (RemoteDVRActivity.mDispatcherForPlayingMode != null)
                {
                    RemoteDVRActivity.mDispatcherForPlayingMode.setUsingHardwareDecoding(false, null);
                }
            }
        }

        // one divide, user can pinch zoom
        setZoomable(divide == 1);
        DoResetZoomView();

        SetTouchHandlerDivide(divide);

        //andi029+ add new feature, double tap on single channel will go back into previous division
        //mTouchGestureListener.m_nPrevDivide = divide;
        mLock.unlock();
    }

    // return to decide whether or not need to change channel
    public boolean nextVisual(int divide, int visualID) {

        if (mVisuals == null) {
            Log.e(TAG, "surface is not ready, visual is NULL");
            return false;
        }

        if (mZoomScaleGestureListener == null) {
            Log.e(TAG, "surface is not ready, zoom gesture listener is NULL");
            return false;
        }

        if (mTouchGestureListener == null) {
            Log.e(TAG, "surface is not ready, touch gesture listener is NULL");
            return false;
        }

        /*Andi139+ S live zoomable still zoom, and just finish zoom, don't change channel*/
        if(mZoomScaleGestureListener.getZooming() || !(mZoomScaleGestureListener.canChChannel())){
            Log.d(TAG, "cannot change channel");
            return false;
        }
        if(null != mTouchGestureListener) mTouchGestureListener.SetWidth(getWidth());
        /*Andi139+ E live zoomable still zoom, don't change channel*/

        mLock.lock();

        DecideDrawLine(divide);

        switch (divide) {
            case 1:
                mVisuals.next1x1Visual(visualID);
                break;
            case 4:
                mVisuals.next2x2Visual(visualID);
                break;
            case 9:
                mVisuals.next3x3Visual(visualID);
                break;
            case 16:
                mVisuals.next4x4Visual(visualID);
                break;
            default:
                Log.i(TAG, "Upsupported divide: " + divide);
                break;
        }

        final DVRApplication mApp = (DVRApplication) mContext.getApplication();
        mRender.setVisual(mApp.getPreference().getVisualID(), mVisuals.getVisual(), mZoomState, divide == 1);
        if (AppUtility.getBooleanForTryOpenHWdecoder(mContext)
                && !AppUtility.getBooleanForNeedingFilterHardwareDecoding(mContext)) {
            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() != null) {
                    mApp.getDispatcher().setUsingHardwareDecoding(true, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                }
            }
            else
            {
                if (RemoteDVRActivity.mDispatcherForPlayingMode != null && mApp.getDispatcher() != null)
                {
                    RemoteDVRActivity.mDispatcherForPlayingMode.setUsingHardwareDecoding(true, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                }
            }
        }
        else
        {
            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() != null) {
                    mApp.getDispatcher().setUsingHardwareDecoding(false, null);
                }
            }
            else
            {
                if (RemoteDVRActivity.mDispatcherForPlayingMode != null)
                {
                    RemoteDVRActivity.mDispatcherForPlayingMode.setUsingHardwareDecoding(false, null);
                }
            }
        }

        // one divide, user can pinch zoom
        setZoomable(divide == 1);
        DoResetZoomView();

        /*Andi029+ double tap will return to the previous view*/
        SetTouchHandlerDivide(divide);

        //andi029+ add new feature, double tap on single channel will go back into previous division
        //mTouchGestureListener.m_nPrevDivide = divide;
        mLock.unlock();

        this.mContext.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));

        return true;
    }

    protected void DecideDrawLine(int divide) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        mNeedDrawLine = divide != app.getPreference().getDivide();
    }

    public synchronized void initializeVisual(int channels, int divide, int lastvideoChbits) {
        Log.i(TAG, "[initializeVisual] " + " w=" + getWidth() + ", h= " + getHeight());

        /*andi111+ S solve play always have 4 divide in init*/
        mTouchGestureListener.m_nNowDivide = divide;
        mTouchGestureListener.m_nPrevDivide = divide;
            /*andi111+ E solve play always have 4 divide in init*/

        mVisuals = new Visuals(mContext, this, channels, getResources().getConfiguration().orientation, divide, lastvideoChbits);
        mNeedDrawLine = true;

        final DVRApplication mApp = (DVRApplication) mContext.getApplication();
        mRender.setVisual(mApp.getPreference().getVisualID(), mVisuals.getVisual(), mZoomState, divide == 1);
        if (AppUtility.getBooleanForTryOpenHWdecoder(mContext)
                && !AppUtility.getBooleanForNeedingFilterHardwareDecoding(mContext)) {
            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() != null) {
                    mApp.getDispatcher().setUsingHardwareDecoding(true, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                }
            }
            else
            {
                if (RemoteDVRActivity.mDispatcherForPlayingMode != null && mApp.getDispatcher() != null)
                {
                    RemoteDVRActivity.mDispatcherForPlayingMode.setUsingHardwareDecoding(true, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                }
            }
        }
        else
        {
            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() != null)
                    mApp.getDispatcher().setUsingHardwareDecoding(false, null);
            }
            else
            {
                if (RemoteDVRActivity.mDispatcherForPlayingMode != null)
                {
                    RemoteDVRActivity.mDispatcherForPlayingMode.setUsingHardwareDecoding(false, null);
                }
            }
        }
    }

    public Visuals getVisuals() {
        return mVisuals;
    }

    public int getTouchChannel(int divide, int visualID, int x, int y) {

        //Andi102+ crash avoidance
        try{
            //andi100+ crash avoid
            if(null != mVisuals && null != mRender){
                View[] views = mVisuals.getView(divide, visualID);
                for (int i = 0; i < views.length; i++) {

                    int px = x - mRender.getViewPortX();
                    int py = y - mRender.getViewPortY();
                    int vl = views[i].X();
                    int vr = vl + views[i].Width();
                    int vt = views[i].Y();
                    int vb = vt + views[i].Height();

                    if (px > vl && px < vr && py > vt && py < vb)
                        return views[i].Channel();
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }

        return -1;
    }

    public void clean() {

        mRender.flush();
    }

    public boolean drawLine() {
        if(mDrawing != null)
            return mDrawing.draw(mRender, mVisuals.getVisual());
        return false;
    }

    /////////////////////////////////////////////////////
    /////////////////////// Zoom ////////////////////////
    /////////////////////////////////////////////////////

    public void setZoomable(boolean zoom) {

        mZoom = zoom;
    }

    public boolean isZoomable() {

        return mZoom;
    }

    public void setZoomState(ZoomState state) {

        if (mZoomState != null) {
            mZoomState.deleteObserver(this);
        }

        mZoomState = state;
        mZoomState.addObserver(this);
    }

    public ZoomState getZoomState() {

        return mZoomState;
    }

    public void setMode(GLTouchGestureListener.ControlMode mode) {
        if (this.mTouchGestureListener != null) {
            this.mTouchGestureListener.mMode = mode;
        }
    }

    @Override
    public void update(Observable arg0, Object arg1) {
        mRender.setZoomState(mZoomState);
//        mRender.requestRender();
    }

    public Size zoomDimension() {
        return mZoomState.getZoomDemision();
    }

    public RectF zoomView() {
        return mZoomState.getZoomView();
    }

    public void DoSnapshot(final ICatchScreenshotConfig screenshotConf){
        TedPermission.with(mContext)
                .setPermissionListener(new PermissionListener() {
                    @Override
                    public void onPermissionGranted() {
                        mRender.DoSnapShot(screenshotConf);
                    }

                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {
                        Toast.makeText(mContext, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(permissions())
                .check();
    }

    // double tap will return to the previous view*/
    public void SetTouchHandlerDivide(int nowDivide) {
        //need to preserve the previous divide
        if (mTouchGestureListener.m_nNowDivide != nowDivide) {
            mTouchGestureListener.m_nPrevDivide = mTouchGestureListener.m_nNowDivide;
            mTouchGestureListener.m_nPrevVisualID = mTouchGestureListener.m_nNowVisualID;
        }
        mTouchGestureListener.m_nNowDivide = nowDivide;
        DVRApplication app = (DVRApplication) mContext.getApplication();
        mTouchGestureListener.m_nNowVisualID = app.getPreference().getVisualID();
    }

    // solve close app crash
    public void OnAppPaused(){
        m_bMustDrawLine = false;
        mNeedDrawLine = false;
    }

    void OnAppResume(){
        m_bMustDrawLine = true;
        mNeedDrawLine = true;
    }
}
