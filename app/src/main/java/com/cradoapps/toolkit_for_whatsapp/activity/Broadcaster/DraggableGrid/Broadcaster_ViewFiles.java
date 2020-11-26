/*
 *    Copyright (C) 2015 Haruki Hasegawa
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcast_Viewer;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DriveBackup.DriveServiceHelper;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DriveBackup.DriveUploadService;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.Utils.ActivityTransitionStyle;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcaster;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.text.DecimalFormat;

//import com.h6ah4i.android.example.advrecyclerview.R;
//import com.h6ah4i.android.example.advrecyclerview.common.data.AbstractDataProvider;
//import com.h6ah4i.android.example.advrecyclerview.common.fragment.ExampleDataProviderFragment;

public class Broadcaster_ViewFiles extends AppCompatActivity {
    private static final String FRAGMENT_TAG_DATA_PROVIDER = "data provider";
    private static final String FRAGMENT_LIST_VIEW = "list view";
    public static String BROADCASTER_ID;
    boolean isoverload=false; //broadcasterv view files add over 240 MB
    public  String overloadSize;
    //public static String BROADCASTER_ID="1595178903268";
    public static DriveServiceHelper driveServiceHelper;

    GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dg_activity_demo);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

//        System.out.println("ID Received: "+BROADCASTER_ID);

        //DraggableGridExampleFragment (UI)
        //DraggableGridExampleAdapter (click)

        Intent intent = getIntent();
        BROADCASTER_ID = intent.getStringExtra("broadcaster_id");





        System.out.println("ID Received$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$: " + BROADCASTER_ID);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(new ExampleDataProviderFragment(BROADCASTER_ID), FRAGMENT_TAG_DATA_PROVIDER)
                    .commit();
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.container, new DraggableGridExampleFragment(), FRAGMENT_LIST_VIEW)
                    .commit();
        }
    }

    public AbstractDataProvider getDataProvider() {
        final Fragment fragment = getSupportFragmentManager().findFragmentByTag(FRAGMENT_TAG_DATA_PROVIDER);
        return ((ExampleDataProviderFragment) fragment).getDataProvider();
    }

    @Override
    protected void onResume() {
        isoverload = Broadcast_Viewer.isoverload;

        if(isoverload){
            overloadSize = Broadcast_Viewer.overloadSize;
            String limit=convertToStringRepresentation(Constants.BROADCASTER_ADD_MEDIA_FILES_LIMIT_AT_A_TIME_IN_VIEWFILES);
            String info= getApplicationContext().getString(R.string.broadcasterViewFilesHeavyLoad, overloadSize, limit);
            new AppNotice(this).showBroadcasterAddFilesLimitReached("Heavy Load",info);
        }
        super.onResume();
    }

    public String convertToStringRepresentation(final long value) {

        long K = 1024;
        final long M = K * K;
        final long G = M * K;
        final long T = G * K;
        final long[] dividers = new long[]{T, G, M, K, 1};
        final String[] units = new String[]{"TB", "GB", "MB", "KB", "B"};
        if (value < 1)
            return "Empty";
        String result = null;
        for (int i = 0; i < dividers.length; i++) {
            final long divider = dividers[i];
            if (value >= divider) {
                result = format(value, divider, units[i]);
                break;
            }
        }

        if (result == null) {
            result = "Empty";
            System.out.println("Error in convertToStringRepresentation");
        }

        return result;
    }

    private String format(final long value,
                          final long divider,
                          final String unit) {
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;


        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
    }

    @Override
    public void onBackPressed() {
//       Intent in =new Intent(getApplicationContext(), Broadcaster.class);
//       startActivity(in);

        try {
            getDataProvider().deleteButtonClicked();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }

        new ActivityTransitionStyle().animateAndMakeTransition(this, Broadcaster.class);
    }


    //1596299230334
    //1596299740434

    // FOR DRIVE


    public void startService() {

        Constants.isUploadCancelled = false;

        try {

            Constants.CURRENTLY_UPLOADING_BROADCASTERID = BROADCASTER_ID;
            Constants.isCurrentlyUploading = true;

            Intent serviceIntent = new Intent(this, DriveUploadService.class);
            ContextCompat.startForegroundService(this, serviceIntent);


        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }
    }

    public void stopService() {

        Constants.isCurrentlyUploading = false;

        System.out.println("UI SERVICE STOPPED$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$  : ");

        Constants.isUploadCancelled = true;

        try {
            Intent serviceIntent = new Intent(this, DriveUploadService.class);
            stopService(serviceIntent);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }
    }


    public void startUpload() {

        try {
            startService();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }


    }


    //FOR DRIVE
}
