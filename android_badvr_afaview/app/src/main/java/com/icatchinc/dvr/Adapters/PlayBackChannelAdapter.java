package com.icatchinc.dvr.Adapters;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.R;

import java.util.HashMap;

public class PlayBackChannelAdapter extends RecyclerView.Adapter<PlayBackChannelAdapter.ChannelViewHolder> {
    MainActivity mActivity;
    private View.OnClickListener onClickListener;
    private int m_totalChannels = 0;
    private HashMap<Integer, Boolean> m_selected_channels;
    private int mTotalHeight = 0;

    public PlayBackChannelAdapter(MainActivity mActivity, View.OnClickListener onClickListener, int m_totalChannels, HashMap<Integer, Boolean> m_selected_channels) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.m_totalChannels = m_totalChannels;
        this.m_selected_channels = m_selected_channels;
    }

    public void setTotalChannels(int totalChannels) {
        this.m_totalChannels = totalChannels;
        this.notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChannelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_channel, parent, false);
        ChannelViewHolder viewHolder = new ChannelViewHolder(view);
        this.mTotalHeight = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 30, this.mActivity.getResources().getDisplayMetrics());
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ChannelViewHolder holder, int position) {
        if (position == 0) {
            holder.play_function_channel_tv.setText("ALL");
        }
        else {
            holder.play_function_channel_tv.setText(String.valueOf(position));
        }

        if ((this.m_selected_channels.get(0) != null
                && this.m_selected_channels.get(0))
            || (this.m_selected_channels.get(position) != null && this.m_selected_channels.get(position))) {
            holder.play_function_channel_tv.setBackground(this.mActivity.getDrawable(R.drawable.shape_selected_channel));
        }
        else {
            holder.play_function_channel_tv.setBackground(this.mActivity.getDrawable(R.drawable.shape_not_selected_channel));
        }

        holder.play_function_channel_tv.setTag(position);
        holder.play_function_channel_tv.setOnClickListener(this.onClickListener);

        RecyclerView.LayoutParams layoutParams = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
        layoutParams.width = this.mTotalHeight;
        layoutParams.height = this.mTotalHeight;
    }

    @Override
    public int getItemCount() {
        return this.m_totalChannels + 1;
    }

    static class ChannelViewHolder extends RecyclerView.ViewHolder {
        TextView play_function_channel_tv;

        public ChannelViewHolder(@NonNull View itemView) {
            super(itemView);
            this.play_function_channel_tv = itemView.findViewById(R.id.play_function_channel_tv);
        }
    }
}
