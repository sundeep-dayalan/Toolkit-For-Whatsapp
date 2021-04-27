package com.cradoapps.toolkit_for_whatsapp.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FirebaseAnalyticsHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.HttpEngine;
import com.cradoapps.toolkit_for_whatsapp.Utils.InternetConnectivityHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs;
import com.cradoapps.whatsapp_toolkit.R;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Response;

public class CrashReport extends AppCompatActivity implements Thread.UncaughtExceptionHandler {

    String stackTrace;
    String className_erroroccured;
    Typeface customFont;
    TextView header_text;
    ImageView head_image;  //24  27 Lynden Charge hours in MSPS


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_error_handler);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        header_text = findViewById(R.id.header_text);
        header_text.setTypeface(customFont);
        head_image = findViewById(R.id.head_image);

        System.out.println("Crash report activity started "+this);

        new FirebaseAnalyticsHelper(CrashReport.this).logEvent(
                113,
                Constants.CRASH_REPORT_ACTIVITY_LABEL,
                Constants.CRASH_REPORT_ACTIVITY_LABEL);


        Glide.with(this)
                .load(R.drawable.car_collision)
                .placeholder(R.drawable.image_placeholder)
                .centerCrop()
                .into(head_image);

        try {
            stackTrace = getIntent().getStringExtra("EXTRA_STACKTRACE");
            className_erroroccured = getIntent().getStringExtra("EXTRA_CLASS_NAME");
            System.out.println("Error received in Error Handler: \n" + stackTrace);

            if (stackTrace != null && className_erroroccured != null && !stackTrace.isEmpty() && !className_erroroccured.isEmpty()) {


                writeExceptionToCrashReport(stackTrace, className_erroroccured);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {

        // this.errorCaught=throwable;
    }

    @Override
    public void onBackPressed() {

        goBack(null);
    }

    public static void writeExceptionToCrashReport(String stackTrace, String Filename) {

        String currentDateTimeString = java.text.DateFormat.getDateTimeInstance().format(new Date());

        String sStackTrace = stackTrace;




        try {



            File myObj = new File(Constants.ERRORLOGS_FILE_PATH);
            if (!myObj.exists()) {
                myObj.createNewFile();
            }
            FileWriter myWriter = new FileWriter(Constants.ERRORLOGS_FILE_PATH, true);
            myWriter.write("-----------------------------------------------\n");
            myWriter.write("HD: " + "CRADO-TOOLKIT FOR WHATSAPP-CRASH REPORT" + "\n");  //do not alter this header
            myWriter.write("TS: " + currentDateTimeString + "\n");
            myWriter.write("CN: " + Filename + "\n");
            myWriter.write("-----------------------------------------------\n");
            myWriter.write(sStackTrace + "\n\n\n\n");

            myWriter.close();
            System.out.println("Exception written in file");
        } catch (IOException e) {
            System.out.println("An error occurred while writing exception in error-logs.");
            e.printStackTrace();
        }
    }

    public static void convertAndWriteExceptionToCrashReport(Exception e, Context activity) {


        try{
            File limitCheck = new File(Constants.ERRORLOGS_FILE_PATH);
            System.out.println("LIMIT CHECK");
            if (limitCheck.exists()) {
                System.out.println("inside LIMIT CHECK");
                if(limitCheck.length()>Constants.ERRORLOGS_FILE_SIZE_LIMIT){
                    try {

                        limitCheck.delete();
                        System.out.println("Error file deleted over limit reached");
                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }
                }
                else{
                    System.out.println("Error file under limit only");
                }
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }


        String exceptionAsString = "No error received";
        if (e != null) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            exceptionAsString = sw.toString();
        }

        String currentDateTimeString = java.text.DateFormat.getDateTimeInstance().format(new Date());

        String sStackTrace = exceptionAsString;

        String Filename = "Unknown Class";
        if (activity != null) {
            Filename = activity.getClass().getSimpleName();
        }


        try {
            File myObj = new File(Constants.ERRORLOGS_FILE_PATH);
            if (!myObj.exists()) {
                myObj.createNewFile();
            }
            FileWriter myWriter = new FileWriter(Constants.ERRORLOGS_FILE_PATH, true);
            myWriter.write("-----------------------------------------------\n");
            myWriter.write("HD: " + "CRADO-TOOLKIT FOR WHATSAPP-CRASH REPORT" + "\n");  //do not alter this header
            myWriter.write("TS: " + currentDateTimeString + "\n");
            myWriter.write("CN: " + Filename + "\n");
            myWriter.write("-----------------------------------------------\n");
            myWriter.write(sStackTrace + "\n\n\n\n");

            myWriter.close();
            System.out.println("Exception written in file");
        } catch (IOException ex) {
            System.out.println("An error occurred while writing exception in error-logs.");
            ex.printStackTrace();
        }
    }

    public void mailExceptionFile() {

        File filelocation = new File(Constants.ERRORLOGS_FILE_PATH);
        Uri path = FileProvider.getUriForFile(
                getApplicationContext(),
                getApplicationContext()
                        .getPackageName() + ".provider", filelocation);

        try {
            Intent selectorIntent = new Intent(Intent.ACTION_SENDTO);
            selectorIntent.setData(Uri.parse("mailto:"));

            final Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{Constants.ERROR_LOG_SHARE_EMAIL_ADDRESS});
            emailIntent.putExtra(Intent.EXTRA_STREAM, path);
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, Constants.ERROR_LOG_SHARE_SUBJECT);
            emailIntent.putExtra(Intent.EXTRA_TEXT, Constants.ERROR_LOG_SHARE_BODY);
            emailIntent.setSelector(selectorIntent);

            startActivity(Intent.createChooser(emailIntent, "Sending Crash Report... "));

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Could'nt send crash report" + e);
        }

    }

    public void goBack(View view) {

//        Intent in = new Intent(getApplicationContext(), HomeActivity.class);
//        startActivity(in);

       // System.exit(0);
//        android.os.Process.killProcess(android.os.Process.myPid());
        finishAffinity();



    }

    public void goToSettings(View view) {
        Intent in = new Intent(CrashReport.this, Settings_Toolkit.class);
        startActivity(in);
    }

    public void sendCrashReport(View view) {
        mailExceptionFile();
    }

}