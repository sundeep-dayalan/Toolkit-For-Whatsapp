package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.view.View;


public class DoubleClickPreventer {

    private static final long MIN_CLICK_INTERVAL = 600;

    private static long mLastClickTime;

    public static void preventTwoClick(final View view) {

        view.setSelected(true);
        view.setEnabled(false);
        view.setClickable(false);
        view.setActivated(false);

        view.postDelayed(new Runnable() {
            public void run() {
                view.setSelected(true);
                view.setEnabled(true);
                view.setClickable(true);
                view.setActivated(true);
            }
        }, 2000);
    }


}
