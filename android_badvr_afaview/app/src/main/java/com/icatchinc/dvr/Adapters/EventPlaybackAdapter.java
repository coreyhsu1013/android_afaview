package com.icatchinc.dvr.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Handlers.EventPlaybackControlHandler;
import com.icatchinc.dvr.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import remotedvr.swiftconnection.Beans.LogInfo;

public class EventPlaybackAdapter extends RecyclerView.Adapter<EventPlaybackAdapter.EventPlaybackViewHolder> {
    MainActivity mActivity;
    EventPlaybackControlHandler mEventPlaybackControlHandler;
    public HashMap<Integer, LogInfo> mLogInfoHashMap;
    private View.OnClickListener onClickListener;
    SimpleDateFormat mSimpleDateFormat;

    public EventPlaybackAdapter(MainActivity mActivity, EventPlaybackControlHandler mEventPlaybackControlHandler, View.OnClickListener onClickListener, HashMap<Integer, LogInfo> mLogInfoHashMap) {
        this.mActivity = mActivity;
        this.mEventPlaybackControlHandler = mEventPlaybackControlHandler;
        this.onClickListener = onClickListener;
        this.mLogInfoHashMap = mLogInfoHashMap;
        this.mSimpleDateFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);
    }

    @NonNull
    @Override
    public EventPlaybackAdapter.EventPlaybackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_event_playback, parent, false);
        EventPlaybackViewHolder viewHolder = new EventPlaybackViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull EventPlaybackAdapter.EventPlaybackViewHolder holder, int position) {
        ArrayList<LogInfo> logInfos = new ArrayList<>(this.mLogInfoHashMap.values());
        Collections.sort(logInfos);

        holder.play_or_stop_ib.setTag(position);
        holder.play_or_stop_ib.setOnClickListener(this.onClickListener);

        LogInfo theLogInfo = logInfos.get(position);
        holder.log_type_tv.setText(theLogInfo.getType());

        if (theLogInfo.getChannel() < 0) {
            holder.channel_tv.setText(this.mActivity.getString(R.string.Multiple_CH));
        }
        else {
            holder.channel_tv.setText(String.format(Locale.US, "CH%02d", theLogInfo.getChannel() + 1));
        }

        holder.trigger_time_tv.setText(String.format(this.mActivity.getString(R.string.TRIGGER_AT_TIME), this.mSimpleDateFormat.format(new Date(theLogInfo.getTime()))));

        if (this.mActivity.m_event_playing_index == position) {
            holder.play_or_stop_ib.setImageDrawable(this.mActivity.getResources().getDrawable(R.drawable.btn_event_pause, null));
            holder.itemView.setBackgroundColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
        }
        else {
            holder.play_or_stop_ib.setImageDrawable(this.mActivity.getResources().getDrawable(R.drawable.btn_event_play, null));
            holder.itemView.setBackgroundColor(0x00000000);
        }
    }

    @Override
    public int getItemCount() {
        return this.mLogInfoHashMap.values().size();
    }

    static class EventPlaybackViewHolder extends RecyclerView.ViewHolder {
        ImageButton play_or_stop_ib;
        TextView log_type_tv;
        TextView channel_tv;
        TextView trigger_time_tv;

        public EventPlaybackViewHolder(@NonNull View itemView) {
            super(itemView);
            this.play_or_stop_ib = itemView.findViewById(R.id.play_or_stop_ib);
            this.log_type_tv = itemView.findViewById(R.id.log_type_tv);
            this.channel_tv = itemView.findViewById(R.id.channel_tv);
            this.trigger_time_tv = itemView.findViewById(R.id.trigger_time_tv);
        }
    }

}
