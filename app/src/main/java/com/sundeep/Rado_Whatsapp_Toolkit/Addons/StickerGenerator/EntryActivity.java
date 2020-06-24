/*
 * Copyright (c) WhatsApp Inc. and its affiliates.
 * All rights reserved.
 *
 * This source code is licensed under the BSD-style license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.TextView;


import androidx.annotation.Nullable;

import com.facebook.drawee.backends.pipeline.Fresco;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.utils.StickerPacksManager;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class EntryActivity extends BaseActivity {
    private View progressBar;
    private LoadListAsyncTask loadListAsyncTask;
    private List<StickerPack> stickerPackList;
    public static Context context;
    public static   TextView errorMessageTV;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        Fresco.initialize(this);
        setContentView(R.layout.sg_activity_entry);
        Fresco.initialize(this);
        overridePendingTransition(0, 0);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        progressBar = findViewById(R.id.entry_activity_progress);
        progressBar.setVisibility(View.GONE);

        context=getApplicationContext();

        try {
            stickerPackList = StickerPacksManager.getStickerPacks(getApplicationContext());
            //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));
            System.out.println("STICKER_DATA"+stickerPackList.get(0).getTotalSize());
        }
        catch (Exception e)
        {
            System.out.println("ERROR :"+e);
        }


        updateData(stickerPackList);


        loadListAsyncTask = new LoadListAsyncTask(this);
        loadListAsyncTask.execute();
    }

    private void updateData(List<StickerPack> stickerPackList) {
    }

    private void showStickerPack(ArrayList<StickerPack> stickerPackList) {
        progressBar.setVisibility(View.GONE);
        if (stickerPackList.size() >= 1) {
            final Intent intent = new Intent(this, StickerPackListActivity.class);
            intent.putParcelableArrayListExtra(StickerPackListActivity.EXTRA_STICKER_PACK_LIST_DATA, stickerPackList);
            startActivity(intent);
            finish();
            overridePendingTransition(0, 0);
        } else {
//            final Intent intent = new Intent(this, StickerPackDetailsActivity.class);
//            intent.putExtra(StickerPackDetailsActivity.EXTRA_SHOW_UP_BUTTON, false);
//            intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_DATA, stickerPackList.get(0));
//            startActivity(intent);
//            finish();
//            overridePendingTransition(0, 0);
//            StickerPackListActivity.show_createStickerInfo();
//            final Intent intent = new Intent(this, StickerPackListActivity.class);
//            startActivity(intent);

//            Intent intent = new Intent(getApplicationContext(), Create_New.class);
//            startActivity(intent);



        }
    }

    private void showErrorMessage(String errorMessage) {
        progressBar.setVisibility(View.GONE);
        Log.e("EntryActivity", "error fetching sticker packs, " + errorMessage);
         errorMessageTV = findViewById(R.id.error_message);
        errorMessageTV.setText(getString(R.string.error_message, errorMessage));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (loadListAsyncTask != null && !loadListAsyncTask.isCancelled()) {
            loadListAsyncTask.cancel(true);
        }
    }

     class LoadListAsyncTask extends AsyncTask<Void, Void, Pair<String, ArrayList<StickerPack>>> {
        private final WeakReference<EntryActivity> contextWeakReference;

        LoadListAsyncTask(EntryActivity activity) {
            this.contextWeakReference = new WeakReference<>(activity);
        }

        @Override
        protected Pair<String, ArrayList<StickerPack>> doInBackground(Void... voids) {
            ArrayList<StickerPack> stickerPackList;
            try {
                final Context context1 = contextWeakReference.get();
                if (context != null) {
                   // stickerPackList = StickerPackLoader.fetchStickerPacks(context);
                    stickerPackList= (ArrayList<StickerPack>) StickerPacksManager.getStickerPacks(context);
                    if (stickerPackList.size() == 0) {
                        //return new Pair<>("could not find any packs", null);


//                         Intent intent = new Intent(getApplicationContext(), Create_New.class);
//                        startActivity(intent);

                    }
                    for (StickerPack stickerPack : stickerPackList) {
                       // StickerPackValidator.verifyStickerPackValidity(context, stickerPack);
                    }
                    return new Pair<>(null, stickerPackList);
                } else {
                    return new Pair<>("could not fetch sticker packs", null);
                }
            } catch (Exception e) {
                Log.e("EntryActivity", "error fetching sticker packs", e);
                return new Pair<>(e.getMessage(), null);
            }
        }

        @Override
        protected void onPostExecute(Pair<String, ArrayList<StickerPack>> stringListPair) {

            final EntryActivity entryActivity = contextWeakReference.get();
            if (entryActivity != null) {
                if (stringListPair.first != null) {
                    entryActivity.showErrorMessage(stringListPair.first);
                } else {
                    entryActivity.showStickerPack(stringListPair.second);
                }
            }
        }
    }
}
