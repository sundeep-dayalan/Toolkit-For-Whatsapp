package com.sundeep.Rado_Whatsapp_Toolkit.BroadcastReceivers;

import android.app.AlarmManager;
import android.app.IntentService;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.RemainderWorker;

import java.util.Calendar;
import java.util.Timer;
import java.util.TimerTask;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import static android.content.ContentValues.TAG;

public class MyService extends IntentService {


//    Context mContext;

    public MyService() {
        super("MyService");
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {

        System.out.println("Inside MyService.java");

//        Intent alarmIntent = new Intent(this, MyBroadCastReceiver.class);
//        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, alarmIntent, 0);
//        alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, 0, 10000, pendingIntent);

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        System.out.println("Inside OnStartCommand");
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

//        AlarmManager alarmManager = (AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE);
        Intent alarmIntent = new Intent(this, MyBroadCastReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, alarmIntent, 0);

        long startTime=intent.getLongExtra("delaySeconds",System.currentTimeMillis());

        if (Build.VERSION.SDK_INT < 23) {
            if (Build.VERSION.SDK_INT >= 19) {
                if(System.currentTimeMillis()<startTime)
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, startTime, pendingIntent);
            } else {
                if(System.currentTimeMillis()<startTime)
                    alarmManager.set(AlarmManager.RTC_WAKEUP, startTime, pendingIntent);
            }
        } else {
            if(System.currentTimeMillis()<startTime)
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, startTime, pendingIntent);
        }



        Timer t = new Timer();

        t.schedule(new TimerTask() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override

            public void run() {



                RemainderWorker.writeBroadcasterTimestamp();
            }
        }, 0, 5000);

        return START_STICKY;

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        RemainderWorker.sendNotification(this,"id","Destroy","");
    }

//    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onTaskRemoved(Intent RootIntent) {
        Log.d(TAG, "onTaskRemoved: removed");
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis() + 10000);
        ((AlarmManager) getSystemService(Context.ALARM_SERVICE)).setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), PendingIntent.getService(getApplicationContext(), 0, new Intent(getApplicationContext(), MyBroadCastReceiver.class), 0));
//        super.onTaskRemoved(rootIntent);
        super.onTaskRemoved(RootIntent);
//        super.onTaskRemoved();
//        RemainderWorker.sendNotification(this,"id","Destroy","");
//        RemainderWorker.writeBroadcasterTimestamp("onTaskRemoved");
    }

//    @Override
//    public void onPaused(Intent RootIntent) {
//        RemainderWorker.sendNotification(this,"id","TaskRemoved","");
//        System.out.println("OnTaskRemoved");
//        super.onTaskRemoved(RootIntent);
////        super.onTaskRemoved();
////        RemainderWorker.sendNotification(this,"id","Destroy","");
////        RemainderWorker.writeBroadcasterTimestamp("onTaskRemoved");
//    }
}