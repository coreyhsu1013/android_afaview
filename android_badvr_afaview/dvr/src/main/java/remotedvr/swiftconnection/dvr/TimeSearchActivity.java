package remotedvr.swiftconnection.dvr;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.icatchinc.dvr.library.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import io.reactivex.Maybe;
import io.reactivex.MaybeEmitter;
import io.reactivex.MaybeObserver;
import io.reactivex.MaybeOnSubscribe;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import remotedvr.swiftconnection.Meta;
import remotedvr.swiftconnection.Native.BaseNotificationActivity;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.Peer;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList;
import remotedvr.swiftconnection.Native.PeerSDK.Type.ITimeSpan;
import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeSpan;
import remotedvr.swiftconnection.widget.Calendar.CalendarView;
import remotedvr.swiftconnection.widget.Clock;


public class TimeSearchActivity extends BaseActivity {

    public static final String TAG = "__TimeSearchActivity__";

    protected Peer mPeer;
    protected PeerRecordList mRecordList;

    protected CalendarView mCalendar;
    protected Clock mClock;
    protected View mPlay;

    Handler mHandler = null;
    private Handler mBackgroundHandler = null;
    private Runnable mRetrieveRecordList = null;
    private Runnable mGetRecordsOfMonthRunnable = null;
    private Runnable mGetRecordsOfDayRunnable = null;
    private Maybe<Integer[]> mGetRecordsOfMonthMaybe = null;
    private Maybe<TimeSpan[]> mGetRecordsOfDayMaybe = null;


    public static final int Calendar_SelectedDayChanged = 0x0010;
    public static final int Calendar_MonthChanged = 0x0011;
    public static final int Calendar_SetTodayMark = 0x0012;

    public static final int TimeSearch_Play = 0x00a0;
    public static final int TimeSearch_LogTypes = 0x00a1;

    public static final int TimeSearch_NoRecords = 0x00c1;

    public int mType;

    public DVRApplication mApp;

    private CompositeDisposable m_disposables = new CompositeDisposable();

    public int m_nChannelNum = 0;
    public int m_nDivideNum = 0;
    public int m_nVisualIDNum = 0;

    public boolean m_isFromStartBtn;
    public boolean m_isForEventPlayback;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_time_search);

        mApp = (DVRApplication) getApplication();
        mApp.getPeer().resetSystemConfiguration();

        Intent data = getIntent();
        mType = data.getIntExtra(Meta.PLAY_TYPE, TimeSearch_Play) == TimeSearch_Play
                ? TimeSearch_Play : TimeSearch_LogTypes;
        m_nChannelNum = data.getIntExtra(Meta.PLAY_CHANNEL, 0);
        m_nDivideNum = data.getIntExtra(Meta.PLAY_DIVIDE, 0);
        m_nVisualIDNum = data.getIntExtra(Meta.PLAY_VISUALID, 0);

        m_isFromStartBtn = data.getBooleanExtra(Meta.IS_FROM_START_BTN_KEY, true);
        m_isForEventPlayback = data.getBooleanExtra(Meta.IS_FOR_EVENT_PLAYBACK, false);

        Initialize();
        InitializeAndHandleMessage();

        if (!m_isForEventPlayback) {
            mPeer = mApp.getPeer();
            if (mPeer == null) {
                Log.e(TAG, "get app peer =_=");
                return;
            }

            this.mRetrieveRecordList = new Runnable() {
                @Override
                public void run() {
                    if (mRecordList == null) {
                        mRecordList = new PeerRecordList();
                        mPeer.createRecordList(mRecordList);
                    }

                    InitCalendarClock();
                }
            };

            this.mGetRecordsOfMonthRunnable = new Runnable() {
                @Override
                public void run() {
                    if (mType != TimeSearch_Play)
                        return;

                    TimeSearchActivity.this.mCalendar.isGotMonthData = false;
                    mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_SHOW);

                    int[] result = mRecordList.getRecordedDaysOfMonth(mCalendar.Year(), mCalendar.Month() + 1);
                    if (result != null && result.length != 0) {
                        Integer[] value = new Integer[result.length];
                        for (int i = 0; i < result.length; i++) {
                            value[i] = result[i];
//                        Log.i(TAG, "[asyncGetRecordsOfMonth] day= " + result[i]);
                        }

                        Message msg = Message.obtain();
                        msg.what = Calendar_MonthChanged;
                        msg.obj = value;
                        mHandler.sendMessage(msg);
                    }

                    TimeSearchActivity.this.mCalendar.isGotMonthData = true;
                    mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);
                }
            };

            this.mGetRecordsOfDayRunnable = new Runnable() {
                @Override
                public void run() {
                    if (TimeSearchActivity.this.isFinishing()) {
                        return;
                    }

                    if (mType != TimeSearch_Play)
                        return;

                    if (mRecordList == null) {
                        return;
                    }

                    TimeSearchActivity.this.mCalendar.isGotDayData = false;
                    mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_SHOW);

                    TimeSpan[] span = mRecordList.getRecordedMinutesOfDay(mCalendar.Year(), mCalendar.Month() + 1, mCalendar.Day());
                    if (span == null || span.length == 0) {
                        span = new TimeSpan[]{};
                    }

                    Message msg = Message.obtain();
                    msg.what = TimeSearchActivity.Calendar_SelectedDayChanged;
                    msg.obj = span;
                    mHandler.sendMessage(msg);

                    TimeSearchActivity.this.mCalendar.isGotDayData = true;
                    mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);
                }
            };

            if (this.mBackgroundHandler == null) {
                HandlerThread handlerThread = new HandlerThread("TimeSearchActivity");
                handlerThread.start();
                this.mBackgroundHandler = new Handler(handlerThread.getLooper());
                this.mBackgroundHandler.post(this.mRetrieveRecordList);
            }
        }
        else {
            mPlay.setEnabled(true);
            mClock.setVisibility(View.INVISIBLE);
            mHandler.sendEmptyMessage(Calendar_SetTodayMark);
            mCalendar.setOnSelectedDayChangedListener(new CalendarView.OnSelectedDayChangedListener() {
                @Override
                public void onSelectedDayChanged(CalendarView view) {
                    int selectedYear = mCalendar.Year();
                    int selectedMonth = mCalendar.Month() + 1;
                    int selectedDay = mCalendar.Day();

                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd", Locale.US);
                    try {
                        Date selectedDate = simpleDateFormat.parse(String.format("%04d%02d%02d", selectedYear, selectedMonth, selectedDay));

                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(new Date());
                        int currentYear = calendar.get(Calendar.YEAR);
                        int currentMonth = calendar.get(Calendar.MONTH) + 1;
                        int currentDay = calendar.get(Calendar.DAY_OF_MONTH);
                        Date currentDate = simpleDateFormat.parse(String.format("%04d%02d%02d", currentYear, currentMonth, currentDay));

                        if (selectedDate.getTime() <= currentDate.getTime()) {
                            mPlay.setEnabled(true);
                        }
                        else {
                            mPlay.setEnabled(false);
                        }

                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
//        if (mHasNotification) {
//            mHasNotification = false;
//            onNotificationConfirm(getIntent(), this, MainActivity.class);
//        }
    }

    @Override
    public void onDestroy() {
        if (!m_isForEventPlayback) {
            m_disposables.clear();
            this.mBackgroundHandler.removeCallbacks(this.mRetrieveRecordList);
            this.mBackgroundHandler.removeCallbacks(this.mGetRecordsOfMonthRunnable);
            this.mBackgroundHandler.removeCallbacks(this.mGetRecordsOfDayRunnable);
//        this.mGetRecordsOfMonthMaybe.unsubscribeOn(Schedulers.io());
//        this.mGetRecordsOfDayMaybe.unsubscribeOn(Schedulers.io());
//        Schedulers.io().shutdown();
            if (mType == TimeSearch_Play) {
                if (mRecordList != null)
                    mRecordList.release();
                mRecordList = null;
            }
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (!m_isForEventPlayback) {
            if (!this.mCalendar.isGotDayData || !this.mCalendar.isGotMonthData) {
                return;
            }

            // do nothing. force user back with home button
            this.mBackgroundHandler.removeCallbacks(this.mRetrieveRecordList);
            this.mBackgroundHandler.removeCallbacks(this.mGetRecordsOfMonthRunnable);
            this.mBackgroundHandler.removeCallbacks(this.mGetRecordsOfDayRunnable);
//        this.mGetRecordsOfMonthMaybe.unsubscribeOn(Schedulers.io());
//        this.mGetRecordsOfDayMaybe.unsubscribeOn(Schedulers.io());
//        Schedulers.io().shutdown();
            if (mType == TimeSearch_Play) {
                if (mRecordList != null)
                    mRecordList.release();
                mRecordList = null;
            }
        }

        super.onBackPressed();
    }

    private void Initialize() {
        mCalendar = findViewById(R.id.calendar);
        mClock = findViewById(R.id.clock);

        View back = findViewById(R.id.button_back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                if (mType == TimeSearchActivity.TimeSearch_LogTypes) {
//                    Intent intent = new Intent();
//                    Calendar c = Calendar.getInstance();
//                    c.set(mCalendar.Year(), mCalendar.Month(), mCalendar.Day(),
//                            mClock.getHour(), mClock.getMin());
////                    intent.putExtra(LogSearchActivity.TIMESET, c.getTimeInMillis());
////                    intent.setClass(v.getContext(), LogSearchActivity.class);
//                    setResult(Activity.RESULT_OK, intent);
//                }

                if (!TimeSearchActivity.this.mCalendar.isGotDayData || !TimeSearchActivity.this.mCalendar.isGotMonthData) {
                    return;
                }

                if (TimeSearchActivity.this.mBackgroundHandler != null)
                {
                    TimeSearchActivity.this.mBackgroundHandler.removeCallbacks(TimeSearchActivity.this.mRetrieveRecordList);
                    TimeSearchActivity.this.mBackgroundHandler.removeCallbacks(TimeSearchActivity.this.mGetRecordsOfMonthRunnable);
                    TimeSearchActivity.this.mBackgroundHandler.removeCallbacks(TimeSearchActivity.this.mGetRecordsOfDayRunnable);
                }

                if (mType == TimeSearch_Play) {
                    if (mRecordList != null)
                        mRecordList.release();
                    mRecordList = null;
                }

                finish();
            }
        });

        mPlay = findViewById(R.id.button_play);
        mPlay.setVisibility(mType == TimeSearch_Play ? View.VISIBLE : View.INVISIBLE);
        mPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TimeSearchActivity.this.mCalendar.isGotDayData || !TimeSearchActivity.this.mCalendar.isGotMonthData) {
                    return;
                }

                mPeer = mApp.getPeer();
                if (mPeer == null) {
                    Log.e(TAG, "get app peer =_=");
                    return;
                }

                Intent intent = new Intent();
                Bundle bundle = new Bundle();
                bundle.putInt(Meta.PLAY_DATETIME_YEAR, mCalendar.Year());
                bundle.putInt(Meta.PLAY_DATETIME_MONTH, mCalendar.Month());
                bundle.putInt(Meta.PLAY_DATETIME_DAY, mCalendar.Day());
                bundle.putInt(Meta.PLAY_DATETIME_HOUR, mClock.getHour());
                bundle.putInt(Meta.PLAY_DATETIME_MINUTE, mClock.getMin());
                bundle.putInt(Meta.PLAY_DATETIME_SENCOND, 0);
                bundle.putInt(Meta.PLAY_CHANNEL, m_nChannelNum);
                bundle.putInt(Meta.PLAY_DIVIDE, m_nDivideNum);
                bundle.putInt(Meta.PLAY_VISUALID, m_nVisualIDNum);
                bundle.putBoolean(Meta.IS_FROM_START_BTN_KEY, m_isFromStartBtn);
                bundle.putBoolean(Meta.IS_FOR_EVENT_PLAYBACK, m_isForEventPlayback);
                intent.putExtras(bundle);
                setResult(Activity.RESULT_OK, intent);
                finish();
            }
        });
    }

    private void InitCalendarClock() {
//        Schedulers.io().start();
        mCalendar.setOnMonthChangedListener(new CalendarView.OnMonthChangedListener() {
            @Override
            public void onMonthChanged(CalendarView view) {
                if (!TimeSearchActivity.this.mCalendar.isGotDayData || !TimeSearchActivity.this.mCalendar.isGotMonthData) {
                    return;
                }
                mBackgroundHandler.post(mGetRecordsOfMonthRunnable);
//                asyncGetRecordsOfMonth(mCalendar.Year(), mCalendar.Month() + 1);
            }
        });
        mCalendar.invokeMonthChangedListener();
        mHandler.sendEmptyMessage(Calendar_SetTodayMark);

        mCalendar.setOnSelectedDayChangedListener(new CalendarView.OnSelectedDayChangedListener() {
            @Override
            public void onSelectedDayChanged(CalendarView view) {
                if (!TimeSearchActivity.this.mCalendar.isGotDayData || !TimeSearchActivity.this.mCalendar.isGotMonthData) {
                    return;
                }
                mBackgroundHandler.post(mGetRecordsOfDayRunnable);
//                asyncGetRecordOfDay(mCalendar.Year(), mCalendar.Month() + 1, mCalendar.Day());
            }
        });
        mCalendar.invokeSelectedDayChangedListener();

        mClock.setOnTimeChangedListener(new Clock.onTimeChangedListener() {
            @Override
            public void onTimeChanged(int hour, int minute) {
                mPlay.setEnabled(checkIfEnablingPlayButton(mClock.getRecordTime()));
            }
        });
    }

    private void InitializeAndHandleMessage() {
        mHandler = new Handler(Looper.getMainLooper(), new Handler.Callback() {
            @Override
            public boolean handleMessage(Message msg) {
                switch (msg.what) {
                    case BaseNotificationActivity.PROGRESS_SHOW: {

                        Log.i(TAG, "PROGRESS_SHOW");
                        findViewById(R.id.progressBar).setVisibility(View.VISIBLE);
                        break;
                    }

                    case BaseNotificationActivity.PROGRESS_DISMISS: {
                        Log.i(TAG, "PROGRESS_DISSMISS");
                        if (mCalendar.isGotMonthData && mCalendar.isGotDayData) {
                            findViewById(R.id.progressBar).setVisibility(View.INVISIBLE);
                        }
                        break;
                    }

                    case TimeSearch_NoRecords: {
                        Log.i(TAG, "TimeSearch_NoRecords");

                        mPlay.setEnabled(false);
                        mCalendar.setDaysEventDrawable(new Integer[0]);
                        mClock.setRecordTime(new TimeSpan[0]);
                        mClock.setNowTime();
                        break;
                    }

                    case Calendar_SelectedDayChanged: {
                        Log.i(TAG, "Calendar_SelectedDayChanged");
                        if (mType == TimeSearch_LogTypes)
                            break;

                        ITimeSpan[] value = (ITimeSpan[]) msg.obj;
                        mClock.setRecordTime(value);
                        mClock.setNowTime();
                        mPlay.setEnabled(checkIfEnablingPlayButton(value));
                        break;
                    }

                    case Calendar_MonthChanged: {
                        Log.i(TAG, "Calendar_MonthChanged");
                        if (mType == TimeSearch_LogTypes)
                            break;

                        Integer[] value = (Integer[]) msg.obj;
                        mCalendar.setDaysEventDrawable(value);
//                        mPlay.setEnabled(value.length != 0);
                        break;
                    }

                    case Calendar_SetTodayMark: {
                        Log.i(TAG, "Calendar_SetTodayMark");

                        // to set mark for today at beginning
                        mCalendar.setDayMark(mCalendar.Year(), mCalendar.Month(), mCalendar.Day());
                        break;
                    }
                }
                return true;
            }
        });
    }

    private boolean checkIfEnablingPlayButton(ITimeSpan[] valueOfTimes) {
        if (valueOfTimes != null) {
            for (ITimeSpan iTimeSpan : valueOfTimes) {
                if (iTimeSpan.getHours() == mClock.getHour()
                        && iTimeSpan.getMinutes() == mClock.getMin()) {
                    return true;
                }
            }
        }

        return false;
    }

    //////////////////////////////////////////////////////////////

    @Override
    public void doNotification(Intent intent) {
//        Bundle data = intent.getExtras();
//        if (data != null) {
//            Intent notify = new Intent(this, MainActivity.class);
//            notify.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
//            data.putString(DisplayActivity.NotificationSender, getComponentName().getShortClassName());
//            notify.putExtras(data);
//            startActivity(notify);
//        }
    }

    private void asyncGetRecordsOfMonth(final int year, final int month) {
        HandlerThread handlerThread = new HandlerThread("asyncGetRecordsOfMonth");
        handlerThread.start();
        this.mGetRecordsOfMonthMaybe = Maybe.create(new MaybeOnSubscribe<Integer[]>() {
            @Override
            public void subscribe(@NonNull MaybeEmitter<Integer[]> e) throws Exception {
                Log.i(TAG, "[asyncGetRecordsOfMonth]");
                if (mType != TimeSearch_Play)
                    throw new Exception("asyncGetRecordsOfMonth: time search is not for play");

                int[] result = mRecordList.getRecordedDaysOfMonth(year, month);
                if (result != null && result.length != 0) {
                    Integer[] value = new Integer[result.length];
                    for (int i = 0; i < result.length; i++) {
                        value[i] = result[i];
//                        Log.i(TAG, "[asyncGetRecordsOfMonth] day= " + result[i]);
                    }

                    e.onSuccess(value);
                } else {
                    e.onComplete();
                }
            }

        });

        this.mGetRecordsOfMonthMaybe.observeOn(AndroidSchedulers.from(handlerThread.getLooper()))
                .subscribeOn(Schedulers.io())
                .subscribe(new MaybeObserver<Integer[]>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_SHOW);
                        m_disposables.add(d);
                    }

                    @Override
                    public void onSuccess(Integer[] value) {
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);

                        Message msg = Message.obtain();
                        msg.what = Calendar_MonthChanged;
                        msg.obj = value;
                        mHandler.sendMessage(msg);
                    }

                    @Override
                    public void onComplete() {
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);
                        mHandler.sendEmptyMessage(TimeSearch_NoRecords);
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.e(TAG, "[onError] " + e.getMessage());
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);
                    }
                });
    }

    private void asyncGetRecordOfDay(final int year, final int month, final int day) {
        HandlerThread handlerThread = new HandlerThread("asyncGetRecordOfDay");
        handlerThread.start();
        this.mGetRecordsOfDayMaybe = Maybe.create(new MaybeOnSubscribe<TimeSpan[]>() {
            @Override
            public void subscribe(@NonNull MaybeEmitter<TimeSpan[]> e) throws Exception {
                if (TimeSearchActivity.this.isFinishing()) {
                    return;
                }

                if (mType != TimeSearch_Play)
                    throw new Exception("asyncGetRecordOfDay: time search is not for play");

                if (mRecordList == null) {
                    throw new NullPointerException("asyncGetRecordOfDay: mRecordList is NULL");
                }

                TimeSpan[] span = mRecordList.getRecordedMinutesOfDay(year, month, day);
                if (span != null && span.length != 0)
                    e.onSuccess(span);
                else
                    e.onComplete();
            }

        });
        this.mGetRecordsOfDayMaybe.observeOn(AndroidSchedulers.from(handlerThread.getLooper()))
                .subscribeOn(Schedulers.io())
                .subscribe(new MaybeObserver<TimeSpan[]>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_SHOW);
                        m_disposables.add(d);
                    }

                    @Override
                    public void onSuccess(TimeSpan[] value) {
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);

                        Message msg = Message.obtain();
                        msg.what = TimeSearchActivity.Calendar_SelectedDayChanged;
                        msg.obj = value;
                        mHandler.sendMessage(msg);
                    }

                    @Override
                    public void onComplete() {
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);
                        mHandler.sendEmptyMessage(TimeSearchActivity.TimeSearch_NoRecords);
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.e(TAG, "[onError] " + e.getMessage());
                        mHandler.sendEmptyMessage(BaseNotificationActivity.PROGRESS_DISMISS);
                    }
                });
    }

}
