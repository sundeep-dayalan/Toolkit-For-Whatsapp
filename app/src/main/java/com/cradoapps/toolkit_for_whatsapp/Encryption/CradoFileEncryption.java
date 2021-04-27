package com.cradoapps.toolkit_for_whatsapp.Encryption;

import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.snatik.storage.EncryptConfiguration;
import com.snatik.storage.Storage;

import java.io.File;

public class CradoFileEncryption {

    //https://github.com/sromku/android-storage#security-configuration   REFER THIS

    static Storage storage;

    static String IVX = "cradowatoolkitv1"; // 16 lenght - not secret
    static String SECRET_KEY = "ratsun04121997$$"; // 16 lenght - secret
    static byte[] SALT = "0000111100001111".getBytes(); // random 16 bytes array

    static EncryptConfiguration configuration;

    public static void encrypt(String content, String filePath) {

        try {

            storage = new Storage(App.getAppContext());
            configuration = new EncryptConfiguration.Builder()
                    .setEncryptContent(IVX, SECRET_KEY, SALT)
                    .build();

            storage.setEncryptConfiguration(configuration);

            storage.createFile(filePath, content);

        } catch (Exception e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            System.out.println("filePath: \n" + filePath);
            System.out.println("content: \n" + content);
            System.out.println("Error in encryption: \n" + e);
        }


    }

    public static String decrypt(String filePath) {

        configuration = new EncryptConfiguration.Builder()
                .setEncryptContent(IVX, SECRET_KEY, SALT)
                .build();


        String content = "";

        try {

            storage = new Storage(App.getAppContext());
            storage.setEncryptConfiguration(configuration);

            if(new File(filePath).exists()) {
                content = storage.readTextFile(filePath);
            }

        } catch (Exception e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            System.out.println("filePath: \n" + filePath);
            System.out.println("content: \n" + content);

            System.out.println("Error in decryption: \n" + e);

        }


        return content;

    }
}
