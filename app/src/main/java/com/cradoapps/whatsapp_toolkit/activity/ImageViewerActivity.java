package com.cradoapps.whatsapp_toolkit.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.balysv.materialripple.MaterialRippleLayout;
import com.bumptech.glide.Glide;
import com.cradoapps.whatsapp_toolkit.Utils.ClickEffectBouncer;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.github.chrisbanes.photoview.PhotoView;
import com.jsibbold.zoomage.ZoomageView;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.Listeners.OnSwipeTouchListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.FileOperations;
import com.wang.avi.AVLoadingIndicatorView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class ImageViewerActivity extends AppCompatActivity {

    String path, show_save_button;
    ZoomageView mPhotoView;
    Uri imageUri;
    TextView shareFiles;
    MaterialRippleLayout shareLayout,saveLayout;
    AVLoadingIndicatorView shareAviLoader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.i_activity_image_viewer);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));



        shareLayout = findViewById(R.id.shareLayout);
        shareAviLoader=findViewById(R.id.shareAviLoader);
        shareAviLoader.show();
        shareFiles=findViewById(R.id.shareFiles);
        saveLayout=findViewById(R.id.saveLayout);


        mPhotoView = findViewById(R.id.imageviewer);


        try {
            path = getIntent().getExtras().getString("path");
            imageUri = getIntent().getParcelableExtra("URI");
            show_save_button = getIntent().getExtras().getString("save");

        } catch (NullPointerException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Toast.makeText(this, getString(R.string.imageviewer_error) + e, Toast.LENGTH_SHORT).show();
        }


        if (imageUri == null)   // for sticker view from sticker details activity
        {
            mPhotoView.setImageURI(Uri.parse(path));

            if (show_save_button != null) {
                if (!show_save_button.equals("true")) {
                    saveLayout.setVisibility(View.GONE);
                    shareLayout.setVisibility(View.VISIBLE);
                }
            }

        } else {
//            Picasso.get()
//                    .load(imageUri) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .into(mPhotoView);

            Glide.with(this)
                    .load(imageUri)
                    .into(mPhotoView);

            saveLayout.setVisibility(View.GONE);
            shareLayout.setVisibility(View.VISIBLE);
        }


//        mPhotoView.setOnTouchListener(new OnSwipeTouchListener(ImageViewerActivity.this) {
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
//                ImageViewerActivity.super.onBackPressed();
//            }
//
//        });


    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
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
            Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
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

            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            startActivityForResult(Intent.createChooser(intent, "Sharing " + uris.size() + " files.."), 200);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }


    }
}
