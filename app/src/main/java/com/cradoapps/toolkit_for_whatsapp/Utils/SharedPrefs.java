package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Build;

import com.google.gson.Gson;
import com.cradoapps.whatsapp_toolkit.BuildConfig;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


public class SharedPrefs {
    public static final String PREFS_NAME = Constants.SHARED_PREF_NAME;

    public static final String SUPERSHARE_KEY = "supershare_status";
    public static final String INSTAGRAM_INSTRUCTOR_CLOSE_KEY = "insta_instructor_close_permenently";
    private static final String VERSION_NAME = "1.1";

    private static SharedPreferences pref;

    public static void clearPref(Context c) {
        c.getSharedPreferences(PREFS_NAME, 0).edit().clear().apply();
    }

    public static Map getAllSharePreferences(Context c) {

        SharedPreferences sharedPreferences = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        Map<String, ?> allEntries = sharedPreferences.getAll();

//        Map<String, ?> allEntries = prefA.getAll();
//        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
//            Log.d("map values", entry.getKey() + ": " + entry.getValue().toString());
//        }
        //use to print values

        System.out.println("Printing shared prefs");
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            System.out.println(entry.getKey() + "/" + entry.getValue());
        }

        return allEntries;
    }

    public  static void deleteAllSharedPref(Context c){
        SharedPreferences settings = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        settings.edit().clear().apply();
    }

    public  static void deleteSharedPref(Context c, String key){
        SharedPreferences settings = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = settings.edit();
        editor.remove(key);
        editor.commit();
    }

    public static boolean setStringPreference(Context c, String value, String key) {
        android.content.SharedPreferences.Editor editor = c.getSharedPreferences(PREFS_NAME, 0).edit();
        editor.putString(key, value);

        return editor.commit();
    }

    public static String getStringPreference(Context c, String key) {
        return c.getSharedPreferences(PREFS_NAME, 0).getString(key, VERSION_NAME);
    }

    public static boolean setIntegerPreference(Context c, int value, String key) {
        android.content.SharedPreferences.Editor editor = c.getSharedPreferences(PREFS_NAME, 0).edit();
        editor.putInt(key, value);
        return editor.commit();
    }

    public static boolean setLongPreference(Context c, long value, String key) {
        android.content.SharedPreferences.Editor editor = c.getSharedPreferences(PREFS_NAME, 0).edit();
        editor.putLong(key, value);
        return editor.commit();
    }

    public static Integer getIntegerPreference(Context c, String key) {
        return c.getSharedPreferences(PREFS_NAME, 0).getInt(key, 0);
    }

    public static Boolean setBooleanPreference(Context context, String key, Boolean value) {
        android.content.SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, 0).edit();
        editor.putBoolean(key, value);
        return editor.commit();
    }

    public static Boolean getBooleanPreference(Context context, String key) {
        return context.getSharedPreferences(PREFS_NAME, 0).getBoolean(key, false);
    }

    public static Long getLongPreference(Context context, String key) {
        return context.getSharedPreferences(PREFS_NAME, 0).getLong(key,0);
    }



    public static ArrayList<String> getUsers(Context context) {
        android.content.SharedPreferences settings = context.getSharedPreferences(PREFS_NAME, 0);
        List<String> users;

        if (settings.contains("favedUsers")) {
            String jsonUsers = settings.getString("favedUsers", null);
            Gson gson = new Gson();
            String[] userItems = gson.fromJson(jsonUsers, String[].class);

            users = Arrays.asList(userItems);
            users = new ArrayList<>(users);

            if (!users.isEmpty())
                return (ArrayList<String>) users;
            else
                return null;


        } else
            return null;

    }


    public static boolean containsUser(Context context, String userId) {
        List<String> users = getUsers(context);

        if (users != null && users.contains(userId))
            return true;
        else
            return false;
    }

    public static String createImageFromBitmap(Context context, Bitmap bitmap) {
        String fileName = "myImage";
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
            FileOutputStream fo = context.openFileOutput(fileName, Context.MODE_PRIVATE);
            fo.write(bytes.toByteArray());
            // remember close file output
            fo.close();
        } catch (Exception e) {
            e.printStackTrace();
            fileName = null;
        }
        return fileName;
    }


    public static Boolean saveSuperShareState(Context context, Boolean value) {
        android.content.SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, 0).edit();
        editor.putBoolean(SUPERSHARE_KEY, value);
        return editor.commit();
    }

    public static Boolean getSuperShareState(Context context) {
        return context.getSharedPreferences(PREFS_NAME, 0).getBoolean(SUPERSHARE_KEY, false);
    }

    public static boolean shouldItShowRateUs(Context context) {

        SharedPreferences sharedPref = context.getSharedPreferences(SharedPrefs.PREFS_NAME, Context.MODE_PRIVATE);
        int openedTimes = sharedPref.getInt("opennumber", 5);
        boolean rated = sharedPref.getBoolean("israted", false);
        openedTimes++;
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putInt("opennumber", openedTimes);
        editor.apply();

        System.out.println("openedTimes: "+openedTimes+" rated: "+rated);

        return ((!rated && (openedTimes % 5) == 0));

    }

    public static void neverAskForRatingAgain(Context context) {

        SharedPreferences sharedPref =context.getSharedPreferences(SharedPrefs.PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putBoolean("israted", true);
        editor.apply();


    }


    public static void savePref(String key, Object value) {

        SharedPreferences.Editor editor = getEditor();

        if (value instanceof Boolean) {
            editor.putBoolean(key, (Boolean) value);
        } else if (value instanceof Integer) {
            editor.putInt(key, (Integer) value);
        } else if (value instanceof Float) {
            editor.putFloat(key, (Float) value);
        } else if (value instanceof Long) {
            editor.putLong(key, (Long) value);
        } else if (value instanceof String) {
            editor.putString(key, (String) value);
        } else if (value instanceof Enum) {
            editor.putString(key, value.toString());
        } else if (value != null) {
            throw new RuntimeException("Attempting to save non-primitive preference");
        }

        editor.commit();
    }

    private static SharedPreferences.Editor getEditor() {

        return pref.edit();
    }

    public static void init(Context context) {


        if (pref == null) {

            System.out.println("Shared Pref Initializing.....");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                pref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE | Context.MODE_MULTI_PROCESS);
            } else {
                pref = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        } else {
            throw new RuntimeException("Double init our preference");
        }
    }

    public static boolean shouldItShowIntertitialAd(Context context) {

        SharedPreferences sharedPref = context.getSharedPreferences(SharedPrefs.PREFS_NAME, Context.MODE_PRIVATE);
        int adinterval = sharedPref.getInt("adinterval", 0);
        adinterval++;
        if(adinterval>200){
            adinterval=0;
        }
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putInt("adinterval", adinterval);
        editor.apply();

        System.out.println("adinterval: "+adinterval);

        return ((adinterval % 10) == 6);

    }

}
