package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.OnSwipeTouchListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.data.FilesData;
import com.sundeep.Rado_Whatsapp_Toolkit.filesoperations.FileOperations;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class VideoViewerActivity extends AppCompatActivity {

    int position;
    private static ArrayList<File> videos;
    private AdView mAdView;
    private InterstitialAd mInterstitialAd;
    String path;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_viewer);
        getWindow().setStatusBarColor(ContextCompat.getColor(VideoViewerActivity.this, R.color.black));// set status background white


        //new code for ads

        mInterstitialAd = new InterstitialAd(this);
        mInterstitialAd.setAdUnitId("ca-app-pub-3940256099942544/103317371200");    //IMPORTTANT: image viewr and video viewer only has interestial ads
        //remove 00 at end to show ads
        mInterstitialAd.loadAd(new AdRequest.Builder().build());

        //new

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);


        try
        {
            if(FilesData.getRecentOrSaved().equals("recent")){

                videos = FilesData.getWhatsAppFilesVideos();

            }else{

                videos =  FilesData.getSavedFilesVideos();
            }
        }
        catch (Exception e)
        {

        }


        try{
            position = getIntent().getExtras().getInt("position");
            path= getIntent().getExtras().getString("path");
        }catch (NullPointerException e){
            Toast.makeText(this,getString(R.string.imageviewer_error),Toast.LENGTH_SHORT).show();
        }


      final  VideoView vv = findViewById(R.id.videoView);

        if(path.length()<3)
        {
            vv.setVideoPath(videos.get(position).getPath());
            path=videos.get(position).getPath();
        }
        else{
            vv.setVideoPath(path);
        }

        MediaController mc = new MediaController(this,false);
        vv.setMediaController(mc);
        vv.setFitsSystemWindows(true);
        mc.show(0);
        mc.setVisibility(View.VISIBLE);
        mc.setAnchorView(vv);
        vv.start();

        mc.setPrevNextListeners(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // next button clicked
                if((videos.size()-1) == position){
                    position = 0;
                    vv.setVideoPath(videos.get(position).getPath());
                    vv.start();

                }else{
                vv.setVideoPath(videos.get(++position).getPath());
                vv.start();
                }

            }
        }, new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if(position == 0){
                    position = videos.size()-1;
                    vv.setVideoPath(videos.get(position).getPath());
                    vv.start();
                }else{

                    vv.setVideoPath(videos.get(--position).getPath());
                    vv.start();

                }

            }
        } );


        mInterstitialAd.setAdListener(new AdListener(){
            @Override
            public void onAdClosed() {
                super.onAdClosed();
                Intent in=new Intent(VideoViewerActivity.this,StoriesActivity.class);
                startActivity(in);
            }
        });


        vv.setOnTouchListener(new OnSwipeTouchListener(VideoViewerActivity.this) {
            public void onSwipeTop() {
                // Toast.makeText(ImageViewerActivity.this, "top", Toast.LENGTH_SHORT).show();
            }
            public void onSwipeRight() {
                // Toast.makeText(ImageViewerActivity.this, "right", Toast.LENGTH_SHORT).show();
            }
            public void onSwipeLeft() {
                // Toast.makeText(ImageViewerActivity.this, "left", Toast.LENGTH_SHORT).show();
            }
            public void onSwipeBottom() {
                // Toast.makeText(ImageViewerActivity.this, "bottom", Toast.LENGTH_SHORT).show();
                VideoViewerActivity.super.onBackPressed();
            }

        });






    }

    @Override
    public void onBackPressed()
    {
        if (mInterstitialAd.isLoaded()) {
            mInterstitialAd.show();
        } else {
            super.onBackPressed();
        }
    }


    public void saveThisStory(View view) throws IOException {
        try {
            File file=new File(path);
            FileOperations.saveAndRefreshFiles(file);
        }
        catch (Exception e)
        {
            Toast.makeText(getApplicationContext(),"Something went wroung",Toast.LENGTH_SHORT).show();
        }

    }

    public void shareThisStory(View view) {
        try {
            File file=new File(path);
            FileOperations.shareFile(file,VideoViewerActivity.this,'k');

        }
        catch (Exception e)
        {
            Toast.makeText(getApplicationContext(),"Something went wroung"+e,Toast.LENGTH_SHORT).show();
        }
    }
}
