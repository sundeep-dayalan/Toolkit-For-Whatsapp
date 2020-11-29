package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.SharedPreferences;

import com.google.common.primitives.Ints;
import java.util.Arrays;

import static com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs.PREFS_NAME;


public class QuickAccess {

    final static String[] activiesRecentsNameArray={
            Constants.QUICKACCESS_WHATSAPP_STATUS_Activity,
            Constants.QUICKACCESS_MY_FILES_Activity,
            Constants.QUICKACCESS_BROADCASTER_Activity,
            Constants.QUICKACCESS_INSTA_DOWNLOADER_Activity,
            Constants.QUICKACCESS_PHOTO_EDITOR_Activity,
            Constants.QUICKACCESS_STICKER_MAKER_Activity,
            Constants.QUICKACCESS_DP_EDITOR_Activity,
            Constants.QUICKACCESS_VIDEO_TRIMMER_Activity,
            Constants.QUICKACCESS_MEMORY_MANAGER_Activity
    };

    public static void incrementRecentDataForActivity(String activityKey){
        //get recents count value
        Integer activityVisitCount=getIntegerPreference(activityKey);

        //increment recents count value
        activityVisitCount+=1;

        //set recents count value
        setIntegerPreference(activityVisitCount,activityKey);

        System.out.println("After increment:"+activityKey+":"+activityVisitCount);
    }

    public static String[] calculateRecentsActivity(){
        //get recents count value for all activities
//        String[] activiesRecentsNameArray =;

        int length=activiesRecentsNameArray.length;

        int[] activiesRecentsCountArray=new int[activiesRecentsNameArray.length];
        for(int i=0;i<length;i++){
            activiesRecentsCountArray[i]=getIntegerPreference(activiesRecentsNameArray[i]);
        }

        //sort the values
        for (int i = 0; i < ( length - 1 ); i++) {
            for (int j = 0; j < length - i - 1; j++) {
                if (activiesRecentsCountArray[j] < activiesRecentsCountArray[j+1])
                {
                    int temp = activiesRecentsCountArray[j];
                    activiesRecentsCountArray[j] = activiesRecentsCountArray[j+1];
                    activiesRecentsCountArray[j+1] = temp;

                    String tempString=activiesRecentsNameArray[j];
                    activiesRecentsNameArray[j] = activiesRecentsNameArray[j+1];
                    activiesRecentsNameArray[j+1] = tempString;
                }
            }
        }
        System.out.println("QuickAccess::");
        System.out.println("QuickAccess::");
        System.out.println("QuickAccess::");
        for(int i=0;i<activiesRecentsNameArray.length;i++){
            System.out.println(activiesRecentsNameArray[i]+" : "+activiesRecentsCountArray[i]);
        }

        //return the top four of recents
        int zeroIndex=Ints.indexOf(activiesRecentsCountArray,0);
        if(zeroIndex==0){
            return null;
        }else{
            if( zeroIndex>3 || zeroIndex==-1 ){
                zeroIndex=4;
            }
            return Arrays.copyOfRange(activiesRecentsNameArray, 0, zeroIndex);
        }

    }

    public static boolean setIntegerPreference(int value, String key) {
        SharedPreferences.Editor editor = App.getAppContext().getSharedPreferences(PREFS_NAME, 0).edit();
        editor.putInt(key, value);
        return editor.commit();
    }

    public static Integer getIntegerPreference(String key) {

        return App.getAppContext().getSharedPreferences(PREFS_NAME, 0).getInt(key, 0);
    }
}
