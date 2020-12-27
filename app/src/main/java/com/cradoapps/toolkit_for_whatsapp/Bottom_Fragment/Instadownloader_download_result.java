package com.cradoapps.toolkit_for_whatsapp.Bottom_Fragment;

import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Insta_Downloader;
import com.cradoapps.whatsapp_toolkit.R;

import org.apache.commons.lang.StringEscapeUtils;

import java.io.File;

public class Instadownloader_download_result extends BottomSheetDialogFragment {

    TextView download_complete_TV, play_button, duration_tv, downloaded_head, downloaded_desc, share_btn;
    ImageView image_thumbnail, downloaded_profilepic;
    RelativeLayout multipost_logo, openDownload_area1, openDownload_area2;
    TextView myDownloads, close;

    Typeface customFont, customFont_B, customFont_M, customFont_R;


    public Instadownloader_download_result() {
        // Required empty public constructor
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);


    }

    @Override
    public void onResume() {
        super.onResume();

        getDialog().setOnKeyListener(new DialogInterface.OnKeyListener()
        {
            @Override
            public boolean onKey(android.content.DialogInterface dialog, int keyCode,android.view.KeyEvent event) {

                if ((keyCode ==  android.view.KeyEvent.KEYCODE_BACK))
                {
                   // System.out.println("Closing..");
                   closeFragment();

                    return true; // pretend we've processed it
                }
                else
                    return false; // pass on to be processed as normal
            }
        });
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_instadownloader_download_result, container, false);
        View layoutOutView = v;

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(v.getContext()));
        customFont = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_bold.ttf");
        customFont_M = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_regular.ttf");

        download_complete_TV = v.findViewById(R.id.download_complete_TV);
        download_complete_TV.setTypeface(customFont_M);
        image_thumbnail = v.findViewById(R.id.image_thumbnail);
        play_button = v.findViewById(R.id.play_button);
        duration_tv = v.findViewById(R.id.duration_tv);

        downloaded_profilepic = v.findViewById(R.id.downloaded_profilepic);
        downloaded_head = v.findViewById(R.id.downloaded_head);
        downloaded_head.setTypeface(customFont_R);
        downloaded_desc = v.findViewById(R.id.downloaded_desc);
        downloaded_desc.setTypeface(customFont_R);
        share_btn = v.findViewById(R.id.share_btn);
        multipost_logo = v.findViewById(R.id.multipost_logo);
        openDownload_area1 = v.findViewById(R.id.openDownload_area1);
        openDownload_area2 = v.findViewById(R.id.openDownload_area2);
        myDownloads = v.findViewById(R.id.myDownloads);
        myDownloads.setTypeface(customFont_M);
        close = v.findViewById(R.id.close);

        String profilePicUrl = ((Insta_Downloader) getContext()).profilePicUrl;
        if (profilePicUrl != null) {
            Glide.with(getContext())
                    .load(profilePicUrl)
                    .apply(new RequestOptions().circleCrop())
                    .into(downloaded_profilepic);
        } else {
            Glide.with(getContext())
                    .load(R.drawable.image_placeholder)
                    .apply(new RequestOptions().circleCrop())
                    .into(downloaded_profilepic);
        }

        if (((Insta_Downloader) getContext()).downloadMessage != null) {
            download_complete_TV.setText(((Insta_Downloader) getContext()).downloadMessage);
        }

        String username = ((Insta_Downloader) getContext()).username;
        if (username != null) {
            downloaded_head.setText(username);
        }

        String desc = StringEscapeUtils.unescapeJava(((Insta_Downloader) getContext()).description);
        System.out.println("CONVERTED DESC: " + desc);

        if (desc != null) {
            downloaded_desc.setText(desc);
        }


        String path = ((Insta_Downloader) getContext()).FilePath;
        if (path.endsWith(".mp4")) {
            duration_tv.setVisibility(View.VISIBLE);
            play_button.setVisibility(View.VISIBLE);

            try {
                duration_tv.setText(((Insta_Downloader) getContext()).getDuration(path));
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                System.out.println("Error geting duration: " + e);
                dismiss();
                ((Insta_Downloader) getContext()).showErrorDiolog();
                e.printStackTrace();
            }

        } else {
            play_button.setVisibility(View.GONE);
            duration_tv.setVisibility(View.GONE);
        }

        Glide
                .with(getContext())
                .load(new File(path))
                .fitCenter()
                .into(image_thumbnail);

        if (((Insta_Downloader) getContext()).outPutFiles.size() > 1) {
            multipost_logo.setVisibility(View.VISIBLE);

        } else {
            multipost_logo.setVisibility(View.GONE);
        }

        openDownload_area1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((Insta_Downloader) getContext()).openViewer();
            }
        });

        openDownload_area2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((Insta_Downloader) getContext()).openViewer();
            }
        });

        myDownloads.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(), view);

                ((Insta_Downloader) getContext()).myDownloads();
            }
        });

        share_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ((Insta_Downloader) getContext()).share();
            }
        });

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                closeFragment();

            }
        });


        return v;
    }

    private void closeFragment(){
        ((Insta_Downloader) getContext()).closeDownloadCompleteBottomFragment();
        ((Insta_Downloader) getContext()).showPasteURLLayout(true);
        ((Insta_Downloader) getContext()).link_edit_text.setText("");
    }

}