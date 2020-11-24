package com.cradoapps.whatsapp_toolkit.activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;


import com.balysv.materialripple.MaterialRippleLayout;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.Listeners.OnSwipeTouchListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.ClickEffectBouncer;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.Utils.PhoneDisplayHelper;
import com.cradoapps.whatsapp_toolkit.data.FilesData;
import com.cradoapps.whatsapp_toolkit.Utils.FileOperations;
import com.wang.avi.AVLoadingIndicatorView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class VideoViewerActivity extends AppCompatActivity {

    int position;
    private static ArrayList<File> videos;
    String path;

    TextView shareFiles;
    MaterialRippleLayout shareLayout,saveLayout;
    AVLoadingIndicatorView shareAviLoader;

    VideoView videoView;

    boolean isPlaying=true;

    public static String INTENT_KEY_SAVE="isSaveBtnRequired";
    public static String INTENT_KEY_SHARE="isShareBtnRequired";
    Boolean isSaveBtnRequired=false;
    Boolean isShareBtnRequired=false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_video_viewer);

        try {
            PhoneDisplayHelper.makeStatusBarTextColorAsBlack(this);
            PhoneDisplayHelper.makeAsFullScreenActivity(this);
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));


        shareLayout = findViewById(R.id.shareLayout);
        shareAviLoader=findViewById(R.id.shareAviLoader);
        shareAviLoader.show();
        shareFiles=findViewById(R.id.shareFiles);
        saveLayout=findViewById(R.id.saveLayout);
        videoView=findViewById(R.id.videoView);

        try {
            if (FilesData.getRecentOrSaved().equals("recent")) {

                videos = FilesData.getWhatsAppFilesVideos();

            } else {

                videos = FilesData.getSavedFilesVideos();
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);

        }


        try {
            position = getIntent().getExtras().getInt("position");
            path = getIntent().getExtras().getString("path");
            isSaveBtnRequired = getIntent().getExtras().getBoolean(INTENT_KEY_SAVE);
            isShareBtnRequired = getIntent().getExtras().getBoolean(INTENT_KEY_SHARE);

            if (!isSaveBtnRequired) {
                saveLayout.setVisibility(View.GONE);
            }
            else{
                saveLayout.setVisibility(View.VISIBLE);
            }

            if (!isShareBtnRequired) {
                shareLayout.setVisibility(View.GONE);
            }
            else{
                shareLayout.setVisibility(View.VISIBLE);
            }

        } catch (NullPointerException e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            Toast.makeText(this, getString(R.string.imageviewer_error), Toast.LENGTH_SHORT).show();
        }



        if (path.length() < 3) {
            videoView.setVideoPath(videos.get(position).getPath());
            path = videos.get(position).getPath();
        } else {
            videoView.setVideoPath(path);
        }

        MediaController mc = new MediaController(this, false);
        videoView.setMediaController(mc);
        videoView.setFitsSystemWindows(true);
        mc.show(0);
        mc.setVisibility(View.GONE);
        mc.setAnchorView(videoView);
        videoView.start();


        mc.setPrevNextListeners(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // next button clicked
                if ((videos.size() - 1) == position) {
                    position = 0;
                    videoView.setVideoPath(videos.get(position).getPath());
                    videoView.start();

                } else {
                    videoView.setVideoPath(videos.get(++position).getPath());
                    videoView.start();
                }

            }
        }, new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (position == 0) {
                    position = videos.size() - 1;
                    videoView.setVideoPath(videos.get(position).getPath());
                    videoView.start();
                } else {

                    videoView.setVideoPath(videos.get(--position).getPath());
                    videoView.start();

                }

            }
        });


//        videoView.setOnTouchListener(new OnSwipeTouchListener(VideoViewerActivity.this) {
//            public void onSwipeTop() {
//                // Toast.makeText(ImageViewerActivity.this, "top", Toast.LENGTH_SHORT).show();
//            }
//
//            public void onSwipeRight() {
//                // Toast.makeText(ImageViewerActivity.this, "right", Toast.LENGTH_SHORT).show();
//            }
//
//            public void onSwipeLeft() {
//                // Toast.makeText(ImageViewerActivity.this, "left", Toast.LENGTH_SHORT).show();
//            }
//
//            public void onSwipeBottom() {
//                // Toast.makeText(ImageViewerActivity.this, "bottom", Toast.LENGTH_SHORT).show();
//                VideoViewerActivity.super.onBackPressed();
//            }
//
//        });


    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }


    public void saveThisStory(View view) throws IOException {
        try {
            ClickEffectBouncer.animate(getApplicationContext(),view);
            saveLayout.setVisibility(View.GONE);
            File file = new File(path);
            FileOperations.saveAndRefreshFiles(file);
            Toast.makeText(getApplicationContext(), "Saved to "+ Constants.MY_FILES_ACTIVITY_LABEL+"/"+Constants.WHATSAPP_STATUS_ACTIVITY_LABEL, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Toast.makeText(getApplicationContext(), "Something went wroung", Toast.LENGTH_SHORT).show();
        }

    }


    public void shareThisStory(View view) {
        try {
            //ClickEffectBouncer.animate(getApplicationContext(),view);
            shareFiles.setVisibility(View.GONE);
            shareAviLoader.setVisibility(View.VISIBLE);
            File file = new File(path);
            shareFile(file);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Toast.makeText(getApplicationContext(), "Something went wrong" , Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        shareFiles.setVisibility(View.VISIBLE);
        shareAviLoader.setVisibility(View.GONE);
    }

    public void shareFile(File file) {
        try {
            ArrayList<Uri> uris = new ArrayList<>();


            Uri fileURI = FileProvider.getUriForFile(
                    getApplicationContext(),
                    getApplicationContext()
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);


            Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

            intent.setType("video/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            startActivityForResult(Intent.createChooser(intent, "Sharing " + uris.size() + " files.."), 200);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }


    }

    public void playOrPause(View view) {

        if(isPlaying){
            videoView.pause();
            isPlaying=false;
        }
        else{
            videoView.start();
            isPlaying=true;
        }
    }
}
