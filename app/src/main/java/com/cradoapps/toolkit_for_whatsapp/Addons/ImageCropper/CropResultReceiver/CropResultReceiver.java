package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.CropResultReceiver;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;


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