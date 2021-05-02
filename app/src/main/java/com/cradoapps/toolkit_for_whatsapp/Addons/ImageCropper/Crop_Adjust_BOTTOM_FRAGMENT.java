package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper;


import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.FreeHandCrop.FreeHandCropActivity;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.whatsapp_toolkit.R;

import java.util.Objects;

public class Crop_Adjust_BOTTOM_FRAGMENT extends BottomSheetDialogFragment {

    ImageView previewImage;
    Bitmap bitmap;
    TextView head, btn_continue_TV;
    Button adjust, redo;
    Typeface customFont;
    RelativeLayout btn_continue;


    public Crop_Adjust_BOTTOM_FRAGMENT() {
        // Required empty public constructor
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        // super.onDismiss(dialog);

    }

    @Override
    public void onResume() {
        super.onResume();
        System.out.println("On resume called123");
        adjust.setClickable(true);
        adjust.setEnabled(true);
        redo.setClickable(true);
        btn_continue.setClickable(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        View v = inflater.inflate(R.layout.crp_activity_crop__adjust__bottom_fragment, container, false);
        View layoutOutView = v;


        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(getContext()));

        if (EditImageActivity.previewForPhotoEditor) {

            bitmap = ((EditImageActivity) Objects.requireNonNull(getContext())).stickerBitmap;
        } else {

            bitmap = ((FreeHandCropActivity) getContext()).getCroppedImageBitmap();
        }

        previewImage = v.findViewById(R.id.previewImage);
        previewImage.setImageBitmap(bitmap);

        btn_continue_TV = v.findViewById(R.id.btn_continue_TV);

        btn_continue = v.findViewById(R.id.btn_continue);

        adjust = v.findViewById(R.id.adjust);
        redo = v.findViewById(R.id.redo);

        if (EditImageActivity.previewForPhotoEditor) {
            adjust.setVisibility(View.GONE);
            redo.setText("Cancel");
        }
        // customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");

        head = v.findViewById(R.id.head);
        head.setTypeface(customFont);
        btn_continue_TV.setTypeface(customFont);


        redo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);
                view.setEnabled(false);
                view.setClickable(false);
                if (!EditImageActivity.previewForPhotoEditor) {
                    ((FreeHandCropActivity) getContext()).resetView();
                }

                dismiss();
            }
        });

        adjust.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);
                view.setEnabled(false);
                view.setClickable(false);

                ((FreeHandCropActivity) getContext()).makeIntentToAdjust(bitmap);
            }
        });

        btn_continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);
                view.setEnabled(false);
                view.setClickable(false);

                if (EditImageActivity.previewForPhotoEditor) {
                    ((EditImageActivity) getContext()).makeIntent();
                    EditImageActivity.previewForPhotoEditor = false;
                } else {
                    ((FreeHandCropActivity) getContext()).makeIntentToEditor(bitmap);
                }
            }
        });

        return v;
    }

//    public void redo(View v)
//    {
//
//    }
//
//    public void adjust(View v)
//    {
//
//    }
//
//    public void continueMethod(View v)
//    {
//
//    }
}
