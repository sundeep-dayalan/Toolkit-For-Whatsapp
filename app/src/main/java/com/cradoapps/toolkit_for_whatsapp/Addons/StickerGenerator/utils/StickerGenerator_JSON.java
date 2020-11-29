package com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils;

import com.cradoapps.toolkit_for_whatsapp.Encryption.CradoFileEncryption;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.whatsapp_toolkit.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class StickerGenerator_JSON {
    public static FileWriter fileWriter;
    public static File file;
    public static FileReader fileReader;
    public static String FILE_LOCATION = Constants.STICKERS_DATABASE_FILE_LOCATION;
    public static String FILE_NAME = Constants.STICKERS_DATABASE_JSON_FILE_NAME;
    public static String PLAYSTORE_LINK = Constants.PLAYSTORE_LINK_PREFIX + BuildConfig.APPLICATION_ID;
    public static boolean cahce = false;

    public static boolean getJsonFile_Availability() {
        boolean result = true;

        file = new File(FILE_LOCATION + FILE_NAME);
        if (!file.exists()) {
            result = false;
        }

        return result;
    }

//    public static String loadJSONFromAsset() {
//        String json = null;
//        File file = new File(FILE_LOCATION + FILE_NAME);
//        try {
//            InputStream contentsInputStream = new FileInputStream(file);
//            InputStream is = contentsInputStream;
//            int size = is.available();
//            byte[] buffer = new byte[size];
//            is.read(buffer);
//            is.close();
//            json = new String(buffer, "UTF-8");
//        } catch (IOException ex) {
//            ex.printStackTrace();
//            return null;
//        }
//        return json;
//    }


    // Also impact in StickerManager.java (ln: 83)  ************** ********** IMPORTTANT

    public static String loadJSONFromAsset() {

        String json = null;

        try {
            json = CradoFileEncryption.decrypt(FILE_LOCATION + FILE_NAME);

            //Log.d("RESPONSE: ", ""+json);

            System.out.println("RESPONSE:  \n" + json);
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in retrieving encrypted content:  \n" + json);
            ex.printStackTrace();

        }


        return json;
    }

    public static void encryptAndSave(String content) {

        try {
            CradoFileEncryption.encrypt(content, FILE_LOCATION + FILE_NAME);
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encrypting content: \n");
            ex.printStackTrace();

        }


    }

    public static void createJsonFile(String identifier, String packName, String creatorName, String image_version, String tray_image, String image) throws IOException, JSONException {

        File dir = new File(FILE_LOCATION);
        if (!dir.exists()) {
            dir.mkdir();
        }


        file = new File(FILE_LOCATION + FILE_NAME);
        if (!file.exists()) {
            file.createNewFile();
        }


        JSONObject obj = new JSONObject();
        obj.put("android_play_store_link", PLAYSTORE_LINK);
        obj.put("ios_app_store_link", "");

        JSONArray sticker_packs = new JSONArray();
        JSONObject temp_obj = new JSONObject();

        temp_obj.put("identifier", identifier);

        temp_obj.put("name", packName);
        temp_obj.put("publisher", creatorName);
        temp_obj.put("tray_image_file", tray_image);
        temp_obj.put("image_data_version", image_version);
        temp_obj.put("avoid_cache", cahce);
        temp_obj.put("publisher_email", Constants.CRADO_WHATSAPPTOOLKIT_EMAIL_ADDRESS);
        temp_obj.put("publisher_website", Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_URL);
        temp_obj.put("privacy_policy_website", Constants.CRADO_PRIVACY_POLICY_URL);
        temp_obj.put("license_agreement_website", "");

        JSONArray stickers = new JSONArray();
        JSONObject temp_obj1 = new JSONObject();
        temp_obj1.put("image_file", image);

        JSONArray emojis = new JSONArray();
        emojis.put("😄");
        emojis.put("😄");

        temp_obj1.put("emojis", emojis);
        stickers.put(temp_obj1);

        temp_obj.put("stickers", stickers);

        sticker_packs.put(temp_obj);

        obj.put("sticker_packs", sticker_packs);


//        fileWriter = new FileWriter(file.getAbsolutePath());
//        fileWriter.write(obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }

    }

    public static void updateImageVersion(String identifier) throws JSONException, IOException {

        JSONObject Whole_obj = new JSONObject(loadJSONFromAsset());
        int available_Packs_Count = Whole_obj.getJSONArray("sticker_packs").length();
        JSONArray Packs_arr_obj = Whole_obj.getJSONArray("sticker_packs");
        JSONObject arr = null;
        for (int i = 0; i < available_Packs_Count; i++) {
            arr = Packs_arr_obj.getJSONObject(i);
            if (arr.getString("identifier").equals(identifier)) {

                int oldVerison = (int) Integer.parseInt(arr.getString("image_data_version"));
                System.out.println("\nImage Version Changed");
                System.out.println("Image Version: OLD= " + oldVerison);
                int newVersion = oldVerison + 1;
                arr.put("image_data_version", String.valueOf(newVersion));
                System.out.println("Image Version: NEW= " + newVersion + "\n");
            }

        }

//        file = new File(FILE_LOCATION + FILE_NAME);
//
//        fileWriter = new FileWriter(file.getAbsolutePath());
//        fileWriter.write(Whole_obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(Whole_obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }

    }

    public static void addStickerPack(String identifier, String packName, String creatorName, String image_version, String tray_image, String image) throws JSONException, IOException {

        JSONObject Whole_obj = new JSONObject(loadJSONFromAsset());
        JSONArray Packs_arr_obj = Whole_obj.getJSONArray("sticker_packs");

        JSONObject temp_obj = new JSONObject();
        temp_obj.put("identifier", identifier);
        temp_obj.put("name", packName);
        temp_obj.put("publisher", creatorName);
        temp_obj.put("tray_image_file", tray_image);
        temp_obj.put("image_data_version", image_version);
        temp_obj.put("avoid_cache", cahce);
        temp_obj.put("publisher_email", Constants.CRADO_WHATSAPPTOOLKIT_EMAIL_ADDRESS);
        temp_obj.put("publisher_website", Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_URL);
        temp_obj.put("privacy_policy_website", Constants.CRADO_PRIVACY_POLICY_URL);
        temp_obj.put("license_agreement_website", "");

        JSONArray stickers = new JSONArray();
        JSONObject temp_obj1 = new JSONObject();
        temp_obj1.put("image_file", image);

        JSONArray emojis = new JSONArray();
        emojis.put("😄");
        emojis.put("😄");

        temp_obj1.put("emojis", emojis);
        stickers.put(temp_obj1);

        temp_obj.put("stickers", stickers);

        Packs_arr_obj.put(temp_obj);

        Whole_obj.put("sticker_packs", Packs_arr_obj);

//        file = new File(FILE_LOCATION + FILE_NAME);
//
//        fileWriter = new FileWriter(file.getAbsolutePath());
//        Log.d("JSON_DATA", "addStickerPack: " + Whole_obj.toString());
//        fileWriter.write(Whole_obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(Whole_obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }
    }

    public static void deleteStickerPack(String identifier) throws JSONException, IOException {


        try {
            File dir = new File(Constants.STICKERS_DIRECTORY_PATH + identifier);
            deleteDirectory(dir);
        } catch (Exception e) {

        }

        JSONObject Whole_obj = new JSONObject(loadJSONFromAsset());
        int available_Packs_Count = Whole_obj.getJSONArray("sticker_packs").length();
        JSONArray Packs_arr_obj = Whole_obj.getJSONArray("sticker_packs");
        JSONObject arr = null;
        int position = 0;
        boolean found = false;
        for (int i = 0; i < available_Packs_Count; i++) {
            arr = Packs_arr_obj.getJSONObject(i);
            if (arr.getString("identifier").equals(identifier)) {
                found = true;
                position = i;
            }

        }

        if (found)
            Packs_arr_obj.remove(position);

//        file = new File(FILE_LOCATION + FILE_NAME);
//
//        fileWriter = new FileWriter(file.getAbsolutePath());
//        fileWriter.write(Whole_obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(Whole_obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }

    }

    public static boolean addSticker(String identifier, String fileName) throws JSONException, IOException {
        Boolean result = false;
        JSONObject Whole_obj = new JSONObject(loadJSONFromAsset());
        int available_Packs_Count = Whole_obj.getJSONArray("sticker_packs").length();
        JSONArray Packs_arr_obj = Whole_obj.getJSONArray("sticker_packs");
        JSONObject arr = null;
        int position = 0;
        boolean found = false;
        JSONArray stickers_Arr = null;
        for (int i = 0; i < available_Packs_Count; i++) {
            arr = Packs_arr_obj.getJSONObject(i);
            if (arr.getString("identifier").equals(identifier)) {
                stickers_Arr = arr.getJSONArray("stickers");
//                JSONObject new_obj=new JSONObject();
//                new_obj.put("image_file",fileName);
//                new_obj.put("emojis","");
//                stickers_Arr.put(new_obj);
//                found=true;
//                result=true;

                JSONArray stickers = new JSONArray();
                JSONObject temp_obj1 = new JSONObject();
                temp_obj1.put("image_file", fileName);

                JSONArray emojis = new JSONArray();
                emojis.put("😄");
                emojis.put("😄");

                temp_obj1.put("emojis", emojis);
                stickers_Arr.put(temp_obj1);
                found = true;
                result = true;


            }


        }

        if (found) {

            System.out.println("Added " + fileName);
        }

//        file = new File(FILE_LOCATION + FILE_NAME);
//
//        fileWriter = new FileWriter(file.getAbsolutePath());
//        fileWriter.write(Whole_obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(Whole_obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }

        return result;
    }

    public static boolean deleteSticker(String identifier, String fileName) throws JSONException, IOException {

        try {
            File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier + "/" + fileName);
            file.delete();
        } catch (Exception e) {

        }


        Boolean result = false;
        JSONObject Whole_obj = new JSONObject(loadJSONFromAsset());
        int available_Packs_Count = Whole_obj.getJSONArray("sticker_packs").length();
        JSONArray Packs_arr_obj = Whole_obj.getJSONArray("sticker_packs");
        JSONObject arr = null;
        int position = 0;
        boolean found = false;
        JSONArray stickers_Arr = null;
        for (int i = 0; i < available_Packs_Count; i++) {
            arr = Packs_arr_obj.getJSONObject(i);
            if (arr.getString("identifier").equals(identifier)) {
                stickers_Arr = arr.getJSONArray("stickers");
                int available_Stickers_Count = arr.getJSONArray("stickers").length();
                System.out.println("COUNT " + available_Stickers_Count);
                for (int j = 0; j < available_Stickers_Count; j++) {
                    System.out.println("Iteration " + j);
                    JSONObject sticker_Obj = stickers_Arr.getJSONObject(j);
                    if (sticker_Obj.getString("image_file").equals(fileName)) {

                        found = true;
                        position = j;
                        result = true;
                    }
                }


            }

        }

        if (found) {
            stickers_Arr.remove(position);

            System.out.println("Removed " + fileName);
        }

//        file = new File(FILE_LOCATION + FILE_NAME);
//
//        fileWriter = new FileWriter(file.getAbsolutePath());
//        fileWriter.write(Whole_obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(Whole_obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }

        return result;
    }



    public static void deleteDirectory(File dir) {

        if (dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                File child = new File(dir, children[i]);
                if (child.isDirectory()) {
                    deleteDirectory(child);
                    child.delete();
                } else {
                    child.delete();

                }
            }
            dir.delete();
        }
    }

    public static void updateStickerFiles(  ) throws JSONException, IOException {

        JSONObject Whole_obj = new JSONObject(loadJSONFromAsset());
        int available_Packs_Count = Whole_obj.getJSONArray("sticker_packs").length();
        JSONArray Packs_arr_obj = Whole_obj.getJSONArray("sticker_packs");
        JSONObject arr = null;
        int position = 0;
        String currentIdentifier;
        boolean found = false;
        JSONArray stickers_Arr = null;
        for (int i = available_Packs_Count-1; i !=-1; i--) {
            arr = Packs_arr_obj.getJSONObject(i);
            JSONArray stickers=arr.getJSONArray("stickers");

            currentIdentifier=arr.getString("identifier");
            for(int j = stickers.length() - 1; j != -1; j--){
                JSONObject stickerArrObject=stickers.getJSONObject(j);
                String localFileName=stickerArrObject.getString("image_file");
                String path=Constants.STICKERS_DIRECTORY_PATH+currentIdentifier+"/"+localFileName;
                File checkFile=new File(path);
                if( ! checkFile.exists() ){
                    System.out.println("LOCAL FILE NOT FOUND: \n"+path);
                    stickers.remove(j);
                }
            }

            if(stickers.length()==0){
                Packs_arr_obj.remove(i);
            }

        }


//        file = new File(FILE_LOCATION + FILE_NAME);
//
//        fileWriter = new FileWriter(file.getAbsolutePath());
//        fileWriter.write(Whole_obj.toString());
//
//        fileWriter.flush();
//        fileWriter.close();

        try {
            encryptAndSave(Whole_obj.toString());
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());

            System.out.println("Error in encryption \n");
            ex.printStackTrace();

        }

    }


}
