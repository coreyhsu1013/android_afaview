package com.icatchinc.dvr.Adapters;

import java.util.Locale;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import remotedvr.swiftconnection.Beans.BackupInfo;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class DownloadAdapter extends RecyclerView.Adapter<DownloadAdapter.DownloadViewHolder> {
    Activity mActivity;
    private View.OnClickListener onClickListener;
    private HashMap<Integer, BackupInfo> m_downloading_backups;

    public DownloadAdapter(Activity mActivity, View.OnClickListener onClickListener, HashMap<Integer, BackupInfo> m_downloading_backups) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
        this.m_downloading_backups = m_downloading_backups;
    }

    @NonNull
    @Override
    public DownloadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_download, parent, false);
        DownloadViewHolder viewHolder = new DownloadViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull DownloadViewHolder holder, int position) {
        ArrayList<BackupInfo> backupInfos = new ArrayList<>(this.m_downloading_backups.values());
        Collections.sort(backupInfos);

        BackupInfo theBackupInfo = backupInfos.get(position);
        int downloadingProgress = Math.min(theBackupInfo.mDownloadingProgress, 100);

        holder.downloading_file_name_tv.setText(theBackupInfo.mFileName);
        holder.downloading_file_size_tv.setText(Utilities.getStringFormatStorageSize(theBackupInfo.mFileSize));
        holder.downloading_progress_tv.setText(String.format(Locale.US, "下載中 %d%%", downloadingProgress));
        holder.downloading_pb.setProgress(downloadingProgress);
    }

    @Override
    public int getItemCount() {
        return this.m_downloading_backups.values().size();
    }

    static class DownloadViewHolder extends RecyclerView.ViewHolder {
        ImageView downloading_status_iv;
        TextView downloading_file_name_tv;
        TextView downloading_file_size_tv;
        TextView downloading_progress_tv;
        ProgressBar downloading_pb;
        LinearLayout buttons_ll;
        ImageButton stop_download_ib;
        View first_divider;
        ImageButton delete_download_ib;

        public DownloadViewHolder(@NonNull View itemView) {
            super(itemView);
            this.downloading_status_iv = itemView.findViewById(R.id.downloading_status_iv);
            this.downloading_file_name_tv = itemView.findViewById(R.id.downloading_file_name_tv);
            this.downloading_file_size_tv = itemView.findViewById(R.id.downloading_file_size_tv);
            this.downloading_progress_tv = itemView.findViewById(R.id.downloading_progress_tv);
            this.downloading_pb = itemView.findViewById(R.id.downloading_pb);
            this.buttons_ll = itemView.findViewById(R.id.buttons_ll);
            this.stop_download_ib = itemView.findViewById(R.id.stop_download_ib);
            this.first_divider = itemView.findViewById(R.id.first_divider);
            this.delete_download_ib = itemView.findViewById(R.id.delete_download_ib);
        }
    }
}
