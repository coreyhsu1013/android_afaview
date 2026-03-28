package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;

import remotedvr.swiftconnection.dvr.DVRApplication;

public class SystemDetailInfoAdapter extends RecyclerView.Adapter<SystemDetailInfoAdapter.SystemDetailInfoViewHolder> {
    Activity mActivity;

    public SystemDetailInfoAdapter(Activity mActivity) {
        this.mActivity = mActivity;
    }

    @NonNull
    @Override
    public SystemDetailInfoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_system_detail_info, parent, false);
        SystemDetailInfoViewHolder viewHolder = new SystemDetailInfoViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull SystemDetailInfoViewHolder holder, int position) {
        DVRApplication app = (DVRApplication) this.mActivity.getApplication();
        if (app.m_bConnected) {
            switch (position) {
                case 0:
                    holder.title_tv.setText(this.mActivity.getString(R.string.ID_LABEL_VERSION));
                    holder.info_tv.setText(app.getPeer().getVersion());
                    break;
                case 1:
                    holder.title_tv.setText(this.mActivity.getString(R.string.ID_LABEL_UUID));
                    holder.info_tv.setText(app.getPeer().getDeviceUUID());
                    break;
                case 2:
                    holder.title_tv.setText(this.mActivity.getString(R.string.ID_LABEL_TOTAL_CH));
                    holder.info_tv.setText(String.valueOf(app.getPeer().getChannels().length));
                    break;
                case 3:
                    holder.title_tv.setText(this.mActivity.getString(R.string.ID_LABEL_TOTAL_RELAY));
                    holder.info_tv.setText(String.valueOf(app.getPeer().getRelays().length));
                    break;
            }
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }

    static class SystemDetailInfoViewHolder extends RecyclerView.ViewHolder {
        TextView title_tv;
        TextView info_tv;

        public SystemDetailInfoViewHolder(@NonNull View itemView) {
            super(itemView);
            this.title_tv = itemView.findViewById(R.id.title_tv);
            this.info_tv = itemView.findViewById(R.id.info_tv);
        }
    }
}
