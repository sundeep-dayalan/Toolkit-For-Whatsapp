package com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants;

import android.os.Environment;

public class Constants {

  public final static String SHARED_PREF_NAME="crado";

  public final static String COMPANY_NAME="Crado";

  String rootDirectory=Environment.getExternalStorageDirectory() + "/Crado";




    //public final static String STICKERS_DIRECTORY_PATH = Environment.getExternalStorageDirectory() + "/Rado/Stickers/";
  public final static String STICKERS_DIRECTORY_PATH = Environment.getExternalStorageDirectory() + "/Rado/.temp/Stickers/";

  public final static String TEMP_DIRECTORY_PATH = Environment.getExternalStorageDirectory() + "/Rado/.temp";
  //  public final static String STICKERS_CREATED_DIRECTORY_PATH = Environment.getExternalStorageDirectory() + "/stickersCreated/";
    public final static int STICKER_PACK_IDENTIFIER_LENGHT = 20;

  public final static int STICKER_PACK_STICKERS_COUNT_LIMIT = 20;
    public final static String STICKERS_CONTENTS_JSON_FILE=Environment.getExternalStorageDirectory()+"/Rado/.temp/StickerData/";

  public final static String STICKERS_CONTENTS_JSON_FILE_NAME="contents.json";

   // public final static String STICKERS_CONTENTS_JSON_FILE=Environment.getExternalStorageDirectory()+"/Rado/";

  public final static String DOWNLOADED_RECORDS_JSON_FILE=Environment.getExternalStorageDirectory()+"/Rado/.temp/InstaDownloadRecords/";

  public final static String STICKERS_TEMP_STORAGE_IN_EDITOR=Environment.getExternalStorageDirectory()+"/Rado/.temp/PhotoEditor";
  // delete this folder in sticker list and details method name = deleteTempDataOfPhotoEditor

  public final static String PHOTO_EDITOR_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/Photo Editor";
  public final static String DP_EDITOR_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/DP Editor";
  public final static String DP_EDITOR_FILES_FILENAME_SUFFIX="MyAwesomeDP_";
  public final static String DP_EDITOR_FILES_FILEEXTENSION=".jpg";

 // public final static String GRIDVIEW_COMPRESSED_IMAGES_TEMP=Environment.getExternalStorageDirectory()+"/Rado/.temp/gridview_compressed";

  public final static String FREEHANDCROP_OUTPUT_TEMP=Environment.getExternalStorageDirectory()+"/Rado/.temp/FreeHandCrop";
// delete this folder in sticker list and details method name = deleteTempDataOfFreeHandCrop

  public final static String INSTA_DOWNLOADS_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/Insta Downloads/";
 // public final static String INSTA_DOWNLOADS_FILES_PATH_FOR_VIEWFILES=Environment.getExternalStorageDirectory()+"/Rado/Insta Downloads";

  public final static String INSTA_DOWNLOADS_STORIES_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/Insta Downloads/Stories/";

  public final static String INSTA_DOWNLOADS_PROPIC_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/Insta Downloads/Profile Pictures/";


  public final static String RADO_ROOT_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/";

  public final static String BROADCASTER_RECORDS_JSON_FILE=Environment.getExternalStorageDirectory()+"/Rado/.temp/BroadcasterRecords/";

  public final static String BROADCASTER_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/Broadcasts/";

  public final static String APP_SETTINGS_RECORDS_JSON_FILE=Environment.getExternalStorageDirectory()+"/Rado/.temp/Toolkit/";

  public final static String APP_SETTINGS_RECORDS_JSON_FILE_NAME="appconfig.json";

  public final static String BROADCASTER_RECORDS_JSON_FILE_NAME="records.json";

  public final static String VIDEOTRIMMER_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/Video Trimmer/";

  public final static String VIDEOTRIMMER_TEMP_FILES_PATH=Environment.getExternalStorageDirectory()+"/Rado/.temp/VideoTrimmer/";


  public final static String BROADCASTER_MESSAGE_ICON_FILE=Environment.getExternalStorageDirectory()+"/Rado/.temp/BroadcasterRecords/message_icon.png";

  public final static String BROADCASTER_MESSAGE_ICON_FILENAME="message_icon.png";

  public final static String BROADCASTER_UPTODATE_STATUS="uptodate";

  public final static String BROADCASTER_INPROGRESS_STATUS="inprogress";

  public final static String BROADCASTER_INCOMPLETE_STATUS="incomplete";

  public final static String BROADCASTER_YETTOBACKUP_STATUS="yettobackup";

  //for drive

  public static String CURRENTLY_UPLOADING_BROADCASTERID="";

  public static boolean isCurrentlyUploading=false;

  public static String BROADCASTER_BACKUP_ROOT_FOLDER="Broadcasts-Backup";


  public static boolean isUploadCancelled=false;

  //for drive

  public static long INSTAGRAM_SIGNIN_AUTO_SIGNOUT_DAYS_LIMIT=2;

  public static boolean isAuthenticationRequiredToDeleteFiles=true;

  public static String approachingClassForConfirmToDelete_MEMORY_MANAGER="memory_manager";
  public static String approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity="settings_myfiles_auth_settings";
  public static String approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity="settings_memorymanager_auth_settings";




  // ACTIVITY LABELS

  public static String STICKER_EDITOR_ACTIVITY_LABEL="Sticker Editor";
  public static String MY_FILES_ACTIVITY_LABEL="My Files";
  public static String WHATSAPP_STATUS_ACTIVITY_LABEL="WhastApp Status";

  public final static String WHATSAPPSTATUS_DIRECTORY_PATH =  "/Rado/"+WHATSAPP_STATUS_ACTIVITY_LABEL;

  //website links

  public static String CRADO_WEBSITE_URL="https://www.cradoapps.com";
  public static String CRADO_PRIVACY_POLICY_URL="https://www.cradoapps.com/privacy-policy";

}
