package com.sundeep.Rado_Whatsapp_Toolkit.Bottom_Fragment;

import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class Instadownloader_download_result extends BottomSheetDialogFragment {

    public Instadownloader_download_result() {
        // Required empty public constructor
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);


    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState){
        View v = inflater.inflate(R.layout.activity_instadownloader_download_result, container, false);
        View layoutOutView=v;


        return v;
    }

}