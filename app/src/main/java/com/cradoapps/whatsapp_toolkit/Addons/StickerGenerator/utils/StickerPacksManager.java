package com.cradoapps.whatsapp_toolkit.Addons.StickerGenerator.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;

import com.cradoapps.whatsapp_toolkit.Utils.App;
import com.cradoapps.whatsapp_toolkit.Addons.StickerGenerator.ContentFileParser;
import com.cradoapps.whatsapp_toolkit.Addons.StickerGenerator.Sticker;
import com.cradoapps.whatsapp_toolkit.Addons.StickerGenerator.StickerPack;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.Addons.StickerGenerator.identities.StickerPacksContainer;
import com.google.gson.Gson;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public class StickerPacksManager {

    public static StickerPacksContainer stickerPacksContainer = null;

    public static List<Sticker> saveStickerPackFilesLocally(String identifier, List<Uri> stickersUries, Context context) {
        String stickerPath = Constants.STICKERS_DIRECTORY_PATH + identifier;
        List<Sticker> stickerList = new ArrayList<>();
        File directory = new File(stickerPath);
        if (!directory.exists()) {
            directory.mkdir();
        }
        for (Uri uri : stickersUries) {
            Sticker sticker = new Sticker(FileUtils.generateRandomIdentifier() + ".webp", null);
            stickerList.add(sticker);
            saveStickerFilesLocally(sticker, uri, stickerPath, context);
        }
        return stickerList;
    }

    private static void saveStickerFilesLocally(Sticker sticker, Uri stickerUri, String stickerPath, Context context) {
        createStickerImageFile(stickerUri, Uri.parse(stickerPath + "/" + sticker.imageFileName), context, Bitmap.CompressFormat.WEBP, null);
    }

    public static List<StickerPack> getStickerPacks(Context context) throws IOException {
        List<StickerPack> stickerPackList = new ArrayList<>();

        if (RequestPermissionsHelper.verifyPermissions(context)) {

//            AssetManager am = context.getAssets();
//            InputStream is = am.open("contents.json");

//            File file =new File(Environment.getDataDirectory()+"/contents.json");
//            if(!file.exists())
//            {
//                file.createNewFile();
//            }
//
//            FileUtils.copyInputStreamToFile(inputStream, file);
//            try(OutputStream outputStream = new FileOutputStream(file)){
//                IOUtils.copy(inputStream, outputStream);
//            } catch (FileNotFoundException e) {
//                // handle exception here
//            } catch (IOException e) {
//                // handle exception here
//            }


            // File contentFile = new File(context.getAssets()+"/contents.json");
//            new FileInputStream(contentFile)



            File contentFile = new File(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME);


            // new encryption method
            try {
                InputStream contentsInputStream = new ByteArrayInputStream(StickerGenerator_JSON.loadJSONFromAsset().getBytes());
                stickerPackList = ContentFileParser.parseStickerPacks(contentsInputStream);
            } catch (IOException | IllegalStateException e) {

                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                //throw new RuntimeException("contents.json" + " file has some issues: " + e.getMessage(), e);
                Log.i("Content provider: ", Constants.STICKERS_DATABASE_JSON_FILE_NAME + " file has some issues: " + e.getMessage());
            }

            //OLD Traditional method

            //            try (InputStream contentsInputStream = new FileInputStream(contentFile)) {
//
//                stickerPackList = ContentFileParser.parseStickerPacks(contentsInputStream);
//            } catch (IOException | IllegalStateException e) {
//
//                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
//                //throw new RuntimeException("contents.json" + " file has some issues: " + e.getMessage(), e);
//                Log.i("Content provider: ", Constants.STICKERS_DATABASE_JSON_FILE_NAME + " file has some issues: " + e.getMessage());
//            }
        }
        return stickerPackList;
    }

    public static void saveStickerPacksToJson(StickerPacksContainer container) {
        String json = new Gson().toJson(container);
        try {
            File file = new File(Constants.STICKERS_DATABASE_FILE_LOCATION + Constants.STICKERS_DATABASE_JSON_FILE_NAME);
            Writer output = new BufferedWriter(new FileWriter(file));
            output.write(json);
            output.close();
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }
    }

    public static void createStickerImageFile(Uri sourceUri, Uri uri, Context context, Bitmap.CompressFormat format, String path) {

        String destinationFilename;
        if (path == null) {
            destinationFilename = uri.getPath();
        } else {
            destinationFilename = path;
        }

        try {
            File file = new File(destinationFilename);
            byte[] bitmapdata = ImageUtils.compressImageToBytes(sourceUri, 70, 512, 512, context, format);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bitmapdata);
            fos.flush();
            fos.close();
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
    }

    public static void createStickerPackTrayIconFile(Uri sourceUri, String path, Context context) {
        String destinationFilename = path;
        try {
            File file = new File(destinationFilename);
            byte[] bitmapdata = ImageUtils.compressImageToBytes(sourceUri, 80, 96, 96, context, Bitmap.CompressFormat.PNG);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bitmapdata);
            fos.flush();
            fos.close();
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
    }

    public static void deleteStickerPack(int index) {
        StickerPack pack = stickerPacksContainer.removeStickerPack(index);
        FileUtils.deleteFolder(Constants.STICKERS_DIRECTORY_PATH + pack.identifier);
        saveStickerPacksToJson(stickerPacksContainer);
    }
}