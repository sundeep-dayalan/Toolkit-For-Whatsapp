package com.cradoapps.whatsapp_toolkit.Addons.ImageCropper.NormalCrop.sample.data;

import android.net.Uri;

import androidx.annotation.DrawableRes;

import com.cradoapps.whatsapp_toolkit.Utils.App;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * @author yarolegovich
 * 10.02.2017.
 */

public class CropGallery {

    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void removeFromGallery(Uri uri) {
        if (uri.getScheme().startsWith("file")) {
            File f = new File(uri.getPath());
            if (f.exists()) {
                f.delete();
            }
        }
    }



    public static Uri createNewEmptyFile() {
//        Log.d("FilePathInApp",App.getInstance().getFilesDir()+"/"+System.currentTimeMillis() + ".png");
        return Uri.fromFile(new File(
                App.getInstance().getFilesDir(),
                System.currentTimeMillis() + ".png"));

    }


}

