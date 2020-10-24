package com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.image;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.CropResultReceiver.CropResultReceiver;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.CropActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;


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

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(context));


        if ( EditImageActivity.isCropingForPhotoEditor ) {

            Intent intent = new Intent(ACTION_CROP_COMPLETED);
            System.out.println("Intent:"+intent);
            intent.putExtra(EXTRA_URI, croppedImageUri);
            context.sendBroadcast(intent);

        } else {

           // String identifier_data= ((CropActivity)context).identifier_data;

            if(CropActivity.identifier_data==null){

                Intent in=new Intent(context, EditImageActivity.class);
                in.setData(croppedImageUri);
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);
            }
            else{
                Intent in=new Intent(context,EditImageActivity.class);
                in.setData(croppedImageUri);
                in.putExtra("IDENTIFIER",CropActivity.identifier_data);
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);
            }
        }


    }

    public static void onCropFailed(Context context, Throwable e) {

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(context));
        Intent intent = new Intent(ACTION_CROP_COMPLETED);
        intent.putExtra(EXTRA_ERROR, e);
        context.sendBroadcast(intent);
    }

    private Listener listener;

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle extras = intent.getExtras();
        System.out.println("OnReceive");

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(context));

          boolean isCropingForPhotoEditor=EditImageActivity.isCropingForPhotoEditor;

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

                if( (context instanceof EditImageActivity)  ){
                    System.out.println("Instance of : EditImageActivity");
                    listener.onCropSuccess((Uri) extras.getParcelable(EXTRA_URI));
                    EditImageActivity.isCropingForPhotoEditor=false;
                    //listener=null;
                }else if( !(context instanceof EditImageActivity) && ! isCropingForPhotoEditor){
                    listener=null;
                    System.out.println("Other ELSE:"+context.toString());

//                    String identifier_data= ((CropActivity)context).identifier_data;
//                    if(identifier_data==null){
//
//                        System.out.println("CropIwaResultReceiver: Opening Photo editor...");
//                        Uri croppedImageUri=((Uri)extras.getParcelable(EXTRA_URI));
//                        Intent in=new Intent(context, EditImageActivity.class);
//                        in.setData(croppedImageUri);
//                        in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        context.startActivity(in);
//                    }
//                    else{
//                        System.out.println("CropIwaResultReceiver: Opening Sticker editor...");
//
//                        Intent in=new Intent(context,EditImageActivity.class);
//                        Uri croppedImageUri=((Uri)extras.getParcelable(EXTRA_URI));
//                        in.setData(croppedImageUri);
//                        in.putExtra("IDENTIFIER",identifier_data);
//                        in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        context.startActivity(in);
//                    }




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
