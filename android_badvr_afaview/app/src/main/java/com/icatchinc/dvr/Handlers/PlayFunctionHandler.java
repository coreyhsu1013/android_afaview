package com.icatchinc.dvr.Handlers;

import static remotedvr.swiftconnection.Meta.DOWNLOADING_BACKUPS_KEY;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.TedPermission;
import com.icatchinc.dvr.Activities.DownloadManageActivity;
import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Adapters.CustomLinearLayoutManager;
import com.icatchinc.dvr.Adapters.PlayFunctionAdapter;
import com.icatchinc.dvr.Dialogs.ChosenOptionTwoDialog;
import com.icatchinc.dvr.R;

import java.util.List;

import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class PlayFunctionHandler extends BaseHandler implements View.OnClickListener {
    public interface PlayFunctionHandlerInterFace {
        void clickDownloadingBtn(boolean isOnDownloading);
    }

    public static int MAX_PLAY_FUNCTIONS_PAGE_NUMBER = 3;

    private PlayFunctionHandlerInterFace mPlayFunctionHandlerInterFace;

    BaseHandler mBaseHandler;
    public int mCurrentPlayFunctionPage = 0;
    public int mTotalHeight;

    public RecyclerView play_function_rv;
    public TextView previous_tv;
    public TextView next_tv;
    public View page_one_indicator;
    public View page_two_indicator;
    public View page_three_indicator;

    public CustomLinearLayoutManager mPlayFunctionManager;
    public PlayFunctionAdapter mPlayFunctionAdapter;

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

    public PlayFunctionHandler(BaseHandler mBaseHandler, PlayFunctionHandlerInterFace mPlayFunctionHandlerInterFace, int totalHeight) {
        this.mBaseHandler = mBaseHandler;
        this.mActivity = this.mBaseHandler.mActivity;
        this.mRootView = this.mBaseHandler.mRootView;
        this.mTotalHeight = totalHeight;

        this.mPlayFunctionHandlerInterFace = mPlayFunctionHandlerInterFace;

        this.previous_tv = this.mRootView.findViewById(R.id.previous_tv);
        this.previous_tv.setOnClickListener(this);
        this.next_tv = this.mRootView.findViewById(R.id.next_tv);
        this.next_tv.setOnClickListener(this);
        this.play_function_rv = this.mRootView.findViewById(R.id.play_function_rv);
        this.mPlayFunctionManager = new CustomLinearLayoutManager(this.mActivity, false);
        this.mPlayFunctionManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        this.play_function_rv.setLayoutManager(this.mPlayFunctionManager);
        if (this.play_function_rv.getOnFlingListener() == null) {
            PagerSnapHelper snapHelper = new PagerSnapHelper();
            snapHelper.attachToRecyclerView(this.play_function_rv);
        }
        this.mPlayFunctionAdapter = new PlayFunctionAdapter(this.mActivity, this, this, totalHeight);
        this.play_function_rv.setAdapter(this.mPlayFunctionAdapter);
        this.play_function_rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (mPlayFunctionManager != null) {
                    mPlayFunctionManager.setScrollEnabled(false);
                }
            }
        });

        this.page_one_indicator = this.mRootView.findViewById(R.id.page_one_indicator);
        this.page_two_indicator = this.mRootView.findViewById(R.id.page_two_indicator);
        this.page_three_indicator = this.mRootView.findViewById(R.id.page_three_indicator);
    }

    public void setCurrentPlayFunctionPage(int page) {
        this.mCurrentPlayFunctionPage = page;
        this.mPlayFunctionManager.setScrollEnabled(true);
        this.play_function_rv.smoothScrollToPosition(this.mCurrentPlayFunctionPage);
        this.showPlayFunctionPageIndicator(this.mCurrentPlayFunctionPage);
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.previous_tv: {
                if (this.mCurrentPlayFunctionPage == 0) {
                    this.mCurrentPlayFunctionPage = MAX_PLAY_FUNCTIONS_PAGE_NUMBER - 1;
                }
                else {
                    this.mCurrentPlayFunctionPage--;
                }
                this.setCurrentPlayFunctionPage(this.mCurrentPlayFunctionPage);
                break;
            }

            case R.id.next_tv: {
                if (this.mCurrentPlayFunctionPage == MAX_PLAY_FUNCTIONS_PAGE_NUMBER - 1) {
                    this.mCurrentPlayFunctionPage = 0;
                }
                else {
                    this.mCurrentPlayFunctionPage++;
                }
                this.setCurrentPlayFunctionPage(this.mCurrentPlayFunctionPage);
                break;
            }

            case R.id.playfunction1_ib: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return;
                }

                if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                        || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                        && this.mActivity.m_event_playing_index < 0
                        && this.mActivity.m_event_previous_playing_index < 0) {
                    return;
                }

                int row = (int) view.getTag();
                switch (row) {
                    case 0:
                        if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                                && this.mActivity.m_event_playing_index < 0
                                && this.mActivity.m_event_previous_playing_index < 0) {
                            return;
                        }

                        this.mActivity.rewindStream();
                        break;
                    case 1:
                        if (!this.mActivity.m_is_on_download) {
                            this.mActivity.m_is_on_download = true;

                            if (!RemoteDVRActivity.isStreamPause) {
                                this.mActivity.m_event_previous_playing_index = this.mActivity.m_event_playing_index;
                                this.mActivity.m_event_playing_index = -1;
                                this.mActivity.pauseStreamView(false, null);
                                this.mPlayFunctionAdapter.notifyDataSetChanged();
                            }

                            if (this.mPlayFunctionHandlerInterFace != null) {
                                this.mPlayFunctionHandlerInterFace.clickDownloadingBtn(this.mActivity.m_is_on_download);
                            }
                        }
                        else {
                            this.mActivity.m_is_on_download = false;

                            if (RemoteDVRActivity.isStreamPause) {
                                this.mActivity.playStreamView();
                            }

                            if (this.mActivity.mBottomType != MainActivity.BottomType.BottomType_EventPlaybackPlayback) {
                                if (this.mPlayFunctionHandlerInterFace != null) {
                                    this.mPlayFunctionHandlerInterFace.clickDownloadingBtn(this.mActivity.m_is_on_download);
                                }
                            }
                            else {
                                this.mActivity.m_event_playing_index = this.mActivity.m_event_previous_playing_index;
                                this.mActivity.mEventPlaybackControlHandler.clickDownloadingBtn(this.mActivity.m_is_on_download);
                            }
                        }

                        this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        break;
                    case 2:
                        if (!this.mActivity.m_is_on_download) {
                            DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                            if (app == null || !app.m_bConnected) {
                                return;
                            }

                            int streamActive = 0;
                            if (!this.mActivity.m_is_hq) {
                                this.mActivity.m_is_hq = true;
                                streamActive = 1;
                            } else {
                                this.mActivity.m_is_hq = false;
                            }

                            Message msg = Message.obtain();
                            msg.what = Event.PEERSTREAM_SET_ACTIVE;
                            msg.arg1 = streamActive; //1為高畫質; 0為低畫質
                            app.getEvent().sendMessage(msg);

                            this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                            this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        }
                        else {
                            this.mActivity.showResetScreenFunction();
                        }
                        break;
                    default:
                        break;
                }
                break;
            }

            case R.id.playfunction2_ib: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return;
                }

                int row = (int) view.getTag();
                switch (row) {
                    case 0: {
                        if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                                && this.mActivity.m_event_playing_index < 0
                                && this.mActivity.m_event_previous_playing_index < 0) {
                            return;
                        }

                        if (!RemoteDVRActivity.isStreamPause) {
                            if (this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                    || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback) {
                                this.mActivity.m_event_previous_playing_index = this.mActivity.m_event_playing_index;
                                this.mActivity.m_event_playing_index = -1;
                                this.mActivity.mEventPlaybackControlHandler.mEventPlaybackAdapter.notifyDataSetChanged();
                            }

                            this.mActivity.pauseStreamView(false, null);
                        } else {
                            if (this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                    || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback) {
                                this.mActivity.m_event_playing_index = this.mActivity.m_event_previous_playing_index;
                                this.mActivity.mEventPlaybackControlHandler.mEventPlaybackAdapter.notifyDataSetChanged();
                            }

                            this.mActivity.playStreamView();
                        }

                        this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        break;
                    }
                    case 1: {
                        if (!this.mActivity.m_is_on_download) {
                            TedPermission.with(this.mActivity)
                                    .setPermissionListener(new PermissionListener() {
                                        @Override
                                        public void onPermissionGranted() {
                                            Intent intent = new Intent(PlayFunctionHandler.this.mActivity, DownloadManageActivity.class);
                                            Bundle bundle = new Bundle();
                                            bundle.putSerializable(DOWNLOADING_BACKUPS_KEY, PlayFunctionHandler.this.mActivity.m_downloading_backups);
                                            intent.putExtras(bundle);
                                            PlayFunctionHandler.this.mActivity.startActivity(intent);
                                        }

                                        @Override
                                        public void onPermissionDenied(List<String> deniedPermissions) {
                                            Toast.makeText(PlayFunctionHandler.this.mActivity, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                                    .setPermissions(permissions())
                                    .check();
                        }
                        else {
                            TedPermission.with(this.mActivity)
                                    .setPermissionListener(new PermissionListener() {
                                        @Override
                                        public void onPermissionGranted() {
                                            PlayFunctionHandler.this.mActivity.isNeedToFilterClicking = true;
                                            PlayFunctionHandler.this.mActivity.doBackup();
                                        }

                                        @Override
                                        @android.annotation.SuppressLint("NonConstantResourceId")
                                        public void onPermissionDenied(List<String> deniedPermissions) {
                                            Toast.makeText(PlayFunctionHandler.this.mActivity, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                                    .setPermissions(permissions())
                                    .check();
                        }
                        break;
                    }
                    case 2: {
                        if (this.mActivity.m_is_on_download) {
                            if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                    || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                                    && this.mActivity.m_event_playing_index < 0
                                    && this.mActivity.m_event_previous_playing_index < 0) {
                                return;
                            }

                            DVRApplication app = (DVRApplication) this.mActivity.getApplication();
                            if (app == null || !app.m_bConnected) {
                                return;
                            }

                            int streamActive = 0;
                            if (!this.mActivity.m_is_hq) {
                                this.mActivity.m_is_hq = true;
                                streamActive = 1;
                            } else {
                                this.mActivity.m_is_hq = false;
                            }

                            Message msg = Message.obtain();
                            msg.what = Event.PEERSTREAM_SET_ACTIVE;
                            msg.arg1 = streamActive; //1為高畫質; 0為低畫質
                            app.getEvent().sendMessage(msg);
                            this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                            this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        }
                        break;
                    }
                    default:
                        break;
                }
                break;
            }

            case R.id.playfunction3_ib: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return;
                }

                int row = (int) view.getTag();
                switch (row) {
                    case 0:
                        if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                                && this.mActivity.m_event_playing_index < 0
                                && this.mActivity.m_event_previous_playing_index < 0) {
                            return;
                        }

                        this.mActivity.forwardStream();
                        break;
                    case 1:
                        if (!this.mActivity.m_is_on_download) {
                            if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                                    || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                                    && this.mActivity.m_event_playing_index < 0
                                    && this.mActivity.m_event_previous_playing_index < 0) {
                                return;
                            }

                            if (!this.mActivity.m_is_soundon) {
                                this.mActivity.m_is_soundon = true;
                                ChosenOptionTwoDialog channelSoundDialog = new ChosenOptionTwoDialog(this.mActivity, R.layout.dialog_choose_option_two, ChosenOptionTwoDialog.ChosenType.ChannelSound);
                                channelSoundDialog.setCancelable(false);
                                channelSoundDialog.show();
                            }
                            else {
                                this.mActivity.m_is_soundon = false;
                                this.mActivity.setChannelSound(-1, true, false);
                            }
                            this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                            this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        }
                        else {
                            TedPermission.with(this.mActivity)
                                    .setPermissionListener(new PermissionListener() {
                                        @Override
                                        public void onPermissionGranted() {
                                            Intent intent = new Intent(PlayFunctionHandler.this.mActivity, DownloadManageActivity.class);
                                            Bundle bundle = new Bundle();
                                            bundle.putSerializable(DOWNLOADING_BACKUPS_KEY, PlayFunctionHandler.this.mActivity.m_downloading_backups);
                                            intent.putExtras(bundle);
                                            PlayFunctionHandler.this.mActivity.startActivity(intent);
                                        }

                                        @Override
                                        @android.annotation.SuppressLint("NonConstantResourceId")
                                        public void onPermissionDenied(List<String> deniedPermissions) {
                                            Toast.makeText(PlayFunctionHandler.this.mActivity, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                                    .setPermissions(permissions())
                                    .check();
                        }
                        break;
                    default:
                        break;
                }
                break;
            }

            case R.id.playfunction4_ib: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return;
                }

                if ((this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlayback
                        || this.mActivity.mBottomType == MainActivity.BottomType.BottomType_EventPlaybackPlayback)
                        && this.mActivity.m_event_playing_index < 0
                        && this.mActivity.m_event_previous_playing_index < 0) {
                    return;
                }

                int row = (int) view.getTag();
                switch (row) {
                    case 0: {
                        ChosenOptionTwoDialog allSpeedDialog = new ChosenOptionTwoDialog(this.mActivity, R.layout.dialog_choose_option_two, ChosenOptionTwoDialog.ChosenType.All);
                        allSpeedDialog.setCancelable(false);
                        allSpeedDialog.show();
                        break;
                    }
                    case 1:
                        if (!this.mActivity.m_is_on_download) {
                            this.mActivity.showResetScreenFunction();
                        }
                        else {
                            if (!this.mActivity.m_is_soundon) {
                                this.mActivity.m_is_soundon = true;
                                ChosenOptionTwoDialog channelSoundDialog = new ChosenOptionTwoDialog(this.mActivity, R.layout.dialog_choose_option_two, ChosenOptionTwoDialog.ChosenType.ChannelSound);
                                channelSoundDialog.setCancelable(false);
                                channelSoundDialog.show();
                            }
                            else {
                                this.mActivity.m_is_soundon = false;
                                this.mActivity.setChannelSound(-1, true, false);
                            }
                            this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                            this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                        }
                        break;
                    default:
                        break;
                }
                break;
            }

            case R.id.playfunction5_ib: {
//                if (this.mActivity.isNeedToFilterClicking) {
//                    return;
//                }
                this.mActivity.stopPlayingMode();
                break;
            }
        }
    }

    private void showPlayFunctionPageIndicator(int pageNumber) {
        this.page_one_indicator.setVisibility(View.INVISIBLE);
        this.page_two_indicator.setVisibility(View.INVISIBLE);
        this.page_three_indicator.setVisibility(View.INVISIBLE);

        switch (pageNumber) {
            case 0:
                this.page_one_indicator.setVisibility(View.VISIBLE);
                break;
            case 1:
                this.page_two_indicator.setVisibility(View.VISIBLE);
                break;
            case 2:
                this.page_three_indicator.setVisibility(View.VISIBLE);
                break;
        }
    }
}
