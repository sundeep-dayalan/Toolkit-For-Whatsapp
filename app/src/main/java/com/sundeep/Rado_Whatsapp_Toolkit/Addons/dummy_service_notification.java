package com.sundeep.Rado_Whatsapp_Toolkit.Addons;

import android.app.Notification;
import android.app.Service;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.IBinder;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.List;

public class dummy_service_notification extends Service {

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        YourTask();

        return Service.START_STICKY;
    }

    private void YourTask(){

        Context ctx=this;
        // call api in background

        // send push notification
       System.out.println("Showing Notification");
//        try {
//            getNotification("Background Notification");
//        }catch (Exception e)
//        {
//            e.printStackTrace();
//        }
//
//
//        try {
          //  Context ctx=this; // or you can replace **'this'** with your **ActivityName.this**
            try {
                Intent i = ctx.getPackageManager().getLaunchIntentForPackage("com.sundeep.Rado_Whatsapp_Toolkit");
                ctx.startActivity(i);
            } catch (Exception e) {
             e.printStackTrace();
            }
//
//        }catch (Exception e)
//        {
//            e.printStackTrace();
//        }


        final ClipboardManager clipboard = (ClipboardManager) this.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.addPrimaryClipChangedListener( new ClipboardManager.OnPrimaryClipChangedListener() {
            public void onPrimaryClipChanged() {
                String a = clipboard.getText().toString();
                System.out.println("Opening InstaDownloader");
                Toast.makeText(getBaseContext(),"Opening InstaDownloader",Toast.LENGTH_LONG).show();
//                Context ctx=getBaseContext();
//                Intent i = ctx.getPackageManager().getLaunchIntentForPackage("com.instagram.android");
//                ctx.startActivity(i);
//
//                Uri uri = Uri.parse("http://instagram.com/_u/xxx");
//                Intent insta = new Intent(Intent.ACTION_VIEW, uri);
//                insta.setPackage("com.instagram.android");
//
//                if (isIntentAvailable(ctx, insta)){
//                    insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(insta);
//                    insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                } else{
//                    insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://instagram.com/xxx")));
//                }

//                try {
//                    Intent i = ctx.getPackageManager().getLaunchIntentForPackage("com.sundeep.Rado_Whatsapp_Toolkit");
//                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    ctx.startActivity(i);
//
//                    Intent i2 = new Intent(ctx, Insta_Downloader.class);
//                    i2.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    ctx.startActivity(i2);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }

            }
        });



       // System.out.println("Showing Notification");

        //etc...
    }

    private boolean isIntentAvailable(Context ctx, Intent intent) {
        final PackageManager packageManager = ctx.getPackageManager();
        List<ResolveInfo> list = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return list.size() > 0;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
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
        return builder.build();
    }
}
