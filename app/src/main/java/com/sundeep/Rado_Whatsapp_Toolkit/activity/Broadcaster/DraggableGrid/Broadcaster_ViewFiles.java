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

package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.ActivityTransitionStyle;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_Backup_BTM_FRGMNT;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DriveBackup.DriveServiceHelper;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DriveBackup.DriveUploadService;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;

import java.util.Collections;

//import com.h6ah4i.android.example.advrecyclerview.R;
//import com.h6ah4i.android.example.advrecyclerview.common.data.AbstractDataProvider;
//import com.h6ah4i.android.example.advrecyclerview.common.fragment.ExampleDataProviderFragment;

public class Broadcaster_ViewFiles extends AppCompatActivity {
    private static final String FRAGMENT_TAG_DATA_PROVIDER = "data provider";
    private static final String FRAGMENT_LIST_VIEW = "list view";
    public static String BROADCASTER_ID;
    //public static String BROADCASTER_ID="1595178903268";
    public static DriveServiceHelper driveServiceHelper;

    GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dg_activity_demo);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));

//        System.out.println("ID Received: "+BROADCASTER_ID);

        //DraggableGridExampleFragment (UI)
        //DraggableGridExampleAdapter (click)

        Intent intent = getIntent();
        BROADCASTER_ID = intent.getStringExtra("broadcaster_id");

       System.out.println("ID Received$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$: "+BROADCASTER_ID);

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
    public void onBackPressed() {
//       Intent in =new Intent(getApplicationContext(), Broadcaster.class);
//       startActivity(in);

        try{
            getDataProvider().deleteButtonClicked();
        }catch (Exception e){
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }

        new ActivityTransitionStyle().animateAndMakeTransition(this, Broadcaster.class);
    }


     //1596299230334
    //1596299740434

    // FOR DRIVE



    public void startService() {

        Constants.isUploadCancelled=false;

        try {

            Constants.CURRENTLY_UPLOADING_BROADCASTERID=BROADCASTER_ID;
            Constants.isCurrentlyUploading=true;

            Intent serviceIntent = new Intent(this, DriveUploadService.class);
            ContextCompat.startForegroundService(this, serviceIntent);



        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }
    }

    public void stopService() {

        Constants.isCurrentlyUploading=false;

        System.out.println("UI SERVICE STOPPED$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$  : ");

        Constants.isUploadCancelled=true;

        try {
            Intent serviceIntent = new Intent(this, DriveUploadService.class);
            stopService(serviceIntent);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }
    }


    public void startUpload(){

        try {
            startService();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }


    }


    //FOR DRIVE
}
