package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;


/**
 * @author yarolegovich https://github.com/yarolegovich
 * 25.02.2017.
 */

public class App extends Application {

    private static App instance;
    private static Context mContext;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("APP_INSTANCE", "onCreate: ");
        instance = this;

        //for Instadownloader
        SharedPrefs.init(this);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(mContext));
        mContext = getApplicationContext();

    }

    public static App getInstance() {
        return instance;
    }

    public static Context getAppContext() {
        return mContext;
    }
}
