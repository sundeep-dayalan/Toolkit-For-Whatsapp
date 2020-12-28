package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;

import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample.CropActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.activity.Dp_Editor;


/**
 * @author yarolegovich
 * 25.02.2017.
 */
public class CropIwaResultReceiver extends BroadcastReceiver {
    private static final String ACTION_CROP_COMPLETED = "cropIwa_action_crop_completed";
    private static final String EXTRA_ERROR = "extra_error";
    private static final String EXTRA_URI = "extra_uri";

    public static void onCropCompleted(Context context, Uri croppedImageUri) {
//        Intent intent = new Intent(context,EditImageActivity.class);
//        intent.putExtra(EXTRA_URI, croppedImageUri);
//        Log.d("Intent","Intent");
//        context.startActivity(intent);
//        Intent intent = new Intent(context, EditImageActivity.class);
//      //  intent.putExtra("CroppedUri", croppedImageUri);
//        intent.setData(croppedImageUri);
//       Log.d("Intent","Intent");
//        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        context.startActivity(intent);

        System.out.println("Croping class: "+context);
        System.out.println("isCropingForPhotoEditor: "+EditImageActivity.isCropingForPhotoEditor);
        System.out.println("isCropingForDpEditor: "+Dp_Editor.isCropingForDpEditor);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));


        if (EditImageActivity.isCropingForPhotoEditor) {

            Intent intent = new Intent(ACTION_CROP_COMPLETED);
            System.out.println("Intent1:" + intent);
            intent.putExtra(EXTRA_URI, croppedImageUri);
            context.sendBroadcast(intent);

        }
        else if(Dp_Editor.isCropingForDpEditor){
            Intent intent = new Intent(ACTION_CROP_COMPLETED);
            System.out.println("Intent2:" + intent);
            intent.putExtra(EXTRA_URI, croppedImageUri);
            context.sendBroadcast(intent);
        }
        else {

            // String identifier_data= ((CropActivity)context).identifier_data;

            if (CropActivity.identifier_data == null) {

                Intent in = new Intent(context, EditImageActivity.class);
                in.setData(croppedImageUri);
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);
            } else {
                Intent in = new Intent(context, EditImageActivity.class);
                in.setData(croppedImageUri);
                in.putExtra("IDENTIFIER", CropActivity.identifier_data);
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);
            }
        }


    }

    public static void onCropFailed(Context context, Throwable e) {

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
        Intent intent = new Intent(ACTION_CROP_COMPLETED);
        intent.putExtra(EXTRA_ERROR, e);
        context.sendBroadcast(intent);
    }

    private Listener listener;

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle extras = intent.getExtras();
        System.out.println("OnReceive");

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));

        boolean isCropingForPhotoEditor = EditImageActivity.isCropingForPhotoEditor;

        if (listener != null) {

//            try {
//                killBroadCastReceiver(context);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }

            if (extras.containsKey(EXTRA_ERROR)) {
                System.out.println(" listener.onCropFailed");
                listener.onCropFailed((Throwable) extras.getSerializable(EXTRA_ERROR));
            } else if (extras.containsKey(EXTRA_URI)) {

                if ((context instanceof EditImageActivity)) {
                    System.out.println("Instance of : EditImageActivity");
                    listener.onCropSuccess((Uri) extras.getParcelable(EXTRA_URI));
                    EditImageActivity.isCropingForPhotoEditor = false;
                    //listener=null;
                }
                else if((context instanceof Dp_Editor)){
                    System.out.println("Instance of : Dp_Editor");
                    listener.onCropSuccess((Uri) extras.getParcelable(EXTRA_URI));
                    Dp_Editor.isCropingForDpEditor = false;
                }
                else if (!(context instanceof EditImageActivity) && !isCropingForPhotoEditor
                && !(context instanceof Dp_Editor) && !Dp_Editor.isCropingForDpEditor) {
                    listener = null;
                    System.out.println("Other ELSE:" + context.toString());


                }


            }


        }
    }


    public void register(Context context) {
        IntentFilter filter = new IntentFilter(ACTION_CROP_COMPLETED);
        context.registerReceiver(this, filter);
    }

    public void unregister(Context context) {
        context.unregisterReceiver(this);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void onCropSuccess(Uri croppedUri);

        void onCropFailed(Throwable e);
    }
}
