package com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Objects;
import java.util.Random;

public class FileUtils {

    public static String generateRandomIdentifier() {
        String possibilities = "abcdefghijklmnopqrstuvwxyz0123456789";
        Random random = new Random();
        StringBuilder generatedIdentifier = new StringBuilder();
        for (int i = 0; i < Constants.STICKER_PACK_IDENTIFIER_LENGHT; i++) {
            generatedIdentifier.append(possibilities.charAt(random.nextInt(possibilities.length() - 1)));
        }
        return generatedIdentifier.toString();
    }



    static void deleteFolder(String path) {
        File dir = new File(path);
        if (dir.exists()) {
            File[] files = dir.listFiles();
            for (int i = 0; i < files.length; i++) {
                if (files[i].isDirectory()) {
                    deleteFolder(files[i].getPath());
                } else {
                    files[i].delete();
                }
            }
        }
        dir.delete();
    }


//    public static String getImageRealPathFromURI(Context context, Uri contentUri) {
//        Cursor cursor = null;
//        try {
//            String[] proj = {MediaStore.Images.Media.DATA};
//            cursor = context.getContentResolver().query(contentUri, proj, null, null, null);
//            if (cursor != null) {
//                int column_index = Objects.requireNonNull(cursor).getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
//                cursor.moveToFirst();
//                return cursor.getString(column_index);
//            } else {
//                return contentUri.getPath();
//            }
//        } finally {
//            if (cursor != null) {
//                cursor.close();
//            }
//        }
//    }
    //old method

    public static String getImageRealPathFromURI(Context context, Uri contentUri) {
        Cursor cursor = null;
        try {
            String[] proj = {MediaStore.Images.Media.DATA};
            cursor = context.getContentResolver().query(contentUri, proj, null, null, null);
            if (cursor != null) {
                int column_index = Objects.requireNonNull(cursor).getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                cursor.moveToFirst();
                return cursor.getString(column_index);
            } else {
                return contentUri.getPath();
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public static String getFolderSizeLabel(String path) {
        long size = getFolderSize(new File(path)) / 1024; // Get size and convert bytes into Kb.
        if (size >= 1024) {
            return (size / 1024) + " MB";
        } else {
            return size + " KB";
        }
    }

    private static long getFolderSize(File file) {
        long size = 0;
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                size += getFolderSize(child);
            }
        } else {
            size = file.length();
        }
        return size;
    }




}
