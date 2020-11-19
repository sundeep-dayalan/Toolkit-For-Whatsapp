package com.cradoapps.whatsapp_toolkit.activity;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.cradoapps.whatsapp_toolkit.R;
import com.github.appintro.AppIntro;
import com.github.appintro.AppIntroFragment;

import org.jetbrains.annotations.Nullable;

public class AppIntroduction extends AppIntro {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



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
                "Sticker Maker",
                getApplicationContext().getString(R.string.stickerMakerAppIntroDescription),
                R.drawable.sticker_logo_black ,
                R.color.black , // getResources().getDimension(resource)
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
        R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));


        addSlide(AppIntroFragment.newInstance(
                "Sticker Maker",
                "Create stunning stickers",
                R.drawable.sticker_logo_black ,
                R.color.black ,
                R.color.white,
                R.color.white,
                R.font.googlesans_regular,
                R.font.googlesans_regular,
                R.drawable.spalsh_bg
        ));
        addSlide(AppIntroFragment.newInstance(
                "Sticker Maker",
                "Create stunning stickers",
                R.drawable.sticker_logo_black ,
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
    }

    @Override
    protected void onDonePressed(@Nullable Fragment currentFragment) {
        onBackPressed();
        super.onDonePressed(currentFragment);
    }
}