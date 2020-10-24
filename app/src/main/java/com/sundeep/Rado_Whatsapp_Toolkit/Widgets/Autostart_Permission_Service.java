package com.sundeep.Rado_Whatsapp_Toolkit.Widgets;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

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
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.suke.widget.SwitchButton;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.FloatingViewService;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class Autostart_Permission_Service extends Service {

    private WindowManager mWindowManager;
    private View mFloatingView;

    public Autostart_Permission_Service() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }



    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onCreate();



        mFloatingView = LayoutInflater.from(this).inflate(R.layout.permission_autostart_service, null);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(mFloatingView.getContext()));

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
        String permission_type = bundle.getString("type");

        TextView desc=mFloatingView.findViewById(R.id.desc);

        if(permission_type.equals("autostart")){
            desc.setText(R.string.autostart_permission_service_desc);
        }else if(permission_type.equals("widget")){
            desc.setText(R.string.widget_permission_desc);
        }


        ImageView logo=mFloatingView.findViewById(R.id.logo);

//        Glide.with(getApplicationContext())
//                .load(R.drawable.logo)
//                .circleCrop()
//                .into(logo);



        SwitchButton switch_button=mFloatingView.findViewById(R.id.switch_button);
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
        timer.scheduleAtFixedRate(t,1000,1000);


        Button ok=mFloatingView.findViewById(R.id.ok);

        Typeface customFont_M= Typeface.createFromAsset(getApplicationContext().getAssets(), "fonts/googlesans_medium.ttf");

        ok.setTypeface(customFont_M);

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                timer.cancel();
                stopSelf();
            }
        });







        //adding an touchlistener to make drag movement of the floating widget
        mFloatingView.findViewById(R.id.relativeLayoutParent).setOnTouchListener(new View.OnTouchListener() {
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
