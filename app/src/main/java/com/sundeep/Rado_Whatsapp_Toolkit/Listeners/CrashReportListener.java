package com.sundeep.Rado_Whatsapp_Toolkit.Listeners;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.widget.Toast;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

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
        // System.out.println("Reason "+exceptionAsString);

        try {

            Intent in = new Intent(context, CrashReport.class);
            in.putExtra("EXTRA_STACKTRACE", exceptionAsString);
            in.putExtra("EXTRA_CLASS_NAME", context.getClass().getSimpleName());
            context.startActivity(in);
        } catch (Exception e) {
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
