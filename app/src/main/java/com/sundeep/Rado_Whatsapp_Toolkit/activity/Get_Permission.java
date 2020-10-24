package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class Get_Permission extends AppCompatActivity {
    ImageView logo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get__permission);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));
        logo=findViewById(R.id.logo);
    }

    public void allow(View view) {
        if (Build.VERSION.SDK_INT >= 23) {


            final String[] permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE};


                ActivityCompat.requestPermissions(this, permissions, 123);


        }
    }

    public void deny(View view) {
        System.exit(0);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @Nullable String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == 123){


            if (grantResults.length != 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Intent intent = new Intent(Get_Permission.this, HomeActivity.class);
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                    ActivityOptionsCompat options = ActivityOptionsCompat.
//                            makeSceneTransitionAnimation(this, logo, "logo");
//                    startActivity(intent, options.toBundle());
//                }
//                else {
                    startActivity(intent);
               // }

            }else{

                Toast.makeText(this,getString(R.string.if_not_permitted),Toast.LENGTH_SHORT).show();

            }
        }
    }
}
