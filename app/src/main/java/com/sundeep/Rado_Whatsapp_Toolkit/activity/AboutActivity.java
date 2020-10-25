package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.plus.PlusOneButton;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.CrashReportListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class AboutActivity extends AppCompatActivity {

    private PlusOneButton mPlusOneButton;
    private static final int PLUS_ONE_REQUEST_CODE = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        Toolbar toolbar = findViewById(R.id.toolbarabout);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);


        mPlusOneButton = (PlusOneButton) findViewById(R.id.plus_one_button);


        Button licenseGlide = findViewById(R.id.licenseinfoglide);
        licenseGlide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent i = new Intent(AboutActivity.this, LicenseActivity.class);
                i.putExtra("lib", "glide");
                startActivity(i);

            }
        });

        Button licensePhotoview = findViewById(R.id.licenseinfophotoview);
        licensePhotoview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent i = new Intent(AboutActivity.this, LicenseActivity.class);
                i.putExtra("lib", "photoview");
                startActivity(i);

            }
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        mPlusOneButton.initialize("https://play.google.com/store/apps/details?id=" + getApplicationContext().getPackageName(), PLUS_ONE_REQUEST_CODE);


    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    public void developerInfo(View view) {

        String url = "http://www.sundeepdayalan.in";
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        startActivity(i);
    }

    public void goBack(View view) {
        super.onBackPressed();
    }
}
