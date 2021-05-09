package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.os.Environment;

import com.cradoapps.whatsapp_toolkit.BuildConfig;

import java.io.File;

public class Constants {

    public final static String SHARED_PREF_NAME = "crado";

    public final static String COMPANY_NAME = "Crado";
    public final static String COMPANY_INSTAGRAM_USERNAME = "cradoapps";
    public final static String COMPANY_TWITTER_USERNAME = "Cradoapps";
    //public static final String WHATSAPP_STATUSES_LOCATION = "/WhatsApp/Media/.Statuses";
    // public final static String COMPANY_ROOT_DIRECTORY = Environment.getExternalStorageDirectory() + "/" + COMPANY_NAME + "/";
    public final static String COMPANY_TEMP_DIRECTORY_FOLDER_NAME = ".temp/";
    //public final static String COMPANY_TEMP_DIRECTORY = Environment.getExternalStorageDirectory() + "/" + COMPANY_NAME + "/" + COMPANY_TEMP_DIRECTORY_FOLDER_NAME;
    public final static String ROOT_DIRECTORY_NAME = "Toolkit for Whatsapp/";
    public final static String ROOT_DIRECTORY = get_COMPANY_ROOT_DIRECTORY() + ROOT_DIRECTORY_NAME;

    public final static String ROOT_TEMP_DIRECTORY_NAME = "Toolkit for Whatsapp/";
    public final static String ROOT_TEMP_DIRECTORY = get_COMPANY_TEMP_DIRECTORY() + ROOT_TEMP_DIRECTORY_NAME;

    public final static String ERRORLOGS_FOLDERNAME = "Logs/";
    public final static String ERRORLOGS_ROOT = get_COMPANY_TEMP_DIRECTORY() + ERRORLOGS_FOLDERNAME;
    public final static String ERRORLOGS_ROOT_DIRECTORY = ERRORLOGS_ROOT + ROOT_TEMP_DIRECTORY_NAME;
    public final static String ERRORLOGS_FILENAME = "Crash-Report.txt";
    public final static String ERRORLOGS_FILE_PATH = ERRORLOGS_ROOT_DIRECTORY + ERRORLOGS_FILENAME;
    public final static long ERRORLOGS_FILE_SIZE_LIMIT = 5000000;  //5mb  allows till 4.5mb

    public final static String TMP_FOLDER_NAME = ".temp/";
    public static final String BACKUP_FOLDER_NAME = ".backup/";
    public final static String TEMP_DIRECTORY_PATH = ROOT_DIRECTORY + TMP_FOLDER_NAME;
    public static final String BACKUP_DIRECTORY_PATH = ROOT_DIRECTORY + BACKUP_FOLDER_NAME;

    public final static String WHATSAPPSTATUS_DIRECTORY_NAME = "WhatsApp Status/";
    public final static String WHATSAPPSTATUS_DIRECTORY_PATH = ROOT_DIRECTORY + WHATSAPPSTATUS_DIRECTORY_NAME;

    public final static String STICKERS_DIRECTORY_NAME = "Stickers/";
    public final static String STICKERS_DIRECTORY_PATH = ROOT_DIRECTORY + STICKERS_DIRECTORY_NAME;
    public final static int STICKER_PACK_IDENTIFIER_LENGHT = 20;
    public final static int STICKER_PACK_STICKERS_COUNT_LIMIT = 20;
    public final static String STICKERS_DATABASE_DIRECTORY_NAME = "config-sticker-generator/";
    public final static String STICKERS_DATABASE_FILE_LOCATION = TEMP_DIRECTORY_PATH + STICKERS_DATABASE_DIRECTORY_NAME;
    public final static String STICKERS_DATABASE_JSON_FILE_NAME = "do-not-alter.json";   // .json extension is mandatory


    public final static String INSTADOWNLOADER_DATABASE_DIRECTORY_NAME = "config-insta-downloader/";
    public final static String INSTADOWNLOADER_DATABASE_FILE_LOCATION = TEMP_DIRECTORY_PATH + INSTADOWNLOADER_DATABASE_DIRECTORY_NAME;
    public final static String INSTADOWNLOADER_DATABASE_JSON_FILE_NAME = "do-not-alter.json";
    public final static String INSTADOWNLOADER_DIRECTORY_NAME = "Insta Downloader/";
    public final static String INSTADOWNLOADER_FILES_PATH = ROOT_DIRECTORY + INSTADOWNLOADER_DIRECTORY_NAME;
    public final static String INSTADOWNLOADER_STORIES_FILES_DIRECTORY_NAME = "Stories/";
    public final static String INSTADOWNLOADER_PROFILE_PICTURE_FILES_DIRECTORY_NAME = "Profile Pictures/";
    public final static String INSTADOWNLOADER_STORIES_FILES_PATH = INSTADOWNLOADER_FILES_PATH + INSTADOWNLOADER_STORIES_FILES_DIRECTORY_NAME;
    public final static String INSTADOWNLOADER_PROPIC_FILES_PATH = INSTADOWNLOADER_FILES_PATH + INSTADOWNLOADER_PROFILE_PICTURE_FILES_DIRECTORY_NAME;

    public static long INSTADOWNLOADER_SIGNIN_AUTO_SIGNOUT_DAYS_LIMIT = 59;

    public final static String PHOTOEDITOR_DIRECTORY_NAME = "Photo Editor/";
    public final static String PHOTOEDITOR_TEMP_DIRECTORY_NAME = "config-photo-editor/";
    public final static String PHOTOEDITOR_STICKERS_TEMP_STORAGE = TEMP_DIRECTORY_PATH + PHOTOEDITOR_TEMP_DIRECTORY_NAME;
    public final static String PHOTOEDITOR_FILES_STORAGE_PATH = ROOT_DIRECTORY + PHOTOEDITOR_DIRECTORY_NAME;

    public final static String DP_EDITOR_DIRECTORY_NAME = "DP Editor/";
    public final static String DP_EDITOR_FILES_PATH = ROOT_DIRECTORY + DP_EDITOR_DIRECTORY_NAME;
    public final static String DP_EDITOR_FILES_FILENAME_PREFIX = "MyAwesomeDP_";
    public final static String DP_EDITOR_FILES_FILEEXTENSION = ".jpg";

    public final static String FREEHANDCROP_DIRECTORY_NAME = "config-freehand-crop/";
    public final static String FREEHANDCROP_OUTPUT_TEMP = TEMP_DIRECTORY_PATH + FREEHANDCROP_DIRECTORY_NAME;
// delete this folder in sticker list and details method name = deleteTempDataOfFreeHandCrop

    public final static String BROADCASTER_DATABASE_DIRECTORY_NAME = "config-broadcaster/";
    public final static String BROADCASTER_DATABASE_JSON_FILE_LOCATION = TEMP_DIRECTORY_PATH + BROADCASTER_DATABASE_DIRECTORY_NAME;
    public final static String BROADCASTER_DIRECTORY_NAME = "Broadcasts/";
    public final static String BROADCASTER_FILES_PATH = ROOT_DIRECTORY + BROADCASTER_DIRECTORY_NAME;
    public final static String BROADCASTER_DATABASE_JSON_FILE_NAME = "do-not-alter.json";
    public final static String BROADCASTER_TEMP_MESSAGE_ICON_FILENAME = "message_icon.png";
    public final static String BROADCASTER_MESSAGE_ICON_FILE_PATH = TEMP_DIRECTORY_PATH + BROADCASTER_DATABASE_DIRECTORY_NAME + BROADCASTER_TEMP_MESSAGE_ICON_FILENAME;
    public final static String BROADCASTER_UPTODATE_STATUS = "uptodate";
    public final static String BROADCASTER_INPROGRESS_STATUS = "inprogress";
    public final static String BROADCASTER_INCOMPLETE_STATUS = "incomplete";
    public final static String BROADCASTER_YETTOBACKUP_STATUS = "yettobackup";
    //public static long BROADCASTER_ADD_MEDIA_FILES_LIMIT_AT_A_TIME_IN_VIEWFILES = 268999999;  //241MB
    public static long BROADCASTER_ADD_MEDIA_FILES_LIMIT_AT_A_TIME_IN_VIEWFILES = Runtime.getRuntime().maxMemory() - 10000000;  //10mb for buffer

    public final static String TOOLKIT_DIRECTORY_NAME = "config-toolkit/";
    public final static String APP_SETTINGS_RECORDS_JSON_FILE_PATH = TEMP_DIRECTORY_PATH + TOOLKIT_DIRECTORY_NAME;
    public final static String APP_SETTINGS_RECORDS_JSON_FILE_NAME = "do-not-alter.json";


    public final static String VIDEOTRIMMER_DIRECTORY_NAME = "Video Trimmer/";
    public final static String VIDEOTRIMMER_FILES_DIRECTORY_PATH = ROOT_DIRECTORY + VIDEOTRIMMER_DIRECTORY_NAME;
    public final static String VIDEOTRIMMER_TEMP_DIRECTORY_NAME = "config-video-trimmer/";
    public final static String VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH = TEMP_DIRECTORY_PATH + VIDEOTRIMMER_TEMP_DIRECTORY_NAME;


    //For Broadcaster backup drive upload
    public static String CURRENTLY_UPLOADING_BROADCASTERID = "";
    public static boolean isCurrentlyUploading = false;
    public static String BROADCASTER_BACKUP_ROOT_FOLDER_IN_DRIVE = "Broadcasts-Backup";
    public static boolean isUploadCancelled = false;
    //For Broadcaster backup drive upload


    public static boolean isAuthenticationRequiredToDeleteFiles = true;

    //For Confirm to delete
    public static String approachingClassForConfirmToDelete_MEMORY_MANAGER = "memory_manager";
    public static String approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity = "settings_myfiles_auth_settings";
    public static String approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity = "settings_memorymanager_auth_settings";

    public static String approachingClassForConfirmToDelete_MY_FILES = "my_files";
    //For Confirm to delete


    // ACTIVITY LABELS
    public static String STICKER_MAKER_ACTIVITY_LABEL = "Sticker Maker";
    public static String MY_FILES_ACTIVITY_LABEL = "My Files";
    public static String MY_FILES_PHOTOS_ACTIVITY_LABEL = "My Files - Photos";
    public static String MY_FILES_VIDEOS_ACTIVITY_LABEL = "My Files - Videos";
    public static String MY_FILES_GIF_ACTIVITY_LABEL = "My Files - Gif";
    public static String MY_FILES_AUDIO_ACTIVITY_LABEL = "My Files - Audio";
    public static String MY_FILES_STICKERS_ACTIVITY_LABEL = "My Files - Stickers";
    public static String MY_FILES_VOICENOTES_ACTIVITY_LABEL = "My Files - Voicenotes";
    public static String MY_FILES_DOCUMENTS_ACTIVITY_LABEL = "My Files - Documents";
    public static String INSTA_DOWNLOADER_ACTIVITY_LABEL = "Insta Downloader";
    public static String VIDEO_TRIMMER_ACTIVITY_LABEL = "Video Trimmer";
    public static String PHOTO_EDITOR_ACTIVITY_LABEL = "Photo Editor";
    public static String DP_EDITOR_ACTIVITY_LABEL = "DP Editor";
    public static String WHATSAPP_STATUS_ACTIVITY_LABEL = "Status Downloader";
    public static String BROADCASTER_ACTIVITY_LABEL = "Broadcaster";
    public static String MEMORY_MANAGER_ACTIVITY_LABEL = "Memory Manager";
    public static String SETTINGS_ACTIVITY_LABEL = "Settings";
    public static String BROADCASTER_SETTINGS_ACTIVITY_LABEL = "Broadcaster Settings";
    public static String CRASH_REPORT_ACTIVITY_LABEL = "CrashReport";
    public static String HOME_ACTIVITY_LABEL = "HomeActivity";

    //for firebase analytics
    public static String INSTA_DOWNLOADER_POST_DOWNLOAD_BUTTON = "Post Download Btn - Insta Downloader";
    public static String INSTA_DOWNLOADER_STORY_DOWNLOAD_BUTTON = "Story Download Btn - Insta Downloader";
    public static String INTERSITIAL_AD_LOAD = "Interstitial ad - Load";
    public static String INTERSITIAL_AD_SHOW = "Interstitial ad - Show";
    public static String INTERSITIAL_AD_MISSED = "Interstitial ad - Missed";


    //website links
    public static String CRADO_WEBSITE_URL = "https://www.cradoapps.com";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_URL = "https://www.cradoapps.com/toolkit-for-whatsapp";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_BROADCASTER = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=broadcaster";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_INSTADOWNLOADER = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=insta_downloader";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_PHOTOEDITOR = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=photo_editor";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_DP_EDITOR = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=dp_editor";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_MEMORY_MANAGER = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=memory_manager";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_VIDEOTRIMMER = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=video_trimmer";
    public static String CRADO_WHATSAPPTOOLKIT_WEBSITE_STICKER_MAKER = CRADO_WHATSAPPTOOLKIT_WEBSITE_URL + "?tool=sticker_maker";
    public static String CRADO_WHATSAPPTOOLKIT_FAQ_URL = "https://www.cradoapps.com/toolkit-for-whatsapp-faq";
    public static String CRADO_PRIVACY_POLICY_URL = "https://www.cradoapps.com/privacy-policy";
    public static String PLAYSTORE_LINK_PREFIX = "https://play.google.com/store/apps/details?id=";
    public static String CRADO_WHATSAPPTOOLKIT_EMAIL_ADDRESS = "noreply.cradoapps@gmail.com";

    //video links
    public static String CRADO_WHATSAPPTOOLKIT_YOUTUBE_VIDEO_BROADCASTER = "https://youtu.be/gYPawJTsjv4";


    //Share error logs
    public static String ERROR_LOG_SHARE_SUBJECT = "CrashReport- Toolkit for Whatsapp";
    public static String ERROR_LOG_SHARE_BODY =
            "Thanks for helping us to improve and stabilize the application.\n\n" +
                    "Kindly do not expect reply because our bots are not yet trained for that";
    public static String ERROR_LOG_SHARE_EMAIL_ADDRESS = "noreply.cradoapps@gmail.com";


    public static String ERROR_LOG_SHARE_HTML_BODY =
            "<p style=\"font-size:2px\">This is a paragraph.</p>";

    //Quick access
    public static String QUICKACCESS_SHARED_PREF_BOOLEAN_KEY = "isQuickAccessSectionCollapsed";

    public final static String QUICKACCESS_WHATSAPP_STATUS_Activity = WHATSAPP_STATUS_ACTIVITY_LABEL;
    public final static String QUICKACCESS_MY_FILES_Activity = MY_FILES_ACTIVITY_LABEL;
    public final static String QUICKACCESS_BROADCASTER_Activity = BROADCASTER_ACTIVITY_LABEL;
    public final static String QUICKACCESS_INSTA_DOWNLOADER_Activity = INSTA_DOWNLOADER_ACTIVITY_LABEL;
    public final static String QUICKACCESS_DP_EDITOR_Activity = DP_EDITOR_ACTIVITY_LABEL;
    public final static String QUICKACCESS_VIDEO_TRIMMER_Activity = VIDEO_TRIMMER_ACTIVITY_LABEL;
    public final static String QUICKACCESS_PHOTO_EDITOR_Activity = PHOTO_EDITOR_ACTIVITY_LABEL;
    public final static String QUICKACCESS_STICKER_MAKER_Activity = STICKER_MAKER_ACTIVITY_LABEL;
    public final static String QUICKACCESS_MEMORY_MANAGER_Activity = MEMORY_MANAGER_ACTIVITY_LABEL;


    public static boolean isInstantDownload = false;


    //new API for crash report
    public static String apiBaseUrl = "https://toolkit-for-whatsapp-crash-rec.herokuapp.com/";

    public static String get_CrashReportRecord_Url_API_PUT() {
        System.out.println("CrashReportRecord_Url_API_PUT: " + apiBaseUrl + "api/crashreport/record");
        return apiBaseUrl + "api/crashreport/record";
    }
    //new Support for Android 11 24-04-2021


    public static int getSdkVersion() {
        return android.os.Build.VERSION.SDK_INT;
    }

    public static String get_STORAGE_DIRECTORY() {

        String STORAGE_DIRECTORY = "";
        if (getSdkVersion() == 30) {

            if (App.getAppContext() != null) {
                STORAGE_DIRECTORY = App.getAppContext().getExternalFilesDir(COMPANY_NAME).getAbsolutePath() + "/";
            } else {
                STORAGE_DIRECTORY = "/storage/emulated/0/Android/Media/" + BuildConfig.APPLICATION_ID + "/files/";

            }
        } else {
            STORAGE_DIRECTORY = Environment.getExternalStorageDirectory().toString()
                    + "/Android/Media/" +
                    BuildConfig.APPLICATION_ID + "/";
        }

        System.out.println("STORAGE_DIRECTORY: " + STORAGE_DIRECTORY);

        return STORAGE_DIRECTORY;
    }

    public static String get_EXTERNAL_STORAGE_DIRECTORY() {

        String EXTERNAL_STORAGE_DIRECTORY = "";
        if (getSdkVersion() == 30) {

            if (App.getAppContext() != null) {
                EXTERNAL_STORAGE_DIRECTORY = App.getAppContext().getExternalFilesDir(COMPANY_NAME).getAbsolutePath() + "/";
            } else {
                EXTERNAL_STORAGE_DIRECTORY = "/storage/emulated/0/Android/Media/" + BuildConfig.APPLICATION_ID + "/files/";

            }
        } else {
            EXTERNAL_STORAGE_DIRECTORY = Environment.getExternalStorageDirectory().toString();
        }

        System.out.println("EXTERNAL_STORAGE_DIRECTORY: " + EXTERNAL_STORAGE_DIRECTORY);

        return EXTERNAL_STORAGE_DIRECTORY;
    }

    public static String get_COMPANY_ROOT_DIRECTORY() {

        String APP_BASE_STORAGE_PATH = "";
        if (getSdkVersion() == 30) {
            APP_BASE_STORAGE_PATH = getDefaultStoragePathForAndroid11() + "/" + COMPANY_NAME + "/";

        } else {
            APP_BASE_STORAGE_PATH = Environment.getExternalStorageDirectory().toString()
                    + "/Android/Media/" +
                    BuildConfig.APPLICATION_ID + "/" + COMPANY_NAME + "/";
        }
        checkAndCreateDirectory(APP_BASE_STORAGE_PATH);
        System.out.println("APP_BASE_STORAGE_PATH: " + APP_BASE_STORAGE_PATH);

        return APP_BASE_STORAGE_PATH;
    }


    public static String get_COMPANY_TEMP_DIRECTORY() {


        String APP_BASE_STORAGE_PATH = "";
        if (getSdkVersion() == 30) {

            APP_BASE_STORAGE_PATH = getDefaultStoragePathForAndroid11() + "/" + COMPANY_NAME + "/" + COMPANY_TEMP_DIRECTORY_FOLDER_NAME;
//                System.out.println(("App Base Storage:")+APP_BASE_STORAGE_PATH);
//                System.out.println("App base storage exists"+new File(APP_BASE_STORAGE_PATH).exists());

        } else {
            APP_BASE_STORAGE_PATH = Environment.getExternalStorageDirectory().toString()
                    + "/Android/Media/" +
                    BuildConfig.APPLICATION_ID + "/" + COMPANY_TEMP_DIRECTORY_FOLDER_NAME;
        }

        checkAndCreateDirectory(APP_BASE_STORAGE_PATH);
        return APP_BASE_STORAGE_PATH;
    }

    //returns the path of the toolkit files directory inside of media folder
    public static String getDefaultStoragePathForAndroid11() {
        String mediaStorageFilePath = "/storage/emulated/0/Android/media/";
        File dir = new File(mediaStorageFilePath + BuildConfig.APPLICATION_ID);
        if (!dir.exists()) {
            dir.mkdir();
        }
        return dir.getAbsolutePath();
    }

    public static void checkAndCreateDirectory(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            file.mkdirs();
        }
    }


    public static String get_WHATSAPP_CACHE_DIRECTORY_ROOT() {


        String WHATSAPP_CACHE_DIRECTORY_ROOT = "";
        if (getSdkVersion() == 30) {

            WHATSAPP_CACHE_DIRECTORY_ROOT = "/storage/emulated/0/Android/media/com.whatsapp";

        } else {
            WHATSAPP_CACHE_DIRECTORY_ROOT = Environment.getExternalStorageDirectory().toString();
        }


        return WHATSAPP_CACHE_DIRECTORY_ROOT;
    }


    public static String get_WHATSAPP_STATUS_DIRECTORY() {


        String WHATSAPP_STATUS_DIRECTORY = "";
        if (getSdkVersion() == 30) {

            WHATSAPP_STATUS_DIRECTORY = "/storage/emulated/0/Android/media/com.whatsapp/WhatsApp/Media/.Statuses";

        } else {
            WHATSAPP_STATUS_DIRECTORY = Environment.getExternalStorageDirectory().toString() + "/WhatsApp/Media/.Statuses";
        }

        System.out.println("WHATSAPP_STATUS_DIRECTORY: "+WHATSAPP_STATUS_DIRECTORY);

        //checkAndCreateDirectory(WHATSAPP_STATUS_DIRECTORY);
        return WHATSAPP_STATUS_DIRECTORY;
    }

}
