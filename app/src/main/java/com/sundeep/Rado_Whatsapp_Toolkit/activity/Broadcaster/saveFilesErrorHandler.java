package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

public class saveFilesErrorHandler implements Thread.UncaughtExceptionHandler   {

    Context broadcasterViewer_Context;
    public saveFilesErrorHandler(Context applicationContext) {
        this.broadcasterViewer_Context=applicationContext;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        Log.e("$ERROR$", "Error saving files '"+ "' from thread " + thread.getName());

        ((Broadcast_Viewer)broadcasterViewer_Context).errorWhileSavingFiles();


    }

    public void makeToast(String msg) {
        Handler handler = new Handler();
        handler.post(new Runnable() {
            public void run() {
                Toast toast = Toast.makeText(broadcasterViewer_Context, msg, Toast.LENGTH_LONG);
                toast.show();
            }
        });
    }
}
