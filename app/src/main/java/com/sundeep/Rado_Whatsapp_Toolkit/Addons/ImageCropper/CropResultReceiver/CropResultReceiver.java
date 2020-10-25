package com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.CropResultReceiver;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.CrashReportListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;


public class CropResultReceiver extends AppCompatActivity {
    String intentUriGetter = "CroppedUri";

    Uri imageUri;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.crp_activity_main);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        try {
            Intent intent = getIntent();
            imageUri = intent.getParcelableExtra(intentUriGetter);

            ImageView image = (ImageView) findViewById(R.id.imageView);
            Log.d("URI_TYPE", "onCreate: " + imageUri.getPath());
            image.setImageURI(imageUri);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

    }


}