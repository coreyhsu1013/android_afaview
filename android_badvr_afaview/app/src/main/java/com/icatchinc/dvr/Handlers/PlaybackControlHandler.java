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
import remotedvr.swiftconnection.dvr.EventLogParser;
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

    // Phase 2: Drag-to-play debounce
    private Handler mDragSeekHandler;
    private Runnable mDragSeekRunnable;
    private static final long DRAG_SEEK_DELAY_MS = 400;

    // Spec 1.1.1 three-tier timeline:
    //   L1 (24h overview)        — 1440
    //   L2 (1-4h proportional)   — 240, 120, 60
    //   L3 (<=30m second-level)  — 30, 10
    public static final int[] ZOOM_MINUTES = {1440, 240, 120, 60, 30, 10};

    /**
     * Compute the [startMin, endMin) window of the timeline given a center
     * minute (0..1440) and the visible width in minutes. Clamps so the
     * window stays inside the day; the {@code visibleMinutes >= 1440} case
     * always returns the full day.
     *
     * Pure function so it can be unit-tested without an Activity.
     */
    public static int[] computeVisibleRange(int centerMin, int visibleMinutes) {
        if (visibleMinutes >= 1440) {
            return new int[]{0, 1440};
        }
        int startMin = Math.max(0, centerMin - visibleMinutes / 2);
        int endMin = startMin + visibleMinutes;
        if (endMin > 1440) {
            endMin = 1440;
            startMin = endMin - visibleMinutes;
        }
        return new int[]{startMin, endMin};
    }

    public int mZoomIndex = 0; // index into ZOOM_MINUTES
    public int mZoomCenterMin = 12 * 60; // center of zoomed view, minute-of-day (0..1440)
    public TextView zoom_level_tv;
    public TextView zoom_in_tv;
    public TextView zoom_out_tv;

    // Phase 2: Event jump buttons
    public View jump_prev_ib;
    public View jump_next_ib;
    public View back_to_live_tv;

    // Phase 5: Day navigation
    public View prev_day_ib;
    public View next_day_ib;
    public TextView day_label_tv;

    // Task 1.3: Playback speed cycle
    public TextView speed_tv;
    private static final double[] SPEED_OPTIONS = {1.0, 2.0, 4.0, 8.0};
    private int mSpeedIndex = 0;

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
        this.mDragSeekHandler = new Handler(Looper.getMainLooper());
        this.view_playback = this.mActivity.findViewById(R.id.view_playback);
        this.mRootView = this.view_playback;
        PlaybackControlHandler.this.pointer = this.view_playback.findViewById(R.id.pointer2);
        PlaybackControlHandler.this.pointer.setOnTouchListener(PlaybackControlHandler.this);
        this.bottom_line = this.view_playback.findViewById(R.id.bottom_line);
        this.event_color_bar = this.view_playback.findViewById(R.id.event_color_bar);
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

        // Phase 2: Zoom controls
        this.zoom_level_tv = this.view_playback.findViewById(R.id.zoom_level_tv);
        this.zoom_in_tv = this.view_playback.findViewById(R.id.zoom_in_tv);
        this.zoom_out_tv = this.view_playback.findViewById(R.id.zoom_out_tv);
        if (this.zoom_in_tv != null) this.zoom_in_tv.setOnClickListener(this);
        if (this.zoom_out_tv != null) this.zoom_out_tv.setOnClickListener(this);

        // Phase 2: Event jump buttons
        this.jump_prev_ib = this.view_playback.findViewById(R.id.jump_prev_ib);
        this.jump_next_ib = this.view_playback.findViewById(R.id.jump_next_ib);
        if (this.jump_prev_ib != null) this.jump_prev_ib.setOnClickListener(this);
        if (this.jump_next_ib != null) this.jump_next_ib.setOnClickListener(this);

        // Phase 5: Day navigation bar
        this.prev_day_ib = this.view_playback.findViewById(R.id.prev_day_ib);
        this.next_day_ib = this.view_playback.findViewById(R.id.next_day_ib);
        this.day_label_tv = this.view_playback.findViewById(R.id.day_label_tv);
        if (this.prev_day_ib != null) this.prev_day_ib.setOnClickListener(this);
        if (this.next_day_ib != null) this.next_day_ib.setOnClickListener(this);
        if (this.day_label_tv != null) this.day_label_tv.setOnClickListener(this);

        // Task 1.3: Speed cycle button
        this.speed_tv = this.view_playback.findViewById(R.id.speed_tv);
        if (this.speed_tv != null) {
            this.speed_tv.setOnClickListener(v -> {
                mSpeedIndex = (mSpeedIndex + 1) % SPEED_OPTIONS.length;
                double speed = SPEED_OPTIONS[mSpeedIndex];
                mActivity.setSpeed(speed);
                speed_tv.setText(String.format(Locale.US, "%.0fx", speed));
            });
        }

        // Back to LIVE button
        this.back_to_live_tv = this.view_playback.findViewById(R.id.back_to_live_tv);
        if (this.back_to_live_tv != null) {
            this.back_to_live_tv.setOnClickListener(v -> {
                mActivity.stopPlayingMode();
            });
        }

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
    @android.annotation.SuppressLint("NonConstantResourceId")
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
            // Phase 2: Zoom controls
            case R.id.zoom_in_tv: {
                if (mZoomIndex < ZOOM_MINUTES.length - 1) {
                    mZoomIndex++;
                    mZoomCenterMin = this.mActivity.mCurrentHour * 60 + this.mActivity.mCurrentMinute;
                    applyZoom();
                }
                break;
            }
            case R.id.zoom_out_tv: {
                if (mZoomIndex > 0) {
                    mZoomIndex--;
                    mZoomCenterMin = this.mActivity.mCurrentHour * 60 + this.mActivity.mCurrentMinute;
                    applyZoom();
                }
                break;
            }
            // Phase 2 / Task 2.3: Jump to next/prev motion or sensor event
            // (falls back to recording-segment jump if no events cached).
            case R.id.jump_prev_ib: {
                jumpToAdjacentEvent(false);
                break;
            }
            case R.id.jump_next_ib: {
                jumpToAdjacentEvent(true);
                break;
            }
            // Phase 5: Day navigation
            case R.id.prev_day_ib: {
                shiftDay(-1);
                break;
            }
            case R.id.next_day_ib: {
                shiftDay(+1);
                break;
            }
            case R.id.day_label_tv: {
                this.mActivity.showCalendarOverlay();
                break;
            }
        }
    }

    private long mLastShiftDayMs = 0;
    private static final long SHIFT_DAY_DEBOUNCE_MS = 200;

    /**
     * Phase 5: Move current playback day by ±1 and reload that day's spans.
     * Won't go past today. 200ms debounce so rapid taps don't queue up
     * back-to-back goToTheDateForPlaying() calls (plan §6 Q6).
     */
    public void shiftDay(int delta) {
        long now = System.currentTimeMillis();
        if (now - mLastShiftDayMs < SHIFT_DAY_DEBOUNCE_MS) return;
        mLastShiftDayMs = now;

        com.icatchinc.dvr.playback.DayNav.Ymd target =
                com.icatchinc.dvr.playback.DayNav.shift(
                        this.mActivity.mCurrentYear,
                        this.mActivity.mCurrentMonth,
                        this.mActivity.mCurrentDay,
                        delta,
                        Calendar.getInstance());
        if (target == null) return; // don't allow future days

        this.mActivity.mCurrentYear = target.year;
        this.mActivity.mCurrentMonth = target.month;
        this.mActivity.mCurrentDay = target.day;
        updateDayLabel();

        Calendar cal = Calendar.getInstance();
        cal.set(target.year, target.month - 1, target.day);
        this.mActivity.goToTheDateForPlaying(cal);
    }

    public void updateDayLabel() {
        if (this.day_label_tv == null) return;
        this.day_label_tv.setText(com.icatchinc.dvr.playback.DayNav.formatLabel(
                this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay));
        // Task 2.3: keep the event color bar in sync with the active day.
        ensureEventCacheLoaded();
        refreshEventColorBar();
    }

    /**
     * Phase 2: Jump to the previous or next recording segment boundary.
     * Scans mCurrentSpan to find the next/prev segment relative to current time.
     */
    // Task 2.3: PeerLog-based event cache (motion / sensor / AI).
    private java.util.List<EventLogParser.EventRecord> mEventCache = null;
    private boolean mEventCacheLoading = false;
    public com.icatchinc.dvr.widget.EventColorBarView event_color_bar;

    /** Push current cache into the color bar for the current day. */
    public void refreshEventColorBar() {
        if (this.event_color_bar == null) return;
        if (mEventCache == null) { this.event_color_bar.clearEvents(); }
        else {
            this.event_color_bar.setEvents(mEventCache,
                    this.mActivity.mCurrentYear,
                    this.mActivity.mCurrentMonth,
                    this.mActivity.mCurrentDay);
        }
        // Spec 1.2.1: blue recording bands from PeerRecordList TimeSpan markers.
        if (this.mTimelineAdapter != null && this.mTimelineAdapter.mCurrentSpan != null) {
            TimeSpan[] spans = this.mTimelineAdapter.mCurrentSpan;
            int[] minutes = new int[spans.length];
            for (int i = 0; i < spans.length; i++) {
                minutes[i] = spans[i].getHours() * 60 + spans[i].getMinutes();
            }
            this.event_color_bar.setRecordingMinutes(minutes);
        } else {
            this.event_color_bar.clearRecordingBands();
        }
    }

    /** Lazily fetch events on a worker thread; idempotent. */
    public void ensureEventCacheLoaded() {
        if (mEventCache != null || mEventCacheLoading) return;
        DVRApplication app = (DVRApplication) this.mActivity.getApplication();
        if (app == null || app.getPeer() == null) return;
        mEventCacheLoading = true;
        EventLogParser.loadAsync(app.getPeer(), new EventLogParser.Callback() {
            @Override
            public void onEventsLoaded(final java.util.List<EventLogParser.EventRecord> events) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    mEventCache = events;
                    mEventCacheLoading = false;
                    refreshEventColorBar();
                });
            }
        });
    }

    /** Invalidate cache (e.g. on disconnect / day change if a refresh is desired). */
    public void invalidateEventCache() {
        mEventCache = null;
        mEventCacheLoading = false;
    }

    public java.util.List<EventLogParser.EventRecord> getEventCache() {
        return mEventCache;
    }

    /**
     * Task 2.3: Jump to the next/prev motion or sensor event on the current
     * day. Falls back to {@link #jumpToAdjacentSegment} if no events available.
     */
    public void jumpToAdjacentEvent(boolean forward) {
        ensureEventCacheLoaded();
        if (mEventCache == null || mEventCache.isEmpty()) {
            jumpToAdjacentSegment(forward);
            return;
        }
        java.util.List<EventLogParser.EventRecord> dayEvents = EventLogParser.forDay(
                mEventCache,
                this.mActivity.mCurrentYear,
                this.mActivity.mCurrentMonth,
                this.mActivity.mCurrentDay);
        if (dayEvents.isEmpty()) {
            jumpToAdjacentSegment(forward);
            return;
        }
        Calendar nowCal = Calendar.getInstance();
        nowCal.set(Calendar.YEAR, this.mActivity.mCurrentYear);
        nowCal.set(Calendar.MONTH, this.mActivity.mCurrentMonth - 1);
        nowCal.set(Calendar.DAY_OF_MONTH, this.mActivity.mCurrentDay);
        nowCal.set(Calendar.HOUR_OF_DAY, this.mActivity.mCurrentHour);
        nowCal.set(Calendar.MINUTE, this.mActivity.mCurrentMinute);
        nowCal.set(Calendar.SECOND, this.mActivity.mCurrentSecond);
        nowCal.set(Calendar.MILLISECOND, 0);
        long nowMs = nowCal.getTimeInMillis();

        int idx = forward
                ? EventLogParser.findNext(dayEvents, nowMs)
                : EventLogParser.findPrev(dayEvents, nowMs);
        if (idx < 0) {
            jumpToAdjacentSegment(forward);
            return;
        }
        EventLogParser.EventRecord r = dayEvents.get(idx);
        Calendar tgt = Calendar.getInstance();
        tgt.setTimeInMillis(r.timeMs);
        this.mActivity.mCurrentHour = tgt.get(Calendar.HOUR_OF_DAY);
        this.mActivity.mCurrentMinute = tgt.get(Calendar.MINUTE);
        this.mActivity.mCurrentSecond = tgt.get(Calendar.SECOND);
        this.start_time_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatClock(
                this.mActivity.mCurrentHour, this.mActivity.mCurrentMinute, this.mActivity.mCurrentSecond));
        this.mActivity.goToTheDateForPlaying(tgt);
    }

    public void jumpToAdjacentSegment(boolean forward) {
        if (this.mTimelineAdapter == null || this.mTimelineAdapter.mCurrentSpan == null) return;
        TimeSpan[] spans = this.mTimelineAdapter.mCurrentSpan;
        if (spans.length == 0) return;

        int[] spanMinutes = new int[spans.length];
        for (int i = 0; i < spans.length; i++) {
            spanMinutes[i] = spans[i].getHours() * 60 + spans[i].getMinutes();
        }
        int currentMinutes = this.mActivity.mCurrentHour * 60 + this.mActivity.mCurrentMinute;
        int idx = com.icatchinc.dvr.playback.SegmentJump.pickAdjacent(spanMinutes, currentMinutes, forward);
        if (idx >= 0) seekToTimeSpan(spans[idx]);
    }

    private void seekToTimeSpan(TimeSpan ts) {
        this.mActivity.mCurrentHour = ts.getHours();
        this.mActivity.mCurrentMinute = ts.getMinutes();
        this.mActivity.mCurrentSecond = 0;

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, this.mActivity.mCurrentYear);
        cal.set(Calendar.MONTH, this.mActivity.mCurrentMonth - 1);
        cal.set(Calendar.DAY_OF_MONTH, this.mActivity.mCurrentDay);
        cal.set(Calendar.HOUR_OF_DAY, ts.getHours());
        cal.set(Calendar.MINUTE, ts.getMinutes());
        cal.set(Calendar.SECOND, 0);

        this.start_time_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatClock(
                ts.getHours(), ts.getMinutes(), 0));
        this.mActivity.goToTheDateForPlaying(cal);
    }

    /**
     * Task 2.1: Pinch-to-zoom entry point. Steps mZoomIndex like the +/- buttons.
     * Center on current playback minute so the focus point stays put.
     */
    public void applyPinchZoom(boolean zoomIn) {
        if (zoomIn) {
            if (mZoomIndex >= ZOOM_MINUTES.length - 1) return;
            mZoomIndex++;
        } else {
            if (mZoomIndex <= 0) return;
            mZoomIndex--;
        }
        mZoomCenterMin = this.mActivity.mCurrentHour * 60 + this.mActivity.mCurrentMinute;
        applyZoom();
    }

    /**
     * Phase 2: Apply current zoom level to timeline.
     * Recalculates mOneDistanceOfSecond based on visible hours and rebuilds recording grid.
     */
    public void applyZoom() {
        int visibleMinutes = ZOOM_MINUTES[mZoomIndex];
        if (zoom_level_tv != null) {
            zoom_level_tv.setText(com.icatchinc.dvr.playback.ZoomFormat.label(visibleMinutes));
        }

        // Recalculate pixels-per-second for the zoomed range. If layout isn't
        // ready yet (width=0 on first frame after entering playback), retry
        // once the bottom_line gets measured so the timeline scale matches
        // the new zoom instead of staying at the previous level.
        if (bottom_line != null) {
            if (bottom_line.getWidth() > 0) {
                RelativeLayout.LayoutParams blParams = (RelativeLayout.LayoutParams) bottom_line.getLayoutParams();
                mOneDistanceOfSecond = com.icatchinc.dvr.playback.ZoomFormat.pxPerSecond(
                        bottom_line.getWidth(), blParams.leftMargin, blParams.rightMargin, visibleMinutes);
            } else {
                bottom_line.post(this::applyZoom);
                return;
            }
        }

        // Rebuild recording grid for current zoom
        rebuildRecordingGrid(visibleMinutes);

        // Reposition pointer to current playback time
        repositionPointerToCurrentTime(visibleMinutes);

        // Update span data view
        showCurrentSpanDataView();
    }

    /**
     * Phase 2: Remove old recording grid and rebuild for visible hours range.
     */
    private void rebuildRecordingGrid(int visibleMinutes) {
        // Remove old grid
        View oldGrid = playback_time_rl.findViewWithTag(5000);
        if (oldGrid != null) {
            playback_time_rl.removeView(oldGrid);
        }

        // Calculate visible minute range [startMin, endMin)
        int centerMin = mZoomCenterMin;
        int[] range = computeVisibleRange(centerMin, visibleMinutes);
        int startMin = range[0];
        int endMin = range[1];

        // Rebuild grid matching timeline area
        View firstView = timeline_rv.getChildAt(0);
        if (firstView == null) return;

        float height = ((RelativeLayout) firstView).getChildAt(1).getHeight() / 2.0f;

        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        int bottom_lineId = this.mActivity.getResources().getIdentifier("bottom_line", "id", this.mActivity.getPackageName());
        layoutParams3.addRule(RelativeLayout.ALIGN_LEFT, bottom_lineId);
        layoutParams3.addRule(RelativeLayout.ALIGN_RIGHT, bottom_lineId);
        int timelineViewId = this.mActivity.getResources().getIdentifier("timeline2_rv", "id", this.mActivity.getPackageName());
        layoutParams3.addRule(RelativeLayout.ALIGN_BOTTOM, timelineViewId);
        int scaleId = ((RelativeLayout) firstView).getChildAt(1).getId();
        layoutParams3.addRule(RelativeLayout.ALIGN_TOP, scaleId);

        LinearLayout linearLayout = new LinearLayout(this.mActivity);
        linearLayout.setLayoutParams(layoutParams3);
        linearLayout.setTag(5000);
        linearLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0);
        lp.weight = 1;
        for (int i = 0; i < 3; i++) {
            View spacer = new View(this.mActivity);
            spacer.setLayoutParams(lp);
            linearLayout.addView(spacer);
        }

        LinearLayout hourContainer = new LinearLayout(this.mActivity);
        hourContainer.setLayoutParams(lp);
        linearLayout.addView(hourContainer);

        // Create one cell per minute across the visible range.
        // Tag = absolute minute index (1..1440), matching legacy h*60+m scheme.
        LinearLayout minuteRow = new LinearLayout(this.mActivity);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        minuteRow.setLayoutParams(hlp);
        minuteRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int absMin = startMin + 1; absMin <= endMin; absMin++) {
            View cell = new View(this.mActivity);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT);
            clp.weight = 1;
            cell.setLayoutParams(clp);
            cell.setBackgroundColor(this.mActivity.getResources().getColor(R.color.colorPrimary4, null));
            cell.setTag(absMin);
            cell.setVisibility(View.INVISIBLE);
            minuteRow.addView(cell);
        }
        hourContainer.addView(minuteRow);

        playback_time_rl.addView(linearLayout, 0);
    }

    /**
     * Phase 2: Reposition pointer for current zoom range.
     */
    private void repositionPointerToCurrentTime(int visibleMinutes) {
        int centerMin = mZoomCenterMin;
        int startMin = computeVisibleRange(centerMin, visibleMinutes)[0];

        int pointerX = com.icatchinc.dvr.playback.TimelineCoords.hmsToPixel(
                this.mActivity.mCurrentHour,
                this.mActivity.mCurrentMinute,
                this.mActivity.mCurrentSecond,
                startMin, mXOfStartingTime, mOneDistanceOfSecond);
        if (pointer != null) {
            RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) pointer.getLayoutParams();
            lp.leftMargin = pointerX;
            pointer.setLayoutParams(lp);
        }
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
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
                        // Phase 2: Cancel pending drag-seek
                        if (mDragSeekHandler != null && mDragSeekRunnable != null) {
                            mDragSeekHandler.removeCallbacks(mDragSeekRunnable);
                        }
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

                        int[] hms = com.icatchinc.dvr.playback.TimelineCoords.pixelToHms(
                                finalLeftMargin, mXOfStartingTime, mOneDistanceOfSecond);
                        int hour = hms[0];
                        int minute = hms[1];
                        int second = hms[2];

                        this.start_time_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatClock(hour, minute, second));

                        // Phase 2: Drag-to-play — debounced seek while dragging
                        final int dragHour = hour;
                        final int dragMinute = minute;
                        final int dragSecond = second;
                        if (mDragSeekHandler != null) {
                            if (mDragSeekRunnable != null) {
                                mDragSeekHandler.removeCallbacks(mDragSeekRunnable);
                            }
                            mDragSeekRunnable = new Runnable() {
                                @Override
                                @android.annotation.SuppressLint("NonConstantResourceId")
                                public void run() {
                                    if (mTimelineAdapter.mCurrentSpan == null) return;
                                    boolean exists = false;
                                    for (TimeSpan ts : mTimelineAdapter.mCurrentSpan) {
                                        if (dragHour == ts.getHours() && dragMinute == ts.getMinutes()) {
                                            exists = true;
                                            break;
                                        }
                                    }
                                    if (!exists) return;

                                    mActivity.mCurrentHour = dragHour;
                                    mActivity.mCurrentMinute = dragMinute;
                                    mActivity.mCurrentSecond = dragSecond;

                                    Calendar cal = Calendar.getInstance();
                                    cal.set(Calendar.YEAR, mActivity.mCurrentYear);
                                    cal.set(Calendar.MONTH, mActivity.mCurrentMonth - 1);
                                    cal.set(Calendar.DAY_OF_MONTH, mActivity.mCurrentDay);
                                    cal.set(Calendar.HOUR_OF_DAY, dragHour);
                                    cal.set(Calendar.MINUTE, dragMinute);
                                    cal.set(Calendar.SECOND, dragSecond);
                                    mActivity.goToTheDateForPlaying(cal);
                                }
                            };
                            mDragSeekHandler.postDelayed(mDragSeekRunnable, DRAG_SEEK_DELAY_MS);
                        }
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

                        Log.e(TAG, String.format(Locale.US, "Selected Year = %d, Month = %d, Day = %d, Hour = %d, Minute = %d, Second = %d", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, hour, minute, second));
                        this.mActivity.goToTheDateForPlaying(cal);
                        break;
                    }
                }
                return false;
            }

            case R.id.selected_left_range_rl: {
                final int X = (int) motionEvent.getRawX();
                Log.e(TAG, String.format(Locale.US, "Touch RawX = %d", X));
                float redundantSpace = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 27, this.mActivity.getResources().getDisplayMetrics());
                Log.e(TAG, String.format(Locale.US, "Touch 27dp = %.2f", redundantSpace));

                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN: {
                        if (this.mActivity.isNeedToFilterClicking) {
                            return true;
                        }

                        timeline_rv.isDragging = true;
                        this.mActivity.isDraging = true;
                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams)view.getLayoutParams();
                        _xDelta = X - layoutParams.leftMargin;
                        Log.e(TAG, String.format(Locale.US, "Touch Starting RawX = %.2f", _xDelta));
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
                        Log.e(TAG, String.format(Locale.US, "Touch MaxLeftMargin = %.2f", maxLeftMargin));
                        int finalLeftMargin = X - (int)_xDelta;
                        Log.e(TAG, String.format(Locale.US, "Touch Moving RawX = %d", X - (int)_xDelta));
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

                        Log.e(TAG, String.format(Locale.US, "Selected Year = %d, Month = %d, Day = %d, Hour = %d, Minute = %d, Second = %d", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, hour, minute, second));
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
                        Log.e(TAG, String.format(Locale.US, "Touch Starting RawX = %.2f", _xDelta));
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
                        Log.e(TAG, String.format(Locale.US, "Touch MaxLeftMargin = %.2f", maxLeftMargin));
                        int finalLeftMargin = X - (int)_xDelta;
                        if (finalLeftMargin < -redundantSpace) {
                            finalLeftMargin = (int)-redundantSpace;
                        }
                        else if (finalLeftMargin > maxLeftMargin) {
                            finalLeftMargin = (int) maxLeftMargin;
                        }

                        Log.e(TAG, String.format(Locale.US, "Touch finalLeftMargin = %d", finalLeftMargin));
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
            startDate = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d %02d:%02d:%02d", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay, this.mActivity.mCurrentHour, this.mActivity.mCurrentMinute, this.mActivity.mCurrentSecond));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Date endDate = null;
        try {
            endDate = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d %02d:%02d:%02d", this.mActivity.mEndYear, this.mActivity.mEndMonth, this.mActivity.mEndDay, this.mActivity.mEndHour, this.mActivity.mEndMinute, this.mActivity.mEndSecond));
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
                    maxStartTime = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d 23:59:00", theSelectedYear, theSelectedMonth, theSelectedDay));
                    theEndOfTheDay = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d 23:59:59", theSelectedYear, theSelectedMonth, theSelectedDay));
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
                    minEndTime = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d 00:01:00", theSelectedYear, theSelectedMonth, theSelectedDay));
                    theStartOfTheDay = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d 00:00:00", theSelectedYear, theSelectedMonth, theSelectedDay));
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
                    Date theEndOfTheDay = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d 23:59:59", this.mActivity.mCurrentYear, this.mActivity.mCurrentMonth, this.mActivity.mCurrentDay));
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
                        Date theStartOfTheDay = dateFormat.parse(String.format(Locale.US, "%04d-%02d-%02d 00:00:00", this.mActivity.mEndYear, this.mActivity.mEndMonth, this.mActivity.mEndDay));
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
                    Log.e(TAG, String.format(Locale.US, "Tony Test 1 updateShowTime, year = %d, month = %d, day = %d, hour = %d, minute = %d, second = %d", showingYear, showingMonth, showingDay, showingHour, showingMinute, showingSecond));
                    PlaybackControlHandler.this.start_date_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatDate(showingYear, showingMonth, showingDay));
                    PlaybackControlHandler.this.start_time_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatClock(showingHour, showingMinute, showingSecond));
                }
            });
        }
        else {
            this.mUI_Handler.post(new Runnable() {
                @Override
                public void run() {
                    PlaybackControlHandler.this.end_date_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatDate(showingYear, showingMonth, showingDay));
                    PlaybackControlHandler.this.end_time_tv.setText(com.icatchinc.dvr.playback.TimelineCoords.formatClock(showingHour, showingMinute, showingSecond));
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
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 1 Moving distance = %f", mUpdatedX));
//
//                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.pointer.getLayoutParams();
//                    float theLeftMarginForPointer = mXOfStartingTime + theX;
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 1 Original LeftMargin = %d", layoutParams.leftMargin));
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 1 mXOfStartingTime = %d", mXOfStartingTime));
//
//                    layoutParams.leftMargin = (int) theLeftMarginForPointer;
//
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 1 Final LeftMargin = %d", layoutParams.leftMargin));
//
//                    RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.selected_left_range_rl.getLayoutParams();
//
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 2 Moving distance = %f", theX));
//                    float theLeftMarginForLeftRange = mStartingLeftMarginForLeftRange + theX;
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 2 Original LeftMargin = %d", layoutParams2.leftMargin));
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 2 mStartingLeftMarginForLeftRange = %d", mStartingLeftMarginForLeftRange));
//
//                    layoutParams2.leftMargin = (int) theLeftMarginForLeftRange;
//
//                    Log.e(TAG, String.format(Locale.US, "dateToDistance 2 Final LeftMargin = %d", layoutParams2.leftMargin));
//                }
//                else {
//                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) PlaybackControlHandler.this.selected_right_range_rl.getLayoutParams();
//                    layoutParams.rightMargin = (int) (PlaybackControlHandler.this.bottom_line.getWidth() - theX + mStartingLeftMarginForLeftRange);
//                    Log.e(TAG, String.format(Locale.US, "\ndateToDistance End %04d-%02d-%02d %02d:%02d:%02d", year, month, day, hour, minute, second));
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
