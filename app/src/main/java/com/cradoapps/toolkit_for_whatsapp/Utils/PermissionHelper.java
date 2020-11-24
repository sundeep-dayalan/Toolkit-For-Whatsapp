package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.content.ContextCompat;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;

public class PermissionHelper {

    Context context;

    public PermissionHelper(Context context) {
        this.context = context;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
    }

    public boolean hasStorageReadWritePermission() {
        boolean result = true;

        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            result = false;

        }

        return result;
    }

}
