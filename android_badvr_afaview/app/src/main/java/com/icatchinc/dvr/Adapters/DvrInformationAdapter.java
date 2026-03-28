package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;

import java.util.ArrayList;

public class DvrInformationAdapter extends RecyclerView.Adapter<DvrInformationAdapter.DvrInformationViewHolder> {
    private Activity mActivity;
    private ArrayList<String> mDvrInformationTitles;
    private ArrayList<String> mDvrInformationData;

    public DvrInformationAdapter(Activity mActivity, ArrayList<String> mDvrInformationTitles, ArrayList<String> mDvrInformationData) {
        this.mActivity = mActivity;
        this.mDvrInformationTitles = mDvrInformationTitles;
        this.mDvrInformationData = mDvrInformationData;
    }

    @NonNull
    @Override
    public DvrInformationAdapter.DvrInformationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_dvr_information, parent, false);
        DvrInformationAdapter.DvrInformationViewHolder viewHolder = new DvrInformationAdapter.DvrInformationViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull DvrInformationAdapter.DvrInformationViewHolder holder, int position) {
        String title = this.mDvrInformationTitles.get(position);
        holder.dvr_title_tv.setText(title);
        String dvrInformation = this.mDvrInformationData.get(position);
        holder.dvr_information_tv.setText(dvrInformation);
    }

    @Override
    public int getItemCount() {
        return this.mDvrInformationTitles.size();
    }

    class DvrInformationViewHolder extends RecyclerView.ViewHolder {
        TextView dvr_title_tv;
        TextView dvr_information_tv;

        public DvrInformationViewHolder(@NonNull View itemView) {
            super(itemView);
            this.dvr_title_tv = itemView.findViewById(R.id.dvr_title_tv);
            this.dvr_information_tv = itemView.findViewById(R.id.dvr_information_tv);
        }
    }
}
