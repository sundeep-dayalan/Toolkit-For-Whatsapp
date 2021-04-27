package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.MemoryManager.Memory_Manager;
import com.cradoapps.toolkit_for_whatsapp.activity.Settings_Toolkit;
import com.cradoapps.toolkit_for_whatsapp.activity.ViewFiles_GridView;
import com.cradoapps.toolkit_for_whatsapp.adapters.GridView_Adapter_for_View_files;

import org.json.JSONException;

import java.io.IOException;
import java.util.concurrent.Executor;

public class PhoneAuthenticationHelper {

    String negativeButtonText = "Use passcode/pattern instead";
    private Executor executor;
    private androidx.biometric.BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;
    Activity activity;
    private static final int REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS = 1;
    String approachingClass;

    int attempt_count = 0;

    public PhoneAuthenticationHelper(Activity activity, String approachingClass) {

        this.activity = activity;
        this.approachingClass = approachingClass;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(activity.getApplicationContext()));

        executor = ContextCompat.getMainExecutor(activity);
        biometricPrompt = new BiometricPrompt((FragmentActivity) activity,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode,
                                              @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
//                System.out.println(
//                        "Authentication error: " + errString, Toast.LENGTH_SHORT)
//                        .show();


                if (errString.equals(negativeButtonText)) {
                    authenticateUsingPassword();
                }


            }

            @Override
            public void onAuthenticationSucceeded(
                    @NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);

                if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmToDelete_MEMORY_MANAGER)) {

                    try {
                        ((Memory_Manager) activity).deleteRequestedFiles();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity)) {
                    try {
                        ((Settings_Toolkit) activity).updateMyFilesAuthSettings();
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, activity);
                        e.printStackTrace();
                    }
                } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity)) {
                    try {
                        ((Settings_Toolkit) activity).updateMemoryManagerAuthSettings();
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, activity);
                        e.printStackTrace();
                    }
                } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmToDelete_MY_FILES)) {
                    try {
                        ((ViewFiles_GridView) activity).deleteFiles(GridView_Adapter_for_View_files.selectedItems);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, activity);
                        e.printStackTrace();
                    }
                }


            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();


//                Memory_Manager memory_manager=new Memory_Manager();
//                memory_manager.notAgreed_AuthenticationFailed();

                attempt_count++;

                if (attempt_count >= 3) {
                    System.out.println("Authentication failed");

                    if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmToDelete_MEMORY_MANAGER)) {
                        ((Memory_Manager) activity).notAgreed_AuthenticationFailed();
                        biometricPrompt.cancelAuthentication();
                    } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity)) {

                    } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity)) {

                    }


                }


            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Authentication required!")
                .setSubtitle("Kindly verify to complete pending action item")
                .setNegativeButtonText(negativeButtonText)
                .build();


    }

    public void authenticateUsingPassword() {
        KeyguardManager mKeyguardManager = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (!mKeyguardManager.isKeyguardSecure()) {
            // Show a message that the user hasn't set up a lock screen.

            if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmToDelete_MEMORY_MANAGER)) {

                ((Memory_Manager) activity).deleteRequestedFiles();
            } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMyFilesInSettingsActivity)) {
                try {
                    ((Settings_Toolkit) activity).updateMyFilesAuthSettings();
                } catch (IOException | JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, activity);
                    e.printStackTrace();
                }
            } else if (approachingClass.equalsIgnoreCase(Constants.approachingClassForConfirmTo_AuthSettingsForMemoryManagerInSettingsActivity)) {
                try {
                    ((Settings_Toolkit) activity).updateMemoryManagerAuthSettings();
                } catch (IOException | JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, activity);
                    e.printStackTrace();
                }
            }
            //add text
            // System.out.println("No lock screen");
        } else {
            Intent intent = mKeyguardManager.createConfirmDeviceCredentialIntent(null, null);
            if (intent != null) {
                activity.startActivityForResult(intent, REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS);
            }
        }

    }


    public void authenticate() {
        BiometricManager biometricManager = BiometricManager.from(activity);

        switch (biometricManager.canAuthenticate()) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                System.out.println("App can authenticate using biometrics.");
                biometricPrompt.authenticate(promptInfo);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                System.out.println("No biometric features available on this device.");
                authenticateUsingPassword();
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                System.out.println("MY_APP_TAG " + " Biometric features are currently unavailable.");
                System.out.println("Biometric features are currently unavailable.");
                authenticateUsingPassword();
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                System.out.println("The user hasn't associated with any biometric credentials with their account.");
                authenticateUsingPassword();
                break;
        }
    }

}
