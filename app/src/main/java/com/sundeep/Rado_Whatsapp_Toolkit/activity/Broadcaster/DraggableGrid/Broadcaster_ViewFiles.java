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

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster;

//import com.h6ah4i.android.example.advrecyclerview.R;
//import com.h6ah4i.android.example.advrecyclerview.common.data.AbstractDataProvider;
//import com.h6ah4i.android.example.advrecyclerview.common.fragment.ExampleDataProviderFragment;

public class Broadcaster_ViewFiles extends AppCompatActivity {
    private static final String FRAGMENT_TAG_DATA_PROVIDER = "data provider";
    private static final String FRAGMENT_LIST_VIEW = "list view";
    public static String BROADCASTER_ID;
    //public static String BROADCASTER_ID="1595178903268";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dg_activity_demo);
//        System.out.println("ID Received: "+BROADCASTER_ID);

        //DraggableGridExampleFragment (UI)
        //DraggableGridExampleAdapter (click)



        Intent intent = getIntent();
        int notificationId=intent.getIntExtra("notification_id",-1);
        NotificationManager manager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        manager.cancel(notificationId);

        BROADCASTER_ID = intent.getStringExtra("broadcaster_id");

        System.out.println("BID:"+BROADCASTER_ID);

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
            e.printStackTrace();
        }

        startActivity(new Intent(this, Broadcaster.class));
        Animatoo.animateSlideRight(this);  //fire the zoom animation
    }
}
