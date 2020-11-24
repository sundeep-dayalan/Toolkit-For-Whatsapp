package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

public class ClickEffectBouncer implements android.view.animation.Interpolator {

    private double mAmplitude = 1;
    private double mFrequency = 10;

    public ClickEffectBouncer(double amplitude, double frequency) {
        mAmplitude = amplitude;
        mFrequency = frequency;
    }

    public float getInterpolation(float time) {
        return (float) (-1 * Math.pow(Math.E, -time / mAmplitude) *
                Math.cos(mFrequency * time) + 1);
    }

    public static void animate(Context context, View view) {

        //USAge
        // ClickEffectBouncer.animate(holder.itemView.getContext(),holder.itemView);
        if(view!=null){
            try {

                final Animation myAnim = AnimationUtils.loadAnimation(context, R.anim.click_bounce);
                ClickEffectBouncer interpolator = new ClickEffectBouncer(0.1, 5);
                myAnim.setInterpolator(interpolator);
                view.startAnimation(myAnim);

            } catch (Resources.NotFoundException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
        }


    }
}
