package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;

import com.google.android.material.snackbar.Snackbar;
import com.nabinbhandari.android.permissions.PermissionHandler;
//import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.AppRater;
//import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.CommonUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;

/**
 * Created by Crado on 04-09-2020.
 */

public class BaseActivity extends AppCompatActivity {

    protected ProgressDialog mProgressDialog;
    public Context context;
    private FragmentActivity fragmentActivity;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));
        this.fragmentActivity = this;
        context = this;

//        AppRater.app_launched(this);
        mProgressDialog = new ProgressDialog(context);
        mProgressDialog.setMessage("Loading,Please wait...");
        mProgressDialog.setTitle("Loading");
        mProgressDialog.setCancelable(false);
        mProgressDialog.setCanceledOnTouchOutside(false);

    }




    @Override
    protected void onDestroy() {
        super.onDestroy();

    }


    @Override
    protected void onResume() {
        String[] permissions = {Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
        String rationale = "Please provide permission so that you can …";
        com.nabinbhandari.android.permissions.Permissions.Options options = new com.nabinbhandari.android.permissions.Permissions.Options()
                .setRationaleDialogTitle("Info")
                .setSettingsDialogTitle("Warning");
        com.nabinbhandari.android.permissions.Permissions.check(BaseActivity.this/*context*/, permissions, rationale, options, new PermissionHandler() {
            @Override
            public void onGranted() {
            }

            @Override
            public void onDenied(Context context, ArrayList<String> deniedPermissions) {
                // permission denied, block the feature.
            }
        });

        super.onResume();


    }
}
