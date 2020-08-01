package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DriveBackup;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;

import java.util.Collections;

public class DriveUploadService extends Service implements DriveServiceHelper.DriveData {
    public static final String CHANNEL_ID = "ForegroundServiceChannel";
    Notification notification;
    String ACTION_STOP_SERVICE= "STOP";

    @Override
    public void onCreate() {
        super.onCreate();
        System.out.println("Called DriveUploadService");
    }
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannel();
        if (ACTION_STOP_SERVICE.equals(intent.getAction())) {
            Log.d("Statics.LOG_TAG","called to cancel service");
            stopSelf();
        }

        String input = intent.getStringExtra("inputExtra");
        String broadcastId=intent.getStringExtra("broadcastId");

        Log.d("BROADCASTER ID: ",broadcastId+"");


        GoogleAccountCredential credential= GoogleAccountCredential.usingOAuth2(App.getAppContext(), Collections.singleton(DriveScopes.DRIVE_FILE));

        GoogleSignInAccount account= account = GoogleSignIn.getLastSignedInAccount(App.getAppContext());
        credential.setSelectedAccount(account.getAccount());

        Drive googleDriveService=new Drive.Builder(
                AndroidHttp.newCompatibleTransport(),
                new GsonFactory(),
                credential)
                .setApplicationName("My Drive Tutorial")
                .build();

        DriveServiceHelper driveServiceHelper=new DriveServiceHelper(googleDriveService,App.getAppContext());
        driveServiceHelper.setDriveDataInterface(this);
        driveServiceHelper.backupFiles(broadcastId);

        return START_NOT_STICKY;
    }




    @Override
    public void onDestroy() {
        super.onDestroy();
    }
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            //serviceChannel.setSound(null, null);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }


    @Override
    public void sendUploadedDetails(int uploadedFiles, int totalFiles) {

        System.out.println(uploadedFiles+" "+totalFiles);
        if(uploadedFiles!=totalFiles){
            startForegroundNotification("Uploading "+(uploadedFiles+1)+"/"+totalFiles);
        }else{
            startForegroundNotification("Upload completed");
        }

    }


    void startForegroundNotification(String content){

        Intent notificationIntent = new Intent(this, Broadcaster_ViewFiles.class);
//        notificationIntent.putExtra("broadcastId",broadcastId);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,
                0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        Intent stopSelf = new Intent(this, DriveUploadService.class);
        stopSelf.setAction(ACTION_STOP_SERVICE);

        PendingIntent pStopSelf = PendingIntent.getService(this, 0, stopSelf,PendingIntent.FLAG_CANCEL_CURRENT);

        notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Foreground Service")
                .setContentText(content)
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentIntent(pendingIntent)
                .setSound(null)
                .addAction(R.drawable.ic_done_white, "Stop", pStopSelf)
                .build();
        startForeground(1,notification);


    }

}