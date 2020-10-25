/*
 * Copyright (c) WhatsApp Inc. and its affiliates.
 * All rights reserved.
 *
 * This source code is licensed under the BSD-style license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.drawee.backends.pipeline.Fresco;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.utils.JSON_Engine;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.utils.StickerPacksManager;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;
import com.wang.avi.AVLoadingIndicatorView;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


public class StickerPackListActivity extends AddStickerPackActivity {
    public static final String EXTRA_STICKER_PACK_LIST_DATA = "sticker_pack_list";
    private static final int STICKER_PREVIEW_DISPLAY_LIMIT = 5;
    private LinearLayoutManager packLayoutManager;
    private RecyclerView packRecyclerView;
    private StickerPackListAdapter allStickerPacksListAdapter;
    private WhiteListCheckAsyncTask whiteListCheckAsyncTask;
    public ArrayList<StickerPack> stickerPackList;
    public List<StickerPack> stickerPackList_Async;
    public TextView error_message;
    public boolean JSON_FILE_AVAILABLE = false;
    public Uri imageUri;
    public ContentResolver contentResolver;
    public Context context;
    public TextView create_pack_btn, header_text;
    AVLoadingIndicatorView avi;
    Create_New_Sticker_MODAL_FRAGMENT bottomSheetFragment;
    Typeface customFont, sans_bold, sans_light;


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sg_activity_sticker_pack_list);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);


        Fresco.initialize(this);
        packRecyclerView = findViewById(R.id.sticker_pack_list);
        error_message = findViewById(R.id.error_message);
        create_pack_btn = findViewById(R.id.create_pack_btn);
        bottomSheetFragment = new Create_New_Sticker_MODAL_FRAGMENT();


        contentResolver = this.getContentResolver();
        context = getApplicationContext();
        imageUri = getIntent().getData();
        header_text = findViewById(R.id.header_text);
        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        header_text.setTypeface(customFont);

        sans_bold = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        sans_light = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        create_pack_btn.setTypeface(sans_light);


        if (imageUri != null) {
//            AsyncTask_MainTask asyncTask=new AsyncTask_MainTask();
//            asyncTask.execute();

            try {
                System.out.println("EXECUTING :" + JSON_Engine.getJsonFile_Availability());


                if (JSON_Engine.getJsonFile_Availability()) {

                    String ts = String.valueOf(TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()));
                    ts = "04121997" + ts;
                    //System.out.println("TIME "+ts);

                    File dir = new File(Constants.STICKERS_DIRECTORY_PATH);

                    if (!dir.exists()) {
                        dir.mkdir();
                    }
                    // long identifier=getFolderCount(dir)+1;
                    long identifier = Long.parseLong(ts);                       //new
                    //System.out.println("IDENTIFIER :"+identifier);
                    File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier);
                    if (!file.exists()) {
                        file.mkdir();
                    }
                    //long stickers_count=getFolderCount(file)+1;

                    //new logic
                    String timeStamp = String.valueOf(System.currentTimeMillis());

                    JSON_Engine.addStickerPack(
                            String.valueOf(identifier),
                            Create_New_Sticker_MODAL_FRAGMENT.PACK_NAME,
                            Create_New_Sticker_MODAL_FRAGMENT.CREATOR_NAME,
                            "1", timeStamp + "_tray" + ".png",
                            timeStamp + ".webp");

                    addFileToStickerDirectory(identifier, timeStamp);

                    try {
                        stickerPackList_Async = StickerPacksManager.getStickerPacks(context);
                    } catch (IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    StickerPack stickerPack = null;

                    stickerPack = stickerPackList_Async.get(stickerPackList_Async.size() - 1);


//                    for(int i=0;i<stickerPackList_Async.size();i++)
//                    {
//                        if(stickerPackList_Async.get(i).identifier.equals(identifier))
//                        {
//                            stickerPack=stickerPackList_Async.get(i);
//                            Log.d("FOUND", "onCreate: ");
//                        }
//                    }

                    StickerContentProvider.addStickerToMatcher(stickerPack);


                } else {
                    String ts = String.valueOf(TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()));
                    ts = "04121997" + ts;
                    // System.out.println("TIME "+ts);

                    File dir = new File(Constants.STICKERS_DIRECTORY_PATH);

                    if (!dir.exists()) {
                        dir.mkdir();
                    }
//                    long identifier=getFolderCount(dir)+1;

                    long identifier = Long.parseLong(ts);  //new

                    System.out.println("IDENTIFIER :" + identifier);
                    File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier);
                    if (!file.exists()) {
                        file.mkdir();
                    }
                    // long stickers_count=getFolderCount(file)+1;
                    //new logic
                    String timeStamp = String.valueOf(System.currentTimeMillis());

                    JSON_Engine.createJsonFile(
                            String.valueOf(identifier),
                            Create_New_Sticker_MODAL_FRAGMENT.PACK_NAME,
                            Create_New_Sticker_MODAL_FRAGMENT.CREATOR_NAME,
                            "1",
                            timeStamp + "_tray" + ".png",
                            timeStamp + ".webp");

                    addFileToStickerDirectory(identifier, timeStamp);

                    try {
                        stickerPackList_Async = StickerPacksManager.getStickerPacks(context);
                    } catch (IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    StickerPack stickerPack = null;
//                    for(int i=0;i<stickerPackList_Async.size();i++)
//                    {
//                        if(stickerPackList_Async.get(i).identifier.equals(identifier))
//                        {
//                            stickerPack=stickerPackList_Async.get(i);
//                        }
//                    }
                    stickerPack = stickerPackList_Async.get(stickerPackList_Async.size() - 1);

                    StickerContentProvider.addStickerToMatcher(stickerPack);

                }

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("ERROR :" + "error in fetching file data");
            }


            deleteTempDataOfFreeHandCrop();
            deleteTempDataOfPhotoEditor();

        }

        if (JSON_Engine.getJsonFile_Availability()) {

            String ts = String.valueOf(TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()));
            System.out.println("TIME " + ts); //1591552554
            System.out.println("Updating in Oncreate");
            try {
                stickerPackList_Async = StickerPacksManager.getStickerPacks(context);
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));
            //System.out.println("STICKER_DATA"+stickerPackList_Async.get(0).trayImageFile);
            stickerPackList = (ArrayList<StickerPack>) stickerPackList_Async;
            showStickerPackList(stickerPackList_Async);
        }
//        Uri imageUri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE +
//                "://" + getResources().getResourcePackageName(R.drawable.logo)
//                + '/' + getResources().getResourceTypeName(R.drawable.logo) + '/' + getResources().getResourceEntryName(R.drawable.logo) );

        //  imageUri= Uri.fromFile(new File(Environment.getExternalStorageDirectory()+"/test.png"));
        //  imageUri  = Uri.parse("android.resource://com.sundeep.Rado_Whatsapp_Toolkit/drawable/logo");


//        if(imageUri!=null)
//        {
//                    AsyncTask_MainTask asyncTask=new AsyncTask_MainTask();
//                     asyncTask.execute();
//        }


//        AsyncTask_getPackNames asyncTask=new AsyncTask_getPackNames();
//        asyncTask.execute();

//        try{
//            stickerPackList = getIntent().getParcelableArrayListExtra(EXTRA_STICKER_PACK_LIST_DATA);
//            //showStickerPackList(stickerPackList);
//            if (getSupportActionBar() != null) {
//                getSupportActionBar().setTitle(getResources().getQuantityString(R.plurals.title_activity_sticker_packs_list, stickerPackList.size()));
//            }
//        }catch (Exception e)
//        {
//
//        }


    }

    @Override
    protected void onResume() {
        super.onResume();
        if (JSON_Engine.getJsonFile_Availability() && stickerPackList != null) {
            whiteListCheckAsyncTask = new WhiteListCheckAsyncTask(this);
            whiteListCheckAsyncTask.execute(stickerPackList.toArray(new StickerPack[0]));
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
        if (JSON_Engine.getJsonFile_Availability() && stickerPackList != null) {
            if (whiteListCheckAsyncTask != null && !whiteListCheckAsyncTask.isCancelled()) {
                whiteListCheckAsyncTask.cancel(true);
            }
        }

    }

    public void updateStickerList() {
        if (JSON_Engine.getJsonFile_Availability()) {
            System.out.println("Updating in Oncreate");
            try {
                stickerPackList_Async = StickerPacksManager.getStickerPacks(context);
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));
            //System.out.println("STICKER_DATA"+stickerPackList_Async.get(0).trayImageFile);
            stickerPackList = (ArrayList<StickerPack>) stickerPackList_Async;
            showStickerPackList(stickerPackList_Async);
        }
    }

    private void showStickerPackList(List<StickerPack> stickerPackList) {


        allStickerPacksListAdapter = new StickerPackListAdapter(stickerPackList, onAddButtonClickedListener);
        packRecyclerView.setAdapter(allStickerPacksListAdapter);
        packLayoutManager = new LinearLayoutManager(this);
        packLayoutManager.setOrientation(RecyclerView.VERTICAL);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(
                packRecyclerView.getContext(),
                packLayoutManager.getOrientation()
        );
        packRecyclerView.addItemDecoration(dividerItemDecoration);
        packRecyclerView.setLayoutManager(packLayoutManager);
        packRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(this::recalculateColumnCount);

        setScrollListener();

        if (imageUri != null) {
            try {
                packRecyclerView.smoothScrollToPosition(Objects.requireNonNull(packRecyclerView.getAdapter()).getItemCount() - 1);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }
    }

    private void setScrollListener() {
        packRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
                    create_pack_btn.setVisibility(View.GONE);
                } else {
                    System.out.println("RecyclerView scrolled: scroll down!");
                    create_pack_btn.setVisibility(View.VISIBLE);
                }

                // firstVisibleInListview = currentFirstVisible;

            }
        });
    }


    private final StickerPackListAdapter.OnAddButtonClickedListener onAddButtonClickedListener = pack -> addStickerPackToWhatsApp(pack.identifier, pack.name);


    private void recalculateColumnCount() {
        final int previewSize = getResources().getDimensionPixelSize(R.dimen.sticker_pack_list_item_preview_image_size);
        int firstVisibleItemPosition = packLayoutManager.findFirstVisibleItemPosition();
        StickerPackListItemViewHolder viewHolder = (StickerPackListItemViewHolder) packRecyclerView.findViewHolderForAdapterPosition(firstVisibleItemPosition);
        if (viewHolder != null) {
            final int widthOfImageRow = viewHolder.imageRowView.getMeasuredWidth();
            final int max = Math.max(widthOfImageRow / previewSize, 1);
            int maxNumberOfImagesInARow = Math.min(STICKER_PREVIEW_DISPLAY_LIMIT, max);
            int minMarginBetweenImages = (widthOfImageRow - maxNumberOfImagesInARow * previewSize) / (maxNumberOfImagesInARow - 1);
            allStickerPacksListAdapter.setImageRowSpec(maxNumberOfImagesInARow, minMarginBetweenImages);
        }
    }

    public void goBack(View view) {

//        if(imageUri==null)
//        {
//            super.onBackPressed();
//        }
//        else{
        Intent in = new Intent(StickerPackListActivity.this, HomeActivity.class);
        startActivity(in);
//        }

    }


    static class WhiteListCheckAsyncTask extends AsyncTask<StickerPack, Void, List<StickerPack>> {
        private final WeakReference<StickerPackListActivity> stickerPackListActivityWeakReference;

        WhiteListCheckAsyncTask(StickerPackListActivity stickerPackListActivity) {
            this.stickerPackListActivityWeakReference = new WeakReference<>(stickerPackListActivity);
        }

        @Override
        protected final List<StickerPack> doInBackground(StickerPack... stickerPackArray) {
            final StickerPackListActivity stickerPackListActivity = stickerPackListActivityWeakReference.get();
            if (stickerPackListActivity == null) {
                return Arrays.asList(stickerPackArray);
            }
            for (StickerPack stickerPack : stickerPackArray) {
                stickerPack.setIsWhitelisted(WhitelistCheck.isWhitelisted(stickerPackListActivity, stickerPack.identifier));
            }
            return Arrays.asList(stickerPackArray);
        }

        @Override
        protected void onPostExecute(List<StickerPack> stickerPackList) {
            final StickerPackListActivity stickerPackListActivity = stickerPackListActivityWeakReference.get();
            if (stickerPackListActivity != null) {
                stickerPackListActivity.allStickerPacksListAdapter.setStickerPackList(stickerPackList);
                stickerPackListActivity.allStickerPacksListAdapter.notifyDataSetChanged();
            }
        }
    }


    //MY METHODS

    public void create_New_Sticker_Pack(View view) {
        create_pack_btn.setVisibility(View.GONE);
        bottomSheetFragment.show(getSupportFragmentManager(), bottomSheetFragment.getTag());
    }

//    public  class AsyncTask_MainTask extends AsyncTask<String, String, JSONObject> {
//        @Override
//        protected void onPreExecute() {
//            super.onPreExecute();
//
//        }
//
//        @Override
//        protected JSONObject doInBackground(String... paths) {
//
//            JSONObject obj=null ;
//            try {
//                System.out.println("EXECUTING :"+JSON_Engine.getJsonFile_Availability());
////
//                //     JSON_Engine.createJsonFile("pack1","PACK1","SUNNY","1","file.png");
//                //   JSON_Engine.updateImageVersion("pack1");
//                // obj=new JSONObject(loadJSONFromAsset());
//                //      JSON_Engine.addStickerPack("pack2","PACK2","RAT","1","smile.png");
//
//                //   JSON_Engine.deleteStickerPack("pack2");
//                // System.out.println("DELETE STATUS :"+JSON_Engine.deleteSticker("pack1","file8.png"));
//                // System.out.println("ADD STATUS :"+JSON_Engine.addSticker("pack1","file80.png"));
//
//                if(JSON_Engine.getJsonFile_Availability()){
//
////                    stickerPackList_Async = StickerPacksManager.getStickerPacks(context);
////                    //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));
////                    System.out.println("STICKER_DATA"+stickerPackList_Async.get(0).trayImageFile);
////                    stickerPackList= (ArrayList<StickerPack>) stickerPackList_Async;
////                    showStickerPackList(stickerPackList_Async);
//
//                    File dir=new File(Constants.STICKERS_DIRECTORY_PATH);
//
//                    if(!dir.exists()){
//                        dir.mkdir();
//                    }
//                    long identifier=getFolderCount(dir)+1;
//                    System.out.println("IDENTIFIER :"+identifier);
//                    File file=new File(Constants.STICKERS_DIRECTORY_PATH+identifier);
//                    if(!file.exists()){
//                        file.mkdir();
//                    }
//                    long stickers_count=getFolderCount(file)+1;
//                    JSON_Engine.addStickerPack(String.valueOf(identifier),Create_New_Sticker_MODAL_FRAGMENT.PACK_NAME,Create_New_Sticker_MODAL_FRAGMENT.CREATOR_NAME,"1",stickers_count+"_tray"+".png",stickers_count+"abcd"+".webp");
//                    addFileToStickerDirectory(identifier);
//
//
//
//
//                }
//                else{
//                    File dir=new File(Constants.STICKERS_DIRECTORY_PATH);
//
//                    if(!dir.exists()){
//                        dir.mkdir();
//                    }
//                    long identifier=getFolderCount(dir)+1;
//                    System.out.println("IDENTIFIER :"+identifier);
//                    File file=new File(Constants.STICKERS_DIRECTORY_PATH+identifier);
//                    if(!file.exists()){
//                        file.mkdir();
//                    }
//                    long stickers_count=getFolderCount(file)+1;
//                    JSON_Engine.createJsonFile(String.valueOf(identifier),Create_New_Sticker_MODAL_FRAGMENT.PACK_NAME,Create_New_Sticker_MODAL_FRAGMENT.CREATOR_NAME,"1",stickers_count+"_tray"+".png",stickers_count+"abcd"+".webp");
//                   // JSON_Engine.createJsonFile(String.valueOf(identifier),"test","test","1",stickers_count+".webp");
//                    addFileToStickerDirectory(identifier);
//                }
//
//            } catch (Exception e) {
//                e.printStackTrace();
//                System.out.println("ERROR :"+"error in fetching file data");
//            }
//            return obj;
//        }
//
//
//        @Override
//        protected void onPostExecute(JSONObject resultObj) {
//            super.onPostExecute(resultObj);
//
//            try {
//                if(stickerPackList!=null)
//                {
//                    whiteListCheckAsyncTask = new WhiteListCheckAsyncTask(StickerPackListActivity.this);
//                    whiteListCheckAsyncTask.execute(stickerPackList.toArray(new StickerPack[0]));
//
//                                if (whiteListCheckAsyncTask != null && !whiteListCheckAsyncTask.isCancelled()) {
//                                whiteListCheckAsyncTask.cancel(true);
//                                }
//                }
//
//                if(JSON_Engine.getJsonFile_Availability()){
//                    try {
//                        stickerPackList_Async = StickerPacksManager.getStickerPacks(context);
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                    }
//                    //System.out.println("DATA"+Arrays.deepToString(stickerPackList.toArray()));
//                    System.out.println("InPOSTExecute_STICKER_DATA "+stickerPackList_Async.get(0).trayImageFile);
//                    stickerPackList= (ArrayList<StickerPack>) stickerPackList_Async;
//                    showStickerPackList(stickerPackList_Async);
//                }
//
//
//
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//
//        }
//    }

//    public static void show_createStickerInfo()
//    {
//        error_message.setVisibility(View.GONE);
//    }

    public void addFileToStickerDirectory(long identifier, String timeStamp) throws IOException {
//        File file=new File(Constants.STICKERS_DIRECTORY_PATH+identifier);
//
//        if(!file.exists()){
//            file.mkdir();
//        }

        File dir = new File(Constants.STICKERS_DIRECTORY_PATH + identifier);
        // long stickers_count=getFolderCount(dir)+1;

        File file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier + "/", timeStamp + ".webp");
        System.out.println(file.getAbsolutePath());
        if (!file.exists()) {
            file.createNewFile();
        }

        File tray_file = new File(Constants.STICKERS_DIRECTORY_PATH + identifier + "/", timeStamp + "_tray" + ".png");
        System.out.println(tray_file.getAbsolutePath());
        if (!tray_file.exists()) {
            tray_file.createNewFile();
        }
        StickerPacksManager.createStickerPackTrayIconFile(imageUri, tray_file.getPath(), context);
        StickerPacksManager.createStickerImageFile(imageUri, null, context, Bitmap.CompressFormat.WEBP, file.getPath());
//        OutputStream stream = new FileOutputStream(file);
//        Bitmap bitmap = MediaStore.Images.Media.getBitmap(contentResolver, imageUri);
//        compressImage(bitmap,file);
        //    bitmap.compress(Bitmap.CompressFormat.WEBP, 100, new FileOutputStream(file.getAbsolutePath()));
//
//        Uri uri =imageUri;
//        String uriStr = uri.toString();
//        try {
//            stream.write(uriStr.getBytes());
//        } finally {
//            stream.close();
//        }

    }

    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.PNG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    public static Bitmap compressImage(Bitmap image, File file) throws IOException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.WEBP, 100, baos);//Compression quality, here 100 means no compression, the storage of compressed data to baos
        int options = 90;
        while (baos.toByteArray().length / 1024 > 50) {  //Loop if compressed picture is greater than 400kb, than to compression
            baos.reset();//Reset baos is empty baos
            image.compress(Bitmap.CompressFormat.JPEG, options, baos);//The compression options%, storing the compressed data to the baos
            options -= 10;//Every time reduced by 10
        }
        ByteArrayInputStream isBm = new ByteArrayInputStream(baos.toByteArray());//The storage of compressed data in the baos to ByteArrayInputStream
        Bitmap bitmap = BitmapFactory.decodeStream(isBm, null, null);//The ByteArrayInputStream data generation


        bitmap.compress(Bitmap.CompressFormat.WEBP, 100, new FileOutputStream(file.getAbsolutePath()));
        return bitmap;
    }

//    public static boolean reduceImage(String path, long maxSize) {
//        File img = new File(path);
//        boolean result = false;
//        BitmapFactory.Options options = new BitmapFactory.Options();
//        Bitmap bitmap = null;
//        options.inSampleSize=1;
//        while (img.length()>maxSize) {
//            options.inSampleSize = options.inSampleSize+1;
//            bitmap = BitmapFactory.decodeFile(path, options);
//            img.delete();
//            try
//            {
//                FileOutputStream fos = new FileOutputStream(path);
//                img.compress(path.toLowerCase().endsWith("png")?
//                        Bitmap.CompressFormat.PNG:
//                        Bitmap.CompressFormat.JPEG, 100, fos);
//                fos.close();
//                result = true;
//            }catch (Exception errVar) {
//                errVar.printStackTrace();
//            }
//        };
//        return result;
//    }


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

    @Override
    public void onBackPressed() {
        Intent in = new Intent(StickerPackListActivity.this, HomeActivity.class);
        startActivity(in);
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
