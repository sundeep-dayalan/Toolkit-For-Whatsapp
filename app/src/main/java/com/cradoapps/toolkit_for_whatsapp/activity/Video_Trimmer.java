package com.cradoapps.toolkit_for_whatsapp.activity;


import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Looper;
import android.provider.OpenableColumns;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Arrays;

import android.content.DialogInterface;

import android.provider.MediaStore;
import android.database.Cursor;

import android.app.ProgressDialog;

import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import android.os.Handler;

import java.io.File;

import android.os.Environment;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import android.provider.DocumentsContract;

import com.balysv.materialripple.MaterialRippleLayout;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FileOperations;
import com.cradoapps.toolkit_for_whatsapp.Utils.RecentGalleryRefresher;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.jaygoo.widget.OnRangeChangedListener;
import com.wang.avi.AVLoadingIndicatorView;
import me.grantland.widget.AutofitTextView;

public class Video_Trimmer extends AppCompatActivity {

    private static final int REQUEST_TAKE_GALLERY_VIDEO = 100;
    private VideoView videoView;
    boolean isVideoRunning;
    //private RangeSeekBar rangeSeekBar;
    com.jaygoo.widget.RangeSeekBar newRange;
    int seekBarSelectedLeftProgress=0;
    int seekBarSelectedRightProgress=0;
    private int stopPosition;
    private Uri selectedVideoUri;
    private TextView tvLeft, tvRight;
    ConstraintLayout introLayout;
    private int selectedVideoMaxDuration;
    private Runnable r;
    private int choice = 0;
    //    private ScrollView mainlayout;
    private static final String TAG = "BHUVNESH";
    private String desFilePath;
    private ProgressDialog progressDialog;
    private static final String FILEPATH = "filepath";
    private String[] lastReverseCommand;
    private String appname = "Rado";
    int totalFiles = 0;
    int successFiles = 0;
    ArrayList<String> cutFileNames = new ArrayList<String>();
    Date dateDT;
    TextView uploadVideo, cutVideo, play_pause, header_text, error_PopUp;
    CardView player_control;
    RelativeLayout player;
    Boolean VideoStatus = false;
    public static final String DOCUMENTS_DIR = "documents";
    String dummy_URL;
    File source;
    Boolean Edit_Mode = false;
    AVLoadingIndicatorView avi;
    String EditingVideoName = null;
    RelativeLayout edit_Layout_root;
    TextView videoName_TV;
    EditText VideoName_ET;
    ImageView edit_icon;
    Boolean edit_mode = false;
    Typeface customFont, customFont_M, customFont_R, customFont_B;

    String srcFilePath;

    RelativeLayout progressBarLayout;

    String destinationFilePath;

    boolean isErrorOccured = false;

    TextView settings_btn, saveSettings;

    boolean isSettingsOpened = false;


    boolean isAudioRequired = true;
    boolean isVideoRequired = true;
    boolean splitAndTrim = false;

    @Override
    protected void onDestroy() {
        timerForVideoViewCutOff.cancel();
        super.onDestroy();
    }

    @Override
    protected void onStop() {
        timerForVideoViewCutOff.cancel();
        super.onStop();
    }

    int videoSplitTime = 30000;  //default for whatsapp
    private static final String[] videoSplitDurations = {"15 Seconds", "30 Seconds (WhatsApp Status)"
            , "1 Minute", "5 Minutes"};

    private static final String[] videoSplitDurationsForShortCutTrim = {
            "15 Seconds",
            "30 Seconds (WhatsApp Status)"
            , "1 Minute",
            "5 Minutes",
            "Not required"};

    CheckBox isAudioRequired_CKBOX, isVideoRequired_CKBOX, isVideoSplitRequired_CKBOX;
    TextView audioSettingsHead, videoSettingsHead, trimSettingsHead;
    Spinner splitDurationSpinner;
    Spinner splitAndTrimShortcutSpinner;

    int selectedVideoDuration = 300001;

    int selectedVideoDuration_Orginal = 0;

    int spinnerSelectedPosition = 0;


    RelativeLayout settings_layout;


    AutofitTextView intro_head;

    TextView back;

    MaterialRippleLayout uploadVideoRipple;

    int timerCount=0;
    Timer timerForVideoViewCutOff;

    TextView trimEnbledNotifier;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video__trimmer);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        uploadVideo = (TextView) findViewById(R.id.uploadVideo);
        uploadVideoRipple=findViewById(R.id.uploadVideoRipple);
        cutVideo = (TextView) findViewById(R.id.cropVideo);

        tvLeft =   findViewById(R.id.tvLeft);
        tvRight =   findViewById(R.id.tvRight);
        videoView =   findViewById(R.id.videoView);

        newRange=findViewById(R.id.newRange);
//        mainlayout = (ScrollView) findViewById(R.id.mainlayout);
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Hang tight! This may take a while");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setProgress(0);//initially progress is 0
        progressDialog.setMax(100);//sets the maximum value 100
        introLayout = findViewById(R.id.introLayout);
        player_control = findViewById(R.id.player_control);
        player = findViewById(R.id.player);
        play_pause = findViewById(R.id.play_pause);
        header_text = findViewById(R.id.header_text);
        error_PopUp = findViewById(R.id.error_PopUp);
        avi = findViewById(R.id.avi);
        avi.show();

        edit_Layout_root = findViewById(R.id.edit_Layout_root);
        videoName_TV = findViewById(R.id.videoName_TV);
        VideoName_ET = findViewById(R.id.videoName_ET);
        edit_icon = findViewById(R.id.edit_icon);

        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        uploadVideo.setTypeface(customFont_M);
        videoName_TV.setTypeface(customFont_R);
        VideoName_ET.setTypeface(customFont_R);
        header_text.setTypeface(customFont);
        intro_head = findViewById(R.id.intro_head);
        intro_head.setTypeface(customFont_B);

        settings_btn = findViewById(R.id.settings_btn);

        cutVideo.setTypeface(customFont_R);
        settings_btn.setTypeface(customFont_R);

        progressBarLayout = findViewById(R.id.progressBarLayout);

        edit_Layout_root.setVisibility(View.GONE);
        player_control.setVisibility(View.GONE);
        player.setVisibility(View.GONE);


        setEditingVideoName();

        videoName_TV.setText(EditingVideoName);

        isAudioRequired_CKBOX = findViewById(R.id.isAudioRequired_CKBOX);
        isVideoRequired_CKBOX = findViewById(R.id.isVideoRequired_CKBOX);
        isVideoSplitRequired_CKBOX = findViewById(R.id.isVideoSplitRequired_CKBOX);
        isVideoSplitRequired_CKBOX.setChecked(false);

        isAudioRequired_CKBOX.setTypeface(customFont_R);
        isVideoRequired_CKBOX.setTypeface(customFont_R);
        isVideoSplitRequired_CKBOX.setTypeface(customFont_R);
        trimEnbledNotifier=findViewById(R.id.trimEnbledNotifier);
        trimEnbledNotifier.setVisibility(View.GONE);

        checkBoxListeners();

        audioSettingsHead = findViewById(R.id.audioSettingsHead);

        audioSettingsHead.setTypeface(customFont_M);

        videoSettingsHead = findViewById(R.id.videoSettingsHead);
        videoSettingsHead.setTypeface(customFont_M);
        videoSettingsHead.setTypeface(customFont_M);
        trimSettingsHead = findViewById(R.id.trimSettingsHead);
        trimSettingsHead.setTypeface(customFont_M);

        splitDurationSpinner = findViewById(R.id.splitDurationSpinner);
        splitAndTrimShortcutSpinner=findViewById(R.id.splitAndTrimShortcutSpinner);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(Video_Trimmer.this,
                android.R.layout.simple_spinner_item, videoSplitDurations);

        ArrayAdapter<String> adapterForShortCutTrim = new ArrayAdapter<String>(Video_Trimmer.this,
                android.R.layout.simple_spinner_item, videoSplitDurationsForShortCutTrim);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        splitDurationSpinner.setAdapter(adapter);
        splitAndTrimShortcutSpinner.setAdapter(adapterForShortCutTrim);

        splitDurationSpinner.setVisibility(View.GONE);
        spinnerListener();

        settings_layout = findViewById(R.id.settings_layout);

        saveSettings = findViewById(R.id.saveSettings);
        saveSettings.setTypeface(customFont_M);

        back=findViewById(R.id.back);

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 800, 0);
        anim1.setDuration(300);
        avi.setAnimation(anim1);

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 800, 0);
        anim2.setDuration(300);
        uploadVideoRipple.setAnimation(anim2);

        uploadVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadVideo.setVisibility(View.GONE);
                avi.show();
                if (Build.VERSION.SDK_INT >= 23) {
                    Log.d("View", "Permission");
                    getPermission();
                } else {
                    Log.d("View", "Upload");
                    uploadVideo();
                }
            }
        });

      //  videoViewPlayDurationListener();

        timerToStopVideoAtSelectedEndDuration();


//        cutVideo.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//            try{
//                trim();
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//
//            }
//        });


    }

    private void timerToStopVideoAtSelectedEndDuration() {


        timerForVideoViewCutOff = new Timer();
        timerForVideoViewCutOff.scheduleAtFixedRate(new TimerTask() {

                                  @Override
                                  public void run() {
                                     System.out.println("Video player Listening "+timerCount);
                                     if(videoView.isPlaying()){
                                         try {
                                             System.out.println("Video player current duration "+videoView.getCurrentPosition()/1000);
                                             System.out.println("Video player end duration "+seekBarSelectedRightProgress);

                                             if( (videoView.getCurrentPosition()/1000) >= seekBarSelectedRightProgress){
                                                 videoView.seekTo(seekBarSelectedLeftProgress*1000);
                                             }
                                         } catch (Exception e) {
                                             CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                                             e.printStackTrace();
                                         }

                                     }
                                      timerCount++;
                                  }

                              },
                0,
                1000);


    }

//    private void videoViewPlayDurationListener() {
//
//        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
//            public void onPrepared(MediaPlayer mp) {
//                isVideoRunning = true;
//                final int duration = videoView.getDuration();
//
//                new Thread(new Runnable() {
//                    public void run() {
//                        do{
//                                    int time = (duration - videoView.getCurrentPosition())/1000;
//                                    System.out.println("VIDEO VIEW PLAYING "+time);
//
//                            try {
//                                Thread.sleep(500);
//                            } catch (InterruptedException e) {
//                                e.printStackTrace();
//                            }
//                            if(!isVideoRunning) break;
//                        }
//                        while(videoView.getCurrentPosition()<duration);
//                    }
//                }).start();
//            }
//        });
//    }


    public void trim() {

        cutFileNames.clear();

        choice = 2;

        if (selectedVideoUri != null) {

            dateDT = new Date();


            srcFilePath = getPath(Video_Trimmer.this, selectedVideoUri);

            if (srcFilePath == null) {

                CreateTmpFileAndProceed createTmpFileAndProceed = new CreateTmpFileAndProceed();
                createTmpFileAndProceed.execute();

            } else {

                StartTrim startTrim = new StartTrim();
                startTrim.execute();
            }


        }
    }

    private void checkBoxListeners() {

        isAudioRequired_CKBOX.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean state) {

                if (!state) {
                    isAudioRequired = true;




                } else {
                    isAudioRequired = false;
                    isVideoRequired_CKBOX.setChecked(false);
                }
            }
        });

        isVideoRequired_CKBOX.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean state) {

                if (!state) {
                    isVideoRequired = true;




                } else {
                    isVideoRequired = false;
                    isAudioRequired_CKBOX.setChecked(false);
                }
            }
        });

        isVideoSplitRequired_CKBOX.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean state) {

                if (state) {
                    isVideoSplitApplicable();
                } else {
                    splitDurationSpinner.setVisibility(View.GONE);
                    splitAndTrim = false;
                }

                checkAndDisplaySplitEnablerNotifier();

            }
        });
    }

    private void isVideoSplitApplicable() {

        if (!(selectedVideoDuration > 15000)) {
            isVideoSplitRequired_CKBOX.setChecked(false);
            Toast.makeText(getApplicationContext(), "Upload video with duration above 15 seconds", Toast.LENGTH_LONG).show();
            splitDurationSpinner.setVisibility(View.GONE);
            splitAndTrim = false;
        } else {
            splitDurationSpinner.setVisibility(View.VISIBLE);
            videoSplitTime = 15000;  // default value
            splitAndTrim = true;
            System.out.println("Ebaling splitAndTrim: "+splitAndTrim);
        }

        checkAndDisplaySplitEnablerNotifier();
    }

    private void spinnerListener() {

        splitDurationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                switch (position) {
                    case 0:
                        if (validateAndAssignTime(15000)) {
                            spinnerSelectedPosition = position;
                        } else {
                            spinnerSelectedPosition = 0;
                        }

                        break;
                    case 1:

                        if (validateAndAssignTime(30000)) {
                            spinnerSelectedPosition = position;
                        } else {
                            spinnerSelectedPosition = 0;
                        }
                        break;
                    case 2:

                        if (validateAndAssignTime(60000)) {
                            spinnerSelectedPosition = position;
                        } else {
                            spinnerSelectedPosition = 0;
                        }
                        break;
                    case 3:

                        if (validateAndAssignTime(300000)) {
                            spinnerSelectedPosition = position;
                        } else {
                            spinnerSelectedPosition = 0;
                        }

                        break;

                }

                checkAndDisplaySplitEnablerNotifier();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        splitAndTrimShortcutSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                switch (position) {


                    case 0:
                        if (validateAndAssignTime(15000)) {
                            spinnerSelectedPosition = position;
                            splitAndTrim = true;
                            System.out.println("Ebaling2 splitAndTrim: "+splitAndTrim);
                        } else {
                            spinnerSelectedPosition = 0;
                            splitAndTrim = false;
                        }

                        break;
                    case 1:

                        if (validateAndAssignTime(30000)) {
                            spinnerSelectedPosition = position;
                            splitAndTrim = true;
                            System.out.println("Ebaling3 splitAndTrim: "+splitAndTrim);
                        } else {
                            spinnerSelectedPosition = 0;
                            splitAndTrim = false;
                        }
                        break;
                    case 2:

                        if (validateAndAssignTime(60000)) {
                            spinnerSelectedPosition = position;
                            splitAndTrim = true;
                            System.out.println("Ebaling4 splitAndTrim: "+splitAndTrim);
                        } else {
                            spinnerSelectedPosition = 0;
                            splitAndTrim = false;
                        }
                        break;
                    case 3:

                        if (validateAndAssignTime(300000)) {
                            spinnerSelectedPosition = position;
                            splitAndTrim = true;
                            System.out.println("Ebaling7 splitAndTrim: "+splitAndTrim);
                        } else {
                            spinnerSelectedPosition = 0;
                            splitAndTrim = false;
                        }

                        break;


                    case 4:
                        spinnerSelectedPosition = 0;
                        splitAndTrim = false;

                }

                checkAndDisplaySplitEnablerNotifier();


            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private boolean validateAndAssignTime(int seconds) {

        boolean isValid = false;

        if (selectedVideoDuration > seconds) {
            videoSplitTime = seconds;
            System.out.println("Validated and assigned: " + videoSplitTime);
            isValid = true;
        } else {
            Toast.makeText(getApplicationContext(), "Uploaded video duration is less than your selection", Toast.LENGTH_LONG).show();
            videoSplitTime = 15000;
            splitDurationSpinner.setSelection(0);
            splitAndTrimShortcutSpinner.setSelection(0);
            isValid = false;
        }

        return isValid;
    }

    public void openSettings(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);

        back.setVisibility(View.GONE);
        animateAndOpenSettings();
    }

    public void saveAndCloseSettings(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);

        back.setVisibility(View.VISIBLE);
        animateAndCloseSettings();
    }

    private void animateAndCloseSettings() {

        header_text.setText("EDIT");
        isSettingsOpened = false;

        TranslateAnimation anim4 = new TranslateAnimation(0, 0, 0, 2000);
        anim4.setDuration(300);
        settings_layout.setAnimation(anim4);

        settings_layout.setVisibility(View.GONE);

        player_control.setVisibility(View.VISIBLE);
        player.setVisibility(View.VISIBLE);
        edit_Layout_root.setVisibility(View.VISIBLE);

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 2000, 0);
        anim1.setDuration(300);
        player_control.setAnimation(anim1);
//
//        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 2000, 0);
//        anim2.setDuration(300);
//        player.setAnimation(anim2);
//
//        TranslateAnimation anim3= new TranslateAnimation(0, 0, 2000, 0);
//        anim3.setDuration(300);
//        editLayout.setAnimation(anim3);


    }

    private void animateAndOpenSettings() {

        videoView.pause();
        play_pause.setBackground(getResources().getDrawable(R.drawable.trim_play));
        VideoStatus = false;
        header_text.setText("SETTINGS");
        isSettingsOpened = true;

        isAudioRequired_CKBOX.setChecked(!(isAudioRequired));
        isVideoRequired_CKBOX.setChecked(!(isVideoRequired));
        isVideoSplitRequired_CKBOX.setChecked(splitAndTrim);
        splitDurationSpinner.setSelection(spinnerSelectedPosition);


        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 0, 2000);
        anim1.setDuration(300);
        player_control.setAnimation(anim1);

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
        anim2.setDuration(500);
        player.setAnimation(anim2);

        TranslateAnimation anim3 = new TranslateAnimation(0, 0, 0, 2000);
        anim3.setDuration(800);
        edit_Layout_root.setAnimation(anim3);

        player_control.setVisibility(View.GONE);
        player.setVisibility(View.GONE);
        edit_Layout_root.setVisibility(View.GONE);

        settings_layout.setVisibility(View.VISIBLE);
        TranslateAnimation anim4 = new TranslateAnimation(0, 0, 2000, 0);
        anim4.setDuration(300);
        settings_layout.setAnimation(anim4);

        checkAndDisplaySplitEnablerNotifier();

    }

    public void trim(View view) {

        timerForVideoViewCutOff.cancel();

        ClickEffectBouncer.animate(getApplicationContext(),view);
        try {
            trim();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

    }

    public void openShortCutSpinnerForSplitAndTrim(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        splitAndTrimShortcutSpinner.performClick();
    }

    private class CreateTmpFileAndProceed extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(new Runnable() {
                public void run() {

                    videoView.stopPlayback();
                    progressBarLayout.setVisibility(View.VISIBLE);
                    edit_Layout_root.setVisibility(View.GONE);
                    introLayout.setVisibility(View.GONE);
                    uploadVideo.setVisibility(View.GONE);
                    cutVideo.setVisibility(View.GONE);
                    player_control.setVisibility(View.GONE);
                    player.setVisibility(View.GONE);
                    //header_text.setBackgroundResource(R.drawable.home);
                    header_text.setText("TRIMMING");
                    //Edit_Mode=false;

//                    TranslateAnimation anim5 = new TranslateAnimation(0, 0, 900, 0);
//                    anim5.setDuration(800);
//                    progressBarLayout.setAnimation(anim5);
                    //not working

                }
            });

        }

        @Override
        protected Long doInBackground(String... paths) {


            try {
                srcFilePath = createFileFromInputStream(selectedVideoUri);
            } catch (FileNotFoundException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                srcFilePath = null;
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            if (srcFilePath != null) {
                StartTrim startTrim = new StartTrim();
                startTrim.execute();
            } else {
                openErrorPopUP();
            }


        }
    }

    private class StartTrim extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(new Runnable() {
                public void run() {

                    videoView.stopPlayback();
                    progressBarLayout.setVisibility(View.VISIBLE);
                    edit_Layout_root.setVisibility(View.GONE);
                    introLayout.setVisibility(View.GONE);
                    uploadVideo.setVisibility(View.GONE);
                    cutVideo.setVisibility(View.GONE);
                    player_control.setVisibility(View.GONE);
                    player.setVisibility(View.GONE);
                    //header_text.setBackgroundResource(R.drawable.home);
                    header_text.setText("TRIMMING");
                    //Edit_Mode=false;

//                    TranslateAnimation anim5 = new TranslateAnimation(0, 0, 900, 0);
//                    anim5.setDuration(800);
//                    progressBarLayout.setAnimation(anim5);
                    //not working

                }
            });

        }

        @Override
        protected Long doInBackground(String... paths) {


            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            if (splitAndTrim) {

                System.out.println("TRIMMING STATUS\nMODE: splitAndTrim\nMIN: "+seekBarSelectedLeftProgress * 1000+"\nMAX: "+
                        seekBarSelectedRightProgress* 1000);

                cutVideoInLoop(  seekBarSelectedLeftProgress * 1000, seekBarSelectedRightProgress * 1000);

            } else {

                System.out.println("TRIMMING STATUS\nMODE: full cut\nMIN: "+seekBarSelectedLeftProgress * 1000+"\nMAX: "+
                        seekBarSelectedRightProgress * 1000);
                executeCutVideoCommand( seekBarSelectedLeftProgress * 1000, seekBarSelectedRightProgress * 1000, 1);
            }


        }
    }


    private boolean isProcessingInitialized() {

        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {


            }
        });

        return true;
    }

    private void setEditingVideoName() {

        try {
            File file = new File(Constants.ROOT_DIRECTORY);
            if (!file.exists()) {
                //Toast.makeText(getApplicationContext(),"Not Exists",Toast.LENGTH_SHORT).show();
                file.mkdir();
                // Toast.makeText(getApplicationContext(),"Created "+file.getPath().toString(),Toast.LENGTH_SHORT).show();
            }

            File file2 = new File(Constants.VIDEOTRIMMER_FILES_DIRECTORY_PATH);
            if (!file2.exists()) {
                // Toast.makeText(getApplicationContext(),"Not Exists",Toast.LENGTH_SHORT).show();
                file2.mkdir();
                // Toast.makeText(getApplicationContext(),"Created "+file2.getPath().toString(),Toast.LENGTH_SHORT).show();
            }
            int totalNumFiles = file2.listFiles().length;

            if (totalNumFiles == 0)
                totalNumFiles++;
            else
                totalNumFiles++;


            EditingVideoName = "My Video " + totalNumFiles;
            // Toast.makeText(getApplicationContext(),"Video Name  "+EditingVideoName,Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

        }


    }

    public void cutVideoInLoop(int rangeStart, int rangeEnd) {


        cutFileNames.clear();

        int totalDuration = rangeEnd;
        int start = rangeStart;
        int end = rangeStart + videoSplitTime;
        int no = 1;
        while (end < totalDuration) {
            Log.d("Start:", String.valueOf(start));
            Log.d("End:", String.valueOf(end));

            executeCutVideoCommand(start, end, no++);

            start += videoSplitTime;
            end += videoSplitTime;
        }
        Log.d("Start:", String.valueOf(start));
        Log.d("End:", String.valueOf(totalDuration));
        totalFiles = no;
        Log.d("totalFiles", String.valueOf(totalFiles));

        executeCutVideoCommand(start, totalDuration, no++);

        Log.d("TRIMMED", "Completed!!");

        if (!isErrorOccured) {

            deleteTempFiles();

            onCompleted();
        }


    }


    private void onCompleted() {


//                        Intent intent = new Intent(Video_Trimmer.this, Video_Trimmer_Preview.class);
//                        Bundle args = new Bundle();
//                        args.putSerializable("ARRAYLIST",(Serializable)cutFileNames);
//                        intent.putExtra(FILEPATH, args);
//                        progressDialog.dismiss();
//                        startActivity(intent);


//        videoView.pause();
//        progressBarLayout.setVisibility(View.GONE);
//        editLayout.setVisibility(View.VISIBLE);
//        bg_design.setVisibility(View.VISIBLE);
//        uploadVideo.setVisibility(View.GONE);
//        cutVideo.setVisibility(View.VISIBLE);
//        player_control.setVisibility(View.VISIBLE);
//        player.setVisibility(View.VISIBLE);
//        //header_text.setBackgroundResource(R.drawable.home);
//        header_text.setText("EDIT");

        Intent in = new Intent(Video_Trimmer.this, ViewFiles_GridView.class);
        in.putExtra("title", EditingVideoName.trim().toUpperCase());
        in.putExtra("path", destinationFilePath);
        in.putExtra("go_back", true);
        startActivity(in);


    }

//    public void cutVideoInLoop(int rangeStart,int rangeEnd){
//
//        int totalDuration=rangeEnd;
//        int start=rangeStart;
//        int end=rangeStart+15000;
//        int no=1;
//        while(end<totalDuration){
//            Log.d("Start:",String.valueOf(start));
//            Log.d("End:",String.valueOf(end));
//            executeCutVideoCommand(start,end,no++);
//            start+=15000;
//            end+=15000;
//        }
//        Log.d("Start:",String.valueOf(start));
//        Log.d("End:",String.valueOf(totalDuration));
//        totalFiles=no;
//        Log.d("totalFiles", String.valueOf(totalFiles));
//        executeCutVideoCommand(start,totalDuration,no++);
//
//    }


    private void getPermission() {
        Log.d("View", "IPermission");
        String[] params = null;
        String writeExternalStorage = Manifest.permission.WRITE_EXTERNAL_STORAGE;
        String readExternalStorage = Manifest.permission.READ_EXTERNAL_STORAGE;

        int hasWriteExternalStoragePermission = ActivityCompat.checkSelfPermission(this, writeExternalStorage);
        int hasReadExternalStoragePermission = ActivityCompat.checkSelfPermission(this, readExternalStorage);
        List<String> permissions = new ArrayList<String>();

        if (hasWriteExternalStoragePermission != PackageManager.PERMISSION_GRANTED)
            permissions.add(writeExternalStorage);
        if (hasReadExternalStoragePermission != PackageManager.PERMISSION_GRANTED)
            permissions.add(readExternalStorage);

        if (!permissions.isEmpty()) {
            params = permissions.toArray(new String[permissions.size()]);
        }
        if (params != null && params.length > 0) {

            Log.d("View", "OPermission");
            ActivityCompat.requestPermissions(Video_Trimmer.this,
                    params,
                    100);
        } else
            uploadVideo();
    }


    /**
     * Handling response for permission request
     */
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        switch (requestCode) {
            case 100: {

                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    uploadVideo();
                }
            }
            break;
//            case 200: {
//
//                if (grantResults.length > 0
//                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                    extractAudioVideo();
//                }
//            }


        }
    }


    private void uploadVideo() {

//        avi.show();

        try {
            Intent intent = new Intent();
            intent.setType("video/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Select Video"), REQUEST_TAKE_GALLERY_VIDEO);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

        }
    }


    @Override
    protected void onPause() {
        super.onPause();
        stopPosition = videoView.getCurrentPosition(); //stopPosition is an int
        videoView.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        videoView.seekTo(stopPosition);
        videoView.start();

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_TAKE_GALLERY_VIDEO) try {
                {
                    Log.d("Main", "onActivityResult: data.getData()");
                    selectedVideoUri = data.getData();
                    videoView.setVideoURI(selectedVideoUri);
                    videoView.start();

                    introLayout.setVisibility(View.GONE);
                    uploadVideo.setVisibility(View.GONE);
                    avi.hide();
                    cutVideo.setVisibility(View.VISIBLE);
                    player_control.setVisibility(View.VISIBLE);
                    player.setVisibility(View.VISIBLE);
                    VideoStatus = true;
                    edit_Layout_root.setVisibility(View.VISIBLE);

                    //header_text.setBackgroundResource(R.drawable.pick_head);
                    header_text.setText("EDIT");
                    Edit_Mode = true;


                    //new code

                    //Toast.makeText(getApplicationContext(),FileUtils_Dummy.getRealPathFromURI(this,selectedVideoUri)+"@@@"+"\n"+selectedVideoUri.getPath(),Toast.LENGTH_SHORT).show();
                    dummy_URL = selectedVideoUri.getPath().toString();
                    // Toast.makeText(getApplicationContext(),"Dummy URL: "+dummy_URL,Toast.LENGTH_SHORT).show();


                    Uri uri = data.getData();
                    File file = new File(uri.getPath());
                    file.getName();

                    //Toast.makeText(getApplicationContext(),"File  Name: "+file.getName().toString(),Toast.LENGTH_SHORT).show();

                    String src = selectedVideoUri.getPath();
                    source = new File(src);
                    Log.d("SOURCE", source.toString());
                    String filename = selectedVideoUri.getLastPathSegment();
                    Log.d("FILENAME", filename);
                    File destination = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Test/TestTest/" + filename);
                    Log.d("DESTINATION", destination.toString());

                    //new code


                    videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {

                        @Override
                        public void onPrepared(MediaPlayer mp) {
                            // TODO Auto-generated method stub
                            selectedVideoMaxDuration = mp.getDuration() / 1000;
                            seekBarSelectedRightProgress=selectedVideoMaxDuration;

                            tvLeft.setText("00:00:00");

                            selectedVideoDuration = mp.getDuration();
                            selectedVideoDuration_Orginal = mp.getDuration();

                            Log.d("SELECTED VIDEO DURATION", "duration: " + mp.getDuration());

                            tvRight.setText(getTime(mp.getDuration() / 1000));
                            mp.setLooping(true);
                            //rangeSeekBar.setRangeValues(0, duration);

                            newRange.setRange(0, selectedVideoMaxDuration);

                            //rangeSeekBar.setSelectedMinValue(0);
                            System.out.println("Total Video Duration: "+mp.getDuration());
                            newRange.setValue(0, selectedVideoMaxDuration);
                            // Toast.makeText(getApplicationContext(),mp.getDuration()+"",Toast.LENGTH_LONG).show();
                            //rangeSeekBar.setSelectedMaxValue(mp.getDuration());
                            //rangeSeekBar.setEnabled(true);

//                            rangeSeekBar.setOnRangeSeekBarChangeListener(new RangeSeekBar.OnRangeSeekBarChangeListener() {
//
//
//                                @Override
//                                public void onRangeSeekBarValuesChanged(RangeSeekBar bar, Object minValue, Object maxValue) {
//
//
//                                    videoView.seekTo((int) minValue * 1000);
//
//                                    // selectedVideoDuration = selectedVideoDuration_Orginal-((int) bar.getSelectedMaxValue());
//
//                                    // selectedVideoDuration = selectedVideoDuration-((int) bar.getSelectedMinValue());
//
//                                    //System.out.println("Selected Duration: "+selectedVideoDuration);
//
//
//                                    tvLeft.setText(getTime((int) bar.getSelectedMinValue()));
//
//                                    tvRight.setText(getTime((int) bar.getSelectedMaxValue()));
//
//                                }
//                            });

                            newRange.setOnRangeChangedListener(new OnRangeChangedListener() {
                                @Override
                                public void onRangeChanged(com.jaygoo.widget.RangeSeekBar view, float leftValue, float rightValue, boolean isFromUser) {
                                    videoView.seekTo((int) leftValue * 1000);
                                    tvLeft.setText(getTime((int) leftValue));

                                    tvRight.setText(getTime((int) rightValue));


                                    if(Math.round(leftValue) < 0){
                                        seekBarSelectedLeftProgress=0;
                                    }
                                    else{
                                        seekBarSelectedLeftProgress=Math.round(leftValue);
                                    }

                                    if(Math.round(rightValue) > selectedVideoMaxDuration){
                                        seekBarSelectedRightProgress =selectedVideoMaxDuration;
                                    }
                                    else{
                                        seekBarSelectedRightProgress=Math.round(rightValue);
                                    }

                                    System.out.println("LEFT PROGRESS: "+Math.round(leftValue));
                                    System.out.println("RIGHT PROGRESS: "+Math.round(rightValue));
//                                    System.out.println("MIN PROGRESS: "+newRange.getMinProgress());
//                                    System.out.println("MAX PROGRESS: "+newRange.getMaxProgress());
//                                    System.out.println("GET LEFT: "+newRange.getLineLeft());
//                                    System.out.println("GET RIGHT: "+newRange.getLineRight());
                                }

                                @Override
                                public void onStartTrackingTouch(com.jaygoo.widget.RangeSeekBar view, boolean isLeft) {

                                }

                                @Override
                                public void onStopTrackingTouch(com.jaygoo.widget.RangeSeekBar view, boolean isLeft) {

                                }
                            });

                            final Handler handler = new Handler();
                            handler.postDelayed(r = new Runnable() {
                                @Override
                                public void run() {

                                    if (videoView.getCurrentPosition() >= Math.round(newRange.getMaxProgress()) * 1000)
                                        videoView.seekTo(Math.round(newRange.getMinProgress()) * 1000);
                                    handler.postDelayed(r, 1000);
                                }
                            }, 1000);

                        }
                    });

                    //                }
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        } else {
            uploadVideo.setVisibility(View.VISIBLE);
            avi.show();
        }
    }

    private String getTime(int seconds) {
        int hr = seconds / 3600;
        int rem = seconds % 3600;
        int mn = rem / 60;
        int sec = rem % 60;
        return String.format("%02d", hr) + ":" + String.format("%02d", mn) + ":" + String.format("%02d", sec);
    }


    /**
     * Command for cutting video
     */
    private void executeCutVideoCommand(int startMs, int endMs, int prefix) {
        File moviesDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_MOVIES
        );

        String filePrefix = String.valueOf(prefix);
        String fileExtn = ".mp4";
        //String yourRealPath = getPath(Video_Trimmer.this, selectedVideoUri);

        if (srcFilePath == null) {

            openErrorPopUP();

            //new method  creating temp file

            //new method  creating temp file

        } else {

            //srcFilePath=yourRealPath;

//        File dest = new File(moviesDir, "Part "+filePrefix + fileExtn);
//        int fileNo = 0;
//        while (dest.exists()) {
//            fileNo++;
//            dest = new File(moviesDir, "Part "+ fileNo + fileExtn);
//        }

            File file = new File(Constants.ROOT_DIRECTORY);
            if (!file.exists()) {
                file.mkdir();
            }
            long totalNumFiles = file.listFiles().length;

            long time = dateDT.getTime();

            File dir1 = new File(Constants.VIDEOTRIMMER_FILES_DIRECTORY_PATH);
            if (!dir1.exists()) {
                dir1.mkdir();
            }

            File dir2 = new File(Constants.VIDEOTRIMMER_FILES_DIRECTORY_PATH + EditingVideoName);
            if (!dir2.exists()) {
                dir2.mkdir();
            }

            destinationFilePath = dir2.getAbsolutePath();

            desFilePath = Constants.VIDEOTRIMMER_FILES_DIRECTORY_PATH + EditingVideoName + "/" + "Part " + filePrefix + fileExtn;
            cutFileNames.add(desFilePath);
            Log.d("filepath123", desFilePath);

            // String[] complexCommand = {"-ss", "" + startMs / 1000, "-y", "-i", yourRealPath, "-t", "" + (endMs - startMs) / 1000, "-vcodec", "mpeg4", "-b:v", "2097152", "-b:a", "48000", "-ac", "2", "-ar", "22050", desFilePath};
            //Log.d("AAAAAAAAAAAAAAAAAAAAAa", complexCommand[0]);
            //execFFmpegBinary(complexCommand);

            try {
                System.out.println("Trim details:\nsrcFilePath: " + srcFilePath + "\ndesFilePath: " + desFilePath);
                VideoTrimmer_Util.cutVideo(srcFilePath, desFilePath, startMs, endMs, isAudioRequired, isVideoRequired);


            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            try {
                new RecentGalleryRefresher().addToRecents(this, new File(desFilePath));
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


        }

        if (!splitAndTrim) {
            deleteTempFiles();
            onCompleted();
        }


    }


    /**
     * Get a file path from a Uri. This will get the the path for Storage Access
     * Framework Documents, as well as the _data field for the MediaStore and
     * other file-based ContentProviders.
     */
    private String getPath(final Video_Trimmer context, final Uri uri) {

        try {

            final boolean isKitKat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT;

            // DocumentProvider
            if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
                // ExternalStorageProvider
                if (isExternalStorageDocument(uri)) {

                    final String docId = DocumentsContract.getDocumentId(uri);
                    final String[] split = docId.split(":");
                    final String type = split[0];

                    if ("primary".equalsIgnoreCase(type)) {
                        return Environment.getExternalStorageDirectory() + "/" + split[1];
                    }

//                   // Toast.makeText(getApplicationContext(),"From External Storagepath",Toast.LENGTH_SHORT).show();
////                    final String[] split = dummy_URL.split(":");
////                    final String type = split[0];
//                   // return Environment.getExternalStorageDirectory() + "/" + getFileName(selectedVideoUri);  //new
//                    return getExternalSdCardPath() + "/" + getFileName(selectedVideoUri);  //new


                }
                // DownloadsProvider
                else if (isDownloadsDocument(uri)) {

                    //Toast.makeText(getApplicationContext(),"From Dwonloads",Toast.LENGTH_LONG).show();
                    String URL = null;
                    String filename = getFileName(selectedVideoUri);
                    URL = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString() + "/" + filename;
                    //53

                    return URL;
                }
                // MediaProvider
                else if (isMediaDocument(uri)) {

                    // format path = /document/video:77

                    //Toast.makeText(getApplicationContext(),"From Media Document",Toast.LENGTH_LONG).show();


                    final String docId = DocumentsContract.getDocumentId(uri);
                    // Toast.makeText(getApplicationContext(),"ID: "+DocumentsContract.getDocumentId(uri).toString(),Toast.LENGTH_LONG).show();

                    final String[] split = docId.split(":");
                    final String type = split[0];

                    Uri contentUri = null;
                    if ("image".equals(type)) {
                        contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    } else if ("video".equals(type)) {
                        contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    } else if ("audio".equals(type)) {
                        contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    }

                    final String selection = "_id=?";
                    final String[] selectionArgs = new String[]{
                            split[1]
                    };

                   // Toast.makeText(getApplicationContext(), "Path: " + getDataColumn(context, contentUri, selection, selectionArgs), Toast.LENGTH_LONG).show();

                    return getDataColumn(context, contentUri, selection, selectionArgs);
                }
            }
            // MediaStore (and general)
            else if ("content".equalsIgnoreCase(uri.getScheme())) {
                return getDataColumn(context, uri, null, null);
            }
            // File
            else if ("file".equalsIgnoreCase(uri.getScheme())) {
                return uri.getPath();
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Toast.makeText(getApplicationContext(), "Invalid file", Toast.LENGTH_LONG).show();

            Log.d(TAG, e.toString());

        }


        return null;
    }

    /**
     * Executing ffmpeg binary
     */
//    private void execFFmpegBinary(final String[] command) {
//        try {
//            if (FFmpeg.getInstance(this).isSupported()) {
//                // ffmpeg is supported
//                Log.d(TAG,"Supported");
//                //ffmpegTestTaskQuit();
//            }
//            else{
//
//                Log.d(TAG,"Not Supported");
//            }
//            FFmpeg.getInstance(this).execute(command, new ExecuteBinaryResponseHandler() {
//
//                @Override
//
//                public void onFailure(String s) {
//                    Log.d(TAG, "FAILED with output : " + s);
//                }
//
//                @Override
//                public void onSuccess(String s) {
//                    successFiles++;
//                    Log.d(TAG, "SUCCESS with output : " + s);
//                    Log.d("successFiles", String.valueOf(successFiles));
//                    if (totalFiles==successFiles) {
//                        successFiles=0;
//                        Intent intent = new Intent(Video_Trimmer.this, Video_Trimmer_Preview.class);
//                        Bundle args = new Bundle();
//                        args.putSerializable("ARRAYLIST",(Serializable)cutFileNames);
//                        intent.putExtra(FILEPATH, args);
//                        progressDialog.dismiss();
//                        startActivity(intent);
//                    } else if (choice == 8) {
//                        choice = 9;
//                        reverseVideoCommand();
//                    } else if (Arrays.equals(command, lastReverseCommand)) {
//                        choice = 10;
//                        Log.d(TAG, "onSuccess() returned: " + "FAILURE..................................................");
////                        concatVideoCommand();
//                    } else if (choice == 10) {
//                        File moviesDir = Environment.getExternalStoragePublicDirectory(
//                                Environment.DIRECTORY_MOVIES
//                        );
//                        File destDir = new File(moviesDir, ".VideoPartsReverse");
//                        File dir = new File(moviesDir, ".VideoSplit");
//                        if (dir.exists())
//                            deleteDir(dir);
//                        if (destDir.exists())
//                            deleteDir(destDir);
//                        choice = 11;
//                        Intent intent = new Intent(Video_Trimmer.this, Video_Trimmer_Preview.class);
//                        intent.putExtra(FILEPATH, filePath);
//                        startActivity(intent);
//                    }
//                }
//
//                @Override
//                public void onProgress(String s) {
//                    Log.d(TAG, "Started command : ffmpeg " + command);
//                    if (choice == 8)
//                    {
//
//                    }
//                        //progressDialog.setMessage("progress : splitting video " + s);
//                    else if (choice == 9)
//                    {
//
//                    }
//                        //progressDialog.setMessage("progress : reversing splitted videos " + s);
//                    else if (choice == 10)
//                    {
//
//                    }
//                       // progressDialog.setMessage("progress : concatenating reversed videos " + s);
//                    else
//                    {
//
//                    }
//                      //  progressDialog.setMessage("progress : " + s);
//
//
//                    Log.d(TAG, "progress : " + s);
//                }
//
//                @Override
//                public void onStart() {
//                    Log.d(TAG, "Started command : ffmpeg " + command);
//                    //progressDialog.setMessage("Processing...");
//                    progressDialog.show();
//                    progressDialog.setProgress(40);
//                }
//
//                @Override
//                public void onFinish() {
//                    Log.d(TAG, "Finished command : ffmpeg " + command);
//                    if (choice != 8 && choice != 9 && choice != 10) {
//
//                        progressDialog.setProgress(90);
//                        //progressDialog.dismiss();
//                    }
//
//                }
//            });
//        } catch (Exception e) {
//            // do nothing for now
//        }
//    }


    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is ExternalStorageProvider.
     */
    private boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }


    private boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is MediaProvider.
     */
    private boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }


    /**
     * Get the value of the data column for this Uri.
     * //
     */
    private String getDataColumn(Video_Trimmer context, Uri uri, String selection,
                                 String[] selectionArgs) {
        Log.d("GETCOLUMN", "CALLED");
        Log.d("CONTEXT", context.toString());
        Log.d("URI", uri.toString());
        Log.d("SELECTION", selection.toString());
        Log.d("SELECTIONARGS_SIZE", String.valueOf(selectionArgs.length));
        for (int i = 0; i < selectionArgs.length; i++) {
            Log.d("SELECTIONARGS", selectionArgs[i]);
        }


        //for recent media  path= /document/video:25072

//        D/GETCOLUMN: CALLED
//        D/CONTEXT: com.sundeep.whatsappstatusdownload.Video_Trimmer@a44ba81
//        D/URI: content://media/external/video/media
//        D/SELECTION: _id=?
//        D/SELECTIONARGS_SIZE: 1
//        D/SELECTIONARGS: 25072

        // Toast.makeText(getApplicationContext(),""+selection,Toast.LENGTH_SHORT).show();

        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {
                column
        };

        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs,
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                final int column_index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(column_index);
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    /**
     * Command for reversing segmented videos
     */
    private void reverseVideoCommand() {
        File moviesDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_MOVIES
        );
        File srcDir = new File(moviesDir, ".VideoSplit");
        File[] files = srcDir.listFiles();
        String filePrefix = "reverse_video";
        String fileExtn = ".mp4";
        File destDir = new File(moviesDir, ".VideoPartsReverse");
        if (destDir.exists())
            deleteDir(destDir);
        destDir.mkdir();
        for (int i = 0; i < files.length; i++) {
            File dest = new File(destDir, filePrefix + i + fileExtn);
            String command[] = {"-i", files[i].getAbsolutePath(), "-vf", "reverse", "-af", "areverse", dest.getAbsolutePath()};
            if (i == files.length - 1)
                lastReverseCommand = command;
//            execFFmpegBinary(command);
        }


    }


    public static boolean deleteDir(File dir) {
        if (dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (int i = 0; i < children.length; i++) {
                    boolean success = deleteDir(new File(dir, children[i]));
                    if (!success) {
                        return false;
                    }
                }
            }
        }
        return dir.delete();
    }

//    private void loadFFMpegBinary() {
//        try {
//            if (ffmpeg == null) {
//                Log.d(TAG, "ffmpeg : era nulo");
//                ffmpeg = FFmpeg.getInstance(this);
//            }
//            ffmpeg.loadBinary(new LoadBinaryResponseHandler() {
//                @Override
//                public void onFailure() {
//                    showUnsupportedExceptionDialog();
//                }
//
//                @Override
//                public void onSuccess() {
//                    Log.d(TAG, "ffmpeg : correct Loaded");
//                }
//            });
//        } catch (FFmpegNotSupportedException e) {
//            showUnsupportedExceptionDialog();
//        } catch (Exception e) {
//            Log.d(TAG, "EXception no controlada : " + e);
//        }
//    }

    private void showUnsupportedExceptionDialog() {
        new AlertDialog.Builder(Video_Trimmer.this)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setTitle("Not Supported")
                .setMessage("Device Not Supported")
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Video_Trimmer.this.finish();
                    }
                })
                .create()
                .show();

    }


    public void playOrPause(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);

        if (VideoStatus) {
            videoView.pause();
            VideoStatus = false;
            play_pause.setBackground(getResources().getDrawable(R.drawable.trim_play));
        } else {
            VideoStatus = true;
            videoView.start();

            play_pause.setBackground(getResources().getDrawable(R.drawable.trim_pause));
        }


    }

    //new code for DOwnload picker crash

    public String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

            } finally {
                cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    public String getFileName1(Uri uri) {
        String result;

        //if uri is content
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    //local filesystem
                    int index = cursor.getColumnIndex("_data");
                    if (index == -1)
                        //google drive
                        index = cursor.getColumnIndex("_display_name");
                    result = cursor.getString(index);
                    if (result != null)
                        uri = Uri.parse(result);
                    else
                        return null;
                }
            } catch (Exception e) {

                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            } finally {
                cursor.close();
            }
        }

        result = uri.getPath();

        //get filename + ext of path
        int cut = result.lastIndexOf('/');
        if (cut != -1)
            result = result.substring(cut + 1);
        return result;
    }

    public static String getExternalSdCardPath() {
        String path = null;

        File sdCardFile = null;
        List<String> sdCardPossiblePath = Arrays.asList("external_sd", "ext_sd", "external", "extSdCard");

        for (String sdPath : sdCardPossiblePath) {
            File file = new File("/mnt/", sdPath);

            if (file.isDirectory() && file.canWrite()) {
                path = file.getAbsolutePath();

                String timeStamp = new SimpleDateFormat("ddMMyyyy_HHmmss").format(new Date());
                File testWritable = new File(path, "test_" + timeStamp);

                if (testWritable.mkdirs()) {
                    testWritable.delete();
                } else {
                    path = null;
                }
            }
        }

        if (path != null) {
            sdCardFile = new File(path);
        } else {
            sdCardFile = new File(Environment.getExternalStorageDirectory().getAbsolutePath());
        }

        return sdCardFile.getAbsolutePath();
    }

    public void goBack(View view) {



        if (Edit_Mode) {
            if (isSettingsOpened){
                animateAndCloseSettings();
            }
            else{

                AlertDialog.Builder builder = new AlertDialog.Builder(this);

                builder.setTitle("Discard Changes");
                builder.setMessage("Are you sure?");

                builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();

                        timerForVideoViewCutOff.cancel();

                        isAudioRequired = true;
                        isVideoRequired = true;
                        splitAndTrim = false;

                        introLayout.setVisibility(View.VISIBLE);
                        uploadVideo.setVisibility(View.VISIBLE);
                        cutVideo.setVisibility(View.GONE);
                        player_control.setVisibility(View.GONE);
                        player.setVisibility(View.GONE);
                        edit_Layout_root.setVisibility(View.GONE);
                        //header_text.setBackgroundResource(R.drawable.home);
                        header_text.setText("VIDEO TRIMMER");
                        videoView.stopPlayback();
                        Edit_Mode = false;

                        checkAndDisplaySplitEnablerNotifier();


                    }
                });

                builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        // Do nothing
                        dialog.dismiss();
                    }
                });

                AlertDialog alert = builder.create();
                alert.show();


            }



        } else {
            Edit_Mode = false;

            super.onBackPressed();
            timerForVideoViewCutOff.cancel();

        }

    }

    @Override
    public void onBackPressed() {
        if (Edit_Mode) {
            if (isSettingsOpened){
                animateAndCloseSettings();
            }
            else{

                AlertDialog.Builder builder = new AlertDialog.Builder(this);

                builder.setTitle("Discard Changes");
                builder.setMessage("Are you sure?");

                builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();

                        timerForVideoViewCutOff.cancel();

                        isAudioRequired = true;
                        isVideoRequired = true;
                        splitAndTrim = false;

                        introLayout.setVisibility(View.VISIBLE);
                        uploadVideo.setVisibility(View.VISIBLE);
                        cutVideo.setVisibility(View.GONE);
                        player_control.setVisibility(View.GONE);
                        player.setVisibility(View.GONE);
                        edit_Layout_root.setVisibility(View.GONE);
                        //header_text.setBackgroundResource(R.drawable.home);
                        header_text.setText("VIDEO TRIMMER");
                        videoView.stopPlayback();
                        Edit_Mode = false;
                        checkAndDisplaySplitEnablerNotifier();

                    }
                });

                builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        // Do nothing
                        dialog.dismiss();
                    }
                });

                AlertDialog alert = builder.create();
                alert.show();


            }

        } else {
            Edit_Mode = false;

            super.onBackPressed();

        }
    }

    public void closeErrorPopUp(View view) {
        uploadVideo.setVisibility(View.VISIBLE);
        introLayout.setVisibility(View.VISIBLE);
        error_PopUp.setVisibility(View.GONE);
    }

    private void openErrorPopUP() {

        isErrorOccured = true;   //new

        error_PopUp.setVisibility(View.VISIBLE);

        edit_Layout_root.setVisibility(View.GONE);

        introLayout.setVisibility(View.GONE);
        uploadVideo.setVisibility(View.GONE);
        cutVideo.setVisibility(View.GONE);
        player_control.setVisibility(View.GONE);
        player.setVisibility(View.GONE);
        //header_text.setBackgroundResource(R.drawable.home);
        header_text.setText("VIDEO TRIMMER");
        videoView.stopPlayback();
        Edit_Mode = false;

        deleteTempFiles();

    }

    public void changeMyVideoName(View view) {
        if (!edit_mode) {
            VideoName_ET.setVisibility(View.VISIBLE);
            videoName_TV.setVisibility(View.GONE);
            edit_icon.setBackgroundResource(R.drawable.ok);
            edit_mode = true;
            //VideoName_ET.setHint(EditingVideoName);


            VideoName_ET.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(VideoName_ET, InputMethodManager.SHOW_IMPLICIT);

            VideoName_ET.setSelection(0);
        } else {


            if (FileOperations.isFilenameValid( VideoName_ET.getText().toString().trim())) {
                VideoName_ET.setVisibility(View.GONE);
                videoName_TV.setVisibility(View.VISIBLE);
                edit_icon.setBackgroundResource(R.drawable.edit_white_icon);
                edit_mode = false;

                EditingVideoName = VideoName_ET.getText().toString().trim();
                if (TextUtils.isEmpty(EditingVideoName)) {
                    setEditingVideoName();
                }
                videoName_TV.setText(EditingVideoName);

                InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
                imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
            } else {
                Toast.makeText(getApplicationContext(),"Invalid name!\nSpecial characters are not allowed",Toast.LENGTH_SHORT).show();
            }
        }
    }


//    public String createTempFile(Uri uri) throws FileNotFoundException {
//        String FILE_NAM  = "video";
//        String outputfile = getFilesDir() + File.separator+FILE_NAM+"_tmp.mp4";
//
//        InputStream in = getContentResolver().openInputStream(uri);
//
//        createFileFromInputStream(in,outputfile);
//
//    }

    @SuppressLint("SetWorldWritable")
    private String createFileFromInputStream(Uri uri) throws FileNotFoundException {

        File dir = new File(Constants.VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String desFilePath = Constants.VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH + System.currentTimeMillis() + ".mp4";

        InputStream in = getContentResolver().openInputStream(uri);

        try {
            File f = new File(desFilePath);
            f.setWritable(true, false);
            OutputStream outputStream = new FileOutputStream(f);
            byte buffer[] = new byte[1024];
            int length = 0;

            while ((length = in.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            in.close();

            return f.getAbsolutePath();
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("error in creating videotrimmer tmp file");
            e.printStackTrace();
        }

        return null;
    }

    private void deleteTempFiles() {
        if (new File(Constants.VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH).exists()) {
            deleteRecursive(new File(Constants.VIDEOTRIMMER_TEMP_FILES_DIRECTORY_PATH));
        }

    }

    void deleteRecursive(File fileOrDirectory) {


        if (fileOrDirectory.isDirectory())
            for (File child : fileOrDirectory.listFiles())
                deleteRecursive(child);

        fileOrDirectory.delete();
    }

    public void checkAndDisplaySplitEnablerNotifier(){

        String message="Split and trim enabled";

        if(splitAndTrim){
            trimEnbledNotifier.setVisibility(View.VISIBLE);
            if(videoSplitTime== 15000){
                trimEnbledNotifier.setText(message+" for 15s");
            }else if( videoSplitTime == 30000){
                trimEnbledNotifier.setText(message+" for 30s");
            }else if( videoSplitTime == 60000){
                trimEnbledNotifier.setText(message+" for 1min");
            }else if( videoSplitTime == 300000){
                trimEnbledNotifier.setText(message+" for 5min");
            }
            else{
                trimEnbledNotifier.setText(message);
            }
        }
        else{
            trimEnbledNotifier.setVisibility(View.GONE);
        }
    }

}

