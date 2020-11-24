package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.utils;

import android.util.Log;

import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.models.StoryModel;

import java.util.List;

/**
 * Created by Crado on 04-09-2020.
 */

public enum DataHolder {
    INSTANCE;

    private List<StoryModel> mObjectList;

    public static void setData(final List<StoryModel> objectList) {
        INSTANCE.mObjectList = objectList;
        Log.d("data", "Data is set" + objectList.size());
    }

    public static List<StoryModel> getData() {
        final List<StoryModel> retList = INSTANCE.mObjectList;
        INSTANCE.mObjectList = null;
        Log.d("data", "Data is fetched");
        return retList;
    }
}