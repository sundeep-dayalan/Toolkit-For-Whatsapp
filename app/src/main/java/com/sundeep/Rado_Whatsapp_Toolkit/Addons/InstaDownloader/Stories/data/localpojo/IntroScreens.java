package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.localpojo;

import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;

public class IntroScreens {
    static ArrayList<IntroScreenList> introScreenLists = new ArrayList<>();
    static IntroScreenList screenList;

    public static ArrayList<IntroScreenList> getScreen() {
        screenList = new IntroScreenList("Authenticate with official Instagram", R.drawable.ic_launcher_foreground, "We respect your privacy,we are not storing your password.");
        introScreenLists.add(screenList);
        screenList = new IntroScreenList("Download your favourite posts", R.drawable.ic_launcher_foreground, "InstaSaver let you download Instagram stories,profile picture and many more.");
        introScreenLists.add(screenList);
        screenList = new IntroScreenList("Stories downloader", R.drawable.ic_launcher_foreground, "Download stories of your loved ones");
        introScreenLists.add(screenList);
        return introScreenLists;
    }
}
