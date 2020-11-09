package com.cradoapps.whatsapp_toolkit.activity.Broadcaster;

import android.annotation.SuppressLint;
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
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.cradoapps.whatsapp_toolkit.Utils.App;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
import static androidx.work.ExistingWorkPolicy.REPLACE;
import static androidx.work.ListenableWorker.Result.success;
import static java.util.Calendar.AM_PM;
import static java.util.concurrent.TimeUnit.MILLISECONDS;


public class RemainderWorker extends Worker {

    String NOTIFICATION_ID = "appName_notification_id";
    String NOTIFICATION_WORK = "appName_notification_work";



    Context mContext;

    public RemainderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {

        super(context, workerParams);
        mContext = context;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(mContext));
    }


    @RequiresApi(api = O)
    @NonNull
    @Override
    public Result doWork() {

        String workId = getId().toString();

        System.out.println("doWork" + workId);



        try {
            JSONObject broadcastObj= Broadcaster_JSON.getBroadcastObjUsingReminderWorkId(workId);

            String broadcastId=broadcastObj.getString("id");
            System.out.println("JSON::"+broadcastObj.toString());
            JSONObject broadcastReminderDetails=broadcastObj.getJSONObject("reminderDetails");
            String reminderMode=broadcastReminderDetails.getString("reminderMode");
            String broadcastName=broadcastObj.getString("name");
            JSONArray localFilePaths=broadcastObj.getJSONArray("localFilePaths");
            String localFilePathsString=localFilePaths.toString();

            try {
                String contentToWrite="----------------------------------------\n"+workId+"  InsideDoWork of ReminderWorker";
                writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }


            if(reminderMode.trim().equalsIgnoreCase("once")){

//              *****-------- Single mode -------******

                String dateString=broadcastReminderDetails.getString("reminderDate");
                String timeString=broadcastReminderDetails.getString("reminderTime");

                String[] dateSplit = dateString.split("-");
                int date = Integer.valueOf(dateSplit[0]);
                int month = Integer.valueOf(dateSplit[1]);
                int year = Integer.valueOf(dateSplit[2]);

                String[] timeSplit = timeString.split(":");
                int hours = Integer.valueOf(timeSplit[0]);
                int mins = Integer.valueOf(timeSplit[1]);
                boolean isAM = timeSplit[2].equals("AM");


                Calendar notifyTime = createCalenderObject(year, month, date, hours, mins, isAM);
                long delay = notifyTime.getTimeInMillis() - Calendar.getInstance().getTimeInMillis();

                if(delay<=0){
                    //cancel repeat workmanager
                    Broadcaster.cancelReminderWorkByBroadcastId(broadcastId);
                    //show notification

                    sendNotification(getApplicationContext(),broadcastId,broadcastName,localFilePathsString);
                    try {
                        String contentToWrite=workId+"  delay less than zero. Repeat work manager cancelled and notification sent ";
                        writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }

                }else if(delay <= Constants.RemainderBufferTime){
                    //cancel repeat workmanager
                    Broadcaster.cancelReminderWorkByBroadcastId(broadcastId);
                    //create single workmanager
                    TriggerOneTimeWorkRequest(broadcastId,delay);
                    try {
                        String contentToWrite=workId+"  delay less than buffer time. Repeat work manager cancelled and one time workmanager created";
                        writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }else{
                    try {
                        String contentToWrite=workId+"  do nothing";
                        writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }



            }else{
//                *****-------- Repeat mode -------******
                //long nextRepeatNotiTimeInMillis=Broadcaster_JSON.getNextRepeatNotiTimeInMillisFromDB()
                long nextRepeatNotiTimeInMillis=broadcastObj.getLong("nextRepeatNotificationTime");
                long delay=nextRepeatNotiTimeInMillis-System.currentTimeMillis();
                String timeString=broadcastReminderDetails.getString("reminderTime");

                String[] timeSplit = timeString.split(":");
                int hours = Integer.valueOf(timeSplit[0]);
                int mins = Integer.valueOf(timeSplit[1]);
                boolean isAM = timeSplit[2].equals("AM");

                JSONArray reminderDaysJson=broadcastReminderDetails.getJSONArray("reminderDays");
                ArrayList<String> daysArray=new ArrayList<String>();
                for(int i=0;i<reminderDaysJson.length();i++){
                    daysArray.add(reminderDaysJson.getString(i).trim());
                }

                if(delay<=0){

                    //Send notification and generate next repeat notification time


                    sendNotification(getApplicationContext(),broadcastId,broadcastName,localFilePathsString);
                    long newNextRepeatNotiTimeInMillis= Remainder.generateNextRepeatNotificationTime(hours,mins,isAM,broadcastId,daysArray,System.currentTimeMillis());
                    //newNextRepeatNotiTimeInMillis=nextRepeatNotiTimeInMillis-1000;//1 second reduce delay
                    Broadcaster_JSON.setNextRepeatNotiTimeInDB(broadcastId,newNextRepeatNotiTimeInMillis);
                    try {
                        String contentToWrite=workId+"  delay less than zero. Notification sent\n delay is "+delay+"\nNextNotification time in millis:"+newNextRepeatNotiTimeInMillis;
                        writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }

                }else if(delay<Constants.RemainderBufferTime){
                    long newNextRepeatNotiTimeInMillis= Remainder.generateNextRepeatNotificationTime(hours,mins,isAM,broadcastId,daysArray,System.currentTimeMillis()+Constants.RemainderBufferTime);
                    //newNextRepeatNotiTimeInMillis=nextRepeatNotiTimeInMillis-1000;//1 second reduce delay
                    Broadcaster_JSON.setNextRepeatNotiTimeInDB(broadcastId,newNextRepeatNotiTimeInMillis);
                    TriggerOneTimeWorkRequest(broadcastId,delay);
                    try {
                        String contentToWrite=workId+"  delay less than buffer time. One time workmanager created";
                        writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }else{
                    //Do nothing
                    try {
                        String contentToWrite=workId+"  Do nothing";
                        writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }


            }


        } catch (JSONException e) {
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
     public static void writeBroadcasterTimestamp(String Filename,String contentToWrite) {
        String FolderName = Environment.getExternalStorageDirectory() + "/Rado/";
        String filePath=FolderName+Filename;
        try {
            File myObj = new File(filePath);
            if (!myObj.exists()) {
                myObj.createNewFile();
            }
            FileWriter myWriter = new FileWriter(filePath, true);
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            LocalDateTime now = LocalDateTime.now();
            myWriter.write(dtf.format(now) + " "+contentToWrite+"\n");
            myWriter.close();
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }


    public static void sendNotification(Context context,String broadcastId, String broadcastName, String localFilePaths) {
//        System.out.println("aaaa"+broadcastId);
        String NOTIFICATION_NAME = "appName";
        String NOTIFICATION_CHANNEL = "appName_channel_01";
        Random rand = new Random();
        int notificationId = rand.nextInt(1000000) + 1;

        Intent intent = new Intent(context, Broadcaster_ViewFiles.class);
        //intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("broadcaster_id", broadcastId);
        intent.putExtra("notification_id", notificationId);
//        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);


        NotificationManager notificationManager = (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
//        NotificationManager.flags |= Notification.FLAG_AUTO_CANCEL;

//        Bitmap bitmap = getApplicationContext().vectorToBitmap(R.drawable.ic_schedule_black_24dp)
//        val titleNotification = applicationContext.getString(R.string.notification_title)
//        val subtitleNotification = applicationContext.getString(R.string.notification_subtitle)
//        Intent openBroadcastIntent = new Intent(getApplicationContext(), Broadcaster_ViewFiles.class);

        Intent openBroadcastIntent = new Intent(context, Broadcaster_ViewFiles.class);
//        openBroadcastIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        openBroadcastIntent.putExtra("broadcaster_id", broadcastId);
        openBroadcastIntent.putExtra("notification_id", notificationId);
        openBroadcastIntent.setAction(Long.toString(System.currentTimeMillis()));
        //openBroadcastIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        intent.flags = FLAG_ACTIVITY_NEW_TASK || FLAG_ACTIVITY_CLEAR_TASK;
        // openBroadcastIntent.putExtra(NOTIFICATION_ID, id);


        PendingIntent pOpenBroadcast = PendingIntent.getActivity(context, 0,
                openBroadcastIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        Intent shareBroadcastIntent = new Intent(context, BroadcasterSettings.class);
//        shareBroadcastIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        shareBroadcastIntent.putExtra("filePaths", localFilePaths);
        shareBroadcastIntent.putExtra("notification_id", notificationId);
        shareBroadcastIntent.setAction(Long.toString(System.currentTimeMillis()));

        PendingIntent pShareBroadcast = PendingIntent.getActivity(context, 0,
                shareBroadcastIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Action openAction = new NotificationCompat.Action.Builder(R.drawable.ic_done_white, "Open", pOpenBroadcast).build();
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentTitle("Broadcast !").setContentText("You have broadcast pending to be sent:" + broadcastName)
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
            AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(CONTENT_TYPE_SONIFICATION).build();

            @SuppressLint("WrongConstant") NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL, NOTIFICATION_NAME, IMPORTANCE_HIGH);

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

    boolean checkIfTodayNotify(int day, JSONArray remindDays) {

        String dayString = new String();
        switch (day) {
            case 1:
                dayString = "Mon";
                break;
            case 2:
                dayString = "Tue";
                break;
            case 3:
                dayString = "Wed";
                break;
            case 4:
                dayString = "Thu";
                break;
            case 5:
                dayString = "Fri";
                break;
            case 6:
                dayString = "Sat";
                break;
            case 7:
                dayString = "Sun";
                break;
        }
        try {
            for (int i = 0; i < remindDays.length(); i++) {
                if (dayString.equals(remindDays.getString(i))) {
                    return true;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return false;
    }

    Calendar createCalenderObject(int year, int month, int date, int hours, int mins, boolean isAM) {
        Calendar notifyTime = Calendar.getInstance();
        notifyTime.set(Calendar.YEAR, year);
        notifyTime.set(Calendar.MONTH, month - 1);
        notifyTime.set(Calendar.DATE, date);
        notifyTime.set(Calendar.HOUR, hours);
        if (isAM) {

            notifyTime.set(AM_PM, Calendar.AM);
        } else {
            notifyTime.set(AM_PM, Calendar.PM);
        }
//        notifyTime.set(Calendar.HOUR,hours);
        notifyTime.set(Calendar.MINUTE, mins);
        notifyTime.set(Calendar.SECOND, 0);
        return notifyTime;
    }

    void TriggerOneTimeWorkRequest(String broadcastId,long delay){
        Data data = new Data.Builder()
                .putInt(NOTIFICATION_ID, 100)
                .build();



//        scheduleNotification(delay,data,days);
        OneTimeWorkRequest notificationWork = new OneTimeWorkRequest.Builder(OneTimeWorkManager.class).setInitialDelay(delay, MILLISECONDS).setInputData(data).build();
        String workId = notificationWork.getId().toString();
        Broadcaster_JSON.addReminderWorkId(broadcastId, workId);

        WorkManager instanceWorkManager = WorkManager.getInstance(getApplicationContext());
        instanceWorkManager.beginUniqueWork(NOTIFICATION_WORK, REPLACE, notificationWork).enqueue();
    }
}
