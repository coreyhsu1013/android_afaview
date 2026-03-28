package com.icatchinc.dvr.Services;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.annotation.TargetApi;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.webkit.WebView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.LoadAdError;
import com.icatchinc.dvr.AdUtil;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.Utilities;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ThreadLocalRandom;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MyAccessibilityService extends AccessibilityService {
    private static final String TAG = MyAccessibilityService.class.getSimpleName();

    enum ExecutingMode {
        User(0),
        Machine(1);

        private int value;

        ExecutingMode(int value) {
            this.value = value;
        }

        static ExecutingMode valueOf(int mode) {
            switch (mode) {
                case 1:
                    return ExecutingMode.Machine;
                default:
                    return ExecutingMode.User;
            }
        }
    }

    String ss;
    public static String mCurrentPkg = "";
    private AccessibilityNodeInfo mCurrentNodeInfo;

    private List<String> mExecutingButtons = new ArrayList<>();
    private List<String> mExecutingSecondButtons = new ArrayList<>();

    private CountDownTimer mShowAdTimer = null;
    private Timer mTimerForClosingAd = null;
    private ExecutingMode mCurrentExecutingMode = ExecutingMode.User;
    private long mFirstTimeToShow = 90 /*20*/ * 1000;
    private long mEveryTimeToShow = 30 * 60 /*20*/ * 1000;
    private boolean hasShowRemainingSecond = false;
    private boolean hasShowedAd = false;
    private boolean isFirstTimeToShowAd = true;

    @Override
    public void onCreate() {
        super.onCreate();

        this.mCurrentExecutingMode = ExecutingMode.valueOf(Utilities.getExecutingMode(this));
        switch (this.mCurrentExecutingMode) {
            case User:
                this.mFirstTimeToShow = 90 * 1000;
                this.mEveryTimeToShow = 30 * 60 * 1000;
                break;
            case Machine:
                this.mFirstTimeToShow = 60 * 1000;
                this.mEveryTimeToShow = 2 * 60 * 1000;
                break;
        }

        try
        {
            unregisterReceiver(myAccessibilityReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
        finally
        {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(Meta.HANDLE_GLOBAL_ACTION_BACK);
            intentFilter.addAction(Meta.HANDLE_APP_ON_BACKGROUND);
            intentFilter.addAction(Meta.HANDLE_APP_ON_FOREGROUND);
            intentFilter.addAction(Meta.UPDATE_AD_EXECUTING_MODE);
            registerReceiver(myAccessibilityReceiver, intentFilter);
        }

        this.isFirstTimeToShowAd = true;
    }

    private final BroadcastReceiver myAccessibilityReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getAction() != null) {
                switch (intent.getAction()) {
                    case Meta.HANDLE_GLOBAL_ACTION_BACK:
                        MyAccessibilityService.this.performBackClick();
                        break;
                    case Meta.HANDLE_APP_ON_BACKGROUND:
                        if (MyAccessibilityService.this.mShowAdTimer != null) {
                            MyAccessibilityService.this.mShowAdTimer.cancel();
                            MyAccessibilityService.this.mShowAdTimer = null;
                        }

                        if (MyAccessibilityService.this.mTimerForClosingAd != null) {
                            MyAccessibilityService.this.mTimerForClosingAd.cancel();
                            MyAccessibilityService.this.mTimerForClosingAd = null;
                        }
                        break;
                    case Meta.HANDLE_APP_ON_FOREGROUND:
                        if (!MyAccessibilityService.this.hasShowedAd) {
                            if (MyAccessibilityService.this.mShowAdTimer != null) {
                                MyAccessibilityService.this.mShowAdTimer.cancel();
                                MyAccessibilityService.this.mShowAdTimer = null;
                            }

                            if (MyAccessibilityService.this.mTimerForClosingAd != null) {
                                MyAccessibilityService.this.mTimerForClosingAd.cancel();
                                MyAccessibilityService.this.mTimerForClosingAd = null;
                            }

                            long startTime;
                            if (MyAccessibilityService.this.isFirstTimeToShowAd) {
                                startTime = MyAccessibilityService.this.mFirstTimeToShow;
                            } else {
                                startTime = MyAccessibilityService.this.mEveryTimeToShow;
                            }
                            MyAccessibilityService.this.startToShowAd(startTime);
                        }
                        break;
                    case Meta.UPDATE_AD_EXECUTING_MODE:
                        MyAccessibilityService.this.mCurrentExecutingMode = ExecutingMode.valueOf(intent.getIntExtra(Meta.EXECUTING_MODE_KEY, 0));
                        switch (MyAccessibilityService.this.mCurrentExecutingMode) {
                            case User:
                                MyAccessibilityService.this.mFirstTimeToShow = 90 * 1000;
                                MyAccessibilityService.this.mEveryTimeToShow = 30 * 60 * 1000;
                                break;
                            case Machine:
                                MyAccessibilityService.this.mFirstTimeToShow = 60 * 1000;
                                MyAccessibilityService.this.mEveryTimeToShow = 2 * 60 * 1000;
                                break;
                        }
                        break;
                }
            }
        }
    };

    @Override
    public void onDestroy() {
        if (MyAccessibilityService.this.mShowAdTimer != null) {
            MyAccessibilityService.this.mShowAdTimer.cancel();
            MyAccessibilityService.this.mShowAdTimer = null;
        }

        if (MyAccessibilityService.this.mTimerForClosingAd != null) {
            MyAccessibilityService.this.mTimerForClosingAd.cancel();
            MyAccessibilityService.this.mTimerForClosingAd = null;
        }

        MyAccessibilityService.this.hasShowedAd = false;
        MyAccessibilityService.this.hasShowRemainingSecond = false;
        MyAccessibilityService.this.isFirstTimeToShowAd = false;

        try
        {
            unregisterReceiver(myAccessibilityReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }

        super.onDestroy();
    }

    /**
     * Check当前辅助服务是否启用
     *
     * @param serviceName serviceName
     * @return 是否启用
     */
//    private boolean checkAccessibilityEnabled(String serviceName) {
//        List<AccessibilityServiceInfo> accessibilityServices =
//                mAccessibilityManager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC);
//        for (AccessibilityServiceInfo info : accessibilityServices) {
//            if (info.getId().equals(serviceName)) {
//                return true;
//            }
//        }
//        return false;
//    }

    /**
     * 前往开启辅助服务界面
     */
//    public void goAccess() {
//        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        mContext.startActivity(intent);
//    }

    /**
     * 模拟点击事件
     *
     * @param nodeInfo nodeInfo
     */
    public void performViewClick(AccessibilityNodeInfo nodeInfo, String textOfButton, WorkerHandler workerHandler) {
        this.performViewClick(nodeInfo, null, textOfButton, workerHandler);
    }

    /**
     * 模拟点击事件
     *
     * @param nodeInfo nodeInfo
     */
    public void performViewClick(AccessibilityNodeInfo nodeInfo, String packageName, String textOfButton, WorkerHandler workerHandler) {
        if (nodeInfo == null) {
            return;
        }
        if (textOfButton != null) {
            if (!this.mExecutingButtons.contains(textOfButton)) {
                this.mExecutingButtons.add(textOfButton);
                while (nodeInfo != null) {
                    if (nodeInfo.isClickable()) {
                        if (packageName == null
                                || (nodeInfo.getPackageName() != null && packageName.contentEquals(nodeInfo.getPackageName()))) {
                            AccessibilityNodeInfo finalNodeInfo = nodeInfo;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    finalNodeInfo.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                                }
                            }, 1500);
                            break;
                        }
                    }
                    nodeInfo = nodeInfo.getParent();
                }

                workerHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mExecutingButtons.remove(textOfButton);
                    }
                }, 5000);
            }
        }
    }

    /**
     * 模拟返回操作
     */
    public void performBackClick() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
    }

    /**
     * 模拟下滑操作
     */
    public void performScrollBackward() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        performGlobalAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
    }

    /**
     * 模拟上滑操作
     */
    public void performScrollForward() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        performGlobalAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
    }

    /**
     * 查找对应文本的View
     *
     * @param text text
     * @return View
     */
    public AccessibilityNodeInfo findViewByText(String text) {
        return findViewByText(text, false);
    }

    /**
     * 查找对应文本的View
     *
     * @param text      text
     * @param clickable 该View是否可以点击
     * @return View
     */
    public AccessibilityNodeInfo findViewByText(String text, boolean clickable) {
        AccessibilityNodeInfo accessibilityNodeInfo = getRootInActiveWindow();
        if (accessibilityNodeInfo == null) {
            return null;
        }
        List<AccessibilityNodeInfo> nodeInfoList = accessibilityNodeInfo.findAccessibilityNodeInfosByText(text);
        if (nodeInfoList != null && !nodeInfoList.isEmpty()) {
            for (AccessibilityNodeInfo nodeInfo : nodeInfoList) {
                if (nodeInfo != null && (nodeInfo.isClickable() == clickable)) {
                    return nodeInfo;
                }
            }
        }
        return null;
    }

    /**
     * 查找对应文本的View
     *
     * @param text      text
     * @param clickable 该View是否可以点击
     * @return View
     */
    public AccessibilityNodeInfo findViewByText(String text, boolean clickable, String packageName, String className, boolean isMatchText) {
        AccessibilityNodeInfo accessibilityNodeInfo = getRootInActiveWindow();
        if (accessibilityNodeInfo == null) {
            return null;
        }
        List<AccessibilityNodeInfo> nodeInfoList = accessibilityNodeInfo.findAccessibilityNodeInfosByText(text);
        if (nodeInfoList != null && !nodeInfoList.isEmpty()) {
            for (AccessibilityNodeInfo nodeInfo : nodeInfoList) {
                if (nodeInfo != null && (nodeInfo.isClickable() == clickable) && (nodeInfo.getPackageName() != null && nodeInfo.getPackageName().equals(packageName))) {
                    if (className == null && !isMatchText) {
                        return nodeInfo;
                    }
                    else if (className != null && nodeInfo.getClassName() != null && className.contentEquals(nodeInfo.getClassName()) && !isMatchText) {
                        return nodeInfo;
                    }
                    else if (className != null && nodeInfo.getClassName() != null && className.contentEquals(nodeInfo.getClassName())
                            && isMatchText && (nodeInfo.getText() != null && text.contentEquals(nodeInfo.getText())
                            || (nodeInfo.getContentDescription() != null && text.contentEquals(nodeInfo.getContentDescription())))) {
                        return nodeInfo;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 查找对应ID的View
     *
     * @param id id
     * @return View
     */
    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR2)
    public AccessibilityNodeInfo findViewByID(String id) {
        AccessibilityNodeInfo accessibilityNodeInfo = getRootInActiveWindow();
        if (accessibilityNodeInfo == null) {
            return null;
        }
        List<AccessibilityNodeInfo> nodeInfoList = accessibilityNodeInfo.findAccessibilityNodeInfosByViewId(id);
        if (nodeInfoList != null && !nodeInfoList.isEmpty()) {
            for (AccessibilityNodeInfo nodeInfo : nodeInfoList) {
                if (nodeInfo != null) {
                    return nodeInfo;
                }
            }
        }
        return null;
    }

    public void clickTextViewByText(String text, WorkerHandler workerHandler) {
        AccessibilityNodeInfo accessibilityNodeInfo = getRootInActiveWindow();
        if (accessibilityNodeInfo == null) {
            return;
        }
        List<AccessibilityNodeInfo> nodeInfoList = accessibilityNodeInfo.findAccessibilityNodeInfosByText(text);
        if (nodeInfoList != null && !nodeInfoList.isEmpty()) {
            for (AccessibilityNodeInfo nodeInfo : nodeInfoList) {
                if (nodeInfo != null) {
                    performViewClick(nodeInfo, null, workerHandler);
                    break;
                }
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR2)
    public void clickTextViewByID(String id, WorkerHandler workerHandler) {
        AccessibilityNodeInfo accessibilityNodeInfo = getRootInActiveWindow();
        if (accessibilityNodeInfo == null) {
            return;
        }
        List<AccessibilityNodeInfo> nodeInfoList = accessibilityNodeInfo.findAccessibilityNodeInfosByViewId(id);
        if (nodeInfoList != null && !nodeInfoList.isEmpty()) {
            for (AccessibilityNodeInfo nodeInfo : nodeInfoList) {
                if (nodeInfo != null) {
                    performViewClick(nodeInfo, null, workerHandler);
                    break;
                }
            }
        }
    }

    /**
     * 模拟输入
     *
     * @param nodeInfo nodeInfo
     * @param text     text
     */
    public void inputText(AccessibilityNodeInfo nodeInfo, String text) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Bundle arguments = new Bundle();
            arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
            nodeInfo.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("label", text);
            clipboard.setPrimaryClip(clip);
            nodeInfo.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            nodeInfo.performAction(AccessibilityNodeInfo.ACTION_PASTE);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getClassName() != null) {
            if (event.getClassName().toString().contains(Meta.GOOGLE_ADS_CLASS_PATH)) {
                if (!this.hasShowedAd) {
                    this.hasShowedAd = true;
                    if (this.mTimerForClosingAd == null) {
                        this.mTimerForClosingAd = new Timer();
                        this.mTimerForClosingAd.schedule(new TimerTask() {
                            @Override
                            public void run() {
                                MyAccessibilityService.this.performBackClick();
                            }
                        }, 15 * 1000, 5 * 1000);
                    }
                }
            }
        }

        if (event.getPackageName() != null) {
            boolean isChangedCurrentPkg = false;
            //不等於Toast訊息
            if (event.getEventType() != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) {
                if (MyAccessibilityService.mCurrentPkg == null || !MyAccessibilityService.mCurrentPkg.equals(event.getPackageName().toString())) {
                    isChangedCurrentPkg = true;
                    MyAccessibilityService.mCurrentPkg = event.getPackageName().toString();
                }

                Log.e(TAG, "ACC::onAccessibilityEvent: Package --> " + MyAccessibilityService.mCurrentPkg);
            }

            Log.e(TAG, "ACC::onAccessibilityEvent (Event_Type) : " + event.getEventType());

//            AccessibilityNodeInfo nodeInfo = event.getSource();
//        ss = "";
//        if (nodeInfo != null) {
//            if (nodeInfo != old_info) {
//                old_info = nodeInfo;
//                x = 0;
//                y = 0;
//                goThrough(nodeInfo);
//            }
//        }

            AccessibilityNodeInfo rootNode = this.getRootInActiveWindow();
            this.mCurrentNodeInfo = rootNode;
            this.ss = "";
            if (rootNode != null) {
                this.goThrough(rootNode);
            }

            switch (event.getEventType()) {
                case AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED:
                case AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED:
                    switch (event.getPackageName().toString()) {
                        case Meta.BADVR_PACKAGE_NAME:
                            if (!this.hasShowedAd) {
                                long startTime;
                                if (this.isFirstTimeToShowAd) {
                                    startTime = MyAccessibilityService.this.mFirstTimeToShow;
                                }
                                else {
                                    startTime = MyAccessibilityService.this.mEveryTimeToShow;
                                }

                                this.startToShowAd(startTime);
                            }

                            //For RewardedAd
//                            if (this.getRootInActiveWindow() != null
//                                    && this.getRootInActiveWindow().getChildCount() > 1
//                                    && this.getRootInActiveWindow().getChild(1) != null
//                                    && WebView.class.getName().contentEquals(this.getRootInActiveWindow().getChild(1).getClassName())
//                                    && this.getRootInActiveWindow().getChild(1).getChildCount() > 0
//                                    && this.getRootInActiveWindow().getChild(1).getChild(0) != null
//                                    && WebView.class.getName().contentEquals(this.getRootInActiveWindow().getChild(1).getChild(0).getClassName())) {
//                                boolean isAbleToCloseAd = true;
//                                for (int i = 0; i < this.getRootInActiveWindow().getChild(1).getChild(0).getChildCount(); i++) {
//                                    AccessibilityNodeInfo nodeInfo = this.getRootInActiveWindow().getChild(1).getChild(0).getChild(i);
//                                    if (nodeInfo.getContentDescription() != null && nodeInfo.getContentDescription().toString().contains("剩下")) {
//                                        this.hasShowRemainingSecond = true;
//                                        isAbleToCloseAd = false;
//                                        break;
//                                    }
//                                }
//
//                                if (isAbleToCloseAd && this.hasShowRemainingSecond) {
//                                    if (!MyAccessibilityService.this.hasClosedAd) {
//                                        MyAccessibilityService.this.performBackClick();
//                                    }
//                                }
//                            }
                            break;
                    }
                    break;
                case AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED:
                    switch (event.getPackageName().toString()) {

                    }
                    break;
                default:
                    break;
            }

//            if (MyAccessibilityService.isClickingOpeningNotificationDrawer && this.mRunnableForHandlingHoneygain == null) {
//                this.mRunnableForHandlingHoneygain = new Runnable() {
//                    @Override
//                    public void run() {
//                        Toast.makeText(MyAccessibilityService.this, "handleHoneygainAction", Toast.LENGTH_LONG).show();
//                        handleHoneygainAction(getRootInActiveWindow());
//                    }
//                };
//
//                int waitingTime;
//                if (!this.isReopenHoneygain) {
//                    waitingTime = 10 * 1000;
//                }
//                else {
//                    waitingTime = 30 * 1000;
//                }
//                this.mWorkerHandlerForHoneygain.postDelayed(this.mRunnableForHandlingHoneygain, waitingTime);
//            }

//            if (MyAccessibilityService.isClickingOpeningNotificationDrawerForAAMusic && this.mRunnableForCheckingAAMusicSchedule == null) {
//                this.mRunnableForCheckingAAMusicSchedule = new Runnable() {
//                    @Override
//                    public void run() {
//                        Toast.makeText(MyAccessibilityService.this, "handleCheckingAAMusicScheduleAction", Toast.LENGTH_LONG).show();
//                        handleCheckingAAMusicAction(getRootInActiveWindow());
//                    }
//                };
//
//                this.mWorkerHandlerForAAMusic.postDelayed(this.mRunnableForCheckingAAMusicSchedule, 10 * 1000);
//            }
        }
        else {
            MyAccessibilityService.mCurrentPkg = "";
        }

        if (event.getPackageName() != null) {
            Log.e(TAG, "AccessibilityEvent: PackageName --> " + event.getPackageName().toString());
        }
        else {
            Log.e(TAG, "AccessibilityEvent: PackageName --> " + "null");
        }
    }

    private synchronized void startToShowAd(long startTime) {
        if (this.mShowAdTimer == null) {
//            long startTime = intent.getLongExtra(Meta.STARTING_AD_TIME_KEY, 60 * 60 * 1000);

            MyAccessibilityService.this.hasShowedAd = false;
            MyAccessibilityService.this.hasShowRemainingSecond = false;

            this.mShowAdTimer = new CountDownTimer(startTime, startTime) {
                @Override
                public void onTick(long l) {

                }

                @Override
                public void onFinish() {
                    this.cancel();

                    int random = ThreadLocalRandom.current().nextInt(0, 2 * 60 * 1000);

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            //InterstitialAd mInterstitialAd = new InterstitialAd(MyAccessibilityService.this);
                            AdUtil.setInterstitialAdLoadListener( new AdListener() {
                                @Override
                                public void onAdClosed() {
                                    if (MyAccessibilityService.this.mTimerForClosingAd != null) {
                                        MyAccessibilityService.this.mTimerForClosingAd.cancel();
                                        MyAccessibilityService.this.mTimerForClosingAd = null;
                                    }

                                    long startTime = MyAccessibilityService.this.mEveryTimeToShow;
                                    MyAccessibilityService.this.startToShowAd(startTime);
                                }

                                @Override
                                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                                    MyAccessibilityService.this.mShowAdTimer.start();
                                }
                                /*
                                @Override
                                public void onAdLeftApplication() {
                                }
*/
                                @Override
                                public void onAdOpened() {
                                }

                                @Override
                                public void onAdLoaded() {
                                    MyAccessibilityService.this.isFirstTimeToShowAd = false;
                                    MyAccessibilityService.this.mShowAdTimer = null;
                                    //AdUtil.showInterstitialAd( MainActivity.this, AdUtil.mInterstitialAd);
                                }

                                @Override
                                public void onAdClicked() {
                                }
                            } );
                            //InterstitialAd mInterstitialAd = AdUtil.initInterstitialAd(MyAccessibilityService.this, AdUtil.getInterstitialAdLoadCallbackListener() );
                        }
                    }, random);

//                                        RewardedAd mRewardedAd = new RewardedAd(MainActivity.this, MainActivity.this.getString(R.string.ad_id_rewarded));
//                                        AdUtil.initRewardedAd(MainActivity.this, mRewardedAd, new RewardedAdLoadCallback() {
//                                            @Override
//                                            public void onRewardedAdLoaded() {
//                                                super.onRewardedAdLoaded();
//                                                MainActivity.this.mShowAdTimer = null;
//                                                AdUtil.showRewardedAd(MainActivity.this, mRewardedAd, new RewardedAdCallback() {
//                                                    @Override
//                                                    public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
//
//                                                    }
//                                                });
//                                            }
//
//                                            @Override
//                                            public void onRewardedAdFailedToLoad(int i) {
//                                                super.onRewardedAdFailedToLoad(i);
//                                                MainActivity.this.mShowAdTimer.start();
//                                            }
//                                        });
                }
            }.start();
        }
    }

    private void goThrough(AccessibilityNodeInfo node) {
        if (node != null) {
            if ((node.getClassName() != null)) {
                ss = ss + "ClassName : " + node.getClassName().toString();
            }
            if (node.getText() != null) {
                //Log.i(TAG, "ACC::onAccessibilityEvent: rootNode info.getText() = " + info.getText());
                ss = ss + ", TEXT : " + node.getText().toString();
            }
            if ((node.isClickable())) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Click] ---------"+info.getClassName());
                ss = ss + ", [Click] ";
            }
            if (node.isCheckable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Check Box] ---------"+info.getClassName());
                if (node.isChecked()) {
                    ss = ss + ", [Check Box  - True] ";
                } else {
                    ss = ss + ", [Check Box  - False] ";
                }
            }
            if (node.isEditable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Edit Box] ----------- "+info.getClassName());
                ss = ss + ", [Edit Box] ";
            }
            if (node.isPassword()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Password] ---------"+info.getClassName());
                ss = ss + ",[Password] ";
            }
            if (node.isScrollable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Scrollable] ---------"+info.getClassName());
                ss = ss + ",[Scrollable]";
            }
            if (node.isLongClickable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Long Click] ---------"+info.getClassName());
                ss = ss + ", [Long Click] ";
            }

            if (node.getViewIdResourceName() != null) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ImageView " + info.getViewIdResourceName().toString());
                ss = ss + ", ResourceName : " + node.getViewIdResourceName();
            }

            Log.e(TAG, "ACC::onAccessibilityEvent " + ss);
            ss = "";

            if (node.getChildCount() != 0) {
                for (int i = 0; i < node.getChildCount(); i++) {
                    if (node.getChild(i) != null) {
                        ss = "ParentNode : " + node.getViewIdResourceName() + " SubNode : ";
                        goThrough(node.getChild(i));
                    }
                }
            }
        }
    }

    public AccessibilityNodeInfo getNodeForWebView(AccessibilityNodeInfo node, @NonNull String packageName, @NonNull String className, @Nullable String resourceName, @Nullable String text, @Nullable String contentDescription) {
        if (node.getChildCount() > 0
                && WebView.class.getName().contentEquals(node.getChild(0).getClassName())) {
            return this.getNodeForWebView(node.getChild(0), packageName, className, resourceName, text, contentDescription);
        }
        else {
            boolean isMatched = true;
            if (resourceName != null
                    && (node.getViewIdResourceName() == null || !resourceName.equals(node.getViewIdResourceName()))) {
                isMatched = false;
            }

            if (text != null
                    && (node.getText() == null || !text.contentEquals(node.getText()))) {
                isMatched = false;
            }

            if (contentDescription != null
                    && (node.getContentDescription() == null || !contentDescription.contentEquals(node.getContentDescription()))) {
                isMatched = false;
            }

            if (isMatched) {
                return node;
            }
            else if (node.getChildCount() > 0) {
                AccessibilityNodeInfo nodeInfoForWebView = null;
                for (int i = 0; i < node.getChildCount(); i++) {
                    AccessibilityNodeInfo subNodeInfo = node.getChild(i);
                    if (subNodeInfo.getChildCount() > 0) {
                        nodeInfoForWebView = this.getNodeForWebView(subNodeInfo, packageName, className, resourceName, text, contentDescription);
                        if (nodeInfoForWebView != null) {
                            return nodeInfoForWebView;
                        }
                        else {
                            continue;
                        }
                    }

                    if (resourceName != null && subNodeInfo.getViewIdResourceName() != null
                            && !resourceName.equals(subNodeInfo.getViewIdResourceName())) {
                        continue;
                    }

                    if (text != null && subNodeInfo.getText() != null
                            && !text.contentEquals(subNodeInfo.getText())) {
                        continue;
                    }

                    if (contentDescription != null && subNodeInfo.getContentDescription() != null
                            && !contentDescription.contentEquals(subNodeInfo.getContentDescription())) {
                        continue;
                    }

                    nodeInfoForWebView = subNodeInfo;
                    break;
                }

                return nodeInfoForWebView;
            }

            return null;
        }
    }

    public AccessibilityNodeInfo getNodeByResourceName(AccessibilityNodeInfo node, String resourceName) {
        return this.getNodeByResourceName(node, null, null, resourceName, null, null);
    }

    public AccessibilityNodeInfo getNodeByResourceName(AccessibilityNodeInfo node, String packageName, String className, String resourceName, String text, String contentDescription) {
        AccessibilityNodeInfo resultNode = null;
        if (node != null) {
            if ((node.getClassName() != null)) {
                ss = ss + "ClassName : " + node.getClassName().toString();
            }
            if (node.getText() != null) {
                //Log.i(TAG, "ACC::onAccessibilityEvent: rootNode info.getText() = " + info.getText());
                ss = ss + ", TEXT : " + node.getText().toString();
            }
            if ((node.isClickable())) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Click] ---------"+info.getClassName());
                ss = ss + ", [Click] ";
            }

            if (node.isCheckable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Check Box] ---------"+info.getClassName());
                if (node.isChecked()) {
                    ss = ss + ", [Check Box  - True] ";
                } else {
                    ss = ss + ", [Check Box  - False] ";
                }
            }
            if (node.isEditable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Edit Box] ----------- "+info.getClassName());
                ss = ss + ", [Edit Box] ";
            }
            if (node.isPassword()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Password] ---------"+info.getClassName());
                ss = ss + ",[Password] ";
            }
            if (node.isScrollable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Scrollable] ---------"+info.getClassName());
                ss = ss + ",[Scrollable]";
            }
            if (node.isLongClickable()) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ---------[Long Click] ---------"+info.getClassName());
                ss = ss + ", [Long Click] ";
            }

            if (node.getViewIdResourceName() != null) {
                //Log.i(TAG, "ACC::onAccessibilityEvent:  ImageView " + info.getViewIdResourceName().toString());
                ss = ss + " , ResourceName : " + node.getViewIdResourceName();
            }

            if (packageName != null && className != null && resourceName != null && text != null && contentDescription != null) {
                if (node.getPackageName() != null && packageName.equals(node.getPackageName().toString())
                        && node.getClassName() != null && className.equals(node.getClassName().toString())
                        && node.getViewIdResourceName() != null && resourceName.equals(node.getViewIdResourceName())
                        && node.getText() != null && text.equals(node.getText().toString())
                        && node.getContentDescription() != null && contentDescription.equals(node.getContentDescription().toString())) {
                    resultNode = node;
                }
            }
            else if (packageName != null && className != null && resourceName != null && contentDescription != null) {
                if (node.getPackageName() != null && packageName.equals(node.getPackageName().toString())
                        && node.getClassName() != null && className.equals(node.getClassName().toString())
                        && node.getViewIdResourceName() != null && resourceName.equals(node.getViewIdResourceName())
                        && node.getContentDescription() != null && contentDescription.equals(node.getContentDescription().toString())) {
                    resultNode = node;
                }
            }
            else if (packageName != null && className != null && resourceName != null && text != null) {
                if (node.getPackageName() != null && packageName.equals(node.getPackageName().toString())
                        && node.getClassName() != null && className.equals(node.getClassName().toString())
                        && node.getViewIdResourceName() != null && resourceName.equals(node.getViewIdResourceName())
                        && node.getText() != null && text.equals(node.getText().toString())) {
                    resultNode = node;
                }
            }
            else if (packageName != null && className != null && resourceName != null) {
                if (node.getPackageName() != null && packageName.equals(node.getPackageName().toString())
                        && node.getClassName() != null && className.equals(node.getClassName().toString())
                        && node.getViewIdResourceName() != null && resourceName.equals(node.getViewIdResourceName())) {
                    resultNode = node;
                }
            }
            else if (resourceName != null) {
                if (node.getViewIdResourceName() != null && resourceName.equals(node.getViewIdResourceName())) {
                    resultNode = node;
                }
            }
            else if (packageName != null && text != null) {
                if (node.getPackageName() != null && packageName.equals(node.getPackageName().toString())
                        && node.getText() != null && text.equals(node.getText().toString())) {
                    resultNode = node;
                }
            }
            else if (packageName != null && contentDescription != null) {
                if (node.getPackageName() != null && packageName.equals(node.getPackageName().toString())
                        && node.getContentDescription() != null && contentDescription.equals(node.getContentDescription().toString())) {
                    resultNode = node;
                }
            }

            Log.e(TAG, "ACC::onAccessibilityEvent: " + ss);
            ss = "";

            if (node.getChildCount() == 0) {
                return resultNode;
            }
            else {
                for (int i = 0; i < node.getChildCount(); i++) {
                    if (node.getChild(i) != null) {
                        ss = "ParentNode : " + node.getViewIdResourceName() + " SubNode : ";
                        resultNode = getNodeByResourceName(node.getChild(i), packageName, className, resourceName, text, contentDescription);
                        if (resultNode != null) {
                            break;
                        }
                    }
                }
            }
        }

        return resultNode;
    }

    @Override
    public void onServiceConnected() {
        Log.i(TAG, "ACC::onServiceConnected: ");

        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.notificationTimeout = 50;
        //info.packageNames = new String[]{"...", "..."};
        info.flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS | AccessibilityServiceInfo.FLAG_REQUEST_ENHANCED_WEB_ACCESSIBILITY;
        setServiceInfo(info);
    }

    @Override
    public void onInterrupt() {
        // TODO Auto-generated method stub

    }

    private static class WorkerHandler extends Handler
    {
        private WeakReference<MyAccessibilityService> mMyAccessibilityService;

        WorkerHandler(MyAccessibilityService myAccessibilityService, Looper looper) {
            super(looper);
            mMyAccessibilityService = new WeakReference<>(myAccessibilityService);
        }

        @Override
        public void handleMessage(Message msg)
        {
            super.handleMessage(msg);
            final MyAccessibilityService myAccessibilityService = mMyAccessibilityService.get();
            if (myAccessibilityService == null) return;
            switch (msg.what)
            {

            }
        }
    }
}
