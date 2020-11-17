package com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;

import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;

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
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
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

        super.onResume();


    }
}
