/*
 * Copyright (c) WhatsApp Inc. and its affiliates.
 * All rights reserved.
 *
 * This source code is licensed under the BSD-style license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.FileUtils;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.ImageUtils;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.StickerGenerator_JSON;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.StickerPacksManager;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.whatsapp_toolkit.R;
import com.wang.avi.AVLoadingIndicatorView;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;

import me.grantland.widget.AutofitTextView;

public class StickerPackDetailsActivity extends AddStickerPackActivity {

    /**
     * Do not change below values of below 3 lines as this is also used by WhatsApp
     */
    public static final String EXTRA_STICKER_PACK_ID = "sticker_pack_id";
    public static final String EXTRA_STICKER_PACK_AUTHORITY = "sticker_pack_authority";
    public static final String EXTRA_STICKER_PACK_NAME = "sticker_pack_name";

    public static final String EXTRA_STICKER_PACK_WEBSITE = "sticker_pack_website";
    public static final String EXTRA_STICKER_PACK_EMAIL = "sticker_pack_email";
    public static final String EXTRA_STICKER_PACK_PRIVACY_POLICY = "sticker_pack_privacy_policy";
    public static final String EXTRA_STICKER_PACK_LICENSE_AGREEMENT = "sticker_pack_license_agreement";
    public static final String EXTRA_STICKER_PACK_TRAY_ICON = "sticker_pack_tray_icon";
    public static final String EXTRA_SHOW_UP_BUTTON = "show_up_button";
    public static final String EXTRA_STICKER_PACK_DATA = "sticker_pack";

    private static final int PICK_REQUEST = 53;
    private RecyclerView recyclerView;
    private GridLayoutManager layoutManager;
    private StickerPreviewAdapter stickerPreviewAdapter;
    private int numColumns;
    private StickerPack stickerPack;
    private View divider;
    private WhiteListCheckAsyncTask whiteListCheckAsyncTask;
    Typeface customFont_B, customFont_L, customFont_R;
    TextView packPublisherTextView, packSizeTextView;
    AutofitTextView packNameTextView;
    String IDENTIFIER = "IDENTIFIER";
    public static String identifier_data;
    public List<StickerPack> stickerPackList_Async;
    public Uri imageUri;
    TextView create_sticker_btn;
    CardView createStickerBtnLayout;
    TextView create_sticker_btn_logo, add_to_whatsapp_button_TV, warningNote;
    AVLoadingIndicatorView loading_avi;
    RelativeLayout add_to_whatsapp_button_bg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sg_activity_sticker_pack_details);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        boolean showUpButton = getIntent().getBooleanExtra(EXTRA_SHOW_UP_BUTTON, false);
        stickerPack = getIntent().getParcelableExtra(EXTRA_STICKER_PACK_DATA);
        packNameTextView = findViewById(R.id.pack_name);
        packPublisherTextView = findViewById(R.id.author);
        ImageView packTrayIcon = findViewById(R.id.tray_image);
        packSizeTextView = findViewById(R.id.pack_size);
        create_sticker_btn = findViewById(R.id.create_sticker_btn);
        createStickerBtnLayout = findViewById(R.id.createStickerBtnLayout);
        create_sticker_btn_logo = findViewById(R.id.create_sticker_btn_logo);
        loading_avi = findViewById(R.id.loading_avi);
        loading_avi.setVisibility(View.GONE);
        add_to_whatsapp_button_TV = findViewById(R.id.add_to_whatsapp_button_TV);
        add_to_whatsapp_button_bg = findViewById(R.id.add_to_whatsapp_button_bg);
        add_to_whatsapp_button_bg.setVisibility(View.GONE);

        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        create_sticker_btn.setTypeface(customFont_R);
        add_to_whatsapp_button_TV.setTypeface(customFont_L);
        warningNote = findViewById(R.id.warningNote);
        warningNote.setTypeface(customFont_R);

        packNameTextView.setTypeface(customFont_B);
        packPublisherTextView.setTypeface(customFont_L);
        packSizeTextView.setTypeface(customFont_L);

        identifier_data = getIntent().getStringExtra(IDENTIFIER);
        imageUri = getIntent().getData();
        if (identifier_data != null) {
            Log.d(IDENTIFIER, "onStickerDetails: " + identifier_data);


            try {
                String timeStamp = String.valueOf(System.currentTimeMillis());
                addStickerToJSON(timeStamp);
                addStickerToFILE(imageUri, timeStamp);
                StickerGenerator_JSON.updateImageVersion(identifier_data);
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


            if (StickerGenerator_JSON.getJsonFile_Availability()) {
                System.out.println("Updating in Oncreate");
                try {
                    stickerPackList_Async = StickerPacksManager.getStickerPacks(getApplicationContext());
                } catch (IOException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

                for (int i = 0; i < stickerPackList_Async.size(); i++) {
                    if (stickerPackList_Async.get(i).identifier.equals(identifier_data)) {
                        stickerPack = stickerPackList_Async.get(i);
                    }
                }

                StickerContentProvider.addStickerToMatcher(stickerPack);  //imp method

                if (stickerPack.getStickers().size() >= Constants.STICKER_PACK_STICKERS_COUNT_LIMIT) {
                    Toast.makeText(getApplicationContext(), "Sticker added and limit reached", Toast.LENGTH_SHORT).show();
                    // Toast.makeText(getApplicationContext(),"Sticker added",Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Sticker added", Toast.LENGTH_SHORT).show();
                }

                //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));

            }
        }


        layoutManager = new GridLayoutManager(this, 1);
        recyclerView = findViewById(R.id.sticker_list);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.getViewTreeObserver().addOnGlobalLayoutListener(pageLayoutListener);
        recyclerView.addOnScrollListener(dividerScrollListener);
        divider = findViewById(R.id.divider);


        setRecyclerViewListener();

        if (stickerPack != null) {

            if (stickerPack.getStickers().size() >= 3) {
                //warning.setVisibility(View.GONE);
                warningNote.setVisibility(View.GONE);
//                addButton.setEnabled(true);
//                addButton.setVisibility(View.VISIBLE);
                add_to_whatsapp_button_bg.setVisibility(View.VISIBLE);
            } else {
                // warning.setVisibility(View.VISIBLE);
                warningNote.setVisibility(View.VISIBLE);
                warningNote.setText(R.string.sticker_add_to_pack_warning_msg);
//                addButton.setEnabled(false);
//                addButton.setVisibility(View.INVISIBLE);
                add_to_whatsapp_button_bg.setVisibility(View.GONE);
            }

            if (stickerPreviewAdapter == null) {
                stickerPreviewAdapter = new StickerPreviewAdapter(getLayoutInflater(), R.drawable.sticker_error, getResources().getDimensionPixelSize(R.dimen.sticker_pack_details_image_size), getResources().getDimensionPixelSize(R.dimen.sticker_pack_details_image_padding), stickerPack);
                recyclerView.setAdapter(stickerPreviewAdapter);
            }


            add_to_whatsapp_button_bg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    ClickEffectBouncer.animate(getApplicationContext(),view);

                    if (stickerPack.getStickers().size() >= 3) {
                        addStickerPackToWhatsApp(stickerPack.identifier, stickerPack.name);
                    }

                }
            });

            packNameTextView.setText(stickerPack.name);
            //packPublisherTextView.setText("by "+stickerPack.publisher);
            packPublisherTextView.setText(stickerPack.publisher);
            // packTrayIcon.setImageURI(StickerPackLoader.getStickerAssetUri(stickerPack.identifier, stickerPack.trayImageFile));

            Uri trayUri= ImageUtils.getStickerImageAsset(stickerPack.identifier, stickerPack.trayImageFile);
            if (trayUri!=null) {
                Glide.with(getApplicationContext())
                        .load(trayUri)
                        .circleCrop()
                        .into(packTrayIcon);
            }

            //packTrayIcon.setImageURI(ImageUtils.getStickerImageAsset(stickerPack.identifier, stickerPack.trayImageFile));
            packSizeTextView.setText(FileUtils.getFolderSizeLabel(Constants.STICKERS_DIRECTORY_PATH + stickerPack.identifier));
//            addButton.setOnClickListener(v ->
//                    if(stickerPack.getStickers().size()>=3){
//
//                    }
//                    addStickerPackToWhatsApp(stickerPack.identifier, stickerPack.name)
//            );
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(showUpButton);
                getSupportActionBar().setTitle(showUpButton ? getResources().getString(R.string.title_activity_sticker_pack_details_multiple_pack) : getResources().getQuantityString(R.plurals.title_activity_sticker_packs_list, 1));
            }
        }


        deleteTempDataOfFreeHandCrop();
        deleteTempDataOfPhotoEditor();

        identifier_data = stickerPack.identifier;


        if (stickerPack.getStickers().size() >= Constants.STICKER_PACK_STICKERS_COUNT_LIMIT) {
            createStickerBtnLayout.setVisibility(View.GONE);
        }

    }

    private void setRecyclerViewListener() {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

//                int currentFirstVisible = packLayoutManager.findFirstVisibleItemPosition();
//
//                if(currentFirstVisible > firstVisibleInListview)
//                    System.out.println("RecyclerView scrolled: scroll up!");
//                else
//                    System.out.println("RecyclerView scrolled: scroll down!");

                if (dy > 0) {
                    System.out.println("RecyclerView scrolled: scroll up!");
                    create_sticker_btn.setVisibility(View.GONE);
                } else {
                    System.out.println("RecyclerView scrolled: scroll down!");
                    create_sticker_btn.setVisibility(View.VISIBLE);
                }

                // firstVisibleInListview = currentFirstVisible;

            }
        });
    }

    public void updateDetails() {


        if (StickerGenerator_JSON.getJsonFile_Availability()) {
            System.out.println("Updating in Oncreate");
            try {
                stickerPackList_Async = StickerPacksManager.getStickerPacks(getApplicationContext());
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            for (int i = 0; i < stickerPackList_Async.size(); i++) {
                if (stickerPackList_Async.get(i).identifier.equals(identifier_data)) {
                    stickerPack = stickerPackList_Async.get(i);
                }
            }

            StickerContentProvider.addStickerToMatcher(stickerPack);  //imp method

            //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));

        }


        stickerPreviewAdapter = new StickerPreviewAdapter(getLayoutInflater(), R.drawable.sticker_error, getResources().getDimensionPixelSize(R.dimen.sticker_pack_details_image_size), getResources().getDimensionPixelSize(R.dimen.sticker_pack_details_image_padding), stickerPack);
        recyclerView.setAdapter(stickerPreviewAdapter);

    }

    public void goBack() {
        Intent in = new Intent(StickerPackDetailsActivity.this, StickerPackListActivity.class);
        startActivity(in);
    }

    private void addStickerToJSON(String timeStamp) throws IOException, JSONException {
        File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier_data);
        if (!file.exists()) {
            file.mkdir();
        }
//        long stickers_count=getFolderCount(file)+1;
//        StickerGenerator_JSON.addSticker(identifier_data,stickers_count+".webp");

        //new logic
        //long stickers_count=getFolderCount(file)+1;
        StickerGenerator_JSON.addSticker(identifier_data, timeStamp + ".webp");
    }

    private void addStickerToFILE(Uri imageUri, String timeStamp) throws IOException {

//        File dir=new File(Constants.STICKERS_DIRECTORY_PATH + identifier_data);
//        long stickers_count=getFolderCount(dir)+1;
//        File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier_data +"/", stickers_count+".webp");
//
        //new logic
        File dir = new File(Constants.STICKERS_DIRECTORY_PATH + identifier_data);
        //long stickers_count=getFolderCount(dir)+1;
        File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier_data + "/", timeStamp + ".webp");


        System.out.println(file.getAbsolutePath());
        if (!file.exists()) {
            file.createNewFile();
        }

        StickerPacksManager.createStickerImageFile(imageUri, null, getApplicationContext(), Bitmap.CompressFormat.WEBP, file.getPath());
    }


    private void launchInfoActivity(String publisherWebsite, String publisherEmail, String privacyPolicyWebsite, String licenseAgreementWebsite, String trayIconUriString) {
        Intent intent = new Intent(StickerPackDetailsActivity.this, StickerPackInfoActivity.class);
        intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_ID, stickerPack.identifier);
        intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_WEBSITE, publisherWebsite);
        intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_EMAIL, publisherEmail);
        intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_PRIVACY_POLICY, privacyPolicyWebsite);
        intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_LICENSE_AGREEMENT, licenseAgreementWebsite);
        intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_TRAY_ICON, trayIconUriString);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_info && stickerPack != null) {
            Uri trayIconUri = StickerPackLoader.getStickerAssetUri(stickerPack.identifier, stickerPack.trayImageFile);
            launchInfoActivity(stickerPack.publisherWebsite, stickerPack.publisherEmail, stickerPack.privacyPolicyWebsite, stickerPack.licenseAgreementWebsite, trayIconUri.toString());
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private final ViewTreeObserver.OnGlobalLayoutListener pageLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            setNumColumns(recyclerView.getWidth() / recyclerView.getContext().getResources().getDimensionPixelSize(R.dimen.sticker_pack_details_image_size));
        }
    };

    private void setNumColumns(int numColumns) {
        if (this.numColumns != numColumns) {
            layoutManager.setSpanCount(numColumns);
            this.numColumns = numColumns;
            if (stickerPreviewAdapter != null) {
                stickerPreviewAdapter.notifyDataSetChanged();
            }
        }
    }

    private final RecyclerView.OnScrollListener dividerScrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrollStateChanged(@NonNull final RecyclerView recyclerView, final int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            updateDivider(recyclerView);
        }

        @Override
        public void onScrolled(@NonNull final RecyclerView recyclerView, final int dx, final int dy) {
            super.onScrolled(recyclerView, dx, dy);
            updateDivider(recyclerView);
        }

        private void updateDivider(RecyclerView recyclerView) {
            boolean showDivider = recyclerView.computeVerticalScrollOffset() > 0;
            if (divider != null) {
                divider.setVisibility(showDivider ? View.VISIBLE : View.INVISIBLE);
            }
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        if (stickerPack != null) {
            whiteListCheckAsyncTask = new WhiteListCheckAsyncTask(this);
            whiteListCheckAsyncTask.execute(stickerPack);
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
        if (stickerPack != null) {
            if (whiteListCheckAsyncTask != null && !whiteListCheckAsyncTask.isCancelled()) {
                whiteListCheckAsyncTask.cancel(true);
            }
        }

    }

    private void updateAddUI(Boolean isWhitelisted) {
        if (isWhitelisted) {
            //addButton.setVisibility(View.GONE);
            //alreadyAddedText.setVisibility(View.VISIBLE);
            warningNote.setVisibility(View.VISIBLE);
            warningNote.setText(R.string.sticker_added_msg);
            add_to_whatsapp_button_bg.setVisibility(View.GONE);
        } else {
            //addButton.setVisibility(View.VISIBLE);
            // alreadyAddedText.setVisibility(View.GONE);
            // warningNote.setVisibility(View.VISIBLE);
            // warningNote.setText(R.string.sticker_add_to_pack_warning_msg);
            //add_to_whatsapp_button_bg.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onBackPressed() {
        if (identifier_data == null) {
            super.onBackPressed();
        } else {
            Intent in = new Intent(StickerPackDetailsActivity.this, StickerPackListActivity.class);
            startActivity(in);
        }
    }

    public void goBack(View view) {


        if (identifier_data == null) {
            super.onBackPressed();
        } else {
            Intent in = new Intent(StickerPackDetailsActivity.this, StickerPackListActivity.class);
            startActivity(in);
        }
    }

    @SuppressLint("IntentReset")
    public void addNewSticker(View view) throws IOException, JSONException {

        ClickEffectBouncer.animate(getApplicationContext(),view);
        create_sticker_btn.setVisibility(View.GONE);
        loading_avi.setVisibility(View.VISIBLE);
        create_sticker_btn_logo.setVisibility(View.GONE);
        //createStickerBtnLayout.setVisibility(View.GONE);

        Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        i.setType("image/*");
        //i.putExtra("crop", "true");
        startActivityForResult(i, PICK_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d("CALLED", "result code " + requestCode);
        if (resultCode == RESULT_OK) {

            // createStickerBtnLayout.setVisibility(View.VISIBLE);
            create_sticker_btn.setVisibility(View.VISIBLE);
            loading_avi.setVisibility(View.GONE);
            create_sticker_btn_logo.setVisibility(View.VISIBLE);


            Log.d("IMAGE_PICK_SUCCESS", "result");
            switch (requestCode) {
                case PICK_REQUEST:

                    Bundle bundle = data.getExtras();
                    Bitmap photo = null;
                    if (bundle != null) {
                        photo = bundle.getParcelable("data");
                    }

                    Uri uri = data.getData();
                    Intent in = new Intent(getApplicationContext(), EditMode.class);   //took from photo editor
                    //in.putExtra("URI", getImageUri(getContext(),photo).toString());
                    //   in.setData(getImageUri(getContext(),photo));
                    in.setData(uri);
                    in.putExtra("IDENTIFIER", stickerPack.identifier);
                    startActivity(in);
                    Log.d("IMAGE_SET_SUCCESS", "success");
                    break;
            }
        } else {
            Log.d("IMAGE_PICK_FAILURE", "result");
            //createStickerBtnLayout.setVisibility(View.VISIBLE);

            create_sticker_btn.setVisibility(View.VISIBLE);
            loading_avi.setVisibility(View.GONE);
            create_sticker_btn_logo.setVisibility(View.VISIBLE);
        }
    }

    public static long getFolderCount(File dir) {
        long count = 0;
        File[] files;


        if (!dir.exists()) {
            count = 0;
        } else {
            files = dir.listFiles();
            count = 0;
            if (files != null) {
                for (File file : files) {

                    count++;
                }
            }
        }

        if (count < 0) {
            count = 0;
        }
        return count;
    }

    static class WhiteListCheckAsyncTask extends AsyncTask<StickerPack, Void, Boolean> {
        private final WeakReference<StickerPackDetailsActivity> stickerPackDetailsActivityWeakReference;

        WhiteListCheckAsyncTask(StickerPackDetailsActivity stickerPackListActivity) {
            this.stickerPackDetailsActivityWeakReference = new WeakReference<>(stickerPackListActivity);
        }

        @Override
        protected final Boolean doInBackground(StickerPack... stickerPacks) {
            StickerPack stickerPack = stickerPacks[0];
            final StickerPackDetailsActivity stickerPackDetailsActivity = stickerPackDetailsActivityWeakReference.get();
            if (stickerPackDetailsActivity == null) {
                return false;
            }
            return WhitelistCheck.isWhitelisted(stickerPackDetailsActivity, stickerPack.identifier);
        }

        @Override
        protected void onPostExecute(Boolean isWhitelisted) {
            final StickerPackDetailsActivity stickerPackDetailsActivity = stickerPackDetailsActivityWeakReference.get();
            if (stickerPackDetailsActivity != null) {
                stickerPackDetailsActivity.updateAddUI(isWhitelisted);
            }
        }
    }


    private void deleteTempDataOfFreeHandCrop() {

        File dir = new File(Constants.FREEHANDCROP_OUTPUT_TEMP);
        if (dir.exists()) {
            deleteDirectory(dir);
        }


    }

    public void deleteTempDataOfPhotoEditor() {
        File dir = new File(Constants.PHOTOEDITOR_STICKERS_TEMP_STORAGE);
        if (dir.exists()) {
            deleteDirectory(dir);
        }

    }

    public static void deleteDirectory(File dir) {

        if (dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                File child = new File(dir, children[i]);
                if (child.isDirectory()) {
                    deleteDirectory(child);
                    child.delete();
                } else {
                    child.delete();

                }
            }
            dir.delete();
        }
    }

}
