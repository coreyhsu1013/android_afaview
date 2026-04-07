package com.icatchinc.dvr.Activities;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.icatchinc.dvr.Adapters.DownloadAdapter;
import com.icatchinc.dvr.Adapters.MediaAdapter;
import com.icatchinc.dvr.Dialogs.PromptDialog;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SQLite.DBHandler;
import com.icatchinc.dvr.library.BuildConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import remotedvr.swiftconnection.Beans.BackupInfo;
import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.BackupFilesActivity;

import static remotedvr.swiftconnection.Meta.CHANNEL_KEY;
import static remotedvr.swiftconnection.Meta.DOWNLOADING_BACKUPS_KEY;
import static remotedvr.swiftconnection.Meta.UPLOAD_DATE_KEY;

public class DownloadManageActivity extends BaseActivity implements View.OnClickListener {
    public final static String FILE_ID        = "file_id";
    public final static String FILE_SRC       = "file_src";
    public final static String FILE_CONTENT_URI = "file_content_uri";
    public final static String FILE_NAME = "file_name";
    public final static String FILE_SIZE = "file_size";


    private HashMap<Integer, BackupInfo> m_downloading_backups;
    public ArrayList<HashMap<String, Object>> m_local_fileList = new ArrayList<>();
    private HashSet<Integer> mSelectedItems = new HashSet<>();
    private BackupFilesActivity.ImageLoader mImageLoader;
    private boolean m_is_editing = false;
    private boolean m_is_clicking_local_file = false;
    private int mIndexOfGoingToPlayLocalVideo = -1;

    TextView back_tv;
    TextView edit_tv;
    LinearLayout no_data_ll;
    TextView no_data_tv;
    RecyclerView downloading_data_rv;
    RecyclerView media_rv;
    RelativeLayout trash_rl;
    ImageButton trash_ib;
    TextView trash_tv;
    RelativeLayout media_rl;
    ImageButton media_ib;

    Handler mDownloadManageHandler;
    Runnable mGetLocalFileList;

    DownloadAdapter mDownloadAdapter;
    MediaAdapter mMediaAdapter;

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_download_manage);

        try
        {
            unregisterReceiver(myDownloadManageActivityReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
        finally
        {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_LOCAL_FILE_CHANGED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED);
            //registerReceiver(myDownloadManageActivityReceiver, intentFilter);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                try {
                    registerReceiver( myDownloadManageActivityReceiver, intentFilter, Context.RECEIVER_EXPORTED );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString());
                }
            } else {
                try {
                    registerReceiver( myDownloadManageActivityReceiver, intentFilter );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString());
                }
            }
        }

        if (this.getIntent() != null
                && this.getIntent().getExtras() != null
                && this.getIntent().getExtras().getSerializable(DOWNLOADING_BACKUPS_KEY) != null) {
            this.m_downloading_backups = (HashMap<Integer, BackupInfo>) this.getIntent().getExtras().getSerializable(DOWNLOADING_BACKUPS_KEY);
        }

        this.initUI();

        HandlerThread handlerThread = new HandlerThread("HandlerThreadForLoadFiles");
        handlerThread.start();
        this.mDownloadManageHandler = new Handler(handlerThread.getLooper());
        this.mGetLocalFileList = new Runnable() {
            @Override
            public void run() {
                final String rootBackupFolderPath = InitializeBackupFilesDir();
                LoadFiles(rootBackupFolderPath);


                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    mImageLoader.genThumbnail(rootBackupFolderPath + "/cache");
                }

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        DownloadManageActivity.this.showCurrentStatusView();
                        if (DownloadManageActivity.this.mMediaAdapter != null) {
                            DownloadManageActivity.this.mMediaAdapter.notifyDataSetChanged();
                        }
                    }
                });
            }
        };

        this.getLocalFileList();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case Meta.GO_TO_PLAY_LOCAL_VIDEO_REQUEST:
                    if (data != null && data.getExtras() != null
                            && data.getExtras().getBoolean(Meta.IS_NEED_RELOAD_LOCAL_VIDEO_FILES_KEY, false)) {
                        if (this.mIndexOfGoingToPlayLocalVideo >= 0) {
                            HashSet<Integer> selectedIndexSet = new HashSet<>();
                            selectedIndexSet.add(Integer.valueOf(this.mIndexOfGoingToPlayLocalVideo));
                            this.deleteSelectedItems(selectedIndexSet);
                            this.mIndexOfGoingToPlayLocalVideo = -1;
                        }
                        this.getLocalFileList();
                    }
                    break;
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        try
        {
            unregisterReceiver(myDownloadManageActivityReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
    }

    private void initUI() {
        this.back_tv = this.findViewById(R.id.back_tv);
        this.back_tv.setOnClickListener(this);
        this.edit_tv = this.findViewById(R.id.edit_tv);
        this.edit_tv.setOnClickListener(this);
        this.edit_tv.setVisibility(View.INVISIBLE);
        this.no_data_ll = this.findViewById(R.id.no_data_ll);
        this.no_data_tv = this.findViewById(R.id.no_data_tv);

        this.downloading_data_rv = this.findViewById(R.id.downloading_data_rv);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        this.downloading_data_rv.setLayoutManager(linearLayoutManager);
        this.mDownloadAdapter = new DownloadAdapter(this, this, this.m_downloading_backups);
        this.downloading_data_rv.setAdapter(this.mDownloadAdapter);

        this.media_rv = this.findViewById(R.id.media_rv);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 3);
        this.media_rv.setLayoutManager(gridLayoutManager);
        this.mImageLoader = new BackupFilesActivity.ImageLoader();
        this.mMediaAdapter = new MediaAdapter(this, this, this.m_local_fileList, this.mImageLoader, this.mSelectedItems);
        this.media_rv.setAdapter(this.mMediaAdapter);

        this.trash_rl = this.findViewById(R.id.trash_rl);
        this.trash_ib = this.findViewById(R.id.trash_ib);
        this.trash_ib.setOnClickListener(this);
        this.trash_tv = this.findViewById(R.id.trash_tv);
        this.media_rl = this.findViewById(R.id.media_rl);
        this.media_ib = this.findViewById(R.id.media_ib);
        this.media_ib.setOnClickListener(this);
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.back_tv:
                this.finish();
                break;
            case R.id.edit_tv:
                if (!this.m_is_editing) {
                    this.m_is_editing = true;
                    this.trash_rl.setVisibility(View.VISIBLE);
                    this.edit_tv.setText(this.getString(R.string.Editing));
                }
                else {
                    this.m_is_editing = false;
                    this.trash_rl.setVisibility(View.GONE);
                    this.edit_tv.setText(this.getString(R.string.Edit));
                }
                this.mMediaAdapter.setIsEditing(this.m_is_editing);
                break;
            case R.id.trash_ib:
                if (this.m_is_editing) {
                    PromptDialog trashDialog = new PromptDialog(this, R.layout.dialog_prompt, "", null, this.getString(R.string.Please_Confirm_Whether_Delete_Selected_Files), this.getString(R.string.MSG_CANCEL), null, false, null);

                    View.OnClickListener onClickTrashListener = new View.OnClickListener() {
                        @Override
                        @android.annotation.SuppressLint("NonConstantResourceId")
                        public void onClick(View view) {
                            DownloadManageActivity.this.deleteSelectedItems(DownloadManageActivity.this.mSelectedItems);
                            DownloadManageActivity.this.mSelectedItems.clear();
                            DownloadManageActivity.this.getLocalFileList();
                            trashDialog.dismiss();
                        }
                    };

                    HashMap<String, View.OnClickListener> otherButtonMap = new HashMap<>();
                    otherButtonMap.put(this.getString(R.string.MSG_YES), onClickTrashListener);
                    trashDialog.setOtherButtonMap(otherButtonMap);
                    trashDialog.setCancelable(false);
                    trashDialog.show();
                }
                else {

                }
                break;
            case R.id.media_ib:
                DownloadManageActivity.this.m_is_clicking_local_file = !DownloadManageActivity.this.m_is_clicking_local_file;
                DownloadManageActivity.this.showCurrentStatusView();
                break;
            case R.id.media_iv:
                int rowIndex = (int) view.getTag();
                if (!this.m_is_editing) {
                    this.mIndexOfGoingToPlayLocalVideo = rowIndex;

                    Intent intent = new Intent(this, PlayLocalVideoActivity.class);

                    String uriString;
                    String fileName;

                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                        BackupFilesActivity.FileHolder fileHolder = ((BackupFilesActivity.FileHolder) this.mMediaAdapter.mList.get(rowIndex).get(FILE_SRC));
                        uriString = fileHolder.getAbsoluteName();
                        fileName = fileHolder.getFileName();
                    }
                    else
                    {
                        uriString = ((Uri) this.mMediaAdapter.mList.get(rowIndex).get(FILE_CONTENT_URI)).toString();
                        fileName = (String) this.mMediaAdapter.mList.get(rowIndex).get(FILE_NAME);
                    }

                    String[] fileInfo = fileName.split("_");
                    intent.putExtra(Meta.PLAYING_URI_STRING_KEY, uriString);
                    intent.putExtra(CHANNEL_KEY, fileInfo[1]);
                    intent.putExtra(UPLOAD_DATE_KEY, String.format("%s_%s", fileInfo[4], fileInfo[5].substring(0, 6)));
                    this.startActivityForResult(intent, Meta.GO_TO_PLAY_LOCAL_VIDEO_REQUEST);
                }
                else {
                    Integer selectedIndex = Integer.valueOf(rowIndex);
                    if (!this.mSelectedItems.contains(selectedIndex)) {
                        this.mSelectedItems.add(selectedIndex);
                    }
                    else {
                        this.mSelectedItems.remove(selectedIndex);
                    }
                    this.mMediaAdapter.notifyDataSetChanged();
                }
                break;
        }
    }

    private void showCurrentStatusView() {
        if (!this.m_is_clicking_local_file) {
            this.media_rv.setVisibility(View.INVISIBLE);
            this.edit_tv.setVisibility(View.INVISIBLE);
            this.trash_rl.setVisibility(View.GONE);

            if (this.m_downloading_backups.size() > 0) {
                this.no_data_ll.setVisibility(View.INVISIBLE);
                this.downloading_data_rv.setVisibility(View.VISIBLE);
            }
            else {
                this.no_data_ll.setVisibility(View.VISIBLE);
                this.no_data_tv.setText(this.getString(R.string.NO_Downloading_Data));
                this.downloading_data_rv.setVisibility(View.INVISIBLE);
            }

            this.media_rl.setBackground(null);
        }
        else {
            this.downloading_data_rv.setVisibility(View.INVISIBLE);
            this.edit_tv.setVisibility(View.VISIBLE);

            if (!this.m_is_editing) {
                this.trash_rl.setVisibility(View.GONE);
                this.edit_tv.setText(this.getString(R.string.Edit));
            }
            else {
                this.trash_rl.setVisibility(View.VISIBLE);
                this.edit_tv.setText(this.getString(R.string.Editing));
            }

            this.media_rl.setBackgroundColor(this.getResources().getColor(R.color.colorPrimary4, null));

            if (this.m_local_fileList.size() > 0) {
                this.media_rv.setVisibility(View.VISIBLE);
                this.no_data_ll.setVisibility(View.INVISIBLE);
            }
            else {
                this.media_rv.setVisibility(View.INVISIBLE);
                this.no_data_ll.setVisibility(View.VISIBLE);
                this.no_data_tv.setText(this.getString(R.string.NO_Video_Data));
            }
        }

        if (this.mDownloadAdapter != null) {
            this.mDownloadAdapter.notifyDataSetChanged();
        }

        if (this.mMediaAdapter != null) {
            this.mMediaAdapter.notifyDataSetChanged();
        }
    }

    private void getLocalFileList() {
        this.mDownloadManageHandler.post(this.mGetLocalFileList);
    }

    private String InitializeBackupFilesDir() {
        String root = null;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (Environment.getExternalStorageState().equals(android.os.Environment.MEDIA_MOUNTED)) {

                File storage = Environment.getExternalStorageDirectory();
                root = storage.getPath() + "/" + getResources().getString(R.string.appName);
            }
        }
        else
        {
            root = Environment.DIRECTORY_DOWNLOADS + "/" + BuildConfig.FLAVOR;
        }

        return root;
    }

    private int LoadFiles(String rootBackupFolderPath) {
        this.m_local_fileList.clear();

        int result = 0;

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            File files = new File(rootBackupFolderPath);
            File[] fileList = files.listFiles();

            if (fileList == null)
                return 0;

            for (int i = 0; i < fileList.length; i++) {
                String extension;
                int dotPos = fileList[i].getName().lastIndexOf(".");
                extension = fileList[i].getName().substring(dotPos + 1);
                if (extension.compareToIgnoreCase("mp4") != 0)
                    continue;

                HashMap<String, Object> item = new HashMap<>();

                String name = fileList[i].getName().substring(0 , dotPos);
                BackupFilesActivity.FileHolder file = new BackupFilesActivity.FileHolder(rootBackupFolderPath, name, "mp4");
                file.setLength(fileList[i].length());

                // inform Android to refresh file
//            Log.d(TAG, "file= " + file.getAbsoluteName());
                this.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
                        Uri.fromFile(new File(file.getAbsoluteName()))));
                item.put(FILE_SRC, file);
                item.put(FILE_ID,  i);
                this.m_local_fileList.add(item);
            }

            result = fileList.length;
        }
        else
        {
            Cursor cursor = AppUtility.getMediaStoreQueryCursor(this);

            // Cache column indices.
            int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
            int nameColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
            int durationColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);
            int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE);

            while (cursor.moveToNext()) {
                // Get values of columns for a given video.
                long id = cursor.getLong(idColumn);
                String name = cursor.getString(nameColumn);
                int duration = cursor.getInt(durationColumn);
                int size = cursor.getInt(sizeColumn);

                Uri contentUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);

                HashMap<String, Object> item = new HashMap<>();

                item.put(FILE_CONTENT_URI, contentUri);
                item.put(FILE_ID, id);
                item.put(FILE_NAME, name);
                item.put(FILE_SIZE, size);
                this.m_local_fileList.add(item);

                // Stores column values and the contentUri in a local object
                // that represents the media file.
//                videoList.add(new Video(contentUri, name, duration, size));
                result += 1;
            }
        }


        return result;
    }

    public void deleteSelectedItems(HashSet<Integer> selectedItems) {
        for (int index : selectedItems) {
            String fileName = null;

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                BackupFilesActivity.FileHolder fileHolder = ((BackupFilesActivity.FileHolder) this.mMediaAdapter.mList.get(index).get(FILE_SRC));

                if (fileHolder != null) {
                    fileName = fileHolder.getFileName();
                    File file = new File(fileHolder.getAbsoluteName());
                    if (!file.delete()) {
                        Toast.makeText(this, com.icatchinc.dvr.library.R.string.deleteFailed, Toast.LENGTH_LONG).show();
                        continue;
                    }

                    BackupFilesActivity.FileHolder cache = this.mImageLoader.getCachePath();
                    BackupFilesActivity.FileHolder thumb = new BackupFilesActivity.FileHolder(cache.getPath(), fileHolder.getName(), cache.getExtension());
                    new File(fileHolder.getAbsoluteName()).delete(); // delete .mp4
                    new File(thumb.getAbsoluteName()).delete();    // delete thumbnail
                }
            }
            else
            {
                fileName = (String) this.mMediaAdapter.mList.get(index).get(FILE_NAME);
                Uri contentUri = (Uri) this.mMediaAdapter.mList.get(index).get(FILE_CONTENT_URI);
                long file_id = (long) this.mMediaAdapter.mList.get(index).get(FILE_ID);
                AppUtility.getMediaStoreDeleteResult(this, contentUri, file_id);
            }

            if (fileName != null)
            {
                String[] fileInfo = fileName.split("_");
                DBHandler.Instance().deleteBackupFile(this, fileInfo[1], String.format("%s_%s", fileInfo[4], fileInfo[5].substring(0, 6)));
            }
        }
    }

    private final BroadcastReceiver myDownloadManageActivityReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getAction() != null) {
                switch (intent.getAction()) {
                    case remotedvr.swiftconnection.Meta.HANDLE_DOWNLOADING_BACKUP_DATA_CHANGED: {
                        if (intent.getExtras() != null && intent.getExtras().getSerializable(DOWNLOADING_BACKUPS_KEY) != null) {
                            Bundle bundle = intent.getExtras();
                            HashMap<Integer, BackupInfo> latestDownloadingBackups = (HashMap<Integer, BackupInfo>) bundle.getSerializable(DOWNLOADING_BACKUPS_KEY);
                            DownloadManageActivity.this.m_downloading_backups.clear();
                            DownloadManageActivity.this.m_downloading_backups.putAll(latestDownloadingBackups);

                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    DownloadManageActivity.this.showCurrentStatusView();
                                    if (DownloadManageActivity.this.mDownloadAdapter != null) {
                                        DownloadManageActivity.this.mDownloadAdapter.notifyDataSetChanged();
                                    }
                                }
                            });
                        }
                        break;
                    }

                    case remotedvr.swiftconnection.Meta.HANDLE_LOCAL_FILE_CHANGED: {
                        DownloadManageActivity.this.getLocalFileList();
                        break;
                    }
                }
            }
        }
    };
}
