package com.cradoapps.whatsapp_toolkit.Utils;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.os.StrictMode;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.balysv.materialripple.MaterialRippleLayout;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;

public class FloatingServiceInstaDownloaderButton extends Service {

    private WindowManager mWindowManager;
    private View mFloatingView;
    Typeface customFont_M, customFont_R, gothic_B;

    //new
    TextView instantDownload_head, downloadPostBtn;

    LinearLayout downloadArea;
    MaterialRippleLayout closeDownloadAreaRipple;
    TextView closeDownloadAreaBtn;
    ImageView instaDownloadMainBtn;
    int floatLayoutWidth = 0;


    public FloatingServiceInstaDownloaderButton() {

    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {


        super.onCreate();
    }

    @SuppressLint("InflateParams")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onCreate();

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        //new code from rathish
        int screenWidth;
        WindowManager window = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        Display display = window.getDefaultDisplay();
        screenWidth = display.getWidth();
        //new code from rathish


//        Intent intent = getIntent();
        Bundle args = intent.getBundleExtra("BUNDLE");


        mFloatingView = LayoutInflater.from(this).inflate(R.layout.floating_instadownloader_btn, null);


        //new code from rathish
        mFloatingView.post(new Runnable() {
            @Override
            public void run() {
                floatLayoutWidth = mFloatingView.getWidth();
                int height = mFloatingView.getHeight();
                System.out.println("Width::" + mFloatingView.getWidth());
            }
        });
        //new code from rathish


        updateUIElements(mFloatingView);

        final WindowManager.LayoutParams params;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
        } else {
            params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);
        }


        params.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;

        mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        mWindowManager.addView(mFloatingView, params);


        ImageView btnClose = mFloatingView.findViewById(R.id.buttonClose);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                stopSelf();
//                groupTest1();
            }
        });


        downloadPostBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(getApplicationContext(), view);
                downloadArea.setVisibility(View.GONE);
                closeDownloadAreaRipple.setVisibility(View.GONE);
                instaDownloadMainBtn.setVisibility(View.VISIBLE);

                Intent insta = new Intent(FloatingServiceInstaDownloaderButton.this, Insta_Downloader.class);
                insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                Constants.isInstantDownload=true;
                startActivity(insta);
                stopSelf();
            }
        });

        closeDownloadAreaBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadArea.setVisibility(View.GONE);
                closeDownloadAreaRipple.setVisibility(View.GONE);
                instaDownloadMainBtn.setVisibility(View.VISIBLE);
            }
        });

        instaDownloadMainBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadArea.setVisibility(View.VISIBLE);
                closeDownloadAreaRipple.setVisibility(View.VISIBLE);
                instaDownloadMainBtn.setVisibility(View.GONE);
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


                //System.out.println("RAW Y Axis: "+event.getYPrecision());

                float dX = 0, dY = 0;
                int width;
                int height;

                int xPos, yPos;

                Display display = mWindowManager.getDefaultDisplay();
                Point size = new Point();
                display.getSize(size);
                width = size.x;
                height = size.y;

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
//                        initialX = params.x;
//                        initialY = params.y;
//                        initialTouchX = event.getRawX();
//                        initialTouchY = event.getRawY();
                        return true;


                    case MotionEvent.ACTION_UP:
                        //when the drag is ended switching the state of the widget
                        System.out.println("ENDED: " + ((width / 2) / 2));

                        //new code from rathish
//                        if (params.x > 0) {
//                            params.x = screenWidth / 2 - (floatLayoutWidth / 2);
//                        } else {
//                            params.x = -screenWidth / 2 + (floatLayoutWidth / 2);
//                        }
//                        mWindowManager.updateViewLayout(mFloatingView, params);
                        //new code from rathish


                        return true;

                    case MotionEvent.ACTION_MOVE:
                        //this code is helping the widget to move around the screen with fingers
//                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
//                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
//
//
//                        System.out.println("params.x: " + params.x);
//
//                        System.out.println("params.y: " + params.y);
//
//
//                        mWindowManager.updateViewLayout(mFloatingView, params);
                        return true;


                }
                return false;
            }
        });


        return START_NOT_STICKY;
    }


    private void updateUIElements(View mFloatingView) {
        gothic_B = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");

        instantDownload_head = mFloatingView.findViewById(R.id.instantDownload_head);
        instantDownload_head.setTypeface(customFont_M);

        downloadPostBtn = mFloatingView.findViewById(R.id.downloadPost);
        downloadPostBtn.setTypeface(customFont_M);

        downloadArea = mFloatingView.findViewById(R.id.downloadArea);
        downloadArea.setVisibility(View.GONE);

        closeDownloadAreaRipple = mFloatingView.findViewById(R.id.closeDownloadAreaRipple);
        closeDownloadAreaRipple.setVisibility(View.GONE);

        closeDownloadAreaBtn = mFloatingView.findViewById(R.id.closeDownloadArea);

        instaDownloadMainBtn = mFloatingView.findViewById(R.id.instaDownloadLogo);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFloatingView != null) mWindowManager.removeView(mFloatingView);
    }


}