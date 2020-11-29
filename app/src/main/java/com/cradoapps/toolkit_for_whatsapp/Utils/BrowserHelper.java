package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class BrowserHelper {

    Context context;
    public BrowserHelper(Context context){
        this.context=context;
    }

    public void openUrl(String url){
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(Intent.createChooser(intent, "Choose your browser"));// Choose browser is arbitrary :)

    }
}
