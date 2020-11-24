package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster;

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
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.cradoapps.whatsapp_toolkit.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;

public class FloatingViewService extends Service {

    private WindowManager mWindowManager;
    private View mFloatingView;
    int totalFilesCount = 0;
    int currentFileCount;
    String address;
    Typeface customFont_M, customFont_R, gothic_B;

    //new
    TextView superShare_head, sharingCount, shareNextBtn;

    ArrayList<JSONObject> urlArray = new ArrayList<JSONObject>();
    int floatLayoutWidth = 0;


    public FloatingViewService() {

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

        if (args != null) {
            String urlArrayString = (String) args.getSerializable("UrlArray");

            address = intent.getStringExtra("WhatsappAddress");
            System.out.println("Address:" + address);
            System.out.println("UrlArray:" + urlArrayString);

            JSONArray jsonArray = new JSONArray();
            try {
                jsonArray = new JSONArray(urlArrayString);
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }

            for (int i = 0; i < jsonArray.length(); i++) {
                try {
                    urlArray.add(jsonArray.getJSONObject(i));
                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                    e.printStackTrace();
                }
            }

            totalFilesCount = urlArray.size();
        }
        currentFileCount = 1;

        mFloatingView = LayoutInflater.from(this).inflate(R.layout.layout_floating_widget, null);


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


        params.gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;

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


        //TextView countText= mFloatingView.findViewById(R.id.shared_count);


        sharingCount.setText("Sharing 1/" + totalFilesCount);

        //Button shareNextBtn=mFloatingView.findViewById(R.id.next_button);


        shareNextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                currentFileCount++;
                if (currentFileCount <= totalFilesCount) {
                    sharingCount.setText("Sharing " + currentFileCount + "/" + totalFilesCount);

                    if (currentFileCount == totalFilesCount) {
                        shareNextBtn.setText("Open App");
                    }

                    sendIntentToWhatsapp();
                } else {
//
//                        Intent stopSelf = new Intent(this, BroadcasterSettings.class);


                    if (Broadcaster_ViewFiles.BROADCASTER_ID == null && Broadcaster_ViewFiles.BROADCASTER_ID.isEmpty()) {

                        Intent dialogIntent = new Intent(FloatingViewService.this, HomeActivity.class);
                        dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(dialogIntent);
                    } else {
                        openCreatedBroadcaster(Broadcaster_ViewFiles.BROADCASTER_ID);
                    }


                    stopSelf();
                }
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

//                System.out.println("initialX Axis: "+initialX);
//
//                System.out.println("initialY Axis: "+initialY);
//
//                System.out.println("initialTouchX Axis: "+initialTouchX);
//
//                System.out.println("initialTouchYAxis: "+initialTouchY);
//
//                System.out.println("ACTIONS: "+event.getAction());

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
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;


                    case MotionEvent.ACTION_UP:
                        //when the drag is ended switching the state of the widget
//                        kapali_widget.setVisibility(View.GONE);
//                        acik_widget.setVisibility(View.VISIBLE);
                        System.out.println("ENDED: " + ((width / 2) / 2));

                        //new code from rathish
                        if (params.x > 0) {
                            params.x = screenWidth / 2 - (floatLayoutWidth / 2);
                        } else {
                            params.x = -screenWidth / 2 + (floatLayoutWidth / 2);
                        }
                        mWindowManager.updateViewLayout(mFloatingView, params);
                        //new code from rathish

//
//                        if(params.x<((width/2)/2)){
//
//                            System.out.println("PARAMS\n"  );
//                            System.out.println("IF \n "+params.x+" -- "+ ((width/2)/2) );
//
//                            params.x=0;
//                            params.gravity= Gravity.LEFT;
//
//                        }
//                        else{
//
//                            System.out.println("PARAMS\n"  );
//                            System.out.println("ELSE \n "+params.x+" -- "+ ((width/2)/2)  );
//
//
//                            params.x=(width/2);
//                            params.gravity= Gravity.RIGHT;
//                        }
//
//
//                        mWindowManager.updateViewLayout(mFloatingView, params);

                        return true;

                    case MotionEvent.ACTION_MOVE:
                        //this code is helping the widget to move around the screen with fingers
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);

                        xPos = params.x;
                        yPos = params.y;

                        System.out.println("params.x: " + params.x);

                        System.out.println("params.y: " + params.y);


                        // System.out.println("width: "+width);  //1080

                        // System.out.println("height: "+height);  //2201

                        mWindowManager.updateViewLayout(mFloatingView, params);
                        return true;


                }
                return false;
            }
        });


        if (urlArray.size() > 0) {
            sendIntentToWhatsapp();
        }

       /* mFloatingView.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View view, DragEvent dragEvent) {

                System.out.println("X Axis: "+dragEvent.getX());

                System.out.println("Y Axis: "+dragEvent.getY());
                return false;
            }
        });*/

        return START_NOT_STICKY;
    }

    private void openCreatedBroadcaster(String broadcasterId) {
        Intent intent = new Intent(FloatingViewService.this, Broadcaster_ViewFiles.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("broadcaster_id", broadcasterId);

        startActivity(intent);
    }

    private void updateUIElements(View mFloatingView) {
        gothic_B = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");

        superShare_head = mFloatingView.findViewById(R.id.superShare_head);
        superShare_head.setTypeface(customFont_M);

        sharingCount = mFloatingView.findViewById(R.id.sharingCount);
        sharingCount.setTypeface(customFont_R);

        shareNextBtn = mFloatingView.findViewById(R.id.shareNextBtn);
        shareNextBtn.setTypeface(customFont_M);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFloatingView != null) mWindowManager.removeView(mFloatingView);
    }


    void sendIntentToWhatsapp() {


        try {
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Error in strcit mode");
            e.printStackTrace();
        }


        System.out.println("Step1");
//        String textBody="Hello";

        PackageManager pm = getPackageManager();
        try {
            Intent waIntent = new Intent(Intent.ACTION_SEND);
            waIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            System.out.println("GroupTest1");
            waIntent.setType("text/txt");


            PackageInfo info = pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
            waIntent.putExtra("jid", address);
            waIntent.setPackage("com.whatsapp");
            String filePath = new String();
            String textBody = new String();
            JSONObject obj = urlArray.get(currentFileCount - 1);
//            System.out.println("Object:"+obj);
            try {
                filePath = obj.getString("path");
                System.out.println("Object:" + filePath);
                textBody = obj.getString("caption");
//                textBody="abc";
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }

            Uri fileUri = null;
            if (!filePath.trim().isEmpty()) {
                fileUri = Uri.fromFile(new File(filePath));
                System.out.println("insideIf:" + fileUri);
            }

            System.out.println("URI:" + fileUri);

            if (!TextUtils.isEmpty(textBody)) {
                waIntent.putExtra(Intent.EXTRA_TEXT, textBody);
            }
            if (fileUri != null) {
                waIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
                waIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                waIntent.setType("image/*");
            }

            System.out.println("Step2");

            Intent chooserIntent = Intent.createChooser(waIntent, "Share with");
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(chooserIntent);

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);

            e.printStackTrace();
        }
    }
}