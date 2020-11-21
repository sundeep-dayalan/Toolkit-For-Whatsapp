package com.cradoapps.whatsapp_toolkit.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.cradoapps.whatsapp_toolkit.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.App;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.Utils.SharedPrefs;
import com.github.appintro.AppIntro;
import com.github.appintro.AppIntroFragment;

import org.jetbrains.annotations.Nullable;

public class AppIntroduction extends AppIntro {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setStatusBarColor(ContextCompat.getColor(AppIntroduction.this, R.color.home_activity_dark_bg));



        /**
         * Generates a new instance for [AppIntroFragment]
         *
         * @param title CharSequence which will be the slide title
         * @param description CharSequence which will be the slide description
         * @param imageDrawable @DrawableRes (Integer) the image that will be
         *                             displayed, obtained from Resources
         * @param backgroundColor @ColorInt (Integer) custom background color
         * @param titleColor @ColorInt (Integer) custom title color
         * @param descriptionColor @ColorInt (Integer) custom description color
         * @param titleTypefaceFontRes @FontRes (Integer) custom title typeface obtained
         *                             from Resources
         * @param descriptionTypefaceFontRes @FontRes (Integer) custom description typeface obtained
         *                             from Resources
         * @param backgroundDrawable @DrawableRes (Integer) custom background drawable
         *
         * @return An [AppIntroFragment] created instance
         */

        addSlide(AppIntroFragment.newInstance(
                Constants.STICKER_MAKER_ACTIVITY_LABEL,
                getApplicationContext().getString(R.string.stickerMakerAppIntroDescription),
                R.drawable.sticker_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
        R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));


        addSlide(AppIntroFragment.newInstance(
                Constants.BROADCASTER_ACTIVITY_LABEL,
                getApplicationContext().getString(R.string.broadcasterAppIntroDescription),
                R.drawable.broadcaster_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
                R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));
        addSlide(AppIntroFragment.newInstance(
                Constants.MEMORY_MANAGER_ACTIVITY_LABEL,
                getApplicationContext().getString(R.string.memoryManagerAppIntroDescription),
                R.drawable.memory_manager_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
                R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));

        addSlide(AppIntroFragment.newInstance(
                Constants.DP_EDITOR_ACTIVITY_LABEL,
                getApplicationContext().getString(R.string.dpEditorAppIntroDescription),
                R.drawable.dpeditor_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
                R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));

        addSlide(AppIntroFragment.newInstance(
                Constants.INSTA_DOWNLOADER_ACTIVITY_LABEL,
                getApplicationContext().getString(R.string.instaDownloaderAppIntroDescription),
                R.drawable.instadownloader_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
                R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));

        addSlide(AppIntroFragment.newInstance(
                Constants.VIDEO_TRIMMER_ACTIVITY_LABEL,
                getApplicationContext().getString(R.string.videoTrimmerAppIntroDescription),
                R.drawable.videotrimmer_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
                R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));


    }


    @Override
    protected void onSkipPressed(@Nullable Fragment currentFragment) {
        super.onSkipPressed(currentFragment);

        try {
            SharedPrefs.setBooleanPreference(getApplicationContext(),"isAppIntroductionDisplayed",true);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            e.printStackTrace();
        }


        if (ContextCompat.checkSelfPermission(AppIntroduction.this,
                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                Intent i = new Intent(getApplicationContext(), Get_Permission.class);
                startActivity(i);

        }
        else{
            Intent i = new Intent(getApplicationContext(), HomeActivity.class);
            startActivity(i);
        }
    }

    @Override
    protected void onDonePressed(@Nullable Fragment currentFragment) {
        onBackPressed();
        super.onDonePressed(currentFragment);

        try{
        SharedPrefs.setBooleanPreference(getApplicationContext(),"isAppIntroductionDisplayed",true);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            e.printStackTrace();
        }

        if (ContextCompat.checkSelfPermission(AppIntroduction.this,
                Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            Intent i = new Intent(getApplicationContext(), Get_Permission.class);
            startActivity(i);

        }
        else{
            Intent i = new Intent(getApplicationContext(), HomeActivity.class);
            startActivity(i);
        }

    }
}