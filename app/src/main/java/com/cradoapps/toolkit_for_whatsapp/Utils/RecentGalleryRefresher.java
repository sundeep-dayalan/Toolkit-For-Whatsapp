package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;

import java.io.File;

public class RecentGalleryRefresher {



    public void addToRecents(Context context, File file) {
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));

        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        Uri contentUri = Uri.fromFile(file);
        mediaScanIntent.setData(contentUri);
        context.sendBroadcast(mediaScanIntent);
    }

}
