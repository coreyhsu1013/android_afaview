package com.icatchinc.dvr.Activities;

import java.util.Locale;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;

import com.icatchinc.dvr.Beans.BackupFile;
import com.icatchinc.dvr.Dialogs.PromptDialog;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SQLite.DBHandler;
import com.icatchinc.dvr.Utilities;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static remotedvr.swiftconnection.Meta.CHANNEL_KEY;
import static remotedvr.swiftconnection.Meta.UPLOAD_DATE_KEY;

public class PlayLocalVideoActivity extends BaseActivity implements View.OnClickListener {
    ScheduledExecutorService mScheduledExecutorService;
    int mCurrentPosition = 0;
    String mUriString = null;
    BackupFile mBackupFile = null;
    boolean m_isShowingInfo = false;

    Runnable UpdateCurrentPosition = new Runnable(){
        @Override
        public void run() {
            mCurrentPosition = play_vv.getCurrentPosition();
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    current_play_time_tv.setText(String.format(Locale.US, "%02d:%02d", TimeUnit.MILLISECONDS.toMinutes(mCurrentPosition), TimeUnit.MILLISECONDS.toSeconds(mCurrentPosition) - TimeUnit.MILLISECONDS.toMinutes(mCurrentPosition) * 60));
                    play_sb.setProgress(mCurrentPosition);
                }
            });
            Log.e("", String.format(Locale.US, "Player Current Position = %d", mCurrentPosition));
        }
    };

    RelativeLayout top_rl;
    TextView back_tv;
    VideoView play_vv;
    RelativeLayout detail_info_rl;
    TextView record_date_tv;
    TextView file_name_tv;
    TextView file_size_tv;
    RelativeLayout bottom_rl;
    ImageButton trash_ib;
    RelativeLayout info_rl;
    ImageButton info_ib;
    RelativeLayout control_rl;
    ImageButton play_stop_ib;
    SeekBar play_sb;
    TextView current_play_time_tv;
    TextView total_play_time_tv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_local_video);
        this.initUI(this.getResources().getConfiguration().orientation);
    }

    public void initUI(int orientation) {
        if (Configuration.ORIENTATION_PORTRAIT == orientation) {
            this.top_rl = this.findViewById(R.id.top_rl);
            this.back_tv = this.findViewById(R.id.back_tv);
            this.back_tv.setOnClickListener(this);
            this.play_vv = this.findViewById(R.id.play_vv);
            this.detail_info_rl = this.findViewById(R.id.detail_info_rl);
            this.record_date_tv = this.findViewById(R.id.record_date_tv);
            this.file_name_tv = this.findViewById(R.id.file_name_tv);
            this.file_size_tv = this.findViewById(R.id.file_size_tv);
            this.bottom_rl = this.findViewById(R.id.bottom_rl);
            this.trash_ib = this.findViewById(R.id.trash_ib);
            this.trash_ib.setOnClickListener(this);
            this.info_rl = this.findViewById(R.id.info_rl);
            this.info_ib = this.findViewById(R.id.info_ib);
            this.info_ib.setOnClickListener(this);
            this.control_rl = this.findViewById(R.id.control_rl);
            this.play_stop_ib = this.findViewById(R.id.play_stop_ib);
            this.play_stop_ib.setOnClickListener(this);
            this.play_sb = this.findViewById(R.id.play_sb);
            this.current_play_time_tv = this.findViewById(R.id.current_play_time_tv);
            this.current_play_time_tv.setText("00:00");
            this.total_play_time_tv = this.findViewById(R.id.total_play_time_tv);

            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.play_vv.getLayoutParams();
            layoutParams.height = Utilities.getSizeOfScreen(this).getWidth() * 3 / 4;
        }
        else {
            this.play_vv = this.findViewById(R.id.play_vv);
            this.control_rl = this.findViewById(R.id.control_rl);
            this.play_stop_ib = this.findViewById(R.id.play_stop_ib);
            this.play_stop_ib.setOnClickListener(this);
            this.play_sb = this.findViewById(R.id.play_sb);
            this.current_play_time_tv = this.findViewById(R.id.current_play_time_tv);
            this.current_play_time_tv.setText("00:00");
            this.total_play_time_tv = this.findViewById(R.id.total_play_time_tv);
        }

        if (this.mUriString == null) {
            if (this.getIntent() != null && this.getIntent().getStringExtra(Meta.PLAYING_URI_STRING_KEY) != null) {
                this.mUriString = this.getIntent().getStringExtra(Meta.PLAYING_URI_STRING_KEY);
            }
        }

        if (this.mBackupFile == null) {
            if (this.getIntent() != null
                    && this.getIntent().getStringExtra(CHANNEL_KEY) != null
                    && this.getIntent().getStringExtra(UPLOAD_DATE_KEY) != null) {
                String channel = this.getIntent().getStringExtra(CHANNEL_KEY);
                String uploadDate = this.getIntent().getStringExtra(UPLOAD_DATE_KEY);
                List<BackupFile> backupFiles = DBHandler.Instance().getBackupFiles(this, channel, uploadDate);
                if (backupFiles.size() > 0) {
                    this.mBackupFile = backupFiles.get(0);
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss", this.getResources().getConfiguration().locale);
                    try {
                        Date recordDate = simpleDateFormat.parse(this.mBackupFile.getRecordDate());
                        if (recordDate != null) {
                            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat(this.getString(R.string.Date_Format_1), this.getResources().getConfiguration().locale);
                            this.record_date_tv.setText(simpleDateFormat2.format(recordDate));
                        }
                        this.file_name_tv.setText(this.mBackupFile.getFileName());
                        this.file_size_tv.setText(this.mBackupFile.getFileSize());
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                }
            }
        }

        if (this.mUriString != null) {
            this.play_vv.setVideoURI(Uri.parse(this.mUriString));

            this.play_vv.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            total_play_time_tv.setText(String.format(Locale.US, "%02d:%02d", TimeUnit.MILLISECONDS.toMinutes(play_vv.getDuration()), TimeUnit.MILLISECONDS.toSeconds(play_vv.getDuration()) - TimeUnit.MILLISECONDS.toMinutes(play_vv.getDuration()) * 60));
                            play_sb.setMax(play_vv.getDuration());
                            play_stop_ib.setImageDrawable(getDrawable(R.drawable.button_pause_for_mpeg4player));
                        }
                    });
                    play_vv.start();
                    play_vv.seekTo(mCurrentPosition);
                }
            });

            this.play_vv.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mediaPlayer) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            mCurrentPosition = play_vv.getDuration();
                            play_sb.setProgress(mCurrentPosition);
                            current_play_time_tv.setText(String.format(Locale.US, "%02d:%02d", TimeUnit.MILLISECONDS.toMinutes(mCurrentPosition), TimeUnit.MILLISECONDS.toSeconds(mCurrentPosition) - TimeUnit.MILLISECONDS.toMinutes(mCurrentPosition) * 60));
                            play_stop_ib.setImageDrawable(getDrawable(R.drawable.button_play_for_mpeg4player));
                        }
                    });
                }
            });

            this.mScheduledExecutorService = Executors.newScheduledThreadPool(1);
            this.mScheduledExecutorService.scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                    play_vv.post(UpdateCurrentPosition);
                }
            }, 3000, 1000, TimeUnit.MILLISECONDS);

            this.play_sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                    play_vv.seekTo(i);
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {

                }
            });
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
//        setContentView(R.layout.activity_play_local_video);
//        this.initUI(newConfig.orientation);
        if (Configuration.ORIENTATION_PORTRAIT == newConfig.orientation) {
            this.top_rl.setVisibility(View.VISIBLE);
            this.bottom_rl.setVisibility(View.VISIBLE);

            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.play_vv.getLayoutParams();
            layoutParams.width = RelativeLayout.LayoutParams.MATCH_PARENT;
            layoutParams.height = Utilities.getSizeOfScreen(this).getWidth() * 3 / 4;
        }
        else {
            this.top_rl.setVisibility(View.GONE);
            this.bottom_rl.setVisibility(View.GONE);

            int statusBarHeight = 0;
            int resourceId = this.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resourceId > 0) {
                statusBarHeight = this.getResources().getDimensionPixelSize(resourceId);
            }

            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.play_vv.getLayoutParams();
            layoutParams.width = Utilities.getSizeOfScreen(this).getWidth();
            layoutParams.height = RelativeLayout.LayoutParams.MATCH_PARENT;
        }
        super.onConfigurationChanged(newConfig);
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.back_tv:
                this.finish();
                break;

            case R.id.play_stop_ib:
                if (this.play_vv.isPlaying()) {
                    this.play_vv.pause();
                    this.play_stop_ib.setImageDrawable(this.getDrawable(R.drawable.button_play_for_mpeg4player));
                }
                else {
                    this.play_vv.start();
                    this.play_stop_ib.setImageDrawable(this.getDrawable(R.drawable.button_pause_for_mpeg4player));
                }
                break;

            case R.id.trash_ib: {
                PromptDialog trashDialog = new PromptDialog(this, R.layout.dialog_prompt, "", null, this.getString(R.string.Please_Confirm_Whether_Delete_The_File), this.getString(R.string.MSG_CANCEL), null, false, null);

                View.OnClickListener onClickTrashListener = new View.OnClickListener() {
                    @Override
                    @android.annotation.SuppressLint("NonConstantResourceId")
                    public void onClick(View view) {
                        Intent intent = new Intent();
                        Bundle bundle = new Bundle();
                        bundle.putBoolean(Meta.IS_NEED_RELOAD_LOCAL_VIDEO_FILES_KEY, true);
                        intent.putExtras(bundle);
                        PlayLocalVideoActivity.this.setResult(Activity.RESULT_OK, intent);
                        PlayLocalVideoActivity.this.finish();
                        trashDialog.dismiss();
                    }
                };

                HashMap<String, View.OnClickListener> otherButtonMap = new HashMap<>();
                otherButtonMap.put(this.getString(R.string.MSG_YES), onClickTrashListener);
                trashDialog.setOtherButtonMap(otherButtonMap);
                trashDialog.setCancelable(false);
                trashDialog.show();
                break;
            }

            case R.id.info_ib:
                if (!this.m_isShowingInfo) {
                    this.m_isShowingInfo = true;
                    this.detail_info_rl.setVisibility(View.VISIBLE);
                    this.info_rl.setBackgroundColor(this.getResources().getColor(R.color.colorPrimary4, null));
                }
                else {
                    this.m_isShowingInfo = false;
                    this.detail_info_rl.setVisibility(View.INVISIBLE);
                    this.info_rl.setBackground(null);
                }
                break;
        }
    }
}
