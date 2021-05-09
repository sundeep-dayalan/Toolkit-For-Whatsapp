package com.cradoapps.toolkit_for_whatsapp.activity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;

import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.view.animation.TranslateAnimation;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import com.cradoapps.toolkit_for_whatsapp.Utils.AdmobHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppSettingsDatabase;
import com.cradoapps.toolkit_for_whatsapp.Utils.BrowserHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClipboardMonitorService;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FileUtils;
import com.cradoapps.toolkit_for_whatsapp.Utils.FirebaseAnalyticsHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.HttpEngine;
import com.cradoapps.toolkit_for_whatsapp.Utils.InAppReviewManager;
import com.cradoapps.toolkit_for_whatsapp.Utils.InternetConnectivityHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.QuickAccess;
import com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs;
import com.cradoapps.toolkit_for_whatsapp.data.FilesData;
import com.cradoapps.toolkit_for_whatsapp.adapters.QuickAccessGridAdapter;
import com.cradoapps.whatsapp_toolkit.BuildConfig;
import com.github.florent37.viewanimator.ViewAnimator;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Insta_Downloader;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.StickerPackListActivity;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcaster;
import com.cradoapps.toolkit_for_whatsapp.activity.MemoryManager.Memory_Manager;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;

import okhttp3.Response;
import pl.pawelkleczkowski.customgauge.CustomGauge;


public class HomeActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {


    private int pressedButtonId = 0;
    private static final String WHATSAPP_STATUSES_LOCATION = Constants.get_WHATSAPP_STATUS_DIRECTORY();
    DrawerLayout drawer;
    TextView recentStoriesCount, total_Media_Size_TV;
    TextView photos_count_TV, videos_count_TV, stickers_count_TV, voice_count_TV, gif_count_TV, documents_count_TV,
            audio_count_TV;
    TextView total_Media_Size_Range_TV;
    // public static String ROOT_FOLDER = "Testcopy";
    public static String ROOT_FOLDER = "WhatsApp";
    GridView recentActivitiesGridView;
    TextView expandOrCollapseQuickAccess;


    public static String WHATSAPP_MEDIA = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media";
    public static String WHATSAPP_MEDIA_PHOTOS = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Images";
    public static String WHATSAPP_MEDIA_VIDEOS = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Video";
    public static String WHATSAPP_MEDIA_STICKERS = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Stickers";
    public static String WHATSAPP_MEDIA_VOICE_NOTES = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Voice Notes";
    public static String WHATSAPP_MEDIA_GIF = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Animated Gifs";
    public static String WHATSAPP_MEDIA_DOCUMENTS = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Documents";
    public static String WHATSAPP_MEDIA_AUDIO = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Audio";


    String TOTAL_MEDIA_SIZE = "", TOTAL_STORAGE_SIZE = "";
    Boolean Sent_Photos_Calculated = false, Sent_Videos_Calculated = false, Sent_GIF_Calculated = false, Sent_Audio_Calculated = false, Sent_Documents_Calculated = false;

    CustomGauge memory_guage;
    Boolean isBackPressed = false;

    Typeface customFont_B, customFont_L, customFont_M;

    CardView cardWhatsAppStatus, cardBroadcaster, cardStickerMaker, cardVideoTrimmer, cardPhotoEditor, cardDpEditor, cardInstaDownloader, cardMyFiles, cardMemoryManager;

    RelativeLayout contentLayout, quickAccessLayout;

    AdView bannerAd1;

    LinearLayout mediaFilesLayout, memoryManagerLayout;
    static Class classToBeCalledAfterAdClose;

    private static InterstitialAd mInterstitialAd;

    @Override
    protected void onResume() {
        System.out.println("Back to Home activity");
        try {
            updateQuickAccess();
            checkWhatsAppFilesAvailablility();

            if (SharedPrefs.shouldItShowRateUs(getApplicationContext())) {
                try {
                    InAppReviewManager inAppReviewManager = new InAppReviewManager(HomeActivity.this, HomeActivity.this);
                    inAppReviewManager.openInAppReviewScreen();
                } catch (Exception exception) {
                    CrashReport.convertAndWriteExceptionToCrashReport(exception, HomeActivity.this);
                    exception.printStackTrace();
                }

            }

        } catch (Exception exception) {
            exception.printStackTrace();
            CrashReport.convertAndWriteExceptionToCrashReport(exception, this);
        }
        super.onResume();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.h_activity_home);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        getWindow().setStatusBarColor(ContextCompat.getColor(HomeActivity.this, R.color.home_activity_dark_bg));

        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");

        new FirebaseAnalyticsHelper(HomeActivity.this).logEvent(
                114,
                Constants.HOME_ACTIVITY_LABEL,
                Constants.HOME_ACTIVITY_LABEL);

        try {
            updateLayoutReferences();

            checkWhatsAppFilesAvailablility();

//            if(new InternetConnectivityHelper(HomeActivity.this).isOnline()){
//                new UpdateFCM().execute();
//            }

            System.out.println("SHARED PREFS: "+SharedPrefs.getAllSharePreferences(getApplicationContext()));

            StartHomeActivitiy startHomeActivitiy = new StartHomeActivitiy();
            startHomeActivitiy.execute();
        } catch (Exception exception) {
            exception.printStackTrace();
            CrashReport.convertAndWriteExceptionToCrashReport(exception, this);
        }

        loadAndInitializeInterstitialAds(HomeActivity.this);

    }//ON CREATE

    private void checkWhatsAppFilesAvailablility() {

        try {
            if (new File(WHATSAPP_MEDIA).exists()) {
                mediaFilesLayout.setVisibility(View.VISIBLE);
                memoryManagerLayout.setVisibility(View.VISIBLE);
            } else {
                mediaFilesLayout.setVisibility(View.GONE);
                memoryManagerLayout.setVisibility(View.GONE);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            CrashReport.convertAndWriteExceptionToCrashReport(exception, this);
        }


    }

    private class StartHomeActivitiy extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            runOnUiThread(() -> {

//                if (SharedPrefs.shouldItShowRateUs(getApplicationContext())) {
//                    new AppNotice(HomeActivity.this).askRating();
//                }

                if (SharedPrefs.shouldItShowRateUs(getApplicationContext())) {
                    try {
                        InAppReviewManager inAppReviewManager = new InAppReviewManager(HomeActivity.this, HomeActivity.this);
                        inAppReviewManager.openInAppReviewScreen();
                    } catch (Exception exception) {
                        CrashReport.convertAndWriteExceptionToCrashReport(exception, HomeActivity.this);
                        exception.printStackTrace();
                    }

                }

            });

            try {
                startService(new Intent(HomeActivity.this, ClipboardMonitorService.class));

//                Intent intent = new Intent(getApplicationContext(), ClipboardMonitorService.class);
//                getApplicationContext().startService(intent);
//
//                ContextCompat.startForegroundService(getApplicationContext(), intent);


            } catch (Exception exception) {
                exception.printStackTrace();
                CrashReport.convertAndWriteExceptionToCrashReport(exception, getApplicationContext());
            }


            try {

                fetchAndSetMemoryManagerValuesFromCache();
                fetchAndSetWhatsAppFilesCountFromCache();

            } catch (Exception exception) {
                exception.printStackTrace();
                CrashReport.convertAndWriteExceptionToCrashReport(exception, getApplicationContext());
            }


        }

        @Override
        protected Long doInBackground(String... paths) {


            try {
                System.out.println("SHARED PREFS: " + SharedPrefs.getAllSharePreferences(HomeActivity.this));
            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                if (!AppSettingsDatabase.getJsonFile_Availability()) {
                    AppSettingsDatabase.createJsonFile();
                }
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }

            try {
                System.out.println("File initialization started");
                new FileUtils().initializeAppFolders();
            } catch (Exception e) {
                System.out.println("File initialization failed");
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            try {
                updatedStoriesSection();
                updateFileManager();
                updateMemoryManager();

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

            }

            try {
                createNecessaryFolders();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            //QUICK ACCESS CODE

            runOnUiThread(() -> {
                updateQuickAccess();
            });


            //QUICK ACCESS CODE

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }

    private void updateQuickAccess() {
        String[] recentActivitiesArray = QuickAccess.calculateRecentsActivity();
//
        System.out.println("GRID DATA:");
        if (recentActivitiesArray != null) {
            for (int i = 0; i < recentActivitiesArray.length; i++) {
                System.out.println(recentActivitiesArray[i] + ":" + QuickAccess.getIntegerPreference(recentActivitiesArray[i]));

            }

        }


        try {
            quickAccessLayout.setVisibility(View.GONE);

            if (AppSettingsDatabase.getJsonFile_Availability()) {
                if (AppSettingsDatabase.getIsQuickAccessEnabled()) {
                    if (recentActivitiesArray != null) {

                        if (!SharedPrefs.getBooleanPreference(getApplicationContext(), Constants.QUICKACCESS_SHARED_PREF_BOOLEAN_KEY)) {
                            recentActivitiesGridView.setVisibility(View.VISIBLE);
                        }

                        QuickAccessGridAdapter recentActivitiesAdapter = new QuickAccessGridAdapter(this, recentActivitiesArray);
                        recentActivitiesGridView.setAdapter(recentActivitiesAdapter);
                        quickAccessLayout.setVisibility(View.VISIBLE);

                    } else {
                        quickAccessLayout.setVisibility(View.GONE);
                        recentActivitiesGridView.setVisibility(View.GONE);
                    }
                } else {
                    quickAccessLayout.setVisibility(View.GONE);
                }
            } else {
                AppSettingsDatabase.createJsonFile();
            }
        } catch (JSONException | IOException e) {
            e.printStackTrace();
        }

    }

    public void openActivityFromRecents(String ActivityName, View view) {

        if (Constants.BROADCASTER_ACTIVITY_LABEL.equals(ActivityName)) {
            openBroadcaster(view);
        } else if (Constants.QUICKACCESS_DP_EDITOR_Activity.equals(ActivityName)) {
            openDP_Editor(view);
        } else if (Constants.QUICKACCESS_INSTA_DOWNLOADER_Activity.equals(ActivityName)) {
            goToInstaDownloader(view);
        } else if (Constants.QUICKACCESS_MEMORY_MANAGER_Activity.equals(ActivityName)) {
            goToMemoryManager(view);
        } else if (Constants.QUICKACCESS_MY_FILES_Activity.equals(ActivityName)) {
            openMyFiles(view);
        } else if (Constants.QUICKACCESS_PHOTO_EDITOR_Activity.equals(ActivityName)) {
            openPhotoEditor(view);
        } else if (Constants.QUICKACCESS_STICKER_MAKER_Activity.equals(ActivityName)) {
            openStickerMaker(view);
        } else if (Constants.QUICKACCESS_VIDEO_TRIMMER_Activity.equals(ActivityName)) {
            openVideoTrimmer(view);
        } else if (Constants.QUICKACCESS_WHATSAPP_STATUS_Activity.equals(ActivityName)) {
            onRecentStories(view);
        }
    }

    private void createNecessaryFolders() {
        File tempDir = new File(Constants.TEMP_DIRECTORY_PATH);
        if (!tempDir.exists()) {
            tempDir.mkdir();
        }
    }

    public void updateLayoutReferences() {


        recentStoriesCount = findViewById(R.id.recent_stories_count);

        photos_count_TV = findViewById(R.id.photos_count_TV);
        videos_count_TV = findViewById(R.id.videos_count_TV);
        stickers_count_TV = findViewById(R.id.stickers_count_TV);
        voice_count_TV = findViewById(R.id.voice_notes_count_TV);
        gif_count_TV = findViewById(R.id.gif_count_TV);
        documents_count_TV = findViewById(R.id.documents_count_TV);
        audio_count_TV = findViewById(R.id.audio_count_TV);


        memory_guage = findViewById(R.id.gauge);
        total_Media_Size_TV = findViewById(R.id.total_Media_Size_TV);
        total_Media_Size_Range_TV = findViewById(R.id.total_Media_Size_Range_TV);

        cardWhatsAppStatus = findViewById(R.id.cardWhatsAppStatus);
        cardBroadcaster = findViewById(R.id.cardBroadcaster);
        cardStickerMaker = findViewById(R.id.cardStickerMaker);
        cardVideoTrimmer = findViewById(R.id.cardVideoTrimmer);
        cardPhotoEditor = findViewById(R.id.cardPhotoEditor);
        cardDpEditor = findViewById(R.id.cardDpEditor);
        cardInstaDownloader = findViewById(R.id.cardInstaDownloader);
        cardMyFiles = findViewById(R.id.cardMyFiles);
        cardMemoryManager = findViewById(R.id.cardMemoryManager);

        contentLayout = findViewById(R.id.contentLayout);

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 300, 0);
        anim1.setDuration(500);
        contentLayout.setAnimation(anim1);


        animateCards();

        recentActivitiesGridView = findViewById(R.id.recents_gridview);

        expandOrCollapseQuickAccess = findViewById(R.id.expandOrCollapseQuickAccess);
        quickAccessLayout = findViewById(R.id.quickAccessLayout);

        mediaFilesLayout = findViewById(R.id.mediaFilesLayout);
        memoryManagerLayout = findViewById(R.id.memoryManagerLayout);


        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        bannerAd1 = findViewById(R.id.bannerAd1);
        AdmobHelper.showBannerAd(bannerAd1);


        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
    }


    private void animateCards() {

        int duration = 150;
        int yDelta = 10;

        // cardWhatsAppStatus.setVisibility(View.GONE);
        //cardBroadcaster.setVisibility(View.GONE);
        cardStickerMaker.setVisibility(View.GONE);
        cardVideoTrimmer.setVisibility(View.GONE);
        cardPhotoEditor.setVisibility(View.GONE);
        cardDpEditor.setVisibility(View.GONE);
        cardInstaDownloader.setVisibility(View.GONE);
        cardMyFiles.setVisibility(View.GONE);
        cardMemoryManager.setVisibility(View.GONE);

        ViewAnimator  //ROW1
                .animate(cardWhatsAppStatus)
                .dp().translationY(yDelta, 0)
                .duration(duration)
                .fadeIn()
                .start();

        ViewAnimator
                .animate(cardBroadcaster)
                .dp().translationY(yDelta, 0)
                .duration(duration)
                .fadeIn()
                .onStop(() -> {

                    cardStickerMaker.setVisibility(View.VISIBLE);
                    cardVideoTrimmer.setVisibility(View.VISIBLE);

                    ViewAnimator //ROW 2
                            .animate(cardStickerMaker)
                            .dp().translationY(yDelta, 0)
                            .duration(duration)
                            .fadeIn()
                            .start();

                    ViewAnimator
                            .animate(cardVideoTrimmer)
                            .dp().translationY(yDelta, 0)
                            .duration(duration)
                            .fadeIn()
                            .onStop(() -> {

                                cardPhotoEditor.setVisibility(View.VISIBLE);
                                cardDpEditor.setVisibility(View.VISIBLE);

                                ViewAnimator //ROW3
                                        .animate(cardPhotoEditor)
                                        .dp().translationY(yDelta, 0)
                                        .duration(duration)
                                        .fadeIn()
                                        .start();

                                ViewAnimator
                                        .animate(cardDpEditor)
                                        .dp().translationY(yDelta, 0)
                                        .duration(duration)
                                        .fadeIn()
                                        .onStop(() -> {

                                            cardInstaDownloader.setVisibility(View.VISIBLE);
                                            cardMyFiles.setVisibility(View.VISIBLE);

                                            ViewAnimator //ROW4
                                                    .animate(cardInstaDownloader)
                                                    .dp().translationY(yDelta, 0)
                                                    .duration(duration)
                                                    .fadeIn()
                                                    .start();

                                            ViewAnimator
                                                    .animate(cardMyFiles)
                                                    .dp().translationY(yDelta, 0)
                                                    .duration(duration)
                                                    .fadeIn()
                                                    .onStop(() -> {

                                                        cardMemoryManager.setVisibility(View.VISIBLE);
                                                        ViewAnimator //ROW5
                                                                .animate(cardMemoryManager)
                                                                .dp().translationY(yDelta, 0)
                                                                .duration(duration)
                                                                .fadeIn()
                                                                .onStop(() -> {

                                                                })
                                                                .start();
                                                    })

                                                    .start();

                                        })
                                        .start();


                            })
                            .start();
                })
                .start();

//        TranslateAnimation cardWhatsAppStatusanim = new TranslateAnimation(0, 0, yDelta, 0);
//        cardWhatsAppStatusanim.setDuration(duration);
//        cardWhatsAppStatus.setAnimation(cardWhatsAppStatusanim);
//
//        TranslateAnimation cardBroadcasteranim = new TranslateAnimation(0, 0, yDelta, 0);
//        cardBroadcasteranim.setDuration(duration);
//        cardBroadcaster.setAnimation(cardBroadcasteranim);
//
//        TranslateAnimation cardStickerMakeranim = new TranslateAnimation(0, 0, yDelta, 0);
//        cardStickerMakeranim.setDuration(duration);
//        //cardStickerMaker.setAnimation(cardStickerMakeranim);
//
//        TranslateAnimation cardVideoTrimmeranim = new TranslateAnimation(0, 0, yDelta, 0);
//        cardVideoTrimmeranim.setDuration(duration);
//        //cardVideoTrimmer.setAnimation(cardVideoTrimmeranim);
//
//        TranslateAnimation cardPhotoEditoranim = new TranslateAnimation(0, 0, yDelta, 0);
//        cardPhotoEditoranim.setDuration(duration);
//        //cardPhotoEditor.setAnimation(cardPhotoEditoranim);
//
//        TranslateAnimation cardDpEditoranim = new TranslateAnimation(0, 0, yDelta, 0);
//        cardDpEditoranim.setDuration(duration);
//        //cardDpEditor.setAnimation(cardDpEditoranim);
//
//        cardBroadcasteranim.setAnimationListener(new Animation.AnimationListener() {  //ROW 1 COMPLETED
//
//            @Override
//            public void onAnimationStart(Animation animation) {
//
//            }
//
//            @Override
//            public void onAnimationEnd(Animation animation) {
//
//                new Handler(Looper.getMainLooper()).post(new Runnable() {
//                    @Override
//                    public void run() {
//                        cardStickerMaker.setAnimation(cardStickerMakeranim);
//                        cardVideoTrimmer.setAnimation(cardVideoTrimmeranim);
//                    }
//                });
//            }
//
//            @Override
//            public void onAnimationRepeat(Animation animation) {
//
//            }
//
//        });
//
//        cardStickerMakeranim.setAnimationListener(new Animation.AnimationListener() {  //ROW 2 COMPLETED
//            @Override
//            public void onAnimationStart(Animation animation) {
//
//            }
//
//            @Override
//            public void onAnimationEnd(Animation animation) {
//                new Handler(Looper.getMainLooper()).post(new Runnable() {
//                    @Override
//                    public void run() {
//                        cardPhotoEditor.setAnimation(cardPhotoEditoranim);
//                        cardDpEditor.setAnimation(cardDpEditoranim);
//                    }
//                });
//
//            }
//
//            @Override
//            public void onAnimationRepeat(Animation animation) {
//
//            }
//        });


    }


    public void updatedStoriesSection() {
        AsyncTask_RecentStoriesCount getRecentStoriesCount = new AsyncTask_RecentStoriesCount();
        getRecentStoriesCount.execute();

    }

    public void updateMemoryManager() {
        getTotalPhoneMemory();
        getWhatsappMediaMemory();
    }

    private void getWhatsappMediaMemory() {
        AsyncTask_WhatsappMediaStorage asyncTask = new AsyncTask_WhatsappMediaStorage();
        asyncTask.execute(WHATSAPP_MEDIA);
    }

    private void getTotalPhoneMemory() {
        AsyncTask_InternalStorage asyncTask = new AsyncTask_InternalStorage();
        asyncTask.execute(Constants.get_EXTERNAL_STORAGE_DIRECTORY());
    }

    public void updateFileManager() {

        try {
            getPhotosCount();
            getVideosCount();
            getStickersCount();
            getVoiceCount();
            getGIFCount();
            getDocumentsCount();
            getAudioCount();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }
    }

    private void getAudioCount() {
        AsyncTaskAudio asyncTask = new AsyncTaskAudio();
        asyncTask.execute(WHATSAPP_MEDIA_AUDIO);
    }

    private void getDocumentsCount() {
        AsyncTaskDocuments asyncTask = new AsyncTaskDocuments();
        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS);
    }

    private void getGIFCount() {
        AsyncTaskGIF asyncTask = new AsyncTaskGIF();
        asyncTask.execute(WHATSAPP_MEDIA_GIF);
    }

    private void getVoiceCount() {
        AsyncTaskVoice asyncTask = new AsyncTaskVoice();
        asyncTask.execute(WHATSAPP_MEDIA_VOICE_NOTES);
    }

    private void getStickersCount() {
        AsyncTaskStickers asyncTask = new AsyncTaskStickers();
        asyncTask.execute(WHATSAPP_MEDIA_STICKERS);
    }

    private void getVideosCount() {
        AsyncTaskVideos asyncTask = new AsyncTaskVideos();
        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS);
    }

    private void getPhotosCount() {

        AsyncTaskPhotos asyncTask = new AsyncTaskPhotos();
        asyncTask.execute(WHATSAPP_MEDIA_PHOTOS);
    }

    public void open_Photos(View view) {
//        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//        Uri uri = Uri.parse(Environment.getExternalStorageDirectory().toString()+WHATSAPP_MEDIA_PHOTOS); // a directory
//        intent.setDataAndType(uri,"*/*");
//        startActivity(Intent.createChooser(intent, "Open Whatsapp Photos"));

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_PHOTOS_ACTIVITY_LABEL,
                Constants.MY_FILES_PHOTOS_ACTIVITY_LABEL);


        if (new File(WHATSAPP_MEDIA_PHOTOS).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "PHOTOS");
            in.putExtra("path", WHATSAPP_MEDIA_PHOTOS);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp Photos not found", "Photos");
        }

    }

    public void open_Videos(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_VIDEOS_ACTIVITY_LABEL,
                Constants.MY_FILES_VIDEOS_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA_VIDEOS).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "VIDEOS");
            in.putExtra("path", WHATSAPP_MEDIA_VIDEOS);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp Videos not found", "Videos");
        }


    }

    public void open_Stickers(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_STICKERS_ACTIVITY_LABEL,
                Constants.MY_FILES_STICKERS_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA_STICKERS).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "STICKERS");
            in.putExtra("path", WHATSAPP_MEDIA_STICKERS);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp Stickers not found", "Stickers");
        }


    }

    public void open_VoiceNotes(View view) {
//

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_VOICENOTES_ACTIVITY_LABEL,
                Constants.MY_FILES_VOICENOTES_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA_VOICE_NOTES).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "VOICE NOTES");
            in.putExtra("path", WHATSAPP_MEDIA_VOICE_NOTES);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp VoiceNotes not found", "Voice Notes");
        }


    }

    public void open_GIF(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_GIF_ACTIVITY_LABEL,
                Constants.MY_FILES_GIF_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA_GIF).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "GIF");
            in.putExtra("path", WHATSAPP_MEDIA_GIF);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp GIF not found", "GIF");
        }


    }

    public void open_Audio(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_AUDIO_ACTIVITY_LABEL,
                Constants.MY_FILES_AUDIO_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA_AUDIO).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "AUDIO");
            in.putExtra("path", WHATSAPP_MEDIA_AUDIO);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp Audio not found", "Audio");
        }


    }

    public void open_Documents(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_DOCUMENTS_ACTIVITY_LABEL,
                Constants.MY_FILES_DOCUMENTS_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA_DOCUMENTS).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);

            Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
            in.putExtra("title", "DOCUMENTS");
            in.putExtra("path", WHATSAPP_MEDIA_DOCUMENTS);
            startActivity(in);
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp Documents not found", "Documents");
        }


    }

    public void goToMemoryManager(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MEMORY_MANAGER_ACTIVITY_LABEL,
                Constants.MEMORY_MANAGER_ACTIVITY_LABEL);

        if (new File(WHATSAPP_MEDIA).exists()) {
            ClickEffectBouncer.animate(getApplicationContext(), view);
            QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_MEMORY_MANAGER_Activity);

            if (showIntertitialAd()) {
                classToBeCalledAfterAdClose = Memory_Manager.class;
            } else {

                Intent intent = new Intent(HomeActivity.this, Memory_Manager.class);
                startActivity(intent);
            }
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp Media not found", "Media");
        }


    }

    public void openPhotoEditor(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.PHOTO_EDITOR_ACTIVITY_LABEL,
                Constants.PHOTO_EDITOR_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);
        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_PHOTO_EDITOR_Activity);

        if (showIntertitialAd()) {
            classToBeCalledAfterAdClose = EditImageActivity.class;
        } else {
            Intent intent = new Intent(HomeActivity.this, EditImageActivity.class);
            startActivity(intent);
        }
    }

    public void openStickerMaker(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.STICKER_MAKER_ACTIVITY_LABEL,
                Constants.STICKER_MAKER_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);
        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_STICKER_MAKER_Activity);

        if (showIntertitialAd()) {
            classToBeCalledAfterAdClose = StickerPackListActivity.class;
        } else {
            Intent intent = new Intent(HomeActivity.this, StickerPackListActivity.class);
            startActivity(intent);
        }
    }

    public void openDP_Editor(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.DP_EDITOR_ACTIVITY_LABEL,
                Constants.DP_EDITOR_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);
        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_DP_EDITOR_Activity);

        if (showIntertitialAd()) {
            classToBeCalledAfterAdClose = Dp_Editor.class;
        } else {
            Intent intent = new Intent(HomeActivity.this, Dp_Editor.class);
            startActivity(intent);
        }
    }

    public void goToInstaDownloader(View view) {
//        Intent intent = new Intent(HomeActivity.this, Insta_Downloader.class);
//        startActivity(intent);

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.INSTA_DOWNLOADER_ACTIVITY_LABEL,
                Constants.INSTA_DOWNLOADER_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);
        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_INSTA_DOWNLOADER_Activity);

        if (showIntertitialAd()) {
            classToBeCalledAfterAdClose = Insta_Downloader.class;
        } else {

            Intent intent = new Intent(HomeActivity.this, Insta_Downloader.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ActivityOptionsCompat options = ActivityOptionsCompat.
                        makeSceneTransitionAnimation(this, memory_guage, "insta_transition");
                startActivity(intent, options.toBundle());
            } else {
                startActivity(intent);
            }

        }

    }

    public void openBroadcaster(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.BROADCASTER_ACTIVITY_LABEL,
                Constants.BROADCASTER_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);
        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_BROADCASTER_Activity);

        if (showIntertitialAd()) {
            classToBeCalledAfterAdClose = Broadcaster.class;
        } else {
            Intent intent = new Intent(HomeActivity.this, Broadcaster.class);
            startActivity(intent);
        }

    }


    public void dummy(View view) {

//        File fs=null;
//        fs.getPath();
    }


    public void openActivityAfterAdClosed() {
        System.out.println("Ad closed");
        if (classToBeCalledAfterAdClose != null) {
            try {
                Intent intent = new Intent(HomeActivity.this, classToBeCalledAfterAdClose);
                startActivity(intent);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            System.out.println("Opening " + classToBeCalledAfterAdClose);
        } else {
            System.out.println("Can't open " + classToBeCalledAfterAdClose);
            Toast.makeText(getApplicationContext(), "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }


    public void openSettings(View view) {
        ClickEffectBouncer.animate(getApplicationContext(), view);
        Intent intent = new Intent(HomeActivity.this, Settings_Toolkit.class);
        startActivity(intent);
    }

    public void expandOrCollapseQuickAccess(View view) {


        if (recentActivitiesGridView.getVisibility() == View.VISIBLE) {
            recentActivitiesGridView.setVisibility(View.GONE);
            expandOrCollapseQuickAccess.setRotation(270);

            SharedPrefs.setBooleanPreference(getApplicationContext(), Constants.QUICKACCESS_SHARED_PREF_BOOLEAN_KEY, true);

        } else {
            recentActivitiesGridView.setVisibility(View.VISIBLE);
            expandOrCollapseQuickAccess.setRotation(90);

            SharedPrefs.setBooleanPreference(getApplicationContext(), Constants.QUICKACCESS_SHARED_PREF_BOOLEAN_KEY, false);
        }

    }


    private class AsyncTaskPhotos extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            photos_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForPhotosVideosGifStickers(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            if (!Sent_Photos_Calculated) {
                System.out.println("Whatsapp Received Photos count: " + aLong);
                AsyncTaskPhotos asyncTask = new AsyncTaskPhotos();
                asyncTask.execute(WHATSAPP_MEDIA_PHOTOS + "/Sent");
                Sent_Photos_Calculated = true;

                photos_count_TV.setVisibility(View.VISIBLE);
                photos_count_TV.setText(String.valueOf(aLong));
            } else {
                try {
                    System.out.println("Whatsapp sent Photos count: " + aLong);
                    Long total = Long.valueOf(photos_count_TV.getText().toString()) + aLong;
                    SharedPrefs.setLongPreference(HomeActivity.this, total, "wa_photos_count");
                    photos_count_TV.setText(String.valueOf(total));
                    Sent_Photos_Calculated = false;
                } catch (NumberFormatException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                    e.printStackTrace();
                }
            }
        }
    }

    private class AsyncTaskVideos extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            videos_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForPhotosVideosGifStickers(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            try {
                if (!Sent_Videos_Calculated) {
                    AsyncTaskVideos asyncTask = new AsyncTaskVideos();
                    asyncTask.execute(WHATSAPP_MEDIA_VIDEOS + "/Sent");
                    Sent_Videos_Calculated = true;

                    videos_count_TV.setVisibility(View.VISIBLE);
                    videos_count_TV.setText(String.valueOf(aLong));
                } else {
                    Long total = Long.valueOf(videos_count_TV.getText().toString()) + aLong;
                    SharedPrefs.setLongPreference(HomeActivity.this, total, "wa_videos_count");
                    videos_count_TV.setText(String.valueOf(total));
                    Sent_Videos_Calculated = false;
                }
            } catch (NumberFormatException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
        }
    }

    private class AsyncTaskStickers extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            stickers_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForPhotosVideosGifStickers(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            SharedPrefs.setLongPreference(HomeActivity.this, aLong, "wa_stickers_count");
            stickers_count_TV.setVisibility(View.VISIBLE);
            stickers_count_TV.setText(String.valueOf(aLong));
        }
    }

    private class AsyncTaskGIF extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            gif_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForPhotosVideosGifStickers(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            try {
                if (!Sent_GIF_Calculated) {
                    AsyncTaskGIF asyncTask = new AsyncTaskGIF();
                    asyncTask.execute(WHATSAPP_MEDIA_GIF + "/Sent");
                    Sent_GIF_Calculated = true;

                    gif_count_TV.setVisibility(View.VISIBLE);
                    gif_count_TV.setText(String.valueOf(aLong));
                } else {
                    Long total = Long.valueOf(gif_count_TV.getText().toString()) + aLong;
                    SharedPrefs.setLongPreference(HomeActivity.this, total, "wa_gif_count");
                    gif_count_TV.setText(String.valueOf(total));
                    Sent_GIF_Calculated = false;
                }
            } catch (NumberFormatException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
        }
    }

    private class AsyncTaskVoice extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            voice_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForVoiceNotes(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            SharedPrefs.setLongPreference(HomeActivity.this, aLong, "wa_voice_count");
            voice_count_TV.setVisibility(View.VISIBLE);
            voice_count_TV.setText(String.valueOf(aLong));
        }
    }

    private class AsyncTaskDocuments extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            documents_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForDocumentsAudio(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            try {
                if (!Sent_Documents_Calculated) {
                    AsyncTaskDocuments asyncTask = new AsyncTaskDocuments();
                    asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS + "/Sent");
                    Sent_Documents_Calculated = true;

                    documents_count_TV.setVisibility(View.VISIBLE);
                    documents_count_TV.setText(String.valueOf(aLong));
                } else {
                    Long total = Long.valueOf(documents_count_TV.getText().toString()) + aLong;
                    SharedPrefs.setLongPreference(HomeActivity.this, total, "wa_documents_count");
                    documents_count_TV.setText(String.valueOf(total));
                    Sent_Documents_Calculated = false;
                }
            } catch (NumberFormatException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
        }
    }

    private class AsyncTaskAudio extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            audio_count_TV.setVisibility(View.GONE);
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderCountForDocumentsAudio(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            if (!Sent_Audio_Calculated) {
                AsyncTaskAudio asyncTask = new AsyncTaskAudio();
                asyncTask.execute(WHATSAPP_MEDIA_AUDIO + "/Sent");
                Sent_Audio_Calculated = true;

                audio_count_TV.setVisibility(View.VISIBLE);
                audio_count_TV.setText(String.valueOf(aLong));
            } else {
                Long total = Long.valueOf(audio_count_TV.getText().toString()) + aLong;
                SharedPrefs.setLongPreference(HomeActivity.this, total, "wa_audio_count");
                audio_count_TV.setText(String.valueOf(total));
                Sent_Audio_Calculated = false;
            }
        }
    }

    private class AsyncTask_WhatsappMediaStorage extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            File file = new File(paths[0]);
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

            int size = (int) KBToMB(aLong);
            memory_guage.setValue(size);
            total_Media_Size_TV.setText(convertToStringRepresentation(aLong));
            TOTAL_MEDIA_SIZE = convertToStringRepresentation(aLong);
            total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE);
            //Log.d("TOTAL_MEDIA_SIZE", "Size: " + size);
            SharedPrefs.setLongPreference(HomeActivity.this, aLong, "total_media_size");
        }
    }

    public void fetchAndSetMemoryManagerValuesFromCache() {

        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                System.out.println("fetchAndSetMemoryManagerValuesFromCache:");
                Long whatsappMediaSize = SharedPrefs.getLongPreference(HomeActivity.this, "total_media_size");
                Long totalStorageSize = SharedPrefs.getLongPreference(HomeActivity.this, "total_storage_size");
                System.out.println("whatsappMediaSize: " + whatsappMediaSize);
                System.out.println("totalStorageSize: " + totalStorageSize);
                if (whatsappMediaSize != 0 && totalStorageSize != 0) {

                    memory_guage.setStartValue(0);


                    int totalStorageSizeInt = (int) KBToMB(totalStorageSize);
                    System.out.println("totalStorageSizeInt: " + totalStorageSizeInt);
                    memory_guage.setEndValue(totalStorageSizeInt);
                    TOTAL_STORAGE_SIZE = convertToStringRepresentation(totalStorageSize);
                    System.out.println("TOTAL_STORAGE_SIZE: " + TOTAL_STORAGE_SIZE);
                    total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE);


                    int whatsappMediaSizeInt = (int) KBToMB(whatsappMediaSize);
                    System.out.println("whatsappMediaSizeInt: " + whatsappMediaSizeInt);
                    memory_guage.setValue(whatsappMediaSizeInt);
                    total_Media_Size_TV.setText(convertToStringRepresentation(whatsappMediaSize));
                    TOTAL_MEDIA_SIZE = convertToStringRepresentation(whatsappMediaSize);
                    System.out.println("TOTAL_MEDIA_SIZE: " + TOTAL_MEDIA_SIZE);
                    total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE);


                }
            }
        });
    }

    public void fetchAndSetWhatsAppFilesCountFromCache() {

        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                System.out.println("fetchAndSetWhatsAppFilesCountFromCache: ");
                Long wa_photos_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_photos_count");
                Long wa_videos_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_videos_count");
                Long wa_stickers_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_stickers_count");
                Long wa_voice_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_voice_count");
                Long wa_gif_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_gif_count");
                Long wa_audio_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_audio_count");
                Long wa_documents_count = SharedPrefs.getLongPreference(HomeActivity.this, "wa_documents_count");
                System.out.println("wa_photos_count: " + wa_photos_count);
                System.out.println("wa_videos_count: " + wa_videos_count);
                System.out.println("wa_stickers_count: " + wa_stickers_count);
                System.out.println("wa_voice_count: " + wa_voice_count);
                System.out.println("wa_gif_count: " + wa_gif_count);
                System.out.println("wa_audio_count: " + wa_audio_count);
                System.out.println("wa_documents_count: " + wa_documents_count);

                photos_count_TV.setText("" + wa_photos_count);
                videos_count_TV.setText("" + wa_videos_count);
                stickers_count_TV.setText("" + wa_stickers_count);
                voice_count_TV.setText("" + wa_voice_count);
                gif_count_TV.setText("" + wa_gif_count);
                documents_count_TV.setText("" + wa_documents_count);
                audio_count_TV.setText("" + wa_audio_count);

            }
        });
    }

    private class AsyncTask_InternalStorage extends AsyncTask<String, String, Long> {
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

            int size = (int) KBToMB(aLong);
            memory_guage.setEndValue(size);

            TOTAL_STORAGE_SIZE = convertToStringRepresentation(aLong);
            total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE);
            SharedPrefs.setLongPreference(HomeActivity.this, aLong, "total_storage_size");

            // Log.d("TOTAL_STORAGE_SIZE", "Size: " + size);
        }
    }


    private static final long MB = 1024L * 1024L;

    public static long KBToMB(long KB) {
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
        if (size <= 0) return "0";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups))
                + " " + units[digitGroups];
    }

    public static String convertToStringRepresentation(final long value) {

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
        return result;
    }

    private static String format(final long value,
                                 final long divider,
                                 final String unit) {
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;
        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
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
//
                    if (file.isFile()) {
                        count++;
                    }
                    // count++;
                }
            }
        }
        return count;
    }

    public static long getFolderCountForVoiceNotes(File dir) {
        long count = 0;
        File[] files;


        if (!dir.exists()) {
            count = 0;
        } else {
            files = dir.listFiles();
            count = 0;
            if (files != null) {
                for (File file : files) {

//                        count+=getFolderCount(file);
//                        if(file.listFiles()!=null){
//                            count+= file.listFiles().length;
//                        }

                    // count++;

                    if (file.listFiles() != null) {
                        count += file.listFiles(new FilenameFilter() {
                            public boolean accept(File dir, String name) {
                                System.out.println("Voice note : " + name);

                                return name.toLowerCase().endsWith(".opus");
                            }
                        }).length;
                    }

                }
            }
        }
        return count;
    }


    public static long getFolderCountForDocumentsAudio(File dir) {
        long count = 0;
        File[] files;


        if (!dir.exists()) {
            count = 0;
        } else {
            files = dir.listFiles();
            count = 0;
            if (files != null) {
                for (File file : files) {

                    if (file.isFile()) {
                        count++;
                    }

                }
            }
        }
        return count;
    }

    public static long getFolderCountForPhotosVideosGifStickers(File dir) {
        long count = 0;
        File[] files;


        if (!dir.exists()) {
            count = 0;
        } else {
            files = dir.listFiles();
            count = 0;
            if (files != null) {
                for (File file : files) {

                    if (file.isFile() && (file.getName().endsWith(".jpg")
                            || file.getName().endsWith(".png") || file.getName().endsWith(".jpeg")
                            || file.getName().endsWith(".webp") || file.getName().endsWith(".mp4")
                    )) {
                        count++;
                    }

                }
            }
        }
        return count;
    }

    public static long getFolderSize(File dir) {
        long size = 0;

        File[] directoryFiles = dir.listFiles();
        if (directoryFiles != null && dir.exists()) {
//            System.out.println("Dir Check :"+dir.getAbsolutePath());
//            System.out.println("Dir Check files :"+dir.listFiles());
            for (File file : directoryFiles) {
                // System.out.println("File List :"+file.length());
                if (file.isFile()) {
                    // System.out.println(file.getName() + " " + file.length());
                    size += file.length();
                } else
                    size += getFolderSize(file);
            }
        } else {
            size = 0;

        }


        return size;
    }


    public static void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }

    private class AsyncTask_RecentStoriesCount extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            runOnUiThread(new Runnable() {

                @Override
                public void run() {

                    getRecentStoriesCount();

                }
            });


            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }


    private void getRecentStoriesCount() {

        File[] files = null;
        File parentDir = new File(WHATSAPP_STATUSES_LOCATION);

//        if (!parentDir.exists())
//            parentDir.mkdirs();

        if (parentDir.exists()) {


            files = parentDir.listFiles();

            int count = 0;
            if (files != null) {
                for (File file : files) {

                    if (file.getName().endsWith(".jpg") || file.getName().endsWith(".gif") ||
                            file.getName().endsWith(".mp4")) {
                        count++;
                    }

                }


            }

            if (count > 30) {


                try {
                    recentStoriesCount.setText(count - 5 + "+");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (count != 0) {
                recentStoriesCount.setText(count + "+");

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

            } else if (count == 0) {
                recentStoriesCount.setText("Empty");
            }


            //Toast.makeText(HomeActivity.this,count+"",Toast.LENGTH_LONG).show();
        }

    }


    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            if (!isBackPressed) {
                isBackPressed = true;
                Toast.makeText(getApplicationContext(), "Press again to close Toolkit", Toast.LENGTH_SHORT).show();
            } else {
                //System.exit(0);
                //android.os.Process.killProcess(android.os.Process.myPid());
                try {
                    finishAffinity();
                } catch (Exception exception) {
                    CrashReport.convertAndWriteExceptionToCrashReport(exception, this);
                    exception.printStackTrace();
                }
            }
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_action_bar, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();
        switch (id) {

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

            new BrowserHelper(this).openUrl(Constants.CRADO_WEBSITE_URL);


        } else if (id == R.id.nav_privacy) {
            new BrowserHelper(this).openUrl(Constants.CRADO_PRIVACY_POLICY_URL);


        } else if (id == R.id.nav_myfiles) {

            try {
                Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
                in.putExtra("title", "MY FILES");
                in.putExtra("path", Constants.ROOT_DIRECTORY);
                startActivity(in);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (id == R.id.nav_settings) {
            Intent in = new Intent(HomeActivity.this, Settings_Toolkit.class);
            startActivity(in);
        } else if (id == R.id.nav_helpcenter) {
            new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_URL);
        } else if (id == R.id.nav_faqs) {
            new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_FAQ_URL);

            //System.out.println("Added files Size: "+(new File(Constants.ERRORLOGS_FILE_PATH).length()));
        } else if (id == R.id.nav_shareapp) {

            Toast.makeText(getApplicationContext(), "Preparing to share...", Toast.LENGTH_SHORT).show();
            Bitmap b = BitmapFactory.decodeResource(getResources(), R.drawable.toolkit_for_whatsapp_share_banner);
            Intent share1 = new Intent(Intent.ACTION_SEND);
            share1.setType("image/jpeg");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            b.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
            String path = MediaStore.Images.Media.insertImage(getContentResolver(),
                    b, "Title", null);
            Uri imageUri1 = Uri.parse(path);
            share1.putExtra(Intent.EXTRA_STREAM, imageUri1);
            share1.putExtra(Intent.EXTRA_TEXT, getApplicationContext().getString(R.string.suggestYourFriendsText,
                    Constants.PLAYSTORE_LINK_PREFIX + BuildConfig.APPLICATION_ID,
                    Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_URL,
                    Constants.CRADO_WEBSITE_URL));
            startActivity(Intent.createChooser(share1, "Share with your friends"));

        }


        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    public static String getSize(Context context, Uri uri) {
        String fileSize = null;
        Cursor cursor = context.getContentResolver()
                .query(uri, null, null, null, null, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {

                // get file size
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (!cursor.isNull(sizeIndex)) {
                    fileSize = cursor.getString(sizeIndex);
                }
            }
        } finally {
            cursor.close();
        }
        return fileSize;
    }


    public void onRecentStories(View v) {

        new FirebaseAnalyticsHelper(this).logEvent(
                v.getId(),
                Constants.WHATSAPP_STATUS_ACTIVITY_LABEL,
                Constants.WHATSAPP_STATUS_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), v);


        if (new File(WHATSAPP_STATUSES_LOCATION).exists()) {
            QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_WHATSAPP_STATUS_Activity);
            pressedButtonId = 1;
            if (showIntertitialAd()) {
                classToBeCalledAfterAdClose = WhatsappStories.class;
            } else {
                requestStoragePermission();
            }
        } else {
            new AppNotice(this).noWhatsAppRelatedFiles("WhatsApp statues not found", "Statuses");
        }


        //Dummy
//        int a=0;
//         a=a/0;


//        Intent i = new Intent(this, Dp_Editor.class);
//        startActivity(i);

    }

    private void goToRecentStoriesTab() {


        FilesData.scrapWhatsAppFiles();
        FilesData.setRecentOrSaved("recent");


        Intent i = new Intent(HomeActivity.this, WhatsappStories.class);
        startActivity(i);


    }


    private void shareApp() {

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT,
                "https://play.google.com/store/apps/details?id=" + getApplicationContext().getPackageName());
//        sendIntent.putExtra(Intent.EXTRA_TEXT,
//                "Not yet published");
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_using)));


    }


    private void requestStoragePermission() {


        if (Build.VERSION.SDK_INT >= 23) {
            final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

            if (!FileUtils.isExternalStoragePermissionGiven()) {
                Intent intent = new Intent(HomeActivity.this, Get_Permission.class);
                startActivity(intent);

            } else {

                if (pressedButtonId == 1) {

                    goToRecentStoriesTab();

                }

            }
        } else {

            if (pressedButtonId == 1) {

                goToRecentStoriesTab();

            }


        }

    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @Nullable String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 123) {


            if (grantResults.length != 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                if (pressedButtonId == 1) {

                    goToRecentStoriesTab();

                }

            } else {

                Toast.makeText(this, getString(R.string.if_not_permitted), Toast.LENGTH_SHORT).show();

            }
        }
    }


    public void openDrawer(View view) {
        ClickEffectBouncer.animate(getApplicationContext(), view);
        drawer.openDrawer(GravityCompat.START);

    }

    public void openVideoTrimmer(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.VIDEO_TRIMMER_ACTIVITY_LABEL,
                Constants.VIDEO_TRIMMER_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);

        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_VIDEO_TRIMMER_Activity);

        if (showIntertitialAd()) {
            classToBeCalledAfterAdClose = Video_Trimmer.class;
        } else {
            Intent i = new Intent(this, Video_Trimmer.class);
            startActivity(i);
        }
    }

    public void openMyFiles(View view) {

        new FirebaseAnalyticsHelper(this).logEvent(
                view.getId(),
                Constants.MY_FILES_ACTIVITY_LABEL,
                Constants.MY_FILES_ACTIVITY_LABEL);

        ClickEffectBouncer.animate(getApplicationContext(), view);

        QuickAccess.incrementRecentDataForActivity(Constants.QUICKACCESS_MY_FILES_Activity);


        Intent in = new Intent(HomeActivity.this, ViewFiles_GridView.class);
        in.putExtra("title", "MY FILES");
        in.putExtra("path", Constants.ROOT_DIRECTORY);
        startActivity(in);
    }

    public void followUsOnInstagram(View v) {
        ClickEffectBouncer.animate(getApplicationContext(), v);
        gotoCradoInstagramPage();
    }

    public void followUsOnTwitter(View v) {
        ClickEffectBouncer.animate(getApplicationContext(), v);
        gotoCradoTwitterPage();
    }

    public void gotoCradoInstagramPage() {

        Intent intentAiguilleur;
        String scheme = "http://instagram.com/_u/" + Constants.COMPANY_INSTAGRAM_USERNAME;
        String path = "https://instagram.com/" + Constants.COMPANY_INSTAGRAM_USERNAME;
        String nomPackageInfo = "com.instagram.android";
        try {
            getApplicationContext().getPackageManager().getPackageInfo(nomPackageInfo, 0);
            intentAiguilleur = new Intent(Intent.ACTION_VIEW, Uri.parse(scheme));
        } catch (Exception e) {
            intentAiguilleur = new Intent(Intent.ACTION_VIEW, Uri.parse(path));
        }
        startActivity(intentAiguilleur);

    }

    public void gotoCradoTwitterPage() {

        Intent intent = null;
        try {
            // get the Twitter app if possible
            this.getPackageManager().getPackageInfo("com.twitter.android", 0);
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("twitter://user?user_id=" + Constants.COMPANY_TWITTER_USERNAME));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        } catch (Exception e) {
            // no Twitter app, revert to browser
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://twitter.com/" + Constants.COMPANY_TWITTER_USERNAME));
        }
        this.startActivity(intent);
    }

    //admob logics

    public void loadAndInitializeInterstitialAds(Context context) {

        new FirebaseAnalyticsHelper(context).logEvent(
                111,
                Constants.INTERSITIAL_AD_LOAD,
                Constants.INTERSITIAL_AD_LOAD);

        mInterstitialAd = new InterstitialAd(context);
        mInterstitialAd.setAdUnitId(context.getString(R.string.interstitialAdsAppId));
        mInterstitialAd.loadAd(new AdRequest.Builder().build());
        setListener();
    }

    private void setListener() {
        mInterstitialAd.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                // Code to be executed when an ad finishes loading.
            }


            @Override
            public void onAdOpened() {
                // Code to be executed when the ad is displayed.
            }

            @Override
            public void onAdClicked() {
                // Code to be executed when the user clicks on an ad.
            }

            @Override
            public void onAdLeftApplication() {
                // Code to be executed when the user has left the app.
            }

            @Override
            public void onAdClosed() {
                openActivityAfterAdClosed();
            }
        });
    }

    public boolean showIntertitialAd() {
        if (SharedPrefs.shouldItShowIntertitialAd(HomeActivity.this)) {
            // new AdmobHelper().loadAndInitializeInterstitialAds(HomeActivity.this);

            if (mInterstitialAd.isLoaded()) {

                new FirebaseAnalyticsHelper(HomeActivity.this).logEvent(
                        111,
                        Constants.INTERSITIAL_AD_SHOW,
                        Constants.INTERSITIAL_AD_SHOW);

                mInterstitialAd.show();
                //new AdmobHelper().displayInterstitialAd(HomeActivity.this);
                //new AdmobHelper().loadAndInitializeInterstitialAds(HomeActivity.this);
                return true;
            } else {

                new FirebaseAnalyticsHelper(HomeActivity.this).logEvent(
                        112,
                        Constants.INTERSITIAL_AD_MISSED,
                        Constants.INTERSITIAL_AD_MISSED);

                loadAndInitializeInterstitialAds(HomeActivity.this);
                return false;
            }
        } else {
            return false;
        }
    }


//    private class RecordCrashReportInServer extends AsyncTask<String, String, Response> {
//        @Override
//        protected void onPreExecute() {
//            super.onPreExecute();
//
//
//        }
//
//        @Override
//        protected Response doInBackground(String... paths) {
//
//
//            if (new InternetConnectivityHelper(App.getAppContext()).isOnline()) {
//
//                String usageData = SharedPrefs.getAllSharePreferences(App.getAppContext()).toString();
//                String crashData = paths[0];
//                String body = usageData + "\\n" + crashData;
//                String requestPayload = "{\"body\":\"" + body + "\"}";
//
//                System.out.println("PUT REQUEST: " + requestPayload);
//                try {
//                    Response response = new HttpEngine().executePutRequest(Constants.get_CrashReportRecord_Url_API_PUT(), requestPayload);
//
//                    if (response.isSuccessful()) {
//                        try {
//                            System.out.println("API RECORD RESPONSE: " + response.body().string());
//                        } catch (IOException e) {
//                            e.printStackTrace();
//                        }
//                    } else {
//                        System.out.println("API RECORD FAILED: " + response.body().string());
//                    }
//                } catch (IOException e) {
//                    e.printStackTrace();
//                    return null;
//                }
//            }
//
//            return null;
//
//
//        }
//
//        @Override
//        protected void onPostExecute(Response response) {
//            super.onPostExecute(response);
//
//
//        }
//    }

//    private class UpdateFCM extends AsyncTask<String, String, Response> {
//        @Override
//        protected void onPreExecute() {
//            super.onPreExecute();
//
//        }
//
//        @Override
//        protected Response doInBackground(String... paths) {
//
//
//            FirebaseMessaging.getInstance().getToken()
//                    .addOnCompleteListener(new OnCompleteListener<String>() {
//                        @Override
//                        public void onComplete(@NonNull Task<String> task) {
//                            if (!task.isSuccessful()) {
//                                Log.w("FAIL", "Fetching FCM registration token failed", task.getException());
//
//                            }
//                            else{
//
//
//                                String fcmToken  = task.getResult();
//
//                                System.out.println("fcmToken: "+ fcmToken);
//
//                            }
//
//                        }
//                    });
//
//
//
////            String requestPayload="{\n" +
////                    "  \"pushNotificationId\": \""+ SharedPrefs.getStringPreference(MySubscribedStickerPacks.this,"fcm_token")  +"\" ,\n" +
////                    "  \"email\": \""+email+"\"\n" +
////                    "}";
////
////            System.out.println("PUT REQUEST: "+requestPayload);
////            Response response=null;
////            try {
////                response=new HttpEngine().executePutRequest(RoutePath.getApiPathForUpdatingFcmToken_PUT() , requestPayload);
////            } catch (IOException e) {
////                e.printStackTrace();
////                return null;
////            }
//            return null;
//
//
//        }
//
//        @Override
//        protected void onPostExecute(Response response) {
//            super.onPostExecute(response);
//
////            if(response!=null && response.isSuccessful()) {
////                try {
////                    System.out.println("FCM PUT RESPONSE: " + response.body().string());
////                } catch (IOException e) {
////                    e.printStackTrace();
////                }
////            }
//
//        }
//    }


}
