package com.sundeep.Rado_Whatsapp_Toolkit.Utils;

import android.content.Context;
import android.content.Intent;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;

public class ActivityTransitionStyle {

    public void animateAndMakeTransition(Context fromActivity, Class toActivity) {


        try {
            fromActivity.startActivity(new Intent(fromActivity, toActivity));
            Animatoo.animateSlideRight(fromActivity);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, fromActivity);
            e.printStackTrace();
            Intent in = new Intent(fromActivity, toActivity);
            fromActivity.startActivity(in);
        }


        //   new ActivityTransitionStyle().animateAndMakeTransition(this,HomeActivity.class);

    }
}
