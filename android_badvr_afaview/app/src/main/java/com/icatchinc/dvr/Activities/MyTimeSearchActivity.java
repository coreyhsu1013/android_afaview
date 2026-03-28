package com.icatchinc.dvr.Activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.icatchinc.dvr.AdUtil;

import androidx.annotation.NonNull;
import remotedvr.swiftconnection.Meta;
import remotedvr.swiftconnection.dvr.TimeSearchActivity;

public class MyTimeSearchActivity extends TimeSearchActivity {
    InterstitialAd mInterstitialAd;
    RewardedAd mRewardedAd;

    RewardedAdLoadCallback adLoadCallback;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //this.mInterstitialAd = new InterstitialAd(this);

        this.mInterstitialAd = AdUtil.initInterstitialAd(this,  new AdListener() {
            @Override
            public void onAdClosed() {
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

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
            }

            @Override
            public void onAdOpened() {
            }

            @Override
            public void onAdLoaded() {
            }

            @Override
            public void onAdClicked() {
            }
        });


/*

        this.mRewardedAd = AdUtil.initRewardedAd(this,  adLoadCallback);
        this.mPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPeer = mApp.getPeer();
                if (mPeer == null) {
                    Log.e(TAG, "get app peer =_=");
                    return;
                }

                boolean result = AdUtil.showAdsWithSpecificTypes(MyTimeSearchActivity.this, new ArrayList<AdUtil.AdType>() {{
                            add(AdUtil.AdType.InterstitialAd);
                            add(AdUtil.AdType.RewardedAd);
                        }}
                        , MyTimeSearchActivity.this.mInterstitialAd, MyTimeSearchActivity.this.mRewardedAd, new RewardedAdLoadCallback() {

                            @Override
                            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                                // The mInterstitialAd reference will be null until
                                // an ad is loaded.
                               // mRewardedAd = rewardedAd;
                                Log.d(TAG, "an InterstitialAd/Rewardedad is loaded.");
                                //mInterstitialAd.show(activity);
                                mRewardedAd.show(MyTimeSearchActivity.this, (OnUserEarnedRewardListener) rewardItem -> {
                                    // Handle the reward.
                                    Log.d(TAG, "The user earned the reward.");
                                    //int rewardAmount = rewardItem.getAmount();
                                    //String rewardType = rewardItem.getType();

                                    // Ad closed.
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
                                    intent.putExtras(bundle);
                                    setResult(Activity.RESULT_OK, intent);
                                    finish();
                                } );
                                //prefs.setBoolean("RewardedadILoaded", true);
                            }

                            @Override
                            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                                // Handle the error
                                mRewardedAd  = null;
                                Log.d(TAG, "FAILED to load RewardedAd." + loadAdError.getMessage());
                                //prefs.setBoolean("RewardedadILoaded", false);
                            }


                            @Override
                            public void onRewardedAdOpened() {
                                // Ad opened.
                            }

                            @Override
                            public void onRewardedAdClosed() {
                                // Ad closed.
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
                                intent.putExtras(bundle);
                                setResult(Activity.RESULT_OK, intent);
                                finish();
                            }

                            @Override
                            public void onUserEarnedReward(@NonNull RewardItem reward) {
                                // User earned reward.
                            }

                            @Override
                            public void onRewardedAdFailedToShow(int errorCode) {
                                // Ad failed to display.
                            }
                        });


                boolean result = false;
                if (!result) {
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
            }
        });
*/

        /*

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

         */
    }

    @Override
    protected void onResume() {
        super.onResume();

//        if (!Utilities.isAccessibilitySettingsOn(getApplicationContext())) {
//            Intent intent2 = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
//            intent2.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent2);
//
//            Utilities.showOpeningACCToast(getApplicationContext());
//        }
    }
}
