package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.android.material.navigation.NavigationView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.localpojo.DrawerMenuPojo;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.prefs.PreferencesManager;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.repositry.DataObjectRepositry;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments.FeedFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments.ProfileFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments.StoriesFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.constants.GlobalConstant;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.dummy_script;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.dummy_NotificationPublisher;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.dummy_service_notification;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.AutoStartHelper;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;
import de.hdodenhof.circleimageview.CircleImageView;

//import com.facebook.ads.Ad;
//import com.facebook.ads.AdError;
//import com.facebook.ads.InterstitialAdListener;
//import de.hdodenhof.circleimageview.CircleImageView;

public class dummy extends BaseActivity implements LifecycleObserver {

    String username = "";
    String profileImage = "";
    private String user_id = "", database_id = "";
    private List<DrawerMenuPojo> allLoginUserList = new ArrayList<>();
    DatePicker myCalender;

    NavigationView navigationView;
    DrawerLayout drawer;
    private TextView mUsername, mEmail;
    private CircleImageView mProfileImage;
    public static final String NOTIFICATION_CHANNEL_ID = "10001";
    private final static String default_notification_channel_id = "default";
    Button btnDate;
    final Calendar myCalendar = Calendar. getInstance () ;
    private static final int IGNORE_BATTERY_OPTIMIZATION_REQUEST = 1002;


    PendingIntent pendingIntent;
    AlarmManager alarmManager;
    Intent alarmIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dummy);
        btnDate = findViewById(R.id.button);
        myCalender=findViewById(R.id.datePicker);


//        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
//                askIgnoreOptimization();
//            } else {
//                Toast.makeText(getApplicationContext(),"Accepted",Toast.LENGTH_LONG).show();
//            }
//        } else {
//            Toast.makeText(getApplicationContext(),"Accepted",Toast.LENGTH_LONG).show();
//        }

//        AsyncTask.execute(new Runnable() {
//            @Override
//            public void run() {
//                AutoUpdateDataInBackground();
//
//            }
//        });


//        ContextCompat.startForegroundService();
//       AutoUpdateDataInBackground();

      //  createNotificationChannel();

//        Intent intent = new Intent(dummy.this, dummy_script.class);
//
//        ContextCompat.startForegroundService(dummy.this,intent);

//        Intent mIntent = new Intent(this, dummy_script.class);
//        dummy_script.enqueueWork(this, mIntent);
//
//
//
//        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
//
//        Calendar cal=Calendar.getInstance();
//        cal.set(Calendar.HOUR,10);
//        cal.set(Calendar.MINUTE,59);

        //String[] dude=new String[] {"nitin","avi","aman","rahul","pattrick","minkle","manmohan","nitin","nitin"};

        //setListAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_expandable_list_item_1,dude));
        //getListView().setTextFilterEnabled(true);

        //String[] dude1=new String[] {"nitin","avi","aman","rahul","pattrick","minkle","manmohan"};

//        Intent intent = new Intent(this, dummy_NotificationPublisher.class);
//        PendingIntent pendingIntent = PendingIntent.getBroadcast(this.getApplicationContext(), 1253, intent, PendingIntent.FLAG_UPDATE_CURRENT|  Intent.FILL_IN_DATA);
//
//        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
//
//        alarmManager.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),pendingIntent );
//        System.out.println("Seconds: "+ cal.getTime());
//        Toast.makeText(this, "Alarm worked.", Toast.LENGTH_LONG).show();

      //  AutoStartHelper.getInstance().getAutoStartPermission(this);


        Intent intent = new Intent(this, Broadcaster.class);
        startActivity(intent);


//        try
//        {
//            //Open the specific App Info page:
//            Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
//            intent.setData(Uri.parse("package:" + context.getPackageName()));
//            context.startActivity(intent);
//        }
//        catch ( ActivityNotFoundException e )
//        {
//            //Open the generic Apps page:
//            Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
//            context.startActivity(intent);
//        }

    }//oncreate

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "LemubitRemainderChannel";
            String description = "Channel for Lemubit Remainder";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("notifyLemubit", name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void askIgnoreOptimization() {
        Toast.makeText(getApplicationContext(),"Asking",Toast.LENGTH_LONG).show();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {

            Toast.makeText(getApplicationContext(),"Enterted",Toast.LENGTH_LONG).show();

            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, IGNORE_BATTERY_OPTIMIZATION_REQUEST);
        } else {
            Toast.makeText(getApplicationContext(),"Moving",Toast.LENGTH_LONG).show();
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    public void onEnterForeground() {
        Log.d("AppController", "Foreground");
        isAppInBackground(false);
    }
    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    public void onEnterBackground() {
        Log.d("AppController", "Background");
        isAppInBackground(true);
    }
    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    public void onDestroy() {
        super.onDestroy();
        Log.d("AppController", "Killed");

//        File dir=new File(Constants.RADO_ROOT_FILES_PATH+"notification");
//        if(!dir.exists())
//        {
//            dir.mkdir();
//        }

//                        Uri uri = Uri.parse("http://instagram.com/_u/xxx");
//                Intent insta = new Intent(Intent.ACTION_VIEW, uri);
//                insta.setPackage("com.instagram.android");
//                        if (isIntentAvailable(dummy.this, insta)){
//                    insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(insta);
//                    insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                } else{
//                    insta.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://instagram.com/xxx")));
//                }
        //isAppInBackground(true);
    }

    private boolean isIntentAvailable(Context ctx, Intent intent) {
        final PackageManager packageManager = ctx.getPackageManager();
        List<ResolveInfo> list = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return list.size() > 0;
    }

    private void isAppInBackground(Boolean isBackground) {
        if (null != visibilityChangeListener) {
            visibilityChangeListener.onChanged(isBackground);
        }
    }

    private ValueChangeListener visibilityChangeListener;
    public void setOnVisibilityChangeListener(ValueChangeListener listener) {
        this.visibilityChangeListener = listener;
    }

    public interface ValueChangeListener {
        void onChanged(Boolean value);
    }

    private static dummy mInstance;
    public static dummy getInstance() {
        return mInstance;
    }



    private void AutoUpdateDataInBackground() {
        // Retrieve a PendingIntent that will perform a dbroadcast

        alarmIntent = new Intent(dummy.this, dummy_NotificationPublisher.class);
        pendingIntent = PendingIntent.getBroadcast(dummy.this, 0, alarmIntent, 0);
        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        long interval =  5 * 1000;

        // Repeating on every 15 minutes interval

        Calendar calendar = Calendar.getInstance();
       // Calendar calendar = new GregorianCalendar();
//        calendar.setTimeInMillis(System.currentTimeMillis());
//        calendar.set(Calendar.HOUR, 10);
//        calendar.set(Calendar.MINUTE, 43);
//        calendar.set(Calendar.AM_PM,Calendar.AM);
//        calendar.set(Calendar.SECOND, 10);
//        calendar.set(Calendar.MONTH,5);
//        calendar.set(Calendar.YEAR,2020);
//        calendar.set(Calendar.DAY_OF_MONTH,26);
        calendar.set(Calendar.HOUR_OF_DAY,10);
        calendar.set(Calendar.MINUTE,54);
        System.out.println("Seconds: "+ calendar.getTime());
        alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);

    }


    private void scheduleNotification(Notification notification, long delay) {
        Intent notificationIntent = new Intent(this, dummy_NotificationPublisher.class);
        notificationIntent.putExtra(dummy_NotificationPublisher.NOTIFICATION_ID, 1);
        notificationIntent.putExtra(dummy_NotificationPublisher.NOTIFICATION, notification);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        assert alarmManager != null;
        alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, delay, pendingIntent);
    }

    private Notification getNotification(String content) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, default_notification_channel_id);
        builder.setContentTitle("Scheduled Notification");
        builder.setContentText(content);
        builder.setSmallIcon(R.drawable.ic_launcher_foreground);
        builder.setAutoCancel(true);
        builder.setChannelId(NOTIFICATION_CHANNEL_ID);
        return builder.build();
    }

    DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        }
    };

    public void setDate(View view) {
        new DatePickerDialog(
                dummy.this, date,
                myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
        Date date = myCalendar.getTime();
        btnDate.setText(sdf.format(date));

        Toast.makeText(getApplicationContext(),"Set for "+sdf.format(date),Toast.LENGTH_LONG).show();
        scheduleNotification(getNotification(btnDate.getText().toString()), 5000);
    }


    private class populateForm extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(new Runnable() {
                public void run() {

                }
            });

        }

        @Override
        protected Long doInBackground(String... paths) {


            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);



        }
    }


}