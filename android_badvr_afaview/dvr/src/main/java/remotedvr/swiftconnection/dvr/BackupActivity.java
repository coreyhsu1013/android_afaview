package remotedvr.swiftconnection.dvr;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.StatFs;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.Toast;

import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.TedPermission;
import com.icatchinc.dvr.library.R;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import remotedvr.swiftconnection.Adapters.ChannelsAdapter;
import remotedvr.swiftconnection.Native.DisplayActivity;
import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.NativeBaseObject.BackupProgressChangedListener;
import remotedvr.swiftconnection.Native.NativeBaseObject.CompletedListener;
import remotedvr.swiftconnection.Native.NativeBaseObject.ErrorOccurredListener;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Channel.PeerChannel;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.CompletedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ErrorOccurredEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ProgressChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream.PeerStream;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;

public class BackupActivity extends DisplayActivity implements OnSeekBarChangeListener  {

    public static final String TAG     = "__BackupActivity__";

    private final static int REQUEST_PERMISSION_CODE = 0xa;

    public static final String TIMESET          = "TimeSet";
    public static final int    TIMESET_START_ID = 0x000a;
    public static final int    TIMESET_END_ID   = 0x000b;

    public static final long MAX_BACKUP_DURATION     = 30 * 60 * 1000;
    public static final long DEAULT_BACKUP_DURRATION = 10 * 60 * 1000;

    protected static final int DOWNLOAD_COMPLETED                     = 0x00a0;
    protected static final int DOWNLOAD_START                         = 0x00a1;
    protected static final int DOWNLOAD_PROGRESS_UPDATED              = 0x00a2;
    protected static final int DOWNLOAD_ERROR                         = 0x00a3;
    protected static final int REQUIRED_SPACE_SET                     = 0x00aa;
    protected static final int NO_BACKUP_PERMISIION                   = 0x00b0;

    protected Event           mEvent;
    private TextView mStartTime;
    private long     mStartTimeValue;
    
    private TextView mEndTime;
    private long     mEndTimeValue;

    private SeekBar  mSeekBar;
    private int      mSeekBarMaxValue      = 30;
    private int      mSeekBarMinValue      = 0;
    private int      mInterval             = 1;

    private TextView mDuration;
    
    private TextView mSystemFreeSapce;
    private TextView mRequiredSpace;
    private long     mSystemFreeSpaceValue = -1;
    private long     mRequiredSapceValue = -1;
    
    private ViewGroup mStartTimeRow;
    private ViewGroup mEndTimeRow;
    private ViewGroup mChannelsRow;
    
    AlertDialog mChannelsDialog;
    ChannelsAdapter mChannelsAdapter;
    
    ArrayList<HashMap<String, Object>> mChannelsName = new ArrayList<HashMap<String, Object>>();
    
    int                          mChannelBitsConfig  = 0xFFFFFFFF;
    int                          mChannelBits        = 0xFFFFFFFF;

    PeerStream mStream      = null;
    boolean             mInitDone    = false;
    boolean             mBackupDone  = false;
    String              mDefaultDataDirectoryPath;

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

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.page_backup);

        this.mEvent = new Event(this, true) {
            
            @Override
            public void HandleMessage(Message msg) {
                
                switch (msg.what) {
                
                case PEER_NATIVEOBJECT_RELEASE:
                    Log.i(TAG, "PEER_NATIVEOBJECT_RELEASE");
                    PeerNativeObjectRelease();
                    break;
                    
                case PEERSTREAM_BACKUP_CALCULATE_REQUIREDSPACE:
                    Log.i(TAG, "PEERSTREAM_BACKUP_CALCULATE_REQUIREDSPACE");
                    doCalculate();
                    break;
                    
                case PEERSTREAM_BACKUP_DOWNLOAD:
                    Log.i(TAG, "PEERSTREAM_BACKUP_DOWNLOAD");
                    doBackup();
                    break;
                }
            }
        };

        mStartTimeRow = (ViewGroup) findViewById(R.id.backup_startTime_row);
        mEndTimeRow   = (ViewGroup) findViewById(R.id.backup_endTime_row);
        mChannelsRow  = (ViewGroup) findViewById(R.id.backup_channels_row);
        
        mStartTime = (TextView) findViewById(R.id.backup_startTime);
        mEndTime   = (TextView) findViewById(R.id.backup_endTime);
        mSeekBar   = (SeekBar)  findViewById(R.id.backup_seekbar);
        mDuration  = (TextView) findViewById(R.id.backup_duration);
        mSystemFreeSapce = (TextView) findViewById(R.id.backup_systemFreeSpace);
        mRequiredSpace = (TextView) findViewById(R.id.backup_requiredSpace);
        
        mSeekBar = (SeekBar) findViewById(R.id.backup_seekbar);
        mSeekBar.setOnSeekBarChangeListener(this);
        
        mSystemFreeSpaceValue = getStorageSize();
        mSystemFreeSapce.setText(Float.toString(getStorageSizeInMb(mSystemFreeSpaceValue)) + " MB");

        long[] defaultDuration = getIntent().getLongArrayExtra(TIMESET);
        mStartTimeValue = defaultDuration[0];
        mEndTimeValue   = defaultDuration[1];
        
        //Log.i(TAG, "mStartTimeValue=" + mStartTimeValue + ", " + TimeInMillisToString(mStartTimeValue));
        //Log.i(TAG, "mEndTimeValue=" + mEndTimeValue + ", " + TimeInMillisToString(mEndTimeValue));

        mSeekBar.setProgress(MillisToMinute(mEndTimeValue - mStartTimeValue));
        mStartTime.setText(TimeInMillisToString(mStartTimeValue));
        mEndTime.setText(TimeInMillisToString(mEndTimeValue));

        InitializeAndHandleMessage();

        InitializeBackupFilesDir();
            
        InitializeChannels();
        
        //andi016+ remove deprecated
        InitializeDialog();
        
        Initialize();

        //requestPermission();
        RemoteDVRActivity.requestWriteExternalPermission( this );
    }
    
    @Override
    public void onResume() {

        super.onResume();
        findViewById(R.id.backup_calculate).setVisibility(View.VISIBLE);
        findViewById(R.id.backup_download).setVisibility(View.INVISIBLE);
        findViewById(R.id.backup_progressbar).setVisibility(View.INVISIBLE);
        
        if (mHasNotification) {
            mHasNotification = false;
            onNotificationConfirm(getIntent(), this, RemoteDVRActivity.class);
        }
    }

    @Override
    public void onDestroy() {   
        super.onDestroy();
        
        Message msg = Message.obtain();
        msg.what = Event.PEER_NATIVEOBJECT_RELEASE;
        mEvent.sendMessage(msg);
    }

    private void InitializeDialog(){
        mChannelsDialog = new AlertDialog.Builder(this)
        .setTitle(R.string.channels)
        .setAdapter(mChannelsAdapter, null)
        .setNeutralButton(R.string.ok, new DialogInterface.OnClickListener()
        {
            public void onClick(DialogInterface dialog, int which)
            {    
                dialog.dismiss();
                mChannelBits = mChannelsAdapter.getChannelsChecked();
                findViewById(R.id.backup_download).setVisibility(View.INVISIBLE);
                findViewById(R.id.backup_calculate).setVisibility(View.VISIBLE);
                
            }
        })
        
        .setNegativeButton(R.string.cancel , new DialogInterface.OnClickListener()
        {
            public void onClick(DialogInterface dialog, int which)
            {
                dialog.dismiss();
                mChannelsAdapter.setChannelsChecked(mChannelBits);
            }
        })
        
        .create();
    }

    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);
        if (data == null) {
            Log.w(TAG, "onActivityResult: intent is null");
            return;
        }
        
        long[] value = data.getLongArrayExtra(TIMESET);
        
        switch ((int) value[0]) {
        
        case TIMESET_START_ID:
            {
                mStartTimeValue = value[1];
                mStartTime.setText(TimeInMillisToString(mStartTimeValue));

                Log.d(TAG, "TIMESET_START=" + TimeInMillisToString(mStartTimeValue));

                long diff = mStartTimeValue - mEndTimeValue;
                int progress;
                if (diff < 0)
                    progress = MillisToMinute(MAX_BACKUP_DURATION);
                else if (diff > MAX_BACKUP_DURATION)
                    progress = MillisToMinute(MAX_BACKUP_DURATION);
                else
                    progress = MillisToMinute(diff);

                if (progress == mSeekBar.getProgress())
                    updateSeekBarAndEndTime(progress);
                else
                    mSeekBar.setProgress(progress);
            }
            break;
            
        case TIMESET_END_ID:
            {
                mEndTimeValue = value[1];
                mEndTime.setText(TimeInMillisToString(mEndTimeValue));

                Log.d(TAG, "TIMESET_END=" + TimeInMillisToString(mEndTimeValue));

                long diff = value[1] - mStartTimeValue;
                int  progress;

                if (diff < 0) 
                    progress = 0;
                else if (diff > MAX_BACKUP_DURATION)
                    progress = MillisToMinute(MAX_BACKUP_DURATION);
                else
                    progress = MillisToMinute(diff);

                if (progress == mSeekBar.getProgress())
                    updateSeekBarAndEndTime(progress);
                else {
                
                    mSeekBar.setProgress(progress);

                }
            }
            break;
            
        default:
            break;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult( requestCode, permissions, grantResults );
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (permissions.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // get records
            } else {
                // permission is denied
                finish();
            }
        }
    }

    private void requestPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {

            // request permission
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_PERMISSION_CODE);
        }
    }


    private void InitializeBackupFilesDir() {
        
        if (isStorageMount()) {
            File storage =Environment.getExternalStorageDirectory();
            mDefaultDataDirectoryPath = storage.getPath() + "/" + getResources().getString(R.string.appName);
            
            File file = new File(mDefaultDataDirectoryPath);
            if (!file.exists())
                file.mkdir();
            
            return;
        }
        
        if (mDefaultDataDirectoryPath == null) {
            findViewById(R.id.backup_calculate).setVisibility(View.INVISIBLE);
            Toast.makeText(this, R.string.noStorage, Toast.LENGTH_LONG).show();
        }
    }
    
    private void InitializeChannels() {

        HashMap<String, Object> item = new HashMap<String, Object>();
        item.put("channelName",  "All");
        item.put("channelId", 0);
        mChannelsName.add(item);

        // initialize adapter' list data
        PeerChannel[] channels = ((DVRApplication) getApplication()).getPeer().getChannels();
        for (int i = 0; i < channels.length; i++) {
            
            item = new HashMap<String, Object>();
        	/*Andi- S solve back crash*/
            //item.put("channelName",  channels[i].getName());

        	/*Andi+ S solve back crash*/		        	
            int nIndex = i+1;
            item.put("channelName",  "CH"+nIndex);
        	/*Andi+ E solve back crash*/
            item.put("channelId", i+1);
            mChannelsName.add(item);
        }

        // initialize adapter
        mChannelsAdapter = new ChannelsAdapter(this,
                            mChannelsName,
                            R.layout.listview_row_backup_channels,
                            new String[] { ChannelsAdapter.NAME, 
                                           ChannelsAdapter.ID },
                            new int[]    { R.id.backup_channels_name,  0 });
    }

    private Intent createBackupTimeIntent(Context context, int typeId, long time) {
        Intent intent = new Intent();

        long[] value = new long[2];
        value[0] = typeId;
        value[1] = time;
        intent.putExtra(TIMESET, value);
        intent.setClass(context, BackupTimeCalendarActivity.class);

        return intent;
    }

    private void Initialize() {
        
        mStartTimeRow.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {

                Intent intent = createBackupTimeIntent(v.getContext(), TIMESET_START_ID, mStartTimeValue);
                startActivityForResult(intent, 1);
            }
        });
        
        mEndTimeRow.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {

                Intent intent = createBackupTimeIntent(v.getContext(), TIMESET_END_ID, mEndTimeValue);
                startActivityForResult(intent, 1);
            }
        });
        
        mChannelsRow.setOnClickListener(new View.OnClickListener() {
            
			@Override
            public void onClick(View v) {
				mChannelsDialog.show();
            }
        });
        

        Button download = (Button) findViewById(R.id.backup_download);
        download.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {

                TedPermission.with(BackupActivity.this)
                        .setPermissionListener(new PermissionListener() {
                            @Override
                            public void onPermissionGranted() {
                                Message msg = Message.obtain();
                                if (msg != null) {
                                    msg.what = Event.PEERSTREAM_BACKUP_DOWNLOAD;
                                    mEvent.sendMessage( msg );
                                }
                            }

                            @Override
                            public void onPermissionDenied(List<String> deniedPermissions) {
                                Toast.makeText(BackupActivity.this, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                        .setPermissions(permissions())
                        .check();
            }
        });

        Button calculate = (Button) findViewById(R.id.backup_calculate);
        calculate.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {
                    Message msg = Message.obtain();
                    msg.what = Event.PEERSTREAM_BACKUP_CALCULATE_REQUIREDSPACE;
                    mEvent.sendMessage(msg);
            }
        });

        View back = findViewById(R.id.button_back);
        back.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    public void doCalculate() {

        mHandler.sendEmptyMessage(DisplayActivity.PROGRESS_SHOW);

       if (PeerNativeObjectInitialize(true, false, true)) {
           mRequiredSapceValue = mStream.calculateRequiredSpace();
           mHandler.sendEmptyMessage(REQUIRED_SPACE_SET);
       }
        mHandler.sendEmptyMessage(DisplayActivity.PROGRESS_DISMISS);
    }
    
    public void doBackup() {

        mHandler.sendEmptyMessage(DOWNLOAD_START);
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmss",java.util.Locale.getDefault());
        Date date = new Date(mStartTimeValue);
        Date endDate = new Date(mEndTimeValue);
        DVRApplication app = (DVRApplication) this.getApplication();
        mStream.doBackup(app.getPreference().getHost(), mDefaultDataDirectoryPath, df.format(date), df.format(new Date()), df.format(endDate));
    }

    protected void updateFunction(boolean enable) {
        
        findViewById(R.id.backup_startTime_row).setEnabled(enable);
        findViewById(R.id.backup_endTime_row).setEnabled(enable);
        findViewById(R.id.backup_seekbar).setEnabled(enable);
        findViewById(R.id.backup_channels_row).setEnabled(enable);
        findViewById(R.id.backup_calculate).setEnabled(enable);
        findViewById(R.id.backup_download).setEnabled(enable);
    }
    
    protected void downloadStart() {
        
        ((ProgressBar)findViewById(R.id.downloadProgressBar)).setProgress(0);
        ((TextView)findViewById(R.id.downloadProgress)).setText(Integer.toString(0));
        findViewById(R.id.downloadProgressBarContainer).setVisibility(View.VISIBLE);

        updateFunction(false);
    }
    
    protected void downloadCompleted() {
    
        mBackupDone = true;
        PeerStreamRelease();

        Toast.makeText(this, R.string.downloadDone, Toast.LENGTH_LONG).show();
        findViewById(R.id.downloadProgressBarContainer).setVisibility(View.INVISIBLE);
        
        updateFunction(true);
    }
    
    protected void downloadProgressUpdated(int value) {
        
        ProgressBar progress = (ProgressBar)findViewById(R.id.downloadProgressBar);
        //Andi141+ avoid over 100 value
        value = (value <= 100) ? value : 100;
        
        progress.setProgress(value);
        ((TextView)findViewById(R.id.downloadProgress)).setText(Integer.toString(value));
    }
    
    protected void downloadError() {
        ((DVRApplication)getApplication()).OnErrorOccured();
    }
    
    protected void noBackupPermission() {
        Toast.makeText(this, /*R.string.noBackupPermission*/"No Backup Permission", Toast.LENGTH_LONG).show();
    }
    
    private void updateSeekBarAndEndTime(int progress) {

        mDuration.setText(Integer.toString(progress));
        
        long durationInMillis = mStartTimeValue + MinuteToMillis(progress);
        if ((mStartTimeValue - mEndTimeValue) > MAX_BACKUP_DURATION 
                || (mEndTimeValue - mStartTimeValue) > MAX_BACKUP_DURATION )
            mEndTimeValue = durationInMillis;
        mEndTime.setText(TimeInMillisToString(mEndTimeValue));
    }
    
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

        int newValue = progress + mSeekBarMinValue;
        if(newValue > mSeekBarMaxValue)
            newValue = mSeekBarMaxValue;
        else if(newValue < mSeekBarMinValue)
            newValue = mSeekBarMinValue;
        else if(mInterval != 1 && newValue % mInterval != 0)
            newValue = Math.round(((float)newValue)/mInterval)*mInterval;

        mDuration.setText(Integer.toString(progress));
        
        long durationInMillis = mStartTimeValue + MinuteToMillis(progress);
        mEndTimeValue = durationInMillis;
        mEndTime.setText(TimeInMillisToString(mEndTimeValue));
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        
        findViewById(R.id.backup_calculate).setVisibility(View.VISIBLE);
        findViewById(R.id.backup_download).setVisibility(View.INVISIBLE);
    }

    protected String TimeInMillisToString(long millis) {

		//Andi016- remove deprecated
        //SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//Andi016+ remove deprecated
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmss",java.util.Locale.getDefault());
        Date date = new Date(millis);
        return df.format(date);
    }
    
    protected int  MillisToMinute(long value) {
        return (int) (value / (1000 * 60));
    }
    
    protected long MinuteToMillis(int value) {
        return value * 60 * 1000;
    }
    
    protected boolean isStorageMount() {
        
        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
    }

    @SuppressLint("NewApi") protected long getStorageSize() {
        
        if (!isStorageMount())
            return 0;

        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());

        /*Andi016+ S solve deprecated */
        int APIVer = Build.VERSION.SDK_INT;
        long availBlocks = 0;
        long blocksSize = 0;
        if(APIVer < 18){
	        availBlocks = stat.getAvailableBlocks();
	        blocksSize  = stat.getBlockSize();
        }
        else{
        	availBlocks = stat.getAvailableBlocksLong();
        	blocksSize  = stat.getBlockSizeLong();
        }
        /*Andi016+ E solve deprecated */
        
        //Log.i(TAG, "getStorageSize=" + availBlocks * blocksSize);
        return availBlocks * blocksSize;
    }
    
    protected float getStorageSizeInGb(long size) {
        return (float) size / 1024.0f / 1024.0f / 1024.0f;
    }
    
    protected float getStorageSizeInMb(long size) {
        return (float) size / 1024.0f / 1024.0f;
    }
    
    protected float getStorageSizeInKb(long size) {
        return (float) size / 1024.0f;
    }
    
    protected String getStringFormatStorageSize(long size) {

        float value = 1024;
        if (size < 1024)
            return Long.toString(size) + " bytes";

        if (size < value * 1024)
            return Float.toString(size / value) + " KB";
        
        value = value * 1024; 
        if (size < value * 1024)
            return Float.toString(size / value) + " MB";
        
        value = value * 1024;
        if (size < value * 1024)
            return Float.toString(size / value) + " GB";
        
        return "--";
    }

    ///////////////////////////////////////////////////////////
    
    protected void PeerStreamRelease() {

        final PeerStream stream = mStream;
        mStream = null;
        
         new Thread() {
             public void run() {
                 stream.release();
             }
         }.start();
     }
    
    public void InitializeAndHandleMessage() {

        //Andi017- solve memory leak
        //mHandler = new Handler() {
    	mHandler = new Handler(new Handler.Callback() {
            @Override
            //Andi017- solve memory leak
            //public void handleMessage(Message msg)
            //Andi017+ solve memory leak
            public boolean handleMessage(Message msg)
            {
                switch(msg.what)
                {
                case REQUIRED_SPACE_SET:
                    {
                        Log.i(TAG, "REQUIRED_SPACE_SET");
                        boolean ret = (mSystemFreeSpaceValue > mRequiredSapceValue) && (mRequiredSapceValue > 0);

                        mRequiredSpace.setText(getStringFormatStorageSize(mRequiredSapceValue));
                        
                        if (ret) {
                            findViewById(R.id.backup_calculate).setVisibility(View.INVISIBLE);
                            View download = findViewById(R.id.backup_download);
                            download.setVisibility(View.VISIBLE);
                            download.setEnabled(true);
                        }
                    }
                    break;

                case DisplayActivity.PROGRESS_SHOW:
                    Log.i(TAG, "PROGRESS_SHOW");
                    findViewById(R.id.processProgressBarContainer).setVisibility(View.VISIBLE);
                    break;
                    
                case DisplayActivity.PROGRESS_DISMISS:
                    Log.i(TAG, "PROGRESS_DISMISS");
                    findViewById(R.id.processProgressBarContainer).setVisibility(View.INVISIBLE);
                    break;

                case BackupActivity.DOWNLOAD_START:
                    Log.i(TAG, "DOWNLOAD_START");
                    downloadStart();
                    break;
                case BackupActivity.DOWNLOAD_COMPLETED:
                    Log.i(TAG, "DOWNLOAD_COMPLETED");
                    downloadCompleted();
                    break;
                case BackupActivity.DOWNLOAD_PROGRESS_UPDATED:
                    Log.i(TAG, "DOWNLOAD_PROGRESS_UPDATED=" + msg.arg1);
                    downloadProgressUpdated(msg.arg1);
                    break;
                case BackupActivity.DOWNLOAD_ERROR:
                    Log.i(TAG, "DOWNLOAD_ERROR");
                    downloadError();
                    break;
                    
                case BackupActivity.NO_BACKUP_PERMISIION:
                    Log.i(TAG, "NO_BACKUP_PERMISIION");
                    noBackupPermission();
                    break;
                }
                //Andi017+ solve memory leak
                return true;
            }

        //Andi017- solve memory leak
        //};
        //Andi017+ solve memory leak
        });
    }

    ///////////////////////////////////////////////////
    @Override
    public boolean PeerNativeObjectInitialize(boolean doCreate, boolean fromPlayingModeRelease, boolean isPlayingMode) {
         if (mStream != null)
             PeerStreamRelease();
         mStream = new PeerStream(BackupActivity.this);
         mBackupDone = false;

        DVRApplication app = (DVRApplication) this.getApplication();

         Calendar c = Calendar.getInstance();
         c.setTimeInMillis(mStartTimeValue);
         DateTime start = new DateTime(c.get(Calendar.YEAR), c.get(Calendar.MONTH)+1,
         c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY),
         c.get(Calendar.MINUTE), c.get(Calendar.SECOND), true, app.getPeer());
             
         c.setTimeInMillis(mEndTimeValue);
         DateTime end = new DateTime(c.get(Calendar.YEAR), c.get(Calendar.MONTH)+1,
         c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY),
         c.get(Calendar.MINUTE), c.get(Calendar.SECOND), true, app.getPeer());
             
         if (!mInitDone)
             mInitDone = true;

         if (!app.getPeer().createRecordedStream(getResources().getBoolean(R.bool.isSupportedCapital), start, end, mStream)) {
             Log.i(TAG, "NO_BACKUP_PERMISIION");
             mHandler.sendEmptyMessage(NO_BACKUP_PERMISIION);
             PeerStreamRelease();
             return false;
         }

         // 1: main stream 固定備份HQ畫質影片
         mStream.setActive(1);
         mStream.setVideoArrivedEventListener(-1, null);
         mStream.setAudioArrivedEventListener(-1, null);
         mStream.setCompletedListener(-1, new CompletedListener() {

            @Override
            public void onCompleted(NativeBaseObject stream, int mId, CompletedEventArgs args) {
                mHandler.sendEmptyMessage(DOWNLOAD_COMPLETED);
            }
         });

         mStream.setBackupProgressChangedListener(-1, new BackupProgressChangedListener() {

            @Override
            public void onProgressChanged(NativeBaseObject object, int mId, ProgressChangedEventArgs args) {
                
                Message msg = Message.obtain();
                msg.what = BackupActivity.DOWNLOAD_PROGRESS_UPDATED;
                msg.arg1 = args.getPercentage();
                mHandler.sendMessage(msg);
            }
         });

         mStream.setErrorOccurredListener(-1, new ErrorOccurredListener() {

            @Override
            public void onErrorOccurred(NativeBaseObject object, int mId, ErrorOccurredEventArgs args) {
                Message msg = Message.obtain();
                msg.what = BackupActivity.DOWNLOAD_ERROR; 
                mHandler.sendMessage(msg);
            }
         });

         mStream.setChannelMask(mChannelBits, mChannelBits);
         return true;
    }

    @Override
    public void PeerNativeObjectRelease() {
    	
        if (mStream != null)
            PeerStreamRelease();

    	/*Andi076+ S Solve back crash */
    	if(null != mEvent){
    		mEvent.release();
    		mEvent = null;
    	}
    	/*Andi076+ E Solve back crash */
    	
    	//Andi076- Solve back crash
        //mEvent.release();
    }
     
 
    ///////////////////////////////////////////////////////////

//     @Override
//     public PeerStream getStream() {
//         return mStream;
//     }

    ///////////////////////////////////////////////////

     @Override
     public void doNotification(Intent intent) {

         Intent notify = new Intent(this, RemoteDVRActivity.class);
         notify.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
         notify.putExtra(DVRHosts.DVR._ID,      intent.getStringExtra(DVRHosts.DVR._ID));
         notify.putExtra(DVRHosts.DVR.USER,     intent.getStringExtra(DVRHosts.DVR.USER));
         notify.putExtra(DVRHosts.DVR.PASSWORD, intent.getStringExtra(DVRHosts.DVR.PASSWORD));
         notify.putExtra(DVRHosts.DVR.HOST,     intent.getStringExtra(DVRHosts.DVR.HOST));
         notify.putExtra(DVRHosts.DVR.PORT,     intent.getStringExtra(DVRHosts.DVR.PORT));

 		 /*Andi109+ S Onvif*/
         String sMethod = intent.getStringExtra(DVRHosts.DVR.TYPE);
         if(!sMethod.equals("") && null != sMethod){
             notify.putExtra(DVRHosts.DVR.TYPE, sMethod);
         }
         else{
             notify.putExtra(DVRHosts.DVR.TYPE, getResources().getString(R.string.connectDVR));
         }
         /*Andi109+ E Onvif*/

         notify.putExtra(DVRHosts.DVR.TYPE, intent.getStringExtra(DVRHosts.DVR.TYPE));
         notify.putExtra(DisplayActivity.NotificationSender, getComponentName().getShortClassName());
         notify.putExtra(DisplayActivity.NotificationId,     intent.getIntExtra(DisplayActivity.NotificationId, -1));
         
         startActivity(notify);
     }

}
