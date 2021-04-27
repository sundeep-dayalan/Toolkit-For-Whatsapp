package com.cradoapps.toolkit_for_whatsapp.data;

import android.os.Environment;

import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class FilesData {


    private static final String WHATSAPP_STATUSES_LOCATION = Constants.get_WHATSAPP_STATUS_DIRECTORY();
    private static final String SAVED_FILES_LOCATION = Constants.WHATSAPPSTATUS_DIRECTORY_PATH;
    private static ArrayList<File> whatsAppFilesImages = new ArrayList<>();
    private static ArrayList<File> whatsAppFilesVideos = new ArrayList<>();
    private static ArrayList<File> savedFilesImages = new ArrayList<>();
    private static ArrayList<File> savedFilesVideos = new ArrayList<>();
    private static String recentOrSaved;


    public static void scrapWhatsAppFiles() {

        whatsAppFilesImages.clear();
        whatsAppFilesVideos.clear();

        File[] files;
        File parentDir = new File( WHATSAPP_STATUSES_LOCATION);

//        if (!parentDir.exists())
//            parentDir.mkdirs();


        if(parentDir.exists()){
            files = parentDir.listFiles();

            //new
            Arrays.sort(files, new Comparator() {
                public int compare(Object o1, Object o2) {

                    if (((File) o1).lastModified() > ((File) o2).lastModified()) {
                        return -1;
                    } else if (((File) o1).lastModified() < ((File) o2).lastModified()) {
                        return +1;
                    } else {
                        return 0;
                    }
                }
            });
            //new

            if (files != null) {
                for (File file : files) {

                    if (file.getName().endsWith(".jpg")) {
                        if (!whatsAppFilesImages.contains(file))
                            whatsAppFilesImages.add(file);
                    } else if (file.getName().endsWith(".gif") ||
                            file.getName().endsWith(".mp4")) {

                        if (!whatsAppFilesVideos.contains(file))
                            whatsAppFilesVideos.add(file);

                    }
                }


            }

        }




    }


    public static void scrapSavedFiles() {


        savedFilesImages.clear();

        savedFilesVideos.clear();
        File[] files;
        File parentDir = new File(SAVED_FILES_LOCATION);

//        if (!parentDir.exists())
//            parentDir.mkdirs();

        if (parentDir.exists()){

            files = parentDir.listFiles();
            if (files != null) {
                for (File file : files) {

                    if (file.getName().endsWith(".jpg")) {
                        if (!savedFilesImages.contains(file))
                            savedFilesImages.add(file);
                    } else if (file.getName().endsWith(".gif") ||
                            file.getName().endsWith(".mp4")) {

                        if (!savedFilesVideos.contains(file))
                            savedFilesVideos.add(file);

                    }
                }


            }

        }



    }


    public static ArrayList<File> getSavedFilesImages() {
        return savedFilesImages;
    }


    public static ArrayList<File> getSavedFilesVideos() {
        return savedFilesVideos;
    }


    public static ArrayList<File> getWhatsAppFilesImages() {
        return whatsAppFilesImages;
    }

    public static ArrayList<File> getWhatsAppFilesVideos() {
        return whatsAppFilesVideos;
    }

    public static String getRecentOrSaved() {

        return recentOrSaved;
    }

    public static void setRecentOrSaved(String a) {

        recentOrSaved = a;
    }

    public static String getSavedFilesLocation() {

        System.out.println("getSavedFilesLocation: "+SAVED_FILES_LOCATION);

        return SAVED_FILES_LOCATION;

    }


}



