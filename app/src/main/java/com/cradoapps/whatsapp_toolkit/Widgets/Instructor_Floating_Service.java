package com.cradoapps.whatsapp_toolkit.Widgets;

import androidx.annotation.Nullable;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Instadownloader_JSON;
import com.cradoapps.whatsapp_toolkit.Utils.ClickEffectBouncer;
import com.cradoapps.whatsapp_toolkit.Utils.SharedPrefs;
import com.suke.widget.SwitchButton;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class Instructor_Floating_Service extends Service {

    private WindowManager mWindowManager;
    private View mFloatingView;
    public static String TYPE_INTENT_KEY="type";
    public static String TYPE_AUTOSTART="autostart";
    public static String TYPE_DISPLAY_OVER_APPS="display_over_apps";
    public static String TYPE_INSTAGRAM_INSTRUCTOR="instagram_instructor";

    TextView closeInstructor,instagramInstructorClosePermanent;
    RelativeLayout autoStartLayout,instagramInstructor;
    ImageView insta_post_image;

    public Instructor_Floating_Service() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }


    @SuppressLint("InflateParams")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onCreate();


        mFloatingView = LayoutInflater.from(this).inflate(R.layout.instructor_floating_service, null);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(mFloatingView.getContext()));

        final WindowManager.LayoutParams params;


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {


            params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,

                    PixelFormat.TRANSLUCENT);
        } else {
            params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
        }


        //getting windows services and adding the floating view to it
        mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        mWindowManager.addView(mFloatingView, params);

        Bundle bundle = intent.getExtras();
        String permission_type = bundle.getString(TYPE_INTENT_KEY);

        TextView desc = mFloatingView.findViewById(R.id.desc);
        closeInstructor=mFloatingView.findViewById(R.id.closeInstructor);
        autoStartLayout=mFloatingView.findViewById(R.id.autoStartLayout);
        insta_post_image=mFloatingView.findViewById(R.id.insta_post_image);
        instagramInstructorClosePermanent=mFloatingView.findViewById(R.id.instagramInstructorClosePermanent);
        instagramInstructor=mFloatingView.findViewById(R.id.instagramInstructor);
        instagramInstructor.setVisibility(View.GONE);

        if (permission_type.equals(TYPE_AUTOSTART)) {
            autoStartLayout.setVisibility(View.VISIBLE);
            desc.setText(R.string.autostart_permission_service_desc);
        } else if (permission_type.equals(TYPE_DISPLAY_OVER_APPS)) {
            autoStartLayout.setVisibility(View.VISIBLE);
            desc.setText(R.string.display_over_apps);
        }
        else if(permission_type.equals(TYPE_INSTAGRAM_INSTRUCTOR)){

            if( ! SharedPrefs.getBooleanPreference(getApplicationContext(),SharedPrefs.INSTAGRAM_INSTRUCTOR_CLOSE_KEY)){

                instagramInstructor.setVisibility(View.VISIBLE);

                try {
                    ArrayList<String> user_details = Instadownloader_JSON.getUserDetails();
                    Glide.with(getApplicationContext())
                            .load(user_details.get(1))
                            .into(insta_post_image);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            else{
                stopSelf();
            }
        }



        SwitchButton switch_button = mFloatingView.findViewById(R.id.switch_button);
        Timer timer = new Timer();
        TimerTask t = new TimerTask() {
            @Override
            public void run() {

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {

                        switch_button.toggle();
                    }
                });
            }
        };
        timer.scheduleAtFixedRate(t, 1000, 1000);


        Button ok = mFloatingView.findViewById(R.id.ok);

        Typeface customFont_M = Typeface.createFromAsset(getApplicationContext().getAssets(), "fonts/googlesans_medium.ttf");

        ok.setTypeface(customFont_M);

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                timer.cancel();
                stopSelf();
            }
        });

        closeInstructor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                t.cancel();
                stopSelf();
                ClickEffectBouncer.animate(mFloatingView.getContext(),v);

            }
        });

        instagramInstructorClosePermanent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                t.cancel();
                stopSelf();
                ClickEffectBouncer.animate(mFloatingView.getContext(),v);
                SharedPrefs.setBooleanPreference(getApplicationContext(),SharedPrefs.INSTAGRAM_INSTRUCTOR_CLOSE_KEY,true);
            }
        });


        //adding an touchlistener to make drag movement of the floating widget
        mFloatingView.findViewById(R.id.autoStartLayout).setOnTouchListener(new View.OnTouchListener() {
            private int initialX;
            private int initialY;
            private float initialTouchX;
            private float initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_UP:
                        //when the drag is ended switching the state of the widget
//                        kapali_widget.setVisibility(View.GONE);
//                        acik_widget.setVisibility(View.VISIBLE);
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        //this code is helping the widget to move around the screen with fingers
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        mWindowManager.updateViewLayout(mFloatingView, params);
                        return true;


                }
                return false;
            }
        });


        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFloatingView != null) mWindowManager.removeView(mFloatingView);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
