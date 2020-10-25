package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import android.content.Context;
import android.text.TextUtils;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import static androidx.work.ExistingWorkPolicy.REPLACE;
import static java.util.Calendar.AM_PM;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Remainder {
    String NOTIFICATION_ID = "appName_notification_id";
    String NOTIFICATION_WORK = "appName_notification_work";
    String time;
    Context context;

    //    date:04-08-2020   time:5:04:PM    days:[Mon,Tue,Wed,Thu,Fri]
    Remainder(Context _context, String BroadcastId, String dateString, String timeString, String reminderMode) {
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

            singleReminder(year, month, date, hours, mins, isAM, BroadcastId);
        } else {
//            Toast.makeText(context,"Multi",Toast.LENGTH_SHORT).show();
            System.out.println("Remind multiple");
            String[] timeSplit = timeString.split(":");
            int hours = Integer.valueOf(timeSplit[0]);
            int mins = Integer.valueOf(timeSplit[1]);
            boolean isAM = timeSplit[2].equals("AM");
//            String daysString=getWorkDaysString(daysArray);
            repeatReminder(hours, mins, isAM, BroadcastId);
        }
    }

    void singleReminder(int year, int month, int date, int hours, int mins, boolean isAM, String broadcastId) {
        time = String.valueOf(Calendar.getInstance().getTimeInMillis());
        NOTIFICATION_ID = time;
        NOTIFICATION_WORK = time;
        Calendar notifyTime = createCalenderObject(year, month, date, hours, mins, isAM);
        long delay = notifyTime.getTimeInMillis() - Calendar.getInstance().getTimeInMillis();

        Data data = new Data.Builder()
                .putInt(NOTIFICATION_ID, 100)
                .build();

//        scheduleNotification(delay,data,days);
        OneTimeWorkRequest notificationWork = new OneTimeWorkRequest.Builder(RemainderWorker.class).setInitialDelay(delay, MILLISECONDS).setInputData(data).build();
        String workId = notificationWork.getId().toString();
//        System.out.println("inside1:"+workId);
//        System.out.println("delay:"+delay);
//        SharedPreferences sharedpreferences = App.getAppContext().getSharedPreferences(workId, Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharedpreferences.edit();
//        editor.putString("id", notificationWork.getId().toString());
//        editor.commit();

//        write workId to DB
        Broadcaster_JSON.addReminderWorkId(broadcastId, workId);

        WorkManager instanceWorkManager = WorkManager.getInstance(context);
        instanceWorkManager.beginUniqueWork(NOTIFICATION_WORK, REPLACE, notificationWork).enqueue();
        System.out.println("inside:" + 1);
    }


    void repeatReminder(int hours, int mins, boolean isAM, String broadcastId) {

        System.out.println("inside Repeat method:" + 1);

        time = String.valueOf(Calendar.getInstance().getTimeInMillis());

        NOTIFICATION_ID = time;
        NOTIFICATION_WORK = time;


        int[] dateDetailsForRepeat = populateStartMonthAndDateForRepeat(hours, mins, isAM);
        int date = dateDetailsForRepeat[0];
        int month = dateDetailsForRepeat[1];
        int year = dateDetailsForRepeat[2];


        Calendar notifyTime = createCalenderObject(year, month, date, hours, mins, isAM);
        long delay = notifyTime.getTimeInMillis() - Calendar.getInstance().getTimeInMillis();
        System.out.println("Delay:" + delay);
        Data data = new Data.Builder()
                .putInt(NOTIFICATION_ID, 100)
                .build();

//
//                days=null;
//        scheduleNotification(delay,data,days);
        PeriodicWorkRequest notificationWork =
                new PeriodicWorkRequest.Builder(
                        RemainderWorker.class,
                        15,                        //1day=1440 minutes
                        TimeUnit.MINUTES
                ).setInitialDelay(delay, MILLISECONDS).setInputData(data)
                        .build();
        String workId = notificationWork.getId().toString();
//        System.out.println("inside:"+2);
////        String workDaysString=getWorkDaysString(days);
//        System.out.println("inside:"+workId);
//        SharedPreferences sharedpreferences = App.getAppContext().getSharedPreferences(workId, Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharedpreferences.edit();
//        editor.putString("id", notificationWork.getId().toString());
//        editor.putString("days",workDaysString);
//        editor.commit();
//        Broadcaster_JSON.
        Broadcaster_JSON.addReminderWorkId(broadcastId, workId);
        WorkManager instanceWorkManager = WorkManager.getInstance(context);
        instanceWorkManager.enqueueUniquePeriodicWork(NOTIFICATION_WORK, ExistingPeriodicWorkPolicy.REPLACE, notificationWork);
    }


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
}



