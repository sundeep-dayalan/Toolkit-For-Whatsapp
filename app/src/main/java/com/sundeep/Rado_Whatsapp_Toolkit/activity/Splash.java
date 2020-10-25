package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Build;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.FileUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_JSON;

import org.json.JSONException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Splash extends AppCompatActivity {
    TextView logo,desc;
    Typeface customFont;
    Thread background;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);


        logo=findViewById(R.id.logo);
        desc=findViewById(R.id.desc);

        customFont = Typeface.createFromAsset(getAssets(),  "fonts/arial.ttf");
        desc.setTypeface(customFont);

        ObjectAnimator animation = ObjectAnimator.ofFloat(logo, "translationY",   -50f);
        animation.setDuration(500);
        animation.start();



        /****** Create Thread that will sleep for 5 seconds****/
         background = new Thread() {
            public void run() {
                try {
                    // Thread will sleep for 5 seconds
                    sleep(1*500);


                    if (Build.VERSION.SDK_INT >= 23) {
                        final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE};

                        if (ContextCompat.checkSelfPermission(Splash.this,
                                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                            Intent i=new Intent(getBaseContext(), Get_Permission.class);
                            startActivity(i);

                        }else{



                            Intent i=new Intent(getBaseContext(), HomeActivity.class);
                            startActivity(i);

//                            ActivityOptionsCompat aCompat;
//                            aCompat= ActivityOptionsCompat.makeSceneTransitionAnimation(Splash.this,logo,"logo");
//                            Intent in = new Intent(Splash.this,HomeActivity.class);
//                            startActivity(in,aCompat.toBundle());


                        }
                    }
                    else{
                        Intent i=new Intent(getBaseContext(), HomeActivity.class);
                        startActivity(i);
                    }

                    //Remove activity
                    finish();
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                }
            }
        };
        // start thread

        if (ContextCompat.checkSelfPermission(Splash.this,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {

            BackgroundTasks backgroundTasks = new BackgroundTasks();
            backgroundTasks.execute();
        }else {
            runOnUiThread(new Runnable() {
                public void run() {
                    background.start();
                }
            });
        }



    }


    private class BackgroundTasks extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


        }

        @Override
        protected Long doInBackground(String... paths) {

            Constants.isCurrentlyUploading=false;  // for backup reset

            try {
                if(Broadcaster_JSON.getJsonFile_Availability())
                {
                    Broadcaster_JSON.resetInProgressBackupStateToIncomplete_Broadcaster();
                }
            }
            catch (Exception e){
                CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                System.out.println("Error in reseting backup status");
                e.printStackTrace();
            }

            try {
                new FileUtils().initializeAppFolders();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                e.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            runOnUiThread(new Runnable() {
                public void run() {
                    background.start();
                }
            });


        }
    }



}
