package com.cradoapps.toolkit_for_whatsapp.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;

public class Get_Permission extends AppCompatActivity {
    TextView logo;
    TextView next, deny;
    RelativeLayout storage_permission;
    private static final int SYSTEM_ALERT_WINDOW_PERMISSION = 2084;
    RelativeLayout display_over_apps_permission;
    TextView header_text;
    Typeface gothic_B;

    TextView autoStart_desc,floating_desc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get__permission);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        logo = findViewById(R.id.logo);
        next = findViewById(R.id.next);
        next.setVisibility(View.GONE);
        deny = findViewById(R.id.deny);
        storage_permission = findViewById(R.id.storage_permission);
        display_over_apps_permission = findViewById(R.id.display_over_apps_permission);
        header_text = findViewById(R.id.header_text);
        gothic_B = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        header_text.setTypeface(gothic_B);

        autoStart_desc=findViewById(R.id.autoStart_desc);
        floating_desc=findViewById(R.id.floating_desc);
    }

    public void allow(View view) {
        if (Build.VERSION.SDK_INT >= 23) {


            final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};


            ActivityCompat.requestPermissions(this, permissions, 123);


        }
    }

    public void deny(View view) {
        //System.exit(0);
        finishAffinity();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @Nullable String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 123) {


            if (grantResults.length != 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                next.setVisibility(View.VISIBLE);
                deny.setVisibility(View.GONE);
                storage_permission.setVisibility(View.GONE);

            } else {

                Toast.makeText(this, getString(R.string.if_not_permitted), Toast.LENGTH_SHORT).show();

            }

        } else if (requestCode == SYSTEM_ALERT_WINDOW_PERMISSION) {


            if (grantResults.length != 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                display_over_apps_permission.setVisibility(View.GONE);

            }

        }
    }

    public void openStorageDesc(View view){



        if(autoStart_desc.getVisibility()==View.VISIBLE){
            autoStart_desc.setVisibility(View.GONE);
            view.setRotation(270);
        }
        else {
            autoStart_desc.setVisibility(View.VISIBLE);
            view.setRotation(90);
        }
    }
    public void next(View view) {

        //ClickEffectBouncer.animate(getApplicationContext(),view);
        next.setText("Thanks for unboxing the Toolkit!");
        view.setClickable(false);
        view.setEnabled(false);
        //view.setVisibility(View.GONE);
        Intent intent = new Intent(Get_Permission.this, HomeActivity.class);
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                    ActivityOptionsCompat options = ActivityOptionsCompat.
//                            makeSceneTransitionAnimation(this, logo, "logo");
//                    startActivity(intent, options.toBundle());
//                }
//                else {
        startActivity(intent);

    }

    public void allowDisplayOverApps(View view) {
        Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION);
    }
}
