package com.icatchinc.dvr.Handlers;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Adapters.PlayBackChannelAdapter;
import com.icatchinc.dvr.R;

import java.util.HashMap;

import remotedvr.swiftconnection.dvr.DVRApplication;

public class ChannelsHandler extends BaseHandler implements View.OnClickListener {
    public interface ChannelsHandlerInterface {
        void updateSelectedChannels();
    }

    BaseHandler mBaseHandler;
    PlayBackChannelAdapter mPlayBackChannelAdapter;
    public HashMap<Integer, Boolean> m_selected_channels = new HashMap<>();
    public ChannelsHandlerInterface mChannelsHandlerInterface;

    RecyclerView channel_rv;
    TextView channel_type_tv;

    public ChannelsHandler(BaseHandler mBaseHandler) {
        this.mBaseHandler = mBaseHandler;
        this.mActivity = this.mBaseHandler.mActivity;
        this.mRootView = this.mBaseHandler.mRootView;

        this.channel_type_tv = this.mRootView.findViewById(R.id.channel_type_tv);
        if (this.mBaseHandler instanceof PlaybackControlHandler) {
            this.channel_type_tv.setText(this.mActivity.getString(R.string.Downloaded_Channel));
        }
        else if (this.mBaseHandler instanceof EventPlaybackControlHandler) {
            this.channel_type_tv.setText(this.mActivity.getString(R.string.Filtered_Channel));
        }

        this.channel_rv = this.mRootView.findViewById(R.id.channel_rv);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this.mActivity, LinearLayoutManager.HORIZONTAL, false);
        this.channel_rv.setLayoutManager(linearLayoutManager);
        this.mPlayBackChannelAdapter = new PlayBackChannelAdapter(this.mActivity, this, 0, this.m_selected_channels);
        this.channel_rv.setAdapter(this.mPlayBackChannelAdapter);
    }

    public void setChannels() {
        DVRApplication mApp = (DVRApplication) this.mActivity.getApplication();
        if (this.mPlayBackChannelAdapter != null) {
            for (int i = 0; i < mApp.getPeer().getChannels().length + 1; i++) {
                this.m_selected_channels.put(i, true);
            }
            this.mPlayBackChannelAdapter.setTotalChannels(mApp.getPeer().getChannels().length);
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View view) {
        DVRApplication mApp = (DVRApplication) this.mActivity.getApplication();

        switch (view.getId()) {
            case R.id.play_function_channel_tv: {
                if (this.mActivity.isNeedToFilterClicking) {
                    return;
                }

                int row = (int) view.getTag();

                if (row != 0) {
                    if (!this.m_selected_channels.get(row)) {
                        this.m_selected_channels.put(row, true);
                        boolean isSelectedAll = true;
                        for(int i = 1; i < mApp.getPeer().getChannels().length + 1; i++) {
                            if (!this.m_selected_channels.get(i)) {
                                isSelectedAll = false;
                                break;
                            }
                        }
                        if (isSelectedAll) {
                            this.m_selected_channels.put(0, true);
                        }
                    } else {
                        this.m_selected_channels.put(row, false);
                        if (this.m_selected_channels.get(0)) {
                            this.m_selected_channels.put(0, false);
                        }
                    }
                }
                else {
                    boolean isNeedSelectedAll = !this.m_selected_channels.get(row);
                    for (int i = 0; i < mApp.getPeer().getChannels().length + 1; i++) {
                        if (isNeedSelectedAll) {
                            this.m_selected_channels.put(i, true);
                        }
                        else {
                            this.m_selected_channels.put(i, false);
                        }
                    }
                }

                this.mPlayBackChannelAdapter.notifyDataSetChanged();

                if (this.mChannelsHandlerInterface != null) {
                    this.mChannelsHandlerInterface.updateSelectedChannels();
                }
                break;
            }
        }
    }
}
