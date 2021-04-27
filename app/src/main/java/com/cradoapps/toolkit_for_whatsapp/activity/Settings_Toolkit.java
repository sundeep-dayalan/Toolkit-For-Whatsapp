package com.cradoapps.toolkit_for_whatsapp.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.animation.TranslateAnimation;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppSettingsDatabase;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FileUtils;
import com.cradoapps.toolkit_for_whatsapp.Utils.FirebaseAnalyticsHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs;
import com.cradoapps.toolkit_for_whatsapp.Widgets.Instructor_Floating_Service;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcaster_JSON;

import org.json.JSONException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;

import me.grantland.widget.AutofitTextView;

public class Settings_Toolkit extends AppCompatActivity {

    private static final int SYSTEM_ALERT_WINDOW_PERMISSION = 2084;
    private static final int CONFIRM_TO_DELETE = 1;
    private static final int STORAGE_PERMISSION = 0412;
    AutofitTextView allowfloatingWindow_Btn_TV, storage_Btn_TV, factory_reset_reset_Btn_TV, quickaccess_head_TV;
    TextView header_text;
    Typeface gothic_B;
    Switch myfiles_auth_delete_switch, MemoryManager_auth_delete_switch, quickaccess_switch;
    static String currentAskForConfirmationKey;
    boolean myFilesIsAuthToDelete = true;
    boolean memoryManagerIsAuthToDelete = true;
    RelativeLayout restoreSectionStickerGenerator,restoreSectionBroadcaster,restoreSectionInstaDownloader;

    LinearLayout settings;

    RelativeLayout sendCrashReportLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        initViews();

        new FirebaseAnalyticsHelper(this).logEvent(
                123,
                Constants.SETTINGS_ACTIVITY_LABEL,
                Constants.SETTINGS_ACTIVITY_LABEL);

        //animate();

        CheckDefaultPermissions checkDefaultPermissions = new CheckDefaultPermissions();
        checkDefaultPermissions.execute();

        GetToolkitUtilizedMemory getToolkitUtilizedMemory = new GetToolkitUtilizedMemory();
        getToolkitUtilizedMemory.execute(Constants.ROOT_DIRECTORY);

    }

    private void animate() {

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 200, 0);
        anim1.setDuration(200);
        settings.setAnimation(anim1);
    }

    public void resetInstaDownloaderFunctionality(View view) {

        String option_1 = "1. PARTIAL RESET \n(Only Insta downloader details will be deleted and Media " +
                "files won't be deleted. After reset, you can access " +
                "media files in Interal storage>" + Constants.COMPANY_NAME + ")  " + "(Recommended)";

        String option_2 = "2. FULL RESET\n(Media files & Insta downloader details will be deleted)";

        final String[] Options = {"RESET OPTIONS", " ",
                option_1, " ",
                option_2, " "};
        android.app.AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
        // window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int position) {
                if (position == 2) {

                    executePartialResetForInstaDownloaderFunctionality();

                } else if (position == 4) {

                    executeFullResetForInstaDownloaderFunctionality();

                }
            }
        });

        window.show();

    }

    private void executeFullResetForInstaDownloaderFunctionality() {


        try {


            File fileToBeDeleted = new File(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION + Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME);
            if (fileToBeDeleted.exists()) {
                fileToBeDeleted.delete();
            }

            deleteRecursive(new File(Constants.INSTADOWNLOADER_FILES_PATH));


            Toast.makeText(getApplicationContext(), "Full Reset Completed!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
        }
    }

    private void executePartialResetForInstaDownloaderFunctionality() {

        try {
            File fileToBeDeleted = new File(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION + Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME);
            if (fileToBeDeleted.exists()) {
                fileToBeDeleted.delete();
            }

            Toast.makeText(getApplicationContext(), "Partial Reset Completed!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
        }

    }

    public void restoreStickerGeneratorFunctionality(View view) {
        ClickEffectBouncer.animate(getApplicationContext(), view);

        AlertDialog.Builder builder1 = new AlertDialog.Builder(Settings_Toolkit.this);
        builder1.setMessage("By restoring previous data, some of your recently created sticker packs or " +
                "added stickers can be loosed. Agree and continue?");
        builder1.setCancelable(true);

        builder1.setPositiveButton(
                "Ok, proceed",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        File fileToBeDeleted = new File(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME);
                        if (fileToBeDeleted.exists()) {
                            fileToBeDeleted.delete();
                        }

                        File stickerBackupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH + Constants.STICKERS_DATABASE_DIRECTORY_NAME);
                        if(stickerBackupRootFolder.exists()){
                            File backupFile = new File(stickerBackupRootFolder, Constants.STICKERS_DATABASE_JSON_FILE_NAME);

                            if(backupFile.exists()){
                                File restoreDestination = new File(Constants.STICKERS_DATABASE_FILE_LOCATION);
                                try {
                                    copyFile(backupFile, new File(restoreDestination, Constants.STICKERS_DATABASE_JSON_FILE_NAME));
                                } catch (IOException e) {
                                    CrashReport.convertAndWriteExceptionToCrashReport(e, Settings_Toolkit.this);
                                    e.printStackTrace();
                                }
                            }

                        }

                        Toast.makeText(getApplicationContext(),"Successfully restored!",Toast.LENGTH_SHORT).show();

                        restoreSectionStickerGenerator.setVisibility(View.GONE);
                    }
                });

        builder1.setNegativeButton(
                "Cancel",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();


    }

    public void restoreBroadcasterFunctionality(View view) {

        ClickEffectBouncer.animate(getApplicationContext(), view);

        AlertDialog.Builder builder1 = new AlertDialog.Builder(Settings_Toolkit.this);
        builder1.setMessage("By restoring previous data, some of your recently created broadcasts or " +
                "added media files can be loosed. Agree and continue?");
        builder1.setCancelable(true);

        builder1.setPositiveButton(
                "Ok, proceed",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        File fileToBeDeleted = new File(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION + Constants.BROADCASTER_DATABASE_JSON_FILE_NAME);
                        if (fileToBeDeleted.exists()) {
                            fileToBeDeleted.delete();
                        }

                        File broadcasterBackupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH + Constants.BROADCASTER_DATABASE_DIRECTORY_NAME);
                        if(broadcasterBackupRootFolder.exists()){
                            File backupFile = new File(broadcasterBackupRootFolder, Constants.BROADCASTER_DATABASE_JSON_FILE_NAME);

                            if(backupFile.exists()){
                                File restoreDestination = new File(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION);
                                try {
                                    copyFile(backupFile, new File(restoreDestination, Constants.BROADCASTER_DATABASE_JSON_FILE_NAME));
                                } catch (IOException e) {
                                    CrashReport.convertAndWriteExceptionToCrashReport(e, Settings_Toolkit.this);
                                    e.printStackTrace();
                                }
                            }

                        }


                        Toast.makeText(getApplicationContext(),"Successfully restored!",Toast.LENGTH_SHORT).show();

                        restoreSectionBroadcaster.setVisibility(View.GONE);

                    }
                });

        builder1.setNegativeButton(
                "Cancel",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();

    }

    public void restoreInstaDownloaderFunctionality(View view) {

        System.out.println("Called :: restoreInstaDownloaderFunctionality");

        ClickEffectBouncer.animate(getApplicationContext(), view);

        AlertDialog.Builder builder1 = new AlertDialog.Builder(Settings_Toolkit.this);
        builder1.setMessage("By restoring previous data, some of your recently downloaded posts " +
                " will be downloaded again. Agree and continue?");
        builder1.setCancelable(true);

        builder1.setPositiveButton(
                "Ok, proceed",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        File fileToBeDeleted = new File(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION + Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME);
                        if (fileToBeDeleted.exists()) {
                            fileToBeDeleted.delete();
                        }


                        File instadownloaderBackupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH + Constants.INSTADOWNLOADER_DATABASE_DIRECTORY_NAME);
                        if(instadownloaderBackupRootFolder.exists()){
                            File backupFile = new File(instadownloaderBackupRootFolder, Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME);

                            if(backupFile.exists()){
                                File restoreDestination = new File(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION);
                                try {
                                    copyFile(backupFile, new File(restoreDestination, Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME));
                                } catch (IOException e) {
                                    CrashReport.convertAndWriteExceptionToCrashReport(e, Settings_Toolkit.this);
                                    e.printStackTrace();
                                }
                            }


                        }
                        Toast.makeText(getApplicationContext(),"Successfully restored!",Toast.LENGTH_SHORT).show();

                        restoreSectionInstaDownloader.setVisibility(View.GONE);
                    }
                });

        builder1.setNegativeButton(
                "Cancel",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();

    }

    private void validateAndShowRestoreSections() {

        hideRestoreSections();
        System.out.println("Called");

        File backupRootFolder=new File(Constants.BACKUP_DIRECTORY_PATH);
        if(backupRootFolder.exists()){

            //Broadcaster backup validation
            File broadcasterBackupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH + Constants.BROADCASTER_DATABASE_DIRECTORY_NAME);
            if(broadcasterBackupRootFolder.exists()){
                File backupFile = new File(broadcasterBackupRootFolder, Constants.BROADCASTER_DATABASE_JSON_FILE_NAME);

                if(backupFile.exists()){
                    restoreSectionBroadcaster.setVisibility(View.VISIBLE);
                }
                else {
                    restoreSectionBroadcaster.setVisibility(View.GONE);
                }

            }
            else{
                restoreSectionBroadcaster.setVisibility(View.GONE);
            }

            //Stickers backup validation
            File stickerBackupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH + Constants.STICKERS_DATABASE_DIRECTORY_NAME);
            if(stickerBackupRootFolder.exists()){
                System.out.println("Called :: sticker backup  Root folder found");
                File backupFile = new File(stickerBackupRootFolder, Constants.STICKERS_DATABASE_JSON_FILE_NAME);

                if(backupFile.exists()){
                    System.out.println("Called :: sticker backup  file found");
                    restoreSectionStickerGenerator.setVisibility(View.VISIBLE);
                }
                else{
                    restoreSectionStickerGenerator.setVisibility(View.GONE);
                }

            }
            else{
                restoreSectionStickerGenerator.setVisibility(View.GONE);
            }
            //Instadownloader backup validation
            File instadownloaderBackupRootFolder = new File(Constants.BACKUP_DIRECTORY_PATH + Constants.INSTADOWNLOADER_DATABASE_DIRECTORY_NAME);
            if(instadownloaderBackupRootFolder.exists()){
                File backupFile = new File(instadownloaderBackupRootFolder, Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME);

                if(backupFile.exists()){
                    restoreSectionInstaDownloader.setVisibility(View.VISIBLE);
                }
                else{
                    restoreSectionInstaDownloader.setVisibility(View.GONE);
                }

            }
            else{
                restoreSectionInstaDownloader.setVisibility(View.GONE);
            }

        }else{
            hideRestoreSections();
        }
    }

    private void hideRestoreSections() {
        restoreSectionStickerGenerator.setVisibility(View.GONE);
        restoreSectionBroadcaster.setVisibility(View.GONE);
        restoreSectionInstaDownloader.setVisibility(View.GONE);
    }

    private void showRestoreSections() {
        restoreSectionStickerGenerator.setVisibility(View.VISIBLE);
        restoreSectionBroadcaster.setVisibility(View.VISIBLE);
        restoreSectionInstaDownloader.setVisibility(View.VISIBLE);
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


    private class CheckDefaultPermissions extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {


            if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (android.provider.Settings.canDrawOverlays(Settings_Toolkit.this)))) {

                runOnUiThread(() -> {
                    allowfloatingWindow_Btn_TV.setText(getApplicationContext().getString(R.string.allow_str));
                });

            } else {


                runOnUiThread(() -> {
                    allowfloatingWindow_Btn_TV.setText(getApplicationContext().getString(R.string.deny_str));
                });

            }


            if (Build.VERSION.SDK_INT >= 23) {
                final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

                if (ContextCompat.checkSelfPermission(Settings_Toolkit.this,
                        Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                    runOnUiThread(() -> {
                        storage_Btn_TV.setText(getApplicationContext().getString(R.string.allow_str));
                    });


                } else {

                    runOnUiThread(() -> {
                        storage_Btn_TV.setText(getApplicationContext().getString(R.string.granted_str));
                    });


                }
            }

            try {

                if (!AppSettingsDatabase.getJsonFile_Availability()) {
                    AppSettingsDatabase.createJsonFile();
                }

                myFilesIsAuthToDelete = AppSettingsDatabase.getIsAuthRequiredToDeleteMyFiles();

                runOnUiThread(() -> {
                    myfiles_auth_delete_switch.setChecked(myFilesIsAuthToDelete);
                });


            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


            try {

                if (!AppSettingsDatabase.getJsonFile_Availability()) {
                    AppSettingsDatabase.createJsonFile();
                }

                memoryManagerIsAuthToDelete = AppSettingsDatabase.getIsAuthRequiredToDeleteFilesInMemoryManager();

                runOnUiThread(() -> {
                    MemoryManager_auth_delete_switch.setChecked(memoryManagerIsAuthToDelete);

                });

            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


            File crashReport=new File(Constants.ERRORLOGS_FILE_PATH);
            if(crashReport.exists()){
                runOnUiThread(() -> {
                sendCrashReportLayout.setVisibility(View.VISIBLE);
                System.out.println("sendCrashReportLayout: "+"VISIBLE");
                });
            }
            else{
                runOnUiThread(() -> {
                    sendCrashReportLayout.setVisibility(View.GONE);
                    System.out.println("sendCrashReportLayout: "+"GONE");
                });
            }


            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }//checkDefaultPermissions


    private void initViews() {

        gothic_B = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");

        allowfloatingWindow_Btn_TV = findViewById(R.id.allowfloatingWindow_Btn_TV);
        storage_Btn_TV = findViewById(R.id.storage_Btn_TV);
        header_text = findViewById(R.id.header_text);
        header_text.setTypeface(gothic_B);
        myfiles_auth_delete_switch = findViewById(R.id.myfiles_auth_delete_switch);
        MemoryManager_auth_delete_switch = findViewById(R.id.MemoryManager_auth_delete_switch);

        setMyfiles_auth_delete_switch_Listener();
        setMemoryManager_auth_delete_switch_Listener();

        settings = findViewById(R.id.settings);

        factory_reset_reset_Btn_TV = findViewById(R.id.factory_reset_reset_Btn_TV);

        quickaccess_switch = findViewById(R.id.quickaccess_switch);
        quickaccess_head_TV = findViewById(R.id.quickaccess_head_TV);

        restoreSectionStickerGenerator=findViewById(R.id.restoreSectionStickerGenerator);
        restoreSectionBroadcaster=findViewById(R.id.restoreSectionBroadcaster);
        restoreSectionInstaDownloader=findViewById(R.id.restoreSectionInstaDownloader);

        validateAndShowRestoreSections();

        sendCrashReportLayout=findViewById(R.id.sendCrashReportLayout);

        try {
            if (AppSettingsDatabase.getIsQuickAccessEnabled()) {
                quickaccess_head_TV.setText("Disable Quick access");
                quickaccess_switch.setChecked(true);

            } else {
                quickaccess_head_TV.setText("Enable Quick access");
                quickaccess_switch.setChecked(false);

            }
        } catch (JSONException e) {
            e.printStackTrace();
        }


        quickaccess_switch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                try {
                    if (isChecked) {
                        quickaccess_head_TV.setText("Disable Quick access");
                        AppSettingsDatabase.updateIsQuickAccessEnabled(isChecked);
                    } else {
                        quickaccess_head_TV.setText("Enable Quick access");
                        AppSettingsDatabase.updateIsQuickAccessEnabled(isChecked);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }



    private void setMemoryManager_auth_delete_switch_Listener() {

        MemoryManager_auth_delete_switch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                System.out.println("myFilesIsAuthToDelete: " + memoryManagerIsAuthToDelete);
                if (memoryManagerIsAuthToDelete) {

                    MemoryManager_auth_delete_switch.setChecked(true);
                    currentAskForConfirmationKey = Constants.approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity;
                    askForConfirmationToDelete(Constants.approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity);
                    memoryManagerIsAuthToDelete = false;

                } else {

                    MemoryManager_auth_delete_switch.setChecked(true);
                    memoryManagerIsAuthToDelete = true;
                    try {
                        updateMemoryManagerAuthSettings();
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                }

            }
        });
    }

    private void setMyfiles_auth_delete_switch_Listener() {


        myfiles_auth_delete_switch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                System.out.println("myFilesIsAuthToDelete: " + myFilesIsAuthToDelete);
                if (myFilesIsAuthToDelete) {

                    myfiles_auth_delete_switch.setChecked(true);
                    currentAskForConfirmationKey = Constants.approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity;
                    askForConfirmationToDelete(Constants.approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity);
                    myFilesIsAuthToDelete = false;

                } else {

                    myfiles_auth_delete_switch.setChecked(true);
                    myFilesIsAuthToDelete = true;
                    try {
                        updateMyFilesAuthSettings();
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                }
            }
        });

    }

    public void updateMyFilesAuthSettings() throws IOException, JSONException {


        System.out.println("updateMyFilesAuthSettings: \n" + "\nmyFilesIsAuthToDelete: " + myFilesIsAuthToDelete);

        myfiles_auth_delete_switch.setChecked(myFilesIsAuthToDelete);

        if (AppSettingsDatabase.getJsonFile_Availability()) {
            AppSettingsDatabase.updateIsAuthRequiredToDeleteMyFiles(myFilesIsAuthToDelete);
        } else {
            AppSettingsDatabase.createJsonFile();
            AppSettingsDatabase.updateIsAuthRequiredToDeleteMyFiles(myFilesIsAuthToDelete);
        }
    }

    public void updateMemoryManagerAuthSettings() throws IOException, JSONException {


        System.out.println("updateMemoryManagerAuthSettings: \n" + "\nmemoryManagerIsAuthToDelete: " + memoryManagerIsAuthToDelete);

        MemoryManager_auth_delete_switch.setChecked(memoryManagerIsAuthToDelete);

        if (AppSettingsDatabase.getJsonFile_Availability()) {
            AppSettingsDatabase.updateIsAuthRequiredToDeleteFilesInMemoryManager(memoryManagerIsAuthToDelete);
        } else {
            AppSettingsDatabase.createJsonFile();
            AppSettingsDatabase.updateIsAuthRequiredToDeleteFilesInMemoryManager(memoryManagerIsAuthToDelete);
        }
    }

    @Override
    public void onBackPressed() {
        try {
            new FileUtils().initializeAppFolders();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }


        super.onBackPressed();
    }

    public void goBack(View view) {
        try {
            new FileUtils().initializeAppFolders();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        super.onBackPressed();
    }

    public void openAutostartPermission(View view) {

        getAutostartPermission();

        Intent serviceIntent = new Intent(Settings_Toolkit.this, Instructor_Floating_Service.class);
        serviceIntent.putExtra(Instructor_Floating_Service.TYPE_INTENT_KEY, Instructor_Floating_Service.TYPE_AUTOSTART);
        startService(serviceIntent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        System.out.println("requestCode: " + requestCode);

        switch (requestCode) {

            case SYSTEM_ALERT_WINDOW_PERMISSION: {

                if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (android.provider.Settings.canDrawOverlays(Settings_Toolkit.this)))) {

                    allowfloatingWindow_Btn_TV.setText(getApplicationContext().getString(R.string.allow_str));
                } else {


                    allowfloatingWindow_Btn_TV.setText(getApplicationContext().getString(R.string.deny_str));
                }
            }
            case STORAGE_PERMISSION: {

                if (Build.VERSION.SDK_INT >= 23) {
                    final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

                    if (ContextCompat.checkSelfPermission(Settings_Toolkit.this,
                            Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                        storage_Btn_TV.setText(getApplicationContext().getString(R.string.allow_str));

                    } else {

                        storage_Btn_TV.setText(getApplicationContext().getString(R.string.granted_str));

                    }
                }

            }

            case CONFIRM_TO_DELETE: {

                if (resultCode == RESULT_OK) {
                    if (currentAskForConfirmationKey.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity)) {
                        try {
                            updateMyFilesAuthSettings();
                        } catch (IOException | JSONException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            e.printStackTrace();
                        }
                    } else if (currentAskForConfirmationKey.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity)) {
                        try {
                            updateMemoryManagerAuthSettings();
                        } catch (IOException | JSONException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            e.printStackTrace();
                        }
                    }
                }

            }

        }
    }

    public void openFloatingWindowPermission(View view) {



        Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION);

//        new Timer().schedule(
//                new TimerTask(){
//
//                    @Override
//                    public void run(){
//                        Intent serviceIntent = new Intent(Settings.this, Instructor_Floating_Service.class);
//                        serviceIntent.putExtra(Instructor_Floating_Service.TYPE_INTENT_KEY, Instructor_Floating_Service.TYPE_DISPLAY_OVER_APPS);
//                        startService(serviceIntent);
//                        //if you need some code to run when the delay expires
//                    }
//
//                }, 1000);

    }

    private void getAutostartPermission() {

        try {

            Intent intent = new Intent();
            String manufacturer = android.os.Build.MANUFACTURER;
            if ("xiaomi".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"));
            } else if ("oppo".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"));
            } else if ("vivo".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"));
            } else if ("Letv".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity"));
            } else if ("Honor".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"));
            } else if ("oneplus".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListAct‌​ivity"));
            } else if ("asus".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.asus.mobilemanager", "com.asus.mobilemanager.entry.FunctionActivity")).setData(android.net.Uri.parse("mobilemanager://function/entry/AutoStart"));
            }

            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), R.string.AutostartNotSupported, Toast.LENGTH_LONG).show();
        }


    }

    public void openStoragePermission(View view) {

        if (Build.VERSION.SDK_INT >= 23) {


            final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};


            ActivityCompat.requestPermissions(this, permissions, STORAGE_PERMISSION);


        }

    }

    public void resetBroadcasterFunctionality(View view) {

        String option_1 = "1. PARTIAL RESET \n(Only broadcaster details will be deleted and Media " +
                "files won't be deleted. After reset, you can access " +
                "media files in Interal storage>" + Constants.COMPANY_NAME + ")  " + "(Recommended)";

        String option_2 = "2. FULL RESET\n(Media files & broadcaster details will be deleted)";

        final String[] Options = {"RESET OPTIONS", " ",
                option_1, " ",
                option_2, " "};
        android.app.AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
        // window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int position) {
                if (position == 2) {

                    executePartialResetForBroadcasterFunctionality();

                } else if (position == 4) {

                    executeFullResetForBroadcasterFunctionality();

                }
            }
        });

        window.show();
    }

    private void executeFullResetForBroadcasterFunctionality() {


        try {

            if (Broadcaster_JSON.getJsonFile_Availability()) {
                Broadcaster_JSON.ClearAllRemindersWorkId();
            }


            File fileToBeDeleted = new File(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION + Constants.BROADCASTER_DATABASE_JSON_FILE_NAME);
            if (fileToBeDeleted.exists()) {
                fileToBeDeleted.delete();
            }

            deleteRecursive(new File(Constants.BROADCASTER_FILES_PATH));


            Toast.makeText(getApplicationContext(), "Full Reset Completed!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
        }
    }

    private void executeFullResetForStickerGeneratorFunctionality() {


        try {

            File fileToBeDeleted = new File(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME);
            if (fileToBeDeleted.exists()) {
                fileToBeDeleted.delete();
            }

            deleteRecursive(new File(Constants.STICKERS_DIRECTORY_PATH));
            Toast.makeText(getApplicationContext(), "Full Reset Completed!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
        }
    }

    private void executePartialResetForBroadcasterFunctionality() {


        try {

            if (Broadcaster_JSON.getJsonFile_Availability()) {
                Broadcaster_JSON.ClearAllRemindersWorkId();
            }


            File fileToBeDeleted = new File(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION + Constants.BROADCASTER_DATABASE_JSON_FILE_NAME);
            if (fileToBeDeleted.exists()) {
                fileToBeDeleted.delete();
            }

            Toast.makeText(getApplicationContext(), "Partial Reset Completed!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
        }


    }

    private void executePartialResetForStickerGeneratorFunctionality() {


        try {
            File fileToBeDeleted = new File(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME);
            if (fileToBeDeleted.exists()) {
                fileToBeDeleted.delete();
            }

            Toast.makeText(getApplicationContext(), "Partial Reset Completed!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
        }


    }

    public void resetToolkit(View view) {


        AlertDialog diaBox = AskOption();
        diaBox.show();

    }

    private class ForceReset extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

//            runOnUiThread(() -> {
//
//
//            });
//
//            runOnUiThread(() -> {
//
//            });

        }

        @Override
        protected Long doInBackground(String... paths) {

            try {

                SharedPrefs.deleteAllSharedPref(getApplicationContext());
                deleteRecursive(new File(Constants.ROOT_DIRECTORY));
                runOnUiThread(() -> {
                    Toast.makeText(getApplicationContext(), "Completed!", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            try {
                restart();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }
    }


    private void restart() {
        Intent mStartActivity = new Intent(getApplicationContext(), Splash.class);
        int mPendingIntentId = 41297;

        PendingIntent mPendingIntent = PendingIntent.getActivity(getApplicationContext(),
                mPendingIntentId,
                mStartActivity,
                PendingIntent.FLAG_CANCEL_CURRENT);

        AlarmManager mgr = (AlarmManager) getApplicationContext().getSystemService(Context.ALARM_SERVICE);
        mgr.set(AlarmManager.RTC, System.currentTimeMillis() + 100, mPendingIntent);
        System.exit(0);
    }

    private AlertDialog AskOption() {
        AlertDialog myQuittingDialogBox = new AlertDialog.Builder(this)
                // set message, title, and icon
                .setTitle("Reset Toolkit")
                .setMessage("Do you want to delete all app generated data & app settings? ")
                .setIcon(R.drawable.delete_icon)

                .setPositiveButton("Force reset", new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int whichButton) {
                        ForceReset reset = new ForceReset();
                        reset.execute();
                        dialog.dismiss();
                    }

                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {

                        dialog.dismiss();

                    }
                })
                .create();

        return myQuittingDialogBox;
    }

    private void askForConfirmationToDelete(String key) {
        AppNotice notice = new AppNotice(Settings_Toolkit.this);
        notice.setCancelable(true);
        notice.setGravityCenter();
        notice.askForConfirmationToChangeSettings(this, key);

    }


    void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory())
            for (File child : fileOrDirectory.listFiles())
                deleteRecursive(child);

        fileOrDirectory.delete();
    }

    public void resetStickerGeneratorFunctionality(View view) {

        String option_1 = "1. PARTIAL RESET \n(Only sticker pack details will be deleted and Stickers " +
                "files won't be deleted. After reset, you can access " +
                "created stickers in Interal storage>" + Constants.COMPANY_NAME + ")  " + "(Recommended)";

        String option_2 = "2. FULL RESET\n(Sticker files & sticker pack details will be deleted)";

        final String[] Options = {"RESET OPTIONS", " ",
                option_1, " ",
                option_2, " "};
        android.app.AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
        // window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int position) {
                if (position == 2) {

                    executePartialResetForStickerGeneratorFunctionality();

                } else if (position == 4) {

                    executeFullResetForStickerGeneratorFunctionality();

                }
            }
        });

        window.show();
    }

    public void sendCrashReport(View view) {
        mailExceptionFile();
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
            Toast.makeText(getApplicationContext(), "Try again later!", Toast.LENGTH_SHORT).show();
            System.out.println("Could'nt send crash report" + e);
        }

    }

    private class GetToolkitUtilizedMemory extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {
            Long result = null;

            try {
                File file = new File(paths[0]);
                result = getFolderSize(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

            }

            return result;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            String str = getApplicationContext().getString(R.string.eraseAllData_str) + " / " + convertToStringRepresentation(aLong);
            runOnUiThread(() -> {
                factory_reset_reset_Btn_TV.setText(str);
            });
        }
    }

    public long getFolderSize(File dir) {
        long size = 0;


        if (dir.exists()) {
            for (File file : dir.listFiles()) {
                if (file.isFile()) {
                    //System.out.println(file.getName() + " " + file.length());
                    size += file.length();
                } else
                    size += getFolderSize(file);
            }
        } else {
            size = 0;

        }


        return size;
    }

    public String convertToStringRepresentation(final long value) {

        long K = 1024;
        final long M = K * K;
        final long G = M * K;
        final long T = G * K;
        final long[] dividers = new long[]{T, G, M, K, 1};
        final String[] units = new String[]{"TB", "GB", "MB", "KB", "Bytes"};
        if (value < 1)
            return "Empty";
        String result = null;
        for (int i = 0; i < dividers.length; i++) {
            final long divider = dividers[i];
            if (value >= divider) {
                result = format(value, divider, units[i]);
                break;
            }
        }

        if (result == null) {
            result = "Empty";
            System.out.println("Error in convertToStringRepresentation");
        }

        return result;
    }

    private String format(final long value,
                          final long divider,
                          final String unit) {
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;


        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
    }

}