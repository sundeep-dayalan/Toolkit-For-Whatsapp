package com.sundeep.Rado_Whatsapp_Toolkit.Utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.dummy;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.SettingsActivity;

import org.w3c.dom.Text;

public class AppNotice {

    Typeface customFont,customFont_B,customFont_M,customFont_R;
    TextView image_card,head,message,ok_btn;
    RelativeLayout rootLayout;
    Dialog dialog;
    boolean isCancelable=true;
    Context context;



    public  AppNotice(Context context){

        this.context=context;

        dialog= new Dialog(context);
        dialog.setContentView(R.layout.app_notice);

        rootLayout=dialog.findViewById(R.id.rootLayout);
        image_card=dialog.findViewById(R.id.image_card);
        head=dialog.findViewById(R.id.head);
        message=dialog.findViewById(R.id.message);
        ok_btn=dialog.findViewById(R.id.ok_btn);

        customFont = Typeface.createFromAsset(context.getAssets(),  "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_bold.ttf");
        customFont_M= Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R= Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_regular.ttf");


        head.setTypeface(customFont_M);
        message.setTypeface(customFont_R);
        ok_btn.setTypeface(customFont_B);
    }

    public void showAutoLogoutPopup() {

        setGravityCenter();
        setCancelable(false);

        image_card.setBackgroundResource(R.drawable.login_expired);
        head.setText("Login Expired");
        message.setText(context.getString(R.string.insta_auto_logout_message));

        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        try {
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setGravityBottomHorizontal(){
        Window window = dialog.getWindow();
        WindowManager.LayoutParams param = window.getAttributes();
        param.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        window.setAttributes(param);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    }

    public void setGravityCenter(){
        Window window = dialog.getWindow();
        WindowManager.LayoutParams param = window.getAttributes();
        param.gravity = Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL;
        window.setAttributes(param);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    }

    public void showSuccessPopup(String title,String message){

        image_card.setBackgroundResource(R.drawable.app_notice_success);
        head.setText(title);
        this.message.setText(message);
        dialog.show();

        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

    }

    public void setCancelable(boolean isCancelable){
        this.isCancelable=isCancelable;

            dialog.setCancelable(isCancelable);

    }

    /*public void openPopup(Context context){

        dialog.show();
    }*/
}
