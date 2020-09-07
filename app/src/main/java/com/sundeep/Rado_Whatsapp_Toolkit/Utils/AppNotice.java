package com.sundeep.Rado_Whatsapp_Toolkit.Utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class AppNotice {

    Typeface customFont,customFont_B,customFont_M,customFont_R;
    TextView image_card,head,message,ok_btn,cancel_btn;
    RelativeLayout rootLayout;
    Dialog dialog;
    boolean isCancelable=true;
    SwipeButton swipe_to_delete;
    Context context;

     boolean result=false;



    public  AppNotice(Context context){

        this.context=context;

        dialog= new Dialog(context);
        dialog.setContentView(R.layout.app_notice);

        rootLayout=dialog.findViewById(R.id.rootLayout);
        image_card=dialog.findViewById(R.id.image_card);
        image_card.setVisibility(View.GONE);
        head=dialog.findViewById(R.id.head);
        head.setVisibility(View.GONE);
        message=dialog.findViewById(R.id.message);
        message.setVisibility(View.GONE);
        ok_btn=dialog.findViewById(R.id.ok_btn);
        ok_btn.setVisibility(View.GONE);
        swipe_to_delete=dialog.findViewById(R.id.swipe_to_delete);
        swipe_to_delete.setVisibility(View.GONE);
        cancel_btn=dialog.findViewById(R.id.cancel_btn);

        customFont = Typeface.createFromAsset(context.getAssets(),  "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_bold.ttf");
        customFont_M= Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R= Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_regular.ttf");


        head.setTypeface(customFont_M);
        message.setTypeface(customFont_R);
        ok_btn.setTypeface(customFont_B);
        cancel_btn.setTypeface(customFont_R);

        cancel_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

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

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.app_notice_success);
        head.setVisibility(View.VISIBLE);
        head.setText(title);
        this.message.setVisibility(View.VISIBLE);
        this.message.setText(message);
        dialog.show();

        cancel_btn.setVisibility(View.GONE);

        ok_btn.setVisibility(View.VISIBLE);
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

    public boolean showToast(){


         result=false;

        image_card.setVisibility(View.GONE);
        head.setText("Alert");
        this.message.setText("No internet connection");
        ok_btn.setVisibility(View.VISIBLE);

        //setMargins(rootLayout,0,0,0,0);



       ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

                result=true;
            }
        });

        dialog.show();

        return result;
    }


    public void askForConfirmationToDelete()
    {

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.swipte_to_delete_warning_icon);
        head.setVisibility(View.VISIBLE);
        head.setText("Confirm Deletion");
        this.message.setVisibility(View.VISIBLE);
        this.message.setText(context.getString(R.string.confirm_to_delete_desc));
        swipe_to_delete.setVisibility(View.VISIBLE);

        swipe_to_delete.setOnStateChangeListener(new OnStateChangeListener() {
            @Override
            public void onStateChange(boolean active) {
                if(active){
                    System.out.println("DLETE");
                }
                else {
                    System.out.println("NO DLETE");
                }
            }
        });

        dialog.show();
    }

    private void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }
}
