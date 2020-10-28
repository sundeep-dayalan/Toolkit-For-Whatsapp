package com.cradoapps.whatsapp_toolkit.Utils;

import android.view.View;

public class DoubleClickPreventer {

    public static void preventTwoClick(final View view){
        view.setEnabled(false);
        view.postDelayed(new Runnable() {
            public void run() {
                view.setEnabled(true);
            }
        }, 500);
    }
}
