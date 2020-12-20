package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Html;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcast_Viewer;
import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.cradoapps.toolkit_for_whatsapp.activity.ViewFiles_GridView;
import com.cradoapps.toolkit_for_whatsapp.adapters.GridView_Adapter_for_View_files;
import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.MemoryManager.Memory_Manager;

import org.json.JSONException;

import java.util.List;

import me.grantland.widget.AutofitTextView;

public class AppNotice {

    Typeface customFont, customFont_B, customFont_M, customFont_R;
    TextView image_card,  message, ok_btn, cancel_btn;
    AutofitTextView head;
    RelativeLayout rootLayout;
    Dialog dialog;
    boolean isCancelable = true;
    SwipeButton swipe_to_delete;
    Context context;

    String approachingClass;
    Activity approachingActivity;

    boolean result = false;


    public AppNotice(Context context) {

        this.context = context;

        dialog = new Dialog(context);
        dialog.setContentView(R.layout.app_notice);
        //dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        //dialog.getWindow().getDecorView().setBackgroundResource(android.R.color.transparent);
//        WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
//        lp.dimAmount = 7f;

        // dialog.getWindow().setDimAmount(52345452);


        rootLayout = dialog.findViewById(R.id.rootLayout);
        image_card = dialog.findViewById(R.id.image_card);
        image_card.setVisibility(View.GONE);
        head = dialog.findViewById(R.id.head);
        head.setVisibility(View.GONE);
        message = dialog.findViewById(R.id.message);
        message.setVisibility(View.GONE);
        ok_btn = dialog.findViewById(R.id.ok_btn);
        ok_btn.setVisibility(View.GONE);
        swipe_to_delete = dialog.findViewById(R.id.swipe_to_delete);
        swipe_to_delete.setVisibility(View.GONE);
        cancel_btn = dialog.findViewById(R.id.cancel_btn);

        customFont = Typeface.createFromAsset(context.getAssets(), "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_bold.ttf");
        customFont_M = Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(context.getAssets(), "fonts/googlesans_regular.ttf");


        head.setTypeface(customFont_M);
        message.setTypeface(customFont_R);
        ok_btn.setTypeface(customFont_B);
        cancel_btn.setTypeface(customFont_R);

        cancel_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

               /* if(approachingClass!=null){
                    if (approachingClass.equalsIgnoreCase("memory_manager")){
                        ((Memory_Manager)approachingActivity).notAgreed_AuthenticationFailed();
                    }
                }*/
            }
        });

    }

    public void showAutoLogoutPopup() {

        setGravityCenter();
        setCancelable(false);

        cancel_btn.setVisibility(View.GONE);

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.login_expired);
        head.setVisibility(View.VISIBLE);
        head.setText("Login Expired");
        message.setVisibility(View.VISIBLE);
        message.setText(context.getString(R.string.insta_auto_logout_message));

        ok_btn.setVisibility(View.VISIBLE);
        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        try {
            dialog.show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
    }

    public void askRating() {

        setGravityCenter();
        setCancelable(true);

        cancel_btn.setVisibility(View.VISIBLE);

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.rating_logo);
        head.setVisibility(View.VISIBLE);
        head.setText("Rate WhatsApp Toolkit");
        message.setVisibility(View.VISIBLE);
        message.setText(context.getString(R.string.rate_us_desc));

        ok_btn.setVisibility(View.VISIBLE);
        ok_btn.setText("RATE");
        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                //openAppRating(context);
                try {
                    InAppReviewManager inAppReviewManager = new InAppReviewManager(context,(Activity)context);
                    inAppReviewManager.openInAppReviewScreen();
                } catch (Exception exception) {
                    CrashReport.convertAndWriteExceptionToCrashReport(exception,context);
                    exception.printStackTrace();
                }
            }
        });

        cancel_btn.setText(Html.fromHtml("<u>"+context.getResources().getString(R.string.cancelForRating)+"</u>"));
        cancel_btn.setTextSize(14);
        setMargins(cancel_btn,0,50,0,0);
        cancel_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPrefs.neverAskForRatingAgain(context);
                dialog.dismiss();
            }
        });

        try {
            dialog.show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
    }

    public void setGravityBottomHorizontal() {
        Window window = dialog.getWindow();
        WindowManager.LayoutParams param = window.getAttributes();
        param.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        window.setAttributes(param);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    }

    public void setGravityCenter() {
        Window window = dialog.getWindow();
        WindowManager.LayoutParams param = window.getAttributes();
        param.gravity = Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL;
        window.setAttributes(param);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    }

    public void showSuccessPopup(String title, String message) {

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

    public void setCancelable(boolean isCancelable) {
        this.isCancelable = isCancelable;

        dialog.setCancelable(isCancelable);

    }

    public boolean showToast() {


        result = false;

        image_card.setVisibility(View.GONE);
        head.setText("Alert");
        this.message.setText("No internet connection");
        ok_btn.setVisibility(View.VISIBLE);

        //setMargins(rootLayout,0,0,0,0);


        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

                result = true;
            }
        });

        dialog.show();

        return result;
    }


    public void askForConfirmationToDelete(Activity activity, String approachingClass) {

        this.approachingClass = approachingClass;
        this.approachingActivity = activity;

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
                if (active) {
                    System.out.println("DLETE");

//                    if (Constants.isAuthenticationRequiredToDeleteFiles) {
//                        PhoneAuthenticationHelper phoneAuthenticationHelper = new PhoneAuthenticationHelper(activity, approachingClass);
//                        phoneAuthenticationHelper.authenticate();
//                    } else {
//                        ((Memory_Manager) activity).deleteRequestedFiles();
//                    }

                    try {
                        if(AppSettingsDatabase.getJsonFile_Availability()){
                            if(AppSettingsDatabase.getIsAuthRequiredToDeleteFilesInMemoryManager()){

                                PhoneAuthenticationHelper phoneAuthenticationHelper = new PhoneAuthenticationHelper(activity, approachingClass);
                                phoneAuthenticationHelper.authenticate();
                            }
                            else{

                                ((Memory_Manager) activity).deleteRequestedFiles();

                            }
                        }
                        else
                        {
                            ((Memory_Manager) activity).deleteRequestedFiles();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    dialog.dismiss();
                } else {
                    System.out.println("NO DLETE");
                    dialog.dismiss();
                }
            }
        });

        dialog.show();
    }

    public void askForConfirmationToChangeSettings(Activity activity, String approachingClass) {

        this.approachingClass = approachingClass;
        this.approachingActivity = activity;

        cancel_btn.setVisibility(View.GONE);

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.swipte_to_delete_warning_icon);
        head.setVisibility(View.VISIBLE);
        head.setText("Authentication required");
        this.message.setVisibility(View.VISIBLE);
        this.message.setText(context.getString(R.string.confirm_to_change_auth_settings_desc));
        swipe_to_delete.setVisibility(View.VISIBLE);

        swipe_to_delete.setText("Swipe to allow");
        swipe_to_delete.setOnStateChangeListener(new OnStateChangeListener() {
            @Override
            public void onStateChange(boolean active) {
                if (active) {
                    System.out.println("DLETE");

                        PhoneAuthenticationHelper phoneAuthenticationHelper = new PhoneAuthenticationHelper(activity, approachingClass);
                        phoneAuthenticationHelper.authenticate();


                    dialog.dismiss();
                } else {
                    System.out.println("NO DLETE");
                    dialog.dismiss();
                }
            }
        });

        dialog.show();
    }

    public void askForConfirmationToMyFiles(Activity activity, String approachingClass) {
        this.approachingClass = approachingClass;
        this.approachingActivity = activity;

        ok_btn.setVisibility(View.GONE);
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
                if (active) {
                    System.out.println("DLETE");

                    try {
                        if(AppSettingsDatabase.getJsonFile_Availability()){
                            if(AppSettingsDatabase.getIsAuthRequiredToDeleteMyFiles()){

                                PhoneAuthenticationHelper phoneAuthenticationHelper = new PhoneAuthenticationHelper(activity, approachingClass);
                                phoneAuthenticationHelper.authenticate();
                            }
                            else{

                                ((ViewFiles_GridView) activity).deleteFiles(GridView_Adapter_for_View_files.selectedItems);

                            }
                        }
                        else
                        {
                            ((ViewFiles_GridView) activity).deleteFiles(GridView_Adapter_for_View_files.selectedItems);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }


                    dialog.dismiss();
                } else {
                    System.out.println("NO DLETE");
                    ((ViewFiles_GridView) activity).cancel();
                    dialog.dismiss();
                }
            }
        });


        cancel_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                ((ViewFiles_GridView) activity).cancel();
            }
        });

        dialog.show();
    }

    public void showUnfollowedNotice(Activity activity, String username, String realName) {


        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.not_following_logo_instagram);
        head.setVisibility(View.VISIBLE);
        head.setText("This Account is Private");
        message.setVisibility(View.VISIBLE);
        message.setText("Follow " + realName + " (" + username + ") " + "account to see their photos and videos.");
        ok_btn.setVisibility(View.VISIBLE);
        ok_btn.setText("Follow");
        cancel_btn.setVisibility(View.GONE);

        //setMargins(rootLayout,0,0,0,0);


        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final String appLink = "http://instagram.com/_u/" + username;
                final String webLink = "http://instagram.com/" + username;

                Uri uri = Uri.parse(appLink);
                Intent insta = new Intent(Intent.ACTION_VIEW, uri);
                insta.setPackage("com.instagram.android");

                if (isIntentAvailable(activity, insta)) {
                    activity.startActivity(insta);
                } else {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(webLink)));
                }

            }
        });

        dialog.show();

    }

    private boolean isIntentAvailable(Context ctx, Intent intent) {
        final PackageManager packageManager = ctx.getPackageManager();
        List<ResolveInfo> list = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return list.size() > 0;
    }


    private void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }

    private static void openAppRating(Context context) {
        // you can also use BuildConfig.APPLICATION_ID
        String appId = context.getPackageName();
        //String appId = "com.whatsapp";
        Intent rateIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + appId));
        boolean marketFound = false;

        // find all applications able to handle our rateIntent
        final List<ResolveInfo> otherApps = context.getPackageManager()
                .queryIntentActivities(rateIntent, 0);
        for (ResolveInfo otherApp: otherApps) {
            // look for Google Play application
            if (otherApp.activityInfo.applicationInfo.packageName
                    .equals("com.android.vending")) {

                ActivityInfo otherAppActivity = otherApp.activityInfo;
                ComponentName componentName = new ComponentName(
                        otherAppActivity.applicationInfo.packageName,
                        otherAppActivity.name
                );
                // make sure it does NOT open in the stack of your activity
                rateIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                // task reparenting if needed
                rateIntent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                // if the Google Play was already open in a search result
                //  this make sure it still go to the app page you requested
                rateIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                // this make sure only the Google Play app is allowed to
                // intercept the intent
                rateIntent.setComponent(componentName);
                context.startActivity(rateIntent);
                marketFound = true;
                break;

            }
        }

        // if GP not present on device, open web browser
        if (!marketFound) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id="+appId));
            context.startActivity(webIntent);
        }
    }

    public void showBroadcasterAddFilesLimitReached(String title, String message) {

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.swipte_to_delete_warning_icon);
        head.setVisibility(View.VISIBLE);
        head.setText(title);
        this.message.setVisibility(View.VISIBLE);
        this.message.setText(Html.fromHtml(message));
        dialog.show();

        cancel_btn.setVisibility(View.GONE);

        ok_btn.setVisibility(View.GONE);
        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();


            }
        });

    }

    public void noWhatsAppRelatedFiles(String title, String folderName) {

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.swipte_to_delete_warning_icon);
        head.setVisibility(View.VISIBLE);
        head.setText(title);
        this.message.setVisibility(View.VISIBLE);
        String info= context.getString(R.string.noWhatsAppFiles, folderName);
        this.message.setText(Html.fromHtml(info));
        dialog.show();

        cancel_btn.setVisibility(View.GONE);


        ok_btn.setVisibility(View.GONE);
        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();


            }
        });

    }

    public void showErrorMessage(String title, String info) {

        image_card.setVisibility(View.VISIBLE);
        image_card.setBackgroundResource(R.drawable.swipte_to_delete_warning_icon);
        head.setVisibility(View.VISIBLE);
        head.setText(title);
        this.message.setVisibility(View.VISIBLE);
        this.message.setText(info);
        dialog.show();

        cancel_btn.setVisibility(View.GONE);


        ok_btn.setVisibility(View.GONE);
        ok_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();


            }
        });

    }


}
