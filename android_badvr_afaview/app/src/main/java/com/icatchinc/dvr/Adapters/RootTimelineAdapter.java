package com.icatchinc.dvr.Adapters;

import java.util.Locale;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.BuildConfig;

import java.util.Calendar;

import remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList;
import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeSpan;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

abstract public class RootTimelineAdapter extends RecyclerView.Adapter<RootTimelineAdapter.TimelineViewHolder> {
    public final String DESCRIPTION_OF_RECORDS = "DescriptionOfRecords";

    public RemoteDVRActivity mActivity;

    public int mCurrentYear;
    public int mCurrentMonth;
    public int mCurrentDay;
    public int mHeightOfRecyclerView;
    public float mOneDistanceOfSecond;
    public PeerRecordList mRecordList = null;
    public Handler mHandlerInBackground;
    public TimeSpan[] mCurrentSpan;

    @NonNull
    @Override
    abstract public RootTimelineAdapter.TimelineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType);

    @Override
    abstract public void onBindViewHolder(@NonNull RootTimelineAdapter.TimelineViewHolder holder, int position);

    @Override
    abstract public int getItemCount();

    public void setSpanData(float oneDistanceOfSecond, int height, int currentYear, int currentMonth, int currentDay, boolean isNeedToStartPlayback) {
        this.mHandlerInBackground.post(new Runnable() {
            @Override
            public void run() {
                if (RootTimelineAdapter.this.mRecordList == null) {
                    RootTimelineAdapter.this.mRecordList = new PeerRecordList();
                    DVRApplication app = (DVRApplication) RootTimelineAdapter.this.mActivity.getApplication();
                    if (app.getPeer() != null) {
                        app.getPeer().createRecordList(RootTimelineAdapter.this.mRecordList);
                    }
                    else {
                        return;
                    }
                }

                ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mOneDistanceOfSecond = oneDistanceOfSecond;
                ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mCurrentYear = currentYear;
                ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mCurrentMonth = currentMonth;
                ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mCurrentDay = currentDay;
                ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mHeightOfRecyclerView = height;
                ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mCurrentSpan = RootTimelineAdapter.this.mRecordList.getRecordedMinutesOfDay(currentYear, currentMonth, currentDay);
                android.util.Log.i("RootTimelineAdapter", "setSpanData " + currentYear + "/" + currentMonth + "/" + currentDay
                        + " spans=" + (((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mCurrentSpan == null ? -1 : ((MainActivity)mActivity).mPlaybackControlHandler.mTimelineAdapter.mCurrentSpan.length));

                if (isNeedToStartPlayback) {
                    Calendar cal = Calendar.getInstance();
                    cal.set(Calendar.YEAR, mActivity.mCurrentYear);
                    cal.set(Calendar.MONTH, mActivity.mCurrentMonth - 1);
                    cal.set(Calendar.DAY_OF_MONTH, mActivity.mCurrentDay);
                    cal.set(Calendar.HOUR_OF_DAY, mActivity.mCurrentHour);
                    cal.set(Calendar.MINUTE, mActivity.mCurrentMinute);
                    cal.set(Calendar.SECOND, mActivity.mCurrentSecond);
                    mActivity.goToTheDateForPlaying(cal);
                }
                else {
                    ((MainActivity)mActivity).isNeedToFilterClicking = false;
                }

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        switch (BuildConfig.FLAVOR) {
                            case "badvr":
                                RootTimelineAdapter.this.notifyDataSetChanged();
                                break;
                            case "afa":
                                if (mActivity instanceof MainActivity) {
                                    if (!isNeedToStartPlayback) {
                                        if (((MainActivity)mActivity).progressBar != null) {
                                            ((MainActivity)mActivity).progressBar.setVisibility(View.INVISIBLE);
                                        }
                                    }

                                    ((MainActivity)mActivity).mPlaybackControlHandler.showCurrentSpanDataView();
                                }
                                break;
                        }

                    }
                });
            }
        });
    }

    public void showRecordViews(int position, RootTimelineAdapter.TimelineViewHolder holder) {
        if (this.mCurrentSpan == null) {
            return;
        }
        for (int i = 1; i < 61; i++) {
            int resourceId =  this.mActivity.getResources().getIdentifier(String.format(Locale.US, "record%d", i), "id", this.mActivity.getPackageName());
            View view = holder.itemView.findViewById(resourceId);
            view.setVisibility(View.INVISIBLE);
        }

        int count = 0;
        for (TimeSpan timeSpan : this.mCurrentSpan) {
            if (timeSpan.getHours() == position) {
                int resourceId =  this.mActivity.getResources().getIdentifier(String.format(Locale.US, "record%d", timeSpan.getMinutes() + 1), "id", this.mActivity.getPackageName());
                View view = holder.itemView.findViewById(resourceId);
                view.setVisibility(View.VISIBLE);
            }

            count += 1;
        }
    }

    abstract class TimelineViewHolder extends RecyclerView.ViewHolder {
        public TimelineViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
