package com.icatchinc.dvr;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.util.Log;
import android.view.Display;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.mediation.MediationBannerAd;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class AdUtil extends Context {
    public static final String TAG = AdUtil.class.getName();
    static AdStatusListener mAdStatusListener = null;
    static  AdListener mInterstitialAdLoad  = null;

    static RewardedAdLoadCallback mRewardedAdLoad = null;

    static InterstitialAdLoadCallback mnterstitialAdLoad = null;

    private static InterstitialAdLoadCallback interstitialAdLoadCallbackListener;
    private static InterstitialAdLoadCallback interstitialAdLoadCallbackListener() {
        return mnterstitialAdLoad;
    }

    private static FrameLayout adContainerView;

    @Override
    public AssetManager getAssets() {
        return null;
    }

    @Override
    public Resources getResources() {
        return null;
    }

    @Override
    public PackageManager getPackageManager() {
        return null;
    }

    @Override
    public ContentResolver getContentResolver() {
        return null;
    }

    @Override
    public Looper getMainLooper() {
        return null;
    }

    @Override
    public Context getApplicationContext() {
        return null;
    }

    @Override
    public void setTheme(int resid) {

    }

    @Override
    public Resources.Theme getTheme() {
        return null;
    }

    @Override
    public ClassLoader getClassLoader() {
        return null;
    }

    @Override
    public String getPackageName() {
        return null;
    }

    @Override
    public ApplicationInfo getApplicationInfo() {
        return null;
    }

    @Override
    public String getPackageResourcePath() {
        return null;
    }

    @Override
    public String getPackageCodePath() {
        return null;
    }

    @Override
    public SharedPreferences getSharedPreferences(String name, int mode) {
        return null;
    }

    @Override
    public boolean moveSharedPreferencesFrom(Context sourceContext, String name) {
        return false;
    }

    @Override
    public boolean deleteSharedPreferences(String name) {
        return false;
    }

    @Override
    public FileInputStream openFileInput(String name) throws FileNotFoundException {
        return null;
    }

    @Override
    public FileOutputStream openFileOutput(String name, int mode) throws FileNotFoundException {
        return null;
    }

    @Override
    public boolean deleteFile(String name) {
        return false;
    }

    @Override
    public File getFileStreamPath(String name) {
        return null;
    }

    @Override
    public File getDataDir() {
        return null;
    }

    @Override
    public File getFilesDir() {
        return null;
    }

    @Override
    public File getNoBackupFilesDir() {
        return null;
    }

    @Nullable
    @Override
    public File getExternalFilesDir(@Nullable String type) {
        return null;
    }

    @Override
    public File[] getExternalFilesDirs(String type) {
        return new File[0];
    }

    @Override
    public File getObbDir() {
        return null;
    }

    @Override
    public File[] getObbDirs() {
        return new File[0];
    }

    @Override
    public File getCacheDir() {
        return null;
    }

    @Override
    public File getCodeCacheDir() {
        return null;
    }

    @Nullable
    @Override
    public File getExternalCacheDir() {
        return null;
    }

    @Override
    public File[] getExternalCacheDirs() {
        return new File[0];
    }

    @Override
    public File[] getExternalMediaDirs() {
        return new File[0];
    }

    @Override
    public String[] fileList() {
        return new String[0];
    }

    @Override
    public File getDir(String name, int mode) {
        return null;
    }

    @Override
    public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory) {
        return null;
    }

    @Override
    public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory, @Nullable DatabaseErrorHandler errorHandler) {
        return null;
    }

    @Override
    public boolean moveDatabaseFrom(Context sourceContext, String name) {
        return false;
    }

    @Override
    public boolean deleteDatabase(String name) {
        return false;
    }

    @Override
    public File getDatabasePath(String name) {
        return null;
    }

    @Override
    public String[] databaseList() {
        return new String[0];
    }

    @Override
    public Drawable getWallpaper() {
        return null;
    }

    @Override
    public Drawable peekWallpaper() {
        return null;
    }

    @Override
    public int getWallpaperDesiredMinimumWidth() {
        return 0;
    }

    @Override
    public int getWallpaperDesiredMinimumHeight() {
        return 0;
    }

    @Override
    public void setWallpaper(Bitmap bitmap) throws IOException {

    }

    @Override
    public void setWallpaper(InputStream data) throws IOException {

    }

    @Override
    public void clearWallpaper() throws IOException {

    }

    @Override
    public void startActivity(Intent intent) {

    }

    @Override
    public void startActivity(Intent intent, @Nullable Bundle options) {

    }

    @Override
    public void startActivities(Intent[] intents) {

    }

    @Override
    public void startActivities(Intent[] intents, Bundle options) {

    }

    @Override
    public void startIntentSender(IntentSender intent, @Nullable Intent fillInIntent, int flagsMask, int flagsValues, int extraFlags) throws IntentSender.SendIntentException {

    }

    @Override
    public void startIntentSender(IntentSender intent, @Nullable Intent fillInIntent, int flagsMask, int flagsValues, int extraFlags, @Nullable Bundle options) throws IntentSender.SendIntentException {

    }

    @Override
    public void sendBroadcast(Intent intent) {

    }

    @Override
    public void sendBroadcast(Intent intent, @Nullable String receiverPermission) {

    }

    @Override
    public void sendOrderedBroadcast(Intent intent, @Nullable String receiverPermission) {

    }

    @Override
    public void sendOrderedBroadcast(@NonNull Intent intent, @Nullable String receiverPermission, @Nullable BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {

    }

    @Override
    public void sendBroadcastAsUser(Intent intent, UserHandle user) {

    }

    @Override
    public void sendBroadcastAsUser(Intent intent, UserHandle user, @Nullable String receiverPermission) {

    }

    @Override
    public void sendOrderedBroadcastAsUser(Intent intent, UserHandle user, @Nullable String receiverPermission, BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {

    }

    @Override
    public void sendStickyBroadcast(Intent intent) {

    }

    @Override
    public void sendStickyOrderedBroadcast(Intent intent, BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {

    }

    @Override
    public void removeStickyBroadcast(Intent intent) {

    }

    @Override
    public void sendStickyBroadcastAsUser(Intent intent, UserHandle user) {

    }

    @Override
    public void sendStickyOrderedBroadcastAsUser(Intent intent, UserHandle user, BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {

    }

    @Override
    public void removeStickyBroadcastAsUser(Intent intent, UserHandle user) {

    }

    @Nullable
    @Override
    public Intent registerReceiver(@Nullable BroadcastReceiver receiver, IntentFilter filter) {
        return null;
    }

    @Nullable
    @Override
    public Intent registerReceiver(@Nullable BroadcastReceiver receiver, IntentFilter filter, int flags) {
        return null;
    }

    @Nullable
    @Override
    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, @Nullable String broadcastPermission, @Nullable Handler scheduler) {
        return null;
    }

    @Nullable
    @Override
    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, @Nullable String broadcastPermission, @Nullable Handler scheduler, int flags) {
        return null;
    }

    @Override
    public void unregisterReceiver(BroadcastReceiver receiver) {

    }

    @Nullable
    @Override
    public ComponentName startService(Intent service) {
        return null;
    }

    @Nullable
    @Override
    public ComponentName startForegroundService(Intent service) {
        return null;
    }

    @Override
    public boolean stopService(Intent service) {
        return false;
    }

    @Override
    public boolean bindService(@NonNull Intent service, @NonNull ServiceConnection conn, int flags) {
        return false;
    }

    @Override
    public void unbindService(@NonNull ServiceConnection conn) {

    }

    @Override
    public boolean startInstrumentation(@NonNull ComponentName className, @Nullable String profileFile, @Nullable Bundle arguments) {
        return false;
    }

    @Override
    public Object getSystemService(@NonNull String name) {
        return null;
    }

    @Nullable
    @Override
    public String getSystemServiceName(@NonNull Class<?> serviceClass) {
        return null;
    }

    @Override
    public int checkPermission(@NonNull String permission, int pid, int uid) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int checkCallingPermission(@NonNull String permission) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int checkCallingOrSelfPermission(@NonNull String permission) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int checkSelfPermission(@NonNull String permission) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void enforcePermission(@NonNull String permission, int pid, int uid, @Nullable String message) {

    }

    @Override
    public void enforceCallingPermission(@NonNull String permission, @Nullable String message) {

    }

    @Override
    public void enforceCallingOrSelfPermission(@NonNull String permission, @Nullable String message) {

    }

    @Override
    public void grantUriPermission(String toPackage, Uri uri, int modeFlags) {

    }

    @Override
    public void revokeUriPermission(Uri uri, int modeFlags) {

    }

    @Override
    public void revokeUriPermission(String toPackage, Uri uri, int modeFlags) {

    }

    @Override
    public int checkUriPermission(Uri uri, int pid, int uid, int modeFlags) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int checkCallingUriPermission(Uri uri, int modeFlags) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int checkCallingOrSelfUriPermission(Uri uri, int modeFlags) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int checkUriPermission(@Nullable Uri uri, @Nullable String readPermission, @Nullable String writePermission, int pid, int uid, int modeFlags) {
        return PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void enforceUriPermission(Uri uri, int pid, int uid, int modeFlags, String message) {

    }

    @Override
    public void enforceCallingUriPermission(Uri uri, int modeFlags, String message) {

    }

    @Override
    public void enforceCallingOrSelfUriPermission(Uri uri, int modeFlags, String message) {

    }

    @Override
    public void enforceUriPermission(@Nullable Uri uri, @Nullable String readPermission, @Nullable String writePermission, int pid, int uid, int modeFlags, @Nullable String message) {

    }

    @Override
    public Context createPackageContext(String packageName, int flags) throws PackageManager.NameNotFoundException {
        return null;
    }

    @Override
    public Context createContextForSplit(String splitName) throws PackageManager.NameNotFoundException {
        return null;
    }

    @Override
    public Context createConfigurationContext(@NonNull Configuration overrideConfiguration) {
        return null;
    }

    @Override
    public Context createDisplayContext(@NonNull Display display) {
        return null;
    }

    @Override
    public Context createDeviceProtectedStorageContext() {
        return null;
    }

    @Override
    public boolean isDeviceProtectedStorage() {
        return false;
    }

    public enum  AdType {
        BannerAd,
        InterstitialAd,
        RewardedAd,
        NativeAd,
    }

    static AdRequest adRequest;

    public static InterstitialAd mInterstitialAd;

    public static MediationBannerAd mMediationBannerAd;

    static RewardedAd mRewardedAd;

    //static Prefs prefs;


    public interface AdStatusListener {
        void bannerOnAdClosed();
        void bannerOnAdFailedToLoad(@NonNull LoadAdError loadAdError);
        //void bannerOnAdLeftApplication();
        void bannerOnAdOpened();
        void bannerOnAdLoaded();
        void bannerOnAdClicked();
        void bannerOnAdImpression();
    }


    public static void setAdStatusListener(AdStatusListener adStatusListener) {
        mAdStatusListener = adStatusListener;
    }

    public static AdStatusListener getAdStatusListener() {
        return mAdStatusListener;
    }

    public static void setInterstitialAdLoadListener(AdListener interstitialAdLoadCallback) {
        mInterstitialAdLoad = interstitialAdLoadCallback;
    }

    public static AdListener getInterstitialAdLoadCallbackListener() {
        return mInterstitialAdLoad;
    }

    public static void setmRewardedAdLoadListener(RewardedAdLoadCallback rewardedAdLoadCallback) {
        mRewardedAdLoad = rewardedAdLoadCallback;
    }

    public static RewardedAdLoadCallback getRewardedAdLoadCallbackListener() {
        return mRewardedAdLoad;
    }

    private static boolean initialLayoutComplete = false;



    public static boolean showBannerAd(AdView adView) {
/*
        if (adView == null) {
            return false;
        }

        MainActivity.adRequest = new AdRequest.Builder().build();


        FirebaseApp.initializeApp( MainActivity.mainActivity );



        List<String> testDevices = new ArrayList<>();
        testDevices.add(AdRequest.DEVICE_ID_EMULATOR);
        testDevices.add(MainActivity.mainActivity.getApplicationContext().getString( R.string.ad_app_id ));

        RequestConfiguration requestConfiguration
                = new RequestConfiguration.Builder()
                .setTestDeviceIds(testDevices)
                .build();
        MobileAds.setRequestConfiguration(requestConfiguration);



        // Initialize the Mobile Ads SDK.
        MobileAds.initialize(MainActivity.mainActivity, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) { }
        });
        // Since we're loading the banner based on the adContainerView size, we need
        // to wait until this view is laid out before we can get the width.
        //adContainerView.addView(adView);
        //adContainerView.getViewTreeObserver().addOnGlobalLayoutListener(

        adView.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (!initialLayoutComplete) {
                            initialLayoutComplete = true;
                            MainActivity.loadBanner();
                        }
                    }
                });
*/
        return true;
    }


    public static InterstitialAd initInterstitialAd(Activity activity, AdListener adListener) {
/*
        if (adListener == null) {
            return null;
        }

        FirebaseApp.initializeApp( activity );

        MobileAds.initialize(activity, initializationStatus -> {
        });

        //prefs = new Prefs(context);

        adRequest = new AdRequest.Builder().build();
        //if (!prefs.getBoolean("adILoaded", false)) {

        InterstitialAd.load(activity, activity.getString(R.string.ad_test_id_interstitial), adRequest,

        new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                // The mInterstitialAd reference will be null until
                // an ad is loaded.
                mInterstitialAd = interstitialAd;
                Log.d(TAG, "an InterstitialAd is loaded.");
                //mInterstitialAd.show(activity);
                //prefs.setBoolean("adILoaded", true);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                // Handle the error
                mInterstitialAd = null;
                Log.d(TAG, "FAILED to load ad." + loadAdError.getMessage());
                //prefs.setBoolean("adILoaded", false);
            }
        });

        loadInterstitialAd(activity);
        //showInterstitialAd(activity, mInterstitialAd);
         */

        if (Objects.nonNull( (mInterstitialAd) )) {
            return mInterstitialAd;
        } else{
            return null;
        }

    }

    static boolean loadInterstitialAd(Activity activity) {
 /*
        //if (!prefs.getBoolean("adILoaded", false)) {
        InterstitialAd.load(activity, activity.getString(R.string.ad_test_id_interstitial), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        Log.d(TAG, "an InterstitialAd is loaded.");
                        mInterstitialAd.show(activity);
                        //prefs.setBoolean("adILoaded", true);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        mInterstitialAd = null;
                        Log.d(TAG, "FAILED to load ad." + loadAdError.getMessage());
                        //prefs.setBoolean("adILoaded", false);
                    }
                });
        //}

  */

        if (Objects.nonNull( (mInterstitialAd) )) {
            return true;
        } else{
            return false;
        }
    }

    public static boolean showInterstitialAd(Activity activity, InterstitialAd interstitialAd) {

        if (Objects.nonNull( interstitialAd  )) {
/*
            interstitialAd.show( activity);

 */
            return true;
        } else {
            Log.d("TAG", "The interstitial wasn't loaded yet.");
            return false;
        }


    }

    public static RewardedAd initRewardedAd(Activity activity, RewardedAdLoadCallback adLoadCallback) {
        /*
        if (adLoadCallback == null) {
            return null;
        }

        FirebaseApp.initializeApp( activity.getBaseContext() );

        MobileAds.initialize(activity.getApplicationContext(), initializationStatus -> {
        });

        //prefs = new Prefs(activity.getApplicationContext());

        adRequest = new AdRequest.Builder().build();
        //if (!prefs.getBoolean("adILoaded", false)) {

        RewardedAd.load(activity.getApplicationContext(), activity.getApplicationContext().getString(R.string.ad_test_id_rewarded), adRequest, adLoadCallback

        );

        //}

        //loadBannerAd(context);
        loadRewardedAd(activity);*/

        if (Objects.nonNull( (mRewardedAd) )) {
            return mRewardedAd;
        } else {
            return null;
        }
    }

    public static boolean loadRewardedAd(Context context) {
        /*
        //if (!prefs.getBoolean("adILoaded", false)) {

        RewardedAd.load(context, context.getString(R.string.ad_test_id_rewarded), adRequest,
                new RewardedAdLoadCallback(){
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mRewardedAd = rewardedAd;
                        Log.d(TAG, "an Rewardedad is loaded.");
                        //mInterstitialAd.show(activity);
                        //prefs.setBoolean("RewardedadILoaded", true);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        mRewardedAd  = null;
                        Log.d(TAG, "FAILED to load RewardedAd." + loadAdError.getMessage());
                        //prefs.setBoolean("RewardedadILoaded", false);
                    }
                });
        //}

        }*/
        if (Objects.nonNull( (mRewardedAd) )) {
            return true;
        } else {
            return false;
        }

    }

    public static boolean showRewardedAd(Activity activity, RewardedAd rewardedAd, RewardedAdLoadCallback adCallback) {

        if (rewardedAd == null || adCallback == null) {
            return false;
        }


        if (Objects.nonNull( mRewardedAd )) {
/*
            rewardedAd.show(activity, (OnUserEarnedRewardListener) adCallback );

 */
            return true;
        } else {
            Log.d("TAG", "The rewarded ad wasn't loaded yet.");
            return false;
        }
    }

    public static boolean showAdsWithSpecificTypes(Activity activity, List<AdType> adTypeList, InterstitialAd interstitialAd, RewardedAd rewardedAd, RewardedAdLoadCallback adCallback) {
/*
        int i1 = ThreadLocalRandom.current().nextInt(0, 2);
        Log.e(TAG, "隨機號碼:" + i1);
        switch (adTypeList.get(i1)) {
            case BannerAd:
                return false;
            case RewardedAd:
                if (rewardedAd == null || adCallback == null) {
                    return false;
                }

                if (!showRewardedAd(activity, rewardedAd, adCallback)) {
                    return false;
                }
                else {
                    return true;
                }
            case InterstitialAd:
                if (interstitialAd == null) {
                    return false;
                }

                if (!showInterstitialAd(activity, interstitialAd)) {
                    return false;
                }
                else {
                    return true;
                }
        }

*/
        return false;
    }
}
