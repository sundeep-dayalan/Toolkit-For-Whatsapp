package com.sundeep.Rado_Whatsapp_Toolkit.Listeners;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcast_Viewer;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.ErrorHandler;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;

public class ErrorHandlerListener implements Thread.UncaughtExceptionHandler {

    Context context;

    public ErrorHandlerListener(Context applicationContext) {
        this.context = applicationContext;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {


        //USAGE --------***

        //        Thread t = Thread.currentThread();
        //        t.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(getApplicationContext()));

        //USAGE --------***

      //  System.out.println("Error Caught in "+context.getClass());
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String exceptionAsString = sw.toString();
       // System.out.println("Reason "+exceptionAsString);

        try {

            Intent in = new Intent(context, ErrorHandler.class);
            in.putExtra("EXTRA_STACKTRACE", exceptionAsString);
            in.putExtra("EXTRA_CLASS_NAME", context.getClass().getSimpleName());
            context.startActivity(in);
        } catch (Exception e) {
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
