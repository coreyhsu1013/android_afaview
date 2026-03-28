package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;

import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.DVRApplication;

public class SystemInfoAdapter extends RecyclerView.Adapter<SystemInfoAdapter.SystemInfoViewHolder> {
    Activity mActivity;
    private View.OnClickListener onClickListener;
    private CompoundButton.OnCheckedChangeListener onCheckedChangeListener;
    public boolean isEnabledPushNotification;
    public boolean isEnabledHardwareAcceleration;

    public SystemInfoAdapter(Activity mActivity, View.OnClickListener onClickListener, CompoundButton.OnCheckedChangeListener onCheckedChangeListener, boolean isEnabledPushNotification, boolean isEnabledHardwareAcceleration) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.onCheckedChangeListener = onCheckedChangeListener;
        this.isEnabledPushNotification = isEnabledPushNotification;
        this.isEnabledHardwareAcceleration = isEnabledHardwareAcceleration;
    }

    @NonNull
    @Override
    public SystemInfoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_system_info, parent, false);
        SystemInfoViewHolder viewHolder = new SystemInfoViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull SystemInfoViewHolder holder, int position) {
        holder.item_system_info_rl.setTag(position);
        holder.item_system_info_rl.setOnClickListener(this.onClickListener);
        holder.system_switch.setTag(position);
        holder.system_switch.setOnCheckedChangeListener(this.onCheckedChangeListener);

        int drawableId = -1;
        String title = "";

        DVRApplication app = (DVRApplication) this.mActivity.getApplication();
        if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && app.m_bConnected) {
            switch (position) {
                case 0:
                    drawableId = R.drawable.ic_setting_notification;
                    title = this.mActivity.getString(R.string.Notification_Title);
                    holder.arrow_tv.setVisibility(View.INVISIBLE);
                    holder.system_switch.setVisibility(View.VISIBLE);
                    holder.system_switch.setChecked(this.isEnabledPushNotification);
                    break;
                case 1:
                    drawableId = R.drawable.ic_setting_system;
                    title = this.mActivity.getString(R.string.System_Title);
                    holder.arrow_tv.setVisibility(View.VISIBLE);
                    holder.system_switch.setVisibility(View.INVISIBLE);
                    //                        Register_Title
                    break;
                case 2:
                    drawableId = R.drawable.ic_setting_hardware;
                    title = this.mActivity.getString(R.string.Hardware_Acceleration_Title);
                    holder.arrow_tv.setVisibility(View.INVISIBLE);
                    holder.system_switch.setVisibility(View.VISIBLE);
                    holder.system_switch.setChecked(this.isEnabledHardwareAcceleration);
                    break;
                default:
                    return;
            }
        }
        else if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && !app.m_bConnected) {
            switch (position) {
                case 0:
                    drawableId = R.drawable.ic_setting_hardware;
                    title = this.mActivity.getString(R.string.Hardware_Acceleration_Title);
                    holder.arrow_tv.setVisibility(View.INVISIBLE);
                    holder.system_switch.setVisibility(View.VISIBLE);
                    holder.system_switch.setChecked(this.isEnabledHardwareAcceleration);
                    break;
            }
        }
        else if (AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && app.m_bConnected) {
            switch (position) {
                case 0:
                    drawableId = R.drawable.ic_setting_notification;
                    title = this.mActivity.getString(R.string.Notification_Title);
                    holder.arrow_tv.setVisibility(View.INVISIBLE);
                    holder.system_switch.setVisibility(View.VISIBLE);
                    holder.system_switch.setChecked(this.isEnabledPushNotification);
                    break;
                case 1:
                    drawableId = R.drawable.ic_setting_system;
                    title = this.mActivity.getString(R.string.System_Title);
                    holder.arrow_tv.setVisibility(View.VISIBLE);
                    holder.system_switch.setVisibility(View.INVISIBLE);
                    //                        Register_Title
                    break;
                default:
                    return;
            }
        }

        if (drawableId > 0) {
            holder.system_iv.setImageDrawable(this.mActivity.getResources().getDrawable(drawableId, null));
        }
        else {
            holder.system_iv.setImageDrawable(null);
        }
        holder.system_tv.setText(title);
    }

    @Override
    public int getItemCount() {
        DVRApplication app = (DVRApplication) this.mActivity.getApplication();
        if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && app.m_bConnected) {
            return 3;
        }
        else if (!AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && !app.m_bConnected) {
            return 1;
        }
        else if (AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && app.m_bConnected) {
            return 2;
        }
        else if (AppUtility.getBooleanForNeedingFilterHardwareDecoding(this.mActivity) && !app.m_bConnected) {
            return 0;
        }
        else {
            return 0;
        }
    }

    static class SystemInfoViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout item_system_info_rl;
        ImageView system_iv;
        TextView system_tv;
        TextView arrow_tv;
        SwitchCompat system_switch;

        public SystemInfoViewHolder(@NonNull View itemView) {
            super(itemView);
            this.item_system_info_rl = itemView.findViewById(R.id.item_system_info_rl);
            this.system_iv = itemView.findViewById(R.id.system_iv);
            this.system_tv = itemView.findViewById(R.id.system_tv);
            this.arrow_tv = itemView.findViewById(R.id.arrow_tv);
            this.system_switch = itemView.findViewById(R.id.system_switch);
        }
    }
}
