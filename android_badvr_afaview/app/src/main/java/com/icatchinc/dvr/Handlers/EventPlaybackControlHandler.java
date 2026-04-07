package com.icatchinc.dvr.Handlers;

import android.os.Bundle;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Adapters.EventPlaybackAdapter;
import com.icatchinc.dvr.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;

import remotedvr.swiftconnection.Beans.LogInfo;
import remotedvr.swiftconnection.Meta;
import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class EventPlaybackControlHandler extends BaseHandler implements View.OnClickListener, PlayFunctionHandler.PlayFunctionHandlerInterFace, ChannelsHandler.ChannelsHandlerInterface {
    public View view_event_playback;
    public RelativeLayout selected_date_rl;
    public TextView selected_date_tv;
    public RecyclerView event_playback_rv;
    public LinearLayout no_data_ll;
    public View event_playback_channel_view;
    public View event_playback_playfunction_view;

    public EventPlaybackAdapter mEventPlaybackAdapter;

    public ChannelsHandler mChannelsHandler;
    public PlayFunctionHandler mPlayFunctionHandler;

    public EventPlaybackControlHandler(MainActivity mActivity) {
        this.mActivity = mActivity;

        this.view_event_playback = this.mActivity.findViewById(R.id.view_event_playback);
        this.mRootView = this.view_event_playback;
        this.selected_date_rl = this.view_event_playback.findViewById(R.id.selected_date_rl);
        this.selected_date_rl.setOnClickListener(this);

        this.selected_date_tv = this.view_event_playback.findViewById(R.id.selected_date_tv);
        this.no_data_ll = this.view_event_playback.findViewById(R.id.no_data_ll);
        this.event_playback_channel_view = this.view_event_playback.findViewById(R.id.event_playback_channel_view);
        this.event_playback_playfunction_view = this.view_event_playback.findViewById(R.id.event_playback_playfunction_view);

        this.event_playback_rv = this.view_event_playback.findViewById(R.id.event_playback_rv);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this.mActivity, LinearLayoutManager.VERTICAL, false);
        this.event_playback_rv.setLayoutManager(linearLayoutManager);

        this.mEventPlaybackAdapter = new EventPlaybackAdapter(this.mActivity, this, this, RemoteDVRActivity.mLogInfoHashMap);
        this.event_playback_rv.setAdapter(this.mEventPlaybackAdapter);
    }

    public void resizeViews(int functionViewHeight) {
        this.mPlayFunctionHandler = new PlayFunctionHandler(this, this, functionViewHeight);
        this.mChannelsHandler = new ChannelsHandler(this);
        this.mChannelsHandler.mChannelsHandlerInterface = this;
        DVRApplication app = (DVRApplication)this.mActivity.getApplication();
        if (app.m_bConnected) {
            this.mChannelsHandler.setChannels();
        }
    }

    public void setDate() {
        this.selected_date_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatDate(this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay));
    }

    public void playLogWithRow(int selectedRow, boolean isChangedLogList) {
        this.mActivity.isNeedToFilterClicking = true;
        this.mActivity.m_event_playing_index = selectedRow;
        RemoteDVRActivity.isStreamPause = false;

        ArrayList<LogInfo> logInfos = new ArrayList<>(RemoteDVRActivity.mLogInfoHashMap.values());
        Collections.sort(logInfos);
        LogInfo theLogInfo = logInfos.get(selectedRow);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(theLogInfo.getTime());

        this.mActivity.mCurrentHour = cal.get(Calendar.HOUR_OF_DAY);
        this.mActivity.mCurrentMinute = cal.get(Calendar.MINUTE);
        this.mActivity.mCurrentSecond = cal.get(Calendar.SECOND);

        Log.e(EventPlaybackControlHandler.class.getName(), String.format("PlayTime = %04d-%02d-%02d_%02d:%02d:%02d", mActivity.mCurrentYear,
                mActivity.mCurrentMonth,
                mActivity.mCurrentDay,
                mActivity.mCurrentHour,
                mActivity.mCurrentMinute,
                mActivity.mCurrentSecond));

        if (isChangedLogList
                || this.mActivity.m_event_previous_playing_index != this.mActivity.m_event_playing_index) {
            cal.setTimeInMillis(0);
            cal.set(Calendar.YEAR, mActivity.mCurrentYear);
            cal.set(Calendar.MONTH, mActivity.mCurrentMonth - 1);
            cal.set(Calendar.DAY_OF_MONTH, mActivity.mCurrentDay);
            cal.set(Calendar.HOUR_OF_DAY, mActivity.mCurrentHour);
            cal.set(Calendar.MINUTE, mActivity.mCurrentMinute);
            cal.set(Calendar.SECOND, mActivity.mCurrentSecond);
            mActivity.goToTheDateForPlaying(cal);
        }
        else {
            this.mActivity.playStreamView();
        }

        this.mActivity.mPlaybackControlHandler.adjustStartTimeAndEndTime(true, !RemoteDVRActivity.isStreamPause);

        this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
        this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
        this.mActivity.mEventPlaybackControlHandler.mEventPlaybackAdapter.notifyDataSetChanged();
    }

    public void stopLogPlay() {
        this.mActivity.m_event_previous_playing_index = this.mActivity.m_event_playing_index;
        this.mActivity.m_event_playing_index = -1;
        RemoteDVRActivity.isStreamPause = true;

        this.mActivity.pauseStreamView(false, null);

        this.mActivity.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
        this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
        this.mActivity.mEventPlaybackControlHandler.mEventPlaybackAdapter.notifyDataSetChanged();
    }

    @Override
    public void clickDownloadingBtn(boolean isOnDownloading) {
        if (isOnDownloading) {
            this.mActivity.setBottomType(MainActivity.BottomType.BottomType_EventPlaybackPlayback);
            this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.setCurrentPlayFunctionPage(this.mPlayFunctionHandler.mCurrentPlayFunctionPage);
        }
        else {
            this.mActivity.setBottomType(MainActivity.BottomType.BottomType_EventPlayback);
            this.mPlayFunctionHandler.setCurrentPlayFunctionPage(this.mActivity.mPlaybackControlHandler.mPlayFunctionHandler.mCurrentPlayFunctionPage);
        }
    }

    @Override
    public void updateSelectedChannels() {
        if (this.mActivity.progressBar != null) {
            this.mActivity.progressBar.setVisibility(View.VISIBLE);
        }
        this.mActivity.isNeedToFilterClicking = true;

        DVRApplication app = (DVRApplication) this.mActivity.getApplication();
        Message msg = Message.obtain();
        msg.what = Event.PEERLOG_UPDATE_LOG_LIST;
        Bundle bundle = new Bundle();
        bundle.putSerializable(Meta.SELECTED_CHANNELS_KEY, this.mChannelsHandler.m_selected_channels);
        msg.setData(bundle);
        app.getEvent().sendMessage(msg);
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        if (this.mActivity.isNeedToFilterClicking) {
            return;
        }

        switch (view.getId()) {
            case R.id.selected_date_rl:
                this.mActivity.showPlaybackFunction(true, true);
                break;
            case R.id.play_or_stop_ib: {
                int row = (int) view.getTag();
                if (this.mActivity.m_event_playing_index != row) {
                    this.playLogWithRow(row, false);
                }
                else {
                    this.stopLogPlay();
                }
                break;
            }
        }
    }
}
