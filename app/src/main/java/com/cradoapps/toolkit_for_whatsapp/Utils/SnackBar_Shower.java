package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.view.View;

import com.google.android.material.snackbar.Snackbar;

public class SnackBar_Shower {

    View rootLayout;

    public SnackBar_Shower(View layout) {
        rootLayout = layout;
    }

    public void show(String message) {
        Snackbar snackbar = Snackbar
                .make(rootLayout, message, Snackbar.LENGTH_LONG);
        snackbar.show();
    }

}
