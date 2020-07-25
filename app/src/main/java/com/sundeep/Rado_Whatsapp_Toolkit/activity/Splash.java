package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Build;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Splash extends AppCompatActivity {
    TextView logo,desc;
    Typeface customFont;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);


        logo=findViewById(R.id.logo);
        desc=findViewById(R.id.desc);

        customFont = Typeface.createFromAsset(getAssets(),  "fonts/arial.ttf");
        desc.setTypeface(customFont);

        ObjectAnimator animation = ObjectAnimator.ofFloat(logo, "translationY",   -50f);
        animation.setDuration(500);
        animation.start();



        /****** Create Thread that will sleep for 5 seconds****/
        Thread background = new Thread() {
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
                }
            }
        };
        // start thread
        background.start();
    }




}
