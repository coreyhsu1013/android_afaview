package com.icatchinc.dvr.Adapters;

import java.util.Locale;

import android.os.Handler;
import android.os.HandlerThread;
import android.util.Size;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.R;
import com.icatchinc.dvr.Utilities;

import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class Timeline2Adapter extends RootTimelineAdapter {
    float mSpacing;

    public Timeline2Adapter(RemoteDVRActivity mActivity) {
        this.mActivity = mActivity;
        HandlerThread handlerThread = new HandlerThread("backgroundThread");
        if (!handlerThread.isAlive())
            handlerThread.start();
        this.mHandlerInBackground = new Handler(handlerThread.getLooper());
    }

    @NonNull
    @Override
    public RootTimelineAdapter.TimelineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mActivity).inflate(R.layout.item_timeline2, parent, false);

        Size sizeText = Utilities.getSizeOfText(this.mActivity, "88", 8, TypedValue.COMPLEX_UNIT_SP);
//        int widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
//        int heightMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
//        view.measure(widthMeasureSpec, heightMeasureSpec);
//        int parentWidth = view.getMeasuredWidth();
//        int parentHeight = view.getMeasuredHeight();

        int parentWidth = Utilities.getSizeOfScreen(this.mActivity).getWidth() - (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 44, this.mActivity.getResources().getDisplayMetrics());
        int widthOfScale = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_PX, 1, this.mActivity.getResources().getDisplayMetrics());
        int offsetWidth = 2;
        this.mSpacing = (parent.getWidth() - (sizeText.getWidth() + offsetWidth) * 25) / (float)24.0;

        Timeline2ViewHolder viewHolder = new Timeline2ViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RootTimelineAdapter.TimelineViewHolder holder, int position) {
        String textOfTime;
        if (position != 24) {
            textOfTime = String.format(Locale.US, "%02d", position);
        }
        else {
            textOfTime = "00";
        }

        ((Timeline2ViewHolder) holder).time_scale_tv.setText(textOfTime);
        Size sizeText = Utilities.getSizeOfText(this.mActivity, textOfTime, 8, TypedValue.COMPLEX_UNIT_SP);
        Size fixedSizeText = Utilities.getSizeOfText(this.mActivity, "88", 8, TypedValue.COMPLEX_UNIT_SP);

        if (position == 0) {
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
            params.leftMargin = 0;
            params.rightMargin = (int)this.mSpacing;
            holder.itemView.setLayoutParams(params);
        }
        else if (position == getItemCount() - 1) {
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
            params.leftMargin = 0;
            params.rightMargin = 0;
            holder.itemView.setLayoutParams(params);
        }
        else {
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
            params.leftMargin = 0;
            params.rightMargin = (int)this.mSpacing;
            holder.itemView.setLayoutParams(params);
        }

//        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) ((Timeline2ViewHolder) holder).time_scale_tv.getLayoutParams();

//        params.leftMargin = -(sizeText.getWidth() / 2);
//        ((Timeline2ViewHolder) holder).time_scale_tv.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return 25;
    }

    class Timeline2ViewHolder extends RootTimelineAdapter.TimelineViewHolder {
        TextView time_scale_tv;

        public Timeline2ViewHolder(@NonNull View itemView) {
            super(itemView);
            this.time_scale_tv = itemView.findViewById(R.id.time_scale_tv);
        }
    }
}