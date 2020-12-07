package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid.ExampleDataProvider;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.api.services.drive.DriveScopes;
import com.cradoapps.whatsapp_toolkit.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

import static android.app.Activity.RESULT_OK;

public class Broadcaster_Backup_BTM_FRGMNT extends BottomSheetDialogFragment {

    static TextView head, upToDate_TV, backupStatus, status_logo;
    Typeface customFont_B, customFont_L, customFont_R;
    static Button backup_btn;
    static RelativeLayout upToDate_Layout;
    String BACKUP_STATUS;
    static ProgressBar progressBarLayout;
    static SignInButton sign_in_button;

    boolean isBackupNowClicked = false;

    TextView headEmail, openAccount, desc, accountName, accountEmail, welcome_greet;
    Button signOut_btn;
    ImageView profileImageView;

    RelativeLayout backupControl;
    RelativeLayout accountInfo;

    CardView signInCard;

    boolean isAccountDetailsOpened = false;

    GoogleSignInClient googleSignInClient;

    String AccountName, AccountEmail;
    Uri AccountProfileURI;

    static TextView drivePath;

    static RelativeLayout drivePathLayot;


    public Broadcaster_Backup_BTM_FRGMNT() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_broadcaster_backup, container, false);
        View layoutOutView = v;

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(getContext()));

        initViews(v);


        if (isAuthenticated()) {

            populateAccountDeatils();

            signInCard.setVisibility(View.VISIBLE);

            accountInfo.setVisibility(View.GONE);
            backupControl.setVisibility(View.VISIBLE);
            updateStatus();

        } else {

            accountInfo.setVisibility(View.GONE);
            setSigninRequired_State();
        }


        signInCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (isAccountDetailsOpened) {
                    isAccountDetailsOpened = false;
                    openAccount.setBackgroundResource(R.drawable.down_arrow);
                    backupControl.setVisibility(View.VISIBLE);
                    accountInfo.setVisibility(View.GONE);

                    TranslateAnimation headAnim = new TranslateAnimation(0, 0, 50, 0);
                    headAnim.setDuration(100);
                    head.setAnimation(headAnim);
                    drivePathLayot.setVisibility(View.VISIBLE);
                } else {
                    openAccount.setBackgroundResource(R.drawable.up_arrow);
                    isAccountDetailsOpened = true;
                    backupControl.setVisibility(View.GONE);
                    accountInfo.setVisibility(View.VISIBLE);

                    TranslateAnimation nameAnim = new TranslateAnimation(0, 0, -100, 0);
                    nameAnim.setDuration(200);
                    accountName.setAnimation(nameAnim);

                    TranslateAnimation emailAnim = new TranslateAnimation(0, 0, -50, 0);
                    emailAnim.setDuration(200);
                    accountEmail.setAnimation(emailAnim);

                    drivePathLayot.setVisibility(View.GONE);
                }
            }
        });

        sign_in_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isConnected()) {
                    requestSignIn();
                } else {
                    Toast.makeText(getContext(), "No Internet Connectivity", Toast.LENGTH_SHORT).show();
                    dismiss();
                }
            }
        });

        signOut_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                logout();

                accountInfo.setVisibility(View.GONE);
                backupControl.setVisibility(View.VISIBLE);
                setSigninRequired_State();
                drivePathLayot.setVisibility(View.VISIBLE);

            }
        });

        backup_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (isAuthenticated()) {

                    if (isBackupNowClicked) {
                        isBackupNowClicked = false;
                        cancelBackup();
                        setInComplete_State();

                    } else {

                        if (isConnected()) {

                            //isBackupNowClicked update done inside below method

                            startBackup();

                        } else {

                            Toast.makeText(getContext(), "No Internet Connectivity", Toast.LENGTH_SHORT).show();
                            dismiss();
                        }

                    }


                } else {

                    if (isConnected()) {
                        requestSignIn();
                    } else {
                        Toast.makeText(getContext(), "No Internet Connectivity", Toast.LENGTH_SHORT).show();
                        dismiss();
                    }

                }


                //setInProgress_State();
            }
        });

        return v;
    }

    private void initViews(View v) {

        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_L = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_regular.ttf");

        head = v.findViewById(R.id.head);
        head.setTypeface(customFont_R);
        backup_btn = v.findViewById(R.id.backup_btn);
        backup_btn.setTypeface(customFont_L);
        upToDate_Layout = v.findViewById(R.id.upToDate_Layout);
        upToDate_TV = v.findViewById(R.id.upToDate_TV);
        upToDate_TV.setTypeface(customFont_R);
        backupStatus = v.findViewById(R.id.backupStatus);
        status_logo = v.findViewById(R.id.status_logo);
        progressBarLayout = v.findViewById(R.id.progressBarLayout);
        headEmail = v.findViewById(R.id.headEmail);
        headEmail.setTypeface(customFont_R);
        openAccount = v.findViewById(R.id.openAccount);
        desc = v.findViewById(R.id.desc);
        desc.setTypeface(customFont_R);
        accountName = v.findViewById(R.id.accountName);
        accountName.setTypeface(customFont_L);
        accountEmail = v.findViewById(R.id.accountEmail);
        accountEmail.setTypeface(customFont_R);
        signOut_btn = v.findViewById(R.id.signOut_btn);
        signOut_btn.setTypeface(customFont_L);
        profileImageView = v.findViewById(R.id.profileImageView);

        backupControl = v.findViewById(R.id.backupControl);
        accountInfo = v.findViewById(R.id.accountInfo);

        signInCard = v.findViewById(R.id.signInCard);

        welcome_greet = v.findViewById(R.id.welcome_greet);
        welcome_greet.setTypeface(customFont_R);
        welcome_greet.setVisibility(View.GONE);


        progressBarLayout.setVisibility(View.GONE);

        drivePath = v.findViewById(R.id.drivePath);
        drivePath.setVisibility(View.GONE);

        sign_in_button=v.findViewById(R.id.sign_in_button);
        sign_in_button.setSize(SignInButton.SIZE_WIDE);
        sign_in_button.setColorScheme(SignInButton.COLOR_DARK);
        drivePathLayot=v.findViewById(R.id.drivePathLayot);

        setDrivePath();
    }

    private void setDrivePath() {
        JSONObject WholeObject = ExampleDataProvider.wholeBroadcasterData;
        String broadcasterName = "";

        try {
            broadcasterName = WholeObject.getString("name");
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
            drivePath.setVisibility(View.GONE);
        }

        drivePath.setText(Html.fromHtml("Drive path: " + "<font color='#7a72e8'><u>" +
                Constants.BROADCASTER_BACKUP_ROOT_FOLDER_IN_DRIVE
                + "/" + broadcasterName + "</u></font>"));

        drivePath.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse
                            (Broadcaster_JSON.getDriveLink(Broadcaster_ViewFiles.BROADCASTER_ID)));
                    startActivity(browserIntent);
                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }
            }
        });
    }

    private void updateStatus() {
        try {
            BACKUP_STATUS = Broadcaster_JSON.getBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID);
            System.out.println();
            switch (BACKUP_STATUS) {
                case Constants.BROADCASTER_UPTODATE_STATUS:
                    setUpToDate_State();
                    break;
                case Constants.BROADCASTER_INPROGRESS_STATUS:
                    setInProgress_State();
                    isBackupNowClicked = true;
                    break;
                case Constants.BROADCASTER_INCOMPLETE_STATUS:
                    setInComplete_State();
                    break;
                case Constants.BROADCASTER_YETTOBACKUP_STATUS:
                    setYetToBackup_State();
                    break;
            }
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }
    }


    private void setInProgress_State() {

        progressBarLayout.setVisibility(View.VISIBLE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.VISIBLE);
        backup_btn.setText("Cancel");
        sign_in_button.setVisibility(View.GONE);
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText(getResources().getString(R.string.backup_note_inProgess));
        backupStatus.setTextColor(Color.parseColor("#228B22"));
    }

    void startBackup() {

        try {

            if (Constants.isCurrentlyUploading) {
                Toast.makeText(getContext(), "Wait for existing backup to be completed", Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                isBackupNowClicked = true;
                setInProgress_State();
                ((Broadcaster_ViewFiles) Objects.requireNonNull(getContext())).startUpload();
                Broadcaster_JSON.updateBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID, Constants.BROADCASTER_INPROGRESS_STATUS);

            }


        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
            Toast.makeText(getContext(), "Try again after sometime!", Toast.LENGTH_SHORT).show();
            dismiss();
        }

    }

    private void cancelBackup() {

        try {
            Constants.isCurrentlyUploading = false;

            ((Broadcaster_ViewFiles) getContext()).stopService();
            Broadcaster_JSON.updateBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID, Constants.BROADCASTER_INCOMPLETE_STATUS);
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }
    }

    public static void setUpToDate_State() {

        drivePath.setVisibility(View.VISIBLE);

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.VISIBLE);
        backup_btn.setVisibility(View.GONE);
        sign_in_button.setVisibility(View.GONE);
        status_logo.setBackgroundResource(R.drawable.uptodate_drive);
        backupStatus.setText("Files are safe");
        backupStatus.setTextColor(Color.parseColor("#228B22"));

    }


    public static void setInComplete_State() {

        drivePath.setVisibility(View.VISIBLE);

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.VISIBLE);
        backup_btn.setText("Resume backup");
        sign_in_button.setVisibility(View.GONE);
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText("Action required!");
        backupStatus.setTextColor(Color.parseColor("#FF0000"));

    }


    void setYetToBackup_State() {

        drivePath.setVisibility(View.GONE);

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.VISIBLE);
        backup_btn.setText("Back up now");
        sign_in_button.setVisibility(View.GONE);
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText(getResources().getString(R.string.backup_note_negative));
        backupStatus.setTextColor(Color.parseColor("#FF0000"));
    }

    void setSigninRequired_State() {

        drivePath.setVisibility(View.GONE);

        signInCard.setVisibility(View.GONE);

        progressBarLayout.setVisibility(View.GONE);

        upToDate_Layout.setVisibility(View.GONE);
        backup_btn.setVisibility(View.GONE);
        backup_btn.setText("Sign in");
        sign_in_button.setVisibility(View.VISIBLE);
        status_logo.setBackgroundResource(R.drawable.yettobackup_drive);
        backupStatus.setText(getResources().getString(R.string.signin_note_negative));
        backupStatus.setTextColor(Color.parseColor("#FF0000"));

    }


    public boolean isAuthenticated() {

        boolean auth = false;

        GoogleSignInAccount account = null;

        try {
            account = GoogleSignIn.getLastSignedInAccount(getContext());
            if (account != null) {
                auth = true;

                if (account.getEmail() != null) {
                    System.out.println("Already Authtenticated!\nSigned in as " + account.getEmail().toString());
                }

            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }

        return auth;

    }

    public void requestSignIn() {

        System.out.println("Signin Requested");

        GoogleSignInOptions signInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .requestScopes(new Scope(DriveScopes.DRIVE_FILE))
                .build();

        googleSignInClient = GoogleSignIn.getClient(getContext(), signInOptions);
        startActivityForResult(googleSignInClient.getSignInIntent(), 400);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        System.out.println("requestCode: " + requestCode);
        System.out.println("resultCode: " + resultCode);

        if (requestCode == 400) {

            if (resultCode == RESULT_OK) {
                handleSignInIntent(data);
                System.out.println("Inside activityResult");
            } else {
                Toast.makeText(getContext(), "Try again after sometime!", Toast.LENGTH_SHORT).show();
                dismiss();
            }
        } else {
            Toast.makeText(getContext(), "Try again after sometime!", Toast.LENGTH_SHORT).show();
            dismiss();
        }


    }

    private void handleSignInIntent(Intent data) {
        GoogleSignIn.getSignedInAccountFromIntent(data)
                .addOnSuccessListener(new OnSuccessListener<GoogleSignInAccount>() {
                    @Override
                    public void onSuccess(GoogleSignInAccount googleSignInAccount) {

                        System.out.println("Authentication successful!");

                        backupControl.setVisibility(View.VISIBLE);
                        accountInfo.setVisibility(View.GONE);
                        signInCard.setVisibility(View.VISIBLE);
                        openAccount.setBackgroundResource(R.drawable.down_arrow);
                        isAccountDetailsOpened = false;

                        try {
                            if (Broadcaster_JSON.getBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID).equals(Constants.BROADCASTER_UPTODATE_STATUS)) {
                                setUpToDate_State();
                            } else {
                                setYetToBackup_State();
                            }
                        } catch (JSONException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                            e.printStackTrace();
                        }


                        populateAccountDeatils();

                        welcome_greet.setVisibility(View.VISIBLE);
                        welcome_greet.setText("Welcome " + AccountName);

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                        System.out.println("Authentication un-Successful!");
                    }
                });
    }

    private void populateAccountDeatils() {

        GoogleSignInAccount account = null;

        try {
            account = GoogleSignIn.getLastSignedInAccount(getContext());
            if (account != null) {
                if (account.getEmail() != null) {
                    AccountEmail = account.getEmail();
                } else {
                    AccountEmail = "Unknown email";
                }

                if (account.getDisplayName() != null) {
                    AccountName = account.getDisplayName();
                } else {
                    AccountName = "Google user";
                }

                if (account.getPhotoUrl() != null) {
                    AccountProfileURI = account.getPhotoUrl();
                } else {
                    AccountProfileURI = null;
                }

                accountName.setText(AccountName);
                accountEmail.setText(AccountEmail);


                if (AccountProfileURI == null) {
                    Glide.with(getContext())
                            .load(R.drawable.user_logo)
                            .circleCrop()
                            .into(profileImageView);
                } else {

                    Glide.with(getContext())
                            .load(AccountProfileURI)
                            .circleCrop()
                            .into(profileImageView);
                }

                headEmail.setText(AccountEmail);

            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }

    }

    public void logout() {
        try {
            welcome_greet.setVisibility(View.GONE);

            GoogleSignInOptions signInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .requestProfile()
                    .requestScopes(new Scope(DriveScopes.DRIVE_FILE))
                    .build();
            googleSignInClient = GoogleSignIn.getClient(getContext(), signInOptions);
            googleSignInClient.signOut();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }
    }

    public static void updateState() {

        setUpToDate_State();

    }

    public static void incompleteState() {

        setInComplete_State();

    }

    public boolean isConnected() {
        boolean status = true;
        ConnectivityManager mgr = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = mgr.getActiveNetworkInfo();

        if (netInfo != null) {
            if (!netInfo.isConnected()) {
                status = false;
            }
        } else {
            status = false;
        }

        return status;
    }


}
