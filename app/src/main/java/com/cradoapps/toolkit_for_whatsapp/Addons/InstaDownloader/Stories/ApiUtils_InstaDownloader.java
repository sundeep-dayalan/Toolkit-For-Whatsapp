package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories;

/**
 * Created by Crado on 04-09-2020.
 */

public class ApiUtils_InstaDownloader {
    public static final String BASE_URL = "https://instagram.com/";

    public static String getUsernameUrl(String username) {
        return BASE_URL + username + "/";
    }
}
