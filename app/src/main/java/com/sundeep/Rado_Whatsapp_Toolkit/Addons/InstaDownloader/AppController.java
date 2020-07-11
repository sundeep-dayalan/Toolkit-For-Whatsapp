package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader;
import android.app.Application;
import android.content.Context;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.prefs.PreferencesManager;

public class AppController extends Application {

    private static Context mContext;

    public void onCreate() {
        super.onCreate();
        PreferencesManager.init(this);
        mContext = getApplicationContext();
    }

    public static Context getAppContext() {
        return mContext;
    }


}
