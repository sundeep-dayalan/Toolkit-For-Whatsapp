package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories;

public class ApiUtils {
    public static final String BASE_URL = "https://instagram.com/";

    public static String getUsernameUrl(String username){
        return BASE_URL + username + "/";
    }
}
