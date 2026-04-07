package remotedvr.swiftconnection.dvr;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.StatFs;
import android.widget.Toast;

import com.icatchinc.dvr.library.R;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.locks.ReentrantLock;

import remotedvr.swiftconnection.Beans.BackupInfo;
import remotedvr.swiftconnection.Meta;
import remotedvr.swiftconnection.Native.DisplayActivity;
import remotedvr.swiftconnection.Native.NativeBaseObject;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.CompletedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ErrorOccurredEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Event.Args.ProgressChangedEventArgs;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Stream.PeerStream;
import remotedvr.swiftconnection.Native.PeerSDK.Type.DateTime;

import static remotedvr.swiftconnection.Meta.DOWNLOADING_BACKUPS_KEY;

public class BackupManager implements PeerStream.PeerStreamInterface {
    public static int MAX_DOWNLOAD_AMOUNT = 10000;
    protected static final int REQUIRED_SPACE_SET = 0x00aa;

    Activity mActivity;

    ArrayList<Boolean> m_backup_ids;
    ArrayList<Boolean> m_backup_finished_ids;
    private HashMap<Integer, BackupInfo> m_downloading_backups;
    private ArrayList<PeerStream> m_backup_streams;
    private long mStartTimeValue;
    private long mEndTimeValue;
    private int mChannelBits = 0xFFFFFFFF;
    private long mSystemFreeSpaceValue;
    private long mRequiredSapceValue = -1;
    private String mDefaultDataDirectoryPath;
    private int m_currentAvailableId;

    final ReentrantLock mLock = new ReentrantLock();

    private Handler mHandler;
    private Handler mMessageHandler;
    private long mLastProgressBroadcastMs = 0L;

    public BackupManager(Activity mActivity, HashMap<Integer, BackupInfo> m_downloading_backups) {
        this.mActivity = mActivity;
        this.m_backup_ids = new ArrayList<>();
        this.m_backup_finished_ids = new ArrayList<>();
        this.m_downloading_backups = m_downloading_backups;
        this.m_backup_streams = new ArrayList<>();

        for (int i = 0; i < MAX_DOWNLOAD_AMOUNT; i++) {
            this.m_backup_ids.add(false);
            this.m_backup_finished_ids.add(true);
            this.m_backup_streams.add(null);
        }

        HandlerThread handlerThread = new HandlerThread("BackupManager");
        handlerThread.start();
        this.mHandler = new Handler(handlerThread.getLooper());

        this.mSystemFreeSpaceValue = this.getStorageSize();
        this.InitializeBackupFilesDir();
        this.InitializeAndHandleMessage();
    }

    public void InitializeAndHandleMessage() {
        //Andi017- solve memory leak
        this.mMessageHandler = new Handler(new Handler.Callback() {
            @Override
            public boolean handleMessage(Message msg)
            {
                switch(msg.what)
                {
                    case DisplayActivity.PROGRESS_SHOW:
//                        Log.i(TAG, "PROGRESS_SHOW");
//                        findViewById(R.id.processProgressBarContainer).setVisibility(View.VISIBLE);
                        break;

                    case DisplayActivity.PROGRESS_DISMISS:
//                        Log.i(TAG, "PROGRESS_DISMISS");
//                        findViewById(R.id.processProgressBarContainer).setVisibility(View.INVISIBLE);
                        break;

                    case BackupActivity.DOWNLOAD_START:
//                        Log.i(TAG, "DOWNLOAD_START");
//                        downloadStart();
                        break;
                    case BackupActivity.DOWNLOAD_COMPLETED: {
                        mActivity.sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.HANDLE_LOCAL_FILE_CHANGED));
                        int mId = msg.arg1;
                        BackupManager.this.destroyBackupStream(mId);
                        break;
                    }
                    case BackupActivity.DOWNLOAD_PROGRESS_UPDATED:
                        Intent intent = new Intent(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED);
                        Bundle bundle = new Bundle();
                        bundle.putSerializable(DOWNLOADING_BACKUPS_KEY, m_downloading_backups);
                        intent.putExtras(bundle);
                        mActivity.sendBroadcast(intent);
                        break;
                    case BackupActivity.DOWNLOAD_ERROR: {
                        int mId = msg.arg1;
                        BackupManager.this.destroyBackupStream(mId);
                        break;
                    }
                    case BackupActivity.NO_BACKUP_PERMISIION:
//                        Log.i(TAG, "NO_BACKUP_PERMISIION");
//                        noBackupPermission();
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

    private void InitializeBackupFilesDir() {
        if (this.isStorageMount()) {
            File storage;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                //getExternalFilesDir App內的外部儲存空間
                storage = this.mActivity.getExternalFilesDir(Environment.DIRECTORY_MOVIES);
            }
            else {
                storage = Environment.getExternalStorageDirectory();
            }

            this.mDefaultDataDirectoryPath = storage.getPath() + "/" + this.mActivity.getResources().getString(R.string.appName);

            File file = new File(mDefaultDataDirectoryPath);
            if (!file.exists())
                file.mkdir();

            return;
        }

        if (this.mDefaultDataDirectoryPath == null) {
            Toast.makeText(this.mActivity, R.string.noStorage, Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("NewApi") protected long getStorageSize() {
        if (!this.isStorageMount())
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

    protected boolean isStorageMount() {
        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
    }

    public void setBackupTimeRange(int year, int month, int day, int hour, int minute, int second, boolean isStartTime) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month - 1);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, second);

        if (isStartTime) {
            this.mStartTimeValue = cal.getTimeInMillis();
        }
        else {
            this.mEndTimeValue = cal.getTimeInMillis();
        }
    }

    public void setChannelBits(int channelBits) {
        this.mChannelBits = channelBits;
    }

    public boolean startBackupStream(String host, HashMap<Integer, Boolean> selectedChannels) {
        if (this.mDefaultDataDirectoryPath == null) {
            return false;
        }

        this.m_currentAvailableId = -1;
        for (int i = 0; i < MAX_DOWNLOAD_AMOUNT; i++) {
            if (!this.m_backup_ids.get(i)) {
                this.m_currentAvailableId = i;
                break;
            }
        }

        final PeerStream pendingPeerStream = new PeerStream(this.mActivity, this.m_currentAvailableId, DeviceType.DVR.getId());
        pendingPeerStream.setPeerStreamInterface(this);

        DVRApplication app = (DVRApplication) this.mActivity.getApplication();

        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(mStartTimeValue);
        DateTime start = new DateTime(c.get(Calendar.YEAR), c.get(Calendar.MONTH)+1,
                c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE), c.get(Calendar.SECOND), true, app.getPeer());

        c.setTimeInMillis(mEndTimeValue);
        DateTime end = new DateTime(c.get(Calendar.YEAR), c.get(Calendar.MONTH)+1,
                c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE), c.get(Calendar.SECOND), true, app.getPeer());

        if (!app.getPeer().createRecordedStream(this.mActivity.getResources().getBoolean(R.bool.isSupportedCapital), start, end, pendingPeerStream)) {
//            mHandler.sendEmptyMessage(NO_BACKUP_PERMISIION);
            return false;
        }

        // 1: main stream 固定備份HQ畫質影片
        pendingPeerStream.setActive(1);

        // 設定將備份的Channel
        pendingPeerStream.setChannelMask(this.mChannelBits, this.mChannelBits);

        this.mRequiredSapceValue = pendingPeerStream.calculateRequiredSpace();
        if (this.mSystemFreeSpaceValue < this.mRequiredSapceValue) {
            this.mHandler.post(new Runnable() {
                @Override
                public void run() {
                    pendingPeerStream.release();
                }
            });
            return false;
        }

        pendingPeerStream.setVideoArrivedEventListener(this.m_currentAvailableId, null);
        pendingPeerStream.setAudioArrivedEventListener(this.m_currentAvailableId, null);
        pendingPeerStream.setCompletedListener(this.m_currentAvailableId, new NativeBaseObject.CompletedListener() {

            @Override
            public void onCompleted(NativeBaseObject stream, int mId, CompletedEventArgs args) {
                m_downloading_backups.remove(mId);

                Message msg = Message.obtain();
                msg.what = BackupActivity.DOWNLOAD_COMPLETED;
                msg.arg1 = mId;
                mMessageHandler.sendMessage(msg);

                Intent done = new Intent(Meta.HANDLE_DOWNLOAD_COMPLETED);
                done.putExtra(Meta.DOWNLOAD_BACKUP_ID_KEY, mId);
                mActivity.sendBroadcast(done);
            }
        });

        pendingPeerStream.setBackupProgressChangedListener(this.m_currentAvailableId, new NativeBaseObject.BackupProgressChangedListener() {

            @Override
            public void onProgressChanged(NativeBaseObject object, int mId, ProgressChangedEventArgs args) {
                BackupInfo backupInfo = m_downloading_backups.get(mId);
                if (backupInfo != null) {
                    backupInfo.setDownloadingProgress(args.getPercentage());
                }

                Message msg = Message.obtain();
                msg.what = BackupActivity.DOWNLOAD_PROGRESS_UPDATED;
                msg.arg1 = mId;
                msg.arg2 = args.getPercentage();
                mMessageHandler.sendMessage(msg);

                long now = System.currentTimeMillis();
                if (now - mLastProgressBroadcastMs >= 500L || args.getPercentage() >= 100) {
                    mLastProgressBroadcastMs = now;
                    Intent prog = new Intent(Meta.HANDLE_DOWNLOAD_PROGRESS);
                    prog.putExtra(Meta.DOWNLOAD_BACKUP_ID_KEY, mId);
                    prog.putExtra(Meta.DOWNLOAD_PROGRESS_KEY, args.getPercentage());
                    mActivity.sendBroadcast(prog);
                }
            }
        });

        pendingPeerStream.setErrorOccurredListener(this.m_currentAvailableId, new NativeBaseObject.ErrorOccurredListener() {

            @Override
            public void onErrorOccurred(NativeBaseObject object, int mId, ErrorOccurredEventArgs args) {
                m_downloading_backups.remove(mId);

                Message msg = Message.obtain();
                msg.what = BackupActivity.DOWNLOAD_ERROR;
                msg.arg1 = mId;
                mMessageHandler.sendMessage(msg);

                Intent err = new Intent(Meta.HANDLE_DOWNLOAD_ERROR);
                err.putExtra(Meta.DOWNLOAD_BACKUP_ID_KEY, mId);
                mActivity.sendBroadcast(err);
            }
        });

        this.m_backup_streams.set(this.m_currentAvailableId, pendingPeerStream);
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmss",java.util.Locale.getDefault());
        Date date = new Date(this.mStartTimeValue);
        Date endDate = new Date(this.mEndTimeValue);
        pendingPeerStream.doBackup(app.getPreference().getHost(), this.mDefaultDataDirectoryPath, df.format(date), df.format(new Date()), df.format(endDate));

        this.m_backup_ids.set(this.m_currentAvailableId, true);
        this.m_backup_finished_ids.set(this.m_currentAvailableId, false);

        String chString = "M";
        for (int i = 0; i < selectedChannels.size(); i++) {
            boolean isSelectedRow = selectedChannels.get(i);
            if (isSelectedRow) {
                if (i == 0) {
                    chString = "ALL";
                    break;
                }
                else {
                    if ("M".equals(chString)) {
                        chString = String.format("CH%02d", i);
                    }
                    else {
                        chString = "M";
                        break;
                    }
                }
            }
        }

        SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        String backupStartDateInString = dateFormatter.format(new Date(this.mStartTimeValue));
        String fileName = String.format("%s_%s_%s_%s", host, chString, backupStartDateInString, this.m_currentAvailableId);
        long now = new Date().getTime();
        BackupInfo backupInfo = new BackupInfo(this.m_currentAvailableId, fileName, this.mRequiredSapceValue, 0, 0, false, now);
        this.m_downloading_backups.put(this.m_currentAvailableId, backupInfo);
        return true;
    }

    public void destroyAllBackupStream() {
        this.mHandler.post(new Runnable() {
            @Override
            public void run() {
                for (int i = MAX_DOWNLOAD_AMOUNT - 1; i > -1; i--) {
                    if (m_backup_streams.get(i) != null) {
                        PeerStream thePeerStream = m_backup_streams.get(i);
                        thePeerStream.release();
                        m_backup_streams.set(i, null);
                    }

                    if (m_backup_ids.get(i)) {
                        m_backup_ids.set(i, false);
                    }

                    if (!m_backup_finished_ids.get(i)) {
                        m_backup_finished_ids.set(i, true);
                    }
                }

                Intent intent = new Intent(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED);
                Bundle bundle = new Bundle();
                bundle.putSerializable(DOWNLOADING_BACKUPS_KEY, m_downloading_backups);
                intent.putExtras(bundle);
                mActivity.sendBroadcast(intent);
            }
        });
    }

    public void destroyBackupStream(int index) {
        if (!this.m_backup_finished_ids.get(index)) {
            this.m_backup_finished_ids.set(index, true);
        }

        if (this.m_downloading_backups.get(index) != null) {
            this.m_downloading_backups.remove(index);
        }

        boolean isAllBackupFinished = true;
        for (Boolean m_backup_finished_id : this.m_backup_finished_ids) {
            if (!m_backup_finished_id) {
                isAllBackupFinished = false;
                break;
            }
        }

        if (isAllBackupFinished) {
            this.destroyAllBackupStream();
        }
        else {
            Intent intent = new Intent(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED);
            Bundle bundle = new Bundle();
            bundle.putSerializable(DOWNLOADING_BACKUPS_KEY, m_downloading_backups);
            intent.putExtras(bundle);
            this.mActivity.sendBroadcast(intent);
        }
    }

    public void stopBackupStreamWithId(int mId) {
        if (this.m_backup_streams.get(mId) == null)
            return;

        this.mLock.lock();
        this.m_backup_streams.get(mId).pause();
        BackupInfo backupInfo = m_downloading_backups.get(mId);
        if (backupInfo != null) {
            backupInfo.setIsOnStoping(true);
        }
        this.mActivity.sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED));
        this.mLock.unlock();
    }

    public void startBackupStreamWithId(int mId) {
        if (this.m_backup_streams.get(mId) == null)
            return;

        this.mLock.lock();
        this.m_backup_streams.get(mId).play();
        BackupInfo backupInfo = m_downloading_backups.get(mId);
        if (backupInfo != null) {
            backupInfo.setIsOnStoping(false);
        }
        this.mActivity.sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED));
        this.mLock.unlock();
    }

    @Override
    public void beginFileMoving() {

    }

    @Override
    public void finishFileMoving(boolean isSuccessful) {

    }

    @Override
    public void CompletedSavingBackupFileWithRecordDate(String recordDate, String fileName, int fileSize, int channel, String uploadedDate) {
        Intent intent = new Intent(remotedvr.swiftconnection.Meta.HANDLE_SAVING_BACKUP_INFO);
	    Bundle bundle = new Bundle();
		bundle.putString(Meta.RECORD_DATE_KEY, recordDate);
		bundle.putString(Meta.FILE_NAME_KEY, fileName);
		bundle.putInt(Meta.FILE_SIZE_KEY, fileSize);
		bundle.putInt(Meta.CHANNEL_KEY, channel);
		bundle.putString(Meta.UPLOAD_DATE_KEY, uploadedDate);
		intent.putExtras(bundle);
		this.mActivity.sendBroadcast(intent);
    }
}
