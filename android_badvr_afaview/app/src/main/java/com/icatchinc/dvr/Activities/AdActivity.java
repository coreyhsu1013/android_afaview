package com.icatchinc.dvr.Activities;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.icatchinc.dvr.AdUtil;
import com.icatchinc.dvr.R;

import java.util.ArrayList;

import androidx.annotation.NonNull;

public class AdActivity extends BaseActivity {
    InterstitialAd mInterstitialAd;
    RewardedAdLoadCallback rewardedAdLoadCallback;
    RewardedAd mRewardedAd;

    TextView click;

    CountDownTimer mCountDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ad);

        this.click = this.findViewById(R.id.click);
        this.click.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AdUtil.showAdsWithSpecificTypes(AdActivity.this, new ArrayList<AdUtil.AdType>() {{
                            add(AdUtil.AdType.InterstitialAd);
                            add(AdUtil.AdType.RewardedAd);
                        }}
                        , AdActivity.this.mInterstitialAd, AdActivity.this.mRewardedAd, new RewardedAdLoadCallback(){
                                @Override
                                public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                                    // The mInterstitialAd reference will be null until
                                    // an ad is loaded.
                                    mRewardedAd = rewardedAd;
                                    Log.d(TAG, "an Rewardedad is loaded.");
                                    //mInterstitialAd.show(activity);

                                    AdActivity.this.mCountDownTimer.start();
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
                        }

                    /*
                            @Override
                            public void onRewardedAdOpened() {
                                // Ad opened.
                                AdActivity.this.mCountDownTimer.start();
                            }

                            @Override
                            public void onRewardedAdClosed() {
                                // Ad closed.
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


            } */
        });

        this.mCountDownTimer = new CountDownTimer(10 * 1000, 10 * 1000) {
            @Override
            public void onTick(long l) {

            }

            @Override
            public void onFinish() {
                this.cancel();
                AdActivity.this.mCountDownTimer = null;
                AdActivity.this.finish();
            }
        };


        //this.mInterstitialAd = new InterstitialAd(this);
        this.mInterstitialAd = AdUtil.initInterstitialAd(this,  new AdListener() {
            @Override
            public void onAdClosed() {
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError var1) {
            }


/*
            @Override
            public void onAdLeftApplication() {
            }

 */

            @Override
            public void onAdOpened() {
                AdActivity.this.mCountDownTimer.start();
            }

            @Override
            public void onAdLoaded() {
            }

            @Override
            public void onAdClicked() {
            }
        });
        //this.mRewardedAd = new RewardedAd(this, this.getString(R.string.ad_test_id_rewarded));
        this.mRewardedAd = AdUtil.initRewardedAd(this, rewardedAdLoadCallback);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean result = AdUtil.showAdsWithSpecificTypes(AdActivity.this, new ArrayList<AdUtil.AdType>() {{
                    add(AdUtil.AdType.InterstitialAd);
                    add(AdUtil.AdType.RewardedAd);
                }}
                , this.mInterstitialAd, this.mRewardedAd, new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mRewardedAd = rewardedAd;
                        Log.d(TAG, "an Rewardedad is loaded.");
                        AdActivity.this.mCountDownTimer.start();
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

            /*
                    @Override
                    public void onRewardedAdOpened() {
                        // Ad opened.
                        AdActivity.this.mCountDownTimer.start();
                    }

                    @Override
                    public void onRewardedAdClosed() {
                        // Ad closed.
                    }

                    @Override
                    public void onUserEarnedReward(@NonNull RewardItem reward) {
                        // User earned reward.
                    }

                    @Override
                    public void onRewardedAdFailedToShow(int errorCode) {
                        // Ad failed to display.
                    }

             */
                });
    }
}
