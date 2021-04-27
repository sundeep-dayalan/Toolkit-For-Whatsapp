package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.cradoapps.toolkit_for_whatsapp.data.FilesData;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileOperations {


    public static void deleteAndRefreshFiles(File file) {

        file.delete();
        FilesData.scrapSavedFiles();

    }


    public static void saveAndRefreshFiles(File sourceFile) throws IOException {

        File destFile = new File(FilesData.getSavedFilesLocation(), sourceFile.getName());

        // File destFile = new File(String.valueOf(sourceFile));

        if (!destFile.getParentFile().exists())
            destFile.getParentFile().mkdirs();

        if (!destFile.exists()) {
            destFile.createNewFile();
        }

        System.out.println("Source File: \n" + sourceFile.getAbsolutePath());
        System.out.println("Preparing to save: \n" + destFile.getAbsolutePath());

        FileChannel source = null;
        FileChannel destination = null;

        try {
            source = new FileInputStream(sourceFile).getChannel();
            destination = new FileOutputStream(destFile).getChannel();
            destination.transferFrom(source, 0, source.size());
        } catch (Exception e) {
            System.out.println("Error in refresh: \n" + e.toString());
            e.printStackTrace();
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
        } finally {
            if (source != null) {
                source.close();
            }
            if (destination != null) {
                destination.close();
            }
        }


        try {
            new RecentGalleryRefresher().addToRecents(App.getAppContext(), destFile);
        } catch (Exception e) {
            System.out.println("Error in refresh: \n" + e.toString());
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }

        FilesData.scrapSavedFiles();


    }

    public static boolean isFilenameValid(String fileName) {
        Pattern p = Pattern.compile("[^A-Za-z0-9_-]");
        Matcher m = p.matcher(fileName.toString().trim());
        boolean isValidFileName = !(m.find());

        return isValidFileName;
    }

    public static void shareFile(File file, Context c, char type) {


        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        Uri uri = Uri.parse(file.getPath());

        if (type == 'i') {

            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            c.startActivity(Intent.createChooser(shareIntent, c.getString(R.string.share_using)));

        } else {

            shareIntent.setType("video/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            c.startActivity(Intent.createChooser(shareIntent, c.getString(R.string.share_using)));
        }

    }


}
