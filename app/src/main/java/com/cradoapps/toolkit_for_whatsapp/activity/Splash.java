package com.cradoapps.toolkit_for_whatsapp.activity;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Build;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Encryption.CradoFileEncryption;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FileUtils;
import com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcaster_JSON;
import com.google.common.base.Splitter;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import io.supercharge.shimmerlayout.ShimmerLayout;
import me.grantland.widget.AutofitTextView;

public class Splash extends AppCompatActivity {
    ImageView logo, logo_bg;
    AutofitTextView toolkit_text;
    Typeface googleSansFont;
    Thread background;
    ShimmerLayout shimmer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);


        logo = findViewById(R.id.logo);
        logo_bg = findViewById(R.id.logo_bg);
        Glide.with(getApplicationContext())
                .load(R.drawable.crado_matblack_logo)
                .into(logo);
        Glide.with(getApplicationContext())
                .load(R.drawable.logo)
                .into(logo_bg);
        toolkit_text = findViewById(R.id.toolkit_text);
        shimmer = findViewById(R.id.shimmer);

        googleSansFont = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        toolkit_text.setTypeface(googleSansFont);

        ObjectAnimator animation = ObjectAnimator.ofFloat(shimmer, "translationY", -50f);
        animation.setDuration(500);
        animation.start();


        /****** Create Thread that will sleep for 5 seconds****/
        background = new Thread() {
            public void run() {
                try {
                    // Thread will sleep for 5 seconds
                    sleep(1 * 1400);


                    if (Build.VERSION.SDK_INT >= 23) {
                        final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

                        if (ContextCompat.checkSelfPermission(Splash.this,
                                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                            Boolean isAppIntroductionDisplayed= SharedPrefs.
                                    getBooleanPreference(getApplicationContext(),"isAppIntroductionDisplayed");

                            if(Boolean.TRUE.equals(isAppIntroductionDisplayed)){
                                Intent i = new Intent(getApplicationContext(), Get_Permission.class);
                                startActivity(i);
                            }
                            else{
//                                Intent i = new Intent(getApplicationContext(), AppIntroduction.class);
//                                startActivity(i);

                                if(Build.VERSION.SDK_INT > 30){


                                    try {
                                       Splash.this.runOnUiThread(new Runnable() {
                                            public void run() {
                                                new AppNotice(Splash.this).showErrorMessage("Handset not supported",
                                                        "We apologize for inconvenience. " +
                                                                "Still our app is not compatible for (Android 11 or higher users)");

                                            }
                                        });
                                   } catch (Exception exception) {
                                        exception.printStackTrace();
                                    }


                                }else{
                                    Intent i = new Intent(getApplicationContext(), AppIntroduction.class);
                                    startActivity(i);
                                }

                            }


                        } else {


                            Intent i = new Intent(getApplicationContext(), HomeActivity.class);
                            startActivity(i);

//                            ActivityOptionsCompat aCompat;
//                            aCompat= ActivityOptionsCompat.makeSceneTransitionAnimation(Splash.this,logo,"logo");
//                            Intent in = new Intent(Splash.this,HomeActivity.class);
//                            startActivity(in,aCompat.toBundle());


                        }
                    } else {
                        Intent i = new Intent(getBaseContext(), HomeActivity.class);
                        startActivity(i);
                    }

                    //Remove activity
                    finish();
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                }
            }
        };
        // start thread

        if (ContextCompat.checkSelfPermission(Splash.this,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {

            BackgroundTasks backgroundTasks = new BackgroundTasks();
            backgroundTasks.execute();
        } else {
            runOnUiThread(new Runnable() {
                public void run() {
                    background.start();
                }
            });
        }


    }


    @SuppressLint("StaticFieldLeak")
    private class BackgroundTasks extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            System.out.println("Background tasks Started!^^^^^^^^^^^^^^^^^^^");

            runOnUiThread(new Runnable() {
                public void run() {
                    background.start();
                }
            });


        }

        @Override
        protected Long doInBackground(String... paths) {

//            runOnUiThread(new Runnable() {
//                public void run() {
//                    try {
//                        Thread.sleep(10000);
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//                }
//            });

            


            Constants.isCurrentlyUploading = false;  // for backup reset

            try {
                if (Broadcaster_JSON.getJsonFile_Availability()) {
                    Broadcaster_JSON.resetInProgressBackupStateToIncomplete_Broadcaster();
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                System.out.println("Error in reseting backup status");
                e.printStackTrace();
            }

            try {
                new FileUtils().initializeAppFolders();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


            //Uncomment after testing

            try {
                initiateDbBackup();
            } catch (Exception exception) {
                CrashReport.convertAndWriteExceptionToCrashReport(exception, getApplicationContext());
                exception.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            System.out.println("Background tasks ended!^^^^^^^^^^^^^^^^^^^");
            this.cancel(true);

        }
    }

    private void initiateDbBackup() {


        System.out.println("***** Backup started *****");
        File tempFolder = new File(Constants.TEMP_DIRECTORY_PATH);
        if (tempFolder.exists()) {
            File backupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH);
            //backup root folder not exists, move all the available dbs to backup folder
            if (!backupRootFolder.exists()) {
                System.out.println("Creating new .backup folder");
                backupRootFolder.mkdir();
            }

            File[] folders = tempFolder.listFiles();
            for (File originalFolder : folders) {
                if (originalFolder.isDirectory()) {
                    File backupFolder = new File(backupRootFolder, originalFolder.getName());
                    if (!backupFolder.exists()) {
                        System.out.println("Creating "+backupFolder.getName()+" folder");
                        backupFolder.mkdir();
                    }

                    File originalFile = new File(originalFolder, Constants.STICKERS_DATABASE_JSON_FILE_NAME);
                    if (originalFile.exists()) {
                        System.out.println("Original database file found for "+originalFile.getPath());
                        File backupFile = new File(backupFolder, Constants.STICKERS_DATABASE_JSON_FILE_NAME);
                        if (backupFile.exists()) {
                            if (originalFile.lastModified() > backupFile.lastModified()) {
                                //check if original file is not corrupted
                                String originalFileJSON = null;
                                try {
                                    originalFileJSON = CradoFileEncryption.decrypt(originalFile.getPath());
                                } catch (Exception exception) {
                                    exception.printStackTrace();
                                }
                                if (isJSONValid(originalFileJSON)) {
                                    try {
                                        copyFile(originalFile, new File(backupFolder, originalFile.getName()));
                                        System.out.println("Backup success\n" +
                                                "File backup done for "+originalFile.getPath());
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }
                                else{
                                    System.out.println("***** Alert! *****\n" +
                                            " Invalid json string found in "+originalFile.getPath());
                                }
                            }
                            else{
                                System.out.println("Backup not required | originalFile.lastModified() > backupFile.lastModified()");
                            }
                        } else {

                            System.out.println("Else part");

                            String originalFileJSON = null;
                            try {
                                originalFileJSON = CradoFileEncryption.decrypt(originalFile.getPath());
                            } catch (Exception exception) {
                                originalFileJSON=null;
                                //exception.printStackTrace();
                            }

                            if (isJSONValid(originalFileJSON)) {
                                try {
                                    copyFile(originalFile, new File(backupFolder, originalFile.getName()));
                                    System.out.println("Backup success\n" +
                                            "File backup done for "+originalFile.getPath());
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                            else{
                                System.out.println("***** Alert! *****\n" +
                                        " Invalid json string found in "+originalFile.getPath());
                            }
                        }
                    }
                    else{
                        System.out.println("Original database file NOT found for "+originalFile.getPath());
                    }


                }
            }


        }
        else{
            System.out.println("Temp folder not found");
        }
    }

    private static void copyFile(File source, File dest) throws IOException {
        InputStream is = null;
        OutputStream os = null;
        try {
            is = new FileInputStream(source);
            os = new FileOutputStream(dest);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
        } finally {
            is.close();
            os.close();
        }
    }

    public boolean isJSONValid(String jsonString) {

        if(jsonString==null){
            return false;
        }

        try {
            new JSONObject(jsonString);
        } catch (JSONException ex) {
            try {
                new JSONArray(jsonString);
            } catch (JSONException ex1) {
                return false;
            }
        }

        try{
            JsonParser parser = new JsonParser();
            parser.parse(jsonString);
        }
        catch(JsonSyntaxException jse){
            return false;
        }


        return true;
    }


}
