package remotedvr.swiftconnection.Native;

import android.app.ProgressDialog;
import android.content.res.AssetManager;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.icatchinc.dvr.library.R;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileFilter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import remotedvr.swiftconnection.Native.LibMedia.MediaDispatcher;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel.PeerChannel;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.dvr.DVRApplication;


public class DisplayActivity extends BaseNotificationActivity {
    
    protected static final String TAG = "__DisplayActivity__";

    public Handler         mHandler;

    ProgressDialog            mProgressDialog;

    boolean                   mPreparing = false;
    
    //andi102+ solve orientation bug
    boolean                   mConnected = false;
    ////////////// Activity ////////////////////////////

    @Override
    public void onPause() {
        super.onPause();
        
        if (mProgressDialog != null && mProgressDialog.isShowing())
            mProgressDialog.dismiss();
    }
    
    /////////////////////////////////////////////////////

    /*andi102+ S solve orientation bug*/
    protected boolean IsConnected () {
        return mConnected;
    }
    
    protected void SetConnected(boolean value) {
        synchronized (this) {
        	mConnected = value;
        }
    }
    /*andi102+ E solve orientation bug*/
    
    public boolean Preparing () {
        return mPreparing;
    }
    
    protected void SetPreparing(boolean value) {
        synchronized (this) {
            mPreparing = value;
        }
    }
    
    public void ShowDialog(int resid) {
        try{
	        mProgressDialog = new ProgressDialog(this);
	        mProgressDialog.setMessage(getResources().getString(resid));
	        mProgressDialog.show();
        }
        catch(Exception e){
        	Log.e(TAG, "CANNOT SHOW DIALOG");
        	return;
        }
    }

    public void ShowDialog(int titleResId, int messageResId) {
        try{
            mProgressDialog = new ProgressDialog(this);
            mProgressDialog.setTitle(getResources().getString(titleResId));
            mProgressDialog.setMessage(getResources().getString(messageResId));
            mProgressDialog.show();
        }
        catch(Exception e){
            Log.e(TAG, "CANNOT SHOW DIALOG");
            return;
        }
    }
    
    public void DismissDialog() {

        if (mProgressDialog == null)
            return;
        
        mProgressDialog.dismiss();
        mProgressDialog = null;
    }
    
    public void SetDialogMessage(int resid) {
        
        if (mProgressDialog == null)
            return;
        mProgressDialog.setMessage(getResources().getString(resid));
    }

    /*andi112+ S ptz set go 127 for UTC enter*/
    public void goPTZForUTC() {
        Log.i(TAG, "goPTZForUTC, Do Nothing");
    }
    /*andi112+ E ptz set go 127 for UTC enter*/
    ///////////////////// Visual ///////////////////////////////
    
        
    public void gotoNextVisual(int divide, int viasulID) {
        Log.i(TAG, "gotoNextVisual, do nothing");
    }
    
    public void gotoNextVisual(int divide) {
        
        Log.i(TAG, "gotoNextVisual, do nothing");
    }

    public int getNextDivide() {
        Log.i(TAG, "getNextDivide, do nothing");
        return -1;
    }
    
    public int getOnTouchChannel(int x, int y) {
        
        Log.i(TAG, "getOnTouchChannel, do nothing");
        return -1;
    }

    protected String getChannelName(int divide, int visualID) {
        try {
            DVRApplication app = (DVRApplication) getApplication();
            Peer peer = app.getPeer();
            if (peer == null) {
                Log.e(TAG, "[getChannelName] app or peer is NULL");
                return "";
            }

            PeerChannel[] channels = peer.getChannels();
            if (channels == null) {
                Log.e(TAG, "[getChannelName] PeerChannels are NULL");
                return "";
            }

            if (divide == 1 && channels.length > visualID) {
                PeerChannel ch = channels[visualID];

                return (ch != null)
                        ? ch.getName()
                        : getString(getResources().getIdentifier(String.format("CH%2d", visualID), "string", getPackageName()));

            } else if (divide == 4) {
                return getResources().getString(R.string._2x2_ch0 + visualID);
            } else if (divide == 9) {
                return (channels.length == 9)
                        ? getResources().getString(R.string._3x3_9ch_ch0)
                        : getResources().getString(R.string._3x3_ch0 + visualID);
            } else if (divide == 16) {
                return getResources().getString(R.string._4x4_ch0 + visualID);
            }

            Log.e(TAG, "[getChannelName]  unsupported multi-divide: " + divide);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    ///////////////////////////////////////////////////////////

    public void sendUIMessage(int what, int arg1) {
        Message msg = Message.obtain();
        msg.what = what;
        msg.arg1 = arg1;
        mHandler.sendMessage(msg);
    }
    
    public void sendUIMessage(int what) {
        Message msg = Message.obtain();
        msg.what = what;
        mHandler.sendMessage(msg);
    }
    
    public void sendUIMessage(Message msg) {
        mHandler.sendMessage(msg);
    }
    
    /////////////////////////////////////////////////////////////

//    public MediaDispatcher getMeidaDispatcher() {
//        return mDispatcher;
//    }
    
    public Handler getHandler() {
        return mHandler;
    }

//     public PeerStream getStream() {
//         return mStream;
//     }

    ///////////// Peer /////////////
     
    public boolean PeerNativeObjectInitialize(boolean doCreate, boolean fromPlayingModeRelease, boolean isPlayingMode) {
        return true;
    }

    public void PeerNativeObjectRelease() {
        
    }

    public static final int VISUALS_INIT                              = 0x1010;
    
    public static final int CHANNELNAME_SET                           = 0x00a1;
    public static final int PANEL_INIT                                = 0x00a2;

    //////////////////////////////////////////////////////////////
    ///////////////////////// Screenshot /////////////////////////
    //////////////////////////////////////////////////////////////

    /* Andi001+ S Init Screenshot */
    /* Andi001+ S screenshot config handler */
    public ICatchScreenshotConfig m_screenshotConf; // /screenshot config structure
    public int m_nClickThreshold = 0; // /click threshold
    public long m_nPreviousTime = 0; // /previous tick
    public int m_nAnimDuration = 0; // /snapshot duration
    private static final String m_sConfigFileName = "screenshot_config.xml"; // /define config file name

    /* Andi001+ E screenshot config handler */
    protected void InitScreenshot() {
        try {
            m_screenshotConf = new ICatchScreenshotConfig();
            // read config file
            // Load XML for parsing.
            AssetManager assetManager = getAssets();
            InputStream inputStream = null;
            try {
                inputStream = assetManager.open(m_sConfigFileName);
            } catch (IOException e) {
                Log.e(TAG, e.getMessage() + " not found");
            }

            // init the xml parser
            XmlPullParserFactory xmlparser = XmlPullParserFactory.newInstance();
            xmlparser.setNamespaceAware(true);
            XmlPullParser xpp = xmlparser.newPullParser();

            // bind input with parser
            xpp.setInput(inputStream, null);

            // parsing... loop
            int eventType = xpp.getEventType();
            String sToken = "";
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_DOCUMENT) {
//                    Log.i("Start document ", "start");
                } else if (eventType == XmlPullParser.START_TAG) {
//                    Log.i("Start tag ", xpp.getName());
                    sToken = xpp.getName();
                } else if (eventType == XmlPullParser.END_TAG) {
//                    Log.i("End tag ", xpp.getName());
                    sToken = "";
                } else if (eventType == XmlPullParser.TEXT) {
//                    Log.i("Content ", xpp.getText());

                    // same
                    if (0 == sToken.compareTo("ScreenshotName")) {
                        m_screenshotConf.m_sFileName = xpp.getText();
                    } else if (0 == sToken.compareTo("ScreenshotExt")) {
                        m_screenshotConf.m_sFileExt = xpp.getText();
                    } else if (0 == sToken.compareTo("ScreenshotQual")) {
                        m_screenshotConf.m_nFileCompression = Integer.parseInt(xpp.getText());
                    } else if (0 == sToken.compareTo("ScreenshotDir")) {
                        m_screenshotConf.m_sFileDir = xpp.getText();
                    } else if (0 == sToken.compareTo("ScreenshotSubDir")) {
                        m_screenshotConf.m_sFileSubDir = xpp.getText();
                    } else if (0 == sToken
                            .compareTo("ScreenshotClickThreshold")) {
                        m_nClickThreshold = Integer.parseInt(xpp.getText());
                    } else if (0 == sToken.compareTo("ScreenshotAnimDuration")) {
                        m_nAnimDuration = Integer.parseInt(xpp.getText());
                    } else {
                        //Log.w(TAG, "unrecognized xml token : "+xpp.getText());
                    }
                }
                // next token
                eventType = xpp.next();
            }

            // NUMBER
            // screenshot directory
            File fl;
            if (0 == m_screenshotConf.m_sFileDir.compareTo("Ext")) {
                fl = new File(Environment.getExternalStorageDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
            } else if (0 == m_screenshotConf.m_sFileDir.compareTo("Root")) {
                fl = new File(Environment.getRootDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
            } else if (0 == m_screenshotConf.m_sFileDir.compareTo("Data")) {
                fl = new File(Environment.getDataDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
            } else if (0 == m_screenshotConf.m_sFileDir.compareTo("Pic")) {
                fl = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/" + m_screenshotConf.m_sFileSubDir);
            } else {
                fl = new File(Environment.getExternalStorageDirectory() + "/" + m_screenshotConf.m_sFileSubDir);
            }
            // anti bug
            fl.mkdirs();

            // get last file modified on screenshot dir
            File[] files = fl.listFiles(new FileFilter() {
                public boolean accept(File file) {
                    return file.isFile();
                }
            });
            if (null == files) return;

            long lastMod = Long.MIN_VALUE;
            File choice = null;
            for (File file : files) {
                if (file.lastModified() > lastMod) {
                    choice = file;
                    lastMod = file.lastModified();
                }
            }

            // if at least has 1 screenshot
            if (null != choice) {
                // get the number from the last modified file name
                String fileNumber = choice.getName();
                fileNumber = fileNumber.replaceAll("\\D+", "");
                // Andi034 + fix error
                try {
                    m_screenshotConf.m_nFileNumber = Integer.parseInt(fileNumber) + 1;
                } catch (Exception e) {
                    m_screenshotConf.m_nFileNumber = 0;
                    e.printStackTrace();
                }
            } else {
                m_screenshotConf.m_nFileNumber = 0;
            }
        } catch (FileNotFoundException e) {
            Log.e(TAG, e.getMessage());
        } catch (XmlPullParserException e) {
            Log.e(TAG, e.getMessage());
        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }
    /* Andi001+ E Init Screenshot */

}
