package remotedvr.swiftconnection.dvr;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.icatchinc.dvr.library.R;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import io.reactivex.Maybe;
import io.reactivex.MaybeEmitter;
import io.reactivex.MaybeObserver;
import io.reactivex.MaybeOnSubscribe;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.annotations.NonNull;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import remotedvr.swiftconnection.Native.BaseNotificationActivity;
import remotedvr.swiftconnection.Native.DisplayActivity;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList;
import remotedvr.swiftconnection.Native.PeerSDK.Type.ITimeSpan;
import remotedvr.swiftconnection.Native.PeerSDK.Type.TimeSpan;
import remotedvr.swiftconnection.widget.Calendar.CalendarView;
import remotedvr.swiftconnection.widget.Calendar.CalendarView.OnMonthChangedListener;
import remotedvr.swiftconnection.widget.Calendar.CalendarView.OnSelectedDayChangedListener;
import remotedvr.swiftconnection.widget.Clock;

public class BackupTimeCalendarActivity extends BaseNotificationActivity {

    public static final String TAG = "__BTCalendarActivity__";

    protected PeerRecordList mRecordList;

    protected CalendarView mCalendar;
    protected Clock mClock;
    protected long mTime;
    protected int mTimeSetId;
    Handler mHandler;

    protected static final int Calendar_SelectedDayChanged = 0x0010;
    protected static final int Calendar_MonthChanged = 0x0011;
    protected static final int Calendar_SetTodayMark = 0x0012;

    protected static final int TimeSearch_NoRecords = 0x00c1;

    private CompositeDisposable m_disposables = new CompositeDisposable();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.page_backup_time_calendar);

        DVRApplication app = (DVRApplication) getApplication();

        if (app.getPeer() == null) {
            Log.e(TAG, "get app peer =_=");
            return;
        }

        if (mRecordList == null) {
            mRecordList = new PeerRecordList();
            app.getPeer().createRecordList(mRecordList);
        }

        long[] value = getIntent().getLongArrayExtra(BackupActivity.TIMESET);
        mTimeSetId = (int) value[0];
        mTime = value[1];

        switch (mTimeSetId) {
            case BackupActivity.TIMESET_START_ID:
                ((TextView) findViewById(R.id.text_title)).setText(R.string.startTime);
                break;
            case BackupActivity.TIMESET_END_ID:
                ((TextView) findViewById(R.id.text_title)).setText(R.string.endTime);
                break;
            default:
                break;
        }

        InitializeAndHandleMessage();
        Initialize();

        InitCalendarClock();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (mHasNotification) {
            mHasNotification = false;
            onNotificationConfirm(getIntent(), this, RemoteDVRActivity.class);
        }
    }

    @Override
    public void onDestroy() {
        m_disposables.clear();

        if (mRecordList != null)
            mRecordList.release();
        mRecordList = null;

        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        goBack();
    }

    protected void goBack() {
        Calendar c = Calendar.getInstance();
        c.set(mCalendar.Year(), mCalendar.Month(), mCalendar.Day(),
                mClock.getHour(), mClock.getMin(), 0 /*second*/);

        Intent intent = new Intent();
        long[] value = new long[2];
        value[0] = mTimeSetId;
        value[1] = c.getTimeInMillis();
        intent.putExtra(BackupActivity.TIMESET, value);
        setResult(RESULT_OK, intent);
        finish();
    }

    private void Initialize() {
        mCalendar = findViewById(R.id.calendar);
        mClock = findViewById(R.id.clock);

        View back = findViewById(R.id.button_back);
        back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                goBack();
            }
        });

    }

    private void InitCalendarClock() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(mTime);
        Log.d(TAG, "[InitCalendarClock] " + TimeInMillisToString(mTime));
        mCalendar.SetDate(c);
        mClock.setTime(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));

        mCalendar.setOnMonthChangedListener(new OnMonthChangedListener() {

            @Override
            public void onMonthChanged(CalendarView view) {
                Log.d(TAG, "[onMonthChanged] " + mCalendar.Year()
                        + "-" + mCalendar.Month() + 1);
                asyncGetRecordsOfMonth(mCalendar.Year(), mCalendar.Month() + 1);
            }
        });
        mCalendar.invokeMonthChangedListener();
        mHandler.sendEmptyMessage(Calendar_SetTodayMark);

        mCalendar.setOnSelectedDayChangedListener(new OnSelectedDayChangedListener() {

            @Override
            public void onSelectedDayChanged(CalendarView view) {
                Log.d(TAG, "[onMonthChanged] " + mCalendar.Year()
                        + "-" + mCalendar.Month() + 1
                        + "-" + mCalendar.Day());
                asyncGetRecordOfDay(mCalendar.Year(), mCalendar.Month() + 1, mCalendar.Day());
            }
        });
        mCalendar.invokeSelectedDayChangedListener();
    }

    private void InitializeAndHandleMessage() {

        mHandler = new Handler(new Handler.Callback() {
            @Override
            public boolean handleMessage(Message msg) {
                switch (msg.what) {
                    case BaseNotificationActivity.PROGRESS_SHOW: {
                        findViewById(R.id.progressBar).setVisibility(View.VISIBLE);
                        break;
                    }

                    case BaseNotificationActivity.PROGRESS_DISMISS: {
                        findViewById(R.id.progressBar).setVisibility(View.INVISIBLE);
                        break;
                    }

                    case TimeSearch_NoRecords: {
                        mCalendar.setDaysEventDrawable(new Integer[0]);
                        mClock.setRecordTime(new TimeSpan[0]);
                        mClock.refresh();
//                        mClock.setNowTime();
                        break;
                    }

                    case Calendar_SelectedDayChanged: {
                        ITimeSpan[] value = (ITimeSpan[]) msg.obj;
                        mClock.setRecordTime(value);
                        mClock.refresh();
                        break;
                    }

                    case Calendar_MonthChanged: {
                        Integer[] value = (Integer[]) msg.obj;
                        mCalendar.setDaysEventDrawable(value);
                        break;
                    }


                    case Calendar_SetTodayMark: {
                        // to set mark for today at beginning
                        mCalendar.setDayMark(mCalendar.Year(), mCalendar.Month(), mCalendar.Day());
                        break;
                    }
                }
                return true;
            }
        });
    }

    //////////////////////////////////////////////////////////////

    @Override
    public void doNotification(Intent intent) {

        Intent notify = new Intent(this, RemoteDVRActivity.class);
        Bundle data = intent.getExtras();

        notify.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        data.putString(DisplayActivity.NotificationSender, getComponentName().getShortClassName());
        notify.putExtras(data);
        startActivity(notify);
    }

    private void asyncGetRecordsOfMonth(final int year, final int month) {
        Maybe.create(new MaybeOnSubscribe<Integer[]>() {
            @Override
            public void subscribe(@NonNull MaybeEmitter<Integer[]> e) throws Exception {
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

        }).observeOn(AndroidSchedulers.mainThread())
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
                        mHandler.sendEmptyMessage(PROGRESS_DISMISS);
                        mHandler.sendEmptyMessage(TimeSearch_NoRecords);
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.e(TAG, "[onError] " + e.getMessage());
                        mHandler.sendEmptyMessage(PROGRESS_DISMISS);
                    }
                });
    }

    private void asyncGetRecordOfDay(final int year, final int month, final int day) {
        Maybe.create(new MaybeOnSubscribe<TimeSpan[]>() {
            @Override
            public void subscribe(@NonNull MaybeEmitter<TimeSpan[]> e) throws Exception {
                if (mRecordList == null)
                    throw new NullPointerException("asyncGetRecordOfDay: mRecordList is NULL");

                TimeSpan[] span = mRecordList.getRecordedMinutesOfDay(year, month, day);
                if (span != null && span.length != 0)
                    e.onSuccess(span);
                else
                    e.onComplete();
            }

        }).observeOn(AndroidSchedulers.mainThread())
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

    protected String TimeInMillisToString(long millis) {
        //Andi016- remove deprecated
        //SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        //Andi016+ remove deprecated
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd_HHmmss",java.util.Locale.getDefault());
        Date date = new Date(millis);
        return df.format(date);
    }

}
