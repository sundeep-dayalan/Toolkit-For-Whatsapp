package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.os.Bundle;

import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.google.firebase.analytics.FirebaseAnalytics;

public class FirebaseAnalyticsHelper {
    private FirebaseAnalytics mFirebaseAnalytics;
    private Context context;
    private String logName="functionality_usage";

    public FirebaseAnalyticsHelper(Context context){
        this.context=context;
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(context);
    }

    public void logEvent(int Id, String name, String type){
        try {
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.ITEM_ID, String.valueOf(Id));
            bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, name);
            bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, type); // this name logs in firebase
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);
        } catch (Exception exception) {
            CrashReport.convertAndWriteExceptionToCrashReport(exception,context);
            exception.printStackTrace();
        }
    }

}
