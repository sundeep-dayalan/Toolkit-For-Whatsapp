package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.Manifest;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.menu.MenuAdapter;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;


import com.google.android.material.navigation.NavigationView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.dummy;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.StickerPackListActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.FileUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.MemoryManager.Memory_Manager;
import com.sundeep.Rado_Whatsapp_Toolkit.data.FilesData;
import com.thefinestartist.finestwebview.FinestWebView;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;

import pl.pawelkleczkowski.customgauge.CustomGauge;


public class HomeActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {


    private int pressedButtonId = 0;
    private static final String WHATSAPP_STATUSES_LOCATION = "/WhatsApp/Media/.Statuses";
    private static final String SAVED_FILES_LOCATION =  "/Rado/Saved Stories";
     ArrayList<Integer> whatsAppFilesCount = new ArrayList<>();

    //pressedButtonId = 1 for recent stories
    //pressedButtonId = 2 for saved stories

    static DrawerLayout drawer;
     static TextView recentStoriesCount,savedStoriesCount,filr_manager_TV,memory_manager_TV,total_Media_Size_TV;
    static TextView photos_count_TV,videos_count_TV,stickers_count_TV,voice_count_TV,gif_count_TV,documents_count_TV,audio_count_TV,total_Media_Size_Range_TV;
    static Typeface customFont;

    public static String ROOT_FOLDER="WhatsApp";


    public static String WHATSAPP_MEDIA="/"+ROOT_FOLDER+"/Media";
    public static String WHATSAPP_MEDIA_PHOTOS="/"+ROOT_FOLDER+"/Media/WhatsApp Images";
    public static String WHATSAPP_MEDIA_VIDEOS="/"+ROOT_FOLDER+"/Media/WhatsApp Video";
    public static String WHATSAPP_MEDIA_STICKERS="/"+ROOT_FOLDER+"/Media/WhatsApp Stickers";
    public static String WHATSAPP_MEDIA_VOICE_NOTES="/"+ROOT_FOLDER+"/Media/WhatsApp Voice Notes";
    public static String WHATSAPP_MEDIA_GIF="/"+ROOT_FOLDER+"/Media/WhatsApp Animated Gifs";
    public static String WHATSAPP_MEDIA_DOCUMENTS="/"+ROOT_FOLDER+"/Media/WhatsApp Documents";
    public static String WHATSAPP_MEDIA_AUDIO="/"+ROOT_FOLDER+"/Media/WhatsApp Audio";

    static String TOTAL_MEDIA_SIZE="",TOTAL_STORAGE_SIZE="";
    static Boolean Sent_Photos_Calculated=false,Sent_Videos_Calculated=false,Sent_GIF_Calculated=false,Sent_Audio_Calculated=false,Sent_Documents_Calculated=false;

    static CustomGauge memory_guage;
    static Boolean isBackPressed=false;

    static TextView saved_stories_head,recent_stories_head,video_trimmer_head,saved_TV,whatsapp_tools_TV;
    TextView photo_editor_head_TV,sticker_maker_head_TV,dp_fitter_head_TV,my_files_head,broadcaster_head,whatsapp_essentials_TV;


    TextView insta_download_head,instagram_tools_TV;
    Typeface customFont_B,customFont_L,customFont_M;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.h_activity_home);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);


        try {
            new FileUtils().initializeAppFolders();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            e.printStackTrace();
        }

        updateLayoutReferences();
        whatsapp_tools_TV=findViewById(R.id.whatsapp_tools_TV);
        whatsapp_tools_TV.setTypeface(customFont);
        photo_editor_head_TV=findViewById(R.id.photo_editor_head_TV);
        photo_editor_head_TV.setTypeface(customFont);
        sticker_maker_head_TV=findViewById(R.id.sticker_maker_head_TV);
        sticker_maker_head_TV.setTypeface(customFont);
        dp_fitter_head_TV=findViewById(R.id.dp_fitter_head_TV);
        dp_fitter_head_TV.setTypeface(customFont);
        my_files_head=findViewById(R.id.my_files_head);
        my_files_head.setTypeface(customFont);
        broadcaster_head=findViewById(R.id.broadcaster_head);
        broadcaster_head.setTypeface(customFont);
        whatsapp_essentials_TV=findViewById(R.id.whatsapp_essentials_TV);
        whatsapp_essentials_TV.setTypeface(customFont);

        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L= Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M= Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");

        insta_download_head=findViewById(R.id.insta_download_head);
        insta_download_head.setTypeface(customFont_B);
        instagram_tools_TV=findViewById(R.id.instagram_tools_TV);
        instagram_tools_TV.setTypeface(customFont);

        if(shouldItShowRateUs()){
            showRateUsDialog();

        }

        final SwipeRefreshLayout pullToRefresh = findViewById(R.id.refresh);
        pullToRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

//                try
//                {
//                updatedStoriesSection();
//                //updateFileManager();   //crashes in background
//                updateMemoryManager();
//                memory_guage.setValue(0);
                pullToRefresh.setRefreshing(false);
//
//                }catch (Exception e){
//
//                }
            }
        });

        try
        {
            updatedStoriesSection();
            updateFileManager();
            updateMemoryManager();

        }catch (Exception e){
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());

        }

        try {
            createNecessaryFolders();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            e.printStackTrace();
        }


    }//ON CREATE

    private void createNecessaryFolders() {
        File tempDir=new File(Constants.TEMP_DIRECTORY_PATH);
        if(!tempDir.exists())
        {
            tempDir.mkdir();
        }
    }

    public  void updateLayoutReferences() {
        recentStoriesCount=findViewById(R.id.recent_stories_count);
        savedStoriesCount=findViewById(R.id.saved_stories_count);

        //customFont = Typeface.createFromAsset(getAssets(),  "fonts/googlesans_bold.ttf");
        customFont = Typeface.createFromAsset(getAssets(),  "fonts/GOTHICB.TTF");
        recentStoriesCount.setTypeface(customFont);
        savedStoriesCount.setTypeface(customFont);
        filr_manager_TV=findViewById(R.id.filr_manager_TV);
        filr_manager_TV.setTypeface(customFont);
        memory_manager_TV=findViewById(R.id.memory_manager_TV);
        memory_manager_TV.setTypeface(customFont);

        photos_count_TV=findViewById(R.id.photos_count_TV);
        videos_count_TV=findViewById(R.id.videos_count_TV);
        stickers_count_TV=findViewById(R.id.stickers_count_TV);
        voice_count_TV=findViewById(R.id.voice_notes_count_TV);
        gif_count_TV=findViewById(R.id.gif_count_TV);
        documents_count_TV=findViewById(R.id.documents_count_TV);
        audio_count_TV=findViewById(R.id.audio_count_TV);

        photos_count_TV.setTypeface(customFont);
        videos_count_TV.setTypeface(customFont);
        stickers_count_TV.setTypeface(customFont);
        voice_count_TV.setTypeface(customFont);
        gif_count_TV.setTypeface(customFont);
        documents_count_TV.setTypeface(customFont);
        audio_count_TV.setTypeface(customFont);

        memory_guage=findViewById(R.id.gauge);

        total_Media_Size_TV=findViewById(R.id.total_Media_Size_TV);
        total_Media_Size_TV.setTypeface(customFont);

        total_Media_Size_Range_TV=findViewById(R.id.total_Media_Size_Range_TV);
        total_Media_Size_Range_TV.setTypeface(customFont);

        saved_stories_head=findViewById(R.id.saved_stories_head);
        saved_stories_head.setTypeface(customFont);
        recent_stories_head=findViewById(R.id.recent_stories_head);
        recent_stories_head.setTypeface(customFont);
        video_trimmer_head=findViewById(R.id.video_trimmer_head);
        video_trimmer_head.setTypeface(customFont);

        saved_TV=findViewById(R.id.saved_TV);




        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);





        Toolbar toolbar =  findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);



        drawer =  findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
    }


    public static  void updatedStoriesSection() {
        AsyncTask_RecentStoriesCount getRecentStoriesCount=new AsyncTask_RecentStoriesCount();
        getRecentStoriesCount.execute();
        AsyncTask_SavedStoriesCount  getSavedStoriesCount=new AsyncTask_SavedStoriesCount();
        getSavedStoriesCount.execute();
    }

    public static void updateMemoryManager() {
        getTotalPhoneMemory();

        getWhatsappMediaMemory();
    }

    private static void getWhatsappMediaMemory() {
        AsyncTask_WhatsappMediaStorage asyncTask=new AsyncTask_WhatsappMediaStorage();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA);
    }

    private static void getTotalPhoneMemory() {
        AsyncTask_InternalStorage asyncTask=new AsyncTask_InternalStorage();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString());
    }

    public static void updateFileManager() {

        try {
            getPhotosCount();
            getVideosCount();
            getStickersCount();
            getVoiceCount();
            getGIFCount();
            getDocumentsCount();
            getAudioCount();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,App.getAppContext());
            e.printStackTrace();
        }
    }

    private static void getAudioCount() {
        AsyncTaskAudio asyncTask=new AsyncTaskAudio();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_AUDIO);
    }

    private static void getDocumentsCount() {
        AsyncTaskDocuments asyncTask=new AsyncTaskDocuments();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_DOCUMENTS);
    }

    private static void getGIFCount() {
        AsyncTaskGIF asyncTask=new AsyncTaskGIF();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_GIF);
    }

    private static void getVoiceCount() {
        AsyncTaskVoice asyncTask=new AsyncTaskVoice();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VOICE_NOTES);
    }

    private static void getStickersCount() {
        AsyncTaskStickers asyncTask=new AsyncTaskStickers();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_STICKERS);
    }

    private static void getVideosCount() {
        AsyncTaskVideos asyncTask=new AsyncTaskVideos();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VIDEOS);
    }

    private static void getPhotosCount() {

        AsyncTaskPhotos asyncTask=new AsyncTaskPhotos();
        asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_PHOTOS);
    }

    public void open_Photos(View view) {
//        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_PHOTOS); // a directory
//        intent.setDataAndType(uri,"*/*");
//        startActivity(Intent.createChooser(intent, "Open Whatsapp Photos"));

        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","PHOTOS");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_PHOTOS);
        startActivity(in);
    }

    public void open_Videos(View view) {

        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","VIDEOS");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VIDEOS);
        startActivity(in);
    }

    public void open_Stickers(View view) {

        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","STICKERS");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_STICKERS);
        startActivity(in);
    }

    public void open_VoiceNotes(View view) {
//
        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","VOICE NOTES");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VOICE_NOTES);
        startActivity(in);

//                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VOICE_NOTES); // a directory
//        intent.setDataAndType(uri,"*/*");
//        startActivity(Intent.createChooser(intent, "Open Whatsapp Voice notes"));
    }

    public void open_GIF(View view) {

        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","GIF");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_GIF);
        startActivity(in);
    }

    public void open_Audio(View view) {

        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","AUDIO");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_AUDIO);
        startActivity(in);
    }

    public void open_Documents(View view) {

        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","DOCUMENTS");
        in.putExtra("path",Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_DOCUMENTS);
        startActivity(in);
    }

    public void openFileManager_Videos(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VIDEOS); // a directory
        intent.setDataAndType(uri,"*/*");
        startActivity(Intent.createChooser(intent, "Open Whatsapp Videos"));
    }

    public void openFileManager_Stickers(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_STICKERS); // a directory
        intent.setDataAndType(uri,"*/*");
        startActivity(Intent.createChooser(intent, "Open Whatsapp Stickers"));
    }

    public void openFileManager_Voice(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VOICE_NOTES); // a directory
        intent.setDataAndType(uri,"*/*");
        startActivity(Intent.createChooser(intent, "Open Whatsapp Voice Notes"));
    }

    public void openFileManager_GIF(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_GIF); // a directory
        intent.setDataAndType(uri,"*/*");
        startActivity(Intent.createChooser(intent, "Open Whatsapp GIF"));
    }

    public void openFileManager_Audio(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_AUDIO); // a directory
        intent.setDataAndType(uri,"*/*");
        startActivity(Intent.createChooser(intent, "Open Whatsapp Audio"));
    }

    public void openFileManager_Documents(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_DOCUMENTS); // a directory
        intent.setDataAndType(uri,"*/*");
        startActivity(Intent.createChooser(intent, "Open Whatsapp Documents"));
    }

    public void goToMemoryManager(View view) {
        Intent intent = new Intent(HomeActivity.this, Memory_Manager.class);
        /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ActivityOptionsCompat options = ActivityOptionsCompat.
                    makeSceneTransitionAnimation(this, memory_guage, "gauge_transition");
            startActivity(intent, options.toBundle());
        }
        else {
            startActivity(intent);
        }*/

        startActivity(intent);
    }

    public void openPhotoEditor(View view) {
        Intent intent = new Intent(HomeActivity.this, EditImageActivity.class);
        startActivity(intent);
    }

    public void openStickerMaker(View view) {
        Intent intent = new Intent(HomeActivity.this, StickerPackListActivity.class);
        startActivity(intent);
    }

    public void openDP_Editor(View view) {
        Intent intent = new Intent(HomeActivity.this, Dp_Editor.class);
        startActivity(intent);
    }

    public void goToInstaDownloader(View view) {
//        Intent intent = new Intent(HomeActivity.this, Insta_Downloader.class);
//        startActivity(intent);

        Intent intent = new Intent(HomeActivity.this, Insta_Downloader.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ActivityOptionsCompat options = ActivityOptionsCompat.
                    makeSceneTransitionAnimation(this, memory_guage, "insta_transition");
            startActivity(intent, options.toBundle());
        }
        else {
            startActivity(intent);
        }

    }

    public void openBroadcaster(View view) {
        Intent intent = new Intent(HomeActivity.this, Broadcaster.class);
        startActivity(intent);
    }

    public void dummy(View view) {
        Intent intent = new Intent(HomeActivity.this, dummy.class);
        startActivity(intent);
    }


    private static class AsyncTaskPhotos extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            photos_count_TV.setTextSize(10);
            photos_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


                if(!Sent_Photos_Calculated){
                    AsyncTaskPhotos asyncTask=new AsyncTaskPhotos();
                    asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_PHOTOS+"/Sent");
                    Sent_Photos_Calculated=true;

                    photos_count_TV.setTextSize(14);
                    photos_count_TV.setText(String.valueOf(aLong));
                }
                else{
                    try {
                        Long total=Long.valueOf(photos_count_TV.getText().toString())+aLong;
                        photos_count_TV.setText(String.valueOf(total-2));
                        Sent_Photos_Calculated=false;
                    } catch (NumberFormatException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }
                }
        }
    }

    private static class AsyncTaskVideos extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            videos_count_TV.setTextSize(10);
            videos_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            if(!Sent_Videos_Calculated){
                AsyncTaskVideos asyncTask=new AsyncTaskVideos();
                asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_VIDEOS+"/Sent");
                Sent_Videos_Calculated=true;

                videos_count_TV.setTextSize(14);
                videos_count_TV.setText(String.valueOf(aLong));
            }
            else{
                Long total=Long.valueOf(videos_count_TV.getText().toString())+aLong;
                videos_count_TV.setText(String.valueOf(total-2));
                Sent_Videos_Calculated=false;
            }
        }
    }

    private static class AsyncTaskStickers extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            stickers_count_TV.setTextSize(10);
            stickers_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            stickers_count_TV.setTextSize(14);
            stickers_count_TV.setText(String.valueOf(aLong));
        }
    }

    private static class AsyncTaskGIF extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            gif_count_TV.setTextSize(10);
            gif_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            if(!Sent_GIF_Calculated){
                AsyncTaskGIF asyncTask=new AsyncTaskGIF();
                asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_GIF+"/Sent");
                Sent_GIF_Calculated=true;

                gif_count_TV.setTextSize(14);
                gif_count_TV.setText(String.valueOf(aLong));
            }
            else{
                Long total=Long.valueOf(gif_count_TV.getText().toString())+aLong;
                gif_count_TV.setText(String.valueOf(total-2));
                Sent_GIF_Calculated=false;
            }
        }
    }

    private static class AsyncTaskVoice extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            voice_count_TV.setTextSize(10);
            voice_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            voice_count_TV.setTextSize(14);
            voice_count_TV.setText(String.valueOf(aLong));
        }
    }

    private static class AsyncTaskDocuments extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            documents_count_TV.setTextSize(10);
            documents_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            if(!Sent_Documents_Calculated){
                AsyncTaskDocuments asyncTask=new AsyncTaskDocuments();
                asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_DOCUMENTS+"/Sent");
                Sent_Documents_Calculated=true;

                documents_count_TV.setTextSize(14);
                documents_count_TV.setText(String.valueOf(aLong));
            }
            else{
                Long total=Long.valueOf(documents_count_TV.getText().toString())+aLong;
                documents_count_TV.setText(String.valueOf(total-2));
                Sent_Documents_Calculated=false;
            }
        }
    }

    private static class AsyncTaskAudio extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            audio_count_TV.setTextSize(10);
            audio_count_TV.setText("Calculating");
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file=new File(paths[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            if(!Sent_Audio_Calculated){
                AsyncTaskAudio asyncTask=new AsyncTaskAudio();
                asyncTask.execute(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_AUDIO+"/Sent");
                Sent_Audio_Calculated=true;

                audio_count_TV.setTextSize(14);
                audio_count_TV.setText(String.valueOf(aLong));
            }
            else{
                Long total=Long.valueOf(audio_count_TV.getText().toString())+aLong;
                audio_count_TV.setText(String.valueOf(total-2));
                Sent_Audio_Calculated=false;
            }
        }
    }

    private static class AsyncTask_WhatsappMediaStorage extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

                        File file=new File(paths[0]);
            return getFolderSize(file);

//                File path = file;
//                StatFs stat = new StatFs(path.getPath());
//                long blockSize = stat.getBlockSizeLong();
//                long totalBlocks = stat.getBlockCountLong();
//            Log.d("SIZE1", " "+totalBlocks);
//            Log.d("SIZE2", " "+formatSizeWithoutCommosAndSuffix(totalBlocks * blockSize));
//                return Long.parseLong(formatSizeWithoutCommosAndSuffix(totalBlocks * blockSize).replaceAll(",",""));
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
//            memory_guage.setStartValue(0);
//          memory_guage.setValue(aLong.intValue());

            int size= (int)KBToMB(aLong);
            memory_guage.setValue(size);
            total_Media_Size_TV.setText(convertToStringRepresentation(aLong));
            TOTAL_MEDIA_SIZE=convertToStringRepresentation(aLong);
            total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE+"/"+TOTAL_STORAGE_SIZE);
            Log.d("TOTAL_MEDIA_SIZE", "Size: "+size);
        }
    }

    private static class AsyncTask_InternalStorage extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            File path = Environment.getDataDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSize();
            long totalBlocks = stat.getBlockCount();
            return totalBlocks * blockSize;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            memory_guage.setStartValue(0);
          //memory_guage.setEndValue(aLong.intValue());

            int size= (int)KBToMB(aLong);
            memory_guage.setEndValue(size);

            TOTAL_STORAGE_SIZE=convertToStringRepresentation(aLong);
            total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE+"/"+TOTAL_STORAGE_SIZE);

            Log.d("TOTAL_STORAGE_SIZE", "Size: "+size);
        }
    }



    private static final long  MB = 1024L * 1024L;

    public static long KBToMB(long KB)
    {
        return KB / MB;
    }

    public static String formatSize(long size) {
        String suffix = null;

        if (size >= 1024) {
            suffix = "KB";
            size /= 1024;
            if (size >= 1024) {
                suffix = "MB";
                size /= 1024;
            }
        }

        StringBuilder resultBuffer = new StringBuilder(Long.toString(size));

        int commaOffset = resultBuffer.length() - 3;
        while (commaOffset > 0) {
            resultBuffer.insert(commaOffset, ',');
            commaOffset -= 3;
        }

        if (suffix != null) resultBuffer.append(suffix);
        return resultBuffer.toString();
    }

    public static String getReadableSize(long size) {
        if(size <= 0) return "0";
        final String[] units = new String[] { "B", "KB", "MB", "GB", "TB" };
        int digitGroups = (int) (Math.log10(size)/Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size/Math.pow(1024, digitGroups))
                + " " + units[digitGroups];
    }

    public static String convertToStringRepresentation(final long value){

         long K = 1024;
         final long M = K * K;
        final long G = M * K;
         final long T = G * K;
        final long[] dividers = new long[] { T, G, M, K, 1 };
        final String[] units = new String[] { "TB", "GB", "MB", "KB", "B" };
        if(value < 1)
            return "Empty";
        String result = null;
        for(int i = 0; i < dividers.length; i++){
            final long divider = dividers[i];
            if(value >= divider){
                result = format(value, divider, units[i]);
                break;
            }
        }
        return result;
    }

    private static String format(final long value,
                                 final long divider,
                                 final String unit){
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;
        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
    }

    public static long getFolderCount(File dir) {
        long count = 0;
        File[] files;


        if (!dir.exists())
        {
            count = 0;
        }
        else{
            files = dir.listFiles();
            count=0;
            if (files != null) {
                for (File file : files) {

                    count++;
                }
            }
        }
        return count;
    }

    public static long getFolderSize(File dir) {
        long size = 0;


        if(dir.exists())
        {
            for (File file : dir.listFiles()) {
                if (file.isFile()) {
                   // System.out.println(file.getName() + " " + file.length());
                    size += file.length();
                }
                else
                    size += getFolderSize(file);
            }
        }
        else{
            size=0;

        }


        return size;
    }



    private static void getSavedStoriesCount() {
        File[] files;
        File parentDir = new File(Environment.getExternalStorageDirectory().toString()+SAVED_FILES_LOCATION);

        if (!parentDir.exists())
            parentDir.mkdirs();
        files = parentDir.listFiles();

        int count=0;
        if (files != null) {
            for (File file : files) {

                count++;
            }


        }


        if(count==0)
        {
            savedStoriesCount.setTextSize(12);
            savedStoriesCount.setText("No status found");
        }else
        {
            savedStoriesCount.setTextSize(25);
            savedStoriesCount.setText(count+"");
        }
    }

    public static void setMargins (View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }

    private static class AsyncTask_RecentStoriesCount extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

          getRecentStoriesCount();
          return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }
    private static class AsyncTask_SavedStoriesCount extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            getSavedStoriesCount();

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }

    private static void getRecentStoriesCount() {

        File[] files=null;
        File parentDir = new File(Environment.getExternalStorageDirectory().toString()+WHATSAPP_STATUSES_LOCATION);

        if (!parentDir.exists())
            parentDir.mkdirs();


        files = parentDir.listFiles();

        int count=0;
        if (files != null) {
            for (File file : files) {

                count++;
            }


        }

        if(count>30)
        {


            try {
                recentStoriesCount.setTextSize(25);
                recentStoriesCount.setText(count-5+"+");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if(count!=0)
        {
            recentStoriesCount.setTextSize(25);
            recentStoriesCount.setText(count+"+");

            //fix this error

//            Caused by: android.view.ViewRootImpl$CalledFromWrongThreadException: Only the original thread that created a view hierarchy can touch its views.
//                at android.view.ViewRootImpl.checkThread(ViewRootImpl.java:8006)
//            at android.view.ViewRootImpl.requestLayout(ViewRootImpl.java:1253)
//            at android.view.View.requestLayout(View.java:23380)
//            at android.view.View.requestLayout(View.java:23380)
//            at android.view.View.requestLayout(View.java:23380)
//            at android.view.View.requestLayout(View.java:23380)
//            at android.view.View.requestLayout(View.java:23380)
//            at android.view.View.requestLayout(View.java:23380)

        }
        else if(count==0)
        {
            recentStoriesCount.setTextSize(12);
            recentStoriesCount.setText("No recent Stories");
        }


        //Toast.makeText(HomeActivity.this,count+"",Toast.LENGTH_LONG).show();
    }


    @Override
    public void onBackPressed() {
        DrawerLayout drawer =  findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            if(!isBackPressed)
            {
                isBackPressed=true;
            }
            else
            {
                System.exit(0);
            }
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
         getMenuInflater().inflate(R.menu.menu_action_bar,menu);
         return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();
        switch(id){

            case R.id.share_actionbar:
                shareApp();
                break;
                }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.nav_crado) {

            new FinestWebView.Builder(this).show(Constants.CRADO_WEBSITE_URL);

        } else if (id == R.id.nav_privacy) {
            new FinestWebView.Builder(this).show(Constants.CRADO_PRIVACY_POLICY_URL);


        }
        else
            if (id == R.id.nav_myfiles) {

                try {
                    Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
                    in.putExtra("title","MY FILES");
                    in.putExtra("path",Constants.ROOT_DIRECTORY);
                    startActivity(in);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        else if(id == R.id.nav_settings){
                Intent in=new Intent(HomeActivity.this,Settings.class);
                startActivity(in);
        }
//
//        else if(id == R.id.nav_send_mail){
//            sendUsMail();
//
//        }

        DrawerLayout drawer =  findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }



    public void onRecentStories(View v){
        pressedButtonId =1;
        requestStoragePermission();

//        Intent i = new Intent(this, Dp_Editor.class);
//        startActivity(i);

    }


    public void onSavedStories(View v){
        pressedButtonId =2;
        requestStoragePermission();


    }




    public void onHowItWorks(View v){
        goToHelp();
    }



    private void goToRecentStoriesTab(){


            FilesData.scrapWhatsAppFiles();
            FilesData.setRecentOrSaved("recent");



        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Intent intent = new Intent(this, WhatsappStories.class);
            ActivityOptionsCompat options = ActivityOptionsCompat.
                    makeSceneTransitionAnimation(this, recent_stories_head, "header");
            startActivity(intent, options.toBundle());
        }else{
            Intent i = new Intent(HomeActivity.this, WhatsappStories.class);
            startActivity(i);
        }



    }



    private void goToSavedStoriesTab(){


            FilesData.scrapSavedFiles();
            FilesData.setRecentOrSaved("saved");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

                Intent intent = new Intent(this, WhatsappStories.class);
                ActivityOptionsCompat options = ActivityOptionsCompat.
                        makeSceneTransitionAnimation(this, saved_stories_head, "header");
                startActivity(intent, options.toBundle());
            }else
            {
                            Intent i = new Intent(HomeActivity.this, WhatsappStories.class);
            startActivity(i);
            }








    }


    private void goToHelp(){

        Intent i = new Intent(this,HelpActivity.class);
        startActivity(i);

  }


    private void shareApp() {

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT,
                "https://play.google.com/store/apps/details?id="+getApplicationContext().getPackageName());
//        sendIntent.putExtra(Intent.EXTRA_TEXT,
//                "Not yet published");
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent,getString(R.string.share_using)));




    }



    private void requestStoragePermission() {


        if (Build.VERSION.SDK_INT >= 23) {
        final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE};

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, permissions, 123);
        }else{

            if(pressedButtonId ==1){

                goToRecentStoriesTab();

            }else if(pressedButtonId ==2){

                goToSavedStoriesTab();

            }

        }
        }else{

            if(pressedButtonId ==1){

                goToRecentStoriesTab();

            }else if(pressedButtonId ==2){

                goToSavedStoriesTab();

            }


        }

    }





    @Override
    public void onRequestPermissionsResult(int requestCode, @Nullable String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == 123){


            if (grantResults.length != 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                if(pressedButtonId ==1){

                    goToRecentStoriesTab();

                }else if(pressedButtonId ==2){

                    goToSavedStoriesTab();
                }

            }else{

                Toast.makeText(this,getString(R.string.if_not_permitted),Toast.LENGTH_SHORT).show();

            }
        }
    }



    public void askForRating(){

        Uri uri = Uri.parse("market://details?id=" + getPackageName());
        Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
        // To count with Play market backstack, After pressing back button,
        // to taken back to our application, we need to add following flags to intent.
        goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        try {
            startActivity(goToMarket);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id="+getApplicationContext().getPackageName())));
        }



    }



    public void showAbout(){


        Intent i = new Intent(this,AboutActivity.class);
        startActivity(i);


    }


    public boolean shouldItShowRateUs(){

       SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("itissaved", Context.MODE_PRIVATE);
        int openedTimes = sharedPref.getInt("opennumber",5);
        boolean rated = sharedPref.getBoolean("israted",false);
        openedTimes++;
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putInt("opennumber",openedTimes);
        editor.apply();


        return ((!rated && (openedTimes%5) == 0));

    }

    public void showRateUsDialog(){

        final Dialog rateUsDialog = new Dialog(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View view = inflater.inflate(R.layout.ask_for_rating, null);
        rateUsDialog.setContentView(view);
        rateUsDialog.setCanceledOnTouchOutside(false);
        Window w = rateUsDialog.getWindow();
        if(w != null)
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);


        Button buttonDismiss = rateUsDialog.findViewById(R.id.buttondismiss);
        final CheckBox cc = rateUsDialog.findViewById(R.id.checkBoxneverask);

        buttonDismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateUsDialog.dismiss();
                if(cc.isChecked()){
                    neverAskForRatingAgain();

                }

            }
        });

        Button buttonRateNow = rateUsDialog.findViewById(R.id.buttonratenow);
        buttonRateNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askForRating();
                neverAskForRatingAgain();
            }
        });

        RatingBar rb = rateUsDialog.findViewById(R.id.ratingBar);
        rb.setRating(5);
        rb.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                //askForRating();
            }
        });

        rateUsDialog.show();



    }


     private void sendUsMail(){


         Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                 "mailto", "sundeep0412@gmail.com", null));
         emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Rado-Whatsapp Toolkit {your subject}");
         startActivity(Intent.createChooser(emailIntent, null));



     }




     private void neverAskForRatingAgain(){

         SharedPreferences sharedPref = getApplicationContext().getSharedPreferences("itissaved", Context.MODE_PRIVATE);
         SharedPreferences.Editor editor = sharedPref.edit();
         editor.putBoolean("israted",true);
         editor.apply();


     }


    public void openDrawer(View view) {
        drawer.openDrawer(GravityCompat.START);

    }

    public void openVideoTrimmer(View view) {


//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//
//            Intent intent = new Intent(this, Video_Trimmer.class);
//            ActivityOptionsCompat options = ActivityOptionsCompat.
//                    makeSceneTransitionAnimation(this, video_trimmer_head, "header");
//            startActivity(intent, options.toBundle());
//        }else
//        {
            Intent i = new Intent(this, Video_Trimmer.class);
            startActivity(i);
//        }
    }

    public void openMyFiles(View view) {
        Intent in=new Intent(HomeActivity.this,ViewFiles_GridView.class);
        in.putExtra("title","MY FILES");
        in.putExtra("path",Constants.ROOT_DIRECTORY);
        startActivity(in);
    }
}
