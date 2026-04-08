package remotedvr.swiftconnection.dvr;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PointF;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.FirebaseApp;
import com.icatchinc.dvr.library.R;
import com.tutk.IOTC.P2PTunnelAPIs;
import com.tutk.IOTC.sP2PTunnelSessionInfo;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import pub.devrel.easypermissions.AppSettingsDialog;
import pub.devrel.easypermissions.EasyPermissions;
import remotedvr.swiftconnection.AudioRender;
import remotedvr.swiftconnection.Beans.BackupInfo;
import remotedvr.swiftconnection.Beans.LogInfo;
import remotedvr.swiftconnection.GLPanel;
import remotedvr.swiftconnection.GLTouchGestureListener;
import remotedvr.swiftconnection.Meta;
import remotedvr.swiftconnection.Native.DisplayActivity;
import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.Native.INotification;
import remotedvr.swiftconnection.Native.LibMedia.MediaDispatcher;
import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel.PeerChannel;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ErrorOccurredEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.VideoLossChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.VideoMotionChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.IO.PeerPTZ;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.PeerLog;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.LogList.Type.LogType;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream.PeerStream;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;
import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeSpan;
import remotedvr.swiftconnection.Native.PushNotificationWatchType;
import remotedvr.swiftconnection.p2p.IP2PApi;
import remotedvr.swiftconnection.p2p.P2PApi;
import remotedvr.swiftconnection.p2p.P2PRobot;
import remotedvr.swiftconnection.push.FCMPush;
import remotedvr.swiftconnection.push.PushMan;
import remotedvr.swiftconnection.push.PushRobot;
import remotedvr.swiftconnection.push.PushType;

public abstract class RemoteDVRActivity extends DisplayActivity implements EasyPermissions.PermissionCallbacks {
    public static PushMan pushMan = null;

    public static String app_label = null;

    public static int request_post_notification = 0;
    public static Activity remoteDVRActivity;
    public static Handler Permission_Handler;

    public static final String TAG = "__RemoteDVRActivity__";
    public static final String POST_NOTIFICATIONS="android.permission.POST_NOTIFICATIONS";

    public static final String ACCESS_MEDIA_LOCATION="android.permission.ACCESS_MEDIA_LOCATION";


    private final static int REQUEST_RW_EXTERNAL_STORAGE = 0xa;

    private final static int REQUEST_READ_MEDIA = 0xb;
    private final static int REQUEST_ACCESS_MEDIA_LOCATION = 0xC;

    private final static int REQUEST_POST_NOTIFICATIONS = 0xd;

    private final static int REQUEST_APP_PERMISSIONS = 0XE;

    public static String[] storge_permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    public static String[] storge_permissions_33= {
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_VIDEO
    };

    public static ArrayList<String> app_permissions_array = new ArrayList<String>();

    public static String[] permissions() {
        String[] p;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            p = storge_permissions_33;
        } else {
            p = storge_permissions;
        }
        return p;
    }

    static ADPCMAudioEncoder AAE;
    static boolean mIsPushNotificationSupported = false;
    static boolean mIsPushNotificationRegistered = false;
    private boolean m_asycReleasing = false;
    private boolean m_statusIconNormal = true;
    static boolean mHasRelayPemission = false;
    static boolean mIsVirtualControlSupported = false;
    static boolean mIsPushSchudulingSupported = false;
    static boolean mIsAdvanceRelayControlSupported = false;
    boolean mPeerError = false;
    public int mStreamActive = 0;
    public boolean m_ptzEnabled = false;
    public int mAvailablePresetLength = -1;

    // Andi043+ crash avoidance
    public boolean m_bTwoWayActive = false;

    // Andi010 zoom behaviour
    boolean m_bFromZoomMode = false;

    /* Andi015+ S Check Connection is WIFI or 3G */
    private Bundle m_bBundle;
    private Bundle m_Bundle;
    private int m_nNotif;
    private boolean m_bIsInit = false;

    /* andi097+ S TUTK on JAVA */
    private boolean m_isP2PConnection = false;
    static private P2PRobot m_p2pRobot = null;
    /* andi097+ E TUTK on JAVA */

    //andi105+ quit because of pause
    static public boolean m_bIsTempPaused = false;

    static public boolean isShowingPtz = false;
    static public boolean isShowingRelay = false;
    static public boolean isStreamPause = false;
    static public boolean isTemporaryStreamPause = false;

    public GLPanel mGLView = null;
    public int mChannelDivide = Meta.MAX_DIVIDE_AMOUNT;
    static public int mChannelVisualId = 0;

    static protected PeerPTZ mPTZ = null;

    static protected PeerLog[] mLogs = null;
    static public HashMap<Integer, LogInfo> mLogInfoHashMap = new HashMap<>();

    /* Start for Playing Mode */
//    public Preference mPreferenceForPlayingMode;
    static public PeerStream mStreamForPlayingMode;
    static public MediaDispatcher mDispatcherForPlayingMode = null;
    static public AudioRender mAudioRenderForPlayingMode = null;
    static public boolean isPlayingMode = false;
    // Bug fix: rapid LIVE<->playback toggle caused native SIGSEGV in
    // libpeersdk-jni.so (JPeerStream::OnVideoArrived -> PeerStream::Pause ->
    // SSL_shutdown) because a video-arrived callback fired on a stream that
    // was being torn down. sPlaybackReleasing gates the callback's pause()
    // re-entry; sLastToggleTs throttles user-driven toggles to >=500ms.
    static public volatile boolean sPlaybackReleasing = false;
    static public volatile long sLastToggleTs = 0L;
    public static final long PLAYBACK_TOGGLE_COOLDOWN_MS = 500L;

    public static boolean canTogglePlaybackNow() {
        long now = android.os.SystemClock.elapsedRealtime();
        if (now - sLastToggleTs < PLAYBACK_TOGGLE_COOLDOWN_MS) {
            return false;
        }
        sLastToggleTs = now;
        return true;
    }
    static public boolean isEventPlayingMode = false;
    static public boolean isEventPlayingPlayingMode = false;
    public boolean m_bIsFirstFrame = false;
//    public int mChannelDivideForPlayingMode = 4;
//    public int mChannelVisualIdForPlayingMode = 0;

    // seek
    long mSeektimeValue = 0;
    boolean mSeeking = false;
    boolean mIsNotifyPlay = false;
    public boolean mAudioPlaying = false;
    static public DateTime mPlayTime;
    static public double mPlaySpeedForForward = 1.0;
    static public double mPlaySpeedForRewind = 1.0;
    static public String mPlaySpeedInString = "1.0x";
    //andi105+ playback -> back -> no live bug
    static private boolean m_stopping = false;
    /* End for Playing Mode */

    public BackupManager mBackupManager = null;
    public HashMap<Integer, BackupInfo> m_downloading_backups;
    public int m_selected_channel_bits;
    public int mCurrentYear = 0;
    public int mCurrentMonth = 0;
    public int mCurrentDay = 0;
    public int mCurrentHour = 0;
    public int mCurrentMinute = 0;
    public int mCurrentSecond = 0;

    // Spec 1.3.2: track last playback channel mask so we can detect a
    // channel switch during playback and re-seek back to the captured time.
    private int mLastPlaybackVideoMask = -1;
    private int mLastPlaybackAudioMask = -1;
    public int mEndYear = 0;
    public int mEndMonth = 0;
    public int mEndDay = 0;
    public int mEndHour = 0;
    public int mEndMinute = 0;
    public int mEndSecond = 0;

    public abstract void initializeGLView(int orientation, int channelDivide, int channelVisualId);

    public Runnable Permission_Checker = new Runnable() {
        @Override
        public void run() {
            try {
                if (request_post_notification == 0) {
                    requestNotificationPermission( remoteDVRActivity );
                    requestWriteExternalPermission( remoteDVRActivity );
                    request_post_notification = 1;
                }
                //requestAccessMediaLocationPermission( RemoteDVRActivity.this );
                //requestWriteExternalPermission( RemoteDVRActivity.this );

                /*
                while (!EasyPermissions.hasPermissions(RemoteDVRActivity.this ,  POST_NOTIFICATIONS)) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }*/

                if (request_post_notification > 0) {
                    if (EasyPermissions.hasPermissions( remoteDVRActivity, POST_NOTIFICATIONS )) {
                        try {
                            if ((pushMan == null) && ( request_post_notification < 2)) {
                                try {
                                    pushMan = PushRobot.NewInstance( RemoteDVRActivity.this, PushType.fromInteger( getResources().getInteger( R.integer.pushType ) ) );
                                    request_post_notification = 2;
                                } catch (Exception ex) {
                                    Log.e( TAG, ex.toString() );
                                    request_post_notification = 1;
                                }
                            }

                            if ((pushMan != null) && ( request_post_notification < 3)){
                                try{
                                    pushMan.register();
                                    request_post_notification = 3;
                                } catch (Exception ex) {
                                    Log.e( TAG, ex.toString() );
                                    request_post_notification = 2;
                                }
                            }
                        } catch (Exception ex) {
                            Log.e( TAG, ex.toString() );
                        }

                        if ( request_post_notification == 3) {
                            try {
                                IntentFilter intentFilter = new IntentFilter();
                                intentFilter.addAction( Meta.HANDLE_APP_ON_FOREGROUND );
                                intentFilter.addAction( Meta.HANDLE_APP_ON_BACKGROUND );
                                if (Objects.nonNull( FCMPush.m_receiver)) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        try {
                                            registerReceiver( FCMPush.m_receiver, intentFilter, Context.RECEIVER_NOT_EXPORTED );
                                            request_post_notification = 4;
                                        } catch (Exception ex) {
                                            Log.e( TAG, ex.toString());
                                            request_post_notification = 3;
                                        }
                                    } else {
                                        try {
                                            registerReceiver( FCMPush.m_receiver, intentFilter );
                                            request_post_notification = 4;
                                        } catch (Exception ex) {
                                            Log.e( TAG, ex.toString());
                                            request_post_notification = 3;
                                        }
                                    }
                                }
                            }catch (Exception ex) {
                                Log.e( TAG, ex.toString());
                                request_post_notification = 3;
                            }
                        }
                    }
                }

                //stopRepeatingTask();
            } catch (Exception e) {
                e.printStackTrace();
            }finally {
                // 100% guarantee that this always happens, even if
                // your update method throws an exception

                Permission_Handler.postDelayed(Permission_Checker, 2000);
            }
        }
    };

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        //if (permissions.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        switch (requestCode) {
            /*
            case remotedvr.swiftconnection.Meta.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_ON:
                if (permissions.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    mStreamPopup.DoTwoWayStart( MainActivity.this );
                }
                break;
            case remotedvr.swiftconnection.Meta.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_OFF:
                if (permissions.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mStreamPopup.DoTwoWayStop( MainActivity.this );
                }
                break;
*/

            case Meta.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_ON:
                try {
                    // crash avoidance
                    m_bTwoWayActive = true;
                    twoWayStart();
                    twoWaySend();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case Meta.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_OFF:
                try {
                    // crash avoidance
                    m_bTwoWayActive = false;
                    twoWayStop();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                break;
            case Meta.REQUEST_PERMISSION_WRITE_FILE_TO_STORAGE:
                DVRApplication mApp = (DVRApplication) this.getApplication();
                if (!mApp.m_bConnected || mGLView == null) {
                    return;
                }

                // call GLPanel's snapshot function
                if (mGLView != null) {
                    mGLView.DoSnapshot( m_screenshotConf );
                }
//                Bitmap screenShot = getScreenShotBitmap(mGLView);
//                storeImage(screenShot);
                break;
            case Meta.REQUEST_PERMISSION_WRITE_FILE_FOR_BACKUP:
                this.sendBroadcast( new Intent( Meta.HANDLE_DO_BACKUP ) );
                break;

            case REQUEST_RW_EXTERNAL_STORAGE:
                if (permissions.length > 0 && ((grantResults[0] != PackageManager.PERMISSION_GRANTED) || (grantResults[1] != PackageManager.PERMISSION_GRANTED))) {
                    //ActivityCompat.requestPermissions(RemoteDVRActivity.this, storge_permissions, REQUEST_RW_EXTERNAL_STORAGE);
                    EasyPermissions.onRequestPermissionsResult( requestCode, permissions, grantResults, remoteDVRActivity );
                } else {
                    requestAccessMediaLocationPermission( remoteDVRActivity );
                }
                break;
            case REQUEST_READ_MEDIA:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (permissions.length > 0 && ((grantResults[0] != PackageManager.PERMISSION_GRANTED) || (grantResults[1] != PackageManager.PERMISSION_GRANTED) || (grantResults[2] != PackageManager.PERMISSION_GRANTED))) {
                        //ActivityCompat.requestPermissions( RemoteDVRActivity.this, storge_permissions_33, REQUEST_READ_MEDIA );
                        EasyPermissions.onRequestPermissionsResult( requestCode, permissions, grantResults, remoteDVRActivity );
                    } else {
                        requestAccessMediaLocationPermission( remoteDVRActivity );
                    }
                }
                break;
            case REQUEST_ACCESS_MEDIA_LOCATION:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                    if (permissions.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        //ActivityCompat.requestPermissions( RemoteDVRActivity.this, new String[]{ACCESS_MEDIA_LOCATION}, REQUEST_ACCESS_MEDIA_LOCATION );
                        EasyPermissions.onRequestPermissionsResult( requestCode, permissions, grantResults, remoteDVRActivity );
                    }
                    else {
                        requestEXACT_ALARMPermission( RemoteDVRActivity.this );
                    }
                }
                break;
            case REQUEST_POST_NOTIFICATIONS:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (permissions.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        //ActivityCompat.requestPermissions( RemoteDVRActivity.this, new String[]{POST_NOTIFICATIONS}, REQUEST_POST_NOTIFICATIONS );
                        EasyPermissions.onRequestPermissionsResult( requestCode, permissions, grantResults, remoteDVRActivity );
                    } else {
                        requestWriteExternalPermission( remoteDVRActivity );
                    }
                }
                break;

            case REQUEST_APP_PERMISSIONS:
                int error = 0;
                if ((permissions.length > 0)) {
                    for (int zz = 0; zz < permissions.length; zz++) {
                        if ((grantResults[zz] != PackageManager.PERMISSION_GRANTED)) {
                            error++;
                        }
                    }
                    /*
                    if (error > 0) {
                        EasyPermissions.onRequestPermissionsResult( requestCode, permissions, grantResults, RemoteDVRActivity.this );
                    }
                    */
                } else {
                    error = 1;
                }
                break;
            //}

        }
        /*
        if (requestCode == PopupWindowStream.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_ON) {
            if (permissions.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                mStreamPopup.DoTwoWayStart(this);
            }
        } else if (requestCode == PopupWindowStream.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_OFF) {
            if (permissions.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                mStreamPopup.DoTwoWayStop(this);
            }
        }*/
    }
    public void startRepeatingTask() {
        try{
            Permission_Handler.postDelayed(Permission_Checker, 5000);
            //Permission_Checker.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        Log.e(TAG, "[onPermissionsGranted] :" + requestCode);
    }


    public void onPermissionsDenied(int requestCode, List<String> list) {
        if (EasyPermissions.somePermissionPermanentlyDenied(this, list)){
            new AppSettingsDialog.Builder(this).build().show();
        }
    }




    public void stopRepeatingTask() {
        Permission_Handler.removeCallbacks(Permission_Checker);
    }
    public static void requestEXACT_ALARMPermission(Activity activity) {
        AlarmManager alarmManager=(AlarmManager) remoteDVRActivity.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S_V2) {
            /*
            if (ContextCompat.checkSelfPermission( activity, ACCESS_MEDIA_LOCATION ) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions( activity, new String[]{ACCESS_MEDIA_LOCATION}, REQUEST_ACCESS_MEDIA_LOCATION );
            }
            */
            String[] EXACT_ALARM = new String[0];
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.S_V2) {

                EXACT_ALARM = new String[]{Manifest.permission.SCHEDULE_EXACT_ALARM};
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                EXACT_ALARM = new String[]{Manifest.permission.USE_EXACT_ALARM};
            }
            if (!alarmManager.canScheduleExactAlarms()){
                //if (!EasyPermissions.hasPermissions(activity,  EXACT_ALARM) || !alarmManager.canScheduleExactAlarms()){
                //EasyPermissions.requestPermissions(this, "未允許「" + app_label + "」 媒體庫相關權限，將使「" + app_label + "」無法正常運作，是否重新設定權限？" , REQUEST_ACCESS_MEDIA_LOCATION, new String[]{ACCESS_MEDIA_LOCATION});
                //EasyPermissions.requestPermissions(activity, "If the EXACT_ALARM permissions is not allowed, " + app_label + " will not work normally. Do you want to reset the permission ?" , REQUEST_EXACT_ALARM, EXACT_ALARM);

                Uri uri = Uri.parse( "package:" + remoteDVRActivity.getPackageName() );
                Intent intent = new Intent( Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, uri );
                activity.startActivity(intent);
/*
                    AlertDialog mExtraAlarmDialog;
                    AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                    builder.setMessage("Enable SCHEDULE_EXACT_ALARM permission");
                    builder.setPositiveButton("SCHEDULE_EXACT_ALARM permission ON", new DialogInterface.OnClickListener() {
                        Uri uri = Uri.parse("package:" + remoteDVRActivity.getPackageName());
                        Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, uri);
                        public void onClick(DialogInterface dialog, int which) {
                            request_post_notification = 6;
                            activity.startActivity(intent);
                        }
                    });
                    builder.setNegativeButton("SCHEDULE_EXACT_ALARM permission OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    });
                    mExtraAlarmDialog = builder.create();
                    mExtraAlarmDialog.setCancelable(false);
                    mExtraAlarmDialog.show();

 */

            }

            app_permissions_array.add("EXACT_ALARM");
        }
    }
    public static void requestAccessMediaLocationPermission(Activity activity) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            /*
            if (ContextCompat.checkSelfPermission( activity, ACCESS_MEDIA_LOCATION ) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions( activity, new String[]{ACCESS_MEDIA_LOCATION}, REQUEST_ACCESS_MEDIA_LOCATION );
            }
            */


            if (!EasyPermissions.hasPermissions(activity,  new String[]{ACCESS_MEDIA_LOCATION})){
                //EasyPermissions.requestPermissions(this, "未允許「" + app_label + "」 媒體庫相關權限，將使「" + app_label + "」無法正常運作，是否重新設定權限？" , REQUEST_ACCESS_MEDIA_LOCATION, new String[]{ACCESS_MEDIA_LOCATION});
                EasyPermissions.requestPermissions(activity, "If the ACCESS_MEDIA_LOCATION permissions is not allowed, " + app_label + " will not work normally. Do you want to reset the permission ?" , REQUEST_ACCESS_MEDIA_LOCATION, new String[]{ACCESS_MEDIA_LOCATION});
            }

            app_permissions_array.add("ACCESS_MEDIA_LOCATION");
        }
    }

    public static void requestWriteExternalPermission(Activity activity) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            /*
            if ((ContextCompat.checkSelfPermission( activity,
                    android.Manifest.permission.READ_MEDIA_IMAGES ) != PackageManager.PERMISSION_GRANTED) || (ContextCompat.checkSelfPermission( activity,
                    android.Manifest.permission.READ_MEDIA_AUDIO ) != PackageManager.PERMISSION_GRANTED) || (ContextCompat.checkSelfPermission( activity,
                    Manifest.permission.READ_MEDIA_VIDEO ) != PackageManager.PERMISSION_GRANTED)) {
                ActivityCompat.requestPermissions( activity, storge_permissions_33, REQUEST_READ_MEDIA );
            }*/

            if (!EasyPermissions.hasPermissions(activity,  storge_permissions_33)){
                //EasyPermissions.requestPermissions(this, "未允許「" + app_label + "」 媒體庫相關權限，將使「" + app_label + "」無法正常運作，是否重新設定權限？" , REQUEST_READ_MEDIA, storge_permissions_33);
                EasyPermissions.requestPermissions(activity, "If the ACCESS Photos and Video permissions is not allowed, " + app_label + " will not work normally. Do you want to reset the permission ?" , REQUEST_READ_MEDIA, storge_permissions_33);

            }
            app_permissions_array.add("READ_MEDIA_IMAGES");
            app_permissions_array.add("READ_MEDIA_AUDIO");
            app_permissions_array.add("READ_MEDIA_VIDEO");
        }
        else {
            /*
            if (ContextCompat.checkSelfPermission( activity, WRITE_EXTERNAL_STORAGE ) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(activity, storge_permissions, REQUEST_RW_EXTERNAL_STORAGE);


            }*/

            if (!EasyPermissions.hasPermissions(activity,  storge_permissions)){
//               EasyPermissions.requestPermissions(this, "未允許「" + app_label + "」 WRITE_EXTERNAL_STORAGE 權限，將使「" + app_label + "」無法正常運作，是否重新設定權限？" , REQUEST_RW_EXTERNAL_STORAGE, storge_permissions);
                EasyPermissions.requestPermissions(activity, "If the WRITE_EXTERNAL_STORAGE permissions is not allowed, " + app_label + " will not work normally. Do you want to reset the permission ?" , REQUEST_RW_EXTERNAL_STORAGE, storge_permissions);
            }
            app_permissions_array.add("WRITE_EXTERNAL_STORAGE");
        }
    }

    public static void requestNotificationPermission(Activity activity) {
        if (Objects.isNull( activity )){ return; }
        /*
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(activity, POST_NOTIFICATIONS) == PackageManager.PERMISSION_DENIED) {
                if (!ActivityCompat.shouldShowRequestPermissionRationale( activity, POST_NOTIFICATIONS)) {
                  enableNotification(activity);
                }else{
                    ActivityCompat.requestPermissions( activity,new String[]{POST_NOTIFICATIONS},100);
                }
            }
        } else {
            boolean enabled = NotificationManagerCompat.from(activity).areNotificationsEnabled();
            if (!enabled) {
                enableNotification(activity);
            }
        }
        }*/


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission( activity, POST_NOTIFICATIONS ) == PackageManager.PERMISSION_GRANTED) {
                if (!ActivityCompat.shouldShowRequestPermissionRationale( activity, POST_NOTIFICATIONS )) {
                    boolean enabled = NotificationManagerCompat.from( activity ).areNotificationsEnabled();
                    if (!enabled) {
                        enableNotification_33( activity );
                    }
                } else {
                    //ActivityCompat.requestPermissions( activity, new String[]{POST_NOTIFICATIONS}, REQUEST_POST_NOTIFICATIONS );
                    boolean enabled = NotificationManagerCompat.from(activity).areNotificationsEnabled();
                    if (!enabled) {
                        enableNotification_33(activity);
                    }
                }
            }else {
                //ActivityCompat.requestPermissions( activity, new String[]{POST_NOTIFICATIONS}, REQUEST_POST_NOTIFICATIONS );
                if (!EasyPermissions.hasPermissions(activity,  new String[]{POST_NOTIFICATIONS})){
//                    EasyPermissions.requestPermissions(this, "未允許「" + app_label + "」 推播 權限，將使「" + app_label + "」無法正常運作，是否重新設定權限？" , REQUEST_POST_NOTIFICATIONS, new String[]{POST_NOTIFICATIONS});
                    EasyPermissions.requestPermissions(activity, "If the POST_NOTIFICATIONS permissions is not allowed, " + app_label + " will not work normally. Do you want to reset the permission ?" , REQUEST_POST_NOTIFICATIONS, new String[]{POST_NOTIFICATIONS});
                }
            }
        }else {
            boolean enabled = NotificationManagerCompat.from(activity).areNotificationsEnabled();
            if (!enabled) {
                enableNotification_33(activity);
            }
        }
        app_permissions_array.add("POST_NOTIFICATIONS");
    }

    public static void enableNotification_33(Context context) {
        try {
            Intent intent = new Intent();
            intent.setAction( Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(Settings.EXTRA_APP_PACKAGE,context. getPackageName());
            intent.putExtra(Settings.EXTRA_CHANNEL_ID, context.getApplicationInfo().uid);
            intent.putExtra("app_package", context.getPackageName());
            intent.putExtra("app_uid", context.getApplicationInfo().uid);
            context.  startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Intent intent = new Intent();
            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri uri = Uri.fromParts("package",context. getPackageName(), null);
            intent.setData(uri);
            context. startActivity(intent);
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //FirebaseApp.initializeApp( RemoteDVRActivity.this );
        FirebaseApp.initializeApp(getBaseContext());

        remoteDVRActivity = RemoteDVRActivity.this;





        try {
            if (Objects.nonNull( FCMPush.m_receiver)) {
                unregisterReceiver( FCMPush.m_receiver );
            }


            if (Objects.isNull(pushMan)) {
                try {
                    pushMan = PushRobot.NewInstance( RemoteDVRActivity.this, PushType.fromInteger( getResources().getInteger( R.integer.pushType ) ) );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString() );
                }
            }

            if (Objects.nonNull(pushMan != null)) {
                try{
                    pushMan.register();
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString() );
                }
            }
        } catch (Exception ex) {
            Log.e( TAG, ex.toString() );
        } finally {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction( Meta.HANDLE_APP_ON_FOREGROUND );
            intentFilter.addAction( Meta.HANDLE_APP_ON_BACKGROUND );
            if (Objects.nonNull( FCMPush.m_receiver)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    try {
                        registerReceiver( FCMPush.m_receiver, intentFilter, Context.RECEIVER_NOT_EXPORTED );
                    } catch (Exception ex) {
                        Log.e( TAG, ex.toString());
                    }
                } else {
                    try {
                        registerReceiver( FCMPush.m_receiver, intentFilter );
                    } catch (Exception ex) {
                        Log.e( TAG, ex.toString());
                    }
                }
            }
        }

        MediaCodecList mediaCodecList = new MediaCodecList(MediaCodecList.ALL_CODECS);
        for (int i = 0; i < mediaCodecList.getCodecInfos().length; i++) {
            MediaCodecInfo theInfo = mediaCodecList.getCodecInfos()[i];
            if (theInfo.isEncoder()) {
                continue;
            }
            boolean isFindExynos = false;
            String[] types = theInfo.getSupportedTypes();
            for (String type : types) {
                if (type.equalsIgnoreCase("video/avc")
                        || type.equalsIgnoreCase("video/hevc")) {
                    if (theInfo.getName().contains("Exynos")) {
                        isFindExynos = true;
                        break;
                    }
                }
            }

            if (isFindExynos) {
                AppUtility.saveBooleanForNeedingFilterHardwareDecoding(this, true);
                AppUtility.saveBooleanForTryOpenHWdecoder(RemoteDVRActivity.this, false);
                break;
            }
        }
/*
        if (Objects.isNull( pushMan)) {
            //pushMan = PushRobot.NewInstance(this, PushType.fromInteger(getResources().getInteger(R.integer.pushType)));
            try {
                pushMan = PushRobot.NewInstance( this, Objects.requireNonNull( PushType.fromInteger( getResources().getInteger( R.integer.pushType ) ) ) );
            } catch (Exception ex) {
                Log.e( TAG, ex.toString() );
            }

        }

        if (Objects.nonNull( pushMan)){
            try{
              pushMan.register();
            }catch (Exception ex) {
               Log.e( TAG, ex.toString() );
            }
        }
*/
        DVRApplication mApp = (DVRApplication) this.getApplication();
        mApp.createPreference();

        this.initializeEvent();
        this.InitScreenshot();
        this.initializeStreamConfig();
        this.initializeGLView(this.getResources().getConfiguration().orientation, this.mChannelDivide, RemoteDVRActivity.mChannelVisualId);
//        this.InitScreenshot();

        // Andi015+ Check Connection is WIFI or 3G
        m_bIsInit = false;

        if (AAE == null)
        {
            AAE = new ADPCMAudioEncoder();
        }

        this.m_downloading_backups = new HashMap<>();
        this.mBackupManager = new BackupManager(this, this.m_downloading_backups);

        try {
            app_label = getResources().getString(
                    R.string.app_name);
        } catch (Exception  e) {
            e.printStackTrace();
        }
        Log.d(TAG, "App Label: " + app_label);

        Permission_Handler = new Handler();
        startRepeatingTask();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        try {
            this.initializeGLView(newConfig.orientation, this.mChannelDivide, RemoteDVRActivity.mChannelVisualId);
            DVRApplication mApp = (DVRApplication) this.getApplication();
            if (mApp.getPeer() == null) {
                Log.e(TAG, "[onConfigurationChanged] NO PEER !!!!");
                return;
            }

//            if (mApp.m_bConnected) {
//                mGLView.changeBackgroundColor(Color.TRANSPARENT);
//                if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
//                    mApp.getDispatcher().setVideoRender(mGLView.getRender());
//                } else {
//                    mDispatcherForPlayingMode.setVideoRender(mGLView.getRender());
//                }
//            }

            if (m_bFromZoomMode) {
                m_bFromZoomMode = false;
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR);
            }
        } catch (Exception e) {
            Log.e(TAG, "init main entering catch");
            e.printStackTrace();

        }
    }

    @Override
    public void onResume() {
        super.onResume();

        m_asycReleasing = false;
        m_bIsInit = false; // FIXME: check Connection is WIFI or 3G ???


        Intent intent = getIntent();
        if (intent == null || Intent.ACTION_MAIN.equals(getIntent().getAction())) {
            Log.e(TAG, "[onResume] intent is NULL");
            return;
        }

        DVRApplication mApp = (DVRApplication) this.getApplication();

        try {
            if (mApp.getAudioRender() != null && mAudioPlaying)
                mApp.getAudioRender().play();
        } catch (Exception e) {
            // need to alert notification init audio failed
            e.printStackTrace();
        }

        try {
            if (mApp.m_bErrOccurred) {
                mApp.m_bErrOccurred = false;
                initializeEvent();
            } else if (mApp.getEvent() == null) {
                initializeEvent();
            }

            int id = intent.getIntExtra(DisplayActivity.NotificationId, -1);
            Log.i(TAG, DisplayActivity.NotificationId + "=" + id);


            if (intent.getBooleanExtra(INotification.NotificationFinish, false) && mHasNotification) {
                Log.w(TAG, "Finish application due to peer error!!!!!!!!!!!!");
                // back to login when peer error
                this.setGotoLoginPage(false);
                this.sendBroadcast(new Intent(Meta.DISCONNECTED_DVR_ACTION));
            }

            //
            // normal connection
            //
            if (id < 0) {
                // reconnect only for IP/DNS
                if (intent.getBooleanExtra(INotification.NotificationReconnect, false) && !m_isP2PConnection) {
                    SetPreparing(true);
                    Log.d(TAG, "[onResume] rc:reconnect");
                    connectToDvr(intent.getExtras(), intent.getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null), false);
                    return;
                }

                if (intent.getBooleanExtra(INotification.NotificationFromPeerError, false)) {
                    if (intent.getBooleanExtra(INotification.NotificationFromCloud, false)) {
                        //Andi127+ solve crash if push enter when preparing
                        if (mApp.m_bConnected && !Preparing()) {
                            onNotificationConfirm(intent, this, RemoteDVRActivity.class);
                        }
                    } else { // if error occurred need to reconnect
                        Log.d(TAG, "[onResume] rc:error");
                        SetPreparing(true);
                        connectToDvr(intent.getExtras(), intent.getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null), false);
                    }
                    return;
                }

                if (null == mApp.mStream && null != m_Bundle && !Preparing()) {
                    Log.d(TAG, "[onResume] rc:stream_null");
                    SetPreparing(true);
                    connectToDvr(intent.getExtras(), intent.getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null), false);
                }

                this.resetStreamView(RemoteDVRActivity.isStreamPause);

                // normal connect, has no notification.
                Log.w(TAG, "[onResume] Normal connect, has no notification");
                return;
            }


            //
            // notification connection
            //
            this.setGotoLoginPage(false);
            boolean launchedFromHistory = ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0);
            if (launchedFromHistory) {
                // Launching "recent" task by LONG press HOME button will get the same instant as the previous
                // existed activity received but not create new one, and we have to avoid to consume the old instant.

                //Log.i(TAG, "launched from history, the notification has consumed");
                return;
            }

            String sender = intent.getStringExtra(DisplayActivity.NotificationSender);

            if (mApp.getPeer() == null && !Preparing()) {
                Log.d(TAG, "[onResume] rc:notification");
                SetPreparing(true);
                connectToDvr(intent.getExtras(), PushNotificationWatchType.Type_Play, false);

            } else if (sender != null && sender.length() > 0) {
                // RemoteDVRActivity isn't at top (the top is sender)
                Log.d(TAG, "[onResume] doNotification");
                doNotification(intent);
            } else {
                // RemoteDVRActivity is at top,
                // pop-up confirmed dialog to play notification
                // Log.i(TAG, "notification from notification bar");

                // solve crash if push enter when preparing
                if (mApp.m_bConnected && !Preparing()) {
                    Log.d(TAG, "[onResume] onNotificationConfirm");
                    onNotificationConfirm(intent, this, RemoteDVRActivity.class);
                }

                // has consumed the notification
                setIntent(new Intent());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPause() {
        Log.d(TAG, "[onPause]");
        super.onPause();

        DVRApplication mApp = (DVRApplication) this.getApplication();
        // pause live stream
        this.pauseStreamView(true, null);

        if (m_bTwoWayActive) {
            Message msg = Message.obtain();
            msg.what = Event.TWOWAY_STOP;
            msg.arg1 = 0;
            mApp.getEvent().sendMessage(msg);
        }

        if (mApp.getAudioRender() != null)
            mApp.getAudioRender().pause();

        // solve close app crashed
        if (mGLView != null)
            mGLView.OnAppPaused();
    }

    public void doDeleteIfNeeded() {
        // press menu, need to stop peer
        DVRApplication mApp = (DVRApplication) this.getApplication();
        if (mApp.getPeer() != null && !m_bIsTempPaused && !mApp.m_bForceNoDisconnect) {
            peerDisconnect();
            m_bIsTempPaused = true;
        }
    }

    @Override
    public void onDestroy() {
        DVRApplication mApp = (DVRApplication) this.getApplication();
        pushMan.unregister();

        // make sure application is exit completely
        // because activity could be not kept (see setup->developer option)
        if (!mApp.isExit()) {
            super.onDestroy();
            return;
        }

        try {
            if (mApp.getStream() != null)
                mApp.getStream().setChannelMask(0, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (m_p2pRobot != null)
            m_p2pRobot.tunnelDestroy();

        // avoid back crash // FIXME
        PeerNativeObjectRelease();

        if (AAE != null)
            AAE.stop();
        super.onDestroy();
    }

    public void disconnectionDVR() {
        DVRApplication mApp = (DVRApplication) this.getApplication();
        if (mApp.m_bConnected || Preparing()) {
            if (m_asycReleasing) {
                Log.i(TAG, "Asyc releasing.......");
                return;
            }
//            resetDebugInfo();
            m_asycReleasing = true;
            mApp.getEvent().sendEmptyMessage(Event.ASYC_RELESE_RESOURCE);
        }
    }

    @Override
    // back button pressed
    public void onBackPressed() {
        DVRApplication mApp = (DVRApplication) this.getApplication();
        if (mApp.m_bConnected || Preparing()) {
            if (m_asycReleasing) {
                Log.i(TAG, "Asyc releasing.......");
                return;
            }
            // Bug fix: throttle rapid BACK taps that toggle LIVE<->playback —
            // used to race stream teardown with in-flight video callbacks
            // and crash in libpeersdk-jni.so. 500ms cooldown.
            if (isPlayingMode && !canTogglePlaybackNow()) {
                Log.i(TAG, "playback toggle throttled");
                return;
            }
//            resetDebugInfo();
            m_asycReleasing = true;
            mApp.getEvent().sendEmptyMessage(Event.ASYC_RELESE_RESOURCE);
        } else {
//            mApp.setGotoLoginPage(true);
//            if (m_p2pRobot != null)
//                m_p2pRobot.tunnelDestroy();

            // exit program normally
            super.onBackPressed();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case Meta.GO_TO_MANAGE_DVR_ACTIVITY_REQUEST:
                    if (data != null && data.getExtras() != null) {
                        this.SetPreparing(true);
                        int watchType = data.getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null);
                        this.connectToDvr(data.getExtras(), watchType, false);
                    }
                    break;
                case Meta.GO_TO_CALENDAR_ACTIVITY_REQUEST:
                    if (data != null && data.getExtras() != null) {
                        DVRApplication app = (DVRApplication) this.getApplication();
                        if (!data.getExtras().getBoolean(Meta.IS_FOR_EVENT_PLAYBACK)) {
                            /*andi105+ S crash notif*/
//                            if (data.getExtras().getBoolean(Meta.IS_FROM_START_BTN_KEY)) {
//                                app.m_bForceNoDisconnect = false;
//                                this.initializePlay(data.getExtras());
//                                /*andi105+ E crash notif*/
//                                this.m_bIsFirstFrame = false;
//
//                                Message msg = Message.obtain();
//                                msg.what = Event.PEER_PLAYING_INIT;
//                                app.getEvent().sendMessage(msg);
//                            }
                        }
                        else {
                            Message msg = Message.obtain();
                            msg.what = Event.PEERLOG_GET_LOG_LIST;
                            Bundle bundle = new Bundle();
                            bundle.putSerializable(Meta.SELECTED_CHANNELS_KEY, data.getExtras().getSerializable(Meta.SELECTED_CHANNELS_KEY));
                            msg.setData(bundle);
                            app.getEvent().sendMessage(msg);
                        }
                    }
                    break;
            }
        }
    }

    public void goToTheDateForPlaying(Calendar theDate) {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app.m_bConnected && app.getPeer() != null
                && (RemoteDVRActivity.isPlayingMode || RemoteDVRActivity.isEventPlayingMode || RemoteDVRActivity.isEventPlayingPlayingMode) && theDate != null) {
            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.SHOW_MAIN_PROGRESS_BAR_ACTION));

            Bundle bundle = new Bundle();
            bundle.putInt(Meta.PLAY_DATETIME_YEAR, theDate.get(Calendar.YEAR));
            bundle.putInt(Meta.PLAY_DATETIME_MONTH, theDate.get(Calendar.MONTH));
            bundle.putInt(Meta.PLAY_DATETIME_DAY, theDate.get(Calendar.DAY_OF_MONTH));
            bundle.putInt(Meta.PLAY_DATETIME_HOUR, theDate.get(Calendar.HOUR_OF_DAY));
            bundle.putInt(Meta.PLAY_DATETIME_MINUTE, theDate.get(Calendar.MINUTE));
            bundle.putInt(Meta.PLAY_DATETIME_SENCOND, theDate.get(Calendar.SECOND));

            /*andi105+ S crash notif*/
            app.m_bForceNoDisconnect = false;
            this.initializePlay(bundle);
            /*andi105+ E crash notif*/
            this.m_bIsFirstFrame = false;

            Message msg = Message.obtain();
            msg.what = Event.PEER_PLAYING_INIT;
            app.getEvent().sendMessage(msg);
        }
    }


    private void setGotoLoginPage(boolean value) {
        DVRApplication mApp = (DVRApplication) this.getApplication();
        mApp.setGotoLoginPage(value);
    }

    private boolean getGotoLoginPage() {
        DVRApplication mApp = (DVRApplication) this.getApplication();
        return mApp.getGotoLoginPage();
    }

    public boolean IsSupportPushNotification() {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        return (null != mApp.getPeer()) && mApp.getPeer().isSupportedPushNotification();
    }

    public boolean IsSupportVirtualControl() {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        return (null != mApp.getPeer()) && mApp.getPeer().isSupportedVirtualControl();
    }

    public boolean IsSupportPushScheduling() {
        if (!IsSupportPushNotification())
            return false;
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        return (null != mApp.getPeer()) && mApp.getPeer().isSupportedNotificationScheduling();
    }

    /*
    public boolean IsPushNotificationRegistered() {
        String id = pushMan.getRegisterId();
        if (id == null) {
            Log.e(TAG, "[IsPushNotificationRegistered] pushman's registerId is NULL ");
            return false;
        }
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        return (null != mApp.getPeer()) && mApp.getPeer().isPushNotificationRegistered(pushMan.getRegisterId());
    }

     */
    public boolean IsPushNotificationRegistered() {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        if (Objects.isNull(mApp)){
            try {
                mApp = (DVRApplication) getApplication();
                //mPreference = mApp.getPreference();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (pushMan == null) {
            return false;
        }
        String id = pushMan.getRegisterId();
        if (id == null) {
            Log.e(TAG, "[IsPushNotificationRegistered] pushman's registerId is NULL ");
            return false;
        }
        return (null != mApp.getPeer()) && mApp.getPeer().isPushNotificationRegistered(pushMan.getRegisterId());
    }

    public boolean IsSupportAdvanceRelay() {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        return (null != mApp.getPeer()) && mApp.getPeer().isSupportedAdvancedRelayControl();
    }

    public void EnablePushNotification(boolean enable) {
        Message msg = Message.obtain();
        msg.what = Event.PEER_NOTIFICATION_ENABLE;
        msg.obj = Boolean.valueOf(enable);
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        mApp.getEvent().sendMessage(msg);
    }

    protected void EnableNotification(boolean enable) {
        if (mIsPushNotificationRegistered ^ enable) {
            try {
                DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
                if (enable) {
                    String gcmId = pushMan.getRegisterId();
                    if (gcmId != null && gcmId.length() > 0) {
                        String sName =  getDeviceName();
                        if (null == sName)
                            sName = getResources().getString(R.string.appName);

                        mIsPushNotificationRegistered = mApp.getPeer().registerPushNotification(pushMan.getRegisterId(), sName);
                        Log.d(TAG, "[EnableNotification] r1 : " + mIsPushNotificationRegistered);
                    } else {
                        Toast.makeText(this, "GCM registration hasn't done, please retry a few moments later", Toast.LENGTH_LONG).show();
                    }
                } else {
                    mIsPushNotificationRegistered = !mApp.getPeer().unregisterPushNotification(pushMan.getRegisterId());
                    Log.d(TAG, "[EnableNotification] r2 : " + mIsPushNotificationRegistered);
                }
                this.sendBroadcast(new Intent(Meta.HANDLE_NOTIFICATION_VIEW_UPDATED));
            } catch (Exception e) {
                Log.e(TAG, "[EnableNotification] ERROR: registerPushNotification " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public String getDeviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.DEVICE;
        if (model.startsWith(manufacturer)) {
            return capitalize(model);
        } else {
            return capitalize(manufacturer) + " " + model;
        }
    }

    private String capitalize(String s) {
        if (s == null || s.length() == 0) {
            return "";
        }
        char first = s.charAt(0);
        if (Character.isUpperCase(first)) {
            return s;
        } else {
            return Character.toUpperCase(first) + s.substring(1);
        }
    }

    protected void reInitialize() {
        ((DVRApplication) this.getApplication()).createPreference();
        if (null != mGLView) mGLView.reset();
        reInitializePopupRelatedDVR();
    }

    private void reInitializePopupRelatedDVR() {
        mIsPushNotificationRegistered = false;
        mIsPushNotificationSupported = false;
        m_bTwoWayActive = false;
        mAudioPlaying = false;
        this.m_ptzEnabled = false;
        RemoteDVRActivity.m_bIsTempPaused = false;
        this.mChannelDivide = Meta.MAX_DIVIDE_AMOUNT;
        RemoteDVRActivity.mChannelVisualId = 0;
    }

    public void connectToDvr(Bundle data, int notificationWatchType, Boolean... bWifiAlreadyChecked) {
        reInitialize();
        boolean bChecked = bWifiAlreadyChecked.length > 0 && bWifiAlreadyChecked[0].booleanValue();

        if (!bChecked) {
            m_Bundle = data;
            m_nNotif = notificationWatchType;
            checkConnectionStatus();
            return;
        }

        Message msg = Message.obtain();
        msg.what = Event.PEER_CREATE_AND_CONNECT;
        msg.setData(data);

        switch (notificationWatchType) {
            case PushNotificationWatchType.Type_Live:
                msg.arg1 = Meta.NOTIFICATION_LIVE;
                break;
            case PushNotificationWatchType.Type_Play:
                msg.arg1 = Meta.NOTIFICATION_PLAY;
                break;
            default: // connect normally
                break;
        }

        DVRApplication mApp = (DVRApplication) this.getApplication();
        mApp.getEvent().sendMessage(msg);
    }

    protected void checkConnectionStatus() {
        ConnectivityManager connMgr = (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connMgr == null) {
            this.connectToDvr(m_Bundle, m_nNotif, true);
            return;
        }

        final NetworkInfo wifi = connMgr.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if (wifi.isAvailable() || m_bIsInit) {
            this.connectToDvr(m_Bundle, m_nNotif, true);
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String sAlert = getResources().getString(R.string.alert3G);
        String sYes = getResources().getString(R.string.ok);
        String sNo = getResources().getString(R.string.cancel);
        builder.setMessage(sAlert)
                .setCancelable(false)
                .setPositiveButton(sYes, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        connectToDvr(m_Bundle, m_nNotif, true);
                        m_bIsInit = true;
                    }
                })
                .setNegativeButton(sNo, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        m_bIsInit = false;
                    }
                });
        AlertDialog alert = builder.create();
        alert.show();
    }
    /* Andi015+ E Check Connection is WIFI or 3G */

    public void setZoomable(boolean bStatus) {
        if (null != mGLView) mGLView.setZoomable(bStatus);
    }

    private void failToConnect() {
        Log.i(TAG, "connect error -_-");

        if (m_p2pRobot != null) {
            m_p2pRobot.tunnelDisconnenct();
        }

        DVRApplication app = (DVRApplication) getApplication();
        if (app.getPeer() != null) {
            app.disposePeer();
        }

        //Andi132+ connected flag
        ((DVRApplication) getApplication()).m_bConnected = false;
        this.SetPreparing(false);
        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_CONNECTION_FAILED));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null) {

        }
    }

    ////////////////////////// DisplayActivity ////////////////////////////////////
    @Override
    public void gotoNextVisual(int divide, int visualID) {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        if (null != mGLView && null != mApp && null != mApp.getPeer() && null != mApp.getPeer().getChannels() && mApp.getPeer().getChannels().length > 0
                && determineDeviceType(m_Bundle.getString(DVRHosts.DVR.TYPE)) != DeviceType.ONVIF) {

            PeerChannel[] chs = mApp.getPeer().getChannels();

            if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
                if (mApp.getDispatcher() == null)
                {
                    return;
                }
            }
            else {
                if (RemoteDVRActivity.mDispatcherForPlayingMode == null) {
                    return;
                }
            }

            if (!mGLView.nextVisual(divide, visualID)) {
                Log.w(TAG, "[gotoNextVisaul] do nothing");
                mGLView.mTouchGestureListener.isStoppingClicking = false;
                return;
            }

            Intent intent = new Intent(Meta.HANDLE_CHANNEL_CHANGED);
            intent.putExtra(Meta.CHANNEL_DIVIDE_KEY, divide);
            intent.putExtra(Meta.CHANNEL_VISUAL_ID_KEY, visualID);
            intent.putExtra(Meta.CHANNEL_NAME_KEY, this.getChannelName(divide, visualID));
            RemoteDVRActivity.this.sendBroadcast(intent);

            this.m_ptzEnabled = false;
            if (divide == 1) {
                int id;
                if (visualID >= chs.length)
                    id = 0;
                else if (visualID < 0)
                    id = chs.length - 1;
                else
                    id = visualID;

                new Thread(() -> {
                    PeerPTZ ptz = (null != chs[id]) ? chs[id].getVideo().getPTZ() : mApp.getPeer().getPTZ();
                    if (null != ptz) {
                        this.m_ptzEnabled = true;
                        ptz.getEnabled();
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_PTZ_ENABLED));
                    } else {
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_PTZ_DISABLED));
                    }
                }).start();
            } else {
                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_PTZ_DISABLED));
            }
        }
    }

    /*Andi111+ S Change connection method after user permission*/
    protected ContentValues genDateBaseContentItem(Bundle bundle) {
        ContentValues values = new ContentValues();
        values.put(DVRHosts.DVR._ID, bundle.getString(DVRHosts.DVR._ID));
        values.put(DVRHosts.DVR.NAME, bundle.getString(DVRHosts.DVR.NAME));
        values.put(DVRHosts.DVR.HOST, bundle.getString(DVRHosts.DVR.HOST));
        values.put(DVRHosts.DVR.PORT, bundle.getString(DVRHosts.DVR.PORT));
        values.put(DVRHosts.DVR.USER, bundle.getString(DVRHosts.DVR.USER));
        values.put(DVRHosts.DVR.PASSWORD, bundle.getString(DVRHosts.DVR.PASSWORD));
        //Andi109+ Onvif
        values.put(DVRHosts.DVR.TYPE, bundle.getString(DVRHosts.DVR.TYPE));
        values.put(DVRHosts.DVR.UUID, bundle.getString(DVRHosts.DVR.UUID));
        return values;
    }

    private void alertWhenDeviceWantToChangeConnectionMethod() {
        Uri uri = ((DVRApplication) getApplication()).getURI();

        int mId = Integer.parseInt(m_Bundle.getString(DVRHosts.DVR._ID));

        Uri _uri = ContentUris.withAppendedId(uri, mId);
        getContentResolver().update(_uri, genDateBaseContentItem(m_Bundle), null, null);
    }
    /*Andi111+ E Change connection method after user permission*/

    /*Andi109+ S ONVIF*/
    private DeviceType determineDeviceType(String type) {

        int size = DeviceType.getTotal();

//        	<string name="c_connectmethod">Method:</string>
//	        <string name="connectmethodtotal">2</string>
//	        <string name="connectmethod1">DVR</string>
//	        <string name="connectmethod2">ONVIF</string>
//        for (int count = 1; count <= size; count++) {
//            int resId = getResources().getIdentifier("connectmethod" + count, "string", getPackageName());
//
//            String sNeedle = getResources().getString(resId);
//            if (null == sMethod || null == sNeedle || sMethod.equals("") || sNeedle.equals("")) {
//                return DeviceType.ONVIF;
//            }
//            if (sMethod.equals(sNeedle)) {
//                return DeviceType.values()[count - 1];
//            }
//        }

        if (type == null || type.length() == 0)
            return DeviceType.ONVIF;

        DeviceType value = DeviceType.fromString(type);
        return value == null ? DeviceType.UNKNOWN : value;
    }

    protected boolean CreateOnvPeer(String host, int port, String user, String password, DeviceType type, boolean tryOthers, DeviceType nMethod) {
        Log.d(TAG, "[CreateOnvPeer] " + user + ":" + password + "@" + host + ":" + port);
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        mApp.createPeer(nMethod);
        if (!mApp.getPeer().connect(host, port, user, password, type.getModule(), true, getResources().getString(R.string.oem), getResources().getBoolean(R.bool.isSupportedCapital)))
            return false;

        return true;
    }

    @Override
    public void gotoNextVisual(int divide) {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        mGLView.nextVisual(divide);

        new Thread(() -> {
            this.m_ptzEnabled = false;
            // Andi001+ add new requirement crash avoidance
            if (divide == 1 && null != mApp && null != mApp.getPeer() && mApp.getPeer().getChannels().length > mApp.getPreference().getVisualID()) {
                PeerPTZ ptz = (determineDeviceType(m_Bundle.getString(DVRHosts.DVR.TYPE)) != DeviceType.ONVIF) ? mApp.getPeer().getChannels()[mApp.getPreference().getVisualID()].getVideo().getPTZ() : mApp.getPeer().getPTZ();
                if (null != ptz) {
                    this.m_ptzEnabled = true;
                    ptz.getEnabled();
                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_PTZ_ENABLED));
                }
                else {
                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_PTZ_DISABLED));
                }
            }
            else {
                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_PTZ_DISABLED));
            }
        }).start();
    }

    @Override
    public int getOnTouchChannel(int x, int y) {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        if (mApp.getPreference().getDivide() == 1)
            return -1;
        return mGLView.getTouchChannel(mApp.getPreference().getDivide(), mApp.getPreference().getVisualID(), x, y);
    }

    @Override
    public int getNextDivide() {
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        switch (mApp.getPreference().getDivide()) {
            case 1:
                return 4;
            case 4:
                return 9;
            case 16:
                return -1;
        }

        return -1;
    }

    // ////////////////////// DisplayActivity // /////////////////////////////////////
    @Override
    public void doNotification(Intent intent) {
        Log.d(TAG, "[doNotification]");
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();

        String host = intent.getStringExtra(DVRHosts.DVR.HOST);
        String port = intent.getStringExtra(DVRHosts.DVR.PORT);
        int type = intent.getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null);

        // the host of the notification is different from the current connection
        boolean reconnect = !(mApp.getPreference() != null
                && host.compareTo(mApp.getPreference().getHost()) == 0
                && port.compareTo(mApp.getPreference().getPort()) == 0);


        if (!mApp.m_bConnected && !Preparing() && reconnect) {
            SetPreparing(true);
            Log.d(TAG, "[doNotification] rc");
            connectToDvr(intent.getExtras(), type, false);
            return;
        }

        switch (type) {
            case PushNotificationWatchType.Type_Play: {
                m_bBundle = intent.getExtras();
                if (m_bBundle == null) {
                    Log.e(TAG, "[doNotification] bundle is NULL");
                    return;
                }
                this.doNotificationPlay(m_bBundle);
//                String sAcc = intent.getStringExtra(DVRHosts.DVR.USER);
//                String sPass = intent.getStringExtra(DVRHosts.DVR.PASSWORD);
//                String sTime = Long.toString(m_bBundle.getLong(INotification.NotificationWatchDateTime));
//                new ICatchThreadCheckPlaybackVideo().execute(host, port, sAcc, sPass, m_sAppName, sTime);
                break;
            }
            case PushNotificationWatchType.Type_Live: {
                this.doNotificationLive(intent.getExtras());
                break;
            }
            default: {
                Log.e(TAG, "[doNotification] unknown PushNotificationWatchType= " + type);
                break;
            }
        }
    }

    protected void twoWayStart() {
        Log.d(TAG, "[Twoway_Start]");
        DVRApplication mApp = (DVRApplication) this.getApplication();
        Peer mypeer = mApp.getPeer();
        String two_addr = mypeer.save_peer_host;
        String two_user = mypeer.save_peer_user;
        String two_pass = mypeer.save_peer_pass;
        int two_port = mypeer.save_peer_port;

        Log.i(TAG, "__RemoteDVRActivity__" + two_addr);
        Log.i(TAG, "__RemoteDVRActivity__" + two_user);
        Log.i(TAG, "__RemoteDVRActivity__" + two_pass);
        Log.i(TAG, "__RemoteDVRActivity__" + Integer.toString(two_port));
        mypeer.twowayInit(two_addr, two_port, two_user, two_pass);
        mypeer.twowayBegin();
    }

    protected void twoWaySend() {
        Log.i(TAG, "Twoway_Send()");
        DVRApplication mApp = (DVRApplication) this.getApplication();
        final Peer peer = mApp.getPeer();
        AAE.start(peer);
//        this.sendBroadcast(new Intent(Meta.HANDLE_MICROPHONE_ENABLED));
    }

    protected void twoWayStop() throws InterruptedException {
        Log.i(TAG, "Twoway_Stop()");
        if (AAE != null)
            try {
                if (null != AAE) {
                    AAE.stop();
                    DVRApplication mApp = (DVRApplication) this.getApplication();
                    if (null != mApp) {
                        Peer peer = mApp.getPeer();
                        peer.twowayEnd();
//                        this.sendBroadcast(new Intent(Meta.HANDLE_MICROPHONE_DISABLED));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
    }

    protected void doNotificationPlay(Bundle data) {
        Log.d(TAG, "[DoNotificationPlay]");
        DVRApplication mApp = (DVRApplication) this.getApplication();
        if (mApp.getStream() != null)
            mApp.getStream().setChannelMask(0, 0);

        if (mStreamForPlayingMode != null) {
            mStreamForPlayingMode.setChannelMask(0, 0);
        }

        if (data != null) {
            // Bug fix: throttle rapid playback entries (see canTogglePlaybackNow).
            if (!canTogglePlaybackNow()) {
                Log.i(TAG, "playback entry throttled");
                return;
            }
            RemoteDVRActivity.isPlayingMode = true;
            // Spec 1.3.2: new playback session — drop any stale captured mask.
            mLastPlaybackVideoMask = -1;
            mLastPlaybackAudioMask = -1;
            this.sendBroadcast(new Intent(Meta.HANDLE_NOTIFICATION_PLAY_EVENT));

            /*andi105+ S crash notif*/
            DVRApplication app = (DVRApplication) this.getApplication();
            app.m_bForceNoDisconnect = false;
            this.initializePlay(data);
            /*andi105+ E crash notif*/
            this.m_bIsFirstFrame = false;

            Message msg = Message.obtain();
            msg.what = Event.PEER_PLAYING_INIT;
            app.getEvent().sendMessage(msg);
        }
    }

    protected void doNotificationLive(Bundle data) {
        Log.d(TAG, "[DoNotificationLive]");
        int channel = data.getInt(DisplayActivity.NotificationWatchChannel);
        if (channel >= 0)
            gotoNextVisual(1, channel);
        else {
            DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
            if (null != mApp.getPeer() && null != mApp.getPeer().getChannels()) {
                int length = mApp.getPeer().getChannels().length;
                gotoNextVisual(length > DVR.MAX_DISPLAY_DIVIDE ? DVR.MAX_DISPLAY_DIVIDE : length);
            }
        }
    }

    public void resetStreamView(boolean isStreamPause) {
        RemoteDVRActivity.isStreamPause = isStreamPause;
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app.m_bConnected) {
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
            msg.arg1 = app.getPreference().getVideoChbits();
            msg.arg2 = app.getPreference().getAudioChBits();
            Bundle bundle = new Bundle();
            bundle.putBoolean(Meta.IS_STREAM_PAUSE_KEY, RemoteDVRActivity.isStreamPause);
            msg.setData(bundle);
            app.getEvent().sendMessage(msg);
        }
    }

    public void pauseStreamView(boolean isTemporaryStreamPause, HashMap<String, Object> sentMap) {
        RemoteDVRActivity.isTemporaryStreamPause = isTemporaryStreamPause;
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app.m_bConnected) {
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_PAUSE;
            if (sentMap != null && sentMap.size() > 0) {
                Bundle bundle = new Bundle();
                for (String key : sentMap.keySet()) {
                    if (sentMap.get(key) instanceof Boolean) {
                        bundle.putBoolean(key, (boolean)sentMap.get(key));
                    }
                }
                msg.setData(bundle);
            }
            app.getEvent().sendMessage(msg);
        }
    }

    public void playStreamView() {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app.m_bConnected) {
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_PLAY;
            app.getEvent().sendMessage(msg);
        }
    }

    @Override
    public boolean PeerNativeObjectInitialize(boolean doCreate, boolean fromPlayingModeRelease, boolean isPlayingMode) {
        final DVRApplication app = (DVRApplication) getApplication();
        // avoid crash notif
        if (null == app.getPeer()) {
            Log.e(TAG, "[PeerNativeObjectInitialize] peer is null");
            return false;
        }

        this.sendBroadcast(new Intent(Meta.START_DECODE_STREAM_VIEW));

        mGLView.mTouchGestureListener.isStoppingClicking = true;

        if (!isPlayingMode) {
            int cpus = DVRApplication.GetAvailableProcessorNumber();
//        Log.i(TAG, "__available cpu=" + cpus);
            int videoBits, audioBits;

            if (doCreate) {
                app.createAudioRender();
                app.createLiveStream(determineDeviceType(m_Bundle.getString(DVRHosts.DVR.TYPE)));
                // NOTE: 之前嘗試 setDownloadLimit(1/1024) 想省頻寬，實測會在 stream dispose
                // 時讓 native worker thread 無法 drain，主執行緒 pthread_join 卡死 → ANR。
                // 而且 limit 只是收完丟掉，DVR 還是有送，根本沒省到頻寬。已移除。
                app.createMediaDispatcher(app.getPeer().getChannels().length, cpus, mGLView, app.getAudioRender());
                videoBits = app.getPreference().getVideoChbits();
                audioBits = app.getPreference().getAudioChBits();
            } else {
                videoBits = app.getPreference().getLastActiveVideoChbits();
                audioBits = app.getPreference().getLastActiveAudioChbits();
            }

            AppUtility.saveBooleanForOpenHWdecoderFailed(this, false);
            if (AppUtility.getBooleanForTryOpenHWdecoder(this)
                    && !AppUtility.getBooleanForNeedingFilterHardwareDecoding(RemoteDVRActivity.this)) {
                app.getDispatcher().setUsingHardwareDecoding(true, app.getDispatcher().getUsingHardwareDecodingChannels(app.getPreference()));
            }
            else {
                app.getDispatcher().setUsingHardwareDecoding(false, null);
            }
            app.getDispatcher().setVideoRender(mGLView.getRender());
            app.getStream().setDispatcher(app.getDispatcher());

            app.getStream().setVideoArrivedEventListener(-1, new NativeBaseObject.VideoArrivedEventListener() {
                @Override
                public void onVideoArrived(NativeBaseObject stream, int mId, long dateTime) {
                    Intent streamDatetimeIntent = new Intent(Meta.HANDLE_STREAM_DATETIME_ACTION);
                    streamDatetimeIntent.putExtra(Meta.DATETIME_KEY, dateTime);
                    RemoteDVRActivity.this.sendBroadcast(streamDatetimeIntent);

                    PeerStream s = (PeerStream) stream;

                    if (Configuration.ORIENTATION_PORTRAIT == RemoteDVRActivity.this.getResources().getConfiguration().orientation) {
                        Intent streamIntent = new Intent(Meta.HANDLE_STREAM_DOWNLOAD_RATE_ACTION);
                        streamIntent.putExtra(Meta.DOWNLOAD_RATE_KEY, s.getDownloadRate());
                        RemoteDVRActivity.this.sendBroadcast(streamIntent);
                    }

                    if (!s.firstFrameGot) {
                        s.firstFrameGot = true;
                        mGLView.mTouchGestureListener.isStoppingClicking = false;
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HIDE_MAIN_PROGRESS_BAR_ACTION));
                    }
                }
            });

            app.getStream().setAudioArrivedEventListener(-1, new NativeBaseObject.AudioArrivedEventListener() {

                @Override
                public void onAudioArrived(NativeBaseObject stream, int mId) {
                }
            });

            /*Andi111- S error has listened on mPeer*/
		/*mStream.setErrorOccurredListener(new NativeBaseObject.ErrorOccurredListener() {

			@Override
			public void onErrorOccurred(NativeBaseObject object,
					ErrorOccurredEventArgs args) {
				// Andi024+ more stable connection
				// if(null != args)
				DoErrorOccurred();
			}
		});*/
            /*Andi111- E error has listened on mPeer*/

            app.getStream().setChannelMask(videoBits, audioBits);
            if (doCreate) {
                app.getStream().start();
            }

            if (!fromPlayingModeRelease) {
                this.sendBroadcast(new Intent(Meta.CONNECTED_DVR_ACTION));
            }
            this.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
        }
        else {
            if (mPlayTime.getYear() == 1970 && mPlayTime.getMonth() == 11 && mPlayTime.getDay() == 30
                && mPlayTime.getHour() == 0 && mPlayTime.getMinute() == 0 && mPlayTime.getSecond() == 0) {
                return false;
            }
            Log.e(TAG, String.format("Selected PlayTime Year = %d, Month = %d, Day = %d, Hour = %d, Minute = %d, Second = %d", mPlayTime.getYear(), mPlayTime.getMonth(), mPlayTime.getDay(), mPlayTime.getHour(), mPlayTime.getMinute(), mPlayTime.getSecond()));
//            PlayingModeRelease();

            if (mIsNotifyPlay) {
                if (RecvRecordList()) {
                    StreamCreate(mPlayTime.getTime());
                    StreamStart();
                }
                else {
                    mGLView.mTouchGestureListener.isStoppingClicking = false;
                    RemoteDVRActivity.isPlayingMode = false;
                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HIDE_MAIN_PROGRESS_BAR_ACTION));
                    this.sendBroadcast(new Intent(Meta.HANDLE_NO_RECORDED_DATA));
                    this.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
                }
            }
            else { // normal play
                StreamCreate(mPlayTime.getTime());
                StreamStart();
            }
        }

        return true;
    }

    @Override
    public void PeerNativeObjectRelease() {
        try {
            DVRApplication mApp = (DVRApplication) this.getApplication();

            if (mApp.getEvent() != null) {
                mApp.getEvent().DisposePeerAndSelf();
            }

            if (mApp.getStream() != null) {
                mApp.getStream().release();
            }

            if (mApp.getDispatcher() != null) {
                mApp.getDispatcher().release();
            }

            if (mApp.getAudioRender() != null) {
                mApp.getAudioRender().release();
            }

            if (RemoteDVRActivity.isPlayingMode || RemoteDVRActivity.isEventPlayingMode || RemoteDVRActivity.isEventPlayingPlayingMode) {
                PlayingModeRelease();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void LiveModeRelease() {
        try {
            DVRApplication mApp = (DVRApplication) this.getApplication();

            if (mApp.getStream() != null) {
                mApp.getStream().deleteStreamListener();
                mApp.getStream().setChannelMask(0, 0);
                mApp.getStream().release();
                mApp.setStream(null);
            }

            if (mApp.getDispatcher() != null) {
                mApp.getDispatcher().release();
                mApp.setDispatcher(null);
            }

            if (mApp.getAudioRender() != null) {
                mApp.getAudioRender().release();
                mApp.setAudioRender(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void InitializeP2P(P2PApi p2p) {
        if (p2p == null) {
            Log.w(TAG, "[InitializeP2P] unknown p2p, user TUTK as default");
            p2p = P2PApi.TUTK;
        }

//        if (m_p2pRobot != null)
//            m_p2pRobot.tunnelDestroy();

        if (m_p2pRobot == null) {
            m_p2pRobot = P2PRobot.NewInstance(this, p2p, new IP2PApi.TunnelStateChangeCallback() {
                @Override
                public void onTunnelStatusChanged(int nErrCode, int nSID) {
                    Log.i(TAG, "[onTunnelStatusChanged]: SID[ " + nSID + "] ErrorCode[" + nErrCode
                            + "]");
                    if (nErrCode == P2PTunnelAPIs.TUNNEL_ER_DISCONNECTED) {
                        m_Bundle.putString(DVRHosts.DVR.PORT, ((DVRApplication) getApplication()).m_sLastPort);
                        m_Bundle.putString(DVRHosts.DVR.HOST, ((DVRApplication) getApplication()).m_sLastHost);
                    }
                    m_p2pRobot.tunnelDestroy();
                    connectToDvr(m_Bundle, PushNotificationWatchType.Type_Live, true);
                }

                @Override
                public void onTunnelSessionInfoChanged(sP2PTunnelSessionInfo object) {
                    Log.i(TAG, "[onTunnelSessionInfoChanged] SID[" + object.getSID() + "] Port["
                            + object.getRemotePort() + "], localPort["
                            + m_p2pRobot.getLocalPort() + "]");
                }
            });
        }
    }

    private void peerDisconnect() {
        try {
            DVRApplication mApp = (DVRApplication) this.getApplication();
            if (mApp.getStream() != null) {
                mApp.getStream().setChannelMask(0, 0);
            }

            // clean opengl
            mGLView.clean();

            Log.i(TAG, "PeerDisconnect Release audio render and call dispose all");
            if (mApp.getAudioRender() != null) {
                mApp.getAudioRender().release();
            }

            mApp.asynDisposeAll();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /*Andi118+ E peer disconnect to function*/

    private void initializeEvent() {
        final DVRApplication mApp = (DVRApplication) this.getApplication();
        mApp.mEvent = new Event(this) {
            @Override
            public void HandleMessage(Message msg) {
                switch (msg.what) {
                    /*andi109+ S ONV Peer*/
                    case Event.PEER_CREATE_AND_CONNECT: {
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.SHOW_MAIN_PROGRESS_BAR_ACTION));
                        Bundle data = msg.getData();
                        Log.i(TAG, "PEER_CREATE_AND_CONNECT="
                                + data.getString(DVRHosts.DVR._ID) + ", "
                                + data.getString(DVRHosts.DVR.USER) + ":"
                                + data.getString(DVRHosts.DVR.PASSWORD)
                                + "@" + data.getString(DVRHosts.DVR.HOST)
                                + ":" + data.getString(DVRHosts.DVR.PORT)
                                + " method : " + data.getString(DVRHosts.DVR.TYPE));

                        mApp.m_bConnected = false;

                        if (null == data.getString(DVRHosts.DVR._ID)) {
                            RemoteDVRActivity.this.failToConnect();
                            return;
                        }

                        // invoke just AFTER MediaDispatcher's release
                        if (mApp.getAudioRender() != null) {
                            mApp.getAudioRender().release();
                        }

//                        if (mPeer != null) {
//                            mApp.asynDisposeAll();
//                            // wait until finish disposing, to prevent crash on slow smartphone
//                            try {
//                                Log.i(TAG, "Waiting dispose thread peer, Sleep 500 ms");
//                                Thread.sleep(500);
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
                        /* Andi025+ S retry connection */
                        Integer nID, nPort;
                        String sHost, sUser, sPass, sName;

                        //Andi109+ Onvif
                        String sMethod;
                        if (data.getBoolean(INotification.NotificationReconnect, false)) {
                            try {
                                nID = Integer.parseInt(((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastID);
                                nPort = Integer.parseInt(((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastPort);
                                sHost = ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastHost;
                                sUser = ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastUser;
                                sPass = ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastPass;
                                sName = ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastName;
                                //Andi109+ Onvif
                                sMethod = ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastMethod;
                            } catch (Exception e) {
                                String sTempID = data.getString(DVRHosts.DVR._ID);
                                String sTempPort = data.getString(DVRHosts.DVR.PORT);
                                nID = (sTempID != null && !sTempID.equals("")) ? Integer.parseInt(data.getString(DVRHosts.DVR._ID)) : 0;
                                try {
                                    nPort = (sTempPort != null && !sTempPort.equals("")) ? Integer.parseInt(data.getString(DVRHosts.DVR.PORT)) : 80;
                                }
                                catch (Exception e1) {
                                    RemoteDVRActivity.this.failToConnect();
                                    return;
                                }
                                sHost = data.getString(DVRHosts.DVR.HOST);
                                sUser = data.getString(DVRHosts.DVR.USER);
                                sPass = data.getString(DVRHosts.DVR.PASSWORD);
                                sName = data.getString(DVRHosts.DVR.NAME);
                                /*Andi109+ S Onvif*/
                                sMethod = data.getString(DVRHosts.DVR.TYPE);
                                if (sMethod == null || sMethod.equals("")) {
                                    sMethod = RemoteDVRActivity.this.getResources().getString(R.string.connectDVR);
                                    data.putString(DVRHosts.DVR.TYPE, sMethod);
                                }
                                /*Andi109+ E Onvif*/

                                // resave data
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastID = nID.toString();
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastHost = sHost;
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastName = sName;
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastPort = nPort.toString();
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastUser = sUser;
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastPass = sPass;
                                //Andi109+ Onvif
                                ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastMethod = sMethod;
                            }
                        } else {
                            String sTempID = data.getString(DVRHosts.DVR._ID);
                            String sTempPort = data.getString(DVRHosts.DVR.PORT);
                            nID = (!sTempID.equals("")) ? Integer.parseInt(data
                                    .getString(DVRHosts.DVR._ID)) : 0;
                            try {
                                nPort = (!sTempPort.equals("")) ? Integer.parseInt(data
                                        .getString(DVRHosts.DVR.PORT)) : 80;
                            }
                            catch (Exception e) {
                                RemoteDVRActivity.this.failToConnect();
                                return;
                            }
                            sHost = data.getString(DVRHosts.DVR.HOST);
                            sUser = data.getString(DVRHosts.DVR.USER);
                            sPass = data.getString(DVRHosts.DVR.PASSWORD);
                            sName = data.getString(DVRHosts.DVR.NAME);
                            /*Andi109+ S Onvif*/
                            sMethod = data.getString(DVRHosts.DVR.TYPE);
                            if (sMethod == null || sMethod.equals("")) {
                                sMethod = RemoteDVRActivity.this.getResources().getString(R.string.connectDVR);
                                data.putString(DVRHosts.DVR.TYPE, sMethod);
                            }
                            /*Andi109+ E Onvif*/

                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastID = nID
                                    .toString();
                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastHost = sHost;
                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastName = sName;
                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastPort = nPort
                                    .toString();
                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastUser = sUser;
                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastPass = sPass;
                            //Andi109+ Onvif
                            ((DVRApplication) RemoteDVRActivity.this.getApplication()).m_sLastMethod = sMethod;
                        }
                        /*Andi025+ E retry connection*/

                        // No "." -> p2p connection
                        m_isP2PConnection = sHost != null && !(sHost.indexOf(".") > 0);
                        if (m_isP2PConnection) {
                            P2PApi p2PApi = P2PApi.fromInteger(RemoteDVRActivity.this.getResources().getInteger(R.integer.p2p));
                            if (p2PApi == P2PApi.ALL)
                                p2PApi = sHost.trim().length() == 12 ? P2PApi.O2M : P2PApi.TUTK;

                            InitializeP2P(p2PApi);

//                            updateDebugInfo("start p2p connection....");
                            if (!m_p2pRobot.isInitialized())
                                m_p2pRobot.tunnelInit();

                            if (!m_p2pRobot.isInitialized())
                                m_p2pRobot.tunnelReinit();

                            if (m_p2pRobot.isInitialized()) {
//                                updateDebugInfo("tunnelInit done");
                                int sid = m_p2pRobot.tunnelConnect(sHost);
                                if (m_p2pRobot.getSid() < 0)
                                    m_p2pRobot.tunnelReconnect();

                                if (m_p2pRobot.getSid() > -1) {
//                                    updateDebugInfo("tunnelConnect done");

                                    if (m_p2pRobot.getType() == P2PApi.O2M)
                                        nPort = m_p2pRobot.getHttpPort();

                                    m_p2pRobot.tunnelSetBufSize(P2PRobot.DEFAULT_BUFFER_SIZE);
//                                    updateDebugInfo("tunnelSetBufSize done");
                                    int result = m_p2pRobot.tunnelPortMapping(nPort);
//                                    updateDebugInfo("tunnelPortMapping done");

                                    // success
                                    sHost = "127.0.0.1";
                                    nPort = m_p2pRobot.getLocalPort();
                                    RemoteDVRActivity.this.m_Bundle.putString(DVRHosts.DVR.HOST, sHost);
                                    RemoteDVRActivity.this.m_Bundle.putString(DVRHosts.DVR.PORT, Integer.toString(nPort));
                                }
                                else {
                                    if (m_p2pRobot != null)
                                        m_p2pRobot.tunnelDestroy();
                                    RemoteDVRActivity.this.failToConnect();
                                    Log.i(TAG, "Connection task is finished");
                                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HIDE_MAIN_PROGRESS_BAR_ACTION));
                                    return;
                                }
                            }
                            else {
                                RemoteDVRActivity.this.failToConnect();

                                Log.i(TAG, "Connection task is finished");
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HIDE_MAIN_PROGRESS_BAR_ACTION));
                                return;
                            }
                        }

                        /* andi096+ S test url alive or not first */
                        boolean reachable = m_isP2PConnection
                                ? (m_p2pRobot.getSid() > -1 && socketConnectionTest(sHost, nPort)) : socketConnectionTest(sHost, nPort);
                        /* andi096+ E test url alive or not first */

                        //Andi109+ Onvif
                        boolean bNeedToChangeConnection = false;
                        boolean connected = false;
                        if (reachable) {
                            sMethod = data.getString(DVRHosts.DVR.TYPE);
                            if (sMethod != null && sMethod.length() == 0) {
                                sMethod = RemoteDVRActivity.this.getResources().getString(R.string.connectDVR);
                                data.putString(DVRHosts.DVR.TYPE, sMethod);
                            }

                            if (determineDeviceType(sMethod) == DeviceType.ONVIF) {
                                Log.i(TAG, "device type is onvif....");
                                connected = CreateOnvPeer(sHost, nPort, sUser, sPass, DeviceType.ONVIF, false, DeviceType.ONVIF);
                                if (!connected) {
                                    mApp.disposePeer();
                                    connected = createPeer(sHost, nPort, sUser, sPass, DeviceType.DVR, false);
                                    if (connected) {
                                        RemoteDVRActivity.this.m_Bundle.putString(DVRHosts.DVR.TYPE, DeviceType.DVR.toString());
                                        bNeedToChangeConnection = true;
                                    }
                                }
                            } else {
                                Log.i(TAG, "device type is dvr....");
//                                updateDebugInfo("create peer....");
                                // IP/DNS
                                connected = createPeer(sHost, nPort, sUser, sPass, DeviceType.DVR, false);
                                if (!connected && !m_isP2PConnection) {
                                    mApp.disposePeer();
                                    Log.i(TAG, "build dvr connection failed, try onvif....");
                                    connected = CreateOnvPeer(sHost, nPort, sUser, sPass, DeviceType.ONVIF, false, DeviceType.ONVIF);
                                    if (connected) {
                                        RemoteDVRActivity.this.m_Bundle.putString(DVRHosts.DVR.TYPE, DeviceType.ONVIF.toString());
                                        bNeedToChangeConnection = true;
                                    }
                                }
                            }
                        }

                        if (connected) {
                            mApp.m_bConnected = true;
                            // Spec 7.2: successful (re)connect clears the
                            // backoff so the next failure starts at 2s again.
                            mApp.resetReconnect();

                            // FIXME: workaround. for somehow button disappear from client feedback
                            // but we don't encounter this problem.
                            RemoteDVRActivity.mIsPushNotificationSupported = true; //IsSupportPushNotification();
                            RemoteDVRActivity.mIsPushNotificationRegistered = IsPushNotificationRegistered();

                            mIsVirtualControlSupported = IsSupportVirtualControl();
                            mIsPushSchudulingSupported = IsSupportPushScheduling();
                            mIsAdvanceRelayControlSupported = IsSupportAdvanceRelay();

                            RemoteDVRActivity.this.DismissDialog();
//                            updateDebugInfo("connect ok ^_^");
                            Log.i(TAG, "connect ok ^_^, notify: supported="
                                    + Boolean.toString(RemoteDVRActivity.mIsPushNotificationSupported)
                                    + ", registered="
                                    + Boolean.toString(RemoteDVRActivity.mIsPushNotificationRegistered)
                                    + ", relay permission="
                                    + Boolean.toString(mHasRelayPemission));


                            /* Andi025+ S retry connection */
                            mApp.getPreference().setHost(sHost);
                            mApp.getPreference().setPort(nPort.toString());
                            int id = nID;
                            /* Andi025+ E retry connection */
                            //andi105 + notif crash
                            if (id >= 0 && null != mApp.getPeer()) {
                                updateDVRListIconAndVersionAndUuid(id, mApp.getPeer().getChannels().length, mApp.getPeer().getVersion(), mApp.getPeer().getDeviceUUID());
                            }

                            /*andi105+ S crash notif*/
                            if (!RemoteDVRActivity.this.PeerNativeObjectInitialize(true, false, false)) {
                                peerDisconnect();
                                m_bIsTempPaused = true;
                                Log.i(TAG, "peer failed to init deleted temp");
//                                gotoLoginPage();
                            }

                            // set different divide for onvif/DVR
                            if (determineDeviceType(sMethod) == DeviceType.ONVIF) {
                                mApp.getPreference().setPreferenceForIPCam();
                            }

                            mGLView.initializeVisual(mApp.getPeer().getChannels().length, mApp.getPreference().getDivide(), mApp.getPreference().getVideoChbits());
                            mGLView.changeBackgroundColor(Color.TRANSPARENT);

                            /*Andi139+ S zoomable live */
                            setZoomable(mApp.getPreference().getDivide() == 1);
                            /*Andi139+ E zoomable live */
                            RemoteDVRActivity.this.SetPreparing(false);
                            /* Andi025+ S retry connection */
                            mApp.getPeer().save_peer_host = sHost;
                            mApp.getPeer().save_peer_pass = sPass;
                            mApp.getPeer().save_peer_port = nPort;
                            /* Andi025+ E retry connection */

                            /* Andi021+ S makesure correct input data */
                            if (sUser != null) {
                                String sTempUsrName = sUser.toLowerCase(Locale.getDefault());
                                mApp.getPeer().save_peer_user = sTempUsrName.replaceAll("\\s", "");
                            }
                            /* Andi021+ E makesure correct input data */

                            /*Andi111+ S Change connection method after user permission*/
                            if (bNeedToChangeConnection)
                                alertWhenDeviceWantToChangeConnectionMethod();
                            /*Andi111+ E Change connection method after user permission*/
                        } else {
                            RemoteDVRActivity.this.failToConnect();
                        }

                        if (msg.arg1 == Meta.NOTIFICATION_PLAY && connected) {
//                            Intent intent = new Intent(Meta.HANDLE_NOTIFICATION_PLAY);
//                            intent.putExtras(data);
//                            RemoteDVRActivity.this.sendBroadcast(intent);
                            m_bBundle = data;
                            RemoteDVRActivity.this.doNotificationPlay(m_bBundle);
                        }

                        Log.i(TAG, "Connection task is finished");
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HIDE_MAIN_PROGRESS_BAR_ACTION));
                        break;
                    }
                    case Event.PEERSTREAM_SET_HW:
                        if (AppUtility.getBooleanForNeedingFilterHardwareDecoding(RemoteDVRActivity.this)) {
                            break;
                        }

                        boolean currentTryOpenHWdecoder = AppUtility.getBooleanForTryOpenHWdecoder(RemoteDVRActivity.this);
                        if (mApp.getDispatcher() != null) {
                            mApp.getDispatcher().setUsingHardwareDecoding(currentTryOpenHWdecoder, mApp.getDispatcher().getUsingHardwareDecodingChannels(mApp.getPreference()));
                        }
                        if (mDispatcherForPlayingMode != null) {
                            mDispatcherForPlayingMode.setUsingHardwareDecoding(currentTryOpenHWdecoder, mDispatcherForPlayingMode.getUsingHardwareDecodingChannels(mApp.getPreference()));
                        }
                        break;

                    case Event.PEERSTREAM_SET_ACTIVE:
                        Log.i(TAG, "PEERSTREAM_SET_ACTIVE=" + msg.arg1);

                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                            if (mApp.getStream() != null) {
                                if (!mApp.getStream().firstFrameGot)
                                {
                                    return;
                                }
                                mApp.getStream().firstFrameGot = false;
                                mApp.getStream().setActive(msg.arg1);
                                //Andi111+ crash avoidance, notify media dispatcher whether HQ or not
                                mApp.getDispatcher().setHQ(msg.arg1);
                                updateStreamActive(msg.arg1);
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_QUALITY_CHANGED));
                            }
                        }
                        else {
                            if (mStreamForPlayingMode != null) {
                                if (!mStreamForPlayingMode.firstFrameGot)
                                {
                                    return;
                                }
                                mStreamForPlayingMode.firstFrameGot = false;
                                mStreamForPlayingMode.setActive(msg.arg1);
                                mDispatcherForPlayingMode.setHQ(msg.arg1);
                                updateStreamActive(msg.arg1);
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_QUALITY_CHANGED));
                            }
                        }
                        break;
                    case Event.PEER_NATIVEOBJECT_RELEASE:
                        Log.i(TAG, "PEER_NATIVEOBJECT_RELEASE");
                        PeerNativeObjectRelease();
                        break;
                    case Event.PEERSTREAM_SOUND_ON:
                        if (mGLView != null && mGLView.mVisuals != null) {
                            mGLView.mVisuals.enableChannelSound(msg.arg1);
                        }
                        break;
                    case Event.PEERSTREAM_SOUND_OFF:
                        if (mGLView != null && mGLView.mVisuals != null) {
                            mGLView.mVisuals.muteChannelSound();
                        }
                        break;
                    case Event.PEERSTREAM_AUTO_SOUND_ON:
                        if (mGLView != null && mGLView.mVisuals != null) {
                            mGLView.mVisuals.enableAutoChannelSound();
                        }
                        break;
                    case Event.PEERSTREAM_SET_CHANNELS_MASK:
                        try {
                            Log.i(TAG, "RemoteDVR SET_CHANNELS_MASK, PEERSTREAM_SET_CHANNELS_MASK: videoMask=" + msg.arg1 + ", audioMask=" + msg.arg2);
                            mGLView.clean();

                            if (msg.getData() != null) {
                                isStreamPause = msg.getData().getBoolean(Meta.IS_STREAM_PAUSE_KEY, false);
                            }
                            //Andi132+ not connected no need to set
                            DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
                            if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                                if (mApp.getStream() == null || !mApp.m_bConnected) {
                                    Log.w(TAG, "stream is NULL or not connected");
                                    //Log.w(TAG, "stream is NULL");
                                    Thread.sleep(2000);
                                }

                                if (mApp.getStream() != null && mApp.m_bConnected) {
                                    if (!mApp.getStream().firstFrameGot)
                                    {
                                        return;
                                    }
                                    mApp.getStream().firstFrameGot = false;
                                    //if (mPreference.getDivide() > 1)
                                    mApp.getStream().setActive(mStreamActive);
                                    //0x0F(顯示4個Channel) 0x8000
                                    mApp.getStream().setChannelMask(msg.arg1, msg.arg2);
                                }
                            }
                            else {
                                if (mStreamForPlayingMode != null && mApp.m_bConnected) {
                                    if (!mStreamForPlayingMode.firstFrameGot)
                                    {
                                        return;
                                    }
                                    mStreamForPlayingMode.firstFrameGot = false;
                                    mStreamForPlayingMode.setActive(mStreamActive);

                                    // Spec 1.3.2: capture playback time before the
                                    // channel switch, then re-seek so the user stays
                                    // on the same moment instead of being kicked
                                    // back to the segment head.
                                    final int prevV = mLastPlaybackVideoMask;
                                    final int prevA = mLastPlaybackAudioMask;
                                    final int newV = msg.arg1;
                                    final int newA = msg.arg2;
                                    final int capturedYear = mCurrentYear;
                                    final int capturedMonth = mCurrentMonth;
                                    final int capturedDay = mCurrentDay;
                                    final int capturedHour = mCurrentHour;
                                    final int capturedMinute = mCurrentMinute;
                                    final int capturedSecond = mCurrentSecond;

                                    mStreamForPlayingMode.setChannelMask(newV, newA);
                                    mLastPlaybackVideoMask = newV;
                                    mLastPlaybackAudioMask = newA;

                                    if (remotedvr.swiftconnection.playback.ChannelSwitchTimePreserver
                                            .shouldRestoreTime(prevV, prevA, newV, newA)) {
                                        new android.os.Handler(android.os.Looper.getMainLooper())
                                                .postDelayed(new Runnable() {
                                            @Override public void run() {
                                                if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) return;
                                                java.util.Calendar c = java.util.Calendar.getInstance();
                                                c.set(capturedYear, capturedMonth - 1, capturedDay,
                                                        capturedHour, capturedMinute, capturedSecond);
                                                goToTheDateForPlaying(c);
                                            }
                                        }, 500);
                                    }
                                }
                            }

                            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_SET_CHANNELS_MASK));

                            if (msg.obj instanceof String) {
                                switch ((String) msg.obj) {
                                    case Meta.MUTE_CHANNEL_SOUND:
                                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                                            if (mApp.getAudioRender() != null) {
                                                mApp.getAudioRender().pause();
                                            }
                                        }
                                        else {
                                            if (mAudioRenderForPlayingMode != null) {
                                                mAudioRenderForPlayingMode.pause();
                                            }
                                        }
                                        break;
                                    case Meta.ENABLE_CHANNEL_SOUND:
                                    case Meta.ENABLE_AUTO_CHANNEL_SOUND:
                                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                                            if (mApp.getAudioRender() != null) {
                                                mApp.getAudioRender().play();
                                            }
                                        }
                                        else {
                                            if (mAudioRenderForPlayingMode != null) {
                                                mAudioRenderForPlayingMode.play();
                                            }
                                        }
                                        break;
                                }

                                RemoteDVRActivity.this.sendBroadcast(new Intent((String) msg.obj));
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;

                    case Event.PEER_NOTIFICATION_ENABLE:
                        Log.i(TAG, "NOTIFICATION_ENABLE=" + Boolean.toString((Boolean) msg.obj));
                        EnableNotification((Boolean) msg.obj);
                        break;
                    case Event.ASYC_RELESE_RESOURCE:
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.SHOW_MAIN_PROGRESS_BAR_ACTION));
                        Log.i(TAG, "ASYC_RELESE_RESOURCE");
                        asycReleaseResource();
                        asycReleaseResourceDone();
                        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.DISCONNECTED_DVR_ACTION));
                        break;
                    case Event.AUDIO_PAUSE:
                        Log.i(TAG, "AUDIO_PAUSE");
                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                            if (mApp.getAudioRender() != null) {
                                mApp.getAudioRender().pause();
                                mAudioPlaying = false;
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_SOUND_OFF));
                            }
                        }
                        else {
                            if (mAudioRenderForPlayingMode != null) {
                                mAudioRenderForPlayingMode.pause();
                                mAudioPlaying = false;
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_SOUND_OFF));
                            }
                        }
                        break;
                    case Event.AUDIO_PLAY:
                        Log.i(TAG, "AUDIO_PLAY");
                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                            if (mApp.getAudioRender() != null) {
                                mApp.getAudioRender().play();
                                mAudioPlaying = true;
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_SOUND_ON));
                            }
                        }
                        else {
                            if (mAudioRenderForPlayingMode != null) {
                                mAudioRenderForPlayingMode.play();
                                mAudioPlaying = true;
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_SOUND_ON));
                            }
                        }
                        break;
                    case Event.TWOWAY_START:
                        if (ContextCompat.checkSelfPermission(mContext,
                                Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                            requestPermission(android.Manifest.permission.RECORD_AUDIO,
                                    Meta.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_ON);
                            return;
                        }

                        if (m_bTwoWayActive) {
                            return;
                        }

                        Log.i(TAG, "TWOWAY_START");
                        try {
                            // crash avoidance
                            m_bTwoWayActive = true;
                            twoWayStart();
                            twoWaySend();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case Event.TWOWAY_STOP:
                        if (ContextCompat.checkSelfPermission(mContext,
                                Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                            requestPermission(android.Manifest.permission.RECORD_AUDIO,
                                    Meta.REQUEST_PERMISSION_REACORD_ADUIO_TWOWAY_OFF);
                            return;
                        }

                        Log.i(TAG, "TWOWAY_STOP");
                        try {
                            // crash avoidance
                            m_bTwoWayActive = false;
                            twoWayStop();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        break;
                    case Event.RESET_SCREEN:
                        int currentDivide = mApp.getPreference().getDivide();
                        switch (currentDivide) {
                            case 4:
                                if (mApp.getPeer().getChannels().length > 4) {
                                    mContext.gotoNextVisual(9, 0);
                                }
                                else if (mApp.getPeer().getChannels().length <= 4) {
                                    mContext.gotoNextVisual(4, 0);
                                }
                                break;
                            case 9:
                                if (mApp.getPeer().getChannels().length > 9) {
                                    mContext.gotoNextVisual(16, 0);
                                }
                                else {
                                    mContext.gotoNextVisual(4, 0);
                                }
                                break;
                            default:
                                if (mApp.getPeer().getChannels().length > 1) {
                                    mContext.gotoNextVisual(4, 0);
                                }
                                break;
                        }
                        break;
                    case Event.SNAPSHOT:
                        if (!mApp.m_bConnected || mGLView == null) {
                            return;
                        }

                        if (ContextCompat.checkSelfPermission(mContext,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            requestPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                    Meta.REQUEST_PERMISSION_WRITE_FILE_TO_STORAGE);
                            return;
                        }

                        // call GLPanel's snapshot function
                        if (mGLView != null) {
                            mGLView.DoSnapshot(m_screenshotConf);
                        }
//                        Bitmap screenShot = getScreenShotBitmap(mGLView);
//                        storeImage(screenShot);
                        break;

                    case Event.PEER_PLAYING_INIT:
                        Log.i(TAG, "PEER_INIT_AND_CONNECT");
//                        PeerNativeObjectInitialize(true, false, true);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try{
                                    PeerNativeObjectInitialize(true, false, true);
                                }catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });




//                        mGLView.initializeVisual(mPeer.getChannels().length, mPreference.getDivide(), mPreference.getVisualID());
                        break;
                    case Event.PLAYING_MODE_RELEASE:
                        PlayingModeRelease();
                        break;
                    case Event.PEERSTREAM_PAUSE:
                        Log.i(TAG, "PEERSTREAM_PAUSE");
                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                            if (mApp.getStream() != null) {
                                Log.d(TAG, "PEERSTREAM_PAUSE: stream is not null");
//                                if (!mApp.getStream().firstFrameGot)
//                                {
//                                    return;
//                                }
                                mApp.getStream().firstFrameGot = false;
                                isStreamPause = true;
                                mApp.getStream().pause();
                                mApp.getStream().setChannelMask(0, 0);
                                if (msg.getData() != null) {
                                    Intent sentIntent = new Intent(Meta.HANDLE_STREAM_PAUSE);
                                    sentIntent.putExtras(msg.getData());
                                    RemoteDVRActivity.this.sendBroadcast(sentIntent);
                                }
                            }
                        }
                        else {
                            if (mStreamForPlayingMode != null) {
                                Log.d(TAG, "PEERSTREAM_PAUSE: stream is not null");
//                                if (!mStreamForPlayingMode.firstFrameGot)
//                                {
//                                    return;
//                                }
                                mStreamForPlayingMode.firstFrameGot = false;
                                isStreamPause = true;
                                mStreamForPlayingMode.pause();
                                mStreamForPlayingMode.setChannelMask(0, 0);
                                if (msg.getData() != null) {
                                    Intent sentIntent = new Intent(Meta.HANDLE_STREAM_PAUSE);
                                    sentIntent.putExtras(msg.getData());
                                    RemoteDVRActivity.this.sendBroadcast(sentIntent);
                                }
                            }
                        }
                        break;
                    case Event.PEERSTREAM_PLAY:
                        Log.i(TAG, "PEERSTREAM_PLAY");
                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                            if (mApp.getStream() != null) {
                                mStreamForPlayingMode.start();
                                resetStreamView(false);
                                mApp.getStream().firstFrameGot = false;
                                isStreamPause = false;
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_PLAY));
//                                if (mApp.getStream().play()) {
//                                    isStreamPause = false;
//                                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_PLAY));
//                                }
                            }
                        }
                        else {
                            if (mStreamForPlayingMode != null) {
                                resetStreamView(false);
                                RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_PLAY));
//                                if (mStreamForPlayingMode.play()) {
//                                    isStreamPause = false;
//                                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_PLAY));
//                                }
                            }
                        }
                        break;
                    case Event.PEERSTREAM_STEP:
                        Log.i(TAG, "PEERSTREAM_STEP");
                        if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                            if (mApp.getStream() != null) {
                                if (!mApp.getStream().firstFrameGot)
                                {
                                    return;
                                }
                                mApp.getStream().firstFrameGot = false;
                                mApp.getStream().step();
                            }
                        }
                        else {
                            if (mStreamForPlayingMode != null) {
                                if (!mStreamForPlayingMode.firstFrameGot)
                                {
                                    return;
                                }
                                mStreamForPlayingMode.firstFrameGot = false;
                                mStreamForPlayingMode.step();
                            }
                        }
                        break;
                    case Event.PEERSTREAM_SET_SPEED:
                        if (mStreamForPlayingMode != null) {
                            if (!mStreamForPlayingMode.firstFrameGot)
                            {
                                return;
                            }
                            mStreamForPlayingMode.firstFrameGot = false;
                            // Bug fix: rapid-tap on the speed button can
                            // post SET_SPEED messages whose obj is null
                            // (e.g. if the sender was racing a teardown).
                            // Unboxing null → NPE crash. Fall back to the
                            // last known play speed.
                            double speedArg = PlaybackSpeedGuard.resolve(
                                    msg.obj, mPlaySpeedForRewind);
                            if (isStreamPause == false) {
                                mStreamForPlayingMode.setSpeed(speedArg);
                            }
                            mPlaySpeedInString = String.format("%.1fx", speedArg);
                            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_SET_SPEED));
                        }
                        break;
                    case Event.PEERSTREAM_REWIND:
                        if (mStreamForPlayingMode != null) {
                            if (!mStreamForPlayingMode.firstFrameGot)
                            {
                                return;
                            }
//                            mStreamForPlayingMode.firstFrameGot = false;
                            mPlaySpeedForRewind = (mPlaySpeedForRewind == 1.0) ? -2.0 : (mPlaySpeedForRewind == -32.0) ? -2.0 : mPlaySpeedForRewind * 2;
                            if (isStreamPause == false) {
                                mStreamForPlayingMode.setSpeed(mPlaySpeedForRewind);
                            }
                            else
                            {
                                if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                                    if (mApp.getStream() != null) {
                                        mStreamForPlayingMode.start();
                                        resetStreamView(false);
                                        mApp.getStream().firstFrameGot = false;
                                        isStreamPause = false;
                                    }
                                }
                                else {
                                    if (mStreamForPlayingMode != null) {
                                        resetStreamView(false);
                                    }
                                }
                                mPlaySpeedForRewind = 1.0;
                                mStreamForPlayingMode.setSpeed(mPlaySpeedForRewind);
                            }
                            mPlaySpeedInString = String.format("%.1fx", mPlaySpeedForRewind);
                            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_REWIND));
                        }
                        break;
                    case Event.PEERSTREAM_REWIND_RESTORE:
                        if (mStreamForPlayingMode != null) {
                            if (!mStreamForPlayingMode.firstFrameGot)
                            {
                                return;
                            }
//                            mStreamForPlayingMode.firstFrameGot = false;

                            if (isStreamPause == false) {
                                mPlaySpeedForRewind = 1.0;
                                mStreamForPlayingMode.setSpeed(mPlaySpeedForRewind);
                            }

                            mPlaySpeedInString = "1.0x";
                            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_REWIND_RESTORE));
                        }
                        break;
                    case Event.PEERSTREAM_FORWARD:
                        if (mStreamForPlayingMode != null) {
                            if (!mStreamForPlayingMode.firstFrameGot)
                            {
                                return;
                            }
                            mPlaySpeedForForward = (mPlaySpeedForForward == 32.0) ? 2.0 : mPlaySpeedForForward * 2;
                            if (isStreamPause == false) {
                                mStreamForPlayingMode.setSpeed(mPlaySpeedForForward);
                            }
                            else
                            {
                                if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                                    if (mApp.getStream() != null) {
                                        mStreamForPlayingMode.start();
                                        resetStreamView(false);
                                        mApp.getStream().firstFrameGot = false;
                                        isStreamPause = false;
                                    }
                                }
                                else {
                                    if (mStreamForPlayingMode != null) {
                                        resetStreamView(false);
                                    }
                                }
                                mPlaySpeedForForward = 1.0;
                                mStreamForPlayingMode.setSpeed(mPlaySpeedForForward);
                            }
                            mPlaySpeedInString = String.format("%.1fx", mPlaySpeedForForward);
                            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_FORWARD));
                        }
                        break;
                    case Event.PEERSTREAM_FORWARD_RESTORE:
                        if (mStreamForPlayingMode != null) {
                            if (!mStreamForPlayingMode.firstFrameGot)
                            {
                                return;
                            }
//                            mStreamForPlayingMode.firstFrameGot = false;
                            if (isStreamPause == false) {
                                mPlaySpeedForForward = 1.0;
                                mStreamForPlayingMode.setSpeed(mPlaySpeedForForward);
                            }
                            mPlaySpeedInString = "1.0x";
                            RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_FORWARD_RESTORE));
                        }
                        break;
                    case Event.PEERSTREAM_SEEK_PLAY:
                        Log.i(TAG, "play, PEERSTREAM_SEEK_PLAY");
                        StreamSeekPlay((Long) msg.obj);
                        break;
                    case Event.PEERSTREAM_DO_BACKUP: {
                        //if (ContextCompat.checkSelfPermission(mContext, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        //    requestPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        //            Meta.REQUEST_PERMISSION_WRITE_FILE_FOR_BACKUP);
                        //    return;
                        //}


                        if (msg.getData() != null && msg.getData().getSerializable( Meta.SELECTED_CHANNELS_KEY ) != null) {
                            RemoteDVRActivity.this.sendBroadcast( new Intent( Meta.SHOW_MAIN_PROGRESS_BAR_ACTION ) );
                            HashMap<Integer, Boolean> m_selected_channels = (HashMap<Integer, Boolean>) msg.getData().getSerializable( Meta.SELECTED_CHANNELS_KEY );
                            mBackupManager.setBackupTimeRange( mCurrentYear, mCurrentMonth, mCurrentDay, mCurrentHour, mCurrentMinute, mCurrentSecond, true );
                            mBackupManager.setBackupTimeRange( mEndYear, mEndMonth, mEndDay, mEndHour, mEndMinute, mEndSecond, false );
                            mBackupManager.setChannelBits( m_selected_channel_bits );
                            boolean isSuccessful = mBackupManager.startBackupStream( mApp.getPreference().getHost(), m_selected_channels );
                            RemoteDVRActivity.this.sendBroadcast( new Intent( Meta.HIDE_MAIN_PROGRESS_BAR_ACTION ) );
                            Intent intent = new Intent( Meta.HANDLE_FINISH_DOING_BACKUP );
                            intent.putExtra( Meta.IS_SUCCESSFUL_DOING_BACKUP_KEY, isSuccessful );
                            RemoteDVRActivity.this.sendBroadcast( intent );
                        }
                        break;
                    }
                    case Event.PEERPTZ_INIT: {
                        if (null != mApp.getPeer().getChannels()[mApp.getPreference().getVisualID()]) {
                            RemoteDVRActivity.mPTZ = mApp.getPeer().getChannels()[mApp.getPreference().getVisualID()].getVideo().getPTZ();
                        } else {
                            RemoteDVRActivity.mPTZ = mApp.getPeer().getPTZ();
                        }

                        if (RemoteDVRActivity.this.mGLView != null) {
                            RemoteDVRActivity.this.mGLView.setMode(GLTouchGestureListener.ControlMode.PTZ);
                        }

                        if (RemoteDVRActivity.mPTZ != null) {
                            Intent intent = new Intent(Meta.GET_PTZ_COUNT);
                            int[] preset = mPTZ.getAvailablePreset();
                            intent.putExtra(Meta.AVAILABLE_PRESET_LENGTH_KEY, preset.length);
                            RemoteDVRActivity.this.sendBroadcast(intent);
                            RemoteDVRActivity.this.mAvailablePresetLength = preset.length;
                        }
                        break;
                    }
                    case Event.PEERPTZ_MOVE: {
                        Log.i(TAG, "PEERPTZ_MOVE");
                        if (mPTZ != null && mPTZ.mMovingCount <= 3) {
                            mPTZ.mIsMoving = true;
                            PointF value = (PointF) msg.obj;
                            mPTZ.move(value.x, value.y, false);
                            mPTZ.mMovingCount += 1;
                        }
                        break;
                    }
                    case Event.PEERPTZ_ZOOMIN: {
                        Log.i(TAG, "PEERPTZ_ZOOMIN");
                        if (mPTZ != null && mPTZ.canZoom()) {
                            mPTZ.doZoom(1.0, false);
                        }
                        break;
                    }
                    case Event.PEERPTZ_ZOOMOUT: {
                        Log.i(TAG, "PEERPTZ_ZOOMOUT");
                        if (mPTZ != null && mPTZ.canZoom()) {
                            mPTZ.doZoom(-1.0, false);
                        }
                        break;
                    }
                    case Event.PEERPTZ_IRISOPEN: {
                        Log.i(TAG, "PEERPTZ_IRISOPEN");
                        if (mPTZ != null && mPTZ.canIris()) {
                            mPTZ.doIris(1.0, false);
                        }
                        break;
                    }
                    case Event.PEERPTZ_IRISCLOSE: {
                        Log.i(TAG, "PEERPTZ_IRISCLOSE");
                        if (mPTZ != null && mPTZ.canIris()) {
                            mPTZ.doIris(-1.0, false);
                        }
                        break;
                    }
                    case Event.PEERPTZ_FOCUSIN: {
                        Log.i(TAG, "PEERPTZ_FOCUSIN");
                        if (mPTZ != null && mPTZ.canFocus()) {
                            mPTZ.doFocus(1.0, false);
                        }
                        break;
                    }
                    case Event.PEERPTZ_FOCUSOUT: {
                        Log.i(TAG, "PEERPTZ_FOCUSOUT");
                        if (mPTZ != null && mPTZ.canFocus()) {
                            mPTZ.doFocus(-1.0, false);
                        }
                        break;
                    }
                    case Event.PEERPTZ_GOPRESET: {
                        Log.i(TAG, "PEERPTZ_GOPRESET=" + msg.arg1);
                        if (mPTZ != null && mPTZ.canPreset()) {
                            mPTZ.goPreset(msg.arg1);
                        }
                        break;
                    }
                    case Event.PEERPTZ_SETPRESET: {
                        Log.i(TAG, "PEERPTZ_SETPRESET=" + msg.arg1);
                        if (mPTZ != null && mPTZ.canPreset()) {
                            mPTZ.setPreset(msg.arg1);
                        }
                        break;
                    }
                    case Event.PEERPTZ_AUTO: {
                        if (mPTZ != null) {
                            if (mPTZ.canAutoFocus()) {
                                mPTZ.doAutoFocus();
                            }
                            if (mPTZ.canAutoIris()) {
                                mPTZ.doAutoIris();
                            }
                        }
                        break;
                    }
                    case Event.PEERPTZ_STOP: {
                        Log.i(TAG, "PEERPTZ_STOP");
                        if (mPTZ != null) {
                            mPTZ.stop();
                            mPTZ.mMovingCount = 0;
                        }
                        break;
                    }
                    case Event.PEERPTZ_RELEASE: {
                        mPTZ = null;
                        if (RemoteDVRActivity.this.mGLView != null) {
                            RemoteDVRActivity.this.mGLView.setMode(GLTouchGestureListener.ControlMode.NONE);
                        }
                        break;
                    }
                    case Event.PEERLOG_GET_LOG_LIST: {
                        try{
                            LiveModeRelease();

                            DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
                            Peer peer = mApp.getPeer();
                            if (peer != null) {
                                mLogs = peer.getLogList();
                            }

                            HashMap<Integer, Boolean> selectedChannels = (HashMap<Integer, Boolean>) msg.getData().getSerializable(Meta.SELECTED_CHANNELS_KEY);
                            RemoteDVRActivity.this.updateLogList(selectedChannels);
                        } catch(Exception e){
                            e.printStackTrace();
                        }
                        break;
                    }
                    case Event.PEERLOG_UPDATE_LOG_LIST: {
                        if (msg.getData() != null) {
                            HashMap<Integer, Boolean> selectedChannels = (HashMap<Integer, Boolean>) msg.getData().getSerializable(Meta.SELECTED_CHANNELS_KEY);
                            RemoteDVRActivity.this.updateLogList(selectedChannels);
                        }
                        break;
                    }
                    default:
                        Log.i(TAG, "Unsupport Event=" + msg.what);
                        break;
                }
            }
        };
    }

    private void checkRelayPermission() {
        final DVRApplication mApp = (DVRApplication) this.getApplication();
//        mHasRelayPemission = mApp.getPeer().hasPermission(PeerPermission.Relay);
        mHasRelayPemission = mApp.getPeer().isRelaySupported();
        mHasRelayPemission &= RemoteDVRActivity.this.getResources().getBoolean(R.bool.enableRelay);
    }

    private void updateDVRListIconAndVersionAndUuid(int id, int channel, String version, String uuid) {
        ContentValues values = new ContentValues();
        values.put(DVRHosts.DVR.CHANNEL, Integer.toString(channel));
        values.put(DVRHosts.DVR.VERSION, version);

        Log.i(TAG, "uuid = " + uuid);
        values.put(DVRHosts.DVR.UUID, uuid);

        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        Uri uri = mApp.getURIById(id);
        getContentResolver().update(uri, values, null, null);
    }

    synchronized private void updateStreamActive(int value) {
        mStreamActive = value; // 1: main stream, 0: sub stream
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        mApp.getPreference().setStreamActive(value);
    }

    protected void initializeStreamConfig() {
        try {
            updateStreamActive(getResources().getInteger(R.integer.initialStreamQuality));
        } catch (Exception e) {
            updateStreamActive(0);
        }
    }

    private void asycReleaseResource() {
        isStreamPause = false;
        DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        mApp.m_bConnected = false;
        mGLView.changeBackgroundColor(Color.BLACK);
        try {
            int nRetry = 0;
            while (Preparing()) {
                if (nRetry >= 3) {
                    if (m_p2pRobot != null)
                        m_p2pRobot.tunnelDisconnenct(); //m_p2pRobot.tunnelDestroy();
                    return;
                }
                Log.d(TAG, "RemoteDVR, Waiting for connection finish");
                nRetry++;
//                System.gc();
                Thread.sleep(300); // wait until finish connecting
            }

            if (m_p2pRobot != null)
                m_p2pRobot.tunnelDisconnenct();

            /*
             * Andi043+ S fix app crash when re-enter livestream while
             * twoway audio still active
             */

//            if (m_bTwoWayActive && null != mStreamPopup) {
//                mStreamPopup.DoTwoWayStop(RemoteDVRActivity.this);
//            }
            /*
             * Andi043+ E fix app crash when re-enter livestream while
             * twoway audio still active
             */

            if (mApp.getStream() != null && !m_isP2PConnection) {
                Log.d(TAG, "RemoteDVR, PEERSTREAM_SET_CHANNELS_MASK: videoMask=" + 0 + ", audioMask=" + 0);
                mApp.getStream().setChannelMask(0, 0);
            }

            if (mApp.getAudioRender() != null) {
                mApp.getAudioRender().release();
            }

//            System.gc();

        } catch (Exception e) {
            e.printStackTrace();
        }

        /*Andi 132+ S delete takes more time, so we sleep for a while to make sure all closed*/
        try {
            if (Objects.nonNull( mApp ) && Objects.nonNull( mApp.getStream())) {
                mApp.getStream().deleteStreamListener();
                doDeleteIfNeeded();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        /*Andi 132+ E delete takes more time, so we sleep for a while to make sure all closed*/
    }

    private void asycReleaseResourceDone() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
//                gotoLoginPage();
                m_asycReleasing = false;
                mAvailablePresetLength = -1;
            }
        });
    }
    // Orbit-end

    static boolean socketConnectionTest(String host, int port) {
        Socket socket = null;
        boolean reachable = false;
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), 8000);

            reachable = true;
        } catch (Exception e) {
            e.printStackTrace();
            reachable = false;
        } finally {
            if (socket != null)
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    reachable = false;
                }
        }
        return reachable;
    }

    protected boolean createPeer(String host, int port, String user, String password, DeviceType type, boolean tryOthers) {
        Log.d(TAG, "[CreatePeer] " + user + ":" + password + "@" + host + ":" + port);
        final DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
        mApp.createPeer();
        mApp.getPeer().setVideoLossChangedListener(-1, new NativeBaseObject.VideoLossChangedListener() {

            @Override
            public void onVideoLossChanged(NativeBaseObject object, int mId, VideoLossChangedEventArgs args) {
                mApp.getPreference().setVideoLossState(args);

                Intent intent = new Intent(Meta.HANDLE_VIDEO_LOSS_CHANGED);
                intent.putExtra(Meta.VIDEO_LOSS_CHANGED_EVENT_ARGS_KEY, args);
                RemoteDVRActivity.this.sendBroadcast(intent);
            }
        });

        mApp.getPeer().setVideoMotionChangedListener(-1, new NativeBaseObject.VideoMotionChangedListener() {

            @Override
            public void onVideoMotionChanged(NativeBaseObject object, int mId, VideoMotionChangedEventArgs args) {
                mApp.getPreference().setVideoMotionState(args);

                Intent intent = new Intent(Meta.HANDLE_VIDEO_MOTION_CHANGED);
                intent.putExtra(Meta.VIDEO_MOTION_CHANGED_EVENT_ARGS_KEY, args);
                RemoteDVRActivity.this.sendBroadcast(intent);
            }
        });

		/*mApp.getPeer().setErrorOccurredListener(new ErrorOccurredListener() {

			@Override
			public void onErrorOccurred(NativeBaseObject object,
					ErrorOccurredEventArgs args) {
				// Andi013 + solve 24 channels idk why peer always return error
				// on 24 channels
				if (null != args)
					mApp.OnErrorOccured();
			}
		});*/

        if (!mApp.getPeer().connect(host, port, user, password, type.getModule(), true, getResources().getString(R.string.oem), getResources().getBoolean(R.bool.isSupportedCapital)))
            return false;

        return true;
    }

    public void requestPermission(String permission, int requestCode) {
        if (ContextCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED) {

            // request permission
            ActivityCompat.requestPermissions(this,
                    new String[]{ permission },
                    requestCode);
        }
    }

    /* Start for Playing Mode */
    public void initializePlay(Bundle bundle) {
        if (bundle != null) {
//            this.mPreferenceForPlayingMode = new Preference();
            // normal play
            if (bundle.getInt(DisplayActivity.NotificationId, -1) < 0) {
                synchronized (RemoteDVRActivity.this) {
                    DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
                    if (mPlayTime == null)
                    {
                        mPlayTime = new DateTime(bundle.getInt(Meta.PLAY_DATETIME_YEAR),
                                bundle.getInt(Meta.PLAY_DATETIME_MONTH) + 1,
                                bundle.getInt(Meta.PLAY_DATETIME_DAY),
                                bundle.getInt(Meta.PLAY_DATETIME_HOUR),
                                bundle.getInt(Meta.PLAY_DATETIME_MINUTE),
                                bundle.getInt(Meta.PLAY_DATETIME_SENCOND),
                                true,
                                mApp.getPeer());
                    }
                }
                mIsNotifyPlay = false;
//                SetChannel(bundle.getInt(Meta.PLAY_CHANNEL), bundle.getInt(Meta.PLAY_DIVIDE), bundle.getInt(Meta.PLAY_VISUALID));
            }
            // notification play
            else {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(bundle.getLong(DisplayActivity.NotificationWatchDateTime) * 1000);

                try {
                    synchronized (RemoteDVRActivity.this) {
                        if (mPlayTime == null)
                        {
                            DVRApplication mApp = (DVRApplication) RemoteDVRActivity.this.getApplication();
                            mPlayTime = new DateTime(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), c.get(Calendar.SECOND), true, mApp.getPeer());
                            //因為要傳送 UTC+0，所以要減去 Calendar 預設的8hr，-TZ + DST是因為建立 DateTime 時會 +TZ - DST
                            long timeInPeer = bundle.getLong(DisplayActivity.NotificationWatchDateTime) - AppUtility.getDefaultOffsetInSecond() - mPlayTime.getTZ() + mPlayTime.getDST();
                            c.setTimeInMillis(timeInPeer * 1000);
                            mPlayTime = new DateTime(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), c.get(Calendar.SECOND), true, mApp.getPeer());
                        }
                    }
                } catch(Exception e){
                    Log.e(TAG, "ERROR in InitializePlay");
                    e.printStackTrace();
                }
                /*Andi051+ E Fix if no playback then play live*/
                mIsNotifyPlay = true;
//                SetChannelNotification(bundle.getInt(DisplayActivity.NotificationWatchChannel));
            }

            mSeektimeValue = mPlayTime.getTime();
        }
    }

//    void SetChannel(int nChannel, int nDivide, int nVisualID) {
//        int divide = nDivide;
//        int count  = nVisualID;
//
//        /*Andi+ S time search wrong playback channel*/
//        if (-1 != nDivide && -1 != nVisualID) {
//            mPreferenceForPlayingMode.setDivide(nDivide);
//            mPreferenceForPlayingMode.setVisualID(nVisualID);
//            mPreferenceForPlayingMode.setVideoChbits(nChannel);
//            if (nDivide == 1) {
//                mPreferenceForPlayingMode.setAudioChBits(nChannel);
//            }
//            else {
//                mPreferenceForPlayingMode.setAudioChBits(0);
//            }
//        } else {
//            /*Andi+ E time search wrong playback channel*/
//            if (nChannel >= 0) {
//                divide = 1;
//            }
//            else {
//                count = ((DVRApplication) getApplication()).getPeer().getChannels().length;
//
//                switch (count) {
//                    case 4:
//                        divide = 4;
//                        break;
//                    case 8:
//                    case 9:
//                        divide = 9;
//                        break;
//                    case 10:
//                    case 16:
//                    case 20:
//                    case 24:
//                    case 25:
//                    case 32:
//                        divide = 16;
//                        break;
//
//                    default:
//                        Log.e(TAG, "unspport multi-divide");
//                        break;
//                }
//            }
//            mPreferenceForPlayingMode.setDivide(divide);
//            switch (divide) {
//                case 1:
//                {
//                    int vbits = 1 << nChannel;
//                    mPreferenceForPlayingMode.setVisualID(nChannel);
//                    mPreferenceForPlayingMode.setVideoChbits(vbits);
//                    mPreferenceForPlayingMode.setAudioChBits(vbits);
//                }
//                break;
//
//                default:
//                {
//                    mPreferenceForPlayingMode.setVisualID(0);
//
//                    int bits = 0;
//                    for (int i = 0; i < count; i++)
//                        bits |= (1 << i);
//                    mPreferenceForPlayingMode.setVideoChbits(bits);
//                }
//                break;
//            }
//            //Andi+ time search wrong playback channel*/
//        }
//    }

//    /*Andi+ S time search wrong playback channel*/
//    void SetChannelNotification(int channel) {
//        int divide = 0;
//        int count  = 0;
//
//        if (channel >= 0) {
//            divide = 1;
//        }
//        else {
//            count = ((DVRApplication) getApplication()).getPeer().getChannels().length;
//
//            switch (count) {
//                case 4:
//                    divide = 4;
//                    break;
//                case 8:
//                case 9:
//                    divide = 9;
//                    break;
//                case 10:
//                case 16:
//                case 20:
//                case 24:
//                case 25:
//                case 32:
//                    divide = 16;
//                    break;
//
//                default:
//                    Log.e(TAG, "unspport multi-divide");
//                    break;
//            }
//        }
//
//        mPreferenceForPlayingMode.setDivide(divide);
//
//        switch (divide) {
//            case 1:
//            {
//                int vbits = 1 << channel;
//                mPreferenceForPlayingMode.setVisualID(channel);
//                mPreferenceForPlayingMode.setVideoChbits(vbits);
//                mPreferenceForPlayingMode.setAudioChBits(vbits);
//            }
//            break;
//
//            default:
//            {
//                mPreferenceForPlayingMode.setVisualID(0);
//
//                int bits = 0;
//                for (int i = 0; i < count; i++)
//                    bits |= (1 << i);
//                mPreferenceForPlayingMode.setVideoChbits(bits);
//            }
//            break;
//        }
//    }
//    /*Andi+ E time search wrong playback channel*/

    protected void StreamSeekPlay(long seekTime) {
        Log.d(TAG, "StreamSeekPlay");
        RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.SHOW_MAIN_PROGRESS_BAR_ACTION));
        StreamCreate(seekTime);
        StreamStart();
    }

    protected void StreamCreate(long time) {
        Log.d(TAG, "StreamCreate");
        if (mStreamForPlayingMode != null)
            PlayingModeRelease();

        final DVRApplication app = (DVRApplication) getApplication();
//        synchronized (RemoteDVRActivity.this) {
            long shift = time - mPlayTime.getTime();
            mPlayTime = mPlayTime.add((int) shift);
            Log.d(TAG, "st= " + mSeektimeValue + ", shift= " + shift + ", pt= " + mPlayTime.getTime());

            if (app.getStream() != null) {
                app.getStream().deleteStreamListener();
                app.getStream().setChannelMask(0, 0);
                app.getStream().release();
                app.mStream = null;
            }

            if (app.getDispatcher() != null) {
                app.getDispatcher().release();
                app.mDispatcher = null;
            }

            if (app.getAudioRender() != null) {
                app.getAudioRender().release();
                app.mAudioRender = null;
            }
//        }

//        try {
//            Thread.sleep(3 * 1000);
//            // Do some stuff
//        } catch (Exception e) {
//            e.getLocalizedMessage();
//        }

        mAudioRenderForPlayingMode = new AudioRender();
        int cpus = DVRApplication.GetAvailableProcessorNumber();
        mDispatcherForPlayingMode = new MediaDispatcher(app.getPeer().getChannels().length, cpus, mGLView.getRender(), mAudioRenderForPlayingMode);
        mDispatcherForPlayingMode.setVideoRender(mGLView.getRender());
        mStreamForPlayingMode = new PeerStream(RemoteDVRActivity.this);

        app.getPeer().createRecordedStream(getResources().getBoolean(R.bool.isSupportedCapital), mPlayTime, mStreamForPlayingMode);
        // NOTE: setDownloadLimit 走不通（dispose 卡死 + 沒真省頻寬），已移除。
        mStreamForPlayingMode.setDispatcher(mDispatcherForPlayingMode);

        mStreamForPlayingMode.setVideoArrivedEventListener(-1, new NativeBaseObject.VideoArrivedEventListener() {
            @Override
            public void onVideoArrived(NativeBaseObject stream, int mId, long dateTime) {
                Intent streamDatetimeIntent = new Intent(Meta.HANDLE_STREAM_DATETIME_ACTION);
                streamDatetimeIntent.putExtra(Meta.DATETIME_KEY, dateTime);
                RemoteDVRActivity.this.sendBroadcast(streamDatetimeIntent);

                PeerStream s = (PeerStream) stream;

                if (Configuration.ORIENTATION_PORTRAIT == RemoteDVRActivity.this.getResources().getConfiguration().orientation) {
                    Intent streamIntent = new Intent(Meta.HANDLE_STREAM_DOWNLOAD_RATE_ACTION);
                    streamIntent.putExtra(Meta.DOWNLOAD_RATE_KEY, s.getDownloadRate());
                    RemoteDVRActivity.this.sendBroadcast(streamIntent);
                }

                if (isStreamPause) {
                    // Bug fix: don't call pause() on a stream that is being
                    // released — the native callback thread can re-enter
                    // SSL_shutdown on a half-closed socket and SIGSEGV.
                    PeerStream localStream = mStreamForPlayingMode;
                    if (!sPlaybackReleasing && localStream != null && localStream == s) {
                        try {
                            localStream.pause();
                        } catch (Throwable t) {
                            Log.w(TAG, "onVideoArrived pause() skipped: " + t.getMessage());
                        }
                    }
                }

                if (!s.firstFrameGot) {
                    s.firstFrameGot = true;
                    mGLView.mTouchGestureListener.isStoppingClicking = false;
                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HIDE_MAIN_PROGRESS_BAR_ACTION));
                    RemoteDVRActivity.this.sendBroadcast(new Intent(Meta.HANDLE_STREAM_FIRSTFRAMEGOT));

                    //Andi023+ Timer
                    m_bIsFirstFrame = true;

                    if (mSeeking) {
                        Intent intent = new Intent(Meta.UPDATE_SEEKBAR);
                        intent.putExtra(Meta.UPDATE_SEEKBAR_KEY, 0);
                        RemoteDVRActivity.this.sendBroadcast(intent);
                    }
                }
            }
        });

        mStreamForPlayingMode.setAudioArrivedEventListener(-1, new NativeBaseObject.AudioArrivedEventListener() {
            @Override
            public void onAudioArrived(NativeBaseObject stream, int mId) {
            }
        });

        mStreamForPlayingMode.setErrorOccurredListener(-1, new NativeBaseObject.ErrorOccurredListener() {
            @Override
            public void onErrorOccurred(NativeBaseObject object, int mId, ErrorOccurredEventArgs args) {
                Log.i(TAG, "onErrorOccurred !!!!!!!!!!!!!!!!!!!!!");
                DoErrorOccurred();
            }
        });
    }

    /**
     * Debug 模式：是否要把影像串流的下載頻寬掐到最低（不抓影像資料）。
     * 由 dev_prefs.xml 的 debug_no_video 控制，預設 true 以利在低頻寬環境（如 USB tether）開發。
     */
    protected boolean isDebugNoVideoBandwidth() {
        try {
            return getSharedPreferences("dev_prefs", MODE_PRIVATE).getBoolean("debug_no_video", true);
        } catch (Throwable t) {
            return false;
        }
    }

    protected void StreamStart() {
        // check if back pressed or not
        if (!RemoteDVRActivity.m_stopping) {
//            if (this.mGLView != null && this.mGLView.mTouchGestureListener != null) {
//                this.mGLView.mTouchGestureListener.isStoppingClicking = true;
//            }

//            isStreamPause = false;
            mStreamForPlayingMode.setActive(mStreamActive);
            RemoteDVRActivity.mPlaySpeedForRewind = 1.0;
            RemoteDVRActivity.mPlaySpeedForForward = 1.0;
            RemoteDVRActivity.mPlaySpeedInString = "1.0x";
            //mStreamForPlayingMode.setSpeed(1.0);
//            DVRApplication app = (DVRApplication) getApplication();
//            this.mStreamForPlayingMode.setChannelMask(app.getPreference().getVideoChbits(), app.getPreference().getAudioChBits());
            mStreamForPlayingMode.start();
            this.resetStreamView(RemoteDVRActivity.isStreamPause);
            this.sendBroadcast(new Intent(Meta.START_PLAYBACK_STREAM));
            this.sendBroadcast(new Intent(Meta.FINISH_DECODE_STREAM_VIEW));
        }
    }

    protected void PlayingModeRelease() {
//        synchronized (RemoteDVRActivity.this) {
            // Bug fix: flag the teardown so in-flight video-arrived callbacks
            // skip re-entering pause(); then drop listeners, give the native
            // callback thread a short barrier to drain, and only then delete.
            sPlaybackReleasing = true;
            if (mStreamForPlayingMode != null) {
                mStreamForPlayingMode.deleteStreamListener();
                try {
                    Thread.sleep(200);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                mStreamForPlayingMode.setChannelMask(0, 0);
                mStreamForPlayingMode.release();
                mStreamForPlayingMode = null;
            }
            sPlaybackReleasing = false;

            if (mDispatcherForPlayingMode != null) {
                mDispatcherForPlayingMode.release();
                mDispatcherForPlayingMode = null;
            }

            if (mAudioRenderForPlayingMode != null) {
                mAudioRenderForPlayingMode.release();
                mAudioRenderForPlayingMode = null;
            }
//        }

//        try {
//            Thread.sleep(3 * 1000);
//            // Do some stuff
//        } catch (Exception e) {
//            e.getLocalizedMessage();
//        }

        if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode)
            RemoteDVRActivity.this.PeerNativeObjectInitialize(true, true, false);
    }

    void DoErrorOccurred() {
        //Andi130+ reinit event when error occurred
        ((DVRApplication)getApplication()).m_bErrOccurred = true;
        ((DVRApplication)getApplication()).OnErrorOccured();
    }

    protected boolean RecvRecordList() {
        DVRApplication mApp = (DVRApplication) this.getApplication();
        PeerRecordList recordList = new PeerRecordList();
        mApp.getPeer().createRecordList(recordList);
        TimeSpan[] span = recordList.getRecordedMinutesOfDay(
                mPlayTime.getYear(), mPlayTime.getMonth(), mPlayTime.getDay());

        if (span.length <= 0) {
            recordList.release();
            return false;
        }

        int minutes = mPlayTime.getHour() * 60 + mPlayTime.getMinute();
        int min = Integer.MAX_VALUE;
        int id = 0;
        for (int i = 0; i < span.length; i++)
        {
            int time = minutes - (span[i].getHours() * 60 + span[i].getMinutes());
            if (time < 0)
                continue;

            if (time < min) {

                min = time;
                id = i;
            }
        }

        synchronized (RemoteDVRActivity.this) {
            mPlayTime = new DateTime(mPlayTime.getYear(), mPlayTime.getMonth(), mPlayTime.getDay(),
                    span[id].getHours(), span[id].getMinutes(), 0, true, mApp.getPeer());
            //Log.i(TAG, mPlayTime.getYear() + "-" + mPlayTime.getMonth() + "-" + mPlayTime.getDay()
            //        + " " + mPlayTime.getHour() + ":" + mPlayTime.getMinute() + ":" + mPlayTime.getSecond());
        }
        recordList.release();
        return true;
    }
    /* End for Playing Mode */

    // Custom method to take screenshot
    public Bitmap getScreenShotBitmap(android.view.View rootView)
    {
        /*
            public static Bitmap createBitmap (int width, int height, Bitmap.Config config)
                Returns a mutable bitmap with the specified width and height.
                Its initial density is as per getDensity().

                Parameters
                    width : The width of the bitmap
                    height : The height of the bitmap
                    config : The bitmap config to create.

                Throws
                    IllegalArgumentException : if the width or height are <= 0
        */

        /*
            Bitmap.Config
                Possible bitmap configurations. A bitmap configuration describes how pixels
                are stored. This affects the quality (color depth) as well as the ability
                to display transparent/translucent colors.

                ARGB_8888
                    Each pixel is stored on 4 bytes.
        */

        // Screenshot taken for the specified root view and its child elements.
        Bitmap bitmap = Bitmap.createBitmap(rootView.getWidth(),rootView.getHeight(), Bitmap.Config.ARGB_8888);

        /*
            Canvas
                The Canvas class holds the "draw" calls. To draw something, you need
                4 basic components:
                    A Bitmap to hold the pixels,
                    a Canvas to host the draw calls (writing into the bitmap),
                    a drawing primitive (e.g. Rect, Path, text, Bitmap),
                    and a paint (to describe the colors and styles for the drawing).
        */

        /*
            public Canvas (Bitmap bitmap)
                Construct a canvas with the specified bitmap to draw into. The bitmap must be mutable.
                The initial target density of the canvas is the same as the given bitmap's density.

                Parameters
                bitmap : Specifies a mutable bitmap for the canvas to draw into.
        */
        Canvas canvas = new Canvas(bitmap);
        rootView.draw(canvas);
        return bitmap;
    }

    private void storeImage(Bitmap image) {
        File pictureFile = getOutputMediaFile();
        if (pictureFile == null) {
            Log.d(TAG,
                    "Error creating media file, check storage permissions: ");// e.getMessage());
            return;
        }
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(pictureFile);
            image.compress(Bitmap.CompressFormat.PNG, 90, fos);
        } catch (FileNotFoundException e) {
            Log.d(TAG, "File not found: " + e.getMessage());
        } catch (IOException e) {
            Log.d(TAG, "Error accessing file: " + e.getMessage());
        } finally {
            if (fos != null) {
                try {
                    fos.flush();
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /** Create a File for saving an image or video */
    private  File getOutputMediaFile() {
        // To be safe, you should check that the SDCard is mounted
        // using Environment.getExternalStorageState() before doing this.
        File mediaStorageDir = new File(Environment.getExternalStorageDirectory()
                + "/"
                + getApplicationContext().getPackageName().replaceAll("\\.", "")
                + "/Screenshot");

        // This location works best if you want the created images to be shared
        // between applications and persist after your app has been uninstalled.

        // Create the storage directory if it does not exist
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        // Create a media file name
        String timeStamp = new SimpleDateFormat("yyyy_MM_dd_HHmm", Locale.ENGLISH).format(new Date());
        File mediaFile;
        String mImageName = timeStamp + ".png";
        mediaFile = new File(mediaStorageDir.getPath() + File.separator + mImageName);
        if (!mediaFile.exists()) {
            try {
                mediaFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return mediaFile;
    }

    private void updateLogList(HashMap<Integer, Boolean> selectedChannels) {
        RemoteDVRActivity.mLogInfoHashMap.clear();

        if (RemoteDVRActivity.mLogs == null || RemoteDVRActivity.mLogs.length == 0) {
            PlayingModeRelease();
            this.sendBroadcast(new Intent(Meta.HANDLE_UPDATE_LOG_LIST));
            return;
        }

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        Date startDate = null;
        Date endDate = null;
        try {
            startDate = simpleDateFormat.parse(String.format("%04d%02d%02d_%02d%02d%02d", this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay, 0, 0 ,0));
            endDate = simpleDateFormat.parse(String.format("%04d%02d%02d_%02d%02d%02d", this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay, 23, 59 ,59));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Calendar cal = Calendar.getInstance();

        for (int i = 0; i < RemoteDVRActivity.mLogs.length; i++) {
            if (RemoteDVRActivity.mLogs[i].isPlayable()) {
                DateTime theLogTime = RemoteDVRActivity.mLogs[i].getTime();
                cal.set(Calendar.YEAR, theLogTime.getYear());
                cal.set(Calendar.MONTH, theLogTime.getMonth() - 1);
                cal.set(Calendar.DAY_OF_MONTH, theLogTime.getDay());
                cal.set(Calendar.HOUR_OF_DAY, theLogTime.getHour());
                cal.set(Calendar.MINUTE, theLogTime.getMinute());
                cal.set(Calendar.SECOND, theLogTime.getSecond());

                if (cal.getTimeInMillis() <= endDate.getTime()
                        && cal.getTimeInMillis() >= startDate.getTime())
                {
                    if (RemoteDVRActivity.mLogs[i].hasChannel())
                    {
                        if (selectedChannels != null) {
                            if (selectedChannels.get(0)
                                    || selectedChannels.get(RemoteDVRActivity.mLogs[i].getChannel() + 1)) {
                                LogInfo logInfo = new LogInfo(LogType.tostring(this, RemoteDVRActivity.mLogs[i].getType()), cal.getTimeInMillis(), RemoteDVRActivity.mLogs[i].getChannel());
                                RemoteDVRActivity.mLogInfoHashMap.put(i, logInfo);
                            }
                        }
                        else {
                            LogInfo logInfo = new LogInfo(LogType.tostring(this, RemoteDVRActivity.mLogs[i].getType()), cal.getTimeInMillis(), RemoteDVRActivity.mLogs[i].getChannel());
                            RemoteDVRActivity.mLogInfoHashMap.put(i, logInfo);
                        }
                    } else {
                        if (selectedChannels != null) {
                            if (selectedChannels.get(0)) {
                                LogInfo logInfo = new LogInfo(LogType.tostring(this, RemoteDVRActivity.mLogs[i].getType()), cal.getTimeInMillis(), -1);
                                RemoteDVRActivity.mLogInfoHashMap.put(i, logInfo);
                            }
                        }
                        else {
                            LogInfo logInfo = new LogInfo(LogType.tostring(this, RemoteDVRActivity.mLogs[i].getType()), cal.getTimeInMillis(), -1);
                            RemoteDVRActivity.mLogInfoHashMap.put(i, logInfo);
                        }
                    }
                }
            }
        }

        if (RemoteDVRActivity.mLogInfoHashMap.size() == 0) {
            PlayingModeRelease();
        }

        this.sendBroadcast(new Intent(Meta.HANDLE_UPDATE_LOG_LIST));
    }
}
