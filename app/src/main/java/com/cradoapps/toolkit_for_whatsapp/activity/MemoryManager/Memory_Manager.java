package com.cradoapps.toolkit_for_whatsapp.activity.MemoryManager;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Environment;
import android.os.StatFs;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.BrowserHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.PermissionHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.SnackBar_Shower;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.Get_Permission;
import com.cradoapps.toolkit_for_whatsapp.activity.ViewFiles_GridView;
import com.cradoapps.whatsapp_toolkit.R;

import java.io.File;
import java.text.DecimalFormat;
import java.util.Timer;
import java.util.TimerTask;


import me.grantland.widget.AutofitTextView;
import pl.pawelkleczkowski.customgauge.CustomGauge;

public class Memory_Manager extends AppCompatActivity {

    TextView total_Media_Size_TV;
    TextView photos_count_TV, videos_count_TV, stickers_count_TV, voice_count_TV, gif_count_TV, documents_count_TV, audio_count_TV, total_Media_Size_Range_TV;
    Typeface customFont_gothic, customFont_B, customFont_M, customFont_R;

    AutofitTextView total_memory_head_TV, total_memory_TV, whatsapp_memory_head_TV, whatsapp_memory_TV;

    private static final int PHONE_AUTHENTICATION = 1;


    public String ROOT_FOLDER = "WhatsApp";
    //public static String ROOT_FOLDER = "Testcopy";
    //public String ROOT_FOLDER = "Test";

//    public static String WHATSAPP_MEDIA="/"+ROOT_FOLDER;

    public String STORAGE_PATH = Environment.getExternalStorageDirectory().toString();

    public String WHATSAPP_MEDIA = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media";
    public String WHATSAPP_MEDIA_PHOTOS = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Images";
    public String WHATSAPP_MEDIA_VIDEOS = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Video";
    public String WHATSAPP_MEDIA_STICKERS = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Stickers";
    public String WHATSAPP_MEDIA_VOICE_NOTES = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Voice Notes";
    public String WHATSAPP_MEDIA_GIF = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Animated Gifs";
    public String WHATSAPP_MEDIA_DOCUMENTS = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Documents";
    public String WHATSAPP_MEDIA_AUDIO = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Audio";


    public String DELETE_WHATSAPP_MEDIA = "/" + ROOT_FOLDER + "/Media";
    public String DELETE_WHATSAPP_MEDIA_PHOTOS_SENT = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Images/Sent";
    public String DELETE_WHATSAPP_MEDIA_PHOTOS_RECEIVED = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Images";
    public String DELETE_WHATSAPP_MEDIA_VIDEOS_SENT = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Video/Sent";
    public String DELETE_WHATSAPP_MEDIA_VIDEOS_RECEIVED = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Video";
    public String DELETE_WHATSAPP_MEDIA_STICKERS = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Stickers";
    public String DELETE_WHATSAPP_MEDIA_VOICE_NOTES = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Voice Notes";
    public String DELETE_WHATSAPP_MEDIA_GIF_SENT = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Animated Gifs/Sent";
    public String DELETE_WHATSAPP_MEDIA_GIF_RECEIVED = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Animated Gifs";
    public String DELETE_WHATSAPP_MEDIA_DOCUMENTS_SENT = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Documents/Sent";
    public String DELETE_WHATSAPP_MEDIA_DOCUMENTS_RECEIVED = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Documents";
    public String DELETE_WHATSAPP_MEDIA_AUDIO_SENT = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Audio/Sent";
    public String DELETE_WHATSAPP_MEDIA_AUDIO_RECEIVED = STORAGE_PATH + "/" + ROOT_FOLDER + "/Media/WhatsApp Audio";

    public String REQUESTED_FILES_TO_BE_DELETED = null;

    int Total_Storage_Size_in_MB = 0, Total_Swhatsapp_Size_in_MB = 0;

    CardView photo_card_RL, video_card_RL, gif_card_RL, documents_card_RL, audio_card_RL;

    AutofitTextView sent_photos_count_TV, sent_videos_count_TV, sent_gif_count_TV, sent_audio_count_TV;
    AutofitTextView sent_documents_count_TV;

    AutofitTextView photos_received_count_TV, videos_received_count_TV, gif_received_count_TV, audio_received_count_TV;
    AutofitTextView documents_received_count_TV;
    AutofitTextView sent_photos_size_TV, sent_videos_size_TV, sent_gif_size_TV, sent_documents_size_TV, sent_audio_size_TV;
    AutofitTextView received_photos_size_TV, received_videos_size_TV, received_gif_size_TV, received_documents_size_TV, received_audio_size_TV;

    AutofitTextView list_head_photos, list_head_videos, list_head_gif, list_head_documents, list_head_audio, list_head_voicenotes, list_head_stickers;

    String TOTAL_MEDIA_SIZE = null, TOTAL_STORAGE_SIZE = null;
    Boolean Sent_Photos_Calculated = false, Sent_Videos_Calculated = false, Sent_GIF_Calculated = false, Sent_Audio_Calculated = false, Sent_Documents_Calculated = false;

    Boolean Photos_Calculated = false, Videos_Calculated = false, GIF_Calculated = false, Audio_Calculated = false, Documents_Calculated = false;
    Boolean Photos_Calculated_for_received = false, Videos_Calculated_for_received = false, GIF_Calculated_for_received = false, Audio_Calculated_for_received = false, Documents_Calculated_for_received = false;
    Boolean is_Photos_Counted = false, is_Videos_Counted = false, is_GIF_Counted = false, is_Documents_Counted = false, is_Audio_Counted = false, is_Stickers_Counted = false, is_Voice_Counted = false;
    AutofitTextView photos_total_memory_TV, videos_total_memory_TV, gif_total_memory_TV, documents_total_memory_TV, audios_total_memory_TV, voice_total_memory, sticker_total_memory_TV;
    CustomGauge memory_guage;
    long temp_memory, temp_total_memory;
    LinearLayout voice_sticker_LL;
    com.xw.repo.widget.BounceScrollView scroll_view;

    RelativeLayout root_layout, progressBarLayout;
    TextView header_text, progress_text;
    int timer_count = 0;
    boolean isCardsAnimated = false;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory__manager);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        layout_Initialization();  //create references and initializes all layout variables


        if (new PermissionHelper(Memory_Manager.this).hasStorageReadWritePermission()) {

            try {
                getTotalPhoneMemory();  //Async Method
                getWhatsappMediaMemory();  //Async Method
                getPhotosCount();  //Async Method
                getVideosCount();  //Async Method
                getGIFCount();  //Async Method
                getDocumentsCount();  //Async Method
                getAudioCount();  //Async Method

                getWhatsappMediaFoldersMemory();  //Async Method - Fetches individual media storage space- Big logic
            } catch (Exception e) {

                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }
        } else {

            try {
                Intent i = new Intent(getBaseContext(), Get_Permission.class);
                startActivity(i);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }
        }


    }

    private void layout_Initialization() {


        try {
            customFont_gothic = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
            customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
            customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
            customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");

            memory_guage = findViewById(R.id.gauge);

            total_Media_Size_TV = findViewById(R.id.total_Media_Size_TV);
            total_Media_Size_TV.setTypeface(customFont_gothic);

            total_Media_Size_Range_TV = findViewById(R.id.total_Media_Size_Range_TV);
            total_Media_Size_Range_TV.setTypeface(customFont_M);

            total_memory_head_TV = findViewById(R.id.total_memory_head_TV);
            //total_memory_head_TV.setTypeface(customFont_M);
            total_memory_TV = findViewById(R.id.total_memory_TV);
            total_memory_TV.setTypeface(customFont_B);
            // total_memory_TV.setTextSize(12);
            // total_memory_TV.setText("Calculating");
            whatsapp_memory_head_TV = findViewById(R.id.whatsapp_memory_head_TV);
           // whatsapp_memory_head_TV.setTypeface(customFont_M);
            whatsapp_memory_TV = findViewById(R.id.whatsapp_memory_TV);
            whatsapp_memory_TV.setTypeface(customFont_B);
            // whatsapp_memory_TV.setTextSize(12);
            // whatsapp_memory_TV.setText("Calculating");

            photo_card_RL = findViewById(R.id.photo_card_RL);
            video_card_RL = findViewById(R.id.video_card_RL);
            gif_card_RL = findViewById(R.id.gif_card_RL);
            documents_card_RL = findViewById(R.id.document_card_RL);
            audio_card_RL = findViewById(R.id.audio_card_RL);
            voice_sticker_LL = findViewById(R.id.voice_sticker_LL);

            sent_photos_count_TV = findViewById(R.id.sent_photos_count_TV);
            sent_videos_count_TV = findViewById(R.id.sent_videos_count_TV);
            sent_gif_count_TV = findViewById(R.id.sent_gif_count_TV);
            sent_documents_count_TV = findViewById(R.id.sent_document_count_TV);
            sent_audio_count_TV = findViewById(R.id.sent_audio_count_TV);

            photos_received_count_TV = findViewById(R.id.photos_received_count_TV);
            videos_received_count_TV = findViewById(R.id.videos_received_count_TV);
            gif_received_count_TV = findViewById(R.id.gif_received_count_TV);
            documents_received_count_TV = findViewById(R.id.document_received_count_TV);
            audio_received_count_TV = findViewById(R.id.audio_received_count_TV);

            sent_photos_size_TV = findViewById(R.id.sent_photos_size_TV);
            sent_videos_size_TV = findViewById(R.id.sent_videos_size_TV);
            sent_gif_size_TV = findViewById(R.id.sent_gif_size_TV);
            sent_documents_size_TV = findViewById(R.id.sent_document_size_TV);
            sent_audio_size_TV = findViewById(R.id.sent_audio_size_TV);

            received_photos_size_TV = findViewById(R.id.received_photos_size_TV);
            received_videos_size_TV = findViewById(R.id.received_videos_size_TV);
            received_gif_size_TV = findViewById(R.id.received_gif_size_TV);
            received_documents_size_TV = findViewById(R.id.received_document_size_TV);
            received_audio_size_TV = findViewById(R.id.received_audio_size_TV);

            sent_photos_size_TV.setTypeface(customFont_B);
            sent_videos_size_TV.setTypeface(customFont_B);
            sent_gif_size_TV.setTypeface(customFont_B);
            sent_documents_size_TV.setTypeface(customFont_B);
            sent_audio_size_TV.setTypeface(customFont_B);

            received_photos_size_TV.setTypeface(customFont_B);
            received_videos_size_TV.setTypeface(customFont_B);
            received_gif_size_TV.setTypeface(customFont_B);
            received_documents_size_TV.setTypeface(customFont_B);
            received_audio_size_TV.setTypeface(customFont_B);

            photos_total_memory_TV = findViewById(R.id.photos_total_memory_TV);
            videos_total_memory_TV = findViewById(R.id.videos_total_memory_TV);
            gif_total_memory_TV = findViewById(R.id.gif_total_memory_TV);
            documents_total_memory_TV = findViewById(R.id.documents_total_memory_TV);
            audios_total_memory_TV = findViewById(R.id.audios_total_memory_TV);
            voice_total_memory = findViewById(R.id.voice_total_memory_TV);
            sticker_total_memory_TV = findViewById(R.id.sticker_total_memory_TV);

            photos_total_memory_TV.setTypeface(customFont_M);
            videos_total_memory_TV.setTypeface(customFont_M);
            gif_total_memory_TV.setTypeface(customFont_M);
            documents_total_memory_TV.setTypeface(customFont_M);
            audios_total_memory_TV.setTypeface(customFont_M);
            voice_total_memory.setTypeface(customFont_M);
            sticker_total_memory_TV.setTypeface(customFont_M);

            photo_card_RL.setVisibility(View.GONE);
            video_card_RL.setVisibility(View.GONE);
            gif_card_RL.setVisibility(View.GONE);
            documents_card_RL.setVisibility(View.GONE);
            audio_card_RL.setVisibility(View.GONE);
            voice_sticker_LL.setVisibility(View.GONE);

            scroll_view = findViewById(R.id.scroll_view);
            root_layout = findViewById(R.id.root_layout);
            header_text = findViewById(R.id.header_text);
            header_text.setTypeface(customFont_gothic);

            list_head_photos = findViewById(R.id.list_head_photos);
            list_head_photos.setTypeface(customFont_M);

            list_head_videos = findViewById(R.id.list_head_videos);
            list_head_videos.setTypeface(customFont_M);


            list_head_gif = findViewById(R.id.list_head_gif);
            list_head_gif.setTypeface(customFont_M);

            list_head_documents = findViewById(R.id.list_head_documents);
            list_head_documents.setTypeface(customFont_M);

            list_head_audio = findViewById(R.id.list_head_audio);
            list_head_audio.setTypeface(customFont_M);

            list_head_voicenotes = findViewById(R.id.list_head_voicenotes);
            list_head_voicenotes.setTypeface(customFont_M);

            list_head_stickers = findViewById(R.id.list_head_stickers);
            list_head_stickers.setTypeface(customFont_M);

            progressBarLayout = findViewById(R.id.progressBarLayout);
            progress_text = findViewById(R.id.progress_text);

            progress_text.setTypeface(customFont_R);

            progressBarLayout.setVisibility(View.VISIBLE);

            setScrollListener();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }

    }


    private void getAudioCount() {

        try {

            // if(new File(WHATSAPP_MEDIA_AUDIO).exists()){

            AsyncTaskAudio asyncTask = new AsyncTaskAudio();
            asyncTask.execute(WHATSAPP_MEDIA_AUDIO);
            System.out.println("Started to fetch Audio Count");
            //  }


        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Failed to fetch Audio Count\n" + e);
        }
    }

    private void getDocumentsCount() {

        try {

            //if(new File(WHATSAPP_MEDIA_DOCUMENTS).exists()){
            AsyncTaskDocuments asyncTask = new AsyncTaskDocuments();
            asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS);
            System.out.println("Started to fetch Documents Count");
            // }

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Failed to fetch Documents Count\n" + e);
        }
    }

    private void getGIFCount() {

        try {
            //if(new File(WHATSAPP_MEDIA_GIF).exists()){
            AsyncTaskGIF asyncTask = new AsyncTaskGIF();
            asyncTask.execute(WHATSAPP_MEDIA_GIF);
            System.out.println("Started to fetch GIF Count");
            //}

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Failed to fetch GIF Count\n" + e);
        }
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
        try {

            //if(new File(WHATSAPP_MEDIA_VIDEOS).exists()){
            AsyncTaskVideos asyncTask = new AsyncTaskVideos();
            asyncTask.execute(WHATSAPP_MEDIA_VIDEOS);
            System.out.println("Started to fetch Videos Count");
            // }

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Failed to fetch Videos Count\n" + e);
        }

    }

    private void getPhotosCount() {

        try {
            //if(new File(WHATSAPP_MEDIA_PHOTOS).exists()){
            AsyncTaskPhotos asyncTask = new AsyncTaskPhotos();
            asyncTask.execute(WHATSAPP_MEDIA_PHOTOS);
            System.out.println("Started to fetch Photos Count");
            // }

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Failed to fetch Photos Count\n" + e);
        }

    }

    private void getWhatsappMediaFoldersMemory() {


        try {

            if (new File(WHATSAPP_MEDIA).exists()) {
                AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                asyncTask.execute(WHATSAPP_MEDIA_PHOTOS);
                System.out.println("Updating size of all media folder process is started successfully");
            } else {
                Toast.makeText(getApplicationContext(), "No whatsApp related files", Toast.LENGTH_SHORT).show();
                super.onBackPressed();
            }

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Failed to update size of all media folder\n" + e);
        }

//
//        if(Build.VERSION.SDK_INT >= 11) {
//            asyncTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR,WHATSAPP_MEDIA_PHOTOS);
//        } else {
//            asyncTask.execute(WHATSAPP_MEDIA_PHOTOS);
//        }
    }

    public void deleteSentPhotos(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_PHOTOS_SENT;
        //scroll_view.setVisibility(View.GONE);

        askForConfirmationToDelete();

        //delete_popup.setVisibility(View.VISIBLE);
    }

    public void deleteReceivedPhotos(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_PHOTOS_RECEIVED;
        //scroll_view.setVisibility(View.GONE);
        askForConfirmationToDelete();
        //delete_popup.setVisibility(View.VISIBLE);
    }

    public void deleteReceivedGif(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_GIF_RECEIVED;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteSentGif(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_GIF_SENT;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteReceivedDocuments(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_DOCUMENTS_RECEIVED;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteSentDocuments(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_DOCUMENTS_SENT;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteSentAudios(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);

        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_AUDIO_SENT;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteReceivedAudios(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);

        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_AUDIO_RECEIVED;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteStickers(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_STICKERS;
        //scroll_view.setVisibility(View.GONE);
        // delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();

    }

    public void deleteVoiceNotes(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_VOICE_NOTES;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteSentVideos(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_VIDEOS_SENT;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void deleteReceivedVideos(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        REQUESTED_FILES_TO_BE_DELETED = DELETE_WHATSAPP_MEDIA_VIDEOS_RECEIVED;
        //scroll_view.setVisibility(View.GONE);
        //delete_popup.setVisibility(View.VISIBLE);
        askForConfirmationToDelete();
    }

    public void goBack(View view) {
        super.onBackPressed();
        stopAllTasks();
    }

    public void openPhotos(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "PHOTOS");
        in.putExtra("path", WHATSAPP_MEDIA_PHOTOS);
        startActivity(in);
    }

    public void openVideos(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "VIDEOS");
        in.putExtra("path", WHATSAPP_MEDIA_VIDEOS);
        startActivity(in);
    }

    public void openDocuments(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "DOCUMENTS");
        in.putExtra("path", WHATSAPP_MEDIA_DOCUMENTS);
        startActivity(in);
    }

    public void openGif(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "GIF");
        in.putExtra("path", WHATSAPP_MEDIA_GIF);
        startActivity(in);
    }

    public void openAudio(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "AUDIO");
        in.putExtra("path", WHATSAPP_MEDIA_AUDIO);
        startActivity(in);
    }

    public void openVoiceNotes(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "VOICE NOTES");
        in.putExtra("path", WHATSAPP_MEDIA_VOICE_NOTES);
        startActivity(in);
    }

    public void openStickers(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        Intent in = new Intent(Memory_Manager.this, ViewFiles_GridView.class);
        in.putExtra("title", "STICKERS");
        in.putExtra("path", WHATSAPP_MEDIA_STICKERS);
        startActivity(in);
    }

    public void openMemoryManagerInfo(View view) {
        new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_MEMORY_MANAGER);
    }


    private class AsyncTask_WhatsappMediaFoldersMemory extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            System.out.println("AsyncTask_WhatsappMediaFoldersMemory process Started");

        }

        @Override
        protected Long doInBackground(String... paths) {
            Long result = null;

            try {
                File file = new File(paths[0]);
                result = getFolderSize(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                System.out.println("ERROR IN AsyncTask_WhatsappMediaFoldersMemory Process");

            }

            return result;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {
                if (!Photos_Calculated) {

                    if (Photos_Calculated_for_received) {

                        System.out.println("Calculating sent photos size");

                        runOnUiThread(() -> {
                            sent_photos_size_TV.setText(convertToStringRepresentation(aLong));
                        });


                        Photos_Calculated = true;
                        Videos_Calculated = true;


                        runOnUiThread(() -> {
                            received_photos_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));

                            //    photo_card_RL.setVisibility(View.VISIBLE);
                            scroll_view.setBackgroundResource(android.R.color.transparent);
                        });


                        getStickersCount();
                        getVoiceCount();


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS);
                    } else {

                        System.out.println("Calculating received photos size");

                        Photos_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            photos_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_PHOTOS + "/Sent");


                    }

                } else if (Videos_Calculated) {
                    if (Videos_Calculated_for_received) {

                        System.out.println("Calculating sent videos size");


                        Videos_Calculated = false;
                        GIF_Calculated = true;

                        runOnUiThread(() -> {
                            sent_videos_size_TV.setText(convertToStringRepresentation(aLong));
                            // video_card_RL.setVisibility(View.VISIBLE);
                            received_videos_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_GIF);
                    } else {
                        System.out.println("Calculating received videos size");

                        Videos_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            videos_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS + "/Sent");


                    }
                } else if (GIF_Calculated) {
                    if (GIF_Calculated_for_received) {

                        System.out.println("Calculating sent gifs size");


                        GIF_Calculated = false;
                        Documents_Calculated = true;

                        runOnUiThread(() -> {
                            sent_gif_size_TV.setText(convertToStringRepresentation(aLong));
                            // gif_card_RL.setVisibility(View.VISIBLE);
                            received_gif_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS);
                    } else {

                        System.out.println("Calculating received gifs size");
                        GIF_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            gif_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_GIF + "/Sent");


                    }

                } else if (Documents_Calculated) {
                    if (Documents_Calculated_for_received) {

                        System.out.println("Calculating sent documents size");


                        Documents_Calculated = false;
                        Audio_Calculated = true;

                        runOnUiThread(() -> {
                            sent_documents_size_TV.setText(convertToStringRepresentation(aLong));
                            // documents_card_RL.setVisibility(View.VISIBLE);
                            received_documents_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_AUDIO);
                    } else {

                        System.out.println("Calculating received documents size");

                        Documents_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            documents_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS + "/Sent");


                    }
                } else if (Audio_Calculated) {
                    if (Audio_Calculated_for_received) {

                        System.out.println("Calculating sent audios size");


                        Audio_Calculated = false;

                        runOnUiThread(() -> {
                            sent_audio_size_TV.setText(convertToStringRepresentation(aLong));
                            received_audio_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                            // audio_card_RL.setVisibility(View.VISIBLE);

                            //animateAndOpenAllCards();
                            progressBarLayout.setVisibility(View.GONE);

                            photo_card_RL.setVisibility(View.VISIBLE);
                            video_card_RL.setVisibility(View.VISIBLE);
                            documents_card_RL.setVisibility(View.VISIBLE);
                            gif_card_RL.setVisibility(View.VISIBLE);
                            audio_card_RL.setVisibility(View.VISIBLE);
                            voice_sticker_LL.setVisibility(View.VISIBLE);

                        });


                        System.out.println("Updating size of all media folder process is ended successfully");

                    } else {

                        System.out.println("Calculating received audios size");

                        Audio_Calculated_for_received = true;

                        temp_memory = aLong;

                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            audios_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_AUDIO + "/Sent");


                    }
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

        }

    }  //big Logic behind it

    private void animateAndOpenAllCards() {

        progressBarLayout.setVisibility(View.GONE);

        int duration = 100;


            if (isCardsAnimated) {

                photo_card_RL.setVisibility(View.VISIBLE);
                documents_card_RL.setVisibility(View.VISIBLE);
                gif_card_RL.setVisibility(View.VISIBLE);
                audio_card_RL.setVisibility(View.VISIBLE);
                voice_sticker_LL.setVisibility(View.VISIBLE);
            } else {

                isCardsAnimated = true;

                photo_card_RL.setVisibility(View.VISIBLE);

       /* documents_card_RL.setVisibility(View.VISIBLE);
        gif_card_RL.setVisibility(View.VISIBLE);
        audio_card_RL.setVisibility(View.VISIBLE);
        voice_sticker_LL.setVisibility(View.VISIBLE);*/

                final TranslateAnimation photocard_anim, videocard_anim, documentcard_aim, gifcard_anim, audiocard_anim, voicenote_sticekrcard_anim;

                int dx=-100;
                videocard_anim = new TranslateAnimation( dx, 0, 0, 0);
                documentcard_aim = new TranslateAnimation( dx, 0, 0, 0);
                gifcard_anim = new TranslateAnimation( dx, 0, 0, 0);
                audiocard_anim = new TranslateAnimation( dx, 0, 0, 0);
                voicenote_sticekrcard_anim = new TranslateAnimation( dx, 0, 0, 0);


                photocard_anim = new TranslateAnimation(dx, 0, 0, 0);
                photocard_anim.setDuration(duration);
                photo_card_RL.setAnimation(photocard_anim);

                Thread thread = new Thread(new Runnable(){
                    @Override
                    public void run(){

                    }
                });
                thread.start();

                photocard_anim.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {

                        video_card_RL.setVisibility(View.VISIBLE);

                        videocard_anim.setDuration(duration);
                        video_card_RL.setAnimation(videocard_anim);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });


                videocard_anim.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        gif_card_RL.setVisibility(View.VISIBLE);

                        gifcard_anim.setDuration(duration);
                        gif_card_RL.setAnimation(gifcard_anim);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });


                gifcard_anim.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        documents_card_RL.setVisibility(View.VISIBLE);

                        documentcard_aim.setDuration(duration);
                        documents_card_RL.setAnimation(documentcard_aim);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });


                documentcard_aim.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        audio_card_RL.setVisibility(View.VISIBLE);

                        audiocard_anim.setDuration(duration);
                        audio_card_RL.setAnimation(audiocard_anim);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });

                audiocard_anim.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        voice_sticker_LL.setVisibility(View.VISIBLE);

                        voicenote_sticekrcard_anim.setDuration(duration);
                        voice_sticker_LL.setAnimation(voicenote_sticekrcard_anim);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });

            }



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


    public long getFolderCount(File dir) {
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

    private class AsyncTaskPhotos extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {
                // sent_photos_count_TV.setTextSize(7);
                sent_photos_count_TV.setText("Calculating");
                // photos_received_count_TV.setTextSize(7);
                photos_received_count_TV.setText("Calculating");
            });


        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            long size = 0;
            try {
                size = getFolderCount(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return size;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            if (!Sent_Photos_Calculated) {

                //  if(new File(WHATSAPP_MEDIA_PHOTOS + "/Sent").exists()){
                AsyncTaskPhotos asyncTask = new AsyncTaskPhotos();
                asyncTask.execute(WHATSAPP_MEDIA_PHOTOS + "/Sent");
                // }

                Sent_Photos_Calculated = true;

                runOnUiThread(() -> {
                    //  photos_received_count_TV.setTextSize(10);

                    String count;
                    if (aLong > 2) {
                        count = (aLong - 2) + " photos";    //beacause recevied folder has SEND and PRIVATE extra folder
                    } else {
                        count = 0 + " photos";
                    }

                    photos_received_count_TV.setText(count);
                });

            } else {

                runOnUiThread(() -> {
                    //  sent_photos_count_TV.setTextSize(10);
                    String count = aLong + " photos";
                    sent_photos_count_TV.setText(count);
                    Sent_Photos_Calculated = false;

                });

            }
        }
    }

    private class AsyncTaskVideos extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {
                //  sent_videos_count_TV.setTextSize(7);
                sent_videos_count_TV.setText("Calculating");
                //  videos_received_count_TV.setTextSize(7);
                videos_received_count_TV.setText("Calculating");
            });

        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);

            long count = 0;
            try {
                count = getFolderCount(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return count;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            if (!Sent_Videos_Calculated) {

                // if(new File(WHATSAPP_MEDIA_VIDEOS+"/Sent").exists()){

                System.out.println("Started to fetch Sent Videos Count");

                AsyncTaskVideos asyncTask = new AsyncTaskVideos();
                asyncTask.execute(WHATSAPP_MEDIA_VIDEOS + "/Sent");
                //  }

                Sent_Videos_Calculated = true;

                runOnUiThread(() -> {

                    String count;
                    if (aLong > 2) {
                        count = (aLong - 2) + " videos";    //beacause recevied folder has SEND and PRIVATE extra folder
                    } else {
                        count = 0 + " videos";
                    }

                    //videos_received_count_TV.setTextSize(10);
                    videos_received_count_TV.setText(count);

                });

            } else {

                runOnUiThread(() -> {
                    // sent_videos_count_TV.setTextSize(10);
                    String count = aLong + " videos";
                    sent_videos_count_TV.setText(count);
                    Sent_Videos_Calculated = false;
                });


            }
        }
    }

    private class AsyncTaskStickers extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderSize(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            sticker_total_memory_TV.setText(convertToStringRepresentation(aLong));
            //voice_sticker_LL.setVisibility(View.VISIBLE);
        }
    }

    private class AsyncTaskGIF extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {
                // sent_gif_count_TV.setTextSize(7);
                sent_gif_count_TV.setText("Calculating");
                //gif_received_count_TV.setTextSize(7);
                gif_received_count_TV.setText("Calculating");
            });
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            long count = 0;
            try {
                count = getFolderCount(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return count;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            if (!Sent_GIF_Calculated) {

                // if(new File(WHATSAPP_MEDIA_GIF+"/Sent").exists()){
                AsyncTaskGIF asyncTask = new AsyncTaskGIF();
                asyncTask.execute(WHATSAPP_MEDIA_GIF + "/Sent");
                //}

                Sent_GIF_Calculated = true;

                runOnUiThread(() -> {
                    String count;
                    if (aLong > 2) {
                        count = (aLong - 2) + " Gifs";    //beacause recevied folder has SEND and PRIVATE extra folder
                    } else {
                        count = 0 + " Gifs";
                    }

                    // gif_received_count_TV.setTextSize(10);
                    gif_received_count_TV.setText(count);
                });


            } else {

                runOnUiThread(() -> {
                    // sent_gif_count_TV.setTextSize(10);
                    String count = aLong + " Gifs";
                    sent_gif_count_TV.setText(count);
                    Sent_GIF_Calculated = false;
                });


            }
        }
    }

    private class AsyncTaskVoice extends AsyncTask<String, String, Long> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            return getFolderSize(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);
            voice_total_memory.setText(convertToStringRepresentation(aLong));
        }
    }

    private class AsyncTaskDocuments extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {
                // sent_documents_count_TV.setTextSize(7);
                sent_documents_count_TV.setText("Calculating");
                //documents_received_count_TV.setTextSize(7);
                documents_received_count_TV.setText("Calculating");
            });

        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);
            long count = getFolderCount(file);
            return count;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            if (!Sent_Documents_Calculated) {

                // if(new File(WHATSAPP_MEDIA_DOCUMENTS+"/Sent").exists()){
                AsyncTaskDocuments asyncTask = new AsyncTaskDocuments();
                asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS + "/Sent");
                //}

                Sent_Documents_Calculated = true;

                runOnUiThread(() -> {

                    String count;
                    if (aLong > 2) {
                        count = (aLong - 2) + " documents";    //beacause recevied folder has SEND and PRIVATE extra folder
                    } else {
                        count = 0 + " documents";
                    }
                    //    documents_received_count_TV.setTextSize(10);
                    documents_received_count_TV.setText(count);
                });


            } else {

                runOnUiThread(() -> {
                    String count = aLong + " documents";
                    //  sent_documents_count_TV.setTextSize(10);
                    sent_documents_count_TV.setText(count);
                    Sent_Documents_Calculated = false;
                });


            }
        }
    }

    private class AsyncTaskAudio extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {
                //  sent_audio_count_TV.setTextSize(7);
                sent_audio_count_TV.setText("Calculating");
                //  audio_received_count_TV.setTextSize(7);
                audio_received_count_TV.setText("Calculating");
            });

        }

        @Override
        protected Long doInBackground(String... paths) {
            File file = new File(paths[0]);

            long count = getFolderCount(file);
            return count;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            if (!Sent_Audio_Calculated) {

                //if(new File(WHATSAPP_MEDIA_AUDIO+"/Sent").exists()){
                AsyncTaskAudio asyncTask = new AsyncTaskAudio();
                asyncTask.execute(WHATSAPP_MEDIA_AUDIO + "/Sent");
                // }

                Sent_Audio_Calculated = true;

                runOnUiThread(() -> {
                    String count;
                    if (aLong > 2) {
                        count = (aLong - 2) + " audios";    //beacause recevied folder has SEND and PRIVATE extra folder
                    } else {
                        count = 0 + " audios";
                    }
                    //   audio_received_count_TV.setTextSize(10);
                    audio_received_count_TV.setText(count);
                });

            } else {

                runOnUiThread(() -> {
                    String count = aLong + " audios";
                    //   sent_audio_count_TV.setTextSize(10);
                    sent_audio_count_TV.setText(count);
                    Sent_Audio_Calculated = false;
                });

            }
        }
    }

    private class AsyncTask_DeleteFiles extends AsyncTask<String, String, Boolean> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Boolean doInBackground(String... paths) {

            return deleteFilesInFolder(paths[0]);
        }

        @Override
        protected void onPostExecute(Boolean result) {
            super.onPostExecute(result);

            System.out.println("Delete post execute result: " + result);

            if (result) {

                try {

                    runOnUiThread(() -> {
                        scroll_view.setVisibility(View.VISIBLE);
//                        Snackbar snackbar = Snackbar
//                                .make(root_layout, "Deleted!", Snackbar.LENGTH_LONG);
//                        snackbar.show();

                        new SnackBar_Shower(root_layout).show("Deleted!");

                    });


                    System.out.println("\n\nPOST FILE DELETION PROCESS\n\n");
                    initializeVariablesForAsyncTask();
                    System.out.println("Initialization of variable completed");
                    AsyncTask_Update_deleted_Directory asyncTask = new AsyncTask_Update_deleted_Directory();
                    asyncTask.execute(WHATSAPP_MEDIA_PHOTOS);

                    System.out.println("Started to update deleted directory size");

                    AsyncTask_Update_deleted_Directory_Count asyncTask2 = new AsyncTask_Update_deleted_Directory_Count();
                    asyncTask2.execute(WHATSAPP_MEDIA_PHOTOS);

                    System.out.println("Started to update deleted directory count");

                    AsyncTask_Update_InternalStorage asyncTask3 = new AsyncTask_Update_InternalStorage();
                    asyncTask3.execute(Environment.getExternalStorageDirectory().toString());

                    System.out.println("Started to update internal storage");

                    AsyncTask_Update_WhatsappMediaStorage asyncTask4 = new AsyncTask_Update_WhatsappMediaStorage();
                    asyncTask4.execute(WHATSAPP_MEDIA);

                    System.out.println("Started to update whatsapp media");

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    System.out.println("\n\nERROR IN POST FILE DELETION PROCESS\n\n");
                }


            }

            runOnUiThread(() -> {
                scroll_view.setVisibility(View.VISIBLE);
            });


        }
    }

    private class AsyncTask_Update_WhatsappMediaStorage extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            File file = new File(paths[0]);
            return getFolderSize(file);

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            try {
                Log.d("SIZE_RECEIVED IN KB", "Size: " + aLong);
                int size = (int) KBToMB(aLong);
                Log.d("SIZE_CONVERTED INTO MB", "Size: " + size);
                Total_Swhatsapp_Size_in_MB = size;
                memory_guage.setValue(size);
                //total_Media_Size_TV.setText(convertToStringRepresentation(aLong));
                TOTAL_MEDIA_SIZE = convertToStringRepresentation(aLong);
                // whatsapp_memory_TV.setTextSize(20);
                whatsapp_memory_TV.setText(TOTAL_MEDIA_SIZE);

                if (TOTAL_MEDIA_SIZE != null && TOTAL_STORAGE_SIZE != null) {
                    total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE);

                    //   if(Total_Storage_Size_in_MB!=null && Total_Swhatsapp_Size_in_MB!=null )
                    //   {
                    total_Media_Size_TV.setText(String.valueOf(percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB)) + "%");
                    Log.d("PER", "PER: " + percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB));
                    //  }
                }


                Log.d("TOTAL_MEDIA_SIZE", "Size: " + aLong);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }
    }

    private class AsyncTask_Update_InternalStorage extends AsyncTask<String, String, Long> {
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
            try {
                memory_guage.setStartValue(0);
                //memory_guage.setEndValue(aLong.intValue());


                int size = (int) KBToMB(aLong);
                Total_Storage_Size_in_MB = size;
                memory_guage.setEndValue(size);

                TOTAL_STORAGE_SIZE = convertToStringRepresentation(aLong);
                // total_memory_TV.setTextSize(20);
                total_memory_TV.setText(TOTAL_STORAGE_SIZE);

                if (TOTAL_MEDIA_SIZE != null && TOTAL_STORAGE_SIZE != null) {
                    total_Media_Size_Range_TV.setText(TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE);
                    // if(Total_Storage_Size_in_MB!=0 && Total_Swhatsapp_Size_in_MB!=0 )
                    // {
                    total_Media_Size_TV.setText(String.valueOf(percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB)) + "%");
                    Log.d("PER", "PER: " + percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB));
                    //}
                }


                Log.d("TOTAL_STORAGE_SIZE", "Size: " + size);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }
    }

    private class AsyncTask_Update_deleted_Directory_Count extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... strings) {
            File file = new File(strings[0]);
            return getFolderCount(file);
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {
                if (!is_Photos_Counted) {
                    if (!Sent_Photos_Calculated) {
                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_PHOTOS + "/Sent");
                        Sent_Photos_Calculated = true;

                        String count;
                        if (aLong > 2) {
                            count = (aLong - 2) + " photos";    //beacause recevied folder has SEND and PRIVATE extra folder
                        } else {
                            count = 0 + " photos";
                        }


                        // photos_received_count_TV.setTextSize(10);
                        photos_received_count_TV.setText(count);
                    } else {

                        //sent_photos_count_TV.setTextSize(10);
                        String count = aLong + " photos";
                        sent_photos_count_TV.setText(count);
                        Sent_Photos_Calculated = false;
                        is_Photos_Counted = true;
                        is_Videos_Counted = true;  //last segment

                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS);
                    }

                } else if (is_Videos_Counted) {
                    if (!Sent_Videos_Calculated) {
                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS + "/Sent");
                        Sent_Videos_Calculated = true;

                        String count;
                        if (aLong > 2) {
                            count = (aLong - 2) + " videos";    //beacause recevied folder has SEND and PRIVATE extra folder
                        } else {
                            count = 0 + " videos";
                        }

                        // videos_received_count_TV.setTextSize(10);
                        videos_received_count_TV.setText(count);
                    } else {

                        //sent_videos_count_TV.setTextSize(10);
                        String count = aLong + " videos";
                        sent_videos_count_TV.setText(count);
                        Sent_Videos_Calculated = false;
                        is_GIF_Counted = true;

                        is_Videos_Counted = false;  //last segment

                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_GIF);
                    }

                } else if (is_GIF_Counted) {
                    if (!Sent_GIF_Calculated) {
                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_GIF + "/Sent");
                        Sent_GIF_Calculated = true;

                        String count;
                        if (aLong > 2) {
                            count = (aLong - 2) + " Gifs";    //beacause recevied folder has SEND and PRIVATE extra folder
                        } else {
                            count = 0 + " Gifs";
                        }

                        //gif_received_count_TV.setTextSize(10);
                        gif_received_count_TV.setText(count);
                    } else {

                        //sent_gif_count_TV.setTextSize(10);
                        String count = aLong + " Gifs";
                        sent_gif_count_TV.setText(count);
                        Sent_GIF_Calculated = false;
                        is_GIF_Counted = false;
                        is_Documents_Counted = true;

                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS);
                    }
                } else if (is_Documents_Counted) {
                    if (!Sent_Documents_Calculated) {
                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS + "/Sent");
                        Sent_Documents_Calculated = true;

                        String count;
                        if (aLong > 2) {
                            count = (aLong - 2) + " documents";    //beacause recevied folder has SEND and PRIVATE extra folder
                        } else {
                            count = 0 + " documents";
                        }

                        //documents_received_count_TV.setTextSize(10);
                        documents_received_count_TV.setText(count);
                    } else {

                        // sent_documents_count_TV.setTextSize(10);
                        String count = aLong + " documents";
                        sent_documents_count_TV.setText(count);
                        Sent_Documents_Calculated = false;
                        is_Documents_Counted = false;
                        is_Audio_Counted = true;

                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_AUDIO);
                    }
                } else if (is_Audio_Counted) {
                    if (!Sent_Audio_Calculated) {
                        AsyncTask_Update_deleted_Directory_Count asyncTask = new AsyncTask_Update_deleted_Directory_Count();
                        asyncTask.execute(WHATSAPP_MEDIA_AUDIO + "/Sent");
                        Sent_Audio_Calculated = true;

                        String count;
                        if (aLong > 2) {
                            count = (aLong - 2) + " audios";    //beacause recevied folder has SEND and PRIVATE extra folder
                        } else {
                            count = 0 + " audios";
                        }

                        // audio_received_count_TV.setTextSize(10);
                        audio_received_count_TV.setText(count);
                    } else {

                        // sent_audio_count_TV.setTextSize(10);
                        String count = aLong + " audios";
                        sent_audio_count_TV.setText(count);
                        Sent_Audio_Calculated = false;

                        System.out.println("FILES COUNT UPDATED AFTER DELETION");
                    }

                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }
    }

    private class AsyncTask_Update_deleted_Directory extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            Long result = null;

            try {
                File file = new File(paths[0]);
                result = getFolderSize(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                System.out.println("ERROR IN AsyncTask_WhatsappMediaFoldersMemory Process");

            }

            return result;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {
                if (!Photos_Calculated) {

                    if (Photos_Calculated_for_received) {

                        System.out.println("Calculating sent photos");

                        runOnUiThread(() -> {
                            sent_photos_size_TV.setText(convertToStringRepresentation(aLong));
                        });


                        Photos_Calculated = true;
                        Videos_Calculated = true;

                        getPhotosCount();
                        getVideosCount();
                        getGIFCount();
                        getDocumentsCount();
                        getAudioCount();
                        getStickersCount();
                        getVoiceCount();
                        getTotalPhoneMemory();
                        getWhatsappMediaMemory();


                        runOnUiThread(() -> {
                            received_photos_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                            photo_card_RL.setVisibility(View.VISIBLE);
                            scroll_view.setBackgroundResource(android.R.color.transparent);
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS);
                    } else {

                        System.out.println("Calculating received photos");

                        Photos_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            photos_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_PHOTOS + "/Sent");


                    }

                } else if (Videos_Calculated) {
                    if (Videos_Calculated_for_received) {

                        System.out.println("Calculating sent videos");

                        sent_videos_size_TV.setText(convertToStringRepresentation(aLong));
                        Videos_Calculated = false;
                        GIF_Calculated = true;

                        runOnUiThread(() -> {
                            video_card_RL.setVisibility(View.VISIBLE);

                            received_videos_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_GIF);
                    } else {
                        System.out.println("Calculating received videos");

                        Videos_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            videos_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_VIDEOS + "/Sent");


                    }
                } else if (GIF_Calculated) {
                    if (GIF_Calculated_for_received) {

                        System.out.println("Calculating sent gifs");


                        GIF_Calculated = false;
                        Documents_Calculated = true;

                        runOnUiThread(() -> {
                            sent_gif_size_TV.setText(convertToStringRepresentation(aLong));
                            gif_card_RL.setVisibility(View.VISIBLE);
                            received_gif_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS);
                    } else {

                        System.out.println("Calculating received gifs");
                        GIF_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            gif_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_GIF + "/Sent");


                    }

                } else if (Documents_Calculated) {
                    if (Documents_Calculated_for_received) {

                        System.out.println("Calculating sent documents");


                        Documents_Calculated = false;
                        Audio_Calculated = true;

                        runOnUiThread(() -> {
                            sent_documents_size_TV.setText(convertToStringRepresentation(aLong));
                            documents_card_RL.setVisibility(View.VISIBLE);
                            received_documents_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_AUDIO);
                    } else {

                        System.out.println("Calculating received documents");

                        Documents_Calculated_for_received = true;

                        temp_memory = aLong;
                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            documents_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_DOCUMENTS + "/Sent");


                    }
                } else if (Audio_Calculated) {
                    if (Audio_Calculated_for_received) {

                        System.out.println("Calculating sent audios");

                        Audio_Calculated = false;


                        runOnUiThread(() -> {
                            sent_audio_size_TV.setText(convertToStringRepresentation(aLong));
                            received_audio_size_TV.setText(convertToStringRepresentation(temp_memory - aLong));
                            audio_card_RL.setVisibility(View.VISIBLE);
                        });

                        System.out.println("AsyncTask_WhatsappMediaFoldersMemory process Ended");

                    } else {

                        System.out.println("Calculating received audios");

                        Audio_Calculated_for_received = true;

                        temp_memory = aLong;

                        temp_total_memory = aLong;

                        runOnUiThread(() -> {
                            audios_total_memory_TV.setText(convertToStringRepresentation(temp_total_memory));
                        });


                        AsyncTask_WhatsappMediaFoldersMemory asyncTask = new AsyncTask_WhatsappMediaFoldersMemory();
                        asyncTask.execute(WHATSAPP_MEDIA_AUDIO + "/Sent");


                    }
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


        }
    }

    private void getTotalPhoneMemory() {
        try {

            if (new File(Environment.getExternalStorageDirectory().toString()).exists()) {
                AsyncTask_InternalStorage asyncTask = new AsyncTask_InternalStorage();
                asyncTask.execute(Environment.getExternalStorageDirectory().toString());
                System.out.println("Started to fetch internal storage size");
            }

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Failed to fetch internal storage size\n" + e);
        }

    }

    private void getWhatsappMediaMemory() {
        try {

            if (new File(WHATSAPP_MEDIA).exists()) {

                AsyncTask_WhatsappMediaStorage asyncTask = new AsyncTask_WhatsappMediaStorage();
                asyncTask.execute(WHATSAPP_MEDIA);
                System.out.println("Started to fetch Whatsapp media storage size");
            } else {
                Toast.makeText(getApplicationContext(), "No whatsApp related files", Toast.LENGTH_SHORT).show();
            }


        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Failed to fetch Whatsapp media storage size\n" + e);
        }

    }

    private class AsyncTask_InternalStorage extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            File path = new File(paths[0]);
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSize();
            long totalBlocks = stat.getBlockCount();
            return totalBlocks * blockSize;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            runOnUiThread(() -> {

                try {


                    runOnUiThread(() -> {
                        memory_guage.setStartValue(0);
                        int size = (int) KBToMB(aLong);
                        Total_Storage_Size_in_MB = size;
                        memory_guage.setEndValue(size);

                        TOTAL_STORAGE_SIZE = convertToStringRepresentation(aLong);
                        // total_memory_TV.setTextSize(20);
                        total_memory_TV.setText(TOTAL_STORAGE_SIZE);
                    });


                    if (TOTAL_MEDIA_SIZE != null && TOTAL_STORAGE_SIZE != null) {

                        String range = TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE;

                        total_Media_Size_Range_TV.setText(range);

                        // if(Total_Storage_Size_in_MB!=0 && Total_Swhatsapp_Size_in_MB!=0 )
                        //  {

                        int percent_int = percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB);
                        String percent = percent_int + "%";

                        timer_count = 0;

                        try {
                            Timer timer = new Timer();
                            TimerTask t = new TimerTask() {
                                @Override
                                public void run() {

                                    if (timer_count == percent_int) {
                                        timer.cancel();
                                        timer_count = 0;
                                    } else {
                                        timer_count++;
                                        String data = timer_count + "%";

                                        runOnUiThread(() -> {

                                            total_Media_Size_TV.setText(data);

                                        });
                                    }

                                }
                            };
                            timer.scheduleAtFixedRate(t, 20, 50);


                        } catch (Exception e) {
                            e.printStackTrace();
                            total_Media_Size_TV.setText(percent);
                        }


                        Log.d("PER", "PER: " + percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB));
                        // }
                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

            });

            //Log.d("TOTAL_STORAGE_SIZE", "Size: "+size);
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

            long folderSize = 0;
            try {
                folderSize = getFolderSize(file);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            return folderSize;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            runOnUiThread(() -> {

                try {
                    Log.d("SIZE_RECEIVED IN KB", "Size: " + aLong);
                    int size = (int) KBToMB(aLong);
                    Log.d("SIZE_CONVERTED INTO MB", "Size: " + size);
                    Total_Swhatsapp_Size_in_MB = size;
                    memory_guage.setValue(size);
                    //total_Media_Size_TV.setText(convertToStringRepresentation(aLong));
                    TOTAL_MEDIA_SIZE = convertToStringRepresentation(aLong);
                    // whatsapp_memory_TV.setTextSize(20);
                    whatsapp_memory_TV.setText(TOTAL_MEDIA_SIZE);

                    if (TOTAL_MEDIA_SIZE != null && TOTAL_STORAGE_SIZE != null) {

                        String range = TOTAL_MEDIA_SIZE + " / " + TOTAL_STORAGE_SIZE;

                        total_Media_Size_Range_TV.setText(range);

                        // if(Total_Storage_Size_in_MB!=0 && Total_Swhatsapp_Size_in_MB!=0 )
                        // {

                        int percent_int = percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB);
                        String percent = percent_int + "%";

                        timer_count = 0;

                        try {
                            Timer timer = new Timer();
                            TimerTask t = new TimerTask() {
                                @Override
                                public void run() {

                                    if (timer_count == percent_int) {
                                        timer.cancel();
                                        timer_count = 0;
                                    } else {
                                        timer_count++;
                                        String data = timer_count + "%";

                                        runOnUiThread(() -> {
                                            total_Media_Size_TV.setText(data);

                                        });
                                    }

                                }
                            };
                            timer.scheduleAtFixedRate(t, 20, 50);
                        } catch (Exception e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            e.printStackTrace();
                            total_Media_Size_TV.setText(percent);
                        }
                        Log.d("PER", "PER: " + percent(Total_Swhatsapp_Size_in_MB, Total_Storage_Size_in_MB));
                        // }
                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

            });


            //Log.d("TOTAL_MEDIA_SIZE", "Size: "+size);
        }
    }

    public long KBToMB(long KB) {
        long MB = 1024L * 1024L;
        return KB / MB;
    }

    public long getFolderSize(File dir) {
        long size = 0;


        if (dir.exists()) {
            for (File file : dir.listFiles()) {
                if (file.isFile()) {
                    //System.out.println(file.getName() + " " + file.length());
                    size += file.length();
                } else
                    size += getFolderSize(file);
            }
        } else {
            size = 0;

        }


        return size;
    }

    public boolean deleteFilesInFolder(String path) {

        Boolean result = false;

        try {
            File f = new File(path);

            if (f.exists()) {
                File[] flist = f.listFiles();
                System.out.println("DELETING ALL FILES IN THIS PATH : " + f.getAbsolutePath());
                System.out.println("FILE CONTAINS " + flist.length + " FILES");

                for (int i = 0; i < flist.length; i++) {
                    if (flist[i].isDirectory()) {
                        if (path.contains("WhatsApp Voice Notes")) {
                            System.out.println("Deleting directory " + flist[i].getAbsolutePath());
                            deleteRecursive(flist[i]);

                        }
                    } else {
                        flist[i].delete();
                    }
                }

                result = true;


            } else {
                result = false;
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        return result;
    }


    void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory())
            for (File child : fileOrDirectory.listFiles())
                deleteRecursive(child);

        fileOrDirectory.delete();
    }

    int percent(int a, int b) {
        float percentage = ((float) a) / b;
        Log.d("PERCENT", "percent: " + a + " " + b + " " + Integer.parseInt(String.valueOf(percentage * 100).substring(0, String.valueOf(percentage * 100).indexOf("."))));
        return Integer.parseInt(String.valueOf(percentage * 100).substring(0, String.valueOf(percentage * 100).indexOf(".")));
    }

    void stopAllTasks() {
        AsyncTaskPhotos asyncTask1 = new AsyncTaskPhotos();

        asyncTask1.cancel(true);


        AsyncTaskAudio asyncTask2 = new AsyncTaskAudio();

        asyncTask2.cancel(true);


        AsyncTaskDocuments asyncTask3 = new AsyncTaskDocuments();

        asyncTask3.cancel(true);


        AsyncTaskGIF asyncTask4 = new AsyncTaskGIF();

        asyncTask4.cancel(true);


        AsyncTaskVoice asyncTask5 = new AsyncTaskVoice();

        asyncTask5.cancel(true);


        AsyncTaskStickers asyncTask6 = new AsyncTaskStickers();

        asyncTask6.cancel(true);


        AsyncTaskVideos asyncTask7 = new AsyncTaskVideos();

        asyncTask7.cancel(true);


        AsyncTask_WhatsappMediaFoldersMemory asyncTask8 = new AsyncTask_WhatsappMediaFoldersMemory();

        asyncTask8.cancel(true);


        AsyncTask_InternalStorage asyncTask9 = new AsyncTask_InternalStorage();

        asyncTask9.cancel(true);


        AsyncTask_WhatsappMediaStorage asyncTask10 = new AsyncTask_WhatsappMediaStorage();

        asyncTask10.cancel(true);


    }

    public void initializeVariablesForAsyncTask() {
        Sent_Photos_Calculated = false;
        Sent_Videos_Calculated = false;
        Sent_GIF_Calculated = false;
        Sent_Audio_Calculated = false;
        Sent_Documents_Calculated = false;

        Photos_Calculated = false;
        Videos_Calculated = false;
        GIF_Calculated = false;
        Audio_Calculated = false;
        Documents_Calculated = false;
        Photos_Calculated_for_received = false;
        Videos_Calculated_for_received = false;
        GIF_Calculated_for_received = false;
        Audio_Calculated_for_received = false;
        Documents_Calculated_for_received = false;


        temp_memory = 0;
        temp_total_memory = 0;

        is_Photos_Counted = false;
        is_Videos_Counted = false;
        is_GIF_Counted = false;
        is_Documents_Counted = false;
        is_Audio_Counted = false;
        is_Stickers_Counted = false;
        is_Voice_Counted = false;

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        stopAllTasks();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PHONE_AUTHENTICATION) {

            if (resultCode == RESULT_OK) {
                //use the key for the actual authentication flow
                Toast.makeText(this, "Confirmed and authenticated", Toast.LENGTH_SHORT).show();
                deleteRequestedFiles();
            } else {
                // The user canceled or didn’t complete the lock screen
                // operation. Go to error/cancellation flow.
                Toast.makeText(this, "Authentication failed", Toast.LENGTH_SHORT).show();
                notAgreed_AuthenticationFailed();
            }
        }
    }

    public void deleteRequestedFiles() {

        System.out.println("############# AGREED  AND  AUTHENTICATED  ##################");

        System.out.println("REQUESTED_FILES_TO_BE_DELETED: " + REQUESTED_FILES_TO_BE_DELETED);

        new SnackBar_Shower(root_layout).show("Deletion in progress...");

        AsyncTask_DeleteFiles asyncTask = new AsyncTask_DeleteFiles();
        asyncTask.execute(REQUESTED_FILES_TO_BE_DELETED);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        System.out.println("MEMORY MANAGER DESTROYED: ");
    }

    public void notAgreed_AuthenticationFailed() {


        System.out.println("!!!!!!!!!!!!!!!!!! NOT AGREED  AND  AUTHENTICATION FAILED  !!!!!!!!!!!!!!!!!!!!!!");
        scroll_view.setVisibility(View.VISIBLE);

//        Snackbar snackbar = Snackbar
//                .make(root_layout, "Delete failed!", Snackbar.LENGTH_LONG);
//        snackbar.show();

        new SnackBar_Shower(root_layout).show("Delete failed!");
    }

    private void askForConfirmationToDelete() {
        AppNotice notice = new AppNotice(Memory_Manager.this);
        notice.setCancelable(true);
        notice.setGravityCenter();
        notice.askForConfirmationToDelete(this, Constants.approachingClassForConfirmToDelete_MEMORY_MANAGER);

    }

    private void setScrollListener() {

        scroll_view.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int dx, int dy, int oldScrollX, int oldScrollY) {
                if (dy > 0) {
                    System.out.println("RecyclerView scrolled: scroll up!");
                } else {
                    System.out.println("RecyclerView scrolled: scroll down!");
                }
            }
        });


    }


}
