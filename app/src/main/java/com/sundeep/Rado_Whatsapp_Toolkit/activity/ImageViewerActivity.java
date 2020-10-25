package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.github.chrisbanes.photoview.PhotoView;
import com.squareup.picasso.Picasso;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.OnSwipeTouchListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.filesoperations.FileOperations;

import java.io.File;
import java.io.IOException;

public class ImageViewerActivity extends AppCompatActivity {

    String path,show_save_button;
    PhotoView mPhotoView;
    Uri imageUri;
    TextView save,share;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.i_activity_image_viewer);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));
        getWindow().setStatusBarColor(ContextCompat.getColor(ImageViewerActivity.this, R.color.black));// set status background white


        save=findViewById(R.id.save);
        share=findViewById(R.id.share);



        mPhotoView = findViewById(R.id.imageviewer);






        try{
        path = getIntent().getExtras().getString("path");
        imageUri=getIntent().getParcelableExtra("URI");
            show_save_button=getIntent().getExtras().getString("save");

        }catch (NullPointerException e){
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            Toast.makeText(this,getString(R.string.imageviewer_error)+e,Toast.LENGTH_SHORT).show();
        }


        if(imageUri==null)   // for sticker view from sticker details activity
        {
            mPhotoView.setImageURI(Uri.parse(path));

            if(show_save_button!=null)
            {
                if(!show_save_button.equals("true"))
                {
                    save.setVisibility(View.GONE);
                    share.setVisibility(View.VISIBLE);
                }
            }

        }
        else{
            Picasso.get()
                    .load(imageUri) // Add this
                    .config(Bitmap.Config.RGB_565)
                    .into(mPhotoView);

            save.setVisibility(View.GONE);
            share.setVisibility(View.VISIBLE);
        }


        mPhotoView.setOnTouchListener(new OnSwipeTouchListener(ImageViewerActivity.this) {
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
                ImageViewerActivity.super.onBackPressed();
            }

        });



    }





    @Override
    public void onBackPressed()
    {
        super.onBackPressed();
    }



    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    public void saveThisStory(View view) throws IOException {
        try {
            File file=new File(path);
            FileOperations.saveAndRefreshFiles(file);
        }
        catch (Exception e)
        {
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            Toast.makeText(getApplicationContext(),"Something went wroung",Toast.LENGTH_SHORT).show();
        }

    }

    public void shareThisStory(View view) {
        try {
            File file=new File(path);
            FileOperations.shareFile(file,ImageViewerActivity.this,'i');

        }
        catch (Exception e)
        {
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            Toast.makeText(getApplicationContext(),"Something went wroung"+e,Toast.LENGTH_SHORT).show();
        }
    }
}
