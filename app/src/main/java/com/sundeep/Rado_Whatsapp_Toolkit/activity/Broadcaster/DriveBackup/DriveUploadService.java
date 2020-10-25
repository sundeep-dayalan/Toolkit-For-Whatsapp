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
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_Backup_BTM_FRGMNT;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_JSON;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.DraggableGridExampleFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;

import org.json.JSONException;

import java.util.Collections;


public class DriveUploadService extends Service implements DriveServiceHelper.DriveData {
    public static final String LOW_IMP_CHANNEL_ID = "BackupFilesNotification0";
    public static final String HIGH_IMP_CHANNEL_ID = "BackupFilesNotification1";
    //NotificationCompat.Builder notification;
    String ACTION_STOP_SERVICE = "STOP";
    boolean isNotificationCreated = false;


    Notification notification;

    NotificationManager lowImpManager;
    NotificationManager highImpManager;

    @Override
    public void onCreate() {
        super.onCreate();
        System.out.println("Called DriveUploadService");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannel();
        if (ACTION_STOP_SERVICE.equals(intent.getAction())) {
            Log.d("Statics.LOG_TAG", "called to cancel service");
            System.out.println("NOTIFICATION SERVICE STOPPED$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$  : ");
            Constants.isUploadCancelled = true;
            Constants.isCurrentlyUploading = false;

            try {
                Broadcaster_JSON.updateBackupStatus(Constants.CURRENTLY_UPLOADING_BROADCASTERID, Constants.BROADCASTER_INCOMPLETE_STATUS);

                if (Broadcaster_ViewFiles.BROADCASTER_ID.equals(Constants.CURRENTLY_UPLOADING_BROADCASTERID)) {
                    Broadcaster_Backup_BTM_FRGMNT.incompleteState();
                    DraggableGridExampleFragment.updateDriveStatusAsIncomplete();
                }

            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }

            stopSelf();
        }

        String broadcastId = Constants.CURRENTLY_UPLOADING_BROADCASTERID;

        Log.d("BROADCASTER ID: ", broadcastId + "");


        try {
            GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(App.getAppContext(), Collections.singleton(DriveScopes.DRIVE_FILE));

            GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(App.getAppContext());
            credential.setSelectedAccount(account.getAccount());

            Drive googleDriveService = new Drive.Builder(
                    AndroidHttp.newCompatibleTransport(),
                    new GsonFactory(),
                    credential)
                    .setApplicationName("Crado")
                    .build();

            DriveServiceHelper driveServiceHelper = new DriveServiceHelper(googleDriveService, App.getAppContext());
            driveServiceHelper.setDriveDataInterface(this);
            driveServiceHelper.backupFiles(broadcastId);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }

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
            NotificationChannel lowImpServiceChannel = new NotificationChannel(
                    LOW_IMP_CHANNEL_ID,
                    "Toolkit - BackupFilesNotification",
                    NotificationManager.IMPORTANCE_NONE
            );

            NotificationChannel HighImpServiceChannel = new NotificationChannel(
                    HIGH_IMP_CHANNEL_ID,
                    "Toolkit - BackupFilesNotification",
                    NotificationManager.IMPORTANCE_HIGH
            );
            //serviceChannel.setSound(null, null);
            lowImpManager = getSystemService(NotificationManager.class);
            lowImpManager.createNotificationChannel(lowImpServiceChannel);

            highImpManager = getSystemService(NotificationManager.class);
            highImpManager.createNotificationChannel(HighImpServiceChannel);
        }
    }


    @Override
    public void sendUploadedDetails(int uploadedFiles, int totalFiles) {

        System.out.println(uploadedFiles + " " + totalFiles);


        if (uploadedFiles != totalFiles) {


            //startForegroundNotification("Uploaded "+(uploadedFiles+1)+"/"+totalFiles,totalFiles,(uploadedFiles+1));

            startForegroundNotification((uploadedFiles + 1) + " of " + totalFiles + " files " + "uploaded", totalFiles, (uploadedFiles + 1));

            applyStatusBar("hello", 1);
        } else {

            completedForegroundNotification("Upload completed. Files are safe!");

            applyStatusBar("hello", 1);


        }

    }


    void startForegroundNotification(String content, int total, int progress) {

        try {
            Intent notificationIntent = new Intent(this, Broadcaster_ViewFiles.class);
            notificationIntent.putExtra("broadcaster_id", Constants.CURRENTLY_UPLOADING_BROADCASTERID);
            PendingIntent pendingIntent = PendingIntent.getActivity(this,
                    0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            Intent stopSelf = new Intent(this, DriveUploadService.class);
            stopSelf.setAction(ACTION_STOP_SERVICE);

            PendingIntent pStopSelf = PendingIntent.getService(this, 0,
                    stopSelf, PendingIntent.FLAG_CANCEL_CURRENT);

            notification = new NotificationCompat.Builder(this, LOW_IMP_CHANNEL_ID)
                    .setContentTitle("Broadcaster Backup")
                    .setContentText(content)
                    .setSmallIcon(R.drawable.logo)
                    .setContentIntent(pendingIntent)
                    .setProgress(total, progress, false)
                    .setAutoCancel(false)
                    .addAction(R.drawable.ic_done_white, "Cancel Upload", pStopSelf)
                    .build();


            startForeground(1, notification);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }


    }

    void completedForegroundNotification(String content) {

        try {
            Intent notificationIntent = new Intent(this, Broadcaster_ViewFiles.class);
            notificationIntent.putExtra("broadcaster_id", Constants.CURRENTLY_UPLOADING_BROADCASTERID);
            PendingIntent pendingIntent = PendingIntent.getActivity(this,
                    0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            Intent stopSelf = new Intent(this, DriveUploadService.class);
            stopSelf.setAction(ACTION_STOP_SERVICE);

            PendingIntent pStopSelf = PendingIntent.getService(this, 0, stopSelf, PendingIntent.FLAG_CANCEL_CURRENT);

            notification = new NotificationCompat.Builder(this, HIGH_IMP_CHANNEL_ID)
                    .setContentTitle("Broadcaster Backup")
                    .setContentText(content)
                    .setSmallIcon(R.drawable.logo)
                    .setContentIntent(pendingIntent)
                    .setSound(null)
                    .build();

            startForeground(1, notification);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }


    }


    private void applyStatusBar(String iconTitle, int notificationId) {
        try {
            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(iconTitle);
            Intent resultIntent = new Intent(this, HomeActivity.class);
            PendingIntent resultPendingIntent = PendingIntent.getActivity(this, 0, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setContentIntent(resultPendingIntent);
            Notification notification = mBuilder.build();
            notification.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;

            NotificationManager mNotifyMgr = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            mNotifyMgr.notify(notificationId, notification);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }
    }
}