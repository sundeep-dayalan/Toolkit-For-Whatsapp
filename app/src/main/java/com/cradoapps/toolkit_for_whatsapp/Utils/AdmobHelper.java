package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;

public class AdmobHelper {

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
}
