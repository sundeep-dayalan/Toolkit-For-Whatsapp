package com.sundeep.Rado_Whatsapp_Toolkit.Addons;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.dummy_script;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import static androidx.core.app.ActivityCompat.startActivityForResult;


public class dummy_NotificationPublisher extends BroadcastReceiver {

    public static String NOTIFICATION_ID = "notification-id" ;
    public static String NOTIFICATION = "notification" ;
    public static final String NOTIFICATION_CHANNEL_ID = "10001" ;
    private static final int IGNORE_BATTERY_OPTIMIZATION_REQUEST = 1002;
    Context context;
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void onReceive (Context context , Intent intent) {
        context=context;
//        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context. NOTIFICATION_SERVICE ) ;
//        Notification notification = intent.getParcelableExtra( NOTIFICATION ) ;
//        if (android.os.Build.VERSION. SDK_INT >= android.os.Build.VERSION_CODES. O ) {
//            int importance = NotificationManager. IMPORTANCE_HIGH ;
//            NotificationChannel notificationChannel = new NotificationChannel( NOTIFICATION_CHANNEL_ID , "NOTIFICATION_CHANNEL_NAME" , importance) ;
//            assert notificationManager != null;
//            notificationManager.createNotificationChannel(notificationChannel) ;
//        }
//        int id = intent.getIntExtra( NOTIFICATION_ID , 0 ) ;
//        assert notificationManager != null;
//        notificationManager.notify(id , notification) ;

//        intent = new Intent(context, dummy_service_notification.class);
//        context.startService(intent);
//
//        ContextCompat.startForegroundService(context,intent);

        //displayNotification("Alert");

        //((dummy_service_notification)context).displayNotification("Alert Success");

//
//        PowerManager pm = (PowerManager)context.getSystemService(Context.POWER_SERVICE);
//        boolean isIgnoringBatteryOptimizations = pm.isIgnoringBatteryOptimizations(context.getPackageName());
//        if(!isIgnoringBatteryOptimizations){
//            intent = new Intent(context, dummy_service_notification.class);
//            intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
//            intent.setData(Uri.parse("package:" + context.getPackageName()));
//            startActivityForResult(intent, IGNORE_BATTERY_OPTIMIZATION_REQUEST);
        //Toast.makeText(context, "Alarm worked.", Toast.LENGTH_LONG).show();
//        int icon = R.drawable.logo;
//        CharSequence tickerText = "Hello you have to take medicine I am Nitin Sharma";
//        long when = System.currentTimeMillis();
//
//        //Notification notification = new Notification(icon, tickerText,when );
//
//        CharSequence contentTitle = "My notification";
//        CharSequence contentText = "Hello World!";
//
//
//        //notification.setLatestEventInfo(context, contentTitle, contentText, contentIntent);
//        final int NOTIF_ID = 1234;
//        NotificationManager notofManager = (NotificationManager)context. getSystemService(Context.NOTIFICATION_SERVICE);
//        // Notification note = new Notification(R.drawable.face,"NEW ACTIVITY", System.currentTimeMillis());
//        Intent notificationIntent = new Intent(context, dummy_service_notification.class);
//        PendingIntent contentIntent = PendingIntent.getActivity(context,0, notificationIntent, 0);
//        Notification notification = new Notification(icon, tickerText,when );
//        //Notification notification1 = new Notification(R.drawable.icon, "Wake up alarm", System.currentTimeMillis());
//        //notification.setLatestEventInfo(context, contentTitle, contentText, contentIntent);
//        notification.flags = Notification.FLAG_INSISTENT;
//        notification.defaults |= Notification.DEFAULT_SOUND;
//        //notification.setLatestEventInfo(context, "My Activity", "This will runs on button click", contentIntent);
//        notofManager.notify(NOTIF_ID,notification);

        //PendingIntent contentIntent = PendingIntent.getActivity(context, 0, new Intent(context, MainActivity.class), 0);
        //notification.setLatestEventInfo(context, "Context Title", "Context text", contentIntent);
        //notification.flags = Notification.FLAG_INSISTENT;








//        String NOTIFICATION_CHANNEL_ID = "10001";
//        String default_notification_channel_id = "default";
//
//        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, default_notification_channel_id);
//        builder.setContentTitle("Scheduled Notification");
//        builder.setContentText("Receiver Class");
//        builder.setSmallIcon(R.drawable.logo);
//        builder.setAutoCancel(true);
//        builder.setChannelId(NOTIFICATION_CHANNEL_ID);
//        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
//        notificationManager.notify(200, builder.build());


        System.out.println("Broadcaster Receiver");

        Intent mIntent = new Intent(context, dummy_script.class);
        dummy_script.enqueueWork(context, mIntent);










    }

    private void displayNotification(String content) {

         NotificationManager notificationManager;
         PendingIntent pendingIntent=null;
          int NOTIFICATION_ID = 1;
        Notification notification;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context);
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        notification = new NotificationCompat.Builder(context)
                .setContentIntent(pendingIntent)
                .setSmallIcon(R.drawable.ic_launcher)
                .setTicker("ticker value")
                .setAutoCancel(true)
                .setPriority(8)
                .setSound(soundUri)
                .setContentTitle("Notif title")
                .setContentText("Text").build();
        notification.flags |= Notification.FLAG_AUTO_CANCEL | Notification.FLAG_SHOW_LIGHTS;
        notification.defaults |= Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE;
        notification.ledARGB = 0xFFFFA500;
        notification.ledOnMS = 800;
        notification.ledOffMS = 1000;
        notificationManager = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(NOTIFICATION_ID, notification);
    }


    public dummy_NotificationPublisher() {
    }


}
