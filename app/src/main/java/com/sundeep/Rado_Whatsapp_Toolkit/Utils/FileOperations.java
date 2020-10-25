package com.sundeep.Rado_Whatsapp_Toolkit.Utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.RecentGalleryRefresher;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.data.FilesData;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;

public  class FileOperations {



    public static void deleteAndRefreshFiles(File file) {

        file.delete();
        FilesData.scrapSavedFiles();

    }



    public static void saveAndRefreshFiles(File sourceFile) throws IOException {

        File destFile = new File(Environment.getExternalStorageDirectory().toString()+ FilesData.getSavedFilesLocation(),sourceFile.getName());

       // File destFile = new File(String.valueOf(sourceFile));

        if (!destFile.getParentFile().exists())
            destFile.getParentFile().mkdirs();

        if (!destFile.exists()) {
            destFile.createNewFile();
        }

        FileChannel source = null;
        FileChannel destination = null;

        try {
            source = new FileInputStream(sourceFile).getChannel();
            destination = new FileOutputStream(destFile).getChannel();
            destination.transferFrom(source, 0, source.size());
        }
        catch (Exception e){

            CrashReport.convertAndWriteExceptionToCrashReport(e,App.getAppContext());
        }finally {
            if (source != null) {
                source.close();
            }
            if (destination != null) {
                destination.close();
            }
        }


        try {
            new RecentGalleryRefresher().addToRecents(App.getAppContext(),destFile);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,App.getAppContext());
            e.printStackTrace();
        }

        FilesData.scrapSavedFiles();



    }



    public static  void shareFile(File file, Context c,char type){


        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        Uri uri = Uri.parse(file.getPath());

        if(type == 'i') {

            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            c.startActivity(Intent.createChooser(shareIntent, c.getString(R.string.share_using)));

        }else{

            shareIntent.setType("video/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            c.startActivity(Intent.createChooser(shareIntent,  c.getString(R.string.share_using)));
        }

    }




}
