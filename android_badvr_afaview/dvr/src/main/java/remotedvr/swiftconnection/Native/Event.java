package remotedvr.swiftconnection.Native;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import java.lang.ref.WeakReference;

import remotedvr.swiftconnection.dvr.DVRApplication;


public abstract class Event extends Thread {
    
    public static final String TAG = "__Event__";

    protected WorkerHandler mWorkerHandler;
    protected DisplayActivity mContext;
    public boolean mPeerNotDispose  = false;

    public Event(Context context) {
        mContext = (DisplayActivity) context;
        start();
    }

    public Event(Context context, boolean notDisposePeer) {
        mContext = (DisplayActivity) context;
        mPeerNotDispose = notDisposePeer;
//        InitPeer();
        start();
    }
    
//    protected void InitPeer() {
//        DVRApplication app = (DVRApplication) mContext.getApplication();
//        mPeer = app.getPeer();
//    }
    
    public abstract void HandleMessage(Message msg);
    
    @Override
    public void run() {
        Looper.prepare();
        
        synchronized(this) {
            if (this.mWorkerHandler == null) {
                HandlerThread handlerThread = new HandlerThread("Event");
                handlerThread.start();
                this.mWorkerHandler = new WorkerHandler(Event.this, handlerThread.getLooper());
            }

            notifyAll();
        }
        try{
        	Looper.loop();
        }catch(Exception e){
        	e.printStackTrace();
        }
    }

    // TODO: trick, have to modify
//    public void setPeerObject() {
//        DVRApplication app = (DVRApplication) mContext.getApplication();
//    }

    public WorkerHandler getHandler() {
        return this.mWorkerHandler;
    }

    public void sendMessage(Message msg) {
        synchronized (this) {
            if (this.mWorkerHandler == null) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        this.mWorkerHandler.sendMessage(msg);
    }
    
    public void sendEmptyMessage(int what) {
        synchronized (this) {
            if (this.mWorkerHandler == null) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        this.mWorkerHandler.sendEmptyMessage(what);
    }
    
//    protected void DisposePeer() {
//
//        if (mPeer != null)
//        {
//            DVRApplication app = (DVRApplication) mContext.getApplication();
//            app.disposePeer();
//        }
//    }
//
    public void DisposePeerAndSelf() {
        Log.d(TAG, "[DisposePeerAndSelf]");
        release();
        DVRApplication app = (DVRApplication) mContext.getApplication();
        app.asynDisposeAll();
    }

    public void release() {
        synchronized (this) {
            if (this.mWorkerHandler == null)
                return;
            this.mWorkerHandler.getLooper().quit();
        }
    }

    private static class WorkerHandler extends Handler {
        private WeakReference<Event> mEvent;

        WorkerHandler(Event event, Looper looper) {
            super(looper);
            mEvent = new WeakReference<>(event);
        }

        @Override
        public void handleMessage(Message msg) {
            final Event event = mEvent.get();
            event.HandleMessage(msg);
        }
    }
    
    public static final int PEER_CREATE_AND_CONNECT            = 0x0010;                      
    public static final int PEER_PLAYING_INIT                  = 0x0011;
    public static final int PEER_INIT                          = 0x0013;
    public static final int PEER_GET_LOGLIST                   = 0x0014;
    public static final int PEER_NOTIFICATION_ENABLE           = 0x0016;
    public static final int PEER_DISCONNECT     			   = 0x0018;

	//andi109+ ONV Peer
    public static final int ONVPEER_CREATE_AND_CONNECT         = 0x0019;
    
    public static final int PEER_NATIVEOBJECT_RELEASE          = 0x0040;
    
    
    public static final int PEERSTREAM_CREATE_LIVESTREAM       = 0x0022;
    public static final int PEERSTREAM_CREATE_RECORDSTREAM     = 0x0023;
    public static final int PEERSTREAM_SET_ACTIVE              = 0x0024;
    public static final int PEERSTREAM_SET_CHANNELS_MASK       = 0x0025;
    public static final int PEERSTREAM_START                   = 0x0026;
    public static final int PEERSTREAM_PLAY                    = 0x0027;
    public static final int PEERSTREAM_PAUSE                   = 0x0028;
    public static final int PEERSTREAM_STEP                    = 0x0029;
    public static final int PEERSTREAM_SET_HW                  = 0x002a;
    public static final int PEERSTREAM_SET_SPEED               = 0x002c;
    public static final int PEERSTREAM_BACKUP_CALCULATE_REQUIREDSPACE  = 0x002d;
    public static final int PEERSTREAM_BACKUP_DOWNLOAD         = 0x002e;
    public static final int PEERSTREAM_SEEK_PLAY               = 0x002f;
    public static final int PEERSTREAM_FORWARD                 = 0x0030;
    public static final int PEERSTREAM_REWIND                  = 0x0031;
    public static final int PEERSTREAM_FORWARD_RESTORE         = 0x0032;
    public static final int PEERSTREAM_REWIND_RESTORE          = 0x0033;
    public static final int PEERSTREAM_SOUND_ON                = 0x0034;
    public static final int PEERSTREAM_SOUND_OFF               = 0x0035;
    public static final int PEERSTREAM_AUTO_SOUND_ON           = 0x0036;
    public static final int PEERSTREAM_DO_BACKUP               = 0x0037;



    public static final int PEERPTZ_INIT                       = 0x004F;
    public static final int PEERPTZ_MOVE                       = 0x0050;
    public static final int PEERPTZ_ZOOMIN                     = 0x0051;
    public static final int PEERPTZ_ZOOMOUT                    = 0x0052;
    public static final int PEERPTZ_IRISOPEN                   = 0x0053;
    public static final int PEERPTZ_IRISCLOSE                  = 0x0054;
    public static final int PEERPTZ_FOCUSIN                    = 0x0055;
    public static final int PEERPTZ_FOCUSOUT                   = 0x0056;
    public static final int PEERPTZ_GOPRESET                   = 0x0057;
    public static final int PEERPTZ_SETPRESET                  = 0x0058;
    public static final int PEERPTZ_STOP                       = 0x0059;
    public static final int PEERPTZ_RELEASE                    = 0x005A;
    public static final int PEERPTZ_AUTO                       = 0x005B;

    public static final int PEERLOG_GET_LOG_LIST               = 0x005C;
    public static final int PEERLOG_UPDATE_LOG_LIST            = 0x005D;
    
    public static final int PEERRELAY_ACTIVATE                 = 0x0060;
    public static final int PEERRELAY_SWITCH                   = 0x0061;   
    
    // Orbit
    public static final int ASYC_RELESE_RESOURCE               = 0x0070;

    public static final int AUDIO_PLAY = 0x0080;
    public static final int AUDIO_PAUSE = 0x0081;
    public static final int TWOWAY_START = 0x0082;
    public static final int TWOWAY_STOP = 0x0083;
    public static final int RESET_SCREEN = 0x0084;
    public static final int PLAYING_MODE_RELEASE = 0x0085;
    public static final int SNAPSHOT = 0x0086;
 }
