package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.cooltechworks.views.WhatsAppEditText;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.whatsapp_toolkit.R;

import org.apache.commons.lang.StringUtils;
import org.json.JSONException;

import java.util.ArrayList;

public class Bottom_Fragment_Caption extends BottomSheetDialogFragment {


    //public static WhatsAppEditText caption;
    public static EditText caption;
    TextView boldFormat, strikeFormat, italicFormat, monospaceFormat, uppercase_font_style, lowercase_font_style, captionHead, formatHead, copyCaption, done, redo, undo;
    Typeface customFont_B, customFont_L;
    RelativeLayout formater, captionArea;

    ArrayList<String> undo_redo_list = new ArrayList<>();
    int currentCursorPostion = 1;


    public Bottom_Fragment_Caption() {
        // Required empty public constructor
    }

    @Override
    public void onStart() {
        super.onStart();

        String captionStr = "";

        try {

            if (((Broadcast_Viewer) getContext()).isBroadcastViewerMode()) {
                captionStr = ((Broadcast_Viewer) getContext()).get_caption_in_Temp_localFilePaths_JsonArray(((Broadcast_Viewer) getContext()).broadcasterViewerDefaultPosition);
                System.out.println("CaptionStr: VIWEER MODE " + captionStr);

            } else {
                captionStr = ((Broadcast_Viewer) getContext()).get_caption_in_Temp_localFilePaths_JsonArray(((Broadcast_Viewer) getContext()).currentPage);
                System.out.println("CaptionStr: PICKER MODE " + captionStr);
            }


        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }

        //System.out.println("CaptionStr: "+captionStr);

        caption.setText(captionStr);

        undo.setVisibility(View.GONE);
    }



    @Override
    public void onPause() {
        try {
            InputMethodManager inputMethodManager = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);

            inputMethodManager.hideSoftInputFromWindow(caption.getWindowToken(), 0);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }

        super.onPause();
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
                    saveAllChanges();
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
        View v = inflater.inflate(R.layout.activity_bottom_fragment_caption, container, false);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(getContext()));

        String dummyText = v.getResources().getString(R.string.noteForNotification_general);
        // dummyText=dummyText;

        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_L = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        boldFormat = v.findViewById(R.id.bold_font_style);
        italicFormat = v.findViewById(R.id.italic_font_style);
        strikeFormat = v.findViewById(R.id.strike_font_style);
        monospaceFormat = v.findViewById(R.id.monospace_font_style);
        caption = v.findViewById(R.id.caption);
        uppercase_font_style = v.findViewById(R.id.uppercase_font_style);
        lowercase_font_style = v.findViewById(R.id.lowercase_font_style);
        captionHead = v.findViewById(R.id.captionHead);
        formatHead = v.findViewById(R.id.formatHead);
        captionHead.setTypeface(customFont_L);
        formatHead.setTypeface(customFont_L);
        copyCaption = v.findViewById(R.id.copyCaption);
        done = v.findViewById(R.id.done);
        done.setTypeface(customFont_L);

        formater = v.findViewById(R.id.formater);
        captionArea = v.findViewById(R.id.captionArea);
        redo = v.findViewById(R.id.redo);
        undo = v.findViewById(R.id.undo);


        System.out.println("BOTTOM INITIALISED: ");

        if (((Broadcast_Viewer) getContext()).isTextMessageAdderMode()) {
            captionHead.setText("Message");
        } else {
            captionHead.setText("Caption");
        }

        if (((Broadcast_Viewer) getContext()).isBroadcastViewerMode() &&
                ((Broadcast_Viewer) getContext()).textMessagePositions.contains(
                        ((Broadcast_Viewer) getContext()).currentPage)) {
            captionHead.setText("Message");
        }


        String captionStr = "";

        try {

            if (((Broadcast_Viewer) getContext()).isBroadcastViewerMode()) {
                captionStr = ((Broadcast_Viewer) getContext()).get_caption_in_Temp_localFilePaths_JsonArray(((Broadcast_Viewer) getContext()).broadcasterViewerDefaultPosition);
                System.out.println("CaptionStr: VIWEER MODE " + captionStr);

            } else {
                captionStr = ((Broadcast_Viewer) getContext()).get_caption_in_Temp_localFilePaths_JsonArray(((Broadcast_Viewer) getContext()).currentPage);
                System.out.println("CaptionStr: PICKER MODE " + captionStr);
            }


        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }

        //System.out.println("CaptionStr: "+captionStr);

        //caption.setText(captionStr);

        undo_redo_list.clear();

        undo_redo_list.add(captionStr);

        animateElements();


        boldFormat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);

                try {
                    int startSelection = caption.getSelectionStart();
                    int endSelection = caption.getSelectionEnd();

                    if (startSelection == endSelection) {
                        return;
                    }

                    if (startSelection != 0 && endSelection != 0) {

                        System.out.println("STEP1 ");
                        System.out.println("CHECKPOINT " + "1: " + caption.getText().toString().charAt(startSelection - 1) + "  " + "2: " + caption.getText().toString().charAt(endSelection));
                        if (caption.getText().toString().charAt(startSelection - 1) == '*' &&
                                caption.getText().toString().charAt(endSelection) == '*') {
                            System.out.println("STEP2 ");

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT 1 IF: " + fullCaption);
                            String updatedCaption;
                            char ch = '*';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection)
                                    + dummy_ch
                                    + fullCaption.substring(endSelection + 1);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection - 1)
                                    + dummy_ch
                                    + fullCaption.substring(startSelection);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);
                        } else {
                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT 1 ELSE: " + fullCaption);
                            String updatedCaption;
                            char ch = '*';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection)
                                    + ch + " "
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection - 1)
                                    + " " + ch
                                    + fullCaption.substring(startSelection);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);
                        }

                    } else {
                        String fullCaption = caption.getText().toString();
                        System.out.println("BEFORE TEXT 2: " + fullCaption);
                        String updatedCaption;
                        char ch = '*';
                        String dummy_ch = "";
                        fullCaption = fullCaption.substring(0, endSelection)
                                + ch + " "
                                + fullCaption.substring(endSelection);

                        System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                        fullCaption = fullCaption.substring(0, startSelection)
                                + " " + ch
                                + fullCaption.substring(startSelection);
                        updatedCaption = fullCaption;

                        System.out.println("AFTER TEXT: " + updatedCaption);

                        caption.setText(updatedCaption);
                        caption.setSelection(startSelection);
                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }


            }
        });

        italicFormat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);


                try {
                    int startSelection = caption.getSelectionStart();
                    int endSelection = caption.getSelectionEnd();

                    if (startSelection == endSelection) {
                        return;
                    }

                    if (startSelection != 0 && endSelection != 0) {

                        System.out.println("STEP1 ");
                        System.out.println("CHECKPOINT " + "1: " + caption.getText().toString().charAt(startSelection - 1) + "  " + "2: " + caption.getText().toString().charAt(endSelection));
                        if (caption.getText().toString().charAt(startSelection) == '_' &&
                                caption.getText().toString().charAt(endSelection - 1) == '_') {
                            System.out.println("STEP2 ");

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT: " + fullCaption);
                            String updatedCaption;
                            char ch = '_';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection - 1)
                                    + dummy_ch
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection)
                                    + dummy_ch
                                    + fullCaption.substring(startSelection + 1);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        } else {
                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT: " + fullCaption);
                            String updatedCaption;
                            char ch = '_';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection)
                                    + ch + " "
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection - 1)
                                    + " " + ch
                                    + fullCaption.substring(startSelection);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        }

                    } else {

                        if (caption.getText().toString().charAt(startSelection) == '_' &&
                                caption.getText().toString().charAt(endSelection - 1) == '_') {

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT 2 IF: " + fullCaption);
                            String updatedCaption;
                            char ch = '_';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection - 1)
                                    + dummy_ch
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection)
                                    + dummy_ch
                                    + fullCaption.substring(startSelection + 1);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        } else {

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT 2 ELSE: " + fullCaption);
                            String updatedCaption;
                            char ch = '_';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection)
                                    + ch + " "
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection)
                                    + " " + ch
                                    + fullCaption.substring(startSelection);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        }

                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }


            }
        });

        strikeFormat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);

                try {
                    int startSelection = caption.getSelectionStart();
                    int endSelection = caption.getSelectionEnd();

                    if (startSelection == endSelection) {
                        return;
                    }

                    if (startSelection != 0 && endSelection != 0) {

                        System.out.println("STEP1 ");
                        System.out.println("CHECKPOINT " + "1: " + caption.getText().toString().charAt(startSelection - 1) + "  " + "2: " + caption.getText().toString().charAt(endSelection));
                        if (caption.getText().toString().charAt(startSelection) == '~' &&
                                caption.getText().toString().charAt(endSelection - 1) == '~') {
                            System.out.println("STEP2 ");

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT: " + fullCaption);
                            String updatedCaption;
                            char ch = '~';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection - 1)
                                    + dummy_ch
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection)
                                    + dummy_ch
                                    + fullCaption.substring(startSelection + 1);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        } else {
                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT: " + fullCaption);
                            String updatedCaption;
                            char ch = '~';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection)
                                    + ch + " "
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection - 1)
                                    + " " + ch
                                    + fullCaption.substring(startSelection);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);
                        }

                    } else {

                        if (caption.getText().toString().charAt(startSelection) == '~' &&
                                caption.getText().toString().charAt(endSelection - 1) == '~') {

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT 2 IF: " + fullCaption);
                            String updatedCaption;
                            char ch = '~';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection - 1)
                                    + dummy_ch
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection)
                                    + dummy_ch
                                    + fullCaption.substring(startSelection + 1);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        } else {

                            String fullCaption = caption.getText().toString();
                            System.out.println("BEFORE TEXT 2 ELSE: " + fullCaption);
                            String updatedCaption;
                            char ch = '~';
                            String dummy_ch = "";
                            fullCaption = fullCaption.substring(0, endSelection)
                                    + ch + " "
                                    + fullCaption.substring(endSelection);

                            System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                            fullCaption = fullCaption.substring(0, startSelection)
                                    + " " + ch
                                    + fullCaption.substring(startSelection);
                            updatedCaption = fullCaption;

                            System.out.println("AFTER TEXT: " + updatedCaption);

                            caption.setText(updatedCaption);
                            caption.setSelection(startSelection);

                        }

                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }

            }
        });

        monospaceFormat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);

                try {
                    int startSelection = caption.getSelectionStart();
                    int endSelection = caption.getSelectionEnd();

                    if (startSelection == endSelection) {
                        return;
                    }

                    int count = StringUtils.countMatches(caption.getText().toString(), "```");
                    System.out.println("``` COUNT: " + count);

                    if (count == 2) {

                        //remove

                        String fullCaption = caption.getText().toString();
                        System.out.println("BEFORE TEXT  IF: " + fullCaption);
                        String updatedCaption;
                        fullCaption = fullCaption.substring(0, endSelection - 3)
                                + fullCaption.substring(endSelection);

                        System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                        fullCaption = fullCaption.substring(0, startSelection)
                                + fullCaption.substring(startSelection + 3);
                        updatedCaption = fullCaption;

                        System.out.println("AFTER TEXT: " + updatedCaption);

                        caption.setText(updatedCaption);
                        caption.setSelection(startSelection);
                    } else {
                        String fullCaption = caption.getText().toString();
                        System.out.println("BEFORE TEXT  IF: " + fullCaption);
                        String updatedCaption;
                        String ch = "```";
                        String dummy_ch = "";
                        fullCaption = fullCaption.substring(0, endSelection)
                                + ch + " "
                                + fullCaption.substring(endSelection);

                        System.out.println("INTERMIDIATE TEXT: " + fullCaption);

                        fullCaption = fullCaption.substring(0, startSelection)
                                + " " + ch
                                + fullCaption.substring(startSelection);
                        updatedCaption = fullCaption;

                        System.out.println("AFTER TEXT: " + updatedCaption);

                        caption.setText(updatedCaption);
                        caption.setSelection(startSelection);
                    }


                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }
            }
        });

        uppercase_font_style.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);

                try {

                    int startSelection = caption.getSelectionStart();
                    int endSelection = caption.getSelectionEnd();

                    if (startSelection == endSelection) {
                        return;
                    }

                    String fullCaption = caption.getText().toString();
                    System.out.println("BEFORE  IF: " + fullCaption);
                    String updatedCaption;
                    String leftPart, rightPart, middlePart;

                    leftPart = fullCaption.substring(0, startSelection);
                    middlePart = fullCaption.substring(startSelection, endSelection).toUpperCase();
                    rightPart = fullCaption.substring(endSelection);

                    updatedCaption = leftPart + middlePart + rightPart;

                    System.out.println("AFTER TEXT: " + updatedCaption);

                    caption.setText(updatedCaption);
                    caption.setSelection(startSelection);

                    System.out.println("SELECETD POSITIONS : " + startSelection + " " + endSelection);


                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }
            }
        });

        lowercase_font_style.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);
                try {
                    int startSelection = caption.getSelectionStart();
                    int endSelection = caption.getSelectionEnd();

                    if (startSelection == endSelection) {
                        return;
                    }

                    String fullCaption = caption.getText().toString();
                    System.out.println("BEFORE  IF: " + fullCaption);
                    String updatedCaption;
                    String leftPart, rightPart, middlePart;

                    leftPart = fullCaption.substring(0, startSelection);
                    middlePart = fullCaption.substring(startSelection, endSelection).toLowerCase();
                    rightPart = fullCaption.substring(endSelection);

                    updatedCaption = leftPart + middlePart + rightPart;

                    System.out.println("AFTER TEXT: " + updatedCaption);

                    caption.setText(updatedCaption);
                    caption.setSelection(startSelection);

                    System.out.println("SELECETD POSITIONS : " + startSelection + " " + endSelection);

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }
            }
        });

        copyCaption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);

                try {
                    ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Caption", caption.getText().toString());
                    if (clipboard == null || clip == null) return;
                    clipboard.setPrimaryClip(clip);

                    Toast.makeText(getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }

            }
        });

        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);


                saveAllChanges();

            }
        });


        caption.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {


            }

            @Override
            public void onTextChanged(CharSequence charSequence, int position, int i1, int i2) {

                undo.setVisibility(View.VISIBLE);

                undo_redo_list.add(charSequence.toString());

                if (undo_redo_list.size() > 2) {
                    undo_redo_list.remove(0);
                }


                currentCursorPostion = position;

                //System.out.println("TEXT CHANGE: "+position+" "+i1+" "+i2+" LIST SIZE: "+undo_redo_list.size()+"\n"+undo_redo_list);


            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        undo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);
                try {

                    caption.setText(undo_redo_list.get(undo_redo_list.size() - 2));
                    undo.setVisibility(View.GONE);

                    caption.setSelection(currentCursorPostion);


                } catch (Exception e) {

                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();

                }
            }
        });


        redo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getContext(),view);
                try {

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();

                }
            }
        });


        return v;
    }

    private void saveAllChanges() {

        try {
            int position = ((Broadcast_Viewer) getContext()).currentPage;
            ((Broadcast_Viewer) getContext()).update_caption_in_Temp_localFilePaths_JsonArray(position, caption.getText().toString().trim());


            //*********************************************************************************************
            // in Broadcasterviewer mode, caption will be updated in JsonFile also.
            // These changes will also be in local object in temp_localFilePaths(Broadcast_Viewer.class)

            if (((Broadcast_Viewer) getContext()).isBroadcastViewerMode()) {
                try {
                    Broadcaster_JSON.updateCaption(((Broadcast_Viewer) getContext()).BROADCASTER_ID, position, caption.getText().toString().trim());

                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("FAILED TO UPDATE CAPTION IN JSON FILE");
                }
            }

            //*********************************************************************************************

            //getFragmentManager().popBackStack();
            dismiss();
            undo_redo_list.clear();

            undo.setVisibility(View.GONE);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            Toast.makeText(getContext(), "Failed to save changes!", Toast.LENGTH_SHORT).show();
        }
    }

    private void animateElements() {

        try {
            TranslateAnimation anim = new TranslateAnimation(0, 0, 900, 0);
            anim.setDuration(300);
            formater.setAnimation(anim);

            TranslateAnimation anim2 = new TranslateAnimation(0, 0, 900, 0);
            anim2.setDuration(300);
            captionArea.setAnimation(anim2);

            TranslateAnimation anim3 = new TranslateAnimation(-900, 0, 0, 0);
            anim3.setDuration(400);
            lowercase_font_style.setAnimation(anim3);

            TranslateAnimation anim4 = new TranslateAnimation(-900, 0, 0, 0);
            anim4.setDuration(350);
            uppercase_font_style.setAnimation(anim4);

            TranslateAnimation anim5 = new TranslateAnimation(-900, 0, 0, 0);
            anim5.setDuration(300);
            monospaceFormat.setAnimation(anim5);

            TranslateAnimation anim6 = new TranslateAnimation(-900, 0, 0, 0);
            anim6.setDuration(250);
            strikeFormat.setAnimation(anim6);

            TranslateAnimation anim7 = new TranslateAnimation(-900, 0, 0, 0);
            anim7.setDuration(200);
            italicFormat.setAnimation(anim7);

            TranslateAnimation anim8 = new TranslateAnimation(-900, 0, 0, 0);
            anim8.setDuration(150);
            boldFormat.setAnimation(anim8);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
        }
    }
}
