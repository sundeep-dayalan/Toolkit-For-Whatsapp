package com.sundeep.Rado_Whatsapp_Toolkit.Utils;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import java.io.File;

import okhttp3.internal.Internal;

public class FileUtils {


    public void initializeAppFolders(){

        createOrCheck_fileAvailability(Constants.COMPANY_ROOT_DIRECTORY,true);
        createOrCheck_fileAvailability(Constants.ROOT_DIRECTORY,true);
        createOrCheck_fileAvailability(Constants.COMPANY_TEMP_DIRECTORY,true);
        //createOrCheck_fileAvailability(Constants.ROOT_TEMP_DIRECTORY,true);
        createOrCheck_fileAvailability(Constants.ERRORLOGS_ROOT,true);
        createOrCheck_fileAvailability(Constants.ERRORLOGS_ROOT_DIRECTORY,true);
        createOrCheck_fileAvailability(Constants.TEMP_DIRECTORY_PATH,true);
        createOrCheck_fileAvailability(Constants.WHATSAPPSTATUS_DIRECTORY_PATH,true);
        createOrCheck_fileAvailability(Constants.STICKERS_DIRECTORY_PATH,true);
        createOrCheck_fileAvailability(Constants.STICKERS_DATABASE_FILE_LOCATION,true);
      //  createOrCheck_fileAvailability(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME,false);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION,true);
        //createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_DATABASE_FILE_LOCATION + Constants.INSTADOWNLOADER_DATABASE_JSON_FILE_NAME,false);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_FILES_PATH,true);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_STORIES_FILES_PATH,true);
        createOrCheck_fileAvailability(Constants.INSTADOWNLOADER_PROPIC_FILES_PATH,true);
        createOrCheck_fileAvailability(Constants.PHOTOEDITOR_STICKERS_TEMP_STORAGE,true);
        createOrCheck_fileAvailability(Constants.PHOTOEDITOR_FILES_STORAGE_PATH,true);
        createOrCheck_fileAvailability(Constants.DP_EDITOR_FILES_PATH,true);
        createOrCheck_fileAvailability(Constants.FREEHANDCROP_OUTPUT_TEMP,true);
        createOrCheck_fileAvailability(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION,true);
        createOrCheck_fileAvailability(Constants.BROADCASTER_FILES_PATH,true);
        //createOrCheck_fileAvailability(Constants.BROADCASTER_MESSAGE_ICON_FILE_PATH,true);
        createOrCheck_fileAvailability(Constants.APP_SETTINGS_RECORDS_JSON_FILE_PATH,true);
        createOrCheck_fileAvailability(Constants.VIDEOTRIMMER_FILES_DIRECTORY_PATH,true);
        createOrCheck_fileAvailability(Constants.VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH,true);



    }

    public void createOrCheck_fileAvailability(String path,Boolean isDirectory) {

        try {
            File fileOrFolder=new File(path);

            if( ! fileOrFolder.exists()){

                if(isDirectory){

                    try {
                        fileOrFolder.mkdir();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }
                else{
                    try {
                        fileOrFolder.createNewFile();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }

            }
        } catch (Exception e) {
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
