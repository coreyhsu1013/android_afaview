package com.icatchinc.dvr.Activities;

import java.util.Locale;

import static java.util.Objects.nonNull;
import static remotedvr.swiftconnection.Meta.CHANNEL_KEY;
import static remotedvr.swiftconnection.Meta.FILE_NAME_KEY;
import static remotedvr.swiftconnection.Meta.FILE_SIZE_KEY;
import static remotedvr.swiftconnection.Meta.RECORD_DATE_KEY;
import static remotedvr.swiftconnection.Meta.UPLOAD_DATE_KEY;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.animation.ObjectAnimator;
import android.util.Log;
import android.util.Size;
import android.util.TypedValue;
import android.view.Display;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectChangeListener;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.bumptech.glide.Glide;
import com.firebase.ui.auth.AuthUI;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.icatchinc.dvr.AdUtil;
import com.icatchinc.dvr.LineNotifyHelper;
import com.icatchinc.dvr.ai.AiCommand;
import com.icatchinc.dvr.ai.AiCommandDispatcher;
import com.icatchinc.dvr.ai.AiCommandService;
import com.icatchinc.dvr.Adapters.FunctionsAdapter;
import com.icatchinc.dvr.Adapters.RootTimelineAdapter;
import com.icatchinc.dvr.Adapters.SpacesItemDecoration;
import com.icatchinc.dvr.Adapters.TimelineAdapter;
import com.icatchinc.dvr.Apis.ApiHandler;
import com.icatchinc.dvr.Beans.CustomAd;
import com.icatchinc.dvr.BuildConfig;
import com.icatchinc.dvr.Dialogs.ChosenOptionDialog;
import com.icatchinc.dvr.Dialogs.ChosenOptionTwoDialog;
import com.icatchinc.dvr.Dialogs.PromptDialog;
import com.icatchinc.dvr.Handlers.EventPlaybackControlHandler;
import com.icatchinc.dvr.Handlers.PTZControlHandler;
import com.icatchinc.dvr.Handlers.PTZHorizontalControlHandler;
import com.icatchinc.dvr.Handlers.PlaybackControlHandler;
import com.icatchinc.dvr.Meta;
import com.icatchinc.dvr.MyApplication;
import com.icatchinc.dvr.R;
import com.icatchinc.dvr.SQLite.DBHandler;
import com.icatchinc.dvr.Services.Data.Constants;
import com.icatchinc.dvr.Services.Data.billing.BillingClientLifecycle;
import com.icatchinc.dvr.Services.RunTimeService;
import com.icatchinc.dvr.Utilities;
import com.icatchinc.dvr.ViewModels.BillingViewModel;
import com.icatchinc.dvr.ViewModels.FirebaseUserViewModel;
import com.icatchinc.dvr.ViewModels.SubscriptionStatusViewModel;
import com.icatchinc.dvr.widget.TimelineRecyclerView;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.locks.ReentrantLock;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import remotedvr.swiftconnection.GLPanel;
import remotedvr.swiftconnection.Native.DisplayActivity;
import remotedvr.swiftconnection.Native.Event;
import remotedvr.swiftconnection.Native.PeerSDK.Peer.IO.PeerRelay;
import remotedvr.swiftconnection.Native.PushNotificationWatchType;
import remotedvr.swiftconnection.dvr.AppUtility;
import remotedvr.swiftconnection.dvr.BackupActivity;
import remotedvr.swiftconnection.dvr.BackupFilesActivity;
import remotedvr.swiftconnection.dvr.DVRApplication;
import remotedvr.swiftconnection.dvr.DVRHosts;
import remotedvr.swiftconnection.dvr.RemoteDVRActivity;
import remotedvr.swiftconnection.dvr.TimeSearchActivity;
import uk.co.samuelwall.materialtaptargetprompt.MaterialTapTargetPrompt;

public class MainActivity extends RemoteDVRActivity implements View.OnClickListener, View.OnTouchListener, AdUtil.AdStatusListener, PromptDialog.PromptDialogInterface {
    static {
        System.loadLibrary("stlport_shared");
        System.loadLibrary("P2PTunnelAPIs");
        System.loadLibrary("peersdk-jni");
    }

    public Activity getCurrentActivity(){
        return MainActivity.this;
    }

    public static MainActivity mainActivity = null;
    public static Toast t;
    public static AdRequest adRequest;

    static InterstitialAd mInterstitialAd;

    //static Prefs prefs;

    protected static final int HANDLE_EVENT_VLOSS = 0x00c0;
    protected static final int HANDLE_EVENT_MOTION = 0x00c1;
    protected static final int HANDLE_STREAM_SETACTIVE = 0x00c2;
    protected static final int NOTIFICATION_PLAY = 0x00c3;
    protected static final int NOTIFICATION_LIVE = 0x00c4;
    protected static final int NOTIFICATION_VIEW_UPDATE = 0x00c5;

    protected static final int GOTO_LOGINPAGE = 0x00d0;

    protected static final int REQUEST_PERMISSION_RECORD_AUDIO = 0xaa;
    public static final int REQUEST_GO_TO_PTZACTIVITY = 0xa0;
    public static final int REQUEST_GO_TO_RELAYACTIVITY = 0xa1;

    public enum BottomType {
        BottomType_Live,
        BottomType_Playback,
        BottomType_PTZ,
        BottomType_Relay,
        BottomType_EventPlayback,
        BottomType_EventPlaybackPlayback,
    }

    final ReentrantLock mLock = new ReentrantLock();
    private int BottomViewMinHeight = 380;

    public BottomType mBottomType = BottomType.BottomType_Live;
    String mPendingConnectionDVRname = "";
    private int mConnectedTime = 0;
    private Timer mConnectedTimer = null;
    boolean isHidingFunctions = false;
    boolean isGoingToFlag = false;
    private float _xDelta;
    private float _yDelta;
    public boolean isDraging = false;
    public boolean isNeedToFilterClicking = false;
    private boolean isAcknowledged = false;
    private boolean hasLoadedBannerAd = false;
    private boolean hasGotBannerAd = false;
    private boolean hasShowedGoogleAd = true;
    private boolean isOnForeground = false;
    public boolean m_is_soundon = false;
    public boolean m_is_hq = false;
    public boolean m_is_on_download = false;

    public int m_event_previous_playing_index = -1;
    public int m_event_playing_index = -1;

    public int m_vertical_top_main_rl_height = -1;
    public int m_horizontal_top_main_rl_height = -1;
    public int m_vertical_function_height = -1;
    public int m_horizontal_function_height = -1;
    public int m_vertical_playfunction_height = -1;
    public int m_horizontal_playfunction_height = -1;
    public int m_vertical_playback_height = -1;
    public int m_horizontal_playback_height = -1;

    public PlaybackControlHandler mPlaybackControlHandler;
    public EventPlaybackControlHandler mEventPlaybackControlHandler;
    public PTZControlHandler mPtzControlHandler;
    public PTZHorizontalControlHandler mPtzHorizontalControlHandler;

    // Phase 1: New UI elements
    LinearLayout speed_control_ll;
    TextView speed_1x_tv, speed_2x_tv, speed_4x_tv, speed_8x_tv;
    ImageButton quick_playback_ib, quick_download_ib;
    ImageButton voice_search_ib;
    private boolean m_is_muted = false;

    // Phase 2: Auto quality adjustment
    private Handler mAutoQualityHandler;
    private Runnable mAutoQualityRunnable;
    private boolean mAutoQualityEnabled = true;
    private static final long AUTO_QUALITY_CHECK_INTERVAL = 5000; // 5 sec
    // Spec 2.3.1: hysteresis decided inside AdaptiveQualityController
    // (HQ→LQ after 3 samples < 500 kbps, LQ→HQ after 5 samples > 1500 kbps).
    private remotedvr.swiftconnection.stream.AdaptiveQualityController mQualityController;

    // Spec 7.1/5.2: link quality proxy. Native SDK only exposes
    // getDownloadRate(), so we derive an UNSTABLE signal from sustained
    // very-low throughput (< LINK_UNSTABLE_KBPS for 2 consecutive ticks).
    // When real drop/latency metrics land we swap the source here and the
    // evaluator / UI wiring stay the same.
    private static final int LINK_UNSTABLE_KBPS = 100;
    private int mLinkLowStreak = 0;
    private com.icatchinc.dvr.ConnectionStatus mLastShownStatus = null;
    // Spec 2.3.1: getDownloadRate() returns cumulative bytes since stream
    // start, not an instantaneous rate. We compute bytes/sec by diffing
    // across two AUTO_QUALITY_CHECK_INTERVAL samples.
    private long mLastDownloadBytes = -1L;
    private long mLastDownloadSampleMs = 0L;
    private boolean mRateApiUnsupportedLogged = false;
    // Bug fix (Step 18/19): active stall detection. If getDownloadRate()
    // throws or returns 0/unchanged for 3 consecutive samples (~15s) we
    // assume the tunnel is dead and kick the reconnect pipeline. Backup
    // for the ConnectivityManager watchdog — covers cases where the phone
    // keeps Wi-Fi but the P2P tunnel to the DVR is gone.
    private int mRateStallStreak = 0;
    private static final int RATE_STALL_THRESHOLD = 3;

    TextView dvr_name_tv;
    TextView channel_tv;
    ImageButton snapshot_ib;
    ImageButton service_ib;
    ImageView connected_status_iv;
    RelativeLayout bottom_rl;
    RecyclerView functions_rv;
    public ProgressBar progressBar;
    RelativeLayout bottom_main_rl;
    TextView playing_speed_tv;
    LinearLayout ptz_group_ll;
    ImageView ptz_auto_iv;
    ImageView ptz_focusfront_iv;
    ImageView ptz_focusbehind_iv;
    ImageView ptz_return_iv;
    ImageView ptz_zoom_in_iv;
    ImageView ptz_zoom_out_iv;
    ImageView ptz_control_iv;
    ImageView ptz_osd_iv;
    ImageView ptz_first_camera_iv;
    ImageView ptz_second_camera_iv;
    ImageView ptz_delete_iv;
    ImageView ptz_set_flag_iv;
    ImageView ptz_start_flag_iv;
    public static AdView banner_AdView;
    ImageView ptz_pointer_iv;
    TextView version_tv;
    TextView connected_status_time_tv;
    TextView kbps_tv;
    ProgressBar kbps_progressBar;
    RelativeLayout kbps_rl;
    TextView stream_tv;
    RelativeLayout middle_rl;
    TimelineRecyclerView timeline_rv;
    View pointer;
    RelativeLayout custom_banner_ad_rl;
    ImageView custom_ad_iv;
    public RelativeLayout top_main_rl;
    ImageView logo_iv;

    FunctionsAdapter mFunctionsAdapter;
    RootTimelineAdapter mTimelineAdapter;

    OptionsPickerView pvOptionsForPTZ = null;
    private ArrayList<String> options1Items = new ArrayList<>();
    private ArrayList<ArrayList<String>> options2Items = new ArrayList<>();
    private ArrayList<ArrayList<ArrayList<String>>> options3Items = new ArrayList<>();

    public FirebaseUserViewModel authenticationViewModel;
    public BillingViewModel billingViewModel;
    public SubscriptionStatusViewModel subscriptionViewModel;
    public BillingClientLifecycle billingClientLifecycle;

    ChosenOptionDialog mChosenSettingsDialog;

    private WorkerHandler mWorkerHandler;

    private List<CustomAd> mAllAds = new ArrayList<>();
    private CountDownTimer mLoadCustomAdTimer;
    private CountDownTimer mGetLatestCustomAdTimer;
    private int mCurrentCustomAdIndex = 0;

    public boolean mIsBackup = false;

    public static void loadBanner() {

        //AdSize adSize = getAdSize();
        //banner_AdView.setAdSize(adSize);

        // Create an ad request. Check your logcat output for the hashed device ID
        // to get test ads on a physical device, e.g.,
        // "Use AdRequest.Builder.addTestDevice("ABCDE0123") to get test ads on this
        // device."


        banner_AdView.loadAd(adRequest);
    }

    // Determine the screen width (less decorations) to use for the ad width.
    private static AdSize getAdSize() {
        WindowMetrics windowMetrics = null;
        Rect bounds = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            windowMetrics = MainActivity.mainActivity.getWindowManager().getCurrentWindowMetrics();
            bounds = windowMetrics.getBounds();
        }

        float adWidthPixels = banner_AdView.getWidth();

        // If the ad hasn't been laid out, default to the full screen width.
        if (adWidthPixels == 0f) {
            adWidthPixels = bounds.width();
        }

        float density = MainActivity.mainActivity.getResources().getDisplayMetrics().density;
        int adWidth = (int) (adWidthPixels / density);

        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(MainActivity.mainActivity, adWidth);
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setContentView(R.layout.activity_main);
        this.initUI(true, this.getResources().getConfiguration().orientation);
        //EdgeToEdge.enable(this);
        //WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        super.onCreate(savedInstanceState);


        FirebaseApp.initializeApp(getBaseContext());

        try
        {
            unregisterReceiver(myMainActivityReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }
        finally
        {
            //Action數量不可超過45
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(remotedvr.swiftconnection.Meta.CONNECTED_DVR_ACTION);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.DISCONNECTED_DVR_ACTION);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.SHOW_MAIN_PROGRESS_BAR_ACTION);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HIDE_MAIN_PROGRESS_BAR_ACTION);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_QUALITY_CHANGED);
//            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_NOTIFICATION_VIEW_UPDATED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_CONNECTION_FAILED);
//            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_VIDEO_LOSS_CHANGED);
//            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_VIDEO_MOTION_CHANGED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_MICROPHONE_ENABLED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_MICROPHONE_DISABLED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_SOUND_OFF);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_SOUND_ON);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_PTZ_ENABLED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_PTZ_DISABLED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_CHANNEL_CHANGED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.START_DECODE_STREAM_VIEW);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_NO_RECORDED_DATA);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.FINISH_DECODE_STREAM_VIEW);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_REWIND);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_FORWARD);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.START_PLAYBACK_STREAM);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_FORWARD_RESTORE);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_REWIND_RESTORE);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.ENABLE_CHANNEL_SOUND);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.ENABLE_AUTO_CHANNEL_SOUND);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.MUTE_CHANNEL_SOUND);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.CLICK_SINGLE_TAP_ON_GLPANEL);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.GET_PTZ_COUNT);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_ON_TOUCH_FOR_PTZ);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_NOTIFICATION_PLAY);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_NOTIFICATION_PLAY_EVENT);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_DOWNLOAD_RATE_ACTION);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_DATETIME_ACTION);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_SET_SPEED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_FIRSTFRAMEGOT);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_PAUSE);
//            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_PLAY);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_STREAM_SET_CHANNELS_MASK);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_DO_BACKUP);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_SAVING_BACKUP_INFO);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_FINISH_DOING_BACKUP);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOAD_PROGRESS);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOAD_COMPLETED);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_DOWNLOAD_ERROR);
            intentFilter.addAction(remotedvr.swiftconnection.Meta.HANDLE_UPDATE_LOG_LIST);
//
            intentFilter.addAction(Meta.START_TO_SHOW_AD_ACTION);
            intentFilter.addAction(Meta.HANDLE_APP_ON_FOREGROUND);
            intentFilter.addAction(Meta.HANDLE_APP_ON_BACKGROUND);
            intentFilter.addAction(Meta.NOTIFY_SUBSCRIPTION_IS_ACKNOWLEDGED_ACTION);
            intentFilter.addAction(Meta.NOTIFY_SUBSCRIPTION_IS_PURCHASED_ACTION);
            intentFilter.addAction(Meta.NOTIFY_CURRENT_TIME_ACTION);
            intentFilter.addAction(Meta.UPDATE_CUSTOM_AD_ACTION);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                try {
                    registerReceiver( myMainActivityReceiver, intentFilter, Context.RECEIVER_EXPORTED );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString());
                }
            } else {
                try {
                    registerReceiver( myMainActivityReceiver, intentFilter );
                } catch (Exception ex) {
                    Log.e( TAG, ex.toString());
                }
            }
        }

        if (this.mWorkerHandler == null) {
            HandlerThread handlerThread = new HandlerThread("MainActivity");
            handlerThread.start();
            this.mWorkerHandler = new WorkerHandler(MainActivity.this, handlerThread.getLooper());
        }

        if (this.getResources().getBoolean(R.bool.showInAppBilling)) {
            this.handleInAppBilling();
        }
        else {
            this.mChosenSettingsDialog = new ChosenOptionDialog(this, R.layout.dialog_choose_channel_sound_on, ChosenOptionDialog.ChosenType.Settings);
            this.mChosenSettingsDialog.setCancelable(false);
        }

        this.isOnForeground = true;

        // Task 1.2: 冷啟動已是橫向時，立即套用全螢幕（onConfigurationChanged 不會在 onCreate 觸發）
        if (this.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            if (this.top_main_rl != null) this.top_main_rl.setVisibility(View.GONE);
            if (this.bottom_rl != null) this.bottom_rl.setVisibility(View.GONE);
        }

        // Task 1.1: LIVE 直接進入 — 冷啟動時若已有預設設備，onCreate 後立即自動連線，
        // 避免 ProcessLifecycle.ON_RESUME 廣播早於 registerReceiver 而錯過自動連線。
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                if (app.m_bConnected) return;
                if (MainActivity.this.mPendingConnectionDVRname != null) return;
                Bundle defaultConnectionInfo = Utilities.getDefaultConnectionInfo(MainActivity.this);
                if (defaultConnectionInfo == null) return;
                int pushType = getIntent().getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null);
                if (pushType != PushNotificationWatchType.Type_Null && pushType != PushNotificationWatchType.Type_None) return;
                MainActivity.this.mPendingConnectionDVRname = defaultConnectionInfo.getString(DVRHosts.DVR.NAME);
                MainActivity.this.SetPreparing(true);
                MainActivity.this.connectToDvr(defaultConnectionInfo, PushNotificationWatchType.Type_Null, false);
            }
        });
    }

    private void handleInAppBilling() {
        this.authenticationViewModel = new FirebaseUserViewModel();
        this.billingViewModel = new BillingViewModel(this.getApplication());
        this.subscriptionViewModel = new SubscriptionStatusViewModel(this.getApplication());

        this.billingClientLifecycle = ((MyApplication) getApplication()).getBillingClientLifecycle();
        this.billingClientLifecycle.create();

        this.mChosenSettingsDialog = new ChosenOptionDialog(this, R.layout.dialog_choose_channel_sound_on, ChosenOptionDialog.ChosenType.Settings, this.billingClientLifecycle.productsWithProductDetails);
        this.mChosenSettingsDialog.setCancelable(false);

        this.billingClientLifecycle.productsWithProductDetails.observe(this, new Observer<Map<String, ProductDetails>>() {
            @Override
            public void onChanged(Map<String, ProductDetails> stringSkuDetailsMap) {

            }
        });

        // Register purchases when they change.
        this.billingClientLifecycle.purchaseUpdateEvent.observe(this, new Observer<List<Purchase>>() {
            @Override
            public void onChanged(List<Purchase> purchases) {
                if (purchases != null) {
                    registerPurchases(purchases);
                }
            }
        });

        // Launch billing flow when user clicks button to buy something.
        this.billingViewModel.buyEvent.observe(this, new Observer<BillingFlowParams>() {
            @Override
            public void onChanged(BillingFlowParams billingFlowParams) {
                if (billingFlowParams != null) {
                    billingClientLifecycle
                            .launchBillingFlow(MainActivity.this, billingFlowParams);
                }
            }
        });

        // Open the Play Store when event is triggered.
        this.billingViewModel.openPlayStoreSubscriptionsEvent.observe(this, new Observer<String>() {
            @Override
            public void onChanged(String sku) {
                Log.i(TAG, "Viewing subscriptions on the Google Play Store");
                String url;
                if (sku == null) {
                    // If the SKU is not specified, just open the Google Play subscriptions URL.
                    url = Constants.PLAY_STORE_SUBSCRIPTION_URL;
                } else {
                    // If the SKU is specified, open the deeplink for this SKU on Google Play.
                    url = String.format(Constants.PLAY_STORE_SUBSCRIPTION_DEEPLINK_URL,
                            sku, getApplicationContext().getPackageName());
                }
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            }
        });

//        // Update authentication UI.
//        this.authenticationViewModel.firebaseUser.observe(this, new Observer<FirebaseUser>() {
//            @Override
//            public void onChanged(@Nullable final FirebaseUser firebaseUser) {
//                invalidateOptionsMenu();
//                if (firebaseUser == null) {
//                    triggerSignIn();
//                } else {
//                    Log.d(TAG, "Current user: "
//                            + firebaseUser.getEmail() + " " + firebaseUser.getDisplayName());
//                }
//            }
//        });

        // Update subscription information when user changes.
        this.authenticationViewModel.userChangeEvent.observe(this, new Observer<Void>() {
            @Override
            public void onChanged(Void aVoid) {
                subscriptionViewModel.userChanged();
                List<Purchase> purchases = billingClientLifecycle.purchaseUpdateEvent.getValue();
                if (purchases != null) {
                    registerPurchases(purchases);
                }
            }
        });
    }

    /**
     * Register SKUs and purchase tokens with the server.
     */
    private void registerPurchases(List<Purchase> purchaseList) {
        int sku_i = 0;
        for (Purchase purchase : purchaseList) {
            //String sku = purchase.getSkus();
            String sku = purchase.getSkus().get( sku_i );
            String purchaseToken = purchase.getPurchaseToken();
            //Log.d(TAG, "Register purchase with sku: " + sku + ", token: " + purchaseToken);
            subscriptionViewModel.registerSubscription(sku, purchaseToken);
            sku_i++;
        }
    }



    private void refreshData() {
        billingClientLifecycle.queryPurchases();
        subscriptionViewModel.manualRefresh();
    }

    /**
     * Sign in with FirebaseUI Auth.
     */
    private void triggerSignIn() {
        Log.d(TAG, "Attempting SIGN-IN!");
        List<AuthUI.IdpConfig> providers = new ArrayList<>();
        // Configure the different methods users can sign in
        providers.add(new AuthUI.IdpConfig.EmailBuilder().build());
        providers.add(new AuthUI.IdpConfig.GoogleBuilder().build());

        startActivityForResult(
                AuthUI.getInstance()
                        .createSignInIntentBuilder()
                        .setAvailableProviders(providers)
                        .build(),
                Meta.GO_TO_RC_SIGN_IN_REQUEST);
    }

    /**
     * Sign out with FirebaseUI Auth.
     */
    private void triggerSignOut() {
        subscriptionViewModel.unregisterInstanceId();
        AuthUI.getInstance().signOut(this)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Log.d(TAG, "User SIGNED OUT!");
                        authenticationViewModel.updateFirebaseUser();
                    }
                });
    }

    @Override
    public void onPause() {
        if (banner_AdView != null) {
            banner_AdView.pause();
        }
        super.onPause();
    }

    @Override
    public void onResume() {
        if (banner_AdView != null) {
            banner_AdView.resume();
        }

        if (RemoteDVRActivity.isTemporaryStreamPause /*&& !this.mIsBackup*/) {
            RemoteDVRActivity.isTemporaryStreamPause = false;
            this.resetStreamView(false);
        }

        if (this.getResources().getBoolean(R.bool.enableCustomAd)
                && RunTimeService.getInstance() == null) {
            startService(new Intent(MainActivity.this, RunTimeService.class));
            sendBroadcast(new Intent(Meta.CHECK_AD_LATEST_UPDATE_DATE_ACTION));
        }
//        if (!Utilities.isAccessibilitySettingsOn(getApplicationContext())) {
//            Intent intent2 = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
//            intent2.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent2);
//
//            Utilities.showOpeningACCToast(getApplicationContext());
//        }
        super.onResume();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        if (banner_AdView != null) {
            banner_AdView.pause();
            banner_AdView.destroy();
        }

        setContentView(R.layout.activity_main);
        this.initUI(false, newConfig.orientation);

        // Phase 1: Auto fullscreen in landscape
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            if (this.top_main_rl != null) this.top_main_rl.setVisibility(View.GONE);
            if (this.bottom_rl != null) this.bottom_rl.setVisibility(View.GONE);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            if (this.top_main_rl != null) this.top_main_rl.setVisibility(View.VISIBLE);
            if (this.bottom_rl != null) this.bottom_rl.setVisibility(View.VISIBLE);
        }

        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void onDestroy() {
        if (banner_AdView != null) {
            banner_AdView.destroy();
        }

        this.stopLoadCustomAdTimer();

        Glide.get(MainActivity.this).clearMemory();
//        Glide.get(MainActivity.this).clearDiskCache();

        if (billingClientLifecycle != null) {
            billingClientLifecycle.destroy();
        }

        try
        {
            unregisterReceiver(myMainActivityReceiver);
        }
        catch (Exception ex)
        {
            Log.e(TAG, ex.toString());
        }

        this.stopAutoQualityMonitor();
        this.handleDisconnectedAction();
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        Intent newIntent = data;
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case remotedvr.swiftconnection.Meta.GO_TO_MANAGE_DVR_ACTIVITY_REQUEST:
                    if (data != null && data.getExtras() != null) {
                        MainActivity.this.mPendingConnectionDVRname = data.getExtras().getString(DVRHosts.DVR.NAME);
                    }
                    break;

                case remotedvr.swiftconnection.Meta.GO_TO_CALENDAR_ACTIVITY_REQUEST:
                    if (data != null && data.getExtras() != null) {
                        boolean isForEventPlayback = data.getExtras().getBoolean(remotedvr.swiftconnection.Meta.IS_FOR_EVENT_PLAYBACK);

                        int year = data.getExtras().getInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_YEAR);
                        int month = data.getExtras().getInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_MONTH) + 1;
                        int day = data.getExtras().getInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_DAY);

                        if (!isForEventPlayback) {
                            int hour = data.getExtras().getInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_HOUR);
                            int minute = data.getExtras().getInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_MINUTE);
                            int second = data.getExtras().getInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_SENCOND);

                            boolean isNeedToChangeStartTime = true;
                            if (data.getExtras().getBoolean(remotedvr.swiftconnection.Meta.IS_FROM_START_BTN_KEY)) {
                                this.mCurrentYear = year;
                                this.mCurrentMonth = month;
                                this.mCurrentDay = day;
                                this.mCurrentHour = hour;
                                this.mCurrentMinute = minute;
                                this.mCurrentSecond = second;
                            } else {
                                this.mEndYear = year;
                                this.mEndMonth = month;
                                this.mEndDay = day;
                                this.mEndHour = hour;
                                this.mEndMinute = minute;
                                this.mEndSecond = second;
                                isNeedToChangeStartTime = this.mPlaybackControlHandler.adjustStartTimeAndEndTime(false, !RemoteDVRActivity.isStreamPause);
                            }

                            if (isNeedToChangeStartTime) {
                                this.setSpanData(this.mPlaybackControlHandler.mOneDistanceOfSecond, 0, MainActivity.this.mCurrentYear, MainActivity.this.mCurrentMonth, MainActivity.this.mCurrentDay, true);
                                this.mPlaybackControlHandler.adjustStartTimeAndEndTime(true, !RemoteDVRActivity.isStreamPause);

                                newIntent = new Intent();
                                Bundle bundle = new Bundle();
                                bundle.putInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_YEAR, this.mCurrentYear);
                                bundle.putInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_MONTH, this.mCurrentMonth - 1);
                                bundle.putInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_DAY, this.mCurrentDay);
                                bundle.putInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_HOUR, this.mCurrentHour);
                                bundle.putInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_MINUTE, this.mCurrentMinute);
                                bundle.putInt(remotedvr.swiftconnection.Meta.PLAY_DATETIME_SENCOND, this.mCurrentSecond);
                                bundle.putBoolean(remotedvr.swiftconnection.Meta.IS_FROM_START_BTN_KEY, true);
                                newIntent.putExtras(bundle);
                                if (MainActivity.this.progressBar != null) {
                                    MainActivity.this.progressBar.setVisibility(View.VISIBLE);
                                }
                                this.isNeedToFilterClicking = true;
                            }
                            else {
                                this.isNeedToFilterClicking = false;
                            }

                            RemoteDVRActivity.isPlayingMode = true;
                        }
                        else {
                            this.mCurrentYear = year;
                            this.mCurrentMonth = month;
                            this.mCurrentDay = day;

                            this.setSpanData(this.mPlaybackControlHandler.mOneDistanceOfSecond, 0, this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay, false);

                            newIntent = new Intent();
                            Bundle bundle = new Bundle();
                            bundle.putSerializable(remotedvr.swiftconnection.Meta.SELECTED_CHANNELS_KEY, this.mEventPlaybackControlHandler.mChannelsHandler.m_selected_channels);
                            bundle.putBoolean(remotedvr.swiftconnection.Meta.IS_FOR_EVENT_PLAYBACK, true);
                            newIntent.putExtras(bundle);

                            if (MainActivity.this.progressBar != null) {
                                MainActivity.this.progressBar.setVisibility(View.VISIBLE);
                            }
                            this.isNeedToFilterClicking = true;

                            RemoteDVRActivity.isEventPlayingMode = true;
                        }
                    }
                    break;

                case Meta.GO_TO_RC_SIGN_IN_REQUEST:
                    authenticationViewModel.updateFirebaseUser();
                    com.icatchinc.dvr.sync.DeviceSyncManager.onSignedIn(MainActivity.this, () ->
                            new Handler(Looper.getMainLooper()).post(() ->
                                    Toast.makeText(MainActivity.this, R.string.device_sync_pulled, Toast.LENGTH_SHORT).show()));
                    break;

                case Meta.GO_TO_SYSTEM_INFO_VIEW_REQUEST:

                    break;

                case REQUEST_VOICE_SEARCH:
                    if (data != null) {
                        handleVoiceResult(data);
                    }
                    break;
            }
        }
        super.onActivityResult(requestCode, resultCode, newIntent);
    }



    private void initUI(boolean isOnCreate, int orientation) {
        mainActivity = MainActivity.this;

        this.dvr_name_tv = this.findViewById(R.id.dvr_name_tv);
        this.connected_status_iv = this.findViewById(R.id.connected_status_iv);
        // Task 1.7: 長按 connected_status_iv 切換通知靜音
        if (this.connected_status_iv != null) {
            this.connected_status_iv.setOnLongClickListener(v -> {
                android.content.SharedPreferences p = getSharedPreferences("dvr_prefs", Context.MODE_PRIVATE);
                boolean muted = !p.getBoolean("mute_notifications", false);
                p.edit().putBoolean("mute_notifications", muted).apply();
                Toast.makeText(MainActivity.this,
                        muted ? "通知已靜音" : "通知已開啟", Toast.LENGTH_SHORT).show();
                return true;
            });
        }
        this.channel_tv = this.findViewById(R.id.channel_tv);
        this.bottom_main_rl = this.findViewById(R.id.bottom_main_rl);
        this.snapshot_ib = this.findViewById(R.id.snapshot_ib);
        this.snapshot_ib.setOnClickListener(this);
        this.service_ib = this.findViewById(R.id.service_ib);
        this.service_ib.setOnClickListener(this);
        this.progressBar = this.findViewById(R.id.progressBar);
        this.playing_speed_tv = this.findViewById(R.id.playing_speed_tv);
        this.ptz_group_ll = this.findViewById(R.id.ptz_group_rl);
        this.ptz_auto_iv = this.findViewById(R.id.ptz_auto_iv);
        this.ptz_auto_iv.setOnClickListener(this);
        this.ptz_focusfront_iv = this.findViewById(R.id.ptz_focusfront_iv);
        this.ptz_focusfront_iv.setOnClickListener(this);
        this.ptz_focusbehind_iv = this.findViewById(R.id.ptz_focusbehind_iv);
        this.ptz_focusbehind_iv.setOnClickListener(this);
        this.ptz_return_iv = this.findViewById(R.id.ptz_return_iv);
        this.ptz_return_iv.setOnClickListener(this);
        this.ptz_zoom_in_iv = this.findViewById(R.id.ptz_zoom_in_iv);
        this.ptz_zoom_in_iv.setOnClickListener(this);
        this.ptz_zoom_out_iv = this.findViewById(R.id.ptz_zoom_out_iv);
        this.ptz_zoom_out_iv.setOnClickListener(this);
        this.ptz_control_iv = this.findViewById(R.id.ptz_control_iv);
        this.ptz_control_iv.setOnClickListener(this);
        this.ptz_osd_iv = this.findViewById(R.id.ptz_osd_iv);
        this.ptz_osd_iv.setOnClickListener(this);
        this.ptz_first_camera_iv = this.findViewById(R.id.ptz_first_camera_iv);
        this.ptz_first_camera_iv.setOnClickListener(this);
        this.ptz_second_camera_iv = this.findViewById(R.id.ptz_second_camera_iv);
        this.ptz_second_camera_iv.setOnClickListener(this);
        this.ptz_delete_iv = this.findViewById(R.id.ptz_delete_iv);
        this.ptz_delete_iv.setOnClickListener(this);
        this.ptz_set_flag_iv = this.findViewById(R.id.ptz_set_flag_iv);
        this.ptz_set_flag_iv.setOnClickListener(this);
        this.ptz_start_flag_iv = this.findViewById(R.id.ptz_start_flag_iv);
        this.ptz_start_flag_iv.setOnClickListener(this);
        this.ptz_pointer_iv = this.findViewById(R.id.ptz_pointer_iv);
        this.kbps_tv = this.findViewById(R.id.kbps_tv);
        this.kbps_progressBar = this.findViewById(R.id.kbps_progressBar);
        this.kbps_rl = this.findViewById(R.id.kbps_rl);
        if (this.kbps_rl != null) {
            this.kbps_rl.setOnLongClickListener(v -> { toggleDebugNoVideo(); return true; });
        }
        this.stream_tv = this.findViewById(R.id.stream_tv);
        this.middle_rl = this.findViewById(R.id.middle_rl);
        this.custom_banner_ad_rl = this.findViewById(R.id.custom_banner_ad_rl);
        this.custom_ad_iv = this.findViewById(R.id.custom_ad_iv);
        //this.custom_ad_iv.setOnClickListener(this);   // Eric Disable Bottom AD View click Listener
        this.connected_status_time_tv = this.findViewById(R.id.connected_status_time_tv);
        this.top_main_rl = this.findViewById(R.id.top_main_rl);
        this.logo_iv = this.findViewById(R.id.logo_iv);
        this.logo_iv.setOnLongClickListener(v -> {
            showSettingsDialog();
            return true;
        });
        this.mIsSeniorMode = UI_MODE_SENIOR.equals(
                getSharedPreferences(UI_MODE_PREFS, MODE_PRIVATE).getString(UI_MODE_KEY, UI_MODE_NORMAL));
        this.bottom_rl = this.findViewById(R.id.bottom_rl);

        this.resetGLView(orientation);
        switch (BuildConfig.FLAVOR) {
            case "afa":
                this.mEventPlaybackControlHandler = new EventPlaybackControlHandler(this);
                this.mPlaybackControlHandler = new PlaybackControlHandler(this);

                this.middle_rl.setBackground(null);

                this.dvr_name_tv.setTextColor(Color.WHITE);
                this.channel_tv.setTextColor(Color.WHITE);
                this.connected_status_time_tv.setTextColor(Color.WHITE);

                if (Configuration.ORIENTATION_PORTRAIT == orientation) {
                    if (this.stream_tv != null)
                    {
                        this.stream_tv.setTextColor(Color.WHITE);
                    }
                    this.mPtzControlHandler = new PTZControlHandler(this);
                    if (this.mAvailablePresetLength > 0) {
                        this.mPtzControlHandler.preparePickerViewForPTZ(this.mAvailablePresetLength);
                    }
                }
                else {
                    this.mPtzHorizontalControlHandler = new PTZHorizontalControlHandler(this);
                    if (this.mAvailablePresetLength > 0) {
                        this.mPtzHorizontalControlHandler.preparePickerViewForPTZ(this.mAvailablePresetLength);
                    }
                }

                this.mEventPlaybackControlHandler.setDate();

                // Phase 1: Init speed control bar
                this.speed_control_ll = this.findViewById(R.id.speed_control_ll);
                this.speed_1x_tv = this.findViewById(R.id.speed_1x_tv);
                this.speed_2x_tv = this.findViewById(R.id.speed_2x_tv);
                this.speed_4x_tv = this.findViewById(R.id.speed_4x_tv);
                this.speed_8x_tv = this.findViewById(R.id.speed_8x_tv);
                if (this.speed_1x_tv != null) this.speed_1x_tv.setOnClickListener(this);
                if (this.speed_2x_tv != null) this.speed_2x_tv.setOnClickListener(this);
                if (this.speed_4x_tv != null) this.speed_4x_tv.setOnClickListener(this);
                if (this.speed_8x_tv != null) this.speed_8x_tv.setOnClickListener(this);

                // Phase 1: Init quick action buttons
                this.quick_playback_ib = this.findViewById(R.id.quick_playback_ib);
                this.quick_download_ib = this.findViewById(R.id.quick_download_ib);
                if (this.quick_playback_ib != null) this.quick_playback_ib.setOnClickListener(this);
                if (this.quick_download_ib != null) {
                    this.quick_download_ib.setOnClickListener(this);
                    this.quick_download_ib.setOnLongClickListener(v -> { showClipDownloadDialog(); return true; });
                }

                // Phase 4: Voice AI search button
                this.voice_search_ib = this.findViewById(R.id.voice_search_ib);
                if (this.voice_search_ib != null) this.voice_search_ib.setOnClickListener(this);

                // Phase 1: Restore mute state
                this.m_is_muted = this.getSharedPreferences("afa_prefs", MODE_PRIVATE)
                        .getBoolean("is_muted", false);

                // Phase 2: Start auto quality monitor
                startAutoQualityMonitor();

                // Phase 3: Apply UI mode (normal/senior)
                if (this.mIsSeniorMode) {
                    applySeniorMode();
                }

                break;
            case "badvr":
                this.pointer = this.findViewById(R.id.pointer);
                this.timeline_rv = this.findViewById(R.id.timeline_rv);
                this.mTimelineAdapter = new TimelineAdapter(this);
                LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
                this.timeline_rv.setLayoutManager(linearLayoutManager);
                this.timeline_rv.setAdapter(this.mTimelineAdapter);
                break;
        }


        //if (AdUtil.getAdStatusListener() == null) {
        //    AdUtil.setAdStatusListener(this);
        //}

        //prefs = new Prefs(this);
        banner_AdView = this.findViewById(R.id.banner_AdView);
        if (AdUtil.getAdStatusListener() == null) {
            AdUtil.setAdStatusListener(this);
        }

        banner_AdView.setVisibility(View.GONE);      // Eric Disable Bottom AD View

        //if (!this.banner_AdView.isLoading()) {
        //    AdUtil.showBannerAd(this.banner_AdView);
        //}

        if (Configuration.ORIENTATION_PORTRAIT == orientation) {
            this.snapshot_ib.setImageDrawable(getDrawable(R.drawable.selector_snapshot));
            this.service_ib.setImageDrawable(getDrawable(R.drawable.selector_service));

            if (banner_AdView != null) {
                if (!this.isAcknowledged) {
                    //banner_AdView.setVisibility(View.VISIBLE);
                    //banner_AdView.resume();
                }
                else {
                    banner_AdView.pause();
                    banner_AdView.setVisibility(View.GONE);
                }
            }

            this.version_tv = this.findViewById(R.id.version_tv);
            this.version_tv.setText(BuildConfig.VERSION_NAME);

            this.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
        else {
            this.snapshot_ib.setImageDrawable(getDrawable(R.drawable.selector_snapshot_horizontal));
            this.service_ib.setImageDrawable(getDrawable(R.drawable.selector_service_horizontal));

            if (banner_AdView != null) {
                banner_AdView.pause();
            }


            this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }

        DVRApplication app = (DVRApplication) this.getApplication();
        if (app.m_bConnected) {
            Glide.with(this).load(R.drawable.btn_online).into(this.connected_status_iv);
            this.setChannelText();
            if (this.dvr_name_tv != null) {
                this.dvr_name_tv.setText(this.mPendingConnectionDVRname);
            }

            if (Configuration.ORIENTATION_PORTRAIT == orientation) {
                if (this.kbps_rl != null) {
                    this.kbps_rl.setVisibility(View.VISIBLE);
                }

                if (this.stream_tv != null) {
                    if (app.getPreference().getStreamActive() == 0) {
                        this.stream_tv.setText(this.getString(R.string.ID_LABEL_SUB_STREAM));
                    } else {
                        this.stream_tv.setText(this.getString(R.string.ID_LABEL_MAIN_STREAM));
                    }
                }
            }
            else {
                if (this.kbps_rl != null) {
                    this.kbps_rl.setVisibility(View.GONE);
                }
            }
        }
        else if (!app.m_bConnected && !app.m_bErrOccurred && this.mPendingConnectionDVRname != null) {
            // Phase 1: Yellow connecting state (retrying / not yet connected, no error)
            Glide.with(this).load(R.drawable.btn_connecting).into(this.connected_status_iv);
            if (this.dvr_name_tv != null) {
                this.dvr_name_tv.setText(this.getString(R.string.connection_unstable));
            }
        }
        else {
            Glide.with(this).load(R.drawable.btn_offline).into(this.connected_status_iv);
            if (this.dvr_name_tv != null) {
                this.dvr_name_tv.setText("");
            }
        }

        banner_AdView.getLayoutParams().height = 0;

        if (RemoteDVRActivity.isShowingPtz) {
            switch (BuildConfig.FLAVOR) {
                case "afa":
                    MainActivity.this.setBottomType(BottomType.BottomType_PTZ);
                    break;
            }
            if (!this.isHidingFunctions) {
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        if (this.ptz_group_ll != null) {
                            this.ptz_group_ll.setVisibility(View.VISIBLE);
                        }
                        break;
                    case "afa":
                        if (this.mPtzControlHandler != null) {
                            this.mPtzControlHandler.view_ptz.setVisibility(View.VISIBLE);
                        }
                        if (this.mPtzHorizontalControlHandler != null) {
                            this.mPtzHorizontalControlHandler.view_ptz.setVisibility(View.VISIBLE);
                        }
                        break;
                }
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.VISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.VISIBLE);
                }
            }
            else {
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        if (this.ptz_group_ll != null) {
                            this.ptz_group_ll.setVisibility(View.INVISIBLE);
                        }
                        break;
                    case "afa":
                        if (this.mPtzControlHandler != null) {
                            this.mPtzControlHandler.view_ptz.setVisibility(View.INVISIBLE);
                        }
                        if (this.mPtzHorizontalControlHandler != null) {
                            this.mPtzHorizontalControlHandler.view_ptz.setVisibility(View.INVISIBLE);
                        }
                        break;
                }

                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.INVISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.INVISIBLE);
                }
            }
        }
        else if (RemoteDVRActivity.isPlayingMode) {
            switch (BuildConfig.FLAVOR) {
                case "afa":
                    MainActivity.this.setBottomType(BottomType.BottomType_Playback);
                    if (!this.isHidingFunctions) {
                        this.mPlaybackControlHandler.view_playback.setVisibility(View.VISIBLE);
                        if (this.snapshot_ib != null) {
                            this.snapshot_ib.setVisibility(View.VISIBLE);
                        }
                        if (this.service_ib != null) {
                            this.service_ib.setVisibility(View.VISIBLE);
                        }
                    }
                    else {
                        this.mPlaybackControlHandler.view_playback.setVisibility(View.INVISIBLE);
                        if (this.snapshot_ib != null) {
                            this.snapshot_ib.setVisibility(View.INVISIBLE);
                        }
                        if (this.service_ib != null) {
                            this.service_ib.setVisibility(View.INVISIBLE);
                        }
                    }
                    break;
                case "badvr":
                    if (!this.isHidingFunctions) {
                        if (this.functions_rv != null) {
                            this.functions_rv.setVisibility(View.VISIBLE);
                        }
                        if (this.snapshot_ib != null) {
                            this.snapshot_ib.setVisibility(View.VISIBLE);
                        }
                        if (this.service_ib != null) {
                            this.service_ib.setVisibility(View.VISIBLE);
                        }
                    }
                    else {
                        if (this.functions_rv != null) {
                            this.functions_rv.setVisibility(View.INVISIBLE);
                        }
                        if (this.snapshot_ib != null) {
                            this.snapshot_ib.setVisibility(View.INVISIBLE);
                        }
                        if (this.service_ib != null) {
                            this.service_ib.setVisibility(View.INVISIBLE);
                        }
                    }

                    if (Configuration.ORIENTATION_PORTRAIT == orientation) {
                        this.playing_speed_tv.setVisibility(View.INVISIBLE);
                    }
                    else {
                        if (!this.isHidingFunctions) {
                            this.playing_speed_tv.setVisibility(View.VISIBLE);
                            this.playing_speed_tv.setText(RemoteDVRActivity.mPlaySpeedInString);
                        }
                    }

                    if (this.getResources().getBoolean(R.bool.showTimeline)) {
                        if (!this.isHidingFunctions) {
                            this.timeline_rv.setVisibility(View.VISIBLE);
                            this.pointer.setVisibility(View.VISIBLE);
                        }
                        else {
                            this.timeline_rv.setVisibility(View.INVISIBLE);
                            this.pointer.setVisibility(View.INVISIBLE);
                        }
                    }

                    if (this.ptz_group_ll != null) {
                        this.ptz_group_ll.setVisibility(View.INVISIBLE);
                    }
                    break;
            }
        }
        else if (RemoteDVRActivity.isEventPlayingMode) {
            MainActivity.this.setBottomType(BottomType.BottomType_EventPlayback);
            if (!this.isHidingFunctions) {
                this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.VISIBLE);
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.VISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.VISIBLE);
                }
            }
            else {
                this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.INVISIBLE);
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.INVISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.INVISIBLE);
                }
            }
        }
        else if (RemoteDVRActivity.isEventPlayingPlayingMode) {
            MainActivity.this.setBottomType(BottomType.BottomType_EventPlaybackPlayback);
            if (!this.isHidingFunctions) {
                this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.VISIBLE);
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.VISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.VISIBLE);
                }
            }
            else {
                this.mPlaybackControlHandler.view_playback.setVisibility(View.INVISIBLE);
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.INVISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.INVISIBLE);
                }
            }
        }
        else {
            switch (BuildConfig.FLAVOR) {
                case "afa":
                    this.setBottomType(BottomType.BottomType_Live);
                    break;
            }

            this.playing_speed_tv.setVisibility(View.INVISIBLE);
            if (this.isHidingFunctions) {
                if (Configuration.ORIENTATION_LANDSCAPE == orientation) {
                    if (this.bottom_rl != null) {
                        this.bottom_rl.setVisibility(View.INVISIBLE);
                    }
                }
                if (this.functions_rv != null) {
                    this.functions_rv.setVisibility(View.INVISIBLE);
                }
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.INVISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.INVISIBLE);
                }
            }
            else {
                if (this.bottom_rl != null) {
                    this.bottom_rl.setVisibility(View.VISIBLE);
                }
                if (this.functions_rv != null) {
                    this.functions_rv.setVisibility(View.VISIBLE);
                }
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.VISIBLE);
                }
                if (this.service_ib != null) {
                    this.service_ib.setVisibility(View.VISIBLE);
                }
            }

            if (this.ptz_group_ll != null) {
                this.ptz_group_ll.setVisibility(View.INVISIBLE);
            }

            if (Configuration.ORIENTATION_PORTRAIT == orientation) {
                banner_AdView.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
            }
        }
    }

    public void resizeViews(int orientation) {
        if (Configuration.ORIENTATION_PORTRAIT == orientation) {
            float title_size = this.m_vertical_top_main_rl_height / (float) (228.0 / 17.0);
            this.dvr_name_tv.setTextSize(title_size);

            float subtitle_size = this.m_vertical_top_main_rl_height / (float) (228.0 / 15.0);
            this.channel_tv.setTextSize(subtitle_size);

            float subsubtitle_size = this.m_vertical_top_main_rl_height / (float) (228.0 / 12.0);
            if (this.stream_tv != null)
            {
                this.stream_tv.setTextSize(subsubtitle_size);
            }

            this.connected_status_time_tv.setTextSize(subsubtitle_size);
            this.version_tv.setTextSize(subsubtitle_size);

            Log.e(MainActivity.class.getName(), String.format(Locale.US, "Test resetGLView 3 bottom_rl.getHeight = %d", bottom_rl.getHeight()));
        }
        MainActivity.this.initFunctionRecyclerView(orientation);
    }

    private void initFunctionRecyclerView(int orientation) {
        int row = 2;
        int column = 5;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            row = 1;

            if (!isPlayingMode) {
                column = 10;
            }
            else {
                column = 9;
            }
        }
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, column);
        this.functions_rv.setLayoutManager(gridLayoutManager);
        this.functions_rv.setHasFixedSize(true);

        int totalHeight;
        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            totalHeight = m_vertical_function_height;
        }
        else {
            totalHeight = m_horizontal_function_height;
        }

        this.mFunctionsAdapter = new FunctionsAdapter(this, this, this, totalHeight);
        this.functions_rv.setAdapter(this.mFunctionsAdapter);
        this.functions_rv.addItemDecoration(new SpacesItemDecoration(this, totalHeight, row, column));
    }

    public void initializeGLView(int orientation, int channelDivide, int channelVisualId) {
        super.mGLView = this.createGLPanel(orientation);
        this.bottom_main_rl.addView(super.mGLView, 0);
        super.mGLView.setZoomable(super.mGLView.isZoomable());

        DVRApplication mApp = (DVRApplication) this.getApplication();
        if (mApp.m_bConnected) {
            mGLView.changeBackgroundColor(Color.TRANSPARENT);
            if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                mApp.getDispatcher().setVideoRender(mGLView.getRender());
            } else {
                mDispatcherForPlayingMode.setVideoRender(mGLView.getRender());
            }
        }
    }

    public void setSpanData(float oneDistanceOfSecond, int height, int currentYear, int currentMonth, int currentDay, boolean isNeedToStartPlayback) {
        switch (BuildConfig.FLAVOR) {
            case "badvr":
                if (this.mTimelineAdapter != null) {
                    this.mTimelineAdapter.setSpanData(oneDistanceOfSecond, height, currentYear, currentMonth, currentDay, isNeedToStartPlayback);
                }
                break;
            case "afa":
                if (this.mPlaybackControlHandler != null
                        && this.mPlaybackControlHandler.mTimelineAdapter != null) {
                    this.mPlaybackControlHandler.mTimelineAdapter.setSpanData(oneDistanceOfSecond, height, currentYear, currentMonth, currentDay, isNeedToStartPlayback);
                }
                break;
        }
    }

    public void resetGLView(int orientation) {
        this.functions_rv = this.findViewById(R.id.functions_rv);
        ViewTreeObserver viewTreeObserver1 = this.bottom_rl.getViewTreeObserver();
        if (viewTreeObserver1.isAlive()) {
            viewTreeObserver1.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    bottom_rl.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                    Size screenSize = Utilities.getSizeOfScreen(MainActivity.this);
                    int minHeightForMainRL = (int) (screenSize.getWidth() * 3 / 4.0);
                    bottom_main_rl.setMinimumHeight(minHeightForMainRL);
                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) bottom_main_rl.getLayoutParams();
                    layoutParams.height = minHeightForMainRL;
                    bottom_main_rl.setLayoutParams(layoutParams);

                    if (bottom_main_rl != null && mGLView != null) {
                        bottom_main_rl.removeView(mGLView);
                        mGLView = createGLPanel(orientation);
                        bottom_main_rl.addView(mGLView, 0);
                        mGLView.setZoomable(mGLView.isZoomable());

                        DVRApplication mApp = (DVRApplication) MainActivity.this.getApplication();
                        if (mApp.m_bConnected) {
                            mGLView.changeBackgroundColor(Color.TRANSPARENT);
                            if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                                if (mApp.getDispatcher() != null)
                                    mApp.getDispatcher().setVideoRender(mGLView.getRender());
                            } else {
                                if (mDispatcherForPlayingMode != null)
                                    mDispatcherForPlayingMode.setVideoRender(mGLView.getRender());
                            }
                        }
                    }

                    if (Configuration.ORIENTATION_PORTRAIT == orientation) {
                        if (m_vertical_function_height < 0) {
                            ViewTreeObserver viewTreeObserver1 = MainActivity.this.functions_rv.getViewTreeObserver();
                            if (viewTreeObserver1.isAlive()) {
                                viewTreeObserver1.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                                    @Override
                                    public void onGlobalLayout() {
                                        functions_rv.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                        if (bottom_rl.getHeight() > 0)
                                        {
                                            m_vertical_function_height = bottom_rl.getHeight();
                                        }
                                        if (top_main_rl.getHeight() > 0)
                                        {
                                            m_vertical_top_main_rl_height = top_main_rl.getHeight();
                                        }

                                        Log.e(MainActivity.class.getName(), String.format(Locale.US, "Test resetGLView 1 bottom_rl.getHeight = %d", bottom_rl.getHeight()));
                                        MainActivity.this.resizeViews(orientation);
                                    }
                                });
                            }
                        }
                        else {
                            Log.e(MainActivity.class.getName(), String.format(Locale.US, "Test resetGLView 2 bottom_rl.getHeight = %d", bottom_rl.getHeight()));
                            MainActivity.this.resizeViews(orientation);
                        }
                    }
                    else {
                        if (m_horizontal_function_height < 0) {
                            ViewTreeObserver viewTreeObserver1 = MainActivity.this.functions_rv.getViewTreeObserver();
                            if (viewTreeObserver1.isAlive()) {
                                viewTreeObserver1.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                                    @Override
                                    public void onGlobalLayout() {
                                        functions_rv.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                        if (bottom_rl.getHeight() > 0)
                                        {
                                            m_horizontal_function_height = bottom_rl.getHeight();
                                        }
                                        if (top_main_rl.getHeight() > 0)
                                        {
                                            m_horizontal_top_main_rl_height = top_main_rl.getHeight();
                                        }

                                        MainActivity.this.resizeViews(orientation);
                                    }
                                });
                            }
                        }
                        else {
                            MainActivity.this.resizeViews(orientation);
                        }
                    }
                }
            });
        }
    }

    public void setBottomType(BottomType type)
    {
        MainActivity.this.hideAllBottomViews(type);

        int currentOrientation = MainActivity.this.getResources().getConfiguration().orientation;

        switch (type) {
            case BottomType_Live:
                MainActivity.this.bottom_rl.setVisibility(View.VISIBLE);
                MainActivity.this.functions_rv.setVisibility(View.VISIBLE);
                // Phase 1: Hide speed control, show quick playback, hide quick download
                if (MainActivity.this.speed_control_ll != null) {
                    MainActivity.this.speed_control_ll.setVisibility(View.GONE);
                }
                if (MainActivity.this.quick_playback_ib != null) {
                    MainActivity.this.quick_playback_ib.setVisibility(View.VISIBLE);
                }
                if (MainActivity.this.quick_download_ib != null) {
                    MainActivity.this.quick_download_ib.setVisibility(View.GONE);
                }
                if (currentOrientation == Configuration.ORIENTATION_PORTRAIT) {
                    /*
                    banner_AdView.setVisibility(View.VISIBLE);
                    AdUtil.showBannerAd( banner_AdView);
                    banner_AdView.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                     */
                    //this.resetGLView(currentOrientation);
                }
                break;
            case BottomType_Playback:
                RemoteDVRActivity.isPlayingMode = true;
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        if (currentOrientation == Configuration.ORIENTATION_LANDSCAPE) {
                            MainActivity.this.playing_speed_tv.setVisibility(View.VISIBLE);
                        }
                        break;
                    case "afa":
                        MainActivity.this.mPlaybackControlHandler.view_playback.setVisibility(View.VISIBLE);
                        if (MainActivity.this.mPlaybackControlHandler.selected_ll != null) {
                            MainActivity.this.mPlaybackControlHandler.selected_ll.setVisibility(View.GONE);
                        }
                        // Phase 5: 隱藏上方 day nav bar，讓影像區占更多空間
                        View dayNav = MainActivity.this.mPlaybackControlHandler.view_playback.findViewById(R.id.day_nav_ll);
                        if (dayNav != null) {
                            dayNav.setVisibility(View.GONE);
                        }
                        if (MainActivity.this.mPlaybackControlHandler.playback_time_rl != null) {
                            // Phase 5: 顯示時間軸（含 timeline2_rv / pointer / zoom controls）
                            MainActivity.this.mPlaybackControlHandler.playback_time_rl.setVisibility(View.VISIBLE);
                        }
                        // Phase 1: Show speed control + quick download, hide quick playback
                        if (MainActivity.this.speed_control_ll != null) {
                            MainActivity.this.speed_control_ll.setVisibility(View.VISIBLE);
                            updateSpeedButtonHighlight(1.0);
                        }
                        if (MainActivity.this.quick_playback_ib != null) {
                            MainActivity.this.quick_playback_ib.setVisibility(View.GONE);
                        }
                        if (MainActivity.this.quick_download_ib != null) {
                            MainActivity.this.quick_download_ib.setVisibility(View.VISIBLE);
                        }
                        break;
                }
                break;
            case BottomType_EventPlayback:
                MainActivity.this.top_main_rl.setVisibility(View.GONE);
                RemoteDVRActivity.isEventPlayingMode = true;
                MainActivity.this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.VISIBLE);
                break;
            case BottomType_EventPlaybackPlayback:
                RemoteDVRActivity.isEventPlayingPlayingMode = true;
                MainActivity.this.mPlaybackControlHandler.view_playback.setVisibility(View.VISIBLE);
                MainActivity.this.mPlaybackControlHandler.clickDownloadingBtn(true);
                break;
            case BottomType_PTZ:
                RemoteDVRActivity.isShowingPtz = true;
                switch (BuildConfig.FLAVOR) {
                    case "badvr":
                        MainActivity.this.ptz_group_ll.setVisibility(View.VISIBLE);
                        break;
                    case "afa":
                        if (this.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
                            MainActivity.this.mPtzControlHandler.view_ptz.setVisibility(View.VISIBLE);
                            MainActivity.this.mPtzControlHandler.ptz_prompt_ib.setVisibility(View.VISIBLE);
                            if (Utilities.getShowingPTZPrompt(this)) {
                                PromptDialog ptzPromptDialog = new PromptDialog(this, R.layout.dialog_prompt, "ptzPromptDialog", null, this.getString(R.string.PTZ_Prompt), null, null, true, null);

                                View.OnClickListener notShowPrompt = new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if (!Utilities.getShowingPTZPrompt(MainActivity.this)) {
                                            Utilities.setShowingPTZPrompt(MainActivity.this, true);
                                            ptzPromptDialog.check_iv.setImageDrawable(MainActivity.this.getResources().getDrawable(R.drawable.checkbox_off, null));
                                        }
                                        else {
                                            Utilities.setShowingPTZPrompt(MainActivity.this, false);
                                            ptzPromptDialog.check_iv.setImageDrawable(MainActivity.this.getResources().getDrawable(R.drawable.checkbox_on, null));
                                        }
                                    }};

                                ptzPromptDialog.setCancelable(false);
                                ptzPromptDialog.setNotShowAgainClickListener(notShowPrompt);
                                ptzPromptDialog.setPromptDialogInterface(this);
                                ptzPromptDialog.show();
                            }
                        }
                        else {
                            MainActivity.this.bottom_rl.setVisibility(View.INVISIBLE);
                            MainActivity.this.mPtzHorizontalControlHandler.view_ptz.setVisibility(View.VISIBLE);
                        }
                        break;
                }

                if (MainActivity.this.mBottomType != BottomType.BottomType_PTZ) {
                    Message msg = Message.obtain();
                    msg.what = Event.PEERPTZ_INIT;
                    DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                    app.getEvent().sendMessage(msg);
                }
                break;
            case BottomType_Relay:
                break;
        }

        MainActivity.this.mBottomType = type;
    }

    public void hideAllBottomViews(BottomType nextType) {
        if (this.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
            MainActivity.this.top_main_rl.setVisibility(View.VISIBLE);
        }
        else {
            MainActivity.this.top_main_rl.setVisibility(View.GONE);
        }

        RemoteDVRActivity.isEventPlayingMode = false;
        RemoteDVRActivity.isEventPlayingPlayingMode = false;
        RemoteDVRActivity.isPlayingMode = false;
        RemoteDVRActivity.isShowingPtz = false;
        RemoteDVRActivity.mPlayTime = null;

//        banner_AdView.destroy();
//        banner_AdView.setVisibility(View.GONE);
        banner_AdView.getLayoutParams().height = 0;
        MainActivity.this.functions_rv.setVisibility(View.INVISIBLE);
        MainActivity.this.ptz_group_ll.setVisibility(View.INVISIBLE);

        switch (BuildConfig.FLAVOR) {
            case "badvr":
                MainActivity.this.playing_speed_tv.setVisibility(View.INVISIBLE);
                break;
            case "afa":
                MainActivity.this.mPlaybackControlHandler.view_playback.setVisibility(View.INVISIBLE);
                MainActivity.this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.INVISIBLE);
                if (MainActivity.this.mPtzControlHandler != null) {
                    MainActivity.this.mPtzControlHandler.view_ptz.setVisibility(View.INVISIBLE);
                    MainActivity.this.mPtzControlHandler.ptz_prompt_ib.setVisibility(View.GONE);
                }
                if (MainActivity.this.mPtzHorizontalControlHandler != null) {
                    MainActivity.this.mPtzHorizontalControlHandler.view_ptz.setVisibility(View.INVISIBLE);
                }
                // Phase 1: Hide speed control bar and quick action buttons
                if (MainActivity.this.speed_control_ll != null) {
                    MainActivity.this.speed_control_ll.setVisibility(View.GONE);
                }
                if (MainActivity.this.quick_playback_ib != null) {
                    MainActivity.this.quick_playback_ib.setVisibility(View.GONE);
                }
                if (MainActivity.this.quick_download_ib != null) {
                    MainActivity.this.quick_download_ib.setVisibility(View.GONE);
                }
                break;
        }
    }

    public void clearPlaybackData() {
        switch (BuildConfig.FLAVOR) {
            case "badvr":
                if (MainActivity.this.timeline_rv != null) {
                    MainActivity.this.timeline_rv.setVisibility(View.GONE);
                    MainActivity.this.timeline_rv.mCurrentYear = 0;
                    MainActivity.this.timeline_rv.mCurrentMonth = 0;
                    MainActivity.this.timeline_rv.mCurrentDay = 0;
                }
                if (MainActivity.this.pointer != null)
                    MainActivity.this.pointer.setVisibility(View.GONE);
                if (MainActivity.this.mTimelineAdapter != null
                        && MainActivity.this.mTimelineAdapter.mRecordList != null) {
                    MainActivity.this.mTimelineAdapter.mRecordList.release();
                    MainActivity.this.mTimelineAdapter.mRecordList = null;
                }
                break;
            case "afa":
                if (MainActivity.this.mPlaybackControlHandler.timeline_rv != null) {
                    MainActivity.this.mPlaybackControlHandler.timeline_rv.mCurrentYear = 0;
                    MainActivity.this.mPlaybackControlHandler.timeline_rv.mCurrentMonth = 0;
                    MainActivity.this.mPlaybackControlHandler.timeline_rv.mCurrentDay = 0;
                }

                if (MainActivity.this.mPlaybackControlHandler.mTimelineAdapter != null
                        && MainActivity.this.mPlaybackControlHandler.mTimelineAdapter.mRecordList != null) {
                    MainActivity.this.mPlaybackControlHandler.mTimelineAdapter.mRecordList.release();
                    MainActivity.this.mPlaybackControlHandler.mTimelineAdapter.mRecordList = null;
                }
                break;
        }

        MainActivity.this.mCurrentYear = 0;
        MainActivity.this.mCurrentMonth = 0;
        MainActivity.this.mCurrentDay = 0;

        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }

        Message msg = Message.obtain();
        msg.what = Event.PLAYING_MODE_RELEASE;
        app.getEvent().sendMessage(msg);

        if (MainActivity.this.functions_rv != null && MainActivity.this.mFunctionsAdapter != null) {
            MainActivity.this.mFunctionsAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onBackPressed() {
        if (!RemoteDVRActivity.isPlayingMode && !RemoteDVRActivity.isEventPlayingMode && !RemoteDVRActivity.isEventPlayingPlayingMode) {
            super.onBackPressed();
        }
        else {
            this.setBottomType(BottomType.BottomType_Live);
        }
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
//        view.getParent().requestDisallowInterceptTouchEvent(true);
        Log.e(TAG, "\nPowerfulImageView MotionEvent = " + motionEvent.getAction());
        int row = (int) view.getTag(R.id.item_position_key);
        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_DOWN: {
                switch (row) {
                    case 8:
                        if (!RemoteDVRActivity.isPlayingMode) {
                            if (getResources().getBoolean(R.bool.showPromptText)
                                    && Utilities.getPromptTextSwitch(this)) {
                                View rootView = this.findViewById(android.R.id.content).getRootView();
                                new MaterialTapTargetPrompt.Builder(this)
                                        .setTarget(view)
                                        .setClipToView(rootView)
                                        .setPrimaryText(this.getString(R.string.ID_PROMPT_MICROPHONE_FUNCTION))
                                        .setSecondaryText(this.getString(R.string.ID_PROMPT_MICROPHONE_FUNCTION_DETAIL))
                                        .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                            @Override
                                            public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                    MainActivity.this.showMicrophoneFunction(true);
                                                    ((ImageButton)view).setImageDrawable(MainActivity.this.getDrawable(R.drawable.btn_voice_hover));
                                                }
                                            }
                                        })
                                        .show();
                            }
                            else {
                                MainActivity.this.showMicrophoneFunction(true);
                                ((ImageButton)view).setImageDrawable(MainActivity.this.getDrawable(R.drawable.btn_voice_hover));
                            }
                            return true;
                        }
                        return false;
                }
                break;
            }
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP: {
                switch (row) {
                    case 8:
                        if (!RemoteDVRActivity.isPlayingMode) {
                            if (getResources().getBoolean(R.bool.showPromptText)
                                    && Utilities.getPromptTextSwitch(this)) {
                                View rootView = this.findViewById(android.R.id.content).getRootView();
                                new MaterialTapTargetPrompt.Builder(this)
                                        .setTarget(view)
                                        .setClipToView(rootView)
                                        .setPrimaryText(this.getString(R.string.ID_PROMPT_MICROPHONE_FUNCTION))
                                        .setSecondaryText(this.getString(R.string.ID_PROMPT_MICROPHONE_FUNCTION_DETAIL))
                                        .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                            @Override
                                            public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                    MainActivity.this.showMicrophoneFunction(false);
                                                    ((ImageButton)view).setImageDrawable(MainActivity.this.getDrawable(R.drawable.btn_voice));
                                                }
                                            }
                                        })
                                        .show();
                            }
                            else {
                                MainActivity.this.showMicrophoneFunction(false);
                                ((ImageButton)view).setImageDrawable(MainActivity.this.getDrawable(R.drawable.btn_voice));
                            }
                            return true;
                        }
                        return false;
                }
                break;
            }
        }
        return false;
    }

    @Override
    @android.annotation.SuppressLint("NonConstantResourceId")
    public void onClick(View v) {
        DVRApplication app = (DVRApplication) this.getApplication();
        switch (v.getId()) {
            case R.id.snapshot_ib: {
//                RewardedAd mRewardedAd = new RewardedAd(MainActivity.this, MainActivity.this.getString(R.string.ad_test_id_rewarded));
//                AdUtil.initRewardedAd(MainActivity.this, mRewardedAd, new RewardedAdLoadCallback() {
//                    @Override
//                    public void onRewardedAdLoaded() {
//                        super.onRewardedAdLoaded();
//                        AdUtil.showRewardedAd(MainActivity.this, mRewardedAd, new RewardedAdCallback() {
//                            @Override
//                            public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
//
//                            }
//                        });
//                    }
//
//                    @Override
@android.annotation.SuppressLint("NonConstantResourceId")
//                    public void onRewardedAdFailedToLoad(int i) {
//                        super.onRewardedAdFailedToLoad(i);
//                    }
//                });

                Message msg = Message.obtain();
                msg.what = Event.SNAPSHOT;
                app.getEvent().sendMessage(msg);
                break;
            }

            case R.id.service_ib: {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://lin.ee/1fOspRJ"));
                browserIntent.addCategory(Intent.CATEGORY_BROWSABLE);
                try {
                    startActivity(browserIntent);
                }
                catch (Exception e) {
                    e.printStackTrace();
                    Log.e(TAG, e.toString());
                }
                break;
            }

            // Phase 1: Speed control buttons
            case R.id.speed_1x_tv: {
                setPlaybackSpeed(app, 1.0);
                break;
            }
            case R.id.speed_2x_tv: {
                setPlaybackSpeed(app, 2.0);
                break;
            }
            case R.id.speed_4x_tv: {
                setPlaybackSpeed(app, 4.0);
                break;
            }
            case R.id.speed_8x_tv: {
                setPlaybackSpeed(app, 8.0);
                break;
            }

            // Phase 1: Quick action buttons
            case R.id.quick_playback_ib: {
                startQuickPlayback();
                break;
            }
            case R.id.quick_download_ib: {
                startQuickDownload();
                break;
            }

            // Phase 4: Voice AI search
            case R.id.voice_search_ib: {
                startVoiceSearch();
                break;
            }

            case R.id.function_ib: {
                if (this.isNeedToFilterClicking) {
                    return;
                }

                int row = (int) v.getTag(R.id.item_position_key);
                switch (row) {
                    case 0: {
                        if (!RemoteDVRActivity.isPlayingMode) {
                            if (app.m_bConnected) {
                                app.getEvent().sendEmptyMessage(Event.ASYC_RELESE_RESOURCE);
                            } else {
                                if (getResources().getBoolean(R.bool.showPromptText)
                                        && Utilities.getPromptTextSwitch(this)) {
                                    View rootView = this.findViewById(android.R.id.content).getRootView();
                                    new MaterialTapTargetPrompt.Builder(this)
                                            .setTarget(v)
                                            .setClipToView(rootView)
                                            .setPrimaryText(this.getString(R.string.ID_PROMPT_MANAGE_DVR))
                                            .setSecondaryText(this.getString(R.string.ID_PROMPT_MANAGE_DVR_DETAIL))
                                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                @Override
                                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                        Intent intent = new Intent(MainActivity.this, ManageDvrActivity.class);
                                                        MainActivity.this.startActivityForResult(intent, Meta.GO_TO_MANAGE_DVR_ACTIVITY_REQUEST);
                                                    }
                                                }
                                            })
                                            .show();
                                } else {
                                    Intent intent = new Intent(this, ManageDvrActivity.class);
                                    this.startActivityForResult(intent, Meta.GO_TO_MANAGE_DVR_ACTIVITY_REQUEST);
                                }
                            }
                        } else {
                            ChosenOptionTwoDialog rewindDialog = new ChosenOptionTwoDialog(this, R.layout.dialog_choose_option_two, ChosenOptionTwoDialog.ChosenType.Rewind);
                            rewindDialog.setCancelable(false);
                            rewindDialog.show();
                        }
                        break;
                    }
                    case 1: {
                        if (!RemoteDVRActivity.isPlayingMode) {
                            // Phase 2: Show relay (gate) control dialog
                            if ("afa".equals(BuildConfig.FLAVOR)) {
                                showRelayControlDialog(app);
                            } else {
                                if (getResources().getBoolean(R.bool.showPromptText)
                                        && Utilities.getPromptTextSwitch(this)) {
                                    View rootView = this.findViewById(android.R.id.content).getRootView();
                                    new MaterialTapTargetPrompt.Builder(this)
                                            .setTarget(v)
                                            .setClipToView(rootView)
                                            .setPrimaryText(this.getString(R.string.ID_PROMPT_RELAY_FUNCTION))
                                            .setSecondaryText(this.getString(R.string.ID_PROMPT_RELAY_FUNCTION_DETAIL))
                                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                @Override
                                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                }
                                            })
                                            .show();
                                }
                            }
                        } else {
                            Message msg = Message.obtain();
                            msg.what = Event.PEERSTREAM_REWIND_RESTORE;
                            app.getEvent().sendMessage(msg);
                        }
                        break;
                    }
                    case 2: {
                        if (!RemoteDVRActivity.isPlayingMode) {
                            if (getResources().getBoolean(R.bool.showPromptText)
                                    && Utilities.getPromptTextSwitch(this)) {
                                View rootView = this.findViewById(android.R.id.content).getRootView();
                                new MaterialTapTargetPrompt.Builder(this)
                                        .setTarget(v)
                                        .setClipToView(rootView)
                                        .setPrimaryText(this.getString(R.string.ID_PROMPT_PTZ_FUNCTION))
                                        .setSecondaryText(this.getString(R.string.ID_PROMPT_PTZ_FUNCTION_DETAIL))
                                        .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                            @Override
                                            public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                    MainActivity.this.setBottomType(BottomType.BottomType_PTZ);
                                                }
                                            }
                                        })
                                        .show();
                            } else {
                                MainActivity.this.setBottomType(BottomType.BottomType_PTZ);
                            }
                        } else {
                            Message msg = Message.obtain();
                            msg.what = Event.PEERSTREAM_FORWARD_RESTORE;
                            app.getEvent().sendMessage(msg);
                        }
                        break;
                    }
                    case 3:
                        if (!RemoteDVRActivity.isPlayingMode) {
                            // Phase 1: Simple mute toggle for AFA
                            if ("afa".equals(BuildConfig.FLAVOR)) {
                                this.toggleMute();
                            } else if (getResources().getBoolean(R.bool.showPromptText)
                                    && Utilities.getPromptTextSwitch(this)) {
                                View rootView = this.findViewById(android.R.id.content).getRootView();
                                new MaterialTapTargetPrompt.Builder(this)
                                        .setTarget(v)
                                        .setClipToView(rootView)
                                        .setPrimaryText(this.getString(R.string.ID_PROMPT_VOICE_FUNCTION))
                                        .setSecondaryText(this.getString(R.string.ID_PROMPT_VOICE_FUNCTION_DETAIL))
                                        .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                            @Override
                                            public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                    MainActivity.this.showVoiceFunction();
                                                }
                                            }
                                        })
                                        .show();
                            } else {
                                MainActivity.this.showVoiceFunction();
                            }
                        } else {
                            if (Configuration.ORIENTATION_LANDSCAPE == this.getResources().getConfiguration().orientation) {
                                if (app == null || !app.m_bConnected) {
                                    return;
                                }

                                this.showBackupFunction();
                            } else {
                                if (getResources().getBoolean(R.bool.showPromptText)
                                        && Utilities.getPromptTextSwitch(this)) {
                                    View rootView = this.findViewById(android.R.id.content).getRootView();
                                    new MaterialTapTargetPrompt.Builder(this)
                                            .setTarget(v)
                                            .setClipToView(rootView)
                                            .setPrimaryText(this.getString(R.string.ID_PROMPT_VOICE_FUNCTION))
                                            .setSecondaryText(this.getString(R.string.ID_PROMPT_VOICE_FUNCTION_DETAIL))
                                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                @Override
                                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                        MainActivity.this.showVoiceFunction();
                                                    }
                                                }
                                            })
                                            .show();
                                } else {
                                    MainActivity.this.showVoiceFunction();
                                }
                            }
                        }
                        break;
                    case 4:
                        switch (BuildConfig.FLAVOR) {
                            case "afa":
                                toggleSplitScreen();
                                break;
                            default:
                                if (!RemoteDVRActivity.isPlayingMode) {
                                    if (getResources().getBoolean(R.bool.showPromptText)
                                            && Utilities.getPromptTextSwitch(this)) {
                                        View rootView = this.findViewById(android.R.id.content).getRootView();
                                        new MaterialTapTargetPrompt.Builder(this)
                                                .setTarget(v)
                                                .setClipToView(rootView)
                                                .setPrimaryText(this.getString(R.string.ID_PROMPT_RESET_SCREEN_FUNCTION))
                                                .setSecondaryText(this.getString(R.string.ID_PROMPT_RESET_SCREEN_FUNCTION_DETAIL))
                                                .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                    @Override
                                                    public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                        if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                            MainActivity.this.showResetScreenFunction();
                                                        }
                                                    }
                                                })
                                                .show();
                                    } else {
                                        MainActivity.this.showResetScreenFunction();
                                    }
                                } else {
                                    if (Configuration.ORIENTATION_LANDSCAPE == this.getResources().getConfiguration().orientation) {
                                        this.stopPlayingMode();
                                    } else {
                                        MainActivity.this.showResetScreenFunction();
                                    }
                                }
                                break;
                        }
                        break;
                    case 5: {
                        switch (BuildConfig.FLAVOR) {
                            case "afa":
                                startVoiceSearch();
                                break;
                            default:
                                if (getResources().getBoolean(R.bool.showPromptText)
                                        && Utilities.getPromptTextSwitch(this)) {
                                    View rootView = this.findViewById(android.R.id.content).getRootView();
                                    new MaterialTapTargetPrompt.Builder(this)
                                            .setTarget(v)
                                            .setClipToView(rootView)
                                            .setPrimaryText(this.getString(R.string.ID_PROMPT_QUALITY_FUNCTION))
                                            .setSecondaryText(this.getString(R.string.ID_PROMPT_QUALITY_FUNCTION_DETAIL))
                                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                @Override
                                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                        MainActivity.this.showQualityFunction();
                                                    }
                                                }
                                            })
                                            .show();
                                } else {
                                    MainActivity.this.showQualityFunction();
                                }
                                break;
                        }
                        break;
                    }
                    case 6: {
                        if (!RemoteDVRActivity.isPlayingMode) {
                            switch (BuildConfig.FLAVOR) {
                                case "afa":
                                    // Phase 5: skip selector overlay, go straight into playback
                                    enterPlaybackAtMostRecent();
                                    break;
                                default:
                                    if (getResources().getBoolean(R.bool.showPromptText)
                                            && Utilities.getPromptTextSwitch(this)) {
                                        View rootView = this.findViewById(android.R.id.content).getRootView();
                                        new MaterialTapTargetPrompt.Builder(this)
                                                .setTarget(v)
                                                .setClipToView(rootView)
                                                .setPrimaryText(this.getString(R.string.ID_PROMPT_PLAY_BACK_FUNCTION))
                                                .setSecondaryText(this.getString(R.string.ID_PROMPT_PLAY_BACK_FUNCTION_DETAIL))
                                                .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                    @Override
                                                    public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                        if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                            MainActivity.this.showPlaybackFunction(true, false);
                                                        }
                                                    }
                                                })
                                                .show();
                                    } else {
                                        MainActivity.this.showPlaybackFunction(true, false);
                                    }
                                    break;
                            }
                        } else {
                            if (Configuration.ORIENTATION_LANDSCAPE == this.getResources().getConfiguration().orientation) {
                                Message msg = Message.obtain();
                                msg.what = Event.PEERSTREAM_FORWARD;
                                app.getEvent().sendMessage(msg);
                            } else {
                                this.stopPlayingMode();
                            }
                        }
                        break;
                    }
                    case 7: {
                        if (!RemoteDVRActivity.isPlayingMode) {
                            switch (BuildConfig.FLAVOR) {
                                case "badvr":
                                    if (getResources().getBoolean(R.bool.showPromptText)
                                            && Utilities.getPromptTextSwitch(this)) {
                                        View rootView = this.findViewById(android.R.id.content).getRootView();
                                        new MaterialTapTargetPrompt.Builder(this)
                                                .setTarget(v)
                                                .setClipToView(rootView)
                                                .setPrimaryText(this.getString(R.string.ID_PROMPT_NOTIFICATION_FUNCTION))
                                                .setSecondaryText(this.getString(R.string.ID_PROMPT_NOTIFICATION_FUNCTION_DETAIL))
                                                .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                    @Override
                                                    public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                        if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                            MainActivity.this.showNotificationFunction();
                                                        }
                                                    }
                                                })
                                                .show();
                                    } else {
                                        MainActivity.this.showNotificationFunction();
                                    }
                                    break;
                                case "afa":
                                    MainActivity.this.showVoiceFunction();
                                    break;
                            }

                        } else {
                            if (Configuration.ORIENTATION_LANDSCAPE == this.getResources().getConfiguration().orientation) {
                                if (getResources().getBoolean(R.bool.showPromptText)
                                        && Utilities.getPromptTextSwitch(this)) {
                                    View rootView = this.findViewById(android.R.id.content).getRootView();
                                    new MaterialTapTargetPrompt.Builder(this)
                                            .setTarget(v)
                                            .setClipToView(rootView)
                                            .setPrimaryText(this.getString(R.string.ID_PROMPT_VOICE_FUNCTION))
                                            .setSecondaryText(this.getString(R.string.ID_PROMPT_VOICE_FUNCTION_DETAIL))
                                            .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                @Override
                                                public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                    if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                        MainActivity.this.showVoiceFunction();
                                                    }
                                                }
                                            })
                                            .show();
                                } else {
                                    MainActivity.this.showVoiceFunction();
                                }
                            }
                        }
                        break;
                    }
                    case 8: {
                        switch (BuildConfig.FLAVOR) {
                            case "afa":
                                startQuickDownload();
                                break;
                            default:
                                if (RemoteDVRActivity.isPlayingMode) {
                                    if (Configuration.ORIENTATION_LANDSCAPE == this.getResources().getConfiguration().orientation) {
                                        if (getResources().getBoolean(R.bool.showPromptText)
                                                && Utilities.getPromptTextSwitch(this)) {
                                            View rootView = this.findViewById(android.R.id.content).getRootView();
                                            new MaterialTapTargetPrompt.Builder(this)
                                                    .setTarget(v)
                                                    .setClipToView(rootView)
                                                    .setPrimaryText(this.getString(R.string.ID_PROMPT_RESET_SCREEN_FUNCTION))
                                                    .setSecondaryText(this.getString(R.string.ID_PROMPT_RESET_SCREEN_FUNCTION_DETAIL))
                                                    .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                        @Override
                                                        public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                            if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                                MainActivity.this.showResetScreenFunction();
                                                            }
                                                        }
                                                    })
                                                    .show();
                                        } else {
                                            MainActivity.this.showResetScreenFunction();
                                        }
                                    } else {
                                        if (app == null || !app.m_bConnected) {
                                            return;
                                        }
                                        this.showBackupFunction();
                                    }
                                }
                                break;
                        }
                        break;
                    }
                    case 9: {
                        switch (BuildConfig.FLAVOR) {
                            case "afa":
                                showSettingsDialog();
                                break;
                            default:
                                if (!RemoteDVRActivity.isPlayingMode) {
                                    if (AppUtility.getBooleanForNeedingFilterHardwareDecoding(this) && !app.m_bConnected) {
                                        return;
                                    }

                                    if (getResources().getBoolean(R.bool.showPromptText)
                                            && Utilities.getPromptTextSwitch(this)) {
                                        View rootView = this.findViewById(android.R.id.content).getRootView();
                                        new MaterialTapTargetPrompt.Builder(this)
                                                .setTarget(v)
                                                .setClipToView(rootView)
                                                .setPrimaryText(this.getString(R.string.ID_PROMPT_SETTING_FUNCTION))
                                                .setSecondaryText(this.getString(R.string.ID_PROMPT_SETTING_FUNCTION_DETAIL))
                                                .setPromptStateChangeListener(new MaterialTapTargetPrompt.PromptStateChangeListener() {
                                                    @Override
                                                    @android.annotation.SuppressLint("NonConstantResourceId")
                                                    public void onPromptStateChanged(@NonNull MaterialTapTargetPrompt prompt, int state) {
                                                        if (MaterialTapTargetPrompt.STATE_DISMISSED == state) {
                                                            if (app.m_bConnected) {
                                                                HashMap<String, Object> sentMap = new HashMap<>();
                                                                String key = remotedvr.swiftconnection.Meta.IS_NEEDED_TO_SHOW_SETTING_PROMPT;
                                                                sentMap.put(key, Boolean.valueOf(true));
                                                                MainActivity.this.pauseStreamView(true, sentMap);
                                                            }
                                                            else {
                                                                Intent intent1 = new Intent(MainActivity.this, SystemInfoViewActivity.class);
                                                                intent1.putExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, MainActivity.this.IsPushNotificationRegistered());
                                                                MainActivity.this.startActivityForResult(intent1, Meta.GO_TO_SYSTEM_INFO_VIEW_REQUEST);
                                                            }
                                                        }
                                                    }
                                                })
                                                .show();
                                    } else {
                                        if (app.m_bConnected) {
                                            HashMap<String, Object> sentMap = new HashMap<>();
                                            String key = remotedvr.swiftconnection.Meta.IS_NEEDED_TO_SHOW_SETTING_PROMPT;
                                            sentMap.put(key, Boolean.valueOf(true));
                                            MainActivity.this.pauseStreamView(true, sentMap);
                                        }
                                        else {
                                            Intent intent1 = new Intent(MainActivity.this, SystemInfoViewActivity.class);
                                            intent1.putExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, MainActivity.this.IsPushNotificationRegistered());
                                            MainActivity.this.startActivityForResult(intent1, Meta.GO_TO_SYSTEM_INFO_VIEW_REQUEST);
                                        }
                                    }
                                } else {
                                    if (Configuration.ORIENTATION_LANDSCAPE == this.getResources().getConfiguration().orientation) {
                                    } else {
                                        ChosenOptionTwoDialog forwardDialog = new ChosenOptionTwoDialog(this, R.layout.dialog_choose_option_two, ChosenOptionTwoDialog.ChosenType.Forward);
                                        forwardDialog.setCancelable(false);
                                        forwardDialog.show();
                                    }
                                }
                                break;
                        }
                        break;
                    }
                }
                break;
            }
            case R.id.ptz_auto_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_AUTO;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_focusfront_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_FOCUSIN;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_focusbehind_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_FOCUSOUT;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_return_iv: {
                RemoteDVRActivity.isShowingPtz = false;
                if (this.ptz_group_ll != null) {
                    this.ptz_group_ll.setVisibility(View.INVISIBLE);
                }
                if (this.functions_rv != null) {
                    this.functions_rv.setVisibility(View.VISIBLE);
                }
                if (this.snapshot_ib != null) {
                    this.snapshot_ib.setVisibility(View.VISIBLE);
                }

                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_RELEASE;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_zoom_in_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_ZOOMIN;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_zoom_out_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_ZOOMOUT;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_control_iv: {
//                Message msg = Message.obtain();
//                msg.what = Event.PEERPTZ_MOVE;
//                PointF value = (PointF) msg.obj;
//                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_osd_iv: {
//                Message msg = Message.obtain();
//                msg.what = Event.TWOWAY_START;
//                msg.arg1 = 0;
//                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_first_camera_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_IRISOPEN;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_second_camera_iv: {
                Message msg = Message.obtain();
                msg.what = Event.PEERPTZ_IRISCLOSE;
                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_delete_iv: {
//                Message msg = Message.obtain();
//                msg.what = Event.TWOWAY_START;
//                msg.arg1 = 0;
//                app.getEvent().sendMessage(msg);
                break;
            }
            case R.id.ptz_set_flag_iv:
                this.isGoingToFlag = false;
                if (this.pvOptionsForPTZ != null) {
                    this.pvOptionsForPTZ.show();
                }
                break;
            case R.id.ptz_start_flag_iv:
                this.isGoingToFlag = true;
                if (this.pvOptionsForPTZ != null) {
                    this.pvOptionsForPTZ.show();
                }
                break;
            case R.id.custom_ad_iv: {
                MainActivity.this.mLock.lock();

                if (MainActivity.this.mCurrentCustomAdIndex < MainActivity.this.mAllAds.size()) {
                    CustomAd theCustomAd = MainActivity.this.mAllAds.get(MainActivity.this.mCurrentCustomAdIndex);
                    if (theCustomAd.click_url == null || theCustomAd.click_url.isEmpty()) {
                        MainActivity.this.mLock.unlock();
                        return;
                    }
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(theCustomAd.click_url));
                    boolean openSuccessful = true;
                    try {
                        startActivity(browserIntent);
                    }
                    catch (Exception e) {
                        openSuccessful = false;
                        e.printStackTrace();
                        Log.e(TAG, e.toString());
                    }
                    finally {
                        if (openSuccessful) {
                            ApiHandler.putClickedCount(theCustomAd.id, new Callback() {
                                @Override
                                public void onFailure(@NotNull Call call, @NotNull IOException e) {

                                }

                                @Override
                                public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {

                                }
                            });
                        }
                    }
                }

                MainActivity.this.mLock.unlock();
                break;
            }
        }
    }

    private void showVoiceFunction() {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }

        if (app.getPreference() != null) {
            if (app.getPreference().getAudioChBits() == 0) {
                ChosenOptionTwoDialog chosenChannelSoundOnDialog = new ChosenOptionTwoDialog(this, R.layout.dialog_choose_option_two, ChosenOptionTwoDialog.ChosenType.ChannelSound);
                chosenChannelSoundOnDialog.setCancelable(false);
                chosenChannelSoundOnDialog.show();
            } else {
                Message msg = Message.obtain();
                msg.what = Event.PEERSTREAM_SOUND_OFF;
                app.getEvent().sendMessage(msg);
            }
        }
    }

    private void toggleSplitScreen() {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app == null || !app.m_bConnected) return;

        try {
            if (this.mChannelDivide == 1) {
                // Currently single → switch to 4-split
                this.gotoNextVisual(remotedvr.swiftconnection.Meta.MAX_DIVIDE_AMOUNT, 0);
                Toast.makeText(this, getString(R.string.split_multi), Toast.LENGTH_SHORT).show();
            } else {
                // Currently multi → switch to single (current channel)
                int currentVisualId = RemoteDVRActivity.mChannelVisualId;
                this.gotoNextVisual(1, currentVisualId);
                Toast.makeText(this, getString(R.string.split_single), Toast.LENGTH_SHORT).show();
            }
        } catch (NullPointerException e) {
            Log.w(TAG, "toggleSplitScreen: device not ready yet");
        }
        if (this.mFunctionsAdapter != null) {
            this.mFunctionsAdapter.notifyDataSetChanged();
        }
    }

    public void showResetScreenFunction() {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }

        Message msg = Message.obtain();
        msg.what = Event.RESET_SCREEN;
        app.getEvent().sendMessage(msg);
    }

    private void showQualityFunction() {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }

        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_SET_ACTIVE;
        msg.arg1 = app.getPreference().getStreamActive() == 0 ? 1 : 0; //1為高畫質; 0為低畫質
        app.getEvent().sendMessage(msg);
    }

    /**
     * Phase 5: Enter playback mode and auto-seek to the most recent recording.
     * Replaces the AFA selector overlay flow.
     */
    /** Wait for the playback view to finish inflating + first measurement
     *  before auto-seek runs. The handler relies on PlaybackControlHandler
     *  having a non-zero bottom_line width when it positions the pointer. */
    private static final long AUTO_SEEK_DELAY_MS = 800;

    public void enterPlaybackAtMostRecent() {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }
        // Phase 5: skip MyTimeSearchActivity entirely. Enter the in-MainActivity
        // playback view directly, then auto-seek to the most recent recording.
        this.pauseStreamView(true, null);
        Calendar today = Calendar.getInstance();
        this.mCurrentYear = today.get(Calendar.YEAR);
        this.mCurrentMonth = today.get(Calendar.MONTH) + 1;
        this.mCurrentDay = today.get(Calendar.DAY_OF_MONTH);
        this.mCurrentHour = today.get(Calendar.HOUR_OF_DAY);
        this.mCurrentMinute = today.get(Calendar.MINUTE);
        this.mCurrentSecond = today.get(Calendar.SECOND);
        RemoteDVRActivity.isPlayingMode = true;
        this.setBottomType(BottomType.BottomType_Playback);
        if (this.mPlaybackControlHandler != null) {
            this.mPlaybackControlHandler.updateDayLabel();
        }
        new Handler(Looper.getMainLooper()).postDelayed(this::autoSeekMostRecentRecording, AUTO_SEEK_DELAY_MS);
    }

    /**
     * Phase 5: Find the most recent day with recordings (back up to 12 months)
     * via PeerRecordList.getRecordedDaysOfMonth, then load that day and seek
     * to the latest segment.
     */
    public void autoSeekMostRecentRecording() {
        DVRApplication app = (DVRApplication) getApplication();
        if (app == null || !app.m_bConnected || app.getPeer() == null) return;

        new Thread(() -> {
            try {
                remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList rl =
                        new remotedvr.swiftconnection.Native.PeerSDK.Peer.RecordList.PeerRecordList();
                // 必須先註冊到 peer，否則 native list 為 null，所有查詢回傳 null
                app.getPeer().createRecordList(rl);
                int[] found = com.icatchinc.dvr.playback.RecentRecordingFinder.findMostRecent(
                        Calendar.getInstance(), rl::getRecordedDaysOfMonth);
                if (found == null) {
                    runOnUiThread(() -> android.widget.Toast.makeText(this,
                            "12 個月內查無錄影", android.widget.Toast.LENGTH_SHORT).show());
                    return;
                }

                final int foundYear = found[0], foundMonth = found[1], foundDay = found[2];
                final Calendar target = Calendar.getInstance();
                target.set(foundYear, foundMonth - 1, foundDay, 0, 0, 0);
                runOnUiThread(() -> {
                    this.mCurrentYear = foundYear;
                    this.mCurrentMonth = foundMonth;
                    this.mCurrentDay = foundDay;
                    if (this.mPlaybackControlHandler != null) {
                        this.mPlaybackControlHandler.updateDayLabel();
                        this.setSpanData(this.mPlaybackControlHandler.mOneDistanceOfSecond,
                                0, foundYear, foundMonth, foundDay, true);
                    }
                    this.goToTheDateForPlaying(target);
                    this.reapplyNoVideoMaskIfEnabled();
                });
            } catch (Throwable t) {
                Log.e(TAG, "autoSeekMostRecentRecording failed", t);
                runOnUiThread(() -> android.widget.Toast.makeText(this,
                        "查詢最近錄影失敗", android.widget.Toast.LENGTH_SHORT).show());
            }
        }, "auto-seek-recent").start();
    }

    /**
     * Phase 5: show calendar overlay to pick a playback day.
     */
    private com.icatchinc.dvr.widget.CalendarOverlayView mCalendarOverlay;

    public void showCalendarOverlay() {
        if (mCalendarOverlay == null) {
            mCalendarOverlay = new com.icatchinc.dvr.widget.CalendarOverlayView(this);
            android.view.ViewGroup root = findViewById(android.R.id.content);
            root.addView(mCalendarOverlay,
                    new android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        }
        Calendar initial = Calendar.getInstance();
        initial.set(this.mCurrentYear, this.mCurrentMonth - 1, this.mCurrentDay);
        long dvrId = -1;
        try {
            DVRApplication app = (DVRApplication) getApplication();
            if (app != null && app.getPreference() != null) {
                dvrId = app.getPreference().getID();
            }
        } catch (Throwable t) {
            Log.w(TAG, "showCalendarOverlay: getPreference().getID() threw", t);
        }
        if (dvrId < 0) {
            // No connected DVR — opening the calendar makes no sense; bail.
            android.widget.Toast.makeText(this, R.string.msg_calendar_need_connect, android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        mCalendarOverlay.show(initial, dvrId, picked -> {
            this.mCurrentYear = picked.get(Calendar.YEAR);
            this.mCurrentMonth = picked.get(Calendar.MONTH) + 1;
            this.mCurrentDay = picked.get(Calendar.DAY_OF_MONTH);
            if (this.mPlaybackControlHandler != null) {
                this.mPlaybackControlHandler.updateDayLabel();
                this.setSpanData(this.mPlaybackControlHandler.mOneDistanceOfSecond,
                        0, this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay, true);
            }
            this.goToTheDateForPlaying(picked);
            this.reapplyNoVideoMaskIfEnabled();
        });
    }

    public void showPlaybackFunction(boolean isFromStartBtn, boolean isForEventPlayback) {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            switch (BuildConfig.FLAVOR) {
                case "badvr": {
                    Intent intent = new Intent(MainActivity.this, BackupFilesActivity.class);
                    MainActivity.this.startActivity(intent);
                    break;
                }
            }
        }
        else {
            this.pauseStreamView(true, null);
            Intent intent = new Intent(MainActivity.this, MyTimeSearchActivity.class);
            intent.putExtra(remotedvr.swiftconnection.Meta.PLAY_TYPE, TimeSearchActivity.TimeSearch_Play);
            intent.putExtra(remotedvr.swiftconnection.Meta.PLAY_CHANNEL, app.getPreference().getVideoChbits());
            intent.putExtra(remotedvr.swiftconnection.Meta.PLAY_DIVIDE, app.getPreference().getDivide());
            intent.putExtra(remotedvr.swiftconnection.Meta.PLAY_VISUALID, app.getPreference().getVisualID());
            intent.putExtra(remotedvr.swiftconnection.Meta.IS_FROM_START_BTN_KEY, isFromStartBtn);
            intent.putExtra(remotedvr.swiftconnection.Meta.IS_FOR_EVENT_PLAYBACK, isForEventPlayback);
            MainActivity.this.startActivityForResult(intent, Meta.GO_TO_CALENDAR_ACTIVITY_REQUEST);
        }
    }

    private void showNotificationFunction() {
        Intent intent = new Intent(this, HistoryActivity.class);
        intent.putExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, this.IsPushNotificationRegistered());
        this.startActivity(intent);
    }

    private void showMicrophoneFunction(boolean isDownTouch) {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }

        Message msg = Message.obtain();
        if (isDownTouch) {
            msg.what = Event.TWOWAY_START;
        } else {
            msg.what = Event.TWOWAY_STOP;
        }

        msg.arg1 = 0;
        app.getEvent().sendMessage(msg);
    }

    private void showBackupFunction() {
        if (!this.getResources().getBoolean(R.bool.showBackup)) {
            return;
        }

        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }
        Intent intent = new Intent();
        long[] backupTimeDuration = new long[2];

        Calendar c = Calendar.getInstance();
        /*Andi129+ S backup when no mark in mark out bug*/
        if (null != mPlayTime) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-M-yyyy hh:mm:ss", java.util.Locale.getDefault());
            String dateInString = mPlayTime.getDay()+"-"+mPlayTime.getMonth()+"-"+mPlayTime.getYear()+" "+mPlayTime.getHour()+":"+mPlayTime.getMinute()+":"+mPlayTime.getSecond();
            try {
                Date date = sdf.parse(dateInString);
                backupTimeDuration[0] = date.getTime();
                backupTimeDuration[1] = date.getTime() + BackupActivity.DEAULT_BACKUP_DURRATION;
            }
            catch(ParseException e){
                e.printStackTrace();
            }
            Log.i(TAG, dateInString);
        }
        else {
            /*Andi129+ E backup when no mark in mark out bug*/
            backupTimeDuration[0] = c.getTimeInMillis() - BackupActivity.DEAULT_BACKUP_DURRATION;
            backupTimeDuration[1] = c.getTimeInMillis() ;
            //Andi129+ backup when no mark in mark out bug
        }

        intent.putExtra(BackupActivity.TIMESET, backupTimeDuration);
        intent.setClass(this, BackupActivity.class);
        this.startActivity(intent);
    }

    public void stopPlayingMode() {
        this.setBottomType(BottomType.BottomType_Live);

        if (MainActivity.this.progressBar != null) {
            MainActivity.this.progressBar.setVisibility(View.INVISIBLE);
        }
        this.isNeedToFilterClicking = false;

        int column = 5;
        if (this.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            if (!isPlayingMode) {
                column = 10;
            }
            else {
                column = 9;
            }
        }
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, column);
        this.functions_rv.setLayoutManager(gridLayoutManager);
        this.mFunctionsAdapter.notifyDataSetChanged();
        this.clearPlaybackData();
    }

    private android.view.View mDownloadStatusBar;
    private android.widget.TextView mDownloadStatusText;
    private android.widget.ProgressBar mDownloadProgressBar;

    private void ensureDownloadStatusViews() {
        if (mDownloadStatusBar == null) {
            mDownloadStatusBar = findViewById(R.id.download_status_bar);
            mDownloadStatusText = findViewById(R.id.tv_download_status);
            mDownloadProgressBar = findViewById(R.id.pb_download);
        }
    }

    private void showDownloadProgress(int percent) {
        ensureDownloadStatusViews();
        if (mDownloadStatusBar == null) return;
        mDownloadStatusBar.setVisibility(View.VISIBLE);
        if (mDownloadProgressBar != null) mDownloadProgressBar.setProgress(percent);
        if (mDownloadStatusText != null) {
            mDownloadStatusText.setText(getString(R.string.downloading_percent, percent));
        }
    }

    private void hideDownloadStatus() {
        ensureDownloadStatusViews();
        if (mDownloadStatusBar != null) mDownloadStatusBar.setVisibility(View.GONE);
    }

    /**
     * Task H: when in multi-panel mode (divide > 1), hide single-channel-only
     * controls (quick download/playback, speed). They re-appear in single view.
     * Mute/snapshot/layout-switch stay visible regardless.
     */
    private void updateControlsForLayoutMode(int divide) {
        boolean isSingleView = (divide == 1);
        int single = isSingleView ? View.VISIBLE : View.GONE;
        if (this.quick_download_ib != null) this.quick_download_ib.setVisibility(single);
        if (this.quick_playback_ib != null) this.quick_playback_ib.setVisibility(single);
        if (this.playing_speed_tv != null) this.playing_speed_tv.setVisibility(single);
    }

    private void showDownloadError() {
        ensureDownloadStatusViews();
        if (mDownloadStatusBar == null) return;
        mDownloadStatusBar.setVisibility(View.VISIBLE);
        if (mDownloadStatusText != null) mDownloadStatusText.setText(R.string.download_failed);
        if (mDownloadProgressBar != null) mDownloadProgressBar.setProgress(0);
        Toast.makeText(this, R.string.download_failed_retry, Toast.LENGTH_LONG).show();
    }

    public void doBackup() {
        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
        if (app == null || !app.m_bConnected) {
            return;
        }

        this.mIsBackup = true;
        this.m_selected_channel_bits = Utilities.getChannelBits(this.mPlaybackControlHandler.mChannelsHandler.m_selected_channels);
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_DO_BACKUP;
        Bundle bundle = new Bundle();
        bundle.putSerializable(remotedvr.swiftconnection.Meta.SELECTED_CHANNELS_KEY, this.mPlaybackControlHandler.mChannelsHandler.m_selected_channels);
        msg.setData(bundle);
        app.getEvent().sendMessage(msg);
    }

    private void handleConnectedAction() {
        if (MainActivity.this.progressBar != null) {
            MainActivity.this.progressBar.setVisibility(View.INVISIBLE);
        }

        if (this.dvr_name_tv != null) {
            this.dvr_name_tv.setText(this.mPendingConnectionDVRname);
        }

        if (this.channel_tv != null) {
            this.channel_tv.setText("CH01 - CH04");
        }

        if (this.kbps_rl != null) {
            this.kbps_rl.setVisibility(View.VISIBLE);
        }

        if (this.connected_status_iv != null) {
            Glide.with(this).load(R.drawable.btn_online).into(this.connected_status_iv);
        }

        if (this.functions_rv != null && this.mFunctionsAdapter != null) {
            this.mFunctionsAdapter.notifyDataSetChanged();
        }

        DVRApplication mApp = (DVRApplication) MainActivity.this.getApplication();
        if (MainActivity.this.stream_tv != null) {
            if (mApp.getPreference().getStreamActive() == 0) {
                MainActivity.this.stream_tv.setText(this.getString(R.string.ID_LABEL_SUB_STREAM));
            } else {
                MainActivity.this.stream_tv.setText(this.getString(R.string.ID_LABEL_MAIN_STREAM));
            }
        }

        if (this.mPlaybackControlHandler == null
                || this.mPlaybackControlHandler.mChannelsHandler == null
                || this.mEventPlaybackControlHandler == null
                || this.mEventPlaybackControlHandler.mChannelsHandler == null)
        {
            return;
        }

        this.mPlaybackControlHandler.mChannelsHandler.setChannels();
        this.mEventPlaybackControlHandler.mChannelsHandler.setChannels();

        // Debug: if no-video flag on, drop video frames once first frame arrives
        if (isDebugNoVideo()) {
            new Handler(Looper.getMainLooper()).postDelayed(this::applyDebugNoVideoMask, 2500);
        }

        this.mConnectedTime = 0;
        if (this.mConnectedTimer == null) {
            this.mConnectedTimer = new Timer();
            this.mConnectedTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    MainActivity.this.mConnectedTime += 1;
                    Message message = mWorkerHandler.obtainMessage(Meta.SHOW_CONNECTED_TIME_MESSAGE);
                    message.sendToTarget();
                }
            }, 1000, 1000);
        }
    }

    private void handleDisconnectedAction() {
        this.mCurrentYear = 0;
        this.mCurrentMonth = 0;
        this.mCurrentDay = 0;
        this.mCurrentHour = 0;
        this.mCurrentMinute = 0;
        this.mCurrentSecond = 0;

        RemoteDVRActivity.isShowingPtz = false;
        RemoteDVRActivity.mPTZ = null;

        if (this.bottom_main_rl != null && super.mGLView != null) {
            this.bottom_main_rl.removeView(super.mGLView);
            super.mGLView = this.createGLPanel(this.getResources().getConfiguration().orientation);
            this.bottom_main_rl.addView(super.mGLView, 0);
            super.mGLView.setZoomable(super.mGLView.isZoomable());

            DVRApplication mApp = (DVRApplication) MainActivity.this.getApplication();
            if (mApp != null && mApp.m_bConnected) {
                mGLView.changeBackgroundColor(Color.TRANSPARENT);
                if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                    if (mApp.getDispatcher() != null) {
                        mApp.getDispatcher().setVideoRender(mGLView.getRender());
                    }
                } else {
                    if (mDispatcherForPlayingMode != null) {
                        mDispatcherForPlayingMode.setVideoRender(mGLView.getRender());
                    }
                }
            }
        }

        if (this.dvr_name_tv != null) {
            this.dvr_name_tv.setText("");
        }

        if (this.channel_tv != null) {
            this.channel_tv.setText("");
        }

        if (MainActivity.this.progressBar != null) {
            MainActivity.this.progressBar.setVisibility(View.INVISIBLE);
        }

        if (this.connected_status_iv != null && !this.isDestroyed()) {
            Glide.with(this).load(R.drawable.btn_offline).into(this.connected_status_iv);
        }

        if (this.functions_rv != null && this.mFunctionsAdapter != null) {
            this.mFunctionsAdapter.notifyDataSetChanged();
        }

        if (this.connected_status_time_tv != null) {
            this.connected_status_time_tv.setText("");
        }

        if (this.kbps_rl != null) {
            this.kbps_rl.setVisibility(View.GONE);
        }

        if (this.kbps_tv != null) {
            this.kbps_tv.setText("kbps");
        }

        if (this.kbps_progressBar != null) {
            this.kbps_progressBar.setProgress(0);
        }

        this.isNeedToFilterClicking = false;
        if (this.progressBar != null) {
            this.progressBar.setVisibility(View.INVISIBLE);
        }
        
        this.mConnectedTime = 0;
        if (this.mConnectedTimer != null) {
            this.mConnectedTimer.cancel();
            this.mConnectedTimer = null;
        }
    }

    private GLPanel createGLPanel(int orientation) {
        GLPanel glPanel = new GLPanel(this);
        WindowManager window = (WindowManager) this.getSystemService(Context.WINDOW_SERVICE);
        Display display = window.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        int width = size.x;
        int height = size.y;
        RelativeLayout.LayoutParams layoutParams;
        if (Configuration.ORIENTATION_PORTRAIT == orientation) {
            layoutParams = new RelativeLayout.LayoutParams(width, width * 3 / 4);
        }
        else {
            layoutParams = new RelativeLayout.LayoutParams(width, height);
        }
        layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        glPanel.setLayoutParams(layoutParams);
        attachSwipeChannelGesture(glPanel);
        return glPanel;
    }

    /**
     * Phase 2: horizontal swipe on the LIVE/playback view to switch single
     * channel forward/backward. Only fires in single-channel mode (divide==1)
     * and when there are multiple physical channels. Vertical drags and zoom
     * gestures are left to GLPanel by returning false from onTouch.
     */
    private void attachSwipeChannelGesture(final GLPanel glPanel) {
        final GestureDetector detector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;
                        float dx = e2.getX() - e1.getX();
                        float dy = e2.getY() - e1.getY();
                        // Require predominantly horizontal motion + decent velocity
                        if (Math.abs(dx) < 120) return false;
                        if (Math.abs(dx) < Math.abs(dy) * 1.5f) return false;
                        if (Math.abs(velocityX) < 400) return false;
                        return swipeToAdjacentChannel(dx < 0 ? +1 : -1);
                    }
                });
        glPanel.setOnTouchListener((v, ev) -> {
            detector.onTouchEvent(ev);
            return false; // don't consume — let GLPanel handle zoom/click
        });
    }

    /**
     * @param direction +1 = next channel, -1 = previous
     * @return true if a switch was issued
     */
    private boolean swipeToAdjacentChannel(int direction) {
        DVRApplication app = (DVRApplication) getApplication();
        if (app == null || !app.m_bConnected) return false;
        if (this.mChannelDivide != 1) return false; // only in single mode
        if (this.isPlayingMode) return false;       // playback handled elsewhere
        try {
            int total = app.getPeer().getChannels().length;
            if (total <= 1) return false;
            int cur = RemoteDVRActivity.mChannelVisualId;
            int next = ((cur + direction) % total + total) % total;
            this.gotoNextVisual(1, next);
            return true;
        } catch (NullPointerException e) {
            Log.w(TAG, "swipeToAdjacentChannel: peer not ready");
            return false;
        }
    }

    private void setChannelText() {
        if (this.channel_tv != null) {
            int channelDivide;
            int channelVisualId;
//            if (!this.isPlayingMode) {
                channelDivide = this.mChannelDivide;
                channelVisualId = RemoteDVRActivity.mChannelVisualId;
//            }
//            else {
//                channelDivide = this.mChannelDivideForPlayingMode;
//                channelVisualId = this.mChannelVisualIdForPlayingMode;
//            }

            if (channelDivide == remotedvr.swiftconnection.Meta.MAX_DIVIDE_AMOUNT) {
                MainActivity.this.channel_tv.setText("CH01 - CH04");
            } else {
                switch (channelVisualId) {
                    case 0:
                        MainActivity.this.channel_tv.setText("CH01");
                        break;
                    case 1:
                        MainActivity.this.channel_tv.setText("CH02");
                        break;
                    case 2:
                        MainActivity.this.channel_tv.setText("CH03");
                        break;
                    case 3:
                        MainActivity.this.channel_tv.setText("CH04");
                        break;
                    default:
                        MainActivity.this.channel_tv.setText("CH01 - CH04");
                        break;
                }
            }
        }
    }

    public void setChannelSound(int visualId, boolean isMuteOn, boolean isAutoSoundOn) {
        Message msg = Message.obtain();

        if (!isAutoSoundOn && !isMuteOn) {
            msg.what = Event.PEERSTREAM_SOUND_ON;
            msg.arg1 = visualId;
        }
        else if (isAutoSoundOn) {
            msg.what = Event.PEERSTREAM_AUTO_SOUND_ON;
        }
        else {
            msg.what = Event.PEERSTREAM_SOUND_OFF;
        }
        DVRApplication app = (DVRApplication) this.getApplication();
        app.getEvent().sendMessage(msg);
    }
    public void set_play(double value) {
        if (isStreamPause == true) {

            mStreamForPlayingMode.start();
            this.resetStreamView(RemoteDVRActivity.isStreamPause);
            this.sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.START_PLAYBACK_STREAM));
            this.sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.FINISH_DECODE_STREAM_VIEW));

            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_PLAY;
            msg.obj = value;

            DVRApplication app = (DVRApplication) this.getApplication();
            app.getEvent().sendMessage(msg);
        }
    }

    public void set_pause(double value) {
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_PAUSE;
        msg.obj = value;

        DVRApplication app = (DVRApplication) this.getApplication();
        app.getEvent().sendMessage(msg);
    }
    public void
    setSpeed(double value) {

        DVRApplication app = (DVRApplication) this.getApplication();
/*
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_SET_SPEED;
            msg.obj = value;

            app.getEvent().sendMessage(msg);
*/
        if (isStreamPause == false) {
            mStreamForPlayingMode.setSpeed(value);
        }
        else
        {
            if (!isPlayingMode && !isEventPlayingMode && !isEventPlayingPlayingMode) {
                if (app.getStream() != null) {
                    mStreamForPlayingMode.start();
                    resetStreamView(false);
                    app.getStream().firstFrameGot = false;
                    isStreamPause = false;
                }
            }
            else {
                if (mStreamForPlayingMode != null) {
                    resetStreamView(false);
                }
            }
            mStreamForPlayingMode.setSpeed(value);
        }
        mPlaySpeedInString = String.format(Locale.US, "%.1fx", value);
        //RemoteDVRActivity.this.sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.HANDLE_STREAM_REWIND));



    }

    public void rewindStream() {
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_REWIND;

        DVRApplication app = (DVRApplication) this.getApplication();
        app.getEvent().sendMessage(msg);
    }

    public void forwardStream() {
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_FORWARD;

        DVRApplication app = (DVRApplication) this.getApplication();
        app.getEvent().sendMessage(msg);
    }

    private void preparePickerViewForPTZ(int availablePresetLength) {
        this.options1Items.clear();
        this.options2Items.clear();
        this.options3Items.clear();

        if (availablePresetLength <= 0) {
            this.pvOptionsForPTZ = null;
            return;
        }

        for (int i = 0; i < availablePresetLength % 1000; i+=100) {
            ArrayList<String> item2Data = new ArrayList<>();
            ArrayList<ArrayList<String>> item3Data = new ArrayList<>();
            if (i < Math.max(0, availablePresetLength % 1000 - 100)) {
                for (int a = 0; a < 10; a++) {
                    ArrayList<String> items = new ArrayList<>();
                    for (int b = 0; b < 10; b++) {
                        items.add(String.valueOf(b));
                    }
                    item2Data.add(String.valueOf(item2Data.size()));
                    item3Data.add(items);
                }
            }
            //最後一次百位數迴圈
            else {
                int rangeOfTenDigits = availablePresetLength % 100 != 0 ? availablePresetLength % 100 : 100;
                for (int c = 0; c < rangeOfTenDigits; c+=10) {
                    ArrayList<String> items = new ArrayList<>();
                    if (c < Math.max(0, rangeOfTenDigits - 10)) {
                        for (int b = 0; b < 10; b++) {
                            items.add(String.valueOf(b));
                        }
                        item3Data.add(items);
                    }
                    //最後一次十位數迴圈
                    else {
                        int rangeOfOneDigits = availablePresetLength % 10 != 0 ? availablePresetLength % 10 : 10;
                        for (int d = 0; d < rangeOfOneDigits; d++) {
                            items.add(String.valueOf(d));
                        }
                        item3Data.add(items);
                    }

                    item2Data.add(String.valueOf(item2Data.size()));
                }
            }

            this.options1Items.add(String.valueOf(this.options1Items.size()));
            this.options2Items.add(item2Data);
            this.options3Items.add(item3Data);
        }

        this.pvOptionsForPTZ = new OptionsPickerBuilder(this, new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int options2, int options3, View v) {
                //返回的分别是三个级别的选中位置
                Message msg = Message.obtain();
                if (MainActivity.this.isGoingToFlag) {
                    msg.what = Event.PEERPTZ_GOPRESET;
                }
                else {
                    msg.what = Event.PEERPTZ_SETPRESET;
                }

                String numberForPreset = options1Items.get(options1)
                        + options2Items.get(options1).get(options2)
                        + options3Items.get(options1).get(options2).get(options3);
                msg.arg1 = Integer.parseInt(numberForPreset);
                DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                app.getEvent().sendMessage(msg);
            }
        })
                .setTitleText(this.getString(R.string.ID_SELECT_RANGE))
                .setContentTextSize(20)//设置滚轮文字大小
                .setDividerColor(Color.LTGRAY)//设置分割线的颜色
                .setSelectOptions(0, 0)//默认选中项
                .setBgColor(Color.WHITE)
                .setTitleBgColor(Color.DKGRAY)
                .setTitleColor(Color.LTGRAY)
                .setCancelColor(Color.parseColor("#009688"))
                .setSubmitColor(Color.parseColor("#009688"))
                .setTextColorCenter(Color.BLACK)
                .isRestoreItem(false)//切换时是否还原，设置默认选中第一项。
                .setOutSideColor(0x00000000) //设置外部遮罩颜色
                .setLabels("", "", "")
                .setOptionsSelectChangeListener(new OnOptionsSelectChangeListener() {
                    @Override
                    public void onOptionsSelectChanged(int options1, int options2, int options3) {
                        String str = "options1: " + options1 + "\noptions2: " + options2 + "\noptions3: " + options3;
//                        Toast.makeText(MainActivity.this, str, Toast.LENGTH_SHORT).show();
                    }
                })
                .setSubmitText(this.getString(R.string.MSG_YES))
                .build();
        this.pvOptionsForPTZ.setPicker(this.options1Items, this.options2Items, this.options3Items);//二级选择器
    }

    public void startLoadCustomAdTimer() {
        if (this.mLoadCustomAdTimer == null) {
            if (MainActivity.this == null
                    || MainActivity.this.isDestroyed()) {
                return;
            }

            if (MainActivity.this.custom_ad_iv != null) {
                MainActivity.this.custom_ad_iv.setVisibility(View.VISIBLE);
                CustomAd theCustomAd = MainActivity.this.mAllAds.get(MainActivity.this.mCurrentCustomAdIndex);
                Glide.with(MainActivity.this).load(theCustomAd.image_url).into(MainActivity.this.custom_ad_iv);
                if (MainActivity.this.mCurrentCustomAdIndex != MainActivity.this.mAllAds.size() - 1) {
                    MainActivity.this.mCurrentCustomAdIndex += 1;
                }
                else {
                    MainActivity.this.mCurrentCustomAdIndex = 0;
                }
            }

            this.mLoadCustomAdTimer = new CountDownTimer(/*2 * 60*/5 * 1000, /*2 * 60*/5 * 1000) {
                @Override
                public void onTick(long millisUntilFinished) {

                }

                @Override
                public void onFinish() {
                    if (MainActivity.this == null
                            || MainActivity.this.isDestroyed()) {
                        return;
                    }

                    if (MainActivity.this.hasShowedGoogleAd) {
                        if (MainActivity.this.custom_ad_iv != null) {
                            MainActivity.this.custom_ad_iv.setVisibility(View.VISIBLE);
                            CustomAd theCustomAd = MainActivity.this.mAllAds.get(MainActivity.this.mCurrentCustomAdIndex);
                            Glide.with(MainActivity.this).load(theCustomAd.image_url).into(MainActivity.this.custom_ad_iv);
                        }

                        if (banner_AdView != null) {
                            banner_AdView.setVisibility(View.INVISIBLE);
                            banner_AdView.pause();
                        }
                    }
                    else {
                        MainActivity.this.hasShowedGoogleAd = true;
                        if (MainActivity.this.custom_ad_iv != null) {
                            MainActivity.this.custom_ad_iv.setVisibility(View.INVISIBLE);
                        }

                        if (banner_AdView != null) {
                            //banner_AdView.setVisibility(View.VISIBLE);
                            //banner_AdView.resume();
                        }

                        this.start();
                        return;
                    }

                    if (MainActivity.this.mCurrentCustomAdIndex != MainActivity.this.mAllAds.size() - 1) {
                        MainActivity.this.mCurrentCustomAdIndex += 1;
                    }
                    else {
                        if (MainActivity.this.hasLoadedBannerAd) {
                            MainActivity.this.hasShowedGoogleAd = false;
                        }
                        MainActivity.this.mCurrentCustomAdIndex = 0;
                    }

                    this.start();
                }
            }.start();
        }
    }

    public void stopLoadCustomAdTimer() {
        if (this.mLoadCustomAdTimer != null) {
            this.mLoadCustomAdTimer.cancel();
            this.mLoadCustomAdTimer = null;
        }
    }

    private void startGetLatestCustomAdTimer() {
        if (this.mGetLatestCustomAdTimer == null) {
            this.mGetLatestCustomAdTimer = new CountDownTimer(60 * 60 * 1000, 60 * 60 * 1000) {
                @Override
                public void onTick(long l) {

                }

                @Override
                public void onFinish() {
                    this.start();
                }
            }.start();
        }
    }

    private void stopGetLatestCustomAdTimer() {
        if (this.mGetLatestCustomAdTimer != null) {
            this.mGetLatestCustomAdTimer.cancel();
            this.mGetLatestCustomAdTimer = null;
        }
    }

    @Override
    public void onCreateForDialog(PromptDialog promptDialog, String identifier, Bundle savedInstanceState) {
        switch (identifier) {
            case "ptzPromptDialog":
                if (!Utilities.getShowingPTZPrompt(MainActivity.this)) {
                    promptDialog.check_iv.setImageDrawable(MainActivity.this.getResources().getDrawable(R.drawable.checkbox_on, null));
                }
                else {
                    Utilities.setShowingPTZPrompt(MainActivity.this, false);
                    promptDialog.check_iv.setImageDrawable(MainActivity.this.getResources().getDrawable(R.drawable.checkbox_off, null));
                }
                break;
        }
    }

    /* AdStatusListener Start */
    @Override
    public void bannerOnAdClosed() {

    }

    @Override
    public void bannerOnAdFailedToLoad(@NonNull LoadAdError loadAdError) {
        if (this.getResources().getBoolean(R.bool.enableCustomAd)) {
            if (this.custom_banner_ad_rl != null) {
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.custom_banner_ad_rl.getLayoutParams();
                layoutParams.removeRule(RelativeLayout.ALIGN_TOP);
                layoutParams.removeRule(RelativeLayout.ALIGN_BOTTOM);
                layoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);

                int heightOfCustomAdView = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40, getResources().getDisplayMetrics());
                layoutParams.height = heightOfCustomAdView;

                this.custom_banner_ad_rl.setLayoutParams(layoutParams);
            }

            if (this.functions_rv != null) {
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.functions_rv.getLayoutParams();
                layoutParams.removeRule(RelativeLayout.ABOVE);
                layoutParams.addRule(RelativeLayout.ABOVE, this.custom_banner_ad_rl.getId());

                this.functions_rv.setLayoutParams(layoutParams);
            }
        }

        if (this.mBottomType == BottomType.BottomType_Live) {
            if (!this.hasLoadedBannerAd || this.hasGotBannerAd) {
                this.hasLoadedBannerAd = true;
                this.hasGotBannerAd = false;
                this.m_vertical_top_main_rl_height = -1;
                this.m_horizontal_top_main_rl_height = -1;
                this.m_vertical_function_height = -1;
                this.m_horizontal_function_height = -1;
                this.m_vertical_playfunction_height = -1;
                this.m_vertical_playback_height = -1;
                this.m_horizontal_playfunction_height = -1;
                this.m_horizontal_playback_height = -1;

                if (this.bottom_rl != null) {
                    this.resetGLView(this.getResources().getConfiguration().orientation);
                }
                if (this.mPlaybackControlHandler != null) {
                    this.mPlaybackControlHandler.adjustViews();
                }
            }
        }
    }
/*
    @Override
    public void bannerOnAdLeftApplication() {

    }*/

    @Override
    public void bannerOnAdOpened() {

    }

    @Override
    public void bannerOnAdLoaded() {
        if (this.mBottomType == BottomType.BottomType_Live) {
            if (!this.hasLoadedBannerAd || !this.hasGotBannerAd) {
                this.hasLoadedBannerAd = true;
                this.hasGotBannerAd = true;
                this.m_vertical_top_main_rl_height = -1;
                this.m_horizontal_top_main_rl_height = -1;
                this.m_vertical_function_height = -1;
                this.m_horizontal_function_height = -1;
                this.m_vertical_playfunction_height = -1;
                this.m_vertical_playback_height = -1;
                this.m_horizontal_playfunction_height = -1;
                this.m_horizontal_playback_height = -1;

                if (this.bottom_rl != null) {
                    this.resetGLView(this.getResources().getConfiguration().orientation);
                }
                if (this.mPlaybackControlHandler != null) {
                    this.mPlaybackControlHandler.adjustViews();
                }
            }
        }
    }

    @Override
    public void bannerOnAdClicked() {

    }

    @Override
    public void bannerOnAdImpression() {

    }
    /* AdStatusListener End */

    private final BroadcastReceiver myMainActivityReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getAction() != null) {
                switch (intent.getAction()) {
                    case Meta.HANDLE_APP_ON_FOREGROUND: {
                        MainActivity.this.isOnForeground = true;

                        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                        if (app.m_bConnected) {
                            MainActivity.this.resetStreamView(false);

                            if (MainActivity.this.mConnectedTimer == null) {
                                MainActivity.this.mConnectedTimer = new Timer();
                                MainActivity.this.mConnectedTimer.schedule(new TimerTask() {
                                    @Override
                                    public void run() {
                                        MainActivity.this.mConnectedTime += 1;
                                        Message message = mWorkerHandler.obtainMessage(Meta.SHOW_CONNECTED_TIME_MESSAGE);
                                        message.sendToTarget();
                                    }
                                }, 1000, 1000);
                            }
                        }
                        else {
                            if (Utilities.getDefaultConnectionInfo(MainActivity.this) != null) {
                                int pushType = getIntent().getIntExtra(DisplayActivity.NotificationWatchType, PushNotificationWatchType.Type_Null);
                                if (pushType == PushNotificationWatchType.Type_Null || pushType == PushNotificationWatchType.Type_None) {
                                    Bundle defaultConnectionInfo = Utilities.getDefaultConnectionInfo(MainActivity.this);
                                    MainActivity.this.mPendingConnectionDVRname = defaultConnectionInfo.getString(DVRHosts.DVR.NAME);
                                    MainActivity.this.SetPreparing(true);
                                    MainActivity.this.connectToDvr(defaultConnectionInfo, PushNotificationWatchType.Type_Null, false);
                                }
                            }
                        }

                        if (MainActivity.this.getResources().getBoolean(R.bool.enableCustomAd)) {
                            sendBroadcast(new Intent(Meta.CHECK_AD_LATEST_UPDATE_DATE_ACTION));
                        }
//                        MainActivity.this.startLoadCustomAdTimer();
//                        MainActivity.this.startGetLatestCustomAdTimer();
                        break;
                    }

                    case Meta.HANDLE_APP_ON_BACKGROUND: {
                        MainActivity.this.isOnForeground = false;

                        if (MainActivity.this.mConnectedTimer != null) {
                            MainActivity.this.mConnectedTimer.cancel();
                            MainActivity.this.mConnectedTimer = null;
                        }

                        if (MainActivity.this.getResources().getBoolean(R.bool.enableCustomAd)) {
                            MainActivity.this.stopLoadCustomAdTimer();
                        }
                        MainActivity.this.stopGetLatestCustomAdTimer();

                        MainActivity.this.disconnectionDVR(); // Eric - if went foreground need conutine, must mark this line
                        break;
                    }

                    case remotedvr.swiftconnection.Meta.CONNECTED_DVR_ACTION:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                MainActivity.this.handleConnectedAction();
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.DISCONNECTED_DVR_ACTION:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                MainActivity.this.handleDisconnectedAction();
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.SHOW_MAIN_PROGRESS_BAR_ACTION:
                        MainActivity.this.isNeedToFilterClicking = true;
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (MainActivity.this.progressBar != null) {
                                    MainActivity.this.progressBar.setVisibility(View.VISIBLE);
                                }
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.HIDE_MAIN_PROGRESS_BAR_ACTION:
                        MainActivity.this.isNeedToFilterClicking = false;
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (MainActivity.this.progressBar != null) {
                                    MainActivity.this.progressBar.setVisibility(View.INVISIBLE);
                                }
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_SOUND_OFF:
                    case remotedvr.swiftconnection.Meta.HANDLE_SOUND_ON:
                    case remotedvr.swiftconnection.Meta.HANDLE_MICROPHONE_ENABLED:
                    case remotedvr.swiftconnection.Meta.HANDLE_MICROPHONE_DISABLED:
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_QUALITY_CHANGED:
                    case remotedvr.swiftconnection.Meta.HANDLE_PTZ_ENABLED:
                    case remotedvr.swiftconnection.Meta.HANDLE_PTZ_DISABLED:
                    case remotedvr.swiftconnection.Meta.ENABLE_CHANNEL_SOUND:
                    case remotedvr.swiftconnection.Meta.ENABLE_AUTO_CHANNEL_SOUND:
                    case remotedvr.swiftconnection.Meta.MUTE_CHANNEL_SOUND:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (MainActivity.this.functions_rv != null && MainActivity.this.mFunctionsAdapter != null) {
                                    MainActivity.this.mFunctionsAdapter.notifyDataSetChanged();
                                }

                                if (remotedvr.swiftconnection.Meta.HANDLE_STREAM_QUALITY_CHANGED.equals(intent.getAction())) {
                                    if (MainActivity.this.stream_tv != null) {
                                        DVRApplication mApp = (DVRApplication) MainActivity.this.getApplication();
                                        if (mApp.getPreference().getStreamActive() == 0) {
                                            MainActivity.this.stream_tv.setText(MainActivity.this.getString(R.string.ID_LABEL_SUB_STREAM));
                                        } else {
                                            MainActivity.this.stream_tv.setText(MainActivity.this.getString(R.string.ID_LABEL_MAIN_STREAM));
                                        }
                                    }
                                }
                            }
                        });
                        break;
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_SET_SPEED:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (nonNull(t)){
                                    t.cancel();
                                }
                                t = Toast.makeText(MainActivity.this, RemoteDVRActivity.mPlaySpeedInString, Toast.LENGTH_SHORT);
                                t.show();
                            }
                        });
                        break;
                    case remotedvr.swiftconnection.Meta.HANDLE_NO_RECORDED_DATA:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, R.string.msg_no_record_data, Toast.LENGTH_LONG).show();
                            }
                        });
                        break;
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_FIRSTFRAMEGOT:
                        MainActivity.this.isDraging = false;
                        MainActivity.this.isNeedToFilterClicking = false;
                        break;
                    case remotedvr.swiftconnection.Meta.START_PLAYBACK_STREAM:
                        switch (BuildConfig.FLAVOR) {
                            case "badvr":
                                if (Configuration.ORIENTATION_PORTRAIT == MainActivity.this.getResources().getConfiguration().orientation) {
                                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (MainActivity.this.functions_rv != null && MainActivity.this.mFunctionsAdapter != null) {
                                                MainActivity.this.mFunctionsAdapter.notifyDataSetChanged();
                                            }
                                        }
                                    });
                                }
                                break;

                            case "afa":
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (RemoteDVRActivity.isPlayingMode) {
                                            MainActivity.this.setBottomType(BottomType.BottomType_Playback);
                                        }
                                        else if (RemoteDVRActivity.isEventPlayingMode) {
                                            MainActivity.this.setBottomType(BottomType.BottomType_EventPlayback);
                                        }
                                        else if (RemoteDVRActivity.isEventPlayingPlayingMode) {
                                            MainActivity.this.setBottomType(BottomType.BottomType_EventPlaybackPlayback);
                                        }
                                    }
                                });
                                break;
                        }
                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_REWIND:
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_FORWARD:
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_FORWARD_RESTORE:
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_REWIND_RESTORE:
                        switch (BuildConfig.FLAVOR) {
                            case "badvr":
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (Configuration.ORIENTATION_PORTRAIT == MainActivity.this.getResources().getConfiguration().orientation) {
                                            if (MainActivity.this.functions_rv != null && MainActivity.this.mFunctionsAdapter != null) {
                                                MainActivity.this.mFunctionsAdapter.notifyDataSetChanged();
                                            }
                                        }
                                        else {
                                            MainActivity.this.playing_speed_tv.setText(RemoteDVRActivity.mPlaySpeedInString);
                                        }
                                    }
                                });
                                break;
                            case "afa":
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {

                                        DVRApplication app = (DVRApplication) MainActivity.this.getApplication();

                                        if (remotedvr.swiftconnection.Meta.HANDLE_STREAM_REWIND.equals(intent.getAction())) {
                                            if (nonNull(t)){
                                                t.cancel();
                                            }
                                            t = Toast.makeText(MainActivity.this, String.format(Locale.US, "%.1fx", RemoteDVRActivity.mPlaySpeedForRewind), Toast.LENGTH_SHORT);
                                            t.show();
                                            /*
                                            if ((isStreamPause == true) && (app.getStream() != null)){
                                                isStreamPause = false;
                                                mStreamForPlayingMode.start();
                                                resetStreamView(RemoteDVRActivity.isStreamPause);
                                                sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.START_PLAYBACK_STREAM));
                                                sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.FINISH_DECODE_STREAM_VIEW));

                                                Message msg = Message.obtain();
                                                msg.what = Event.PEERSTREAM_PLAY;
                                                ////msg.obj = value;
                                                app.getEvent().sendMessage(msg);
                                            }*/
                                            //Toast.makeText(MainActivity.this, String.format(Locale.US, "%.1fx", RemoteDVRActivity.mPlaySpeedForRewind), Toast.LENGTH_LONG).show();
                                        }
                                        else if (remotedvr.swiftconnection.Meta.HANDLE_STREAM_FORWARD.equals(intent.getAction())) {
                                            if (nonNull(t)){
                                                t.cancel();
                                            }
                                            t = Toast.makeText(MainActivity.this, String.format(Locale.US, "%.1fx", RemoteDVRActivity.mPlaySpeedForForward), Toast.LENGTH_SHORT);
                                            t.show();
                                            /*
                                            if ((isStreamPause == true) && (app.getStream() != null)){
                                                isStreamPause = false;
                                                mStreamForPlayingMode.start();
                                                //resetStreamView(RemoteDVRActivity.isStreamPause);
                                                sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.START_PLAYBACK_STREAM));
                                                sendBroadcast(new Intent(remotedvr.swiftconnection.Meta.FINISH_DECODE_STREAM_VIEW));

                                                Message msg = Message.obtain();
                                                msg.what = Event.PEERSTREAM_PLAY;
                                                ////msg.obj = value;
                                                app.getEvent().sendMessage(msg);
                                            }*/
                                            //Toast.makeText(MainActivity.this, String.format(Locale.US, "%.1fx", RemoteDVRActivity.mPlaySpeedForForward), Toast.LENGTH_LONG).show();
                                        }
                                    }
                                });
                                break;
                        }

                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_CONNECTION_FAILED:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                switch (BuildConfig.FLAVOR) {
                                    case "badvr":
                                        MainActivity.this.ShowDialog(R.string.connectionFailedTitle, R.string.connectionFailedMessage);
                                        break;
                                    case "afa":
                                        PromptDialog connectionFailedDialog = new PromptDialog(MainActivity.this, R.layout.dialog_prompt, MainActivity.this.getString(R.string.Connect_Failed), MainActivity.this.getString(R.string.Please_Confirm_Network));
                                        connectionFailedDialog.setCancelable(false);
                                        connectionFailedDialog.show();
                                        break;
                                }

                                if (MainActivity.this.progressBar != null) {
                                    MainActivity.this.progressBar.setVisibility(View.INVISIBLE);
                                }
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_CHANNEL_CHANGED:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                MainActivity.this.mChannelDivide = intent.getIntExtra(remotedvr.swiftconnection.Meta.CHANNEL_DIVIDE_KEY, 4);
                                RemoteDVRActivity.mChannelVisualId = intent.getIntExtra(remotedvr.swiftconnection.Meta.CHANNEL_VISUAL_ID_KEY, 0);
                                if (MainActivity.this.channel_tv != null) {
                                    MainActivity.this.channel_tv.setText(intent.getStringExtra(remotedvr.swiftconnection.Meta.CHANNEL_NAME_KEY));
//                            MainActivity.this.setChannelText();
                                }
                                MainActivity.this.updateControlsForLayoutMode(MainActivity.this.mChannelDivide);
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_PAUSE: {
                        Bundle bundle = intent.getExtras();
                        if (bundle != null) {
                            if (bundle.getBoolean(remotedvr.swiftconnection.Meta.IS_NEEDED_TO_SHOW_SETTING_PROMPT)) {
                                MainActivity.this.mChosenSettingsDialog.show();
                            }
                            else if (bundle.getBoolean(remotedvr.swiftconnection.Meta.IS_NEEDED_TO_SHOW_SYSTEM_INFO)) {
                                Intent intent1 = new Intent(MainActivity.this, SystemInfoViewActivity.class);
                                intent1.putExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, MainActivity.this.IsPushNotificationRegistered());
                                MainActivity.this.startActivityForResult(intent1, Meta.GO_TO_SYSTEM_INFO_VIEW_REQUEST);
                            }
                        }
                        break;
                    }

//                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_PLAY:
//                        break;

//                    case remotedvr.swiftconnection.Meta.HANDLE_NOTIFICATION_VIEW_UPDATED:
//                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_NOTIFICATION_PLAY: {
                        break;
                    }

//                    case remotedvr.swiftconnection.Meta.HANDLE_VIDEO_LOSS_CHANGED:
//                        break;
//                    case remotedvr.swiftconnection.Meta.HANDLE_VIDEO_MOTION_CHANGED:
//                        break;
                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_SET_CHANNELS_MASK:
                        switch (BuildConfig.FLAVOR) {
                            case "badvr":
                                break;
                            case "afa":
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (MainActivity.this.mPlaybackControlHandler != null
                                                && MainActivity.this.mPlaybackControlHandler.mPlayFunctionHandler != null
                                                && MainActivity.this.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter != null) {
                                            MainActivity.this.mPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                                        }
                                        if (MainActivity.this.mEventPlaybackControlHandler != null
                                                && MainActivity.this.mEventPlaybackControlHandler.mPlayFunctionHandler != null
                                                && MainActivity.this.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter != null) {
                                            MainActivity.this.mEventPlaybackControlHandler.mPlayFunctionHandler.mPlayFunctionAdapter.notifyDataSetChanged();
                                        }
                                    }
                                });
                                break;
                        }
                        break;
                    case remotedvr.swiftconnection.Meta.HANDLE_SAVING_BACKUP_INFO: {
                        Bundle bundle = intent.getExtras();
                        if (bundle != null
                                && bundle.getString(RECORD_DATE_KEY, null) != null
                                && bundle.getString(FILE_NAME_KEY, null) != null
                                && bundle.getInt(FILE_SIZE_KEY, -1) != -1
                                && bundle.getInt(CHANNEL_KEY, -1) != -1
                                && bundle.getString(UPLOAD_DATE_KEY, null) != null) {
                            String recordDate = bundle.getString(RECORD_DATE_KEY, null);
                            String fileName = bundle.getString(FILE_NAME_KEY, null);
                            int fileSize = bundle.getInt(FILE_SIZE_KEY, -1);
                            int channel = bundle.getInt(CHANNEL_KEY, -1);
                            String uploadDate = bundle.getString(UPLOAD_DATE_KEY, null);
                            DBHandler.Instance().addBackupFile(MainActivity.this, recordDate, fileName, Utilities.getStringFormatStorageSize(fileSize), String.format(Locale.US, "CH%02d", channel), uploadDate);
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(MainActivity.this, R.string.Download_Completed, Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                        MainActivity.this.mIsBackup = false;
                        break;
                    }
                    case remotedvr.swiftconnection.Meta.START_DECODE_STREAM_VIEW:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (banner_AdView != null) {
                                    banner_AdView.pause();
                                }
                            }
                        });
                        break;
                    case remotedvr.swiftconnection.Meta.FINISH_DECODE_STREAM_VIEW:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (banner_AdView != null) {
                                    banner_AdView.resume();
                                }
                                MainActivity.this.isDraging = false;
                                switch (BuildConfig.FLAVOR) {
                                    case "badvr":
                                        if (MainActivity.this.timeline_rv != null) {
                                            MainActivity.this.timeline_rv.isDragging = false;
                                        }

                                        if (MainActivity.this.getResources().getBoolean(R.bool.showTimeline)
                                                && RemoteDVRActivity.isPlayingMode) {
                                            if (MainActivity.this.timeline_rv != null) {
                                                MainActivity.this.timeline_rv.getRecycledViewPool().clear();
                                                MainActivity.this.timeline_rv.setVisibility(View.VISIBLE);
                                            }
                                            if (MainActivity.this.pointer != null)
                                                MainActivity.this.pointer.setVisibility(View.VISIBLE);
                                        }
                                        break;
                                    case "afa":
                                        if (MainActivity.this.mPlaybackControlHandler.timeline_rv != null) {
                                            MainActivity.this.mPlaybackControlHandler.timeline_rv.isDragging = false;
                                        }

                                        if (MainActivity.this.getResources().getBoolean(R.bool.showTimeline)) {
                                            if (RemoteDVRActivity.isPlayingMode || RemoteDVRActivity.isEventPlayingMode || RemoteDVRActivity.isEventPlayingPlayingMode) {
                                                if (MainActivity.this.mPlaybackControlHandler.timeline_rv != null) {
                                                    MainActivity.this.mPlaybackControlHandler.timeline_rv.getRecycledViewPool().clear();
                                                    MainActivity.this.mPlaybackControlHandler.timeline_rv.setVisibility(View.VISIBLE);
                                                }
                                                if (!MainActivity.this.m_is_on_download
                                                        && MainActivity.this.mPlaybackControlHandler.pointer != null)
                                                    MainActivity.this.mPlaybackControlHandler.pointer.setVisibility(View.VISIBLE);
                                            }
                                        }
                                        break;
                                }
                            }
                        });
                        break;
                    case remotedvr.swiftconnection.Meta.CLICK_SINGLE_TAP_ON_GLPANEL:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                // AFA: always show bottom bar, skip hide/show toggle
                                if ("afa".equals(BuildConfig.FLAVOR)) return;
                                if (!MainActivity.this.isHidingFunctions) {
                                    MainActivity.this.isHidingFunctions = true;
                                    MainActivity.this.functions_rv.setVisibility(View.INVISIBLE);
                                    MainActivity.this.snapshot_ib.setVisibility(View.INVISIBLE);
                                    MainActivity.this.service_ib.setVisibility(View.INVISIBLE);
                                    MainActivity.this.playing_speed_tv.setVisibility(View.INVISIBLE);

                                    switch (BuildConfig.FLAVOR) {
                                        case "badvr":
                                            MainActivity.this.timeline_rv.setVisibility(View.GONE);
                                            MainActivity.this.pointer.setVisibility(View.GONE);
                                            MainActivity.this.ptz_group_ll.setVisibility(View.INVISIBLE);
                                            break;
                                        case "afa":
                                            if (MainActivity.this.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
                                                MainActivity.this.bottom_rl.setVisibility(View.INVISIBLE);
                                            }
                                            MainActivity.this.mPlaybackControlHandler.timeline_rv.setVisibility(View.GONE);
                                            MainActivity.this.mPlaybackControlHandler.pointer.setVisibility(View.GONE);
                                            if (MainActivity.this.mPlaybackControlHandler.view_playback != null) {
                                                MainActivity.this.mPlaybackControlHandler.view_playback.setVisibility(View.INVISIBLE);
                                            }
                                            if (MainActivity.this.mEventPlaybackControlHandler.view_event_playback != null) {
                                                MainActivity.this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.INVISIBLE);
                                            }
                                            if (MainActivity.this.mPtzControlHandler != null) {
                                                MainActivity.this.mPtzControlHandler.view_ptz.setVisibility(View.INVISIBLE);
                                            }
                                            if (MainActivity.this.mPtzHorizontalControlHandler != null) {
                                                MainActivity.this.mPtzHorizontalControlHandler.view_ptz.setVisibility(View.INVISIBLE);
                                            }
                                            break;
                                    }
                                }
                                else {
                                    MainActivity.this.isHidingFunctions = false;
                                    MainActivity.this.bottom_rl.setVisibility(View.VISIBLE);
                                    MainActivity.this.functions_rv.setVisibility(View.VISIBLE);
                                    MainActivity.this.snapshot_ib.setVisibility(View.VISIBLE);
                                    MainActivity.this.service_ib.setVisibility(View.VISIBLE);

                                    switch (BuildConfig.FLAVOR) {
                                        case "badvr":
                                            if (Configuration.ORIENTATION_LANDSCAPE == MainActivity.this.getResources().getConfiguration().orientation
                                                    && RemoteDVRActivity.isPlayingMode) {
                                                MainActivity.this.playing_speed_tv.setVisibility(View.VISIBLE);
                                                MainActivity.this.playing_speed_tv.setText(RemoteDVRActivity.mPlaySpeedInString);
                                            }
                                            break;
                                        case "afa":
                                            if (RemoteDVRActivity.isPlayingMode) {
                                                if (MainActivity.this.getResources().getBoolean(R.bool.showTimeline)) {
                                                    MainActivity.this.mPlaybackControlHandler.timeline_rv.setVisibility(View.VISIBLE);
                                                    MainActivity.this.mPlaybackControlHandler.pointer.setVisibility(View.VISIBLE);
                                                }
                                                if (MainActivity.this.mPlaybackControlHandler.view_playback != null) {
                                                    MainActivity.this.mPlaybackControlHandler.view_playback.setVisibility(View.VISIBLE);
                                                }
                                            }
                                            else if (RemoteDVRActivity.isEventPlayingMode) {
                                                if (MainActivity.this.mEventPlaybackControlHandler.view_event_playback != null) {
                                                    MainActivity.this.mEventPlaybackControlHandler.view_event_playback.setVisibility(View.VISIBLE);
                                                }
                                            }
                                            else if (RemoteDVRActivity.isEventPlayingPlayingMode) {
                                                if (MainActivity.this.mPlaybackControlHandler.view_playback != null) {
                                                    MainActivity.this.mPlaybackControlHandler.view_playback.setVisibility(View.VISIBLE);
                                                }
                                            }
                                            else if (RemoteDVRActivity.isShowingPtz) {
                                                if (MainActivity.this.mPtzControlHandler != null) {
                                                    MainActivity.this.mPtzControlHandler.view_ptz.setVisibility(View.VISIBLE);
                                                }
                                                if (MainActivity.this.mPtzHorizontalControlHandler != null) {
                                                    MainActivity.this.mPtzHorizontalControlHandler.view_ptz.setVisibility(View.VISIBLE);
                                                }
                                            }
                                            break;
                                    }
                                }
                            }
                        });
                        break;
                    case remotedvr.swiftconnection.Meta.GET_PTZ_COUNT:
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (intent.getIntExtra(remotedvr.swiftconnection.Meta.AVAILABLE_PRESET_LENGTH_KEY, 0) > 0) {
                                    int availablePresetLength = intent.getIntExtra(remotedvr.swiftconnection.Meta.AVAILABLE_PRESET_LENGTH_KEY, 0);

                                    switch (BuildConfig.FLAVOR) {
                                        case "badvr":
                                            MainActivity.this.preparePickerViewForPTZ(availablePresetLength);
                                            break;
                                        case "afa":
                                            if (MainActivity.this.mPtzControlHandler != null) {
                                                MainActivity.this.mPtzControlHandler.preparePickerViewForPTZ(availablePresetLength);
                                            }
                                            if (MainActivity.this.mPtzHorizontalControlHandler != null) {
                                                MainActivity.this.mPtzHorizontalControlHandler.preparePickerViewForPTZ(availablePresetLength);
                                            }
                                            break;
                                    }
                                }
                            }
                        });
                        break;

                    case remotedvr.swiftconnection.Meta.HANDLE_ON_TOUCH_FOR_PTZ: {
                        MotionEvent motionEvent = intent.getParcelableExtra(remotedvr.swiftconnection.Meta.MOTION_EVENT_FIRST_KEY);

                        if (motionEvent == null || MainActivity.this.ptz_pointer_iv == null || MainActivity.this.bottom_main_rl == null) {
                            return;
                        }

                        final float X = motionEvent.getRawX();
                        final float Y = motionEvent.getRawY();
                        switch (motionEvent.getAction() & MotionEvent.ACTION_MASK) {
                            case MotionEvent.ACTION_DOWN:
                                RelativeLayout.LayoutParams lParams = (RelativeLayout.LayoutParams) MainActivity.this.ptz_pointer_iv.getLayoutParams();
                                lParams.leftMargin = (int) X - MainActivity.this.ptz_pointer_iv.getWidth();
                                lParams.topMargin = (int) Y - MainActivity.this.bottom_main_rl.getTop() - MainActivity.this.ptz_pointer_iv.getHeight();
                                MainActivity.this.ptz_pointer_iv.setLayoutParams(lParams);

                                _xDelta = X;
                                _yDelta = Y;
                                MainActivity.this.ptz_pointer_iv.setVisibility(View.VISIBLE);
                                break;
                            case MotionEvent.ACTION_UP: {
                                _xDelta = 0;
                                _yDelta = 0;
                                MainActivity.this.ptz_pointer_iv.setVisibility(View.INVISIBLE);

                                Message msg = Message.obtain();
                                msg.what = Event.PEERPTZ_STOP;
                                DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                                app.getEvent().sendMessage(msg);
                                break;
                            }
                            case MotionEvent.ACTION_MOVE: {
                                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) MainActivity.this.ptz_pointer_iv.getLayoutParams();
                                layoutParams.leftMargin = (int) X - MainActivity.this.ptz_pointer_iv.getWidth();
                                layoutParams.topMargin = (int) Y - MainActivity.this.bottom_main_rl.getTop() - MainActivity.this.ptz_pointer_iv.getHeight();
                                MainActivity.this.ptz_pointer_iv.setLayoutParams(layoutParams);

                                Log.e(TAG, String.format(Locale.US, "MotionEvent.ACTION_MOVE _xDelta = %f, X = %f, _yDelta = %f, Y = %f", _xDelta, X, _yDelta, Y));
                                float dx = X - _xDelta;
                                float dy = Y - _yDelta;
                                Message msg = Message.obtain();
                                msg.what = Event.PEERPTZ_MOVE;
                                msg.obj = new PointF(dx, dy);
                                DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                                app.getEvent().sendMessage(msg);
                                break;
                            }
                        }
                        break;
                    }

                    case remotedvr.swiftconnection.Meta.HANDLE_NOTIFICATION_PLAY_EVENT: {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (MainActivity.this.progressBar != null) {
                                    MainActivity.this.progressBar.setVisibility(View.VISIBLE);
                                }
                            }
                        });
                        RemoteDVRActivity.isPlayingMode = true;
                        break;
                    }

                    case remotedvr.swiftconnection.Meta.HANDLE_STREAM_DATETIME_ACTION: {
                        if (RemoteDVRActivity.isPlayingMode || RemoteDVRActivity.isEventPlayingMode || RemoteDVRActivity.isEventPlayingPlayingMode) {
                            long dateTime = intent.getLongExtra(remotedvr.swiftconnection.Meta.DATETIME_KEY, 0);
                            if (dateTime != 0) {
                                switch (BuildConfig.FLAVOR) {
                                    case "badvr":
                                        if (MainActivity.this.timeline_rv != null) {
                                            MainActivity.this.timeline_rv.scrollToTheDate(dateTime);
                                        }
                                        break;
                                    case "afa":
                                        if (MainActivity.this.isDraging) {
                                            return;
                                        }

                                        Calendar cal = Calendar.getInstance();
                                        cal.setTimeInMillis(dateTime);
                                        int currentYear = cal.get(Calendar.YEAR);
                                        int currentMonth = cal.get(Calendar.MONTH) + 1;
                                        int currentDay = cal.get(Calendar.DAY_OF_MONTH);

                                        int hour = cal.get(Calendar.HOUR_OF_DAY);
                                        int minute = cal.get(Calendar.MINUTE);
                                        int second = cal.get(Calendar.SECOND);

                                        MainActivity.this.mCurrentHour = hour;
                                        MainActivity.this.mCurrentMinute = minute;
                                        MainActivity.this.mCurrentSecond = second;

                                        if (currentYear != MainActivity.this.mCurrentYear
                                                || currentMonth != MainActivity.this.mCurrentMonth
                                                || currentDay != MainActivity.this.mCurrentDay) {
                                            MainActivity.this.mCurrentYear = currentYear;
                                            MainActivity.this.mCurrentMonth = currentMonth;
                                            MainActivity.this.mCurrentDay = currentDay;

                                            if (RemoteDVRActivity.isPlayingMode) {
                                                MainActivity.this.isNeedToFilterClicking = true;
                                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (MainActivity.this.progressBar != null) {
                                                            MainActivity.this.progressBar.setVisibility(View.VISIBLE);
                                                        }

                                                        MainActivity.this.setSpanData(MainActivity.this.mPlaybackControlHandler.mOneDistanceOfSecond, 0, MainActivity.this.mCurrentYear, MainActivity.this.mCurrentMonth, MainActivity.this.mCurrentDay, false);
                                                    }
                                                });
                                            }
                                            else if (RemoteDVRActivity.isEventPlayingMode
                                                    || RemoteDVRActivity.isEventPlayingPlayingMode) {
                                                MainActivity.this.isNeedToFilterClicking = true;
                                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (MainActivity.this.progressBar != null) {
                                                            MainActivity.this.progressBar.setVisibility(View.VISIBLE);
                                                        }

                                                        MainActivity.this.mEventPlaybackControlHandler.setDate();
                                                    }
                                                });

                                                MainActivity.this.setSpanData(MainActivity.this.mPlaybackControlHandler.mOneDistanceOfSecond, 0, MainActivity.this.mCurrentYear, MainActivity.this.mCurrentMonth, MainActivity.this.mCurrentDay, false);

                                                Message msg = Message.obtain();
                                                msg.what = Event.PEERLOG_GET_LOG_LIST;
                                                Bundle bundle = new Bundle();
                                                bundle.putSerializable(remotedvr.swiftconnection.Meta.SELECTED_CHANNELS_KEY, MainActivity.this.mEventPlaybackControlHandler.mChannelsHandler.m_selected_channels);
                                                msg.setData(bundle);
                                                DVRApplication app = (DVRApplication) MainActivity.this.getApplication();
                                                app.getEvent().sendMessage(msg);
                                            }
                                        }

                                        MainActivity.this.mPlaybackControlHandler.adjustStartTimeAndEndTime(true, true);
                                        break;
                                }
                            }
                        }
                        break;
                    }
                    case remotedvr.swiftconnection.Meta.HANDLE_DO_BACKUP: {
                        MainActivity.this.isNeedToFilterClicking = true;
                        MainActivity.this.doBackup();
                        break;
                    }
                    case remotedvr.swiftconnection.Meta.HANDLE_FINISH_DOING_BACKUP: {
                        MainActivity.this.isNeedToFilterClicking = false;
                        boolean isSuccessful = intent.getBooleanExtra(remotedvr.swiftconnection.Meta.IS_SUCCESSFUL_DOING_BACKUP_KEY, false);
                        if (isSuccessful) {
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(MainActivity.this, R.string.Have_Added_Selected_Backup_Data_To_Download_List, Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                        else {
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(MainActivity.this, R.string.Backup_Failed, Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                        break;
                    }
                    case remotedvr.swiftconnection.Meta.HANDLE_DOWNLOAD_PROGRESS: {
                        int p = intent.getIntExtra(remotedvr.swiftconnection.Meta.DOWNLOAD_PROGRESS_KEY, 0);
                        MainActivity.this.showDownloadProgress(p);
                        break;
                    }
                    case remotedvr.swiftconnection.Meta.HANDLE_DOWNLOAD_COMPLETED: {
                        MainActivity.this.hideDownloadStatus();
                        Toast.makeText(MainActivity.this, R.string.download_complete, Toast.LENGTH_SHORT).show();
                        break;
                    }
                    case remotedvr.swiftconnection.Meta.HANDLE_DOWNLOAD_ERROR: {
                        MainActivity.this.showDownloadError();
                        break;
                    }
//                    case remotedvr.swiftconnection.Meta.HANDLE_PEERSTREAM_DOWNLOAD_RATE_ACTION: {
//                        long downloadRate = intent.getLongExtra(remotedvr.swiftconnection.Meta.DOWNLOAD_RATE_KEY, 0);
//                        if (MainActivity.this.kbps_tv != null) {
//                            MainActivity.this.kbps_tv.setText(MainActivity.this.calculateDownloadRate(downloadRate));
//                        }
//
//                        if (MainActivity.this.kbps_progressBar != null) {
//                            try {
//                                int progress = (int) downloadRate / (50 * 1024 * 1024);
//                                MainActivity.this.kbps_progressBar.setProgress(Math.min(progress, 100));
//                            }
//                            catch (ArithmeticException e) {
//
//                            }
//                        }
//                        break;
//                    }
                    case Meta.NOTIFY_SUBSCRIPTION_IS_ACKNOWLEDGED_ACTION: {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                MainActivity.this.isAcknowledged = intent.getBooleanExtra(Meta.IS_ACKNOWLEDGED_KEY, false);
                                if (banner_AdView != null) {
                                    if (!MainActivity.this.isAcknowledged) {
                                        //banner_AdView.setVisibility(View.VISIBLE);
                                        //banner_AdView.resume();
                                    } else {
                                        banner_AdView.pause();
                                        banner_AdView.setVisibility(View.GONE);
                                    }
                                }
                            }
                        });
                        break;
                    }
                    case Meta.NOTIFY_SUBSCRIPTION_IS_PURCHASED_ACTION: {
                        if (MainActivity.this.mChosenSettingsDialog != null) {
                            MainActivity.this.mChosenSettingsDialog.mChosenOptionAdapter.setSelectedRow(-1);
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    MainActivity.this.mChosenSettingsDialog.updateAdapterData();
                                }
                            });
                        }
                        break;
                    }

                    case Meta.UPDATE_CUSTOM_AD_ACTION: {
                        boolean hasGottenAdsFromServer = intent.getBooleanExtra(Meta.HAS_GOTTEN_ADS_FROM_SERVER_KEY, false);
                        if (hasGottenAdsFromServer || MainActivity.this.mAllAds.size() == 0) {
                            MainActivity.this.stopLoadCustomAdTimer();
                            List<CustomAd> allAds = DBHandler.Instance().getCustomAds(MainActivity.this);
                            MainActivity.this.mAllAds.clear();
                            MainActivity.this.mAllAds.addAll(allAds);
                        }

                        if (MainActivity.this.mAllAds.size() > 0) {
                            MainActivity.this.startLoadCustomAdTimer();
                        }
                        else if (MainActivity.this.hasLoadedBannerAd
                                && banner_AdView != null) {
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                @Override
                                public void run() {
                                    //banner_AdView.setVisibility(View.VISIBLE);
                                    //banner_AdView.resume();
                                }
                            });
                        }
                        break;
                    }

                    case remotedvr.swiftconnection.Meta.HANDLE_UPDATE_LOG_LIST:{
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                if (MainActivity.this.mBottomType != BottomType.BottomType_EventPlayback
                                        && MainActivity.this.mBottomType != BottomType.BottomType_EventPlaybackPlayback) {
                                    MainActivity.this.setBottomType(BottomType.BottomType_EventPlayback);
                                }

                                MainActivity.this.mEventPlaybackControlHandler.setDate();
                                MainActivity.this.m_event_previous_playing_index = -1;
                                MainActivity.this.m_event_playing_index = -1;

                                if (RemoteDVRActivity.mLogInfoHashMap.size() > 0) {
                                    MainActivity.this.mEventPlaybackControlHandler.no_data_ll.setVisibility(View.INVISIBLE);
                                    MainActivity.this.mEventPlaybackControlHandler.event_playback_rv.setVisibility(View.VISIBLE);
                                    MainActivity.this.mEventPlaybackControlHandler.playLogWithRow(0, true);
                                }
                                else {
                                    if (MainActivity.this.progressBar != null) {
                                        MainActivity.this.progressBar.setVisibility(View.INVISIBLE);
                                    }
                                    MainActivity.this.isNeedToFilterClicking = false;
                                    MainActivity.this.mEventPlaybackControlHandler.no_data_ll.setVisibility(View.VISIBLE);
                                    MainActivity.this.mEventPlaybackControlHandler.event_playback_rv.setVisibility(View.INVISIBLE);
                                    MainActivity.this.mEventPlaybackControlHandler.stopLogPlay();
                                }
                            }
                        });
                        break;
                    }
                }
            }
        }
    };

    private String calculateDownloadRate(long downloadRate) {
        long finalShowingValue = downloadRate;
        int dividedCount = 0;
        while (true) {
            finalShowingValue = finalShowingValue / 1024;
            if (finalShowingValue / 1024 < 1) {
                break;
            }

            dividedCount += 1;
        }

        switch (dividedCount) {
            case 0:
                return String.format(Locale.US, "%d Kbps", finalShowingValue);
            case 1:
                return String.format(Locale.US, "%d Mbps", finalShowingValue);
            case 2:
                return String.format(Locale.US, "%d Gbps", finalShowingValue);
        }

        return "";
    }

    private String getStringForConnectingTime(int second) {
        int showingSecond = second % 60;
        int showingMinute = second / 60;
        if (showingMinute < 60) {
            return String.format(Locale.US, "%02d:%02d", showingMinute, showingSecond);
        }
        else {
            int showingHour = showingMinute / 60;
            showingMinute = showingMinute % 60;
            return String.format(Locale.US, "%02d:%02d:%02d", showingHour, showingMinute, showingSecond);
        }
    }

    private static class WorkerHandler extends Handler {
        private WeakReference<MainActivity> mMainActivity;

        WorkerHandler(MainActivity mainActivity, Looper looper) {
            super(looper);
            mMainActivity = new WeakReference<>(mainActivity);
        }

        @Override
        public void handleMessage(Message msg) {
            final MainActivity mainActivity = mMainActivity.get();

            switch (msg.what) {
                case Meta.SHOW_CONNECTED_TIME_MESSAGE:
                    mainActivity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (mainActivity.connected_status_time_tv != null) {
                                mainActivity.connected_status_time_tv.setText(mainActivity.getStringForConnectingTime(mainActivity.mConnectedTime));
                            }
                        }
                    });
                    break;
            }
        }
    }

    // ==================== Phase 1: Helper Methods ====================

    /**
     * Set playback speed and update UI highlight
     */
    private void setPlaybackSpeed(DVRApplication app, double speed) {
        if (!RemoteDVRActivity.isPlayingMode) return;
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_SET_SPEED;
        Bundle bundle = new Bundle();
        bundle.putDouble("speed", speed);
        msg.setData(bundle);
        app.getEvent().sendMessage(msg);
        mPlaySpeedForForward = speed;
        mPlaySpeedInString = String.format(Locale.US, "%.1fx", speed);
        updateSpeedButtonHighlight(speed);
    }

    /**
     * Update speed button visual highlight
     */
    private void updateSpeedButtonHighlight(double speed) {
        if (speed_1x_tv == null) return;
        int activeColor = 0xFFFFFFFF;
        int inactiveColor = 0x80FFFFFF;
        speed_1x_tv.setTextColor(speed == 1.0 ? activeColor : inactiveColor);
        speed_1x_tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, speed == 1.0 ? 16 : 14);
        if (speed_2x_tv != null) {
            speed_2x_tv.setTextColor(speed == 2.0 ? activeColor : inactiveColor);
            speed_2x_tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, speed == 2.0 ? 16 : 14);
        }
        if (speed_4x_tv != null) {
            speed_4x_tv.setTextColor(speed == 4.0 ? activeColor : inactiveColor);
            speed_4x_tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, speed == 4.0 ? 16 : 14);
        }
        if (speed_8x_tv != null) {
            speed_8x_tv.setTextColor(speed == 8.0 ? activeColor : inactiveColor);
            speed_8x_tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, speed == 8.0 ? 16 : 14);
        }
    }

    /**
     * Quick playback: switch from LIVE to recorded stream 10 minutes ago
     */
    public void startQuickPlayback() {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app == null || !app.m_bConnected) return;

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, -10);

        this.mCurrentYear = cal.get(Calendar.YEAR);
        this.mCurrentMonth = cal.get(Calendar.MONTH) + 1;
        this.mCurrentDay = cal.get(Calendar.DAY_OF_MONTH);
        this.mCurrentHour = cal.get(Calendar.HOUR_OF_DAY);
        this.mCurrentMinute = cal.get(Calendar.MINUTE);
        this.mCurrentSecond = cal.get(Calendar.SECOND);

        this.setBottomType(BottomType.BottomType_Playback);

        Message msg = Message.obtain();
        msg.what = Event.PEER_PLAYING_INIT;
        app.getEvent().sendMessage(msg);
    }

    /**
     * Quick download: backup ±30 seconds around current playback position
     */
    public void startQuickDownload() {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app == null || !app.m_bConnected) return;
        // Bug fix: tapping 快速下載 on the LIVE function grid used to
        // return silently (no toast, no log) because backup only makes
        // sense against a recorded stream. Tell the user instead.
        if (!RemoteDVRActivity.isPlayingMode) {
            Toast.makeText(this, getString(R.string.clip_download_need_playback),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.set(this.mCurrentYear, this.mCurrentMonth - 1, this.mCurrentDay,
                this.mCurrentHour, this.mCurrentMinute, this.mCurrentSecond);

        // Start = current - 30s
        Calendar startCal = (Calendar) cal.clone();
        startCal.add(Calendar.SECOND, -30);
        this.mCurrentYear = startCal.get(Calendar.YEAR);
        this.mCurrentMonth = startCal.get(Calendar.MONTH) + 1;
        this.mCurrentDay = startCal.get(Calendar.DAY_OF_MONTH);
        this.mCurrentHour = startCal.get(Calendar.HOUR_OF_DAY);
        this.mCurrentMinute = startCal.get(Calendar.MINUTE);
        this.mCurrentSecond = startCal.get(Calendar.SECOND);

        // End = current + 30s
        Calendar endCal = (Calendar) cal.clone();
        endCal.add(Calendar.SECOND, 30);
        this.mEndYear = endCal.get(Calendar.YEAR);
        this.mEndMonth = endCal.get(Calendar.MONTH) + 1;
        this.mEndDay = endCal.get(Calendar.DAY_OF_MONTH);
        this.mEndHour = endCal.get(Calendar.HOUR_OF_DAY);
        this.mEndMinute = endCal.get(Calendar.MINUTE);
        this.mEndSecond = endCal.get(Calendar.SECOND);

        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_DO_BACKUP;
        app.getEvent().sendMessage(msg);

        Toast.makeText(this, getString(R.string.quick_download_toast), Toast.LENGTH_SHORT).show();
    }

    /**
     * Phase 2: Clip download dialog. Lets the user pick a custom start offset
     * (relative to current playback position) and a duration, then triggers
     * the existing PEERSTREAM_DO_BACKUP path with mEnd / mCurrent set accordingly.
     */
    public void showClipDownloadDialog() {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app == null || !app.m_bConnected) return;
        if (!RemoteDVRActivity.isPlayingMode) {
            Toast.makeText(this, getString(R.string.clip_download_need_playback), Toast.LENGTH_SHORT).show();
            return;
        }

        final int[] startOffsetSec = {0, 30, 60, 120, 300, 600};
        final int[] durationSec = {30, 60, 120, 300, 600, 1800};
        final String[] startLabels = {
                getString(R.string.clip_offset_now),
                "-30s", "-1m", "-2m", "-5m", "-10m"};
        final String[] durLabels = {"30s", "1m", "2m", "5m", "10m", "30m"};

        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        root.setPadding(pad, pad, pad, pad);

        android.widget.TextView startTv = new android.widget.TextView(this);
        startTv.setText(R.string.clip_start_label);
        root.addView(startTv);
        android.widget.NumberPicker startPicker = new android.widget.NumberPicker(this);
        startPicker.setMinValue(0);
        startPicker.setMaxValue(startLabels.length - 1);
        startPicker.setDisplayedValues(startLabels);
        startPicker.setWrapSelectorWheel(false);
        root.addView(startPicker);

        android.widget.TextView durTv = new android.widget.TextView(this);
        durTv.setText(R.string.clip_duration_label);
        root.addView(durTv);
        android.widget.NumberPicker durPicker = new android.widget.NumberPicker(this);
        durPicker.setMinValue(0);
        durPicker.setMaxValue(durLabels.length - 1);
        durPicker.setDisplayedValues(durLabels);
        durPicker.setValue(1);
        durPicker.setWrapSelectorWheel(false);
        root.addView(durPicker);

        new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.clip_download_title)
                .setView(root)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    int back = startOffsetSec[startPicker.getValue()];
                    int dur = durationSec[durPicker.getValue()];
                    // Spec 6.2: hard 30-minute cap (defensive — the picker
                    // already only offers valid values, but future callers
                    // building a custom range go through this same path).
                    if (!com.icatchinc.dvr.playback.ClipDurationValidator.isValid(dur)) {
                        dur = com.icatchinc.dvr.playback.ClipDurationValidator.clamp(dur);
                        Toast.makeText(this,
                                getString(R.string.clip_duration_capped),
                                Toast.LENGTH_SHORT).show();
                    }

                    Calendar cal = Calendar.getInstance();
                    cal.set(this.mCurrentYear, this.mCurrentMonth - 1, this.mCurrentDay,
                            this.mCurrentHour, this.mCurrentMinute, this.mCurrentSecond);

                    Calendar startCal = (Calendar) cal.clone();
                    startCal.add(Calendar.SECOND, -back);
                    this.mCurrentYear = startCal.get(Calendar.YEAR);
                    this.mCurrentMonth = startCal.get(Calendar.MONTH) + 1;
                    this.mCurrentDay = startCal.get(Calendar.DAY_OF_MONTH);
                    this.mCurrentHour = startCal.get(Calendar.HOUR_OF_DAY);
                    this.mCurrentMinute = startCal.get(Calendar.MINUTE);
                    this.mCurrentSecond = startCal.get(Calendar.SECOND);

                    Calendar endCal = (Calendar) startCal.clone();
                    endCal.add(Calendar.SECOND, dur);
                    this.mEndYear = endCal.get(Calendar.YEAR);
                    this.mEndMonth = endCal.get(Calendar.MONTH) + 1;
                    this.mEndDay = endCal.get(Calendar.DAY_OF_MONTH);
                    this.mEndHour = endCal.get(Calendar.HOUR_OF_DAY);
                    this.mEndMinute = endCal.get(Calendar.MINUTE);
                    this.mEndSecond = endCal.get(Calendar.SECOND);

                    Message msg = Message.obtain();
                    msg.what = Event.PEERSTREAM_DO_BACKUP;
                    Bundle bundle = new Bundle();
                    bundle.putSerializable(remotedvr.swiftconnection.Meta.SELECTED_CHANNELS_KEY,
                            this.mPlaybackControlHandler.mChannelsHandler.m_selected_channels);
                    msg.setData(bundle);
                    app.getEvent().sendMessage(msg);

                    Toast.makeText(this, getString(R.string.clip_download_started), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // ---- Debug: no-video mode (long-press kbps_rl to toggle) ----
    private static final String DEV_PREFS = "dev_prefs";
    private static final String KEY_NO_VIDEO = "debug_no_video";

    private boolean isDebugNoVideo() {
        return getSharedPreferences(DEV_PREFS, MODE_PRIVATE).getBoolean(KEY_NO_VIDEO, true);
    }

    public void toggleDebugNoVideo() {
        boolean now = !isDebugNoVideo();
        getSharedPreferences(DEV_PREFS, MODE_PRIVATE).edit().putBoolean(KEY_NO_VIDEO, now).apply();
        DVRApplication app = (DVRApplication) getApplication();
        if (app == null || !app.m_bConnected) {
            Toast.makeText(this, "Debug no-video=" + now + " (will apply on next connect)", Toast.LENGTH_SHORT).show();
            return;
        }
        if (now) {
            applyDebugNoVideoMask();
            Toast.makeText(this, "Debug: video stream OFF", Toast.LENGTH_SHORT).show();
        } else {
            // Restore: send normal video bits + audio bits
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
            msg.arg1 = app.getPreference().getVideoChbits();
            msg.arg2 = app.getPreference().getAudioChBits();
            app.getEvent().sendMessage(msg);
            Toast.makeText(this, "Debug: video stream ON", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyDebugNoVideoMask() {
        DVRApplication app = (DVRApplication) getApplication();
        if (app == null || !app.m_bConnected) return;
        Message msg = Message.obtain();
        msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
        msg.arg1 = 0; // video off
        msg.arg2 = app.getPreference().getAudioChBits();
        app.getEvent().sendMessage(msg);
    }

    /** Re-apply no-video mask after a stream re-init (live↔playback or seek).
     *  Schedules multiple attempts because stream init timing varies. */
    public void reapplyNoVideoMaskIfEnabled() {
        if (!isDebugNoVideo()) return;
        Handler h = new Handler(Looper.getMainLooper());
        h.postDelayed(this::applyDebugNoVideoMask, 1500);
        h.postDelayed(this::applyDebugNoVideoMask, 3000);
        h.postDelayed(this::applyDebugNoVideoMask, 5000);
    }

    /**
     * Toggle mute state and persist
     */
    public void toggleMute() {
        DVRApplication app = (DVRApplication) this.getApplication();
        if (app == null || !app.m_bConnected) return;

        m_is_muted = !m_is_muted;
        this.getSharedPreferences("afa_prefs", MODE_PRIVATE)
                .edit().putBoolean("is_muted", m_is_muted).apply();

        if (m_is_muted) {
            // Mute: set audio channel mask to 0
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
            msg.arg1 = app.getPreference().getVideoChbits();
            msg.arg2 = 0;
            app.getEvent().sendMessage(msg);
            Toast.makeText(this, getString(R.string.mute_on), Toast.LENGTH_SHORT).show();
        } else {
            // Unmute: restore audio
            Message msg = Message.obtain();
            msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
            msg.arg1 = app.getPreference().getVideoChbits();
            msg.arg2 = app.getPreference().getAudioChBits();
            app.getEvent().sendMessage(msg);
            Toast.makeText(this, getString(R.string.mute_off), Toast.LENGTH_SHORT).show();
        }

        if (this.mFunctionsAdapter != null) {
            this.mFunctionsAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Phase 2: Start periodic auto quality monitoring.
     * Checks download rate every 5 seconds and switches between HQ/LQ.
     */
    public void startAutoQualityMonitor() {
        if (mAutoQualityHandler == null) {
            mAutoQualityHandler = new Handler(Looper.getMainLooper());
        }
        mAutoQualityRunnable = new Runnable() {
            @Override
            public void run() {
                if (!mAutoQualityEnabled) {
                    mAutoQualityHandler.postDelayed(this, AUTO_QUALITY_CHECK_INTERVAL);
                    return;
                }

                DVRApplication app = (DVRApplication) getApplication();
                if (app == null || !app.m_bConnected || app.getStream() == null) {
                    mAutoQualityHandler.postDelayed(this, AUTO_QUALITY_CHECK_INTERVAL);
                    return;
                }

                // Only auto-adjust in LIVE mode, not playback
                if (RemoteDVRActivity.isPlayingMode) {
                    mAutoQualityHandler.postDelayed(this, AUTO_QUALITY_CHECK_INTERVAL);
                    return;
                }

                // Spec 2.3.1: PeerStream.getDownloadRate() is documented
                // as a rate, but on this vendor SDK build the return
                // value is unusable as a live bitrate:
                //   - observed sequence on a healthy 4-channel stream:
                //     85.5G → 49.1G → 28.8G → 20.4G → 15.8G → 12.9G ...
                //   - raw × elapsed_seconds is roughly constant (~4e11),
                //     which means the backend is effectively reporting
                //     (some_constant / time_since_open), not a moving
                //     bitrate.
                //   - SDK is vendor binary (see memory note
                //     reference_native_sdk.md), no source to fix upstream.
                // Until the SDK exposes a proper rate API, we sample the
                // raw value twice to detect a non-monotonic decrease,
                // tag it UNSUPPORTED once, and stop driving the
                // AdaptiveQualityController / LinkQualityEvaluator from
                // this signal. The scaffolding stays in place so the
                // moment we get a real rate source (frame-count proxy,
                // new SDK, RTDB stats) we can flip a single switch.
                long raw;
                try {
                    raw = app.getStream().getDownloadRate();
                } catch (Throwable t) {
                    mRateStallStreak++;
                    android.util.Log.d("Reconnect",
                            "getDownloadRate threw " + t.getClass().getSimpleName()
                            + " streak=" + mRateStallStreak);
                    if (mRateStallStreak >= RATE_STALL_THRESHOLD) {
                        app.triggerReconnectIfConnected("rate-api-throw");
                        mRateStallStreak = 0;
                    }
                    mAutoQualityHandler.postDelayed(this, AUTO_QUALITY_CHECK_INTERVAL);
                    return;
                }
                if (mLastDownloadBytes >= 0 && raw == mLastDownloadBytes) {
                    mRateStallStreak++;
                    android.util.Log.d("Reconnect",
                            "rate stalled raw=" + raw + " streak=" + mRateStallStreak);
                    if (mRateStallStreak >= RATE_STALL_THRESHOLD) {
                        app.triggerReconnectIfConnected("rate-stall");
                        mRateStallStreak = 0;
                        mAutoQualityHandler.postDelayed(this, AUTO_QUALITY_CHECK_INTERVAL);
                        return;
                    }
                } else {
                    mRateStallStreak = 0;
                }
                if (mLastDownloadBytes < 0) {
                    mLastDownloadBytes = raw;
                    mLastDownloadSampleMs =
                            android.os.SystemClock.elapsedRealtime();
                    android.util.Log.d("AutoQuality",
                            "baseline raw=" + raw);
                    mAutoQualityHandler.postDelayed(this,
                            AUTO_QUALITY_CHECK_INTERVAL);
                    return;
                }
                if (raw < mLastDownloadBytes) {
                    // Non-monotonic → SDK rate API unusable on this build.
                    if (!mRateApiUnsupportedLogged) {
                        android.util.Log.w("AutoQuality",
                                "SDK getDownloadRate() unsupported: raw "
                                + "went " + mLastDownloadBytes + " → "
                                + raw + "; auto-switch disabled");
                        mRateApiUnsupportedLogged = true;
                    }
                    mLastDownloadBytes = raw;
                    mAutoQualityHandler.postDelayed(this,
                            AUTO_QUALITY_CHECK_INTERVAL);
                    return;
                }
                long dRaw = raw - mLastDownloadBytes;
                long dMs = Math.max(1L,
                        android.os.SystemClock.elapsedRealtime()
                                - mLastDownloadSampleMs);
                mLastDownloadBytes = raw;
                mLastDownloadSampleMs =
                        android.os.SystemClock.elapsedRealtime();
                long bytesPerSec = dRaw * 1000L / dMs;
                int kbps = (int) (bytesPerSec * 8L / 1000L);
                android.util.Log.d("AutoQuality",
                        "sample rate=" + kbps + "kbps (dRaw=" + dRaw
                        + " dMs=" + dMs + ")");

                // Spec 7.1/5.2: feed the link quality evaluator. Proxy
                // inputs: dropRatio = 0 (unavailable), latencyMs derived
                // from a 2-tick low-throughput streak → fake 3000ms so
                // evaluator returns UNSTABLE.
                if (kbps < LINK_UNSTABLE_KBPS) {
                    mLinkLowStreak++;
                } else {
                    mLinkLowStreak = 0;
                }
                long proxyLatency = mLinkLowStreak >= 2 ? 3000L : 0L;
                remotedvr.swiftconnection.stream.LinkQualityEvaluator.Quality lq =
                        remotedvr.swiftconnection.stream.LinkQualityEvaluator.evaluate(
                                0.0, proxyLatency);
                com.icatchinc.dvr.ConnectionStatus next =
                        lq == remotedvr.swiftconnection.stream.LinkQualityEvaluator.Quality.UNSTABLE
                                ? com.icatchinc.dvr.ConnectionStatus.UNSTABLE
                                : com.icatchinc.dvr.ConnectionStatus.ONLINE;
                if (next != mLastShownStatus && connected_status_iv != null) {
                    mLastShownStatus = next;
                    com.bumptech.glide.Glide.with(MainActivity.this)
                            .load(next.drawableRes())
                            .into(connected_status_iv);
                }
                int currentActive = app.getPreference().getStreamActive();

                // Lazy-init the controller with whatever the stream is
                // currently on, so we don't immediately fight the user's
                // manual toggle.
                if (mQualityController == null) {
                    mQualityController =
                            new remotedvr.swiftconnection.stream.AdaptiveQualityController(
                                    currentActive == 1
                                        ? remotedvr.swiftconnection.stream.AdaptiveQualityController.Quality.HQ
                                        : remotedvr.swiftconnection.stream.AdaptiveQualityController.Quality.LQ);
                }

                remotedvr.swiftconnection.stream.AdaptiveQualityController.Quality target =
                        mQualityController.onSample(kbps);
                int targetActive =
                        target == remotedvr.swiftconnection.stream.AdaptiveQualityController.Quality.HQ
                                ? 1 : 0;
                if (targetActive != currentActive) {
                    Message msg = Message.obtain();
                    msg.what = Event.PEERSTREAM_SET_ACTIVE;
                    msg.arg1 = targetActive;
                    app.getEvent().sendMessage(msg);
                    Log.i("AdaptiveQuality", "switch to "
                            + (targetActive == 1 ? "HQ" : "LQ")
                            + " at " + kbps + " kbps");
                }

                mAutoQualityHandler.postDelayed(this, AUTO_QUALITY_CHECK_INTERVAL);
            }
        };
        mAutoQualityHandler.postDelayed(mAutoQualityRunnable, AUTO_QUALITY_CHECK_INTERVAL);
    }

    public void stopAutoQualityMonitor() {
        if (mAutoQualityHandler != null && mAutoQualityRunnable != null) {
            mAutoQualityHandler.removeCallbacks(mAutoQualityRunnable);
        }
    }

    /**
     * Phase 2: Show relay (gate door) control dialog.
     * Lists available relays and provides activate/switch buttons.
     */
    public void showRelayControlDialog(DVRApplication app) {
        if (app == null || app.getPeer() == null) {
            Toast.makeText(this, getString(R.string.device_offline_message), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!app.getPeer().isRelaySupported()) {
            Toast.makeText(this, getString(R.string.relay_not_supported), Toast.LENGTH_SHORT).show();
            return;
        }

        PeerRelay[] relays = app.getPeer().getRelays();
        if (relays == null || relays.length == 0) {
            Toast.makeText(this, getString(R.string.relay_not_supported), Toast.LENGTH_SHORT).show();
            return;
        }

        String[] relayNames = new String[relays.length];
        for (int i = 0; i < relays.length; i++) {
            int pole = relays[i].getPole();
            String status = (pole == 1) ? getString(R.string.relay_status_closed) : getString(R.string.relay_status_open);
            relayNames[i] = getString(R.string.relay_gate_label, (i + 1)) + " - " + status;
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.relay_control_title))
                .setItems(relayNames, (dialog, which) -> {
                    showRelaySingleControl(app, relays[which], which);
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    // Spec 9.1.2: relay control requires 1s long-press with circular
    // progress fill + 50ms haptic. Short press shows a warning toast so
    // users don't accidentally open a gate by brushing the screen.
    private static final long RELAY_LONG_PRESS_MS = 1000L;
    private static final int RELAY_HAPTIC_MS = 50;

    private void showRelaySingleControl(DVRApplication app, PeerRelay relay, int index) {
        int currentPole = relay.getPole();
        String statusText = (currentPole == 1)
                ? getString(R.string.relay_status_closed)
                : getString(R.string.relay_status_open);

        View content = getLayoutInflater().inflate(R.layout.dialog_relay_long_press, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.relay_gate_label, (index + 1)) + " (" + statusText + ")")
                .setView(content)
                .setNegativeButton(getString(R.string.cancel), null)
                .create();

        bindRelayLongPress(content.findViewById(R.id.relay_btn_5s),
                content.findViewById(R.id.relay_progress_5s),
                () -> {
                    relay.activate(5);
                    Toast.makeText(this, getString(R.string.relay_activated, 5), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });

        bindRelayLongPress(content.findViewById(R.id.relay_btn_10s),
                content.findViewById(R.id.relay_progress_10s),
                () -> {
                    relay.activate(10);
                    Toast.makeText(this, getString(R.string.relay_activated, 10), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });

        bindRelayLongPress(content.findViewById(R.id.relay_btn_toggle),
                content.findViewById(R.id.relay_progress_toggle),
                () -> {
                    int newPole = (currentPole == 1) ? 0 : 1;
                    relay.doSwitch(newPole);
                    String newStatus = (newPole == 1)
                            ? getString(R.string.relay_status_closed)
                            : getString(R.string.relay_status_open);
                    Toast.makeText(this, newStatus, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });

        dialog.show();
    }

    /**
     * Wires a button's touch events so that holding it for
     * {@link #RELAY_LONG_PRESS_MS} fills the progress bar, vibrates for
     * {@link #RELAY_HAPTIC_MS}, then runs {@code onConfirm}. Releasing early
     * cancels the animation and shows a "please long-press" toast.
     */
    @SuppressLint("ClickableViewAccessibility")
    private void bindRelayLongPress(View button, ProgressBar progress, Runnable onConfirm) {
        final ObjectAnimator[] animHolder = new ObjectAnimator[1];
        final boolean[] confirmed = new boolean[1];
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable[] fireHolder = new Runnable[1];

        button.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    confirmed[0] = false;
                    progress.setProgress(0);
                    animHolder[0] = ObjectAnimator.ofInt(progress, "progress", 0, 1000);
                    animHolder[0].setDuration(RELAY_LONG_PRESS_MS);
                    animHolder[0].start();
                    fireHolder[0] = () -> {
                        confirmed[0] = true;
                        Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                        if (vib != null && vib.hasVibrator()) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                vib.vibrate(VibrationEffect.createOneShot(
                                        RELAY_HAPTIC_MS, VibrationEffect.DEFAULT_AMPLITUDE));
                            } else {
                                vib.vibrate(RELAY_HAPTIC_MS);
                            }
                        }
                        onConfirm.run();
                    };
                    handler.postDelayed(fireHolder[0], RELAY_LONG_PRESS_MS);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!confirmed[0]) {
                        if (animHolder[0] != null) animHolder[0].cancel();
                        if (fireHolder[0] != null) handler.removeCallbacks(fireHolder[0]);
                        progress.setProgress(0);
                        Toast.makeText(this,
                                getString(R.string.relay_short_press_warning),
                                Toast.LENGTH_SHORT).show();
                    }
                    return true;
            }
            return false;
        });
    }

    /**
     * Phase 3: UI mode dialog — switch between normal and senior (large text) mode.
     * Triggered by long-press on logo.
     */
    // Phase 3: UI mode (normal / senior)
    private static final String UI_MODE_PREFS = "ui_mode_prefs";
    private static final String UI_MODE_KEY = "ui_mode";
    public static final String UI_MODE_NORMAL = "normal";
    public static final String UI_MODE_SENIOR = "senior";
    private boolean mIsSeniorMode = false;
    private static final float SENIOR_TEXT_SCALE = 1.4f;
    private static final float SENIOR_BUTTON_SCALE = 1.25f;

    /**
     * Settings dialog — main entry point from function grid position 9 (AFA).
     * Contains: UI mode, notification, quality, AI settings, system info.
     */
    private void showSettingsDialog() {
        String[] items = {
                getString(R.string.settings_ui_mode),
                getString(R.string.settings_notification),
                getString(R.string.settings_quality),
                getString(R.string.settings_ai),
                getString(R.string.settings_event_playback),
                getString(R.string.settings_system_info),
                getString(R.string.settings_contact_support)
        };
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.settings_button))
                .setItems(items, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showUiModeDialog();
                            break;
                        case 1:
                            showNotificationSettingsDialog();
                            break;
                        case 2:
                            showQualityFunction();
                            break;
                        case 3:
                            showAiSettingsDialog();
                            break;
                        case 4:
                            showNotificationFunction();
                            break;
                        case 5:
                            openSystemInfo();
                            break;
                        case 6:
                            showContactSupportDialog();
                            break;
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void showContactSupportDialog() {
        String[] options = {
                getString(R.string.contact_support_email),
                getString(R.string.contact_support_line)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.contact_support_title)
                .setItems(options, (dialog, which) -> {
                    Intent intent;
                    if (which == 0) {
                        intent = new Intent(Intent.ACTION_SENDTO);
                        intent.setData(android.net.Uri.parse("mailto:" + getString(R.string.contact_support_email_address)));
                        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_support_email_subject));
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW,
                                android.net.Uri.parse(getString(R.string.contact_support_line_url)));
                    }
                    try {
                        startActivity(intent);
                    } catch (android.content.ActivityNotFoundException e) {
                        Toast.makeText(this, R.string.contact_support_no_handler, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void openSystemInfo() {
        DVRApplication app = (DVRApplication) getApplication();
        if (app != null && app.m_bConnected) {
            HashMap<String, Object> sentMap = new HashMap<>();
            sentMap.put(remotedvr.swiftconnection.Meta.IS_NEEDED_TO_SHOW_SYSTEM_INFO, Boolean.valueOf(true));
            this.pauseStreamView(true, sentMap);
        } else {
            Intent intent1 = new Intent(this, SystemInfoViewActivity.class);
            intent1.putExtra(Meta.IS_PUSH_NOTIFICATION_REGISTERED_KEY, this.IsPushNotificationRegistered());
            this.startActivityForResult(intent1, Meta.GO_TO_SYSTEM_INFO_VIEW_REQUEST);
        }
    }

    private void showUiModeDialog() {
        String currentMode = getSharedPreferences(UI_MODE_PREFS, MODE_PRIVATE)
                .getString(UI_MODE_KEY, UI_MODE_NORMAL);
        int checkedIndex = UI_MODE_SENIOR.equals(currentMode) ? 1 : 0;

        String[] modes = {
                getString(R.string.ui_mode_normal),
                getString(R.string.ui_mode_senior)
        };

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.ui_mode_title))
                .setSingleChoiceItems(modes, checkedIndex, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int selected = ((AlertDialog) dialog).getListView().getCheckedItemPosition();
                    String newMode = (selected == 1) ? UI_MODE_SENIOR : UI_MODE_NORMAL;
                    if (!newMode.equals(currentMode)) {
                        getSharedPreferences(UI_MODE_PREFS, MODE_PRIVATE)
                                .edit().putString(UI_MODE_KEY, newMode).apply();
                        Toast.makeText(this,
                                getString(R.string.ui_mode_switched, modes[selected]),
                                Toast.LENGTH_SHORT).show();
                        recreate();
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void applySeniorMode() {
        // Scale main screen text views
        scaleTextView(this.dvr_name_tv, SENIOR_TEXT_SCALE);
        scaleTextView(this.channel_tv, SENIOR_TEXT_SCALE);
        scaleTextView(this.connected_status_time_tv, SENIOR_TEXT_SCALE);

        // Scale top bar buttons
        scaleViewSize(this.logo_iv, SENIOR_BUTTON_SCALE);
        scaleViewSize(findViewById(R.id.snapshot_ib), SENIOR_BUTTON_SCALE);
        scaleViewSize(findViewById(R.id.service_ib), SENIOR_BUTTON_SCALE);

        // Scale quick action buttons
        if (this.quick_playback_ib != null) scaleViewSize(this.quick_playback_ib, SENIOR_BUTTON_SCALE);
        if (this.quick_download_ib != null) scaleViewSize(this.quick_download_ib, SENIOR_BUTTON_SCALE);

        // Scale speed control text
        if (this.speed_1x_tv != null) scaleTextView(this.speed_1x_tv, SENIOR_TEXT_SCALE);
        if (this.speed_2x_tv != null) scaleTextView(this.speed_2x_tv, SENIOR_TEXT_SCALE);
        if (this.speed_4x_tv != null) scaleTextView(this.speed_4x_tv, SENIOR_TEXT_SCALE);
        if (this.speed_8x_tv != null) scaleTextView(this.speed_8x_tv, SENIOR_TEXT_SCALE);

        // Scale playback control views
        if (this.mPlaybackControlHandler != null) {
            scaleTextView(this.mPlaybackControlHandler.zoom_level_tv, SENIOR_TEXT_SCALE);
            scaleTextView(this.mPlaybackControlHandler.zoom_in_tv, SENIOR_TEXT_SCALE);
            scaleTextView(this.mPlaybackControlHandler.zoom_out_tv, SENIOR_TEXT_SCALE);
            scaleViewSize(this.mPlaybackControlHandler.jump_prev_ib, SENIOR_BUTTON_SCALE);
            scaleViewSize(this.mPlaybackControlHandler.jump_next_ib, SENIOR_BUTTON_SCALE);

            // Scale time labels in playback view
            View playbackView = findViewById(R.id.view_playback);
            if (playbackView != null) {
                scaleTextView(playbackView.findViewById(R.id.start_title_tv), SENIOR_TEXT_SCALE);
                scaleTextView(playbackView.findViewById(R.id.start_date_tv), SENIOR_TEXT_SCALE);
                scaleTextView(playbackView.findViewById(R.id.start_time_tv), SENIOR_TEXT_SCALE);
                scaleTextView(playbackView.findViewById(R.id.end_title_tv), SENIOR_TEXT_SCALE);
                scaleTextView(playbackView.findViewById(R.id.end_date_tv), SENIOR_TEXT_SCALE);
                scaleTextView(playbackView.findViewById(R.id.end_time_tv), SENIOR_TEXT_SCALE);
            }
        }
    }

    private void scaleTextView(TextView tv, float scale) {
        if (tv == null) return;
        float currentSize = tv.getTextSize(); // in pixels
        tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, currentSize * scale);
    }

    private void scaleViewSize(View v, float scale) {
        if (v == null) return;
        android.view.ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp.width > 0) lp.width = (int) (lp.width * scale);
        if (lp.height > 0) lp.height = (int) (lp.height * scale);
        v.setLayoutParams(lp);
    }

    /**
     * Phase 2: Show notification settings dialog.
     *
     * Slim entry point: global push enable (toggles DVR-side registration via
     * PEER_NOTIFICATION_ENABLE) + LINE Notify config + button to open
     * NotificationSettingsActivity for quiet hours / per-device mute.
     *
     * Event-type checkboxes were removed because the FCM PushMessage payload
     * only carries Live/Play (PushNotificationWatchType has no
     * motion/sensor/alarm enum), so client-side category filtering is
     * structurally impossible without a payload change.
     */

    private static final String NOTIF_PREFS = "notification_settings";
    private static final String NOTIF_KEY_ENABLED = "notif_enabled";

    private void showNotificationSettingsDialog() {
        SharedPreferences prefs = getSharedPreferences(NOTIF_PREFS, MODE_PRIVATE);
        boolean enabled = prefs.getBoolean(NOTIF_KEY_ENABLED, true);

        int dp16 = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        int dp8 = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp16, dp16, dp16, dp8);

        CheckBox enableCb = new CheckBox(this);
        enableCb.setText(getString(R.string.notif_enable));
        enableCb.setChecked(enabled);
        enableCb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        layout.addView(enableCb);

        TextView advancedBtn = new TextView(this);
        advancedBtn.setText(getString(R.string.notif_settings_title));
        advancedBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        advancedBtn.setTextColor(Color.parseColor("#1976D2"));
        advancedBtn.setPadding(0, dp16, 0, dp16);
        advancedBtn.setOnClickListener(v ->
                startActivity(new Intent(this, NotificationSettingsActivity.class)));
        layout.addView(advancedBtn);

        LineNotifyHelper lineHelper = new LineNotifyHelper(this);

        TextView lineLabel = new TextView(this);
        lineLabel.setText(getString(R.string.line_notify_title));
        lineLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        lineLabel.setPadding(0, dp16, 0, dp8);
        lineLabel.setTextColor(Color.DKGRAY);
        layout.addView(lineLabel);

        CheckBox lineEnableCb = new CheckBox(this);
        lineEnableCb.setText(getString(R.string.line_notify_enable));
        lineEnableCb.setChecked(lineHelper.isEnabled());
        layout.addView(lineEnableCb);

        android.widget.EditText lineTokenEt = new android.widget.EditText(this);
        lineTokenEt.setHint(getString(R.string.line_notify_token_hint));
        lineTokenEt.setText(lineHelper.getToken());
        lineTokenEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        lineTokenEt.setSingleLine(true);
        layout.addView(lineTokenEt);

        TextView lineTestBtn = new TextView(this);
        lineTestBtn.setText(getString(R.string.line_notify_test));
        lineTestBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        lineTestBtn.setTextColor(Color.parseColor("#1976D2"));
        lineTestBtn.setPadding(dp8, dp8, dp8, dp8);
        lineTestBtn.setOnClickListener(v -> {
            String token = lineTokenEt.getText().toString().trim();
            if (token.isEmpty()) {
                Toast.makeText(this, getString(R.string.line_notify_no_token), Toast.LENGTH_SHORT).show();
                return;
            }
            lineHelper.setToken(token);
            new Thread(() -> {
                boolean success = lineHelper.sendNotification(getString(R.string.line_notify_test_message));
                runOnUiThread(() -> Toast.makeText(this,
                        getString(success ? R.string.line_notify_test_ok : R.string.line_notify_test_fail),
                        Toast.LENGTH_SHORT).show());
            }).start();
        });
        layout.addView(lineTestBtn);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(layout);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.notif_settings_title))
                .setView(scrollView)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    boolean newEnabled = enableCb.isChecked();
                    prefs.edit().putBoolean(NOTIF_KEY_ENABLED, newEnabled).apply();
                    lineHelper.setEnabled(lineEnableCb.isChecked());
                    lineHelper.setToken(lineTokenEt.getText().toString().trim());

                    DVRApplication app = (DVRApplication) getApplication();
                    if (app != null && app.m_bConnected) {
                        Message msg = Message.obtain();
                        msg.what = Event.PEER_NOTIFICATION_ENABLE;
                        msg.obj = newEnabled;
                        app.getEvent().sendMessage(msg);
                    }
                    Toast.makeText(this, getString(R.string.notif_saved), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    // ============================================================
    // Phase 4: AI Voice Search
    // ============================================================
    private static final int REQUEST_VOICE_SEARCH = 9901;

    private void startVoiceSearch() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, getString(R.string.voice_not_available), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-TW");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_listening));
        try {
            startActivityForResult(intent, REQUEST_VOICE_SEARCH);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.voice_not_available), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleVoiceResult(Intent data) {
        java.util.ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results == null || results.isEmpty()) {
            Toast.makeText(this, getString(R.string.voice_no_speech), Toast.LENGTH_SHORT).show();
            return;
        }
        String spokenText = results.get(0);
        Toast.makeText(this, getString(R.string.voice_processing) + " \"" + spokenText + "\"", Toast.LENGTH_SHORT).show();

        AiCommandService service = AiCommandDispatcher.getService(this);
        service.parseCommand(spokenText, new AiCommandService.CommandCallback() {
            @Override
            public void onResult(AiCommand cmd) {
                runOnUiThread(() -> executeAiCommand(cmd));
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, error, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void executeAiCommand(AiCommand cmd) {
        if (!cmd.isValid()) {
            String msg = cmd.errorMessage != null && !cmd.errorMessage.isEmpty()
                    ? cmd.errorMessage
                    : getString(R.string.voice_result_unknown);
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            return;
        }

        DVRApplication app = (DVRApplication) this.getApplication();
        if (app == null || !app.m_bConnected) {
            Toast.makeText(this, getString(R.string.device_disconnected), Toast.LENGTH_SHORT).show();
            return;
        }

        switch (cmd.action) {
            case PLAYBACK: {
                if (cmd.datetime <= 0) {
                    Toast.makeText(this, getString(R.string.voice_result_unknown), Toast.LENGTH_SHORT).show();
                    return;
                }
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(cmd.datetime);

                this.mCurrentYear = cal.get(Calendar.YEAR);
                this.mCurrentMonth = cal.get(Calendar.MONTH) + 1;
                this.mCurrentDay = cal.get(Calendar.DAY_OF_MONTH);
                this.mCurrentHour = cal.get(Calendar.HOUR_OF_DAY);
                this.mCurrentMinute = cal.get(Calendar.MINUTE);
                this.mCurrentSecond = cal.get(Calendar.SECOND);

                this.setBottomType(BottomType.BottomType_Playback);

                Message msg = Message.obtain();
                msg.what = Event.PEER_PLAYING_INIT;
                app.getEvent().sendMessage(msg);

                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.getDefault());
                String timeStr = sdf.format(cal.getTime());
                Toast.makeText(this, getString(R.string.voice_result_playback, timeStr), Toast.LENGTH_SHORT).show();

                // Phase 4 semantic event search: after the seek lands, jump forward
                // to the nearest recorded segment/event so the user actually sees activity.
                if (cmd.searchEvent && this.mPlaybackControlHandler != null) {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        try {
                            this.mPlaybackControlHandler.jumpToAdjacentSegment(true);
                            Toast.makeText(this, getString(R.string.voice_result_event_found), Toast.LENGTH_SHORT).show();
                        } catch (Exception ignored) {}
                    }, 1500);
                }
                break;
            }

            case LIVE: {
                if (RemoteDVRActivity.isPlayingMode || RemoteDVRActivity.isEventPlayingMode) {
                    this.setBottomType(BottomType.BottomType_Live);
                    Message msg = Message.obtain();
                    msg.what = Event.PLAYING_MODE_RELEASE;
                    app.getEvent().sendMessage(msg);
                }
                Toast.makeText(this, getString(R.string.voice_result_live), Toast.LENGTH_SHORT).show();
                break;
            }

            case SWITCH_CAMERA: {
                if (cmd.camera < 1) break;
                int channelBit = 1 << (cmd.camera - 1);
                Message msg = Message.obtain();
                msg.what = Event.PEERSTREAM_SET_CHANNELS_MASK;
                msg.arg1 = channelBit;
                msg.arg2 = app.getPreference().getAudioChBits();
                app.getEvent().sendMessage(msg);
                Toast.makeText(this, getString(R.string.voice_result_camera, cmd.camera), Toast.LENGTH_SHORT).show();
                break;
            }

            case RELAY_ACTIVATE: {
                showRelayControlDialog(app);
                Toast.makeText(this, getString(R.string.voice_result_relay), Toast.LENGTH_SHORT).show();
                break;
            }

            case SNAPSHOT: {
                Message msg = Message.obtain();
                msg.what = Event.SNAPSHOT;
                app.getEvent().sendMessage(msg);
                Toast.makeText(this, getString(R.string.voice_result_snapshot), Toast.LENGTH_SHORT).show();
                break;
            }

            case DOWNLOAD: {
                if (RemoteDVRActivity.isPlayingMode) {
                    startQuickDownload();
                    Toast.makeText(this, getString(R.string.voice_result_download), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, getString(R.string.voice_result_unknown), Toast.LENGTH_SHORT).show();
                }
                break;
            }

            default:
                Toast.makeText(this, getString(R.string.voice_result_unknown), Toast.LENGTH_LONG).show();
                break;
        }
    }

    /**
     * Show AI endpoint settings dialog (engineer-level setting).
     * Triggered from long-press menu alongside UI mode.
     */
    private void showAiSettingsDialog() {
        String currentEndpoint = AiCommandDispatcher.getEndpoint(this);
        String currentApiKey = AiCommandDispatcher.getApiKey(this);

        int dp16 = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        int dp8 = dp16 / 2;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp16, dp8, dp16, dp8);

        TextView endpointLabel = new TextView(this);
        endpointLabel.setText("API Endpoint:");
        endpointLabel.setTextColor(Color.WHITE);
        layout.addView(endpointLabel);

        android.widget.EditText endpointInput = new android.widget.EditText(this);
        endpointInput.setHint("https://api.deepseek.com/v1");
        endpointInput.setText(currentEndpoint);
        endpointInput.setTextColor(Color.WHITE);
        endpointInput.setHintTextColor(Color.GRAY);
        endpointInput.setTextSize(13);
        layout.addView(endpointInput);

        TextView keyLabel = new TextView(this);
        keyLabel.setText("API Key:");
        keyLabel.setTextColor(Color.WHITE);
        keyLabel.setPadding(0, dp8, 0, 0);
        layout.addView(keyLabel);

        android.widget.EditText keyInput = new android.widget.EditText(this);
        keyInput.setHint("sk-...");
        keyInput.setText(currentApiKey);
        keyInput.setTextColor(Color.WHITE);
        keyInput.setHintTextColor(Color.GRAY);
        keyInput.setTextSize(13);
        layout.addView(keyInput);

        TextView infoLabel = new TextView(this);
        infoLabel.setText(R.string.ai_settings_local_hint);
        infoLabel.setTextColor(Color.GRAY);
        infoLabel.setTextSize(11);
        infoLabel.setPadding(0, dp8, 0, 0);
        layout.addView(infoLabel);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.ai_settings_title))
                .setView(layout)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String endpoint = endpointInput.getText().toString().trim();
                    String apiKey = keyInput.getText().toString().trim();
                    AiCommandDispatcher.setEndpoint(this, endpoint);
                    AiCommandDispatcher.setApiKey(this, apiKey);
                    Toast.makeText(this, getString(R.string.ai_endpoint_saved), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }
}
