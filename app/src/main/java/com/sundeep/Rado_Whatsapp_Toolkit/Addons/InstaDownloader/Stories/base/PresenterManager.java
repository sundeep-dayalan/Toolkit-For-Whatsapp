package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.base;


import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.base.mvp.MvpPresenter;

import java.util.HashMap;


public class PresenterManager {
    private final static HashMap<String, MvpPresenter> presenterPool = new HashMap<>();

    public static void putPresenter(String activityId, MvpPresenter presenter){
        presenterPool.put(activityId,presenter);
    }

    public static <P> P getPresenter(String activityId){
        if (activityId == null) {
            throw new NullPointerException("View id is null");
        }

        P presenter = (P)presenterPool.get(activityId);
        return presenter == null ? null : presenter;
    }

    public static void remove(String activityId){
        if (activityId == null) {
            throw new NullPointerException("View id is null");
        }
        presenterPool.remove(activityId);
    }
}
