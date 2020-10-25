package com.sundeep.Rado_Whatsapp_Toolkit.BroadcastReceivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.RemainderWorker;

public class MyBroadCastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        System.out.println("Inside OnReceive.java");
        System.out.println(intent);
        System.out.println(intent.getAction());

        if (intent.getAction()!=null && intent.getAction().equals("android.intent.action.BOOT_COMPLETED")) {

            Intent serviceIntent = new Intent(context, MyService.class);
            context.startService(serviceIntent);
        } else {
            RemainderWorker.sendNotification(context,"id","name","");
        }

    }
}