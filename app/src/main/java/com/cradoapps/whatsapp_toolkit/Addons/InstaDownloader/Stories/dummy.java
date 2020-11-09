package com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.AlarmClock;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.OnLifecycleEvent;

import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.Broadcaster_JSON;
import com.google.android.material.navigation.NavigationView;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.Gson;
import com.snatik.storage.Storage;
//import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.localpojo.DrawerMenuPojo;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.Addons.dummy_NotificationPublisher;
import com.cradoapps.whatsapp_toolkit.Encryption.CradoFileEncryption;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.AppNotice;
import com.cradoapps.whatsapp_toolkit.Utils.PowerSaverHelper_Doze;
import com.cradoapps.whatsapp_toolkit.Utils.SharedPrefs;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import org.json.JSONException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Executor;


import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import de.hdodenhof.circleimageview.CircleImageView;
import top.defaults.colorpicker.ColorPickerPopup;

//import com.facebook.ads.Ad;
//import com.facebook.ads.AdError;
//import com.facebook.ads.InterstitialAdListener;
//import de.hdodenhof.circleimageview.CircleImageView;

public class dummy extends BaseActivity implements LifecycleObserver {

    ConstraintLayout root;
    String username = "";
    String profileImage = "";
    private String user_id = "", database_id = "";
    //    private List<DrawerMenuPojo> allLoginUserList = new ArrayList<>();
    DatePicker myCalender;

    NavigationView navigationView;
    DrawerLayout drawer;
    private TextView mUsername, mEmail;
    private CircleImageView mProfileImage;
    public static final String NOTIFICATION_CHANNEL_ID = "10001";
    private final static String default_notification_channel_id = "default";
    Button btnDate;
    final Calendar myCalendar = Calendar.getInstance();
    private static final int IGNORE_BATTERY_OPTIMIZATION_REQUEST = 1002;


    PendingIntent pendingIntent;
    AlarmManager alarmManager;
    Intent alarmIntent;

    String negativeButtonText = "Use account password";


    Storage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dummy);
        btnDate = findViewById(R.id.button);
        myCalender = findViewById(R.id.datePicker);
        root=findViewById(R.id.root);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        System.out.println("DOZE MODE STATUS: " + PowerSaverHelper_Doze.getDozeState(getApplicationContext()));
        System.out.println("WHITELIST STATUS: " + PowerSaverHelper_Doze.getIfAppIsWhiteListedFromBatteryOptimizations(
                getApplicationContext(),
                getApplicationContext().getPackageName()));


//        Intent intent = new Intent(this, Broadcaster.class);
//        startActivity(intent);


//         storage = new Storage(App.getAppContext());
//
//        String IVX = "abcdefghijklmnop"; // 16 lenght - not secret
//        String SECRET_KEY = "secret1234567890"; // 16 lenght - secret
//        byte[] SALT = "0000111100001111".getBytes(); // random 16 bytes array
//
//// build configuratio
//        EncryptConfiguration configuration = new EncryptConfiguration.Builder()
//                .setEncryptContent(IVX, SECRET_KEY, SALT)
//                .build();
//
//// configure the simple storage
//        storage.setEncryptConfiguration(configuration);
//        storage.createFile(Constants.BROADCASTER_RECORDS_JSON_FILE+"encrypt.json", "this is the sgg");


        executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(dummy.this,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode,
                                              @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(getApplicationContext(),
                        "Authentication error: " + errString, Toast.LENGTH_SHORT)
                        .show();
                if (errString.equals(negativeButtonText)) {
                    authenticateUsingPassword();
                }
            }

            @Override
            public void onAuthenticationSucceeded(
                    @NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Toast.makeText(getApplicationContext(),
                        "Authentication succeeded!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getApplicationContext(), "Authentication failed",
                        Toast.LENGTH_SHORT)
                        .show();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric login for my app")
                .setSubtitle("Log in using your biometric credential")
                .setNegativeButtonText(negativeButtonText)
                .build();

        // Prompt appears when user clicks "Log in".
        // Consider integrating with the keystore to unlock cryptographic operations,
        // if needed by your app.
        Button biometricLoginButton = findViewById(R.id.biometric_login);
        biometricLoginButton.setOnClickListener(view -> {
            //biometricPrompt.authenticate(promptInfo);             abcd
            //authenticate();

            //PhoneAuthenticationHelper phoneAuthenticationHelper=new PhoneAuthenticationHelper(this);
            // phoneAuthenticationHelper.authenticate();
        });


    }//oncreate



    public void checkJSONNullAndWriteArray(View view){
        EditText workEt=(EditText) findViewById(R.id.et_workId);
        String workId=workEt.getText().toString().trim();

        LiveData<WorkInfo> statuses=WorkManager.getInstance().getWorkInfoByIdLiveData(UUID.fromString(workId));

//        WorkManager.getInstance().getWorkInfoByIdLiveData(UUID.fromString(workId))
//                .observe(lifecycleOwner, new Observer<WorkInfo>() {
//                    @Override
//                    public void onChanged(@Nullable WorkInfo workInfo) {
//                        if (workInfo != null && workInfo.state == WorkInfo.State.SUCCEEDED) {
//                            displayMessage("Work finished!")
//                        }
//                    }
//                });

        WorkManager.getInstance().getWorkInfoByIdLiveData(UUID.fromString(workId))
                .observe(this, new Observer<WorkInfo>() {
                    @Override
                    public void onChanged(@Nullable WorkInfo workInfo) {
                        Toast.makeText(getApplicationContext(),workInfo.getState().toString(),Toast.LENGTH_LONG).show();
                    }
                });//Toast.makeText(getApplicationContext(),statuses.toString(),Toast.LENGTH_LONG).show();
    }

    public void setDate(View view) throws JSONException {
//        new DatePickerDialog(
//                dummy.this, date,
//                myCalendar.get(Calendar.YEAR),
//                myCalendar.get(Calendar.MONTH),
//                myCalendar.get(Calendar.DAY_OF_MONTH)
//        ).show();

        String content = storage.readTextFile(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION + "encrypt.json");

        // JSONObject json=new JSONObject(content);


        Gson gson = new Gson();
        String json = gson.toJson(content);
        System.out.println(json.toString());


    }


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
        Toast.makeText(getApplicationContext(), "Asking", Toast.LENGTH_LONG).show();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {

            Toast.makeText(getApplicationContext(), "Enterted", Toast.LENGTH_LONG).show();

            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, IGNORE_BATTERY_OPTIMIZATION_REQUEST);
        } else {
            Toast.makeText(getApplicationContext(), "Moving", Toast.LENGTH_LONG).show();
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

    public void generateBroadcasterDBFile(View view) throws IOException {

        File file;
        file = new File(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION + Constants.BROADCASTER_DATABASE_JSON_FILE_NAME);
        if (file.exists()) {
            String DB = CradoFileEncryption.decrypt(file.getAbsolutePath());

            File outputFile = new File(Constants.ROOT_DIRECTORY + "DB_FILE.txt");
            if (!outputFile.exists()) {
                outputFile.createNewFile();
            } else {
                outputFile.delete();
                outputFile.createNewFile();
            }
            FileWriter fileWriter = new FileWriter(Constants.ROOT_DIRECTORY + "DB_FILE.txt");
            fileWriter.write(DB.toString());

            fileWriter.flush();
            fileWriter.close();
        }
    }

    public void revertToFAlse(View view) {

//        try {
//            Broadcaster_JSON.updateAllUploadFilesToFalse();
//            Toast.makeText(getApplicationContext(),"DONE!",Toast.LENGTH_SHORT).show();
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(getApplicationContext(),"ERROR!",Toast.LENGTH_SHORT).show();
//        }


        AppNotice notice = new AppNotice(dummy.this);
        //  notice.setGravityBottomHorizontal();
        notice.setCancelable(true);
        // notice.showToast();

//          if(notice.showToast()){
//              System.out.println("passed");
//          }
//          else{
//              System.out.println("failed");
//          }
        notice.setGravityCenter();

        notice.showUnfollowedNotice(dummy.this, "jyanthi_rajkumar", "Jayanthi");
        // notice.showSuccessPopup("Login successful",getString(R.string.insta_login_successful));


    }

    public void getDozePermission(View view) {
        Intent intent = new Intent();
        String packageName = context.getPackageName();
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (pm.isIgnoringBatteryOptimizations(packageName))
            intent.setAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        else {
            intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + packageName));
        }
        context.startActivity(intent);
    }

    public void getAllSharedPref(View view) {
        System.out.println(SharedPrefs.getAllSharePreferences(getApplicationContext()));
    }

    public void timePicker(View view) {

        new ColorPickerPopup.Builder(this)

                .initialColor(Color.RED) // Set initial color
                .enableBrightness(true) // Enable brightness slider or not
                .enableAlpha(true) // Enable alpha slider or not
                .okTitle("SELECT")
                .cancelTitle("CANCEL")
                .showIndicator(true)
                .showValue(false)
                .build()
                .show(root, new ColorPickerPopup.ColorPickerObserver() {
                    @Override
                    public void onColorPicked(int color) {
                        System.out.println("Hex Color: "+ String.format("#%06X", (0xFFFFFFFF & color))+"\n Color: "+color);
                      //Toast.makeText(getApplicationContext(),"Hex Color: "+ String.format("#%06X", (0xFFFFFF & color))+"\n Color: "+color,Toast.LENGTH_LONG).show();
                    }

                });

    }

    public void setIntentAlarm(View view) {

        ArrayList<Integer> days = new ArrayList<>();
        days.add(Calendar.WEDNESDAY);
        // days.add(Calendar.THURSDAY);
        Intent i = new Intent(AlarmClock.ACTION_SET_ALARM);
        i.putExtra(AlarmClock.EXTRA_DAYS, days);
        //i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.putExtra(AlarmClock.EXTRA_SKIP_UI, false);
        i.putExtra(AlarmClock.EXTRA_HOUR, 18);
        i.putExtra(AlarmClock.EXTRA_MINUTES, 25);
        //i.putExtra(AlarmClock.EXTRA_RINGTONE, true);
        // i.putExtra(AlarmClock.EXTRA_IS_PM, false);
        //i.putExtra(AlarmClock.EXTRA_DAYS, days);

        i.putExtra(AlarmClock.EXTRA_MESSAGE, "Crado - Good Morning");


        if(i.resolveActivity(getPackageManager()) !=null){
            Toast.makeText(getApplicationContext(),"Starting Activity",Toast.LENGTH_SHORT).show();
            startActivity(i);

        }
        else{
            Toast.makeText(getApplicationContext(),"No relevent apps found",Toast.LENGTH_SHORT).show();
        }
    }

    public void errorHandlerCheck(View view) {
        try {
            ArrayList<String> dummy = null;
            dummy.get(5);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }

//        try {
//            Intent in = new Intent(context, CrashReport.class);
//            context.startActivity(in);
//        } catch (Exception e) {
//            System.out.println("Can't open activity");
//        }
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

        long interval = 5 * 1000;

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
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        calendar.set(Calendar.MINUTE, 54);
        System.out.println("Seconds: " + calendar.getTime());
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


    private void updateLabel() {
        String myFormat = "dd/MM/yy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
        Date date = myCalendar.getTime();
        btnDate.setText(sdf.format(date));

        Toast.makeText(getApplicationContext(), "Set for " + sdf.format(date), Toast.LENGTH_LONG).show();
        scheduleNotification(getNotification(btnDate.getText().toString()), 5000);
    }


    private class populateForm extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {


            });

            runOnUiThread(() -> {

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


    //auth
//Authenticate phone
    private static final int REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS = 1; //used as a number to verify whether this is where the activity results from

    public void authenticatePhone(View view) {


    }


    private Executor executor;
    private androidx.biometric.BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;


    void authenticate() {
        BiometricManager biometricManager = BiometricManager.from(dummy.this);
        switch (biometricManager.canAuthenticate()) {
            case BiometricManager.BIOMETRIC_SUCCESS:
//                Log.d("MY_APP_TAG", "App can authenticate using biometrics.");
                Toast.makeText(this, "App can authenticate using biometrics.", Toast.LENGTH_SHORT).show();
                biometricPrompt.authenticate(promptInfo);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
//                Log.e("MY_APP_TAG", "No biometric features available on this device.");
                Toast.makeText(this, "No biometric features available on this device.", Toast.LENGTH_SHORT).show();
                authenticateUsingPassword();
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Log.e("MY_APP_TAG", "Biometric features are currently unavailable.");
                Toast.makeText(this, "Biometric features are currently unavailable.", Toast.LENGTH_SHORT).show();
                authenticateUsingPassword();
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                Log.e("MY_APP_TAG", "The user hasn't associated " +
                        "any biometric credentials with their account.");
                Toast.makeText(this, "The user hasn't associated with any biometric credentials with their account.", Toast.LENGTH_SHORT).show();
                authenticateUsingPassword();
                break;
        }
    }


    public void authenticateUsingPassword() {
        KeyguardManager mKeyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        if (!mKeyguardManager.isKeyguardSecure()) {
            // Show a message that the user hasn't set up a lock screen.

            //add text
            Toast.makeText(this, "No lock screen", Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = mKeyguardManager.createConfirmDeviceCredentialIntent(null, null);
            if (intent != null) {
                startActivityForResult(intent, REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS);
            }
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS) {
            // Challenge completed, proceed with using cipher

            if (resultCode == RESULT_OK) {
                //use the key for the actual authentication flow
                Toast.makeText(this, "FF- Success", Toast.LENGTH_SHORT).show();
            } else {
                // The user canceled or didn’t complete the lock screen
                // operation. Go to error/cancellation flow.
                Toast.makeText(this, "FF- Failure", Toast.LENGTH_SHORT).show();
            }
        }
    }


    //new auth
//
//    TranslateAnimation anim1 = new TranslateAnimation(0, 0, 900, 0);
//        anim1.setDuration(200);
//        progres_layout.setAnimation(anim1);


    public void ScreenShot(View view) throws IOException {

      /*  try
        {
            root_layout.setDrawingCacheEnabled(true);

            root_layout.buildDrawingCache();

            Bitmap bitmap = root_layout.getDrawingCache();

            // Bitmap bitmap = Bitmap.createBitmap(root_layout.getWidth(), root_layout.getHeight(), Bitmap.Config.ARGB_8888);
            //  Bitmap bitmap = Bitmap.createBitmap(root_layout.getDrawingCache());
//        Canvas canvas = new Canvas(bitmap);
//        root_layout.draw(canvas);

            File tempDir= Environment.getExternalStorageDirectory();
            tempDir=new File(tempDir.getAbsolutePath()+"/Rado/");
            if(tempDir.exists())
            {

            }
            else{
                tempDir.mkdir();
            }

            File tempFile = File.createTempFile("temp", ".jpg", tempDir);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
            byte[] bitmapData = bytes.toByteArray();

            //write the bytes in file
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(bitmapData);
            fos.flush();
            fos.close();

            Uri uri = Uri.fromFile(tempFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Star App");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            startActivity(Intent.createChooser(shareIntent, "hello hello"));
        }catch (Exception e){
            Log.d("SCREEN", "ScreenShot: "+e);

        }*/

    }


}