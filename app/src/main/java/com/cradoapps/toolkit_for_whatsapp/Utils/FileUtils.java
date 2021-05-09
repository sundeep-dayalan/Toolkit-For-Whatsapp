package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;

import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.io.File;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class FileUtils {


    public void initializeAppFolders() {

        createOrCheck_fileAvailability(Constants.get_COMPANY_ROOT_DIRECTORY(), true);
        createOrCheck_fileAvailability(Constants.ROOT_DIRECTORY, true);
        createOrCheck_fileAvailability(Constants.get_COMPANY_TEMP_DIRECTORY(), true);
        //createOrCheck_fileAvailability(Constants.ROOT_TEMP_DIRECTORY,true);
        createOrCheck_fileAvailability(Constants.ERRORLOGS_ROOT, true);
        createOrCheck_fileAvailability(Constants.ERRORLOGS_ROOT_DIRECTORY, true);
        createOrCheck_fileAvailability(Constants.TEMP_DIRECTORY_PATH, true);
        createOrCheck_fileAvailability(Constants.WHATSAPPSTATUS_DIRECTORY_PATH, true);
        createOrCheck_fileAvailability(Constants.STICKERS_DIRECTORY_PATH, true);
        createOrCheck_fileAvailability(Constants.STICKERS_DATABASE_FILE_LOCATION, true);
        //  createOrCheck_fileAvailability(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME,false);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION, true);
        //createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION + Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME,false);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_FILES_PATH, true);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_STORIES_FILES_PATH, true);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_PROPIC_FILES_PATH, true);

        createOrCheck_fileAvailability(Constants.PHOTOEDITOR_FILES_STORAGE_PATH, true);
        createOrCheck_fileAvailability(Constants.PHOTOEDITOR_STICKERS_TEMP_STORAGE, true);
        createOrCheck_fileAvailability(Constants.DP_EDITOR_FILES_PATH, true);
        createOrCheck_fileAvailability(Constants.FREEHANDCROP_OUTPUT_TEMP, true);
        createOrCheck_fileAvailability(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION, true);
        createOrCheck_fileAvailability(Constants.BROADCASTER_FILES_PATH, true);
        //createOrCheck_fileAvailability(Constants.BROADCASTER_MESSAGE_ICON_FILE_PATH,true);
        createOrCheck_fileAvailability(Constants.APP_SETTINGS_RECORDS_JSON_FILE_PATH, true);
        createOrCheck_fileAvailability(Constants.VIDEOTRIMMER_FILES_DIRECTORY_PATH, true);
        createOrCheck_fileAvailability(Constants.VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH, true);


    }

    public static boolean isExternalStoragePermissionGiven(){
        boolean permissionGranted=false;
       /* if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT!=30) {
            if (ContextCompat.checkSelfPermission(App.getAppContext(),
                    Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                permissionGranted = false;

            }else{
                permissionGranted=true;
            }

        }else if(Build.VERSION.SDK_INT==30   ){
            if(!Environment.isExternalStorageManager()){
                permissionGranted=false;
            }else{
                permissionGranted=true;
            }
        }*/

        if (Build.VERSION.SDK_INT >= 23 ) {
            if (ContextCompat.checkSelfPermission(App.getAppContext(),
                    Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                permissionGranted = false;

            }else{
                permissionGranted=true;
            }

        }


        return permissionGranted;
    }



    public void createOrCheck_fileAvailability(String path, Boolean isDirectory) {

        try {
            File fileOrFolder = new File(path);

            if (!fileOrFolder.exists()) {

                if (isDirectory) {

                    try {
                        fileOrFolder.mkdir();
                    } catch (Exception e) {
                        System.out.println("Directory initialization failed");
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                } else {
                    try {
                        System.out.println("New file initialization failed");
                        fileOrFolder.createNewFile();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }

            }
        } catch (Exception e) {
            System.out.println("File/Directory initialization failed");
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }
    }


//    Internal Storage
//        L____	Crado
//              L____	WhatsApp-Toolkit
//              L____	Status Downloader
//              L____	Broadcasts
//              L____	DP Editor
//              L____	Insta Downloader
//              L____	Photo Editor
//              L____	Stickers
//              L____	Video trimmer
//              L____	.temp
//                  config-broadcaster
//                        L____	message_icon
//                        L____	do-not-alter.json
//                  config-insta-downloader
//                        L____	do-not-alter.json
//                  config-sticker-generator
//                        L____	do-not-alter.json
//                  config-toolkit
//                        L____	do-not-alter.json
//                  config-photo-editor
//                        L____
//                  config-freehand-crop
//                       L____
//                  config-video-trimmer
//                      L____


}
