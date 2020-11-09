package com.cradoapps.whatsapp_toolkit.activity.Broadcaster;

import android.content.Context;
import android.os.Build;

import com.cradoapps.whatsapp_toolkit.Utils.App;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import androidx.annotation.RequiresApi;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import static androidx.work.ExistingWorkPolicy.REPLACE;
import static com.cradoapps.whatsapp_toolkit.activity.Broadcaster.RemainderWorker.writeBroadcasterTimestamp;
import static java.util.Calendar.AM_PM;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Remainder {
    String NOTIFICATION_ID = "appName_notification_id";
    String NOTIFICATION_WORK = "appName_notification_work";
    String time;
    Context context;

    //    date:04-08-2020   time:5:04:PM    days:[Mon,Tue,Wed,Thu,Fri]
    @RequiresApi(api = Build.VERSION_CODES.O)
    Remainder(Context _context, String BroadcastId, String dateString, String timeString, ArrayList<String> daysArray, String reminderMode) {
        context = _context;

        if (reminderMode.trim().equalsIgnoreCase("once")) {
//            Toast.makeText(context,"Single",Toast.LENGTH_SHORT).show();
            System.out.println("Remind single");
            String[] dateSplit = dateString.split("-");
            int date = Integer.valueOf(dateSplit[0]);
            int month = Integer.valueOf(dateSplit[1]);
            int year = Integer.valueOf(dateSplit[2]);

            String[] timeSplit = timeString.split(":");
            int hours = Integer.valueOf(timeSplit[0]);
            int mins = Integer.valueOf(timeSplit[1]);
            boolean isAM = timeSplit[2].equals("AM");

            try {
                String broadcastName=Broadcaster_JSON.getBroadcastDetailsObject(BroadcastId).getString("name");
                String AMPM_temp=isAM?" AM":"PM";
                String contentToWrite=BroadcastId+ ": Once Reminder for "+year+"/"+month+"/"+date+" "+hours+":"+mins+":"+"00"+AMPM_temp;
                writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
            onceReminder(year, month, date, hours, mins, isAM, BroadcastId);
        } else {
//            Toast.makeText(context,"Multi",Toast.LENGTH_SHORT).show();

            System.out.println("Remind multiple");
            String[] timeSplit = timeString.split(":");
            int hours = Integer.valueOf(timeSplit[0]);
            int mins = Integer.valueOf(timeSplit[1]);
            boolean isAM = timeSplit[2].equals("AM");
//            String daysString=getWorkDaysString(daysArray);
            try {
                String broadcastName=Broadcaster_JSON.getBroadcastDetailsObject(BroadcastId).getString("name");
                String AMPM_temp=isAM?" AM":"PM";
                String contentToWrite=BroadcastId+ ": Repeat Reminder for "+daysArray+"  "+hours+":"+mins+":"+"00"+AMPM_temp;
                writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
            TriggerPeriodicWorkRequestForRepeatMode(hours, mins, isAM, BroadcastId,daysArray);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    void onceReminder(int year, int month, int date, int hours, int mins, boolean isAM, String broadcastId) {
        time = String.valueOf(Calendar.getInstance().getTimeInMillis());
        NOTIFICATION_ID = time;
        NOTIFICATION_WORK = time;
        Calendar notifyTime = createCalenderObject(year, month, date, hours, mins, isAM);
        long delay = notifyTime.getTimeInMillis() - Calendar.getInstance().getTimeInMillis();


        System.out.println(delay);
        if(delay< Constants.RemainderBufferTime){

            try {
                String broadcastName=Broadcaster_JSON.getBroadcastDetailsObject(broadcastId).getString("name");
                String contentToWrite="broadcastId:"+broadcastId+ "      : TriggerOneTimeWorkRequest";
                writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }

            TriggerOneTimeWorkRequest(broadcastId,delay);

        }else{
            try {
                String broadcastName=Broadcaster_JSON.getBroadcastDetailsObject(broadcastId).getString("name");
                String contentToWrite="broadcastId:"+broadcastId+ "         : TriggerPeriodicWorkRequestForOnceMode";
                writeBroadcasterTimestamp(broadcastName+".txt",contentToWrite);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
            TriggerPeriodicWorkRequestForOnceMode(broadcastId);
        }
    }

    void TriggerOneTimeWorkRequest(String broadcastId,long delay){

        System.out.println("Reminder TriggerOneTimeWorkRequest");
        Data data = new Data.Builder()
                .putInt(NOTIFICATION_ID, 100)
                .build();



//        scheduleNotification(delay,data,days);
        OneTimeWorkRequest notificationWork = new OneTimeWorkRequest.Builder(OneTimeWorkManager.class).setInitialDelay(delay, MILLISECONDS).setInputData(data).build();
        String workId = notificationWork.getId().toString();
        Broadcaster_JSON.addReminderWorkId(broadcastId, workId);

        WorkManager instanceWorkManager = WorkManager.getInstance(context);
        instanceWorkManager.beginUniqueWork(NOTIFICATION_WORK, REPLACE, notificationWork).enqueue();
    }


    void TriggerPeriodicWorkRequestForOnceMode(String broadcastId) {

//        System.out.println("inside Repeat method:" + 1);

        System.out.println("Reminder TriggerPeriodicWorkRequestForOnceMode");
        time = String.valueOf(Calendar.getInstance().getTimeInMillis());

        NOTIFICATION_ID = time;
        NOTIFICATION_WORK = time;


//        int[] dateDetailsForRepeat = populateStartMonthAndDateForRepeat(hours, mins, isAM);
//        int date = dateDetailsForRepeat[0];
//        int month = dateDetailsForRepeat[1];
//        int year = dateDetailsForRepeat[2];
//
//
//        Calendar notifyTime = createCalenderObject(year, month, date, hours, mins, isAM);
//        long delay = notifyTime.getTimeInMillis() - Calendar.getInstance().getTimeInMillis();
//        System.out.println("Delay:" + delay);
        Data data = new Data.Builder()
                .putInt(NOTIFICATION_ID, 100)
                .build();

//
//                days=null;
//        scheduleNotification(delay,data,days);
        PeriodicWorkRequest notificationWork =
                new PeriodicWorkRequest.Builder(
                        RemainderWorker.class,
                        Constants.RepeatWorkManagerTime,                        //1day=1440 minutes
                        TimeUnit.MINUTES
                ).setInputData(data)
                        .build();
        String workId = notificationWork.getId().toString();
        Broadcaster_JSON.addReminderWorkId(broadcastId, workId);
        WorkManager instanceWorkManager = WorkManager.getInstance(context);
        instanceWorkManager.enqueueUniquePeriodicWork(NOTIFICATION_WORK, ExistingPeriodicWorkPolicy.REPLACE, notificationWork);
    }

    void TriggerPeriodicWorkRequestForRepeatMode(int hours, int mins, boolean isAM, String broadcastId,ArrayList<String> daysArray) {

//        System.out.println("inside Repeat method:" + 1);
        System.out.println("Reminder TriggerPeriodicWorkRequestForRepeatMode");
        time = String.valueOf(Calendar.getInstance().getTimeInMillis());

        NOTIFICATION_ID = time;
        NOTIFICATION_WORK = time;

        long nextRepeatNotiTimeInMillis= generateNextRepeatNotificationTime(hours,mins,isAM,broadcastId,daysArray,System.currentTimeMillis());
//        nextRepeatNotiTimeInMillis=nextRepeatNotiTimeInMillis;//1 second reduce delay
        Broadcaster_JSON.setNextRepeatNotiTimeInDB(broadcastId,nextRepeatNotiTimeInMillis);

//        System.out.println("Delay:" + delay);
        Data data = new Data.Builder()
                .putInt(NOTIFICATION_ID, 100)
                .build();

//
//                days=null;
//        scheduleNotification(delay,data,days);
        PeriodicWorkRequest notificationWork =
                new PeriodicWorkRequest.Builder(
                        RemainderWorker.class,
                        Constants.RepeatWorkManagerTime,                        //1day=1440 minutes
                        TimeUnit.MINUTES
                ).setInputData(data)
                        .build();
        String workId = notificationWork.getId().toString();
        System.out.println("broadcastId:"+broadcastId+"\nReminder workId:"+workId);
        Broadcaster_JSON.addReminderWorkId(broadcastId, workId);
        WorkManager instanceWorkManager = WorkManager.getInstance(context);
        instanceWorkManager.enqueueUniquePeriodicWork(NOTIFICATION_WORK, ExistingPeriodicWorkPolicy.REPLACE, notificationWork);
    }


//    public static void generateNextRepeatNotificationTime(int hours, int mins, boolean isAM, String broadcastId,ArrayList<String> daysArray){
//        String[] days={"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
//        Calendar currentTime = Calendar.getInstance();
//
//        Calendar nextRepeatNotificationTime=Calendar.getInstance();
//        if(currentTime.get(AM_PM) == Calendar.AM){
//           if(isAM){
//               int currentDayInt=currentTime.get(Calendar.DAY_OF_WEEK);
//               currentDayInt=(currentDayInt+1)>7?1:currentDayInt;
//           }else{
//
//           }
//        }
//
//    }

    int[] populateStartMonthAndDateForRepeat(int hour, int mins, boolean isAM) {
        Calendar currentTime = Calendar.getInstance();
        int currentHour;

        if (!isAM) {
            hour += 12;
        }

        if (currentTime.get(AM_PM) == Calendar.AM) {
            currentHour = currentTime.get(Calendar.HOUR);
        } else {
            currentHour = currentTime.get(Calendar.HOUR) + 12;
        }

        int currentMinutes = currentTime.get(Calendar.MINUTE);

        int[] dateDetailsForRepeat = new int[3];
        if ((currentHour < hour) || ((currentHour == hour) && (currentMinutes < mins))) {
            dateDetailsForRepeat[0] = currentTime.get(Calendar.DATE);
            dateDetailsForRepeat[1] = currentTime.get(Calendar.MONTH) + 1;
            dateDetailsForRepeat[2] = currentTime.get(Calendar.YEAR);
        } else {
            currentTime.add(Calendar.DATE, 1); //minus number would decrement the days
            dateDetailsForRepeat[0] = currentTime.get(Calendar.DATE);
            dateDetailsForRepeat[1] = currentTime.get(Calendar.MONTH) + 1;
            dateDetailsForRepeat[2] = currentTime.get(Calendar.YEAR);
        }
        return dateDetailsForRepeat;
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


//    String getWorkDaysString(ArrayList<String> days){
//        String daysString="";
//        for(int i=0;i<days.size();i++){
//            if(days.equals("Sun")){
//                daysString=daysString+(1);
//            }
//            switch(days.get(i)){
//                case "Sun":daysString=daysString+(1);
//                break;
//                case "Mon":daysString=daysString+(2);
//                    break;
//                case "Tue":daysString=daysString+(3);
//                    break;
//                case "Wed":daysString=daysString+(4);
//                    break;
//                case "Thu":daysString=daysString+(5);
//                    break;
//                case "Fri":daysString=daysString+(6);
//                    break;
//                case "Sat":daysString=daysString+(7);
//                    break;
//            }
//        }
//        return daysString;
//    }

    public static long generateNextRepeatNotificationTime(int hours, int mins, boolean isAM, String broadcastId,ArrayList<String> daysArray,long fromTimeInMillis){
        String[] days={"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        Calendar currentTime = Calendar.getInstance();
        currentTime.setTimeInMillis(fromTimeInMillis);

        int currentDayInt=currentTime.get(Calendar.DAY_OF_WEEK);
        String currentDayString=days[currentDayInt-1];


        System.out.println(currentDayString);
        Calendar nextRepeatNotificationTime=Calendar.getInstance();

        nextRepeatNotificationTime.set(Calendar.HOUR, hours);
        nextRepeatNotificationTime.set(Calendar.MINUTE,mins);
        nextRepeatNotificationTime.set(Calendar.SECOND,0);

        if(isAM){
            nextRepeatNotificationTime.set(AM_PM, Calendar.AM);
        }else{
            nextRepeatNotificationTime.set(AM_PM, Calendar.PM);
        }

        System.out.println();

        if(daysArray.contains(currentDayString)){
            if(currentTime.getTimeInMillis()>=nextRepeatNotificationTime.getTimeInMillis())

                nextRepeatNotificationTime.add(Calendar.DATE, 1);
        }

        for(int i=0;i<7;i++){
            int tempDayInt=nextRepeatNotificationTime.get(Calendar.DAY_OF_WEEK);
            String tempDayString=days[tempDayInt-1];
            System.out.println(tempDayInt+" "+tempDayString +" "+nextRepeatNotificationTime.getTimeInMillis());
            if(daysArray.contains(tempDayString)){
                break;
            }else{
                nextRepeatNotificationTime.add(Calendar.DATE, 1);
            }
        }

        System.out.println(nextRepeatNotificationTime.get(Calendar.DATE)+" "+nextRepeatNotificationTime.get(Calendar.HOUR)+" "+nextRepeatNotificationTime.get(Calendar.MINUTE)+" "+nextRepeatNotificationTime.get(Calendar.SECOND));
        Long nextRepeatNotiTimeInMillis=nextRepeatNotificationTime.getTimeInMillis();
        return nextRepeatNotiTimeInMillis;
    }

}



