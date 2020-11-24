package com.cradoapps.toolkit_for_whatsapp.Bottom_Fragment;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Insta_Downloader;
import com.cradoapps.whatsapp_toolkit.R;

public class Instadownloader_signin extends BottomSheetDialogFragment {

    Typeface customFont, customFont_B, customFont_M, customFont_R;
    TextView head, instaLoginButtonText;
    CheckBox license_agreement;

    boolean isPolicyAccepted = false;

    RelativeLayout login_btn;

    public Instadownloader_signin() {
        // Required empty public constructor
    }

    @Override
    public void onResume() {
        super.onResume();


        getDialog().setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(android.content.DialogInterface dialog, int keyCode,
                                 android.view.KeyEvent event) {

                if ((keyCode == android.view.KeyEvent.KEYCODE_BACK)) {

                    if (event.getAction() != KeyEvent.ACTION_DOWN)
                        return true;
                    else {
                        dismiss();
                        System.out.println("BACK");
                        Intent in = new Intent(App.getAppContext(), HomeActivity.class);
                        in.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(in);

                        return true;
                    }
                } else
                    return false;
            }
        });
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_instadownloader_signin, container, false);
        View layoutOutView = v;

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(v.getContext()));

        customFont = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_bold.ttf");
        customFont_M = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_regular.ttf");
        login_btn = v.findViewById(R.id.login_btn);

        head = v.findViewById(R.id.head);
        head.setTypeface(customFont_R);
        instaLoginButtonText = v.findViewById(R.id.instaLoginButtonText);
        instaLoginButtonText.setTypeface(customFont_R);
        license_agreement = v.findViewById(R.id.license_agreement);

        login_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(), view);

                if (isPolicyAccepted) {
                    try {
                        ((Insta_Downloader) getContext()).loginToIntragram();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getContext(), "You must accept our privacy policy", Toast.LENGTH_SHORT).show();
                }
            }
        });

        license_agreement.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isAccepted) {

                System.out.println(isAccepted);
                if (isAccepted) {
                    login_btn.setBackgroundColor(Color.parseColor("#FFFFFF"));
                    isPolicyAccepted = true;
                } else {
                    login_btn.setBackgroundColor(Color.parseColor("#CAC4C4"));
                    isPolicyAccepted = false;
                }
            }
        });

        return v;
    }
}