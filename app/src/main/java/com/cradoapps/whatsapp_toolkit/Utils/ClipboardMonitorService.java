package com.cradoapps.whatsapp_toolkit.Utils;

import android.app.IntentService;
import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Environment;
import android.os.IBinder;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Date;

/**
 * Monitors the {@link ClipboardManager} for changes and logs the text to a file.
 */
public class ClipboardMonitorService extends IntentService {


 
    public ClipboardMonitorService( ) {
        super("clipboard");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        clipBoardListener();

        return Service.START_STICKY;
    }

    private void clipBoardListener() {

        final ClipboardManager clipboard = (ClipboardManager) this.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.addPrimaryClipChangedListener( new ClipboardManager.OnPrimaryClipChangedListener() {
            public void onPrimaryClipChanged() {
                String a = clipboard.getText().toString();
                System.out.println("Opening InstaDownloader\n"+a);
                Toast.makeText(getBaseContext(),"Opening InstaDownloader\n"+a,Toast.LENGTH_LONG).show();


            }
        });

    }



    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {

        clipBoardListener();
    }


}
