package com.icatchinc.dvr.Services;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.icatchinc.dvr.Apis.ApiHandler;
import com.icatchinc.dvr.Beans.CustomAd;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SQLite.DBHandler;
import com.icatchinc.dvr.Utilities;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import androidx.core.app.NotificationCompat;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;


public class RunTimeService extends BaseService {
    private static final String TAG = RunTimeService.class.getSimpleName();
    private static RunTimeService self;

    public static boolean IsExecutingAllSchedule = false;
    public static boolean IsOtherCommandsWorking = false;

    private CountDownTimer mCountDownTimerForCheckingAccessibility = null;
    private CountDownTimer mCountDownTimerForReboot = null;

    public SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd_HH:mm:ss", Locale.ENGLISH);

    private WorkerHandler mWorkerHandler;
    private DBHandler mDBHandler = DBHandler.Instance();

    public static RunTimeService getInstance() {
        return self;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        self = this;

        if (this.mWorkerHandler == null) {
            HandlerThread handlerThread = new HandlerThread("FloatingWindow");
            handlerThread.start();
            this.mWorkerHandler = new WorkerHandler(RunTimeService.this, handlerThread.getLooper());
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try
        {
            unregisterReceiver(myFloatingWindowReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
        finally
        {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(Meta.CHECK_AD_LATEST_UPDATE_DATE_ACTION);
//            intentFilter.addAction(Meta.START_CHECKING_ACCESSIBILITY_ACTION);
//            intentFilter.addAction(Meta.DISABLE_REBOOT_COUNTDOWN_ACTION);
//            intentFilter.addAction(Meta.STOP_CHECKING_ACCESSIBILITY_ACTION);
//            intentFilter.addAction(Meta.PAUSE_ALL_SCHEDULE_ACTION);
//            intentFilter.addAction(Meta.EXECUTE_ALL_SCHEDULE_ACTION);
            //registerReceiver(myFloatingWindowReceiver, intentFilter);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                try {
                    registerReceiver( myFloatingWindowReceiver, intentFilter, Context.RECEIVER_EXPORTED );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString());
                }
            } else {
                try {
                    registerReceiver( myFloatingWindowReceiver, intentFilter );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString());
                }
            }
        }

        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
//                case Meta.GO_TO_ACCESSIBILITY_SETTING_ACTION:
//                    Intent intent2 = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
//                    intent2.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent2);
//                    break;
            }
        }
        else {
            if (this.mWorkerHandler == null) {
                HandlerThread handlerThread = new HandlerThread("FloatingWindow");
                handlerThread.start();
                this.mWorkerHandler = new WorkerHandler(RunTimeService.this, handlerThread.getLooper());
            }

//            FloatingWindow.IsExecutingAllSchedule = Utilities.getBoolForWhetherExecutingAllSchedule(this);

//            if (FloatingWindow.IsExecutingAllSchedule) {
                this.mWorkerHandler.post(this.currentTimeRunnable);
                this.requestAfterSec(5);
//            }
        }

        return START_STICKY;
    }

    private final BroadcastReceiver myFloatingWindowReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getAction() != null) {
                switch (intent.getAction()) {
                    case Meta.CHECK_AD_LATEST_UPDATE_DATE_ACTION:
                        boolean needUsingRandom = intent.getBooleanExtra(Meta.NEED_USING_RANDOM_KEY, false);
                        RunTimeService.this.checkAdLatestUpdateDate(needUsingRandom);
                        break;
                }
            }
        }
    };

    private void stopForegroundService()
    {
        Log.e(TAG, "Stop foreground service.");

        // Stop foreground service and remove the notification.
        stopForeground(true);

        // Stop the foreground service.
        stopSelf();
    }

    @Override
    public void onDestroy() {
//        this.stopCheckingAccessibility();
        try
        {
            unregisterReceiver(myFloatingWindowReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }

        self = null;
        super.onDestroy();
    }

    private void requestAfterSec(int second) {
        this.mWorkerHandler.postDelayed(this.currentTimeRunnable, second * 1000);
    }

    private Runnable currentTimeRunnable = new Runnable()
    {
        @Override
        public void run() {
            if (mWorkerHandler == null) {
                return;
            }

            long currentTime = new Date().getTime();

            String[] nowInStringArray = simpleDateFormat.format(new Date(currentTime)).split("_");
            String[] hmsInStringArray = nowInStringArray[1].split(":");
            int secondInHMSInStringArray = Integer.parseInt(hmsInStringArray[2]);

            Intent intent = new Intent(Meta.NOTIFY_CURRENT_TIME_ACTION);
            intent.putExtra(Meta.CURRENT_DATE_KEY, nowInStringArray[0]);
            intent.putExtra(Meta.CURRENT_TIME_KEY, nowInStringArray[1]);
            sendBroadcast(intent);

            //凌晨00
            if ("00".equals(hmsInStringArray[0]) && "00".equals(hmsInStringArray[1]) && secondInHMSInStringArray < 5) {
//                Intent intent = new Intent();
//                intent.setClassName(Meta.DAILY_TASK_FOR_ACENEWS_PACKAGE_NAME, Meta.DAILY_TASK_FOR_ACENEWS_PACKAGE_NAME + Meta.DAILY_TASK_FOR_ACENEWS_RECEIVER_PATH_AND_NAME);
//                intent.setAction(Meta.RESET_ALL_DAILY_TASK_NUMBER_ACTION);
//                sendBroadcast(intent);
                mWorkerHandler.obtainMessage(Meta.CHECK_AD_LATEST_UPDATE_DATE_MESSAGE, currentTime).sendToTarget();
            }

            mWorkerHandler.removeCallbacks(currentTimeRunnable);

            if (!RunTimeService.IsExecutingAllSchedule) {
                requestAfterSec(5);
                return;
            }

            if (RunTimeService.IsOtherCommandsWorking) {
                requestAfterSec(5);
                return;
            }

            requestAfterSec(5);
        }
    };

    private void checkAdLatestUpdateDate(boolean needUsingRandom) {
        boolean needToGetAds = false;

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.ENGLISH);
        String lastAdUpdateDate = Utilities.getLastAdUpdateDate(RunTimeService.this);

        String nowInString = simpleDateFormat.format(new Date());
        try {
            if (!lastAdUpdateDate.isEmpty()) {
                Date lastAdUpdateDateInDate = simpleDateFormat.parse(lastAdUpdateDate);

                Date nowInDate = simpleDateFormat.parse(nowInString);

                if (lastAdUpdateDateInDate.getTime() < nowInDate.getTime()) {
                    needToGetAds = true;
                    Utilities.saveLastAdUpdateDate(RunTimeService.this, nowInString);
                }
            }
            else {
                needToGetAds = true;
                Utilities.saveLastAdUpdateDate(RunTimeService.this, nowInString);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (needToGetAds) {
            RunTimeService.this.getAds(needUsingRandom);
        }
        else {
            Intent intent = new Intent(Meta.UPDATE_CUSTOM_AD_ACTION);
            sendBroadcast(intent);
        }
    }

    private void getAds(boolean needUsingRandom) {
        String[] nowInStringArray = simpleDateFormat.format(new Date()).split("_");
        String[] hmsInStringArray = nowInStringArray[1].split(":");
        int minute = Integer.parseInt(hmsInStringArray[1]);

        int random = 0;
        if (needUsingRandom || ("00".equals(hmsInStringArray[0]) && minute <= 30)) {
            random = ThreadLocalRandom.current().nextInt(60, 1800);
        }

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                ApiHandler.getAds(new Callback() {
                    @Override
                    public void onFailure(@NotNull Call call, @NotNull IOException e) {
                        Intent intent = new Intent(Meta.UPDATE_CUSTOM_AD_ACTION);
                        sendBroadcast(intent);
                    }

                    @Override
                    public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                        if (response.isSuccessful()) {
                            DBHandler.Instance().deleteCustomAd(RunTimeService.this, null);

                            if (response.body() != null) {
                                Gson gson = new Gson();
                                JsonArray allAds = gson.fromJson(response.body().charStream(), JsonArray.class);
                                if (allAds != null && allAds.size() > 0) {
                                    for (int i = 0; i < allAds.size(); i++) {
                                        if (allAds.get(i).isJsonObject()) {
                                            String adId = "";
                                            JsonObject theAd = allAds.get(i).getAsJsonObject();
                                            if (theAd.get("id") != null
                                                    && !theAd.get("id").isJsonNull()) {
                                                adId = theAd.get("id").getAsString();
                                            }

                                            String image_url = "";
                                            if (theAd.get("image_url") != null
                                                    && !theAd.get("image_url").isJsonNull()) {
                                                image_url = theAd.get("image_url").getAsString();
                                            }

                                            String click_url = "";
                                            if (theAd.get("click_url") != null
                                                    && !theAd.get("click_url").isJsonNull()) {
                                                click_url = theAd.get("click_url").getAsString();
                                            }

                                            String upload_date = "";
                                            if (theAd.get("upload_date") != null
                                                    && !theAd.get("upload_date").isJsonNull()) {
                                                upload_date = theAd.get("upload_date").getAsString();
                                            }

                                            if (!adId.isEmpty() && !image_url.isEmpty() && !upload_date.isEmpty()) {
                                                DBHandler.Instance().addCustomAd(RunTimeService.this, adId, click_url, image_url, upload_date);
                                            }
                                        }
                                    }
                                }
                            }

//                            sendTestNotification();

                            Intent intent = new Intent(Meta.UPDATE_CUSTOM_AD_ACTION);
                            intent.putExtra(Meta.HAS_GOTTEN_ADS_FROM_SERVER_KEY, true);
                            sendBroadcast(intent);
                        }
                        else {
                            Intent intent = new Intent(Meta.UPDATE_CUSTOM_AD_ACTION);
                            sendBroadcast(intent);
                        }
                    }
                });
            }
        }, random * 1000/*0*/);
    }

    private void sendTestNotification() {
        Random r = new Random();
        int notifyId = r.nextInt(800000);
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "swiftconnection_nc_id");
        builder.setContentTitle("Test Get Ads Title");

        List<CustomAd> allAds = DBHandler.Instance().getCustomAds(this);

        builder.setContentText(String.format(Locale.US, "Test Get Ads Message %d, imgUrl = %s", allAds.size(), allAds.get(0).image_url));
        builder.setSmallIcon(R.drawable.ic_launcher_actionbar);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                NotificationChannel channel = new NotificationChannel("swiftconnection_nc_id",
                        "swiftconnection_nc_name",
                        NotificationManager.IMPORTANCE_DEFAULT);
                channel.setDescription("Channel description");
                channel.enableVibration(true);
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(channel);
                }
            } catch (NullPointerException e) {
                e.printStackTrace();
                Log.e(TAG, "[initNotificationChannel] ERROR: " + e.getMessage());
            }
        }

        android.app.Notification n = builder.build();
        if (notificationManager != null) {
            notificationManager.notify(notifyId, n);
        }
    }

    private static class WorkerHandler extends Handler
    {
        private WeakReference<RunTimeService> mFloatingWindow;

        WorkerHandler(RunTimeService runTimeService, Looper looper) {
            super(looper);
            mFloatingWindow = new WeakReference<>(runTimeService);
        }

        @Override
        public void handleMessage(Message msg)
        {
            super.handleMessage(msg);
//            if (!RunTimeService.IsExecutingAllSchedule) {
//                return;
//            }
//
//            if (RunTimeService.IsOtherCommandsWorking) {
//                return;
//            }

            final RunTimeService runTimeService = mFloatingWindow.get();
            if (runTimeService == null) return;
            switch (msg.what) {
                case Meta.CHECK_AD_LATEST_UPDATE_DATE_MESSAGE: {
                    runTimeService.checkAdLatestUpdateDate(true);
                    break;
                }
            }
        }
    }
}



