package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.sundeep.Rado_Whatsapp_Toolkit.BroadcastReceivers.MyBroadCastReceiver;
import com.sundeep.Rado_Whatsapp_Toolkit.BroadcastReceivers.MyService;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Random;

import static android.content.Context.NOTIFICATION_SERVICE;
import static android.graphics.Color.RED;
import static android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION;
import static android.media.AudioAttributes.USAGE_NOTIFICATION_RINGTONE;
import static android.media.RingtoneManager.TYPE_NOTIFICATION;
import static android.os.Build.VERSION.SDK_INT;
import static android.os.Build.VERSION_CODES.O;
import static androidx.core.app.NotificationCompat.DEFAULT_ALL;
import static androidx.core.app.NotificationCompat.PRIORITY_MAX;
import static androidx.core.app.NotificationManagerCompat.IMPORTANCE_HIGH;
import static androidx.work.ListenableWorker.Result.success;

public class RemainderWorker extends Worker {

    String NOTIFICATION_ID = "appName_notification_id";
    String NOTIFICATION_WORK = "appName_notification_work";
    String NOTIFICATION_NAME = "appName";
    String NOTIFICATION_CHANNEL = "appName_channel_01";

    Context mContext;

    public RemainderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {

        super(context, workerParams);
        mContext=context;
    }


    @RequiresApi(api = O)
    @NonNull
    @Override
    public Result doWork() {
        int id = ((Long)(getInputData().getLong(NOTIFICATION_ID, 0))).intValue();
        String workId=getId().toString();

        System.out.println("doWork"+workId);

        try {
            writeBroadcasterTimestamp();
        } catch (Exception e) {
            e.printStackTrace();
        }



        sendNotification(mContext,"","CRADO_TEST","");

        try {
            PowerManager pm = (PowerManager) mContext.getSystemService(Context.POWER_SERVICE);

            boolean isScreenOn = Build.VERSION.SDK_INT >= 20 ? pm.isInteractive() : pm.isScreenOn(); // check if screen is on
            if (!isScreenOn) {
                PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, "myApp:notificationLock");
                wl.acquire(3000); //set your time in milliseconds
            }
        } catch (Exception e) {
            System.out.println("Error in PowerManager");
            e.printStackTrace();
        }




     /*  try {
        JSONObject broadcastObj= Broadcaster_JSON.getBroadcastObjUsingReminderWorkId(workId);
        System.out.println("JSON::"+broadcastObj.toString());
        String broadcastId=broadcastObj.getString("id");
        String broadcastName=broadcastObj.getString("name");
        JSONArray localFilePaths=broadcastObj.getJSONArray("localFilePaths");
        String localFilePathsString=localFilePaths.toString();
        JSONObject reminderDetailsObj=broadcastObj.getJSONObject("reminderDetails");
            String reminderMode=reminderDetailsObj.getString("reminderMode");

            if(reminderMode.equalsIgnoreCase("Once")){
                sendNotification(broadcastId,broadcastName,localFilePathsString);
            }else if(reminderMode.equalsIgnoreCase("Repeat")){
                int dayOfWeek=Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
                JSONArray reminderDays=reminderDetailsObj.getJSONArray("reminderDays");

                boolean notify=checkIfTodayNotify(dayOfWeek,reminderDays);
                //if(notify){
                    System.out.println("inside if notify: "+reminderDays);
                    sendNotification(broadcastId,broadcastName,localFilePathsString);
                //}
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
*/



       // System.out.println("ID:"+getId());

        return success();

    }

    @RequiresApi(api = O)
    public static void writeBroadcasterTimestamp(){
        String filename= Environment.getExternalStorageDirectory() + "/Rado/timestamp.txt";

        try {
            File myObj = new File(filename);
            if (!myObj.exists()) {
                myObj.createNewFile();
            }
            FileWriter myWriter = new FileWriter(filename,true);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            LocalDateTime now = LocalDateTime.now();
            myWriter.write(dtf.format(now)+"\n");
            myWriter.close();
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }


    @RequiresApi(api = O)
    public static void writeBroadcasterTimestamp(String message){
        String filename= Environment.getExternalStorageDirectory() + "/Rado/timestamp.txt";

        try {
            File myObj = new File(filename);
            if (!myObj.exists()) {
                myObj.createNewFile();
            }
            FileWriter myWriter = new FileWriter(filename,true);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            LocalDateTime now = LocalDateTime.now();
            myWriter.write(message);
            myWriter.close();
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }


    public static void sendNotification(Context mContext,String broadcastId,String broadcastName,String localFilePaths){
        String NOTIFICATION_NAME = "appName";
        String NOTIFICATION_CHANNEL = "appName_channel_01";

//        System.out.println("aaaa"+broadcastId);
        Random rand = new Random();
        int notificationId = rand.nextInt(1000000) + 1;

        Intent intent = new Intent(mContext, Broadcaster_ViewFiles.class);
        //intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("broadcaster_id", broadcastId);
        intent.putExtra("notification_id", notificationId);
//        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(mContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);


        NotificationManager notificationManager =(NotificationManager) mContext.getSystemService(NOTIFICATION_SERVICE);
//        NotificationManager.flags |= Notification.FLAG_AUTO_CANCEL;

//        Bitmap bitmap = getApplicationContext().vectorToBitmap(R.drawable.ic_schedule_black_24dp)
//        val titleNotification = applicationContext.getString(R.string.notification_title)
//        val subtitleNotification = applicationContext.getString(R.string.notification_subtitle)
//        Intent openBroadcastIntent = new Intent(getApplicationContext(), Broadcaster_ViewFiles.class);

        Intent openBroadcastIntent = new Intent(mContext, Broadcaster_ViewFiles.class);
//        openBroadcastIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        openBroadcastIntent.putExtra("broadcaster_id", broadcastId);
        openBroadcastIntent.putExtra("notification_id", notificationId);
        openBroadcastIntent.setAction(Long.toString(System.currentTimeMillis()));
        //openBroadcastIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        intent.flags = FLAG_ACTIVITY_NEW_TASK || FLAG_ACTIVITY_CLEAR_TASK;
       // openBroadcastIntent.putExtra(NOTIFICATION_ID, id);


        PendingIntent pOpenBroadcast = PendingIntent.getActivity(mContext, 0,
                openBroadcastIntent,PendingIntent.FLAG_UPDATE_CURRENT);

        Intent shareBroadcastIntent = new Intent(mContext, SettingsActivity.class);
//        shareBroadcastIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        shareBroadcastIntent.putExtra("filePaths", localFilePaths);
        shareBroadcastIntent.putExtra("notification_id", notificationId);
        shareBroadcastIntent.setAction(Long.toString(System.currentTimeMillis()));

        PendingIntent pShareBroadcast = PendingIntent.getActivity(mContext, 0,
                shareBroadcastIntent,PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Action openAction = new NotificationCompat.Action.Builder(R.drawable.ic_done_white, "Open", pOpenBroadcast).build();
        NotificationCompat.Builder notification = new NotificationCompat.Builder(mContext, NOTIFICATION_CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentTitle("Broadcast !").setContentText("You have broadcast pending to be sent:"+broadcastName)
                .setPriority(PRIORITY_MAX)
                .addAction(openAction)
//                .setCategory(NotificationCompat.CATEGORY_CALL)  //newly added
                .setAutoCancel(true)
                .addAction(R.drawable.ic_done_white, "Share", pShareBroadcast)
                .setDefaults(DEFAULT_ALL).setContentIntent(pendingIntent).setAutoCancel(true);


//        notification.priority = PRIORITY_MAX

        if (SDK_INT >= O) {
            notification.setChannelId(NOTIFICATION_CHANNEL);

            Uri ringtoneManager = RingtoneManager.getDefaultUri(TYPE_NOTIFICATION);
            AudioAttributes audioAttributes =new AudioAttributes.Builder().setUsage(USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(CONTENT_TYPE_SONIFICATION).build();

            @SuppressLint("WrongConstant") NotificationChannel channel =new NotificationChannel(NOTIFICATION_CHANNEL, NOTIFICATION_NAME, IMPORTANCE_HIGH);

            channel.enableLights(true);
            channel.setLightColor(RED);
            channel.enableVibration(true);
//            channel.vibrationPattern = longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400);
            channel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
            channel.setSound(ringtoneManager, audioAttributes);
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify(notificationId, notification.build());
    }

    boolean checkIfTodayNotify(int day,JSONArray remindDays ){

        String dayString=new String();
        switch(day){
            case 1:dayString="Mon";
            break;
            case 2:dayString="Tue";
                break;
            case 3:dayString="Wed";
                break;
            case 4:dayString="Thu";
                break;
            case 5:dayString="Fri";
                break;
            case 6:dayString="Sat";
                break;
            case 7:dayString="Sun";
                break;
        }
        try {
            for (int i = 0; i < remindDays.length(); i++) {
                if (dayString.equals(remindDays.getString(i))) {
                    return true;
                }
            }
        }catch(JSONException e){
            e.printStackTrace();
        }
        return false;
    }


    public static void setAlarm(Context mContext,long delaySeconds){
        System.out.println("Inside setAlarm.java::");
        long startTime=System.currentTimeMillis()+(delaySeconds*1000);

        Intent serviceIntent = new Intent(mContext, MyService.class);
        serviceIntent.putExtra("delaySeconds",startTime);
        mContext.startService(serviceIntent);


    }


}
