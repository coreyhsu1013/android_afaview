package com.icatchinc.dvr.Handlers;

import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.flexbox.AlignItems;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.icatchinc.dvr.Activities.MainActivity;
import com.icatchinc.dvr.Adapters.RootTimelineAdapter;
import com.icatchinc.dvr.Adapters.Timeline2Adapter;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.widget.TimelineRecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeSpan;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;

public class PlaybackControlHandler extends BaseHandler implements View.OnClickListener, View.OnTouchListener, PlayFunctionHandler.PlayFunctionHandlerInterFace {
    protected static final String TAG = "PlaybackControlHandler";

    private float _xDelta;
    private float _yDelta;
    public int mHalfWidthOfOneOfTimelineScale = 0;
    public int mXOfStartingTime = 0;
    public int mStartingLeftMarginForLeftRange = 0;
    public float mOneDistanceOfSecond;
    public int mHeightOfTopMainRL = 0;
    public float mLeftOffset = 0;

    public View view_playback;
    public TimelineRecyclerView timeline_rv;
    public View pointer;
    public View bottom_line;
    public RelativeLayout playback_time_rl;
    public View channel_view;
    public LinearLayout selected_ll;
    public View selected_range_view;
    public RelativeLayout selected_left_range_rl;
    public RelativeLayout selected_right_range_rl;
    public RelativeLayout start_option_rl;
    public RelativeLayout end_option_rl;
    public TextView start_title_tv;
    public TextView start_date_tv;
    public TextView start_time_tv;
    public TextView end_title_tv;
    public TextView end_date_tv;
    public TextView end_time_tv;
    public View playfunction_view;

    public RootTimelineAdapter mTimelineAdapter;

    public ChannelsHandler mChannelsHandler;
    public PlayFunctionHandler mPlayFunctionHandler;

    public Handler mUI_Handler;

    public PlaybackControlHandler(MainActivity mActivity) {
        this.mActivity = mActivity;
        this.mUI_Handler = new Handler(Looper.getMainLooper());
        this.view_playback = this.mActivity.findViewById(R.id.view_playback);
        this.mRootView = this.view_playback;
        PlaybackControlHandler.this.pointer = this.view_playback.findViewById(R.id.pointer2);
        PlaybackControlHandler.this.pointer.setOnTouchListener(PlaybackControlHandler.this);
        this.bottom_line = this.view_playback.findViewById(R.id.bottom_line);
        this.playback_time_rl = this.view_playback.findViewById(R.id.playback_time_rl);
        this.channel_view = this.view_playback.findViewById(R.id.channel_view);
        this.selected_ll = this.view_playback.findViewById(R.id.selected_ll);
        this.selected_range_view = this.view_playback.findViewById(R.id.selected_range_view);
        this.selected_left_range_rl = this.view_playback.findViewById(R.id.selected_left_range_rl);
        this.selected_left_range_rl.setOnTouchListener(PlaybackControlHandler.this);
        this.selected_right_range_rl = this.view_playback.findViewById(R.id.selected_right_range_rl);
        this.selected_right_range_rl.setOnTouchListener(PlaybackControlHandler.this);
        this.start_option_rl = this.view_playback.findViewById(R.id.start_option_rl);
        this.start_option_rl.setOnClickListener(this);
        this.end_option_rl = this.view_playback.findViewById(R.id.end_option_rl);
        this.end_option_rl.setOnClickListener(this);
        this.start_title_tv = this.view_playback.findViewById(R.id.start_title_tv);
        this.start_date_tv = this.view_playback.findViewById(R.id.start_date_tv);
        this.start_time_tv = this.view_playback.findViewById(R.id.start_time_tv);
        this.end_title_tv = this.view_playback.findViewById(R.id.end_title_tv);
        this.end_date_tv = this.view_playback.findViewById(R.id.end_date_tv);
        this.end_time_tv = this.view_playback.findViewById(R.id.end_time_tv);
        this.playfunction_view = this.view_playback.findViewById(R.id.playfunction_view);

        this.adjustViews();

        if (RemoteDVRActivity.isPlayingMode || RemoteDVRActivity.isEventPlayingPlayingMode) {
            this.mActivity.setSpanData(this.mOneDistanceOfSecond, 0, this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, false);
        }
    }
    
    public void adjustViews() {
        float widthOfPointer = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 30, PlaybackControlHandler.this.mActivity.getResources().getDisplayMetrics());
        this.timeline_rv = this.mActivity.findViewById(R.id.timeline2_rv);
        FlexboxLayoutManager manager = new FlexboxLayoutManager();
        manager.setAlignItems(AlignItems.CENTER);
        manager.setJustifyContent(JustifyContent.CENTER);
        this.timeline_rv.setLayoutManager(manager);

        this.mTimelineAdapter = new Timeline2Adapter(PlaybackControlHandler.this.mActivity);
        this.timeline_rv.setAdapter(this.mTimelineAdapter);

        ViewTreeObserver viewTreeObserver = this.timeline_rv.getViewTreeObserver();
        if (viewTreeObserver.isAlive()) {
            viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    timeline_rv.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                    mHeightOfTopMainRL = mActivity.top_main_rl.getHeight();

                    ViewGroup.LayoutParams params2 = mActivity.mEventPlaybackControlHandler.selected_date_rl.getLayoutParams();
                    params2.height = mActivity.mEventPlaybackControlHandler.event_playback_channel_view.getHeight();


                    View firstView = timeline_rv.getChildAt(0);
                    View lastView = timeline_rv.getChildAt(timeline_rv.getChildCount() - 1);
                    if (firstView == null || lastView == null)
                    {
                        timeline_rv.getViewTreeObserver().addOnGlobalLayoutListener(this);
                        return;
                    }
                    mLeftOffset = firstView.getX() + (float) (firstView.getWidth() / 2);

                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) pointer.getLayoutParams();
                    mHalfWidthOfOneOfTimelineScale = firstView.getWidth() / 2;
                    layoutParams.leftMargin = -((int) (widthOfPointer / 2.0)) + (int) mLeftOffset;
                    pointer.setLayoutParams(layoutParams);
                    mXOfStartingTime = layoutParams.leftMargin;


                    RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) bottom_line.getLayoutParams();
                    layoutParams2.leftMargin = (int) mLeftOffset;
                    layoutParams2.rightMargin = timeline_rv.getWidth() - (int) (lastView.getX() + lastView.getWidth() / 2);

                    bottom_line.setLayoutParams(layoutParams2);
                    //判斷是否等於0，是某部分手機會調用多次該方法，同時 bottom_line.getWidth() 值也會改變
                    if (mOneDistanceOfSecond == 0) {
                        mOneDistanceOfSecond = (bottom_line.getWidth() - layoutParams2.leftMargin - layoutParams2.rightMargin) / (float) (86400);
                    }

                    mStartingLeftMarginForLeftRange = -((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 27, PlaybackControlHandler.this.mActivity.getResources().getDisplayMetrics()));

                    /*For Show Play Time Start*/
                    float height = ((RelativeLayout) firstView).getChildAt(1).getHeight() / (float) 2.0;
                    RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    int bottom_lineId = PlaybackControlHandler.this.mActivity.getResources().getIdentifier("bottom_line", "id", PlaybackControlHandler.this.mActivity.getPackageName());
                    layoutParams3.addRule(RelativeLayout.ALIGN_LEFT, bottom_lineId);
                    layoutParams3.addRule(RelativeLayout.ALIGN_RIGHT, bottom_lineId);
                    int timelineViewId = PlaybackControlHandler.this.mActivity.getResources().getIdentifier("timeline2_rv", "id", PlaybackControlHandler.this.mActivity.getPackageName());
                    layoutParams3.addRule(RelativeLayout.ALIGN_BOTTOM, timelineViewId);
                    int scaleId = ((RelativeLayout) firstView).getChildAt(1).getId();
                    layoutParams3.addRule(RelativeLayout.ALIGN_TOP, scaleId);
                    LinearLayout linearLayout = new LinearLayout(PlaybackControlHandler.this.mActivity);
                    linearLayout.setLayoutParams(layoutParams3);
                    linearLayout.setTag(5000);
                    linearLayout.setOrientation(LinearLayout.VERTICAL);

                    LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0);
                    layoutParams4.weight = 1;
                    View view1 = new View(PlaybackControlHandler.this.mActivity);
                    view1.setLayoutParams(layoutParams4);
                    view1.setBackground(null);
                    linearLayout.addView(view1);
                    View view2 = new View(PlaybackControlHandler.this.mActivity);
                    view2.setLayoutParams(layoutParams4);
                    view2.setBackground(null);
                    linearLayout.addView(view2);
                    View view3 = new View(PlaybackControlHandler.this.mActivity);
                    view3.setLayoutParams(layoutParams4);
                    view3.setBackground(null);
                    linearLayout.addView(view3);
//                    View view4 = new View(PlaybackControlHandler.this.mActivity);
//                    view4.setLayoutParams(layoutParams4);
//                    view4.setBackground(null);
//                    linearLayout.addView(view4);
                    LinearLayout linearLayout2 = new LinearLayout(PlaybackControlHandler.this.mActivity);
                    linearLayout2.setLayoutParams(layoutParams4);
                    linearLayout.addView(linearLayout2);

                    for (int i = 0; i < 24; i++) {
                        LinearLayout linearLayout3 = new LinearLayout(PlaybackControlHandler.this.mActivity);
                        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT);
                        layoutParams5.weight = 1;
                        linearLayout3.setLayoutParams(layoutParams5);
                        linearLayout3.setOrientation(LinearLayout.HORIZONTAL);

                        for (int a = 1; a < 61; a++) {
                            View view5 = new View(PlaybackControlHandler.this.mActivity);
                            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT);
                            layoutParams6.weight = 1;
                            view5.setLayoutParams(layoutParams6);
                            view5.setBackgroundColor(PlaybackControlHandler.this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
                            view5.setTag(i * 60 + a);
                            view5.setVisibility(View.INVISIBLE);
                            linearLayout3.addView(view5);
                        }
                        linearLayout2.addView(linearLayout3);
                    }

                    playback_time_rl.addView(linearLayout, 0);
                    /*For Show Play Time End*/

                    if (mActivity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
                        if (mActivity.m_vertical_playfunction_height < 0) {
                            ViewTreeObserver viewTreeObserver = playfunction_view.getViewTreeObserver();
                            if (viewTreeObserver.isAlive()) {
                                viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                                    @Override
                                    public void onGlobalLayout() {
                                        playfunction_view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                        mActivity.m_vertical_playfunction_height = playfunction_view.getHeight();
                                        mActivity.m_vertical_playback_height = view_playback.getHeight();

                                        ViewGroup.LayoutParams params = mActivity.mEventPlaybackControlHandler.event_playback_playfunction_view.getLayoutParams();
                                        params.height = playfunction_view.getHeight();
                                        mActivity.mEventPlaybackControlHandler.resizeViews(playfunction_view.getHeight());
                                        resizeViews();
                                    }
                                });
                            }
                        }
                        else {
                            ViewGroup.LayoutParams params = mActivity.mEventPlaybackControlHandler.event_playback_playfunction_view.getLayoutParams();
                            params.height = mActivity.m_vertical_playfunction_height;
                            mActivity.mEventPlaybackControlHandler.resizeViews(mActivity.m_vertical_playfunction_height);
                            resizeViews();
                        }
                    }
                    else {
                        if (mActivity.m_horizontal_playfunction_height < 0) {
                            ViewTreeObserver viewTreeObserver = playfunction_view.getViewTreeObserver();
                            if (viewTreeObserver.isAlive()) {
                                viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                                    @Override
                                    public void onGlobalLayout() {
                                        playfunction_view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                        mActivity.m_horizontal_playfunction_height = playfunction_view.getHeight();
                                        mActivity.m_horizontal_playback_height = view_playback.getHeight();

                                        ViewGroup.LayoutParams params = mActivity.mEventPlaybackControlHandler.event_playback_playfunction_view.getLayoutParams();
                                        params.height = playfunction_view.getHeight();
                                        mActivity.mEventPlaybackControlHandler.resizeViews(playfunction_view.getHeight());
                                        resizeViews();

                                    }
                                });
                            }
                        }
                        else {
                            ViewGroup.LayoutParams params = mActivity.mEventPlaybackControlHandler.event_playback_playfunction_view.getLayoutParams();
                            params.height = mActivity.m_horizontal_playfunction_height;
                            mActivity.mEventPlaybackControlHandler.resizeViews(mActivity.m_horizontal_playfunction_height);
                            resizeViews();
                        }
                    }
                }
            });
        }
    }

    public void resizeViews() {
        int playfunctionHeight;
        int playbackHeight;
        if (this.mActivity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
            playbackHeight = this.mActivity.m_vertical_playback_height;
            playfunctionHeight = this.mActivity.m_vertical_playfunction_height;
        }
        else {
            playbackHeight = this.mActivity.m_horizontal_playback_height;
            playfunctionHeight = this.mActivity.m_horizontal_playfunction_height;
        }

        int verticalSpace = (int) (playbackHeight / (475.0 / 35));
        RelativeLayout.LayoutParams layoutParams1 = (RelativeLayout.LayoutParams) this.timeline_rv.getLayoutParams();
        layoutParams1.topMargin = verticalSpace;
        this.timeline_rv.setLayoutParams(layoutParams1);

        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.bottom_line.getLayoutParams();
        layoutParams2.bottomMargin = verticalSpace;
        this.bottom_line.setLayoutParams(layoutParams2);

        float textSize = (int) (playbackHeight / (475.0 / 8));
        this.start_title_tv.setTextSize(textSize);
        this.start_date_tv.setTextSize(textSize);
        this.start_time_tv.setTextSize(textSize);
        this.end_title_tv.setTextSize(textSize);
        this.end_date_tv.setTextSize(textSize);
        this.end_time_tv.setTextSize(textSize);

        this.mPlayFunctionHandler = new PlayFunctionHandler(this, this, playfunctionHeight);
        this.mChannelsHandler = new ChannelsHandler(this);

        DVRApplication app = (DVRApplication)this.mActivity.getApplication();
        if (app.m_bConnected) {
            this.mChannelsHandler.setChannels();
        }
    }

    public void showCurrentSpanDataView() {
        if (this.mTimelineAdapter.mCurrentSpan == null) {
            return;
        }

        for (int i = 1; i < 1441; i++) {
            View view = this.playback_time_rl.findViewWithTag(i);
            if (view == null)
                continue;
            view.setVisibility(View.INVISIBLE);
        }

        for (TimeSpan timeSpan : this.mTimelineAdapter.mCurrentSpan) {
            int idOfRecord = timeSpan.getHours() * 60 + timeSpan.getMinutes() + 1;
            View view = this.playback_time_rl.findViewWithTag(idOfRecord);
            if (view == null)
                continue;
            view.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void clickDownloadingBtn(boolean isOnDownloading) {
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.end_option_rl.getLayoutParams();
        if (isOnDownloading) {
            layoutParams.weight = 1;

            this.start_title_tv.setText(this.mActivity.getString(R.string.Start_Time));
            this.channel_view.setVisibility(View.VISIBLE);
            this.pointer.setVisibility(View.GONE);
            this.selected_range_view.setVisibility(View.VISIBLE);
            this.selected_left_range_rl.setVisibility(View.VISIBLE);
            this.selected_right_range_rl.setVisibility(View.VISIBLE);

            this.mActivity.mEndYear = this.mActivity.mCurrentYear;
            this.mActivity.mEndMonth = this.mActivity.mCurrentMonth;
            this.mActivity.mEndDay = this.mActivity.mCurrentDay;
            this.mActivity.mEndHour = this.mActivity.mCurrentHour;
            this.mActivity.mEndMinute = this.mActivity.mCurrentMinute;
            this.mActivity.mEndSecond = this.mActivity.mCurrentSecond;
            this.adjustStartTimeAndEndTime(true, false);
            ViewTreeObserver viewTreeObserver = this.timeline_rv.getViewTreeObserver();
            if (viewTreeObserver.isAlive()) {
                viewTreeObserver.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        timeline_rv.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                        int scaleLineHeight = ((RelativeLayout)timeline_rv.getChildAt(0)).getChildAt(1).getHeight();
                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) selected_left_range_rl.getLayoutParams();
                        layoutParams.removeRule(RelativeLayout.ALIGN_TOP);
                        layoutParams.height = scaleLineHeight;
                        selected_left_range_rl.setLayoutParams(layoutParams);
                    }
                });
            }
        }
        else {
            layoutParams.weight = 0;

            this.start_title_tv.setText(this.mActivity.getString(R.string.Play_Time));
            this.channel_view.setVisibility(View.INVISIBLE);
            this.pointer.setVisibility(View.VISIBLE);
            this.selected_range_view.setVisibility(View.INVISIBLE);
            this.selected_left_range_rl.setVisibility(View.INVISIBLE);
            this.selected_right_range_rl.setVisibility(View.INVISIBLE);
        }
    }

    @Override
    public void onClick(View view) {
        if (RemoteDVRActivity.isEventPlayingMode || RemoteDVRActivity.isEventPlayingPlayingMode) {
            return;
        }

        switch (view.getId()) {
            case R.id.start_option_rl: {
                this.mActivity.showPlaybackFunction(true, false);
                break;
            }
            case R.id.end_option_rl: {
                this.mActivity.showPlaybackFunction(false, false);
                break;
            }
        }
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        switch (view.getId()) {
            case R.id.pointer2: {
                Log.e(TAG, "Touch pointer2");
                final float X = motionEvent.getRawX();

                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }
                        timeline_rv.isDragging = true;
                        this.mActivity.isDraging = true;
                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams)view.getLayoutParams();
                        _xDelta = X - layoutParams.leftMargin;
                        return true;
                    }

                    case MotionEvent.ACTION_MOVE: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }

                        int maxLeftMargin = bottom_line.getWidth() - view.getWidth() / 2 + (int) mLeftOffset;
                        float finalLeftMargin = X - _xDelta;
                        if (finalLeftMargin < mXOfStartingTime) {
                            finalLeftMargin = mXOfStartingTime;
                        }
                        else if (finalLeftMargin > maxLeftMargin) {
                            finalLeftMargin = maxLeftMargin;
                        }

                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();
                        layoutParams.leftMargin = (int)finalLeftMargin;
                        view.setLayoutParams(layoutParams);

                        float selectedDistance = finalLeftMargin - mXOfStartingTime;

                        float allSeconds = selectedDistance / mOneDistanceOfSecond;
                        int second = (int) allSeconds % 60;
                        int hour = (int) allSeconds / 60;
                        int minute = hour % 60;
                        hour = hour / 60;

                        this.start_time_tv.setText(String.format("%02d:%02d:%02d", hour, minute, second));
                        return true;
                    }

                    case MotionEvent.ACTION_UP: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return false;
                        }
                        this.mActivity.isNeedToFilterClicking = true;
                        int selectedDistance = ((RelativeLayout.LayoutParams) view.getLayoutParams()).leftMargin - mXOfStartingTime;
                        float allSeconds = selectedDistance / mOneDistanceOfSecond;
                        int second = (int) allSeconds % 60;
                        int hour = (int) allSeconds / 60;
                        int minute = hour % 60;
                        hour = hour / 60;

                        boolean isExist = false;
                        for (TimeSpan timeSpan : this.mTimelineAdapter.mCurrentSpan) {
                            if (hour == timeSpan.getHours() && minute == timeSpan.getMinutes()) {
                                isExist = true;
                                break;
                            }
                        }

                        if (!isExist) {
                            this.mActivity.isNeedToFilterClicking = false;
                            this.mActivity.isDraging = false;
                            timeline_rv.isDragging = false;
                            return false;
                        }

                        this.mActivity.mCurrentHour = hour;
                        this.mActivity.mCurrentMinute = minute;
                        this.mActivity.mCurrentSecond = second;

                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.YEAR, this.mActivity.mCurrentYear);
                        cal.set(Calendar.MONTH, this.mActivity.mCurrentMonth - 1);
                        cal.set(Calendar.DAY_OF_MONTH, this.mActivity.mCurrentDay);
                        cal.set(Calendar.HOUR_OF_DAY, hour);
                        cal.set(Calendar.MINUTE, minute);
                        cal.set(Calendar.SECOND, second);

                        Log.e(TAG, String.format("Selected Year = %d, Month = %d, Day = %d, Hour = %d, Minute = %d, Second = %d", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, hour, minute, second));
                        this.mActivity.goToTheDateForPlaying(cal);
                        break;
                    }
                }
                return false;
            }

            case R.id.selected_left_range_rl: {
                final int X = (int) motionEvent.getRawX();
                Log.e(TAG, String.format("Touch RawX = %d", X));
                float redundantSpace = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 27, this.mActivity.getResources().getDisplayMetrics());
                Log.e(TAG, String.format("Touch 27dp = %.2f", redundantSpace));

                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }

                        timeline_rv.isDragging = true;
                        this.mActivity.isDraging = true;
                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams)view.getLayoutParams();
                        _xDelta = X - layoutParams.leftMargin;
                        Log.e(TAG, String.format("Touch Starting RawX = %.2f", _xDelta));
                        return true;
                    }
                    case MotionEvent.ACTION_MOVE: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }

                        RelativeLayout.LayoutParams layoutParams1 = (RelativeLayout.LayoutParams) this.selected_right_range_rl.getLayoutParams();
                        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) view.getLayoutParams();

                        float oneDistanceOfMinute = mOneDistanceOfSecond * 60;

                        float maxLeftMargin = bottom_line.getWidth() - oneDistanceOfMinute * 2 - (layoutParams1.rightMargin + redundantSpace) - redundantSpace;
                        Log.e(TAG, String.format("Touch MaxLeftMargin = %.2f", maxLeftMargin));
                        int finalLeftMargin = X - (int)_xDelta;
                        Log.e(TAG, String.format("Touch Moving RawX = %d", X - (int)_xDelta));
                        if (finalLeftMargin < -redundantSpace) {
                            finalLeftMargin = (int)-redundantSpace;
                        }
                        else if (finalLeftMargin > maxLeftMargin) {
                            finalLeftMargin = (int) maxLeftMargin;
                        }

                        layoutParams2.leftMargin = finalLeftMargin;
                        view.setLayoutParams(layoutParams2);

                        int selectedDistance = ((RelativeLayout.LayoutParams) view.getLayoutParams()).leftMargin - mStartingLeftMarginForLeftRange;

                        this.distanceToDate(selectedDistance, true);
                        return true;
                    }
                    case MotionEvent.ACTION_UP: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return false;
                        }
                        this.mActivity.isNeedToFilterClicking = true;

                        int selectedDistance = ((RelativeLayout.LayoutParams) view.getLayoutParams()).leftMargin - mStartingLeftMarginForLeftRange;
                        float allSeconds = selectedDistance / mOneDistanceOfSecond;
                        int second = (int) allSeconds % 60;
                        int hour = (int) allSeconds / 60;
                        int minute = hour % 60;
                        hour = hour / 60;

                        boolean isExist = false;
                        for (TimeSpan timeSpan : this.mTimelineAdapter.mCurrentSpan) {
                            if (hour == timeSpan.getHours() && minute == timeSpan.getMinutes()) {
                                isExist = true;
                                break;
                            }
                        }

                        if (!isExist) {
                            this.mActivity.isNeedToFilterClicking = false;
                            this.mActivity.isDraging = false;
                            timeline_rv.isDragging = false;
                            return false;
                        }

                        this.mActivity.mCurrentHour = hour;
                        this.mActivity.mCurrentMinute = minute;
                        this.mActivity.mCurrentSecond = second;

                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.YEAR, this.mActivity.mCurrentYear);
                        cal.set(Calendar.MONTH, this.mActivity.mCurrentMonth - 1);
                        cal.set(Calendar.DAY_OF_MONTH, this.mActivity.mCurrentDay);
                        cal.set(Calendar.HOUR_OF_DAY, hour);
                        cal.set(Calendar.MINUTE, minute);
                        cal.set(Calendar.SECOND, second);

                        Log.e(TAG, String.format("Selected Year = %d, Month = %d, Day = %d, Hour = %d, Minute = %d, Second = %d", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, hour, minute, second));
                        this.mActivity.goToTheDateForPlaying(cal);
                        break;
                    }
                }
                return false;

            }
            case R.id.selected_right_range_rl: {
                final int X = -((int) motionEvent.getRawX());
                float redundantSpace = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 27, this.mActivity.getResources().getDisplayMetrics());

                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }

                        this.mActivity.isDraging = true;
                        timeline_rv.isDragging = true;
                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams)view.getLayoutParams();
                        _xDelta = X - layoutParams.rightMargin;
                        Log.e(TAG, String.format("Touch Starting RawX = %.2f", _xDelta));
                        return true;
                    }
                    case MotionEvent.ACTION_MOVE: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }

                        RelativeLayout.LayoutParams layoutParams1 = (RelativeLayout.LayoutParams) this.selected_left_range_rl.getLayoutParams();
                        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) view.getLayoutParams();

                        float oneDistanceOfMinute = mOneDistanceOfSecond * 60;

                        float maxLeftMargin = bottom_line.getWidth() - (layoutParams1.leftMargin + oneDistanceOfMinute * 2 + redundantSpace) + mStartingLeftMarginForLeftRange;
                        Log.e(TAG, String.format("Touch MaxLeftMargin = %.2f", maxLeftMargin));
                        int finalLeftMargin = X - (int)_xDelta;
                        if (finalLeftMargin < -redundantSpace) {
                            finalLeftMargin = (int)-redundantSpace;
                        }
                        else if (finalLeftMargin > maxLeftMargin) {
                            finalLeftMargin = (int) maxLeftMargin;
                        }

                        Log.e(TAG, String.format("Touch finalLeftMargin = %d", finalLeftMargin));
                        layoutParams2.rightMargin = finalLeftMargin;
                        view.setLayoutParams(layoutParams2);

                        int selectedDistance = bottom_line.getWidth() - (((RelativeLayout.LayoutParams) view.getLayoutParams()).rightMargin - mStartingLeftMarginForLeftRange);

                        this.distanceToDate(selectedDistance, false);
                        return true;
                    }
                    case MotionEvent.ACTION_UP: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return false;
                        }
                        this.mActivity.isNeedToFilterClicking = true;
                        this.mActivity.isDraging = false;
                        timeline_rv.isDragging = false;
                        this.mActivity.isNeedToFilterClicking = false;
                        break;
                    }
                }
                return false;
            }
        }

        return false;
    }

    public boolean adjustStartTimeAndEndTime(boolean isFromStartBtn, boolean isFromPlaying) {
        boolean isStartDateChanged = false;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        Calendar theCalendar = Calendar.getInstance();

        Date startDate = null;
        try {
            startDate = dateFormat.parse(String.format("%04d-%02d-%02d %02d:%02d:%02d", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, this.mActivity.mCurrentHour, this.mActivity.mCurrentMinute, this.mActivity.mCurrentSecond));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Date endDate = null;
        try {
            endDate = dateFormat.parse(String.format("%04d-%02d-%02d %02d:%02d:%02d", this.mActivity.mEndYear, this.mActivity.mEndMonth, this.mActivity.mEndDay, this.mActivity.mEndHour, this.mActivity.mEndMinute, this.mActivity.mEndSecond));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (startDate == null || endDate == null) {
            return false;
        }

        int theSelectedYear;
        int theSelectedMonth;
        int theSelectedDay;
        int theSelectedHour;
        int theSelectedMinute;
        int theSelectedSecond;

        if (isFromStartBtn) {
            theSelectedYear = this.mActivity.mCurrentYear;
            theSelectedMonth = this.mActivity.mCurrentMonth;
            theSelectedDay = this.mActivity.mCurrentDay;
            theSelectedHour = this.mActivity.mCurrentHour;
            theSelectedMinute = this.mActivity.mCurrentMinute;
            theSelectedSecond = this.mActivity.mCurrentSecond;
        }
        else {
            theSelectedYear = this.mActivity.mEndYear;
            theSelectedMonth = this.mActivity.mEndMonth;
            theSelectedDay = this.mActivity.mEndDay;
            theSelectedHour = this.mActivity.mEndHour;
            theSelectedMinute = this.mActivity.mEndMinute;
            theSelectedSecond = this.mActivity.mEndSecond;
        }


        if (Math.abs(startDate.getTime() - endDate.getTime()) > 24 * 60 * 60 * 1000) {
            if (isFromStartBtn) {
                this.mActivity.mEndYear = theSelectedYear;
                this.mActivity.mEndMonth = theSelectedMonth;
                this.mActivity.mEndDay = theSelectedDay;
            }
            else {
                isStartDateChanged = true;
                this.mActivity.mCurrentYear = theSelectedYear;
                this.mActivity.mCurrentMonth = theSelectedMonth;
                this.mActivity.mCurrentDay = theSelectedDay;
            }
        }

        if (!isFromPlaying) {
            if (isFromStartBtn) {
                Date maxStartTime;
                Date theEndOfTheDay;
                try {
                    maxStartTime = dateFormat.parse(String.format("%04d-%02d-%02d 23:59:00", theSelectedYear, theSelectedMonth, theSelectedDay));
                    theEndOfTheDay = dateFormat.parse(String.format("%04d-%02d-%02d 23:59:59", theSelectedYear, theSelectedMonth, theSelectedDay));
                    if (startDate.getTime() > maxStartTime.getTime()) {
                        isStartDateChanged = true;
                        theCalendar.setTime(maxStartTime);
                        this.mActivity.mCurrentYear = theCalendar.get(Calendar.YEAR);
                        this.mActivity.mCurrentMonth = theCalendar.get(Calendar.MONTH) + 1;
                        this.mActivity.mCurrentDay = theCalendar.get(Calendar.DAY_OF_MONTH);
                        this.mActivity.mCurrentHour = theCalendar.get(Calendar.HOUR_OF_DAY);
                        this.mActivity.mCurrentMinute = theCalendar.get(Calendar.MINUTE);
                        this.mActivity.mCurrentSecond = theCalendar.get(Calendar.SECOND);

                        theCalendar.setTime(theEndOfTheDay);
                        this.mActivity.mEndYear = theCalendar.get(Calendar.YEAR);
                        this.mActivity.mEndMonth = theCalendar.get(Calendar.MONTH) + 1;
                        this.mActivity.mEndDay = theCalendar.get(Calendar.DAY_OF_MONTH);
                        this.mActivity.mEndHour = theCalendar.get(Calendar.HOUR_OF_DAY);
                        this.mActivity.mEndMinute = theCalendar.get(Calendar.MINUTE);
                        this.mActivity.mEndSecond = theCalendar.get(Calendar.SECOND);
                        return isStartDateChanged;
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            else {
                Date minEndTime;
                Date theStartOfTheDay;
                try {
                    minEndTime = dateFormat.parse(String.format("%04d-%02d-%02d 00:01:00", theSelectedYear, theSelectedMonth, theSelectedDay));
                    theStartOfTheDay = dateFormat.parse(String.format("%04d-%02d-%02d 00:00:00", theSelectedYear, theSelectedMonth, theSelectedDay));
                    if (endDate.getTime() < minEndTime.getTime()) {
                        isStartDateChanged = true;
                        theCalendar.setTime(minEndTime);
                        this.mActivity.mEndYear = theCalendar.get(Calendar.YEAR);
                        this.mActivity.mEndMonth = theCalendar.get(Calendar.MONTH) + 1;
                        this.mActivity.mEndDay = theCalendar.get(Calendar.DAY_OF_MONTH);
                        this.mActivity.mEndHour = theCalendar.get(Calendar.HOUR_OF_DAY);
                        this.mActivity.mEndMinute = theCalendar.get(Calendar.MINUTE);
                        this.mActivity.mEndSecond = theCalendar.get(Calendar.SECOND);

                        theCalendar.setTime(theStartOfTheDay);
                        this.mActivity.mCurrentYear = theCalendar.get(Calendar.YEAR);
                        this.mActivity.mCurrentMonth = theCalendar.get(Calendar.MONTH) + 1;
                        this.mActivity.mCurrentDay = theCalendar.get(Calendar.DAY_OF_MONTH);
                        this.mActivity.mCurrentHour = theCalendar.get(Calendar.HOUR_OF_DAY);
                        this.mActivity.mCurrentMinute = theCalendar.get(Calendar.MINUTE);
                        this.mActivity.mCurrentSecond = theCalendar.get(Calendar.SECOND);
                        return isStartDateChanged;
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }

        if (endDate.getTime() < startDate.getTime()
                || endDate.getTime() - startDate.getTime() < 60 * 1000) {
            if (isFromStartBtn) {
                theCalendar.setTime(startDate);
                theCalendar.add(Calendar.MINUTE, 30);
                Date thePendingEndDate = new Date(theCalendar.getTimeInMillis());

                try {
                    Date theEndOfTheDay = dateFormat.parse(String.format("%04d-%02d-%02d 23:59:59", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay));
                    if (thePendingEndDate.getTime() > theEndOfTheDay.getTime()) {
                        thePendingEndDate = theEndOfTheDay;
                    }

                    theCalendar.setTime(thePendingEndDate);
                    this.mActivity.mEndYear = theCalendar.get(Calendar.YEAR);
                    this.mActivity.mEndMonth = theCalendar.get(Calendar.MONTH) + 1;
                    this.mActivity.mEndDay = theCalendar.get(Calendar.DAY_OF_MONTH);
                    this.mActivity.mEndHour = theCalendar.get(Calendar.HOUR_OF_DAY);
                    this.mActivity.mEndMinute = theCalendar.get(Calendar.MINUTE);
                    this.mActivity.mEndSecond = theCalendar.get(Calendar.SECOND);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            else {
                if (!isFromPlaying) {
                    theCalendar.setTime(endDate);
                    theCalendar.add(Calendar.MINUTE, -30);
                    Date thePendingStartDate = new Date(theCalendar.getTimeInMillis());

                    try {
                        Date theStartOfTheDay = dateFormat.parse(String.format("%04d-%02d-%02d 00:00:00", this.mActivity.mEndYear, this.mActivity.mEndMonth, this.mActivity.mEndDay));
                        if (thePendingStartDate.getTime() < theStartOfTheDay.getTime()) {
                            thePendingStartDate = theStartOfTheDay;
                        }

                        isStartDateChanged = true;
                        theCalendar.setTime(thePendingStartDate);
                        this.mActivity.mCurrentYear = theCalendar.get(Calendar.YEAR);
                        this.mActivity.mCurrentMonth = theCalendar.get(Calendar.MONTH) + 1;
                        this.mActivity.mCurrentDay = theCalendar.get(Calendar.DAY_OF_MONTH);
                        this.mActivity.mCurrentHour = theCalendar.get(Calendar.HOUR_OF_DAY);
                        this.mActivity.mCurrentMinute = theCalendar.get(Calendar.MINUTE);
                        this.mActivity.mCurrentSecond = theCalendar.get(Calendar.SECOND);
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        this.dateToDistance(this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, this.mActivity.mCurrentHour, this.mActivity.mCurrentMinute, this.mActivity.mCurrentSecond, true);
        this.dateToDistance(this.mActivity.mEndYear, this.mActivity.mEndMonth, this.mActivity.mEndDay, this.mActivity.mEndHour, this.mActivity.mEndMinute, this.mActivity.mEndSecond, false);
        return isStartDateChanged;
    }

    public void updateShowTime(int showingYear, int showingMonth, int showingDay, int showingHour, int showingMinute, int showingSecond, boolean isStartBtn)  {
        if (isStartBtn) {
            this.mUI_Handler.post(new Runnable() {
                @Override
                public void run() {
                    Log.e(TAG, String.format("Tony Test 1 updateShowTime, year = %d, month = %d, day = %d, hour = %d, minute = %d, second = %d", showingYear, showingMonth, showingDay, showingHour, showingMinute, showingSecond));
                    PlaybackControlHandler.this.start_date_tv.setText(String.format("%04d-%02d-%02d", showingYear, showingMonth, showingDay));
                    PlaybackControlHandler.this.start_time_tv.setText(String.format("%02d:%02d:%02d", showingHour, showingMinute, showingSecond));
                }
            });
        }
        else {
            this.mUI_Handler.post(new Runnable() {
                @Override
                public void run() {
                    PlaybackControlHandler.this.end_date_tv.setText(String.format("%04d-%02d-%02d", showingYear, showingMonth, showingDay));
                    PlaybackControlHandler.this.end_time_tv.setText(String.format("%02d:%02d:%02d", showingHour, showingMinute, showingSecond));
                }
            });
        }
    }

    public void updateIndicator(float theX, boolean isForStartingDate) {
        this.mUI_Handler.post(new Runnable() {
            @Override
            public void run() {
                if (isForStartingDate) {
                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.pointer.getLayoutParams();
                    float theLeftMarginForPointer = mXOfStartingTime + theX;
                    layoutParams.leftMargin = (int) theLeftMarginForPointer;
                    PlaybackControlHandler.this.pointer.setLayoutParams(layoutParams);

                    RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.selected_left_range_rl.getLayoutParams();
                    float theLeftMarginForLeftRange = mStartingLeftMarginForLeftRange + theX;
                    layoutParams2.leftMargin = (int) theLeftMarginForLeftRange;
                    PlaybackControlHandler.this.selected_left_range_rl.setLayoutParams(layoutParams2);
                }
                else {
                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.selected_right_range_rl.getLayoutParams();
                    layoutParams.rightMargin = (int) (PlaybackControlHandler.this.bottom_line.getWidth() - theX + mStartingLeftMarginForLeftRange);
                    PlaybackControlHandler.this.selected_right_range_rl.setLayoutParams(layoutParams);
                }
            }
        });
    }

    public void dateToDistance(int year, int month, int day, int hour, int minute, int second, boolean isForStartingDate) {
        long theDateTimeInMinute = hour * 60 * 60 + minute * 60 + second;
        float theX = this.mOneDistanceOfSecond * theDateTimeInMinute;

        if (isForStartingDate) {
            this.mActivity.mCurrentYear = year;
            this.mActivity.mCurrentMonth = month;
            this.mActivity.mCurrentDay = day;
            this.mActivity.mCurrentHour = hour;
            this.mActivity.mCurrentMinute = minute;
            this.mActivity.mCurrentSecond = second;
        }
        else {
            this.mActivity.mEndYear = year;
            this.mActivity.mEndMonth = month;
            this.mActivity.mEndDay = day;
            this.mActivity.mEndHour = hour;
            this.mActivity.mEndMinute = minute;
            this.mActivity.mEndSecond = second;
        }

//        this.mUI_Handler.post(new Runnable() {
//            @Override
//            public void run() {
                PlaybackControlHandler.this.updateShowTime(year, month, day, hour, minute, second, isForStartingDate);
                PlaybackControlHandler.this.updateIndicator(theX, isForStartingDate);
//                if (isForStartingDate) {
//                    Log.e(TAG, String.format("dateToDistance 1 Moving distance = %f", mUpdatedX));
//
//                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.pointer.getLayoutParams();
//                    float theLeftMarginForPointer = mXOfStartingTime + theX;
//                    Log.e(TAG, String.format("dateToDistance 1 Original LeftMargin = %d", layoutParams.leftMargin));
//                    Log.e(TAG, String.format("dateToDistance 1 mXOfStartingTime = %d", mXOfStartingTime));
//
//                    layoutParams.leftMargin = (int) theLeftMarginForPointer;
//
//                    Log.e(TAG, String.format("dateToDistance 1 Final LeftMargin = %d", layoutParams.leftMargin));
//
//                    RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.selected_left_range_rl.getLayoutParams();
//
//                    Log.e(TAG, String.format("dateToDistance 2 Moving distance = %f", theX));
//                    float theLeftMarginForLeftRange = mStartingLeftMarginForLeftRange + theX;
//                    Log.e(TAG, String.format("dateToDistance 2 Original LeftMargin = %d", layoutParams2.leftMargin));
//                    Log.e(TAG, String.format("dateToDistance 2 mStartingLeftMarginForLeftRange = %d", mStartingLeftMarginForLeftRange));
//
//                    layoutParams2.leftMargin = (int) theLeftMarginForLeftRange;
//
//                    Log.e(TAG, String.format("dateToDistance 2 Final LeftMargin = %d", layoutParams2.leftMargin));
//                }
//                else {
//                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.selected_right_range_rl.getLayoutParams();
//                    layoutParams.rightMargin = (int) (PlaybackControlHandler.this.bottom_line.getWidth() - theX + mStartingLeftMarginForLeftRange);
//                    Log.e(TAG, String.format("\ndateToDistance End %04d-%02d-%02d %02d:%02d:%02d", year, month, day, hour, minute, second));
//                }
//            }
//        });
    }

    public void distanceToDate(int distance, boolean isForStartingDate) {
        float allSeconds = distance / mOneDistanceOfSecond;
        int second = (int) allSeconds % 60;
        int hour = (int) allSeconds / 60;
        int minute = hour % 60;
        hour = hour / 60;

        if (isForStartingDate) {
            this.updateShowTime(this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, hour, minute, second, true);
        }
        else {
            this.mActivity.mEndHour = hour;
            this.mActivity.mEndMinute = minute;
            this.mActivity.mEndSecond = second;
            this.updateShowTime(this.mActivity.mEndYear, this.mActivity.mEndMonth, this.mActivity.mEndDay, hour, minute, second, false);
        }
    }

}
