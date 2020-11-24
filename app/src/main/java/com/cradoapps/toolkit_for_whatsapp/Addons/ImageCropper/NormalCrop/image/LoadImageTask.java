package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

/**
 * Created by Yaroslav Polyakov on 22.03.2017.
 * https://github.com/polyak01
 */
class LoadImageTask extends AsyncTask<Void, Void, Throwable> {

    private Context context;
    private Uri uri;
    private int desiredWidth;
    private int desiredHeight;

    private Bitmap result;

    public LoadImageTask(Context context, Uri uri, int desiredWidth, int desiredHeight) {
        this.context = context;
        this.uri = uri;
        this.desiredWidth = desiredWidth;
        this.desiredHeight = desiredHeight;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
    }

    @Override
    protected Throwable doInBackground(Void... params) {
        try {
            result = CropIwaBitmapManager.get().loadToMemory(
                    context, uri, desiredWidth,
                    desiredHeight);

            if (result == null) {
                return new NullPointerException("Failed to load bitmap");
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            return e;
        }
        return null;
    }

    @Override
    protected void onPostExecute(Throwable e) {
        CropIwaBitmapManager.get().notifyListener(uri, result, e);
    }
}