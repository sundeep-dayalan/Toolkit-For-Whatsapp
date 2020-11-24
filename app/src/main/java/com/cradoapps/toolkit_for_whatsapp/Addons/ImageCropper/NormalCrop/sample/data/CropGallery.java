package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample.data;

import android.net.Uri;

import com.cradoapps.toolkit_for_whatsapp.Utils.App;

import java.io.File;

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

