package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;

import org.json.JSONException;

public class Broadcaster_Backup_BTM_FRGMNT extends BottomSheetDialogFragment {

    TextView head,upToDate_TV,backupStatus,status_logo;
    Typeface customFont_B,customFont_L,customFont_R;
    Button backup_btn;
    RelativeLayout upToDate_Layout;
    String BACKUP_STATUS;
    ProgressBar progressBarLayout;

    boolean isBackupNowClicked=false;


    public Broadcaster_Backup_BTM_FRGMNT() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_broadcaster_backup, container, false);
        View layoutOutView=v;

        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_L= Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R= Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_regular.ttf");

        head=v.findViewById(R.id.head);
        head.setTypeface(customFont_R);
        backup_btn=v.findViewById(R.id.backup_btn);
        backup_btn.setTypeface(customFont_L);
        upToDate_Layout=v.findViewById(R.id.upToDate_Layout);
        upToDate_TV=v.findViewById(R.id.upToDate_TV);
        backupStatus=v.findViewById(R.id.backupStatus);
        status_logo=v.findViewById(R.id.status_logo);
        progressBarLayout=v.findViewById(R.id.progressBarLayout);

        progressBarLayout.setVisibility(View.GONE);

        updateStatus();

        backup_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(isBackupNowClicked){
                    isBackupNowClicked=false;
                    cancelBackup();
                    setInComplete_State();

                }else{
                    isBackupNowClicked=true;
                    startBackup();
                    setInProgress_State();
                }


                //setInProgress_State();
            }
        });

        return v;
    }

    private void updateStatus() {
       try {
           BACKUP_STATUS=Broadcaster_JSON.getBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID);
           System.out.println( );
           switch(BACKUP_STATUS)
           {
               case Constants.BROADCASTER_UPTODATE_STATUS:
                   setUpToDate_State();
                   break;
               case Constants.BROADCASTER_INPROGRESS_STATUS:
                   setInProgress_State();
                   isBackupNowClicked=true;
                   break;
               case Constants.BROADCASTER_INCOMPLETE_STATUS:
                  setInComplete_State();
                   break;
               case Constants.BROADCASTER_YETTOBACKUP_STATUS:
                   setYetToBackup_State();
                   break;
           }
       } catch (JSONException e) {
            e.printStackTrace();
        }
    }


    private void setInProgress_State() {

        progressBarLayout.setVisibility(View.VISIBLE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.VISIBLE);
        backup_btn.setText("Cancel");
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText(getResources().getString(R.string.backup_note_inProgess));
        backupStatus.setTextColor(Color.parseColor("#228B22"));
    }

    void startBackup() {

        try {
           Broadcaster_JSON.updateBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID,Constants.BROADCASTER_INPROGRESS_STATUS);
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void cancelBackup() {

        try {
            Broadcaster_JSON.updateBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID,Constants.BROADCASTER_INCOMPLETE_STATUS);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    void setUpToDate_State(){

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.VISIBLE);
        backup_btn.setVisibility(View.GONE);
        status_logo.setBackgroundResource(R.drawable.uptodate_drive);
        backupStatus.setText(getResources().getString(R.string.backup_note_positive));
        backupStatus.setTextColor(Color.parseColor("#228B22"));

    }




    void setInComplete_State(){

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.VISIBLE);
        backup_btn.setText("Resume backup");
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText(getResources().getString(R.string.backup_note_negative));
        backupStatus.setTextColor(Color.parseColor("#FF0000"));

    }


    void setYetToBackup_State(){

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.VISIBLE);
        backup_btn.setText("Back up now");
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText(getResources().getString(R.string.backup_note_negative));
        backupStatus.setTextColor(Color.parseColor("#FF0000"));
    }


}
