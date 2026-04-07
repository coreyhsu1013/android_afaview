package com.icatchinc.dvr.Adapters;

import java.util.Locale;

import android.graphics.Color;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Size;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;
import com.icatchinc.timelineview.TimelineView;

import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class TimelineAdapter extends RootTimelineAdapter {
    public TimelineAdapter(RemoteDVRActivity mActivity) {
        this.mActivity = mActivity;
        HandlerThread handlerThread = new HandlerThread("backgroundThread");
        if (!handlerThread.isAlive())
            handlerThread.start();
        this.mHandlerInBackground = new Handler(handlerThread.getLooper());
    }

    @NonNull
    @Override
    public RootTimelineAdapter.TimelineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_timeline, parent, false);

        RelativeLayout relativeLayout = (RelativeLayout)view;
        float height = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 35, this.mActivity.getResources().getDisplayMetrics());
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int)height);
        int timelineViewId = this.mActivity.getResources().getIdentifier("timelineView", "id", this.mActivity.getPackageName());
        layoutParams.addRule(RelativeLayout.ALIGN_LEFT, timelineViewId);
        layoutParams.addRule(RelativeLayout.ALIGN_RIGHT, timelineViewId);
        LinearLayout linearLayout = new LinearLayout(this.mActivity);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);

        for (int i = 1; i < 61; i++) {
            View view1 = new View(this.mActivity);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT);
            layoutParams2.weight = 1;
            view1.setLayoutParams(layoutParams2);
            view1.setBackgroundColor(Color.BLUE);
            int resourceId = this.mActivity.getResources().getIdentifier(String.format(Locale.US, "record%d", i), "id", this.mActivity.getPackageName());
            view1.setId(resourceId);
            view1.setVisibility(View.INVISIBLE);
            linearLayout.addView(view1);
        }
        relativeLayout.addView(linearLayout);
        TimelineViewHolder viewHolder = new TimelineViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RootTimelineAdapter.TimelineViewHolder holder, int position) {
        if (position == 0) {
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
            params.leftMargin = Utilities.getSizeOfScreen(this.mActivity).getWidth() / 2;
            params.rightMargin = 0;
            holder.itemView.setLayoutParams(params);
        }
        else if (position == getItemCount() - 1) {
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
            params.leftMargin = 0;
            params.rightMargin = Utilities.getSizeOfScreen(this.mActivity).getWidth() / 2;
            holder.itemView.setLayoutParams(params);
        }
        else {
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
            params.leftMargin = 0;
            params.rightMargin = 0;
            holder.itemView.setLayoutParams(params);
        }

        String textOfTime = String.format(Locale.US, "%02d:00", position);
        ((TimelineViewHolder) holder).time_of_day_tv.setText(textOfTime);
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) ((TimelineViewHolder) holder).time_of_day_tv.getLayoutParams();
        Size sizeText = Utilities.getSizeOfText(this.mActivity, textOfTime, 12, TypedValue.COMPLEX_UNIT_SP);
        params.leftMargin = -(sizeText.getWidth() / 2);
        ((TimelineViewHolder) holder).time_of_day_tv.setLayoutParams(params);

        TimelineAdapter.this.showRecordViews(position, holder);
    }

    @Override
    public int getItemCount() {
        return 24;
    }


    class TimelineViewHolder extends RootTimelineAdapter.TimelineViewHolder {
        TimelineView timelineView;
        TextView time_of_day_tv;

        public TimelineViewHolder(@NonNull View itemView) {
            super(itemView);
            this.timelineView = itemView.findViewById(R.id.timelineView);
            this.time_of_day_tv = itemView.findViewById(R.id.time_of_day_tv);
        }
    }
}
