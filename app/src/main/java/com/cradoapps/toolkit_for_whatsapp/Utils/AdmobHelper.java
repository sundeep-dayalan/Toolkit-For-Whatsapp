package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.util.Log;

import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.cradoapps.whatsapp_toolkit.R;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;

public class AdmobHelper {

    private static InterstitialAd mInterstitialAd;
    private static Context context;



    public static void showBannerAd(AdView adView){

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);


//        Size in dp (WxH)	Description	Availability	AdSize constant
//        320x50	Banner	Phones and Tablets	                          BANNER
//        320x100	Large Banner	Phones and Tablets	            LARGE_BANNER
//        300x250	IAB Medium Rectangle	Phones and Tablets  	MEDIUM_RECTANGLE
//        468x60	IAB Full-Size Banner	Tablets	                FULL_BANNER
//        728x90	IAB Leaderboard	Tablets	LEADERBOARD
//        Provided width x Adaptive height	Adaptive banner	Phones and Tablets	N/A
//        Screen width x 32|50|90	Smart banner	Phones and Tablets	SMART_BANNER
    }

    public  void loadAndInitializeInterstitialAds(Context context){
        mInterstitialAd = new InterstitialAd(context);
        mInterstitialAd.setAdUnitId(context.getString(R.string.interstitialAdsAppId));
        mInterstitialAd.loadAd(new AdRequest.Builder().build());
        // setListener();
    }

//    private void setListener() {
//        mInterstitialAd.setAdListener(new AdListener() {
//            @Override
//            public void onAdLoaded() {
//                // Code to be executed when an ad finishes loading.
//            }
//
//
//            @Override
//            public void onAdOpened() {
//                // Code to be executed when the ad is displayed.
//            }
//
//            @Override
//            public void onAdClicked() {
//                // Code to be executed when the user clicks on an ad.
//            }
//
//            @Override
//            public void onAdLeftApplication() {
//                // Code to be executed when the user has left the app.
//            }
//
//            @Override
//            public void onAdClosed() {
//                new HomeActivity().openActivityAfterAdClosed(context);
//            }
//        });
//    }

    public  boolean isInterstitialAdLoaded( ){
        if(mInterstitialAd!=null){
            if (mInterstitialAd.isLoaded()) {
                return true;
            } else {
                return false;
            }
        }
        else{
            return false;

        }

    }

    public  void displayInterstitialAd( Context context){

        this.context=context;
        if(mInterstitialAd!=null){
            if (mInterstitialAd.isLoaded()) {
                mInterstitialAd.show();
            }
        }


    }
}
