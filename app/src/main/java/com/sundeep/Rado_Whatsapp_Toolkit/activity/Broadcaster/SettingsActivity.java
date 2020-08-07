package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import androidx.appcompat.app.AppCompatActivity;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Intent i=getIntent();

        int notificationId=i.getIntExtra("notification_id",-1);
        NotificationManager manager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        manager.cancel(notificationId);
        String a=i.getStringExtra("filePaths");
        System.out.println("inside settings acti:"+a);
    }
}
