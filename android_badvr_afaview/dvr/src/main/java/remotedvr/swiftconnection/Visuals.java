package remotedvr.swiftconnection;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;


public class Visuals {

    public static final String TAG = "__Visuals__";
    
    protected Visual[] m1x1Visual;
    protected Visual[] m2x2Visual;
    protected Visual[] m3x3Visual;
    protected Visual[] m4x4Visual;
    
    protected RemoteDVRActivity mContext;
    int mChannels;
    
    public Visuals(Context context, GLPanel glView, int channels, int rotation, int divide, int lasstvideoChbits) {
        
        mContext  = (RemoteDVRActivity) context;
        mChannels = channels;

        int w = 0, h = 0, x = 0, y = 0;
        switch (rotation) {
        
        case Configuration.ORIENTATION_PORTRAIT:
            {
                w = glView.getWidth();
                h = w * 3 / 4;
                x = 0;
                y = 0;
            }
            break;
            
        case Configuration.ORIENTATION_LANDSCAPE:
            {                
                h = glView.getHeight();
                w = h * glView.getWidth() / glView.getHeight();  
                x = (glView.getWidth() - w) / 2;
                y = 0;
            }
            break;
        default:
            Log.i(TAG, "unsupport rotation");
            return;
        }

        switch (channels) {
        /*Andi113+ S init 1 channel*/
        case 1:
        	Initialize1Channels(x, y, w, h);
        	break;
        /*Andi113+ S init 1 channel*/
        case 4:
            Initialize4Channels(x, y, w, h);
            break;
        case 8:
        case 9:
            Initialize8Channels(x, y, w, h);
            break;
        case 10:
            Initialize10Channels(x, y, w, h);
            break;
        case 16:
            Initialize16Channels(x, y, w, h);
            break;
        case 20:
        //Andi013 + solve 24 channels
        case 24:
        case 25:
            Initialize20Channels(x, y, w, h);
            break;
        case 32:
            Initialize32Channels(x, y, w, h);
            break;
        }
    }
    
    protected void Init1x1(int x, int y, int w, int h) {
        
        int divide = 1;
        int stride = 1;
        
        m1x1Visual = new Visual[mChannels];
        for (int i = 0; i < m1x1Visual.length; i++)
            m1x1Visual[i] = new Visual(i, divide, stride, x, y, w, h, 1, mChannels);
    }
    
    protected void Init2x2(int x, int y, int w, int h) {

        int divide = 4;
        int stride = 2;
        int count = (int) Math.ceil((double) mChannels / (double)divide);
        
        m2x2Visual = new Visual[count];
        for (int i = 0; i < m2x2Visual.length; i++)
            m2x2Visual[i] = new Visual(i*divide, divide, stride, x, y, w, h, 4, mChannels);
    }
    
    protected void Init3x3(int x, int y, int w, int h) {
        
        int divide = 9;
        int stride = 3;
        int count = (int) Math.ceil((double) mChannels / (double)divide);
        
        m3x3Visual = new Visual[count];
        
        int viewCount;
        //Andi006+ Brute force to solve page 2 in 9 ch display problem
        int nTempViewCount;
        for (int i = 0; i < m3x3Visual.length; i++) {

            switch (mChannels) {
            
            case 8:
                viewCount = 8;
                m3x3Visual[i] = new Visual(i*viewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                break;
                
            case 9:
                //Andi006- Brute force to solve page 2 in 9 ch display problem
                //viewCount = 8;
                //Andi006+ Brute force to solve page 2 in 9 ch display problem
                viewCount = 9;
                m3x3Visual[i] = new Visual(i*viewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                break;
  
            case 10:
                //Andi006- Brute force to solve page 2 in 9 ch display problem
                //viewCount = 8;
                //Andi006+ Brute force to solve page 2 in 9 ch display problem
                viewCount = 9;
                m3x3Visual[i] = new Visual(i*viewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                break;
                
            case 16:
                /*Andi006- S Brute force to solve page 2 in 9 ch display problem*/
                //viewCount = 8;
                //m3x3Visual[i] = new Visual(i*viewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                /*Andi006- E Brute force to solve page 2 in 9 ch display problem*/
            	
                /*Andi006+ S Brute force to solve page 2 in 9 ch display problem*/
                viewCount = 9;
                nTempViewCount = i*viewCount;
                //last page
                if(mChannels - (i*viewCount) < viewCount){
                	// 16-9 (start from 7)
                	nTempViewCount = mChannels - viewCount;
                }
                /*Andi006+ E Brute force to solve page 2 in 9 ch display problem*/
                
                //Andi006- Brute force to solve page 2 in 9 ch display problem
                //m3x3Visual[i] = new Visual(i*nTempViewCount, divide, stride, x, y, w, h, viewCount, mChannels);

                //Andi006+ Brute force to solve page 2 in 9 ch display problem
                m3x3Visual[i] = new Visual(nTempViewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                
                break;
                
            case 20:
                //Andi006- Brute force to solve page 2 in 9 ch display problem
                //viewCount = 8;
                /*Andi006+ S Brute force to solve page 2 in 9 ch display problem*/
                viewCount = 9;
                
                nTempViewCount = i*viewCount;
                //last page
                if(mChannels - (i*viewCount) < viewCount){
                	nTempViewCount = mChannels - viewCount;
                }
                /*Andi006+ E Brute force to solve page 2 in 9 ch display problem*/
                
                //Andi006- Brute force to solve last page in 9 ch display problem
                //m3x3Visual[i] = new Visual(i*viewCount, divide, stride, x, y, w, h, viewCount, mChannels);

                //Andi006+ Brute force to solve last page in 9 ch display problem
                m3x3Visual[i] = new Visual(nTempViewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                break;
                
            //Andi013 + solve 24 channels 
            case 24:
            case 25:
            case 32:
                //Andi006- Brute force to solve page 2 in 9 ch display problem
                //viewCount = 8;
                /*Andi006+ S Brute force to solve page 2 in 9 ch display problem*/
                viewCount = 9;
                
                nTempViewCount = i*viewCount;
                //last page
                if(mChannels - (i*viewCount) < viewCount){
                	nTempViewCount = mChannels - viewCount;
                }
                /*Andi006+ E Brute force to solve page 2 in 9 ch display problem*/

                //Andi006- Brute force to solve last page in 9 ch display problem
                //m3x3Visual[i] = new Visual(i*viewCount, divide, stride, x, y, w, h, viewCount, mChannels);

                //Andi006+ Brute force to solve last page in 9 ch display problem
                m3x3Visual[i] = new Visual(nTempViewCount, divide, stride, x, y, w, h, viewCount, mChannels);
                break;
            }
        }
    }

    protected void Init4x4(int x, int y, int w, int h) {
        
        int divide = 16;
        int stride = 4;
        int count = (int) Math.ceil((double) mChannels / (double)divide);
        
        m4x4Visual = new Visual[count];
        for (int i = 0; i < m4x4Visual.length; i++)
            m4x4Visual[i] = new Visual(i*divide, divide, stride, x, y, w, h);
    }
    
    /*Andi112+ S Onvif*/
    protected void Initialize1Channels(int x, int y, int w, int h) {
        Init1x1(x, y, w, h);
    }
    /*Andi112+ E Onvif*/
    protected void Initialize4Channels(int x, int y, int w, int h) {
        
        Init1x1(x, y, w, h);
        Init2x2(x, y, w, h);
    }
    
    protected void Initialize8Channels(int x, int y, int w, int h) {
        
        Init1x1(x, y, w, h);
        Init2x2(x, y, w, h);
        Init3x3(x, y, w, h);
    }
    
    protected void Initialize10Channels(int x, int y, int w, int h) {
        
        Init1x1(x, y, w, h);
        Init2x2(x, y, w, h);
        Init3x3(x, y, w, h);
        Init4x4(x, y, w, h);
    }

    protected void Initialize16Channels(int x, int y, int w, int h) {
        
        Init1x1(x, y, w, h);
        Init2x2(x, y, w, h);
        Init3x3(x, y, w, h);
        Init4x4(x, y, w, h);
    }
    
    protected void Initialize20Channels(int x, int y, int w, int h) {
        
        Init1x1(x, y, w, h);
        Init2x2(x, y, w, h);
        Init3x3(x, y, w, h);
        Init4x4(x, y, w, h);
    }
    
    protected void Initialize32Channels(int x, int y, int w, int h) {
        
        Init1x1(x, y, w, h);
        Init2x2(x, y, w, h);
        Init3x3(x, y, w, h);
        Init4x4(x, y, w, h);
    }
    
    
    public void next1x1Visual() {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        nextVisual(app.getPreference().getDivide(), 1);

        sendMessageForNextVisual();
    }
    
    public void next2x2Visual() {
        Log.d(TAG, "[next2x2Visual]");
        /*Andi002+ S outofmemory error avoidance*/
    	try{
            DVRApplication app = (DVRApplication) mContext.getApplication();
	        int videoChbits = app.getPreference().getVideoChbits();
	        
	        nextVisual(app.getPreference().getDivide(), 4);
	
	        if (videoChbits == app.getPreference().getVideoChbits()) {
	            Log.d(TAG, "[next2x2Visual] =__=");
                return;
            }
	        
	        sendMessageForNextVisual();
    	}catch(OutOfMemoryError e){
    		Log.e(TAG, "Entering OutOfMemory Error");
    	}
        /*Andi002+ E outofmemory error avoidance*/
    	
    }
    
    public void next3x3Visual() {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        int videoChbits = app.getPreference().getVideoChbits();
        
        nextVisual(app.getPreference().getDivide(), 9);

        if (videoChbits == app.getPreference().getVideoChbits())
            return;

        sendMessageForNextVisual();
    }
    
    public void next4x4Visual() {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        int videoChbits = app.getPreference().getVideoChbits();
        
        nextVisual(app.getPreference().getDivide(), 16);
        
        if (videoChbits == app.getPreference().getVideoChbits())
            return;

        sendMessageForNextVisual();
    }
    
    public void next1x1Visual(int visualID) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        int videoChbits = app.getPreference().getVideoChbits();

        if (visualID >= m1x1Visual.length)
            visualID = 0;
        else if (visualID < 0)
            visualID = m1x1Visual.length - 1;

        app.getPreference().setDivide(1);
        app.getPreference().setVideoChbits(getVideoChbits(1, visualID));
        if (app.getPreference().getIsAutoAudio()) {
            this.setAudioChbits(1, visualID);
        }
        app.getPreference().setVisualID(visualID);

        if (videoChbits == app.getPreference().getVideoChbits())
            return;

        // view has no channel
        if (m1x1Visual[app.getPreference().getVisualID()].Views()[0].Channel() < 0)
            return;

        sendMessageForNextVisual();
    }
    
    public void next2x2Visual(int visualID) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        int videoChbits = app.getPreference().getVideoChbits();
        
        if (visualID >= m2x2Visual.length)
            visualID = 0;
        else if (visualID < 0)
            visualID = m2x2Visual.length -1;

        app.getPreference().setDivide(4);
        app.getPreference().setVideoChbits(getVideoChbits(4, visualID));
        if (app.getPreference().getIsAutoAudio()) {
            this.setAudioChbits(4, visualID);
        }
        app.getPreference().setVisualID(visualID);
        
//        if (videoChbits == app.getPreference().getVideoChbits())
//            return;
        
        sendMessageForNextVisual();
    }
    
    public void next3x3Visual(int visualID) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        int videoChbits = app.getPreference().getVideoChbits();
        
        if (visualID >= m3x3Visual.length)
            visualID = 0;
        else if (visualID < 0)
            visualID = m3x3Visual.length -1;
        
        app.getPreference().setDivide(9);
        app.getPreference().setVideoChbits(getVideoChbits(9, visualID));
        if (app.getPreference().getIsAutoAudio()) {
            this.setAudioChbits(9, visualID);
        }
        app.getPreference().setVisualID(visualID);
        
//        if (videoChbits == app.getPreference().getVideoChbits())
//            return;
        
        sendMessageForNextVisual();
    }
    
    public void next4x4Visual(int visualID) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        int videoChbits = app.getPreference().getVideoChbits();
        
        if (visualID >= m4x4Visual.length)
            visualID = 0;
        else if (visualID < 0)
            visualID = m4x4Visual.length -1;
        
        app.getPreference().setDivide(16);
        app.getPreference().setVideoChbits(getVideoChbits(16, visualID));
        if (app.getPreference().getIsAutoAudio()) {
            this.setAudioChbits(16, visualID);
        }
        app.getPreference().setVisualID(visualID);
        
//        if (videoChbits == app.getPreference().getVideoChbits())
//            return;
        
        sendMessageForNextVisual();
    }

    public void enableChannelSound(int visualID) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        app.getPreference().setAutoAudio(false);
        app.getPreference().setMuted(false);
        this.setAudioChbits(app.getPreference().getDivide(), visualID);
        sendMessageForNextVisual(Meta.ENABLE_CHANNEL_SOUND);
    }

    public void enableAutoChannelSound() {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        app.getPreference().setAutoAudio(true);
        app.getPreference().setMuted(false);
        this.setAudioChbits(app.getPreference().getDivide(), app.getPreference().getVisualID());
        sendMessageForNextVisual(Meta.ENABLE_AUTO_CHANNEL_SOUND);
    }

    public void muteChannelSound() {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        app.getPreference().setAutoAudio(false);
        app.getPreference().setMuted(true);
        app.getPreference().setAudioChBits(0);
        sendMessageForNextVisual(Meta.MUTE_CHANNEL_SOUND);
    }

    protected void nextVisual(int oldDivide, int newDivide) {
        synchronized(this) {
            DVRApplication app = (DVRApplication) mContext.getApplication();
            int visualID  = app.getPreference().getVisualID();

            Visual[] newVisual = null;
            Visual[] oldVisual = null;

            switch (newDivide) {
                case 1:
                    newVisual = m1x1Visual;
                    break;
                case 4:
                    newVisual = m2x2Visual;
                    break;
                case 9:
                    newVisual = m3x3Visual;
                    break;
                case 16:
                    newVisual = m4x4Visual;
                    break;
                /*Andi139+ S anti crash*/
                default:
                    newVisual = m4x4Visual;
                    break;
                /*Andi139+ E anti crash*/
            }
            
            switch (oldDivide) {
                case 1:
                    oldVisual = m1x1Visual;
                    break;
                case 4:
                    oldVisual = m2x2Visual;
                    break;
                case 9:
                    oldVisual = m3x3Visual;
                    break;
                case 16:
                    oldVisual = m4x4Visual;
                    break;
                /*Andi139+ S anti crash*/
                default:
                    newVisual = m4x4Visual;
                    break;
                /*Andi139+ E anti crash*/
            }
            
            int id = 0;
            if (oldDivide == newDivide) {
                    
                int value = (int) Math.ceil((double) mChannels / (double) oldDivide);
                    
                id = (++visualID) % value;
                if (id >= newVisual.length)
                    id = 0;
            }
            else {
                int start = oldVisual[visualID].Views()[0].Channel();

                for (int i = 0; i < newVisual.length; i++) {

                    int length = newVisual[i].Views().length;
                    
                    int last = length - 1;
                    for (; last >=0; last--) {
                        if (newVisual[i].Views()[last].Channel() >= 0) {
                            length = last + 1;
                            break;
                        }
                    }

                    int begin = newVisual[i].Views()[0].Channel();
                    int end   = newVisual[i].Views()[length-1].Channel();

                    if (start >= begin && start <= end) {
                        id = i;
                        break;
                    }
                }
            }
            app.getPreference().setDivide(newDivide);
            app.getPreference().setVideoChbits(getVideoChbits(newDivide, id));
            if (app.getPreference().getIsAutoAudio()) {
                this.setAudioChbits(newDivide, id);
            }
            app.getPreference().setVisualID(id);
        }
    }
    
    protected void sendMessageForNextVisual() {
        this.sendMessageForNextVisual(null);
    }

    protected void sendMessageForNextVisual(String action) {
        DVRApplication app = (DVRApplication) mContext.getApplication();
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
        msg.arg1 = app.getPreference().getVideoChbits();
//        msg.arg2 = (app.getPreference().getDivide() == 1) ? app.getPreference().getVideoChbits(): 0;
        msg.arg2 = app.getPreference().getAudioChBits();
        Bundle bundle = new Bundle();
        bundle.putBoolean(Meta.IS_STREAM_PAUSE_KEY, RemoteDVRActivity.isStreamPause);
        msg.setData(bundle);
        if (action != null) {
            msg.obj = action;
        }
        DVRApplication mApp = (DVRApplication) mContext.getApplication();
        mApp.getEvent().sendMessage(msg);
    }
    
    public int getVideoChbits(int divide, int visualID) {
        synchronized(this) {
            View[] view = getView(divide, visualID);
            if (view == null)
                Log.e(TAG, "-_-");

            int videoChbits = 0;
            for (int i = 0; i < view.length; i++)
            {
                if (view[i].Channel() >= mChannels)
                    break;
                videoChbits |= (1 << view[i].Channel());
            }
            return videoChbits;
        }
    }

    public void setAudioChbits(int divide, int visualID) {
        synchronized(this) {
            int audioChbits = 0;
            DVRApplication app = (DVRApplication) mContext.getApplication();
            if (app.getPreference().getIsAutoAudio()) {
                switch (divide) {
                    case 1:
                        audioChbits = (int) Math.pow(2, visualID);
                        break;
                    case 4:
                    case 9:
                    case 16:
                        audioChbits = 0;
//                        for (int i = divide * visualID; i < divide * visualID + divide; i++) {
//                            audioChbits += (int) Math.pow(2, i);
//                        }
                        break;
                }
            }
            else {
                audioChbits = (int) Math.pow(2, visualID);
            }

            app.getPreference().setAudioChBits(audioChbits);
        }
    }

    public View[] getView() {
        synchronized(this) {
            DVRApplication app = (DVRApplication) mContext.getApplication();
            switch (app.getPreference().getDivide()) {
                case 1:
                    //Andi122- GCM
                    //return m1x1Visual[mPreference.getVisualID()].Views();
                    //Andi122+ GCM
                    return (app.getPreference().getVisualID() < m1x1Visual.length) ? m1x1Visual[app.getPreference().getVisualID()].Views() : (m1x1Visual.length > 0) ? m1x1Visual[0].Views() : null;
                case 4:
                    //Andi122- GCM
                    //return m2x2Visual[mPreference.getVisualID()].Views();
                    //Andi122+ GCM
                    return (app.getPreference().getVisualID() < m2x2Visual.length) ? m2x2Visual[app.getPreference().getVisualID()].Views() : (m2x2Visual.length > 0) ? m2x2Visual[0].Views() : null;
                case 9:
                    //Andi122- GCM
                    //return m3x3Visual[mPreference.getVisualID()].Views();
                    //Andi122+ GCM
                    return (app.getPreference().getVisualID() < m3x3Visual.length) ? m3x3Visual[app.getPreference().getVisualID()].Views() : (m3x3Visual.length > 0) ? m3x3Visual[0].Views() : null;
                case 16:
                    //Andi122- GCM
                    //return m4x4Visual[mPreference.getVisualID()].Views();
                    //Andi122+ GCM
                    return (app.getPreference().getVisualID() < m4x4Visual.length) ? m4x4Visual[app.getPreference().getVisualID()].Views() : (m4x4Visual.length > 0) ? m4x4Visual[0].Views() : null;
            }
            Log.e(TAG, "getView is null, divide=" + app.getPreference().getDivide());
            return null;
        }
    }


    public View[] getView(int divide, int visualID) {
        synchronized(this) {
            switch (divide) {
            case 1:
                return m1x1Visual[visualID].Views();
            case 4:
                return m2x2Visual[visualID].Views();
            case 9:
                return m3x3Visual[visualID].Views();
            case 16:
                return m4x4Visual[visualID].Views();
            }
            Log.e(TAG, "getView is null, divide=" + divide
                    + ", visualID=" + visualID);
            return null;
        }
        
    }
    
    public Visual getVisual() {

        synchronized(this) {

        	//Andi005!! todo... crash avoidance
        	/*switch (mPreference.getDivide()) {
            case 1:
                return m1x1Visual[mPreference.getVisualID()];
            case 4:
                return m2x2Visual[mPreference.getVisualID()];
            case 8:
            case 9:
                return m3x3Visual[mPreference.getVisualID()];
            case 16:
                return m4x4Visual[mPreference.getVisualID()];
            }
            
            Log.e(TAG, "getVisual is null, divide=" + mPreference.getDivide());
            return null;
        }*/
            DVRApplication app = (DVRApplication) mContext.getApplication();
        	try{
                while (true) {

                    if (1 == app.getPreference().getDivide() && m1x1Visual != null) {
                        return m1x1Visual[app.getPreference().getVisualID()];
                    }
                    else if ( 4 == app.getPreference().getDivide() && m2x2Visual != null){
                        return m2x2Visual[app.getPreference().getVisualID()];
                    }
                    else if ( (8 == app.getPreference().getDivide() || 9 == app.getPreference().getDivide()) && m3x3Visual != null){
                        return m3x3Visual[app.getPreference().getVisualID()];
                    }
                    else if ( 16 == app.getPreference().getDivide() && m4x4Visual != null){
                        return m4x4Visual[app.getPreference().getVisualID()];
                    }
                    Thread.sleep(100);
                }
        	}
        	catch (Exception e){
        	}
            
            Log.e(TAG, "getVisual is null, divide=" + app.getPreference().getDivide());
            return null;
        }
    }

    public int getChannels() {
        
        return mChannels;
    }
}
