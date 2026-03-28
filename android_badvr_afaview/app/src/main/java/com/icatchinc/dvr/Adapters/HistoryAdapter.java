package com.icatchinc.dvr.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;

public class HistoryAdapter extends RecyclerView.Adapter {
    private Activity mActivity;
    private View.OnClickListener onClickListener;

    private final int LAYOUT_ONE = 0;
    private final int LAYOUT_TWO = 1;

    public HistoryAdapter(Activity mActivity, View.OnClickListener onClickListener) {
        this.mActivity = mActivity;
        this.onClickListener = onClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        switch (position) {
            case 0:
                return LAYOUT_ONE;
            default:
                return LAYOUT_TWO;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        switch (viewType) {
            case LAYOUT_ONE:
                View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_section_history, parent, false);
                HistorySectionViewHolder viewHolder = new HistorySectionViewHolder(view);
                return viewHolder;
            default:
                View view2 = LayoutInflater.from(this.mActivity).inflate(R.layout.item_history, parent, false);
                HistoryViewHolder viewHolder2 = new HistoryViewHolder(view2);
                return viewHolder2;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        switch (holder.getItemViewType()) {
            case LAYOUT_ONE:
                break;
            case LAYOUT_TWO:
                break;
        }
    }

    @Override
    public int getItemCount() {
        return 0;
    }

    class HistorySectionViewHolder extends RecyclerView.ViewHolder {
        View itemView;

        public HistorySectionViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
        }
    }

    class HistoryViewHolder extends RecyclerView.ViewHolder {
        View itemView;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
        }
    }
}
