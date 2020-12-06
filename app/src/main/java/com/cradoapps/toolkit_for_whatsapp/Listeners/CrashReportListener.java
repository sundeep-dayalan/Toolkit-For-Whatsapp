package com.cradoapps.toolkit_for_whatsapp.Listeners;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.widget.Toast;

import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.io.PrintWriter;
import java.io.StringWriter;

public class CrashReportListener implements Thread.UncaughtExceptionHandler {

    Context context;

    public CrashReportListener(Context applicationContext) {
        this.context = applicationContext;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {


        //USAGE --------***

        //Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        //USAGE --------***

        //  System.out.println("Error Caught in "+context.getClass());
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String exceptionAsString = sw.toString();
        System.out.println("Reason "+exceptionAsString);

//        try {
//
//            if (exceptionAsString != null && context.getClass().getSimpleName() != null && !exceptionAsString.isEmpty() && !context.getClass().getSimpleName().isEmpty()) {
//                CrashReport.writeExceptionToCrashReport(exceptionAsString, context.getClass().getSimpleName());
//            }
//
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        try {

            Intent in = new Intent(context, CrashReport.class);
            System.out.println("intent "+in);
            in.putExtra("EXTRA_STACKTRACE", exceptionAsString);
            in.putExtra("EXTRA_CLASS_NAME", context.getClass().getSimpleName());
            System.out.println("staring "+context.getClass().getSimpleName());
            context.startActivity(in);
            System.out.println("stared "+in.getPackage());

//            Intent mStartActivity = new Intent(context, CrashReport.class);
//            int mPendingIntentId = 123456;
//            PendingIntent mPendingIntent = PendingIntent.getActivity(context, mPendingIntentId,    mStartActivity, PendingIntent.FLAG_CANCEL_CURRENT);
//            AlarmManager mgr = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
//            mgr.set(AlarmManager.RTC, System.currentTimeMillis() + 1000, mPendingIntent);
//            System.exit(0);
            //finishAffinity();

        } catch (Exception e) {
            e.printStackTrace();
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            System.out.println("Can't open activity");
        }


    }

    public void makeToast(String msg) {
        Handler handler = new Handler();
        handler.post(new Runnable() {
            public void run() {
                Toast toast = Toast.makeText(context, msg, Toast.LENGTH_LONG);
                toast.show();
            }
        });
    }


}
