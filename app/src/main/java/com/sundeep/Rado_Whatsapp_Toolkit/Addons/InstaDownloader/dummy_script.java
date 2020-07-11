package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader;

import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.core.app.JobIntentService;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class dummy_script extends JobIntentService {


    @Override
    protected void onHandleWork(@NonNull Intent intent) {

        System.out.println("AlarmJobIntentService:onHandleWork");

        //startForeground(200, getNotification("Broadcaster helper"));

                final Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                displayNotification("delay notification");
            }
        }, 10000);
    }

    private static final int JOB_ID = 1;
    public static void enqueueWork(Context context, Intent intent) {
        enqueueWork(context, dummy_script.class, JOB_ID, intent);
    }



    public    void displayNotification(String content) {
        String NOTIFICATION_CHANNEL_ID = "10001";
        String default_notification_channel_id = "default";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, default_notification_channel_id);
        builder.setContentTitle("Scheduled Notification");
        builder.setContentText(content);
        builder.setSmallIcon(R.drawable.logo);
        builder.setAutoCancel(true);
        builder.setChannelId(NOTIFICATION_CHANNEL_ID);
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());
        notificationManager.notify(200, builder.build());
    }

    private Notification getNotification(String content) {
        String NOTIFICATION_CHANNEL_ID = "10001";
        String default_notification_channel_id = "default";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, default_notification_channel_id);
        builder.setContentTitle("Scheduled Notification");
        builder.setContentText(content);
        builder.setSmallIcon(R.drawable.logo);
        builder.setAutoCancel(true);
        builder.setChannelId(NOTIFICATION_CHANNEL_ID);

        return  builder.build();
    }
}
