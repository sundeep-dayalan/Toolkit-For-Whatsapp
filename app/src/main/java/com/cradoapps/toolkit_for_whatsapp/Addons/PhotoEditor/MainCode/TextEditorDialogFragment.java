package com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.PhotoEditor;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;

import static com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.PhotoEditor.typeFaceContext;

/**
 * Created by Burhanuddin Rashid on 1/16/2018.
 */

public class TextEditorDialogFragment extends DialogFragment {

    public static final String TAG = TextEditorDialogFragment.class.getSimpleName();
    public static final String EXTRA_INPUT_TEXT = "extra_input_text";
    public static final String EXTRA_COLOR_CODE = "extra_color_code";
    private EditText mAddTextEditText;
    private TextView mAddTextDoneTextView;
    private InputMethodManager mInputMethodManager;
    private int mColorCode;
    private TextEditor mTextEditor;
    public static Typeface gothic, custom_Font;
    TextView allignment_TV;
    int allignmentStyle = 1;
    TextView bebas, sans, chunk, great_vibes, kaushan, edo, gothic_tv, sea_side, exo, euphoria;

    public interface TextEditor {
        void onDone(String inputText, int colorCode);
    }


    //Show dialog with provide text and text color
    public static TextEditorDialogFragment show(@NonNull AppCompatActivity appCompatActivity,
                                                @NonNull String inputText,
                                                @ColorInt int colorCode) {
        Bundle args = new Bundle();
        args.putString(EXTRA_INPUT_TEXT, inputText);
        args.putInt(EXTRA_COLOR_CODE, colorCode);
        TextEditorDialogFragment fragment = new TextEditorDialogFragment();
        fragment.setArguments(args);
        fragment.show(appCompatActivity.getSupportFragmentManager(), TAG);
        return fragment;
    }

    //Show dialog with default text input as empty and text color white
    public static TextEditorDialogFragment show(@NonNull AppCompatActivity appCompatActivity) {
        return show(appCompatActivity,
                "", ContextCompat.getColor(appCompatActivity, R.color.white));
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        //Make dialog full screen with transparent background
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.pe_add_text_dialog, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(view.getContext()));
        mAddTextEditText = view.findViewById(R.id.add_text_edit_text);
        mInputMethodManager = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        mAddTextDoneTextView = view.findViewById(R.id.add_text_done_tv);
        allignment_TV = view.findViewById(R.id.allignment_TV);
        bebas = view.findViewById(R.id.bebas);
        sans = view.findViewById(R.id.sans);
        chunk = view.findViewById(R.id.chunk);
        great_vibes = view.findViewById(R.id.great_vibes);
        kaushan = view.findViewById(R.id.kaushan);
        edo = view.findViewById(R.id.edo);
        gothic_tv = view.findViewById(R.id.gothic);
        sea_side = view.findViewById(R.id.sea_side);
        exo = view.findViewById(R.id.exo);
        euphoria = view.findViewById(R.id.euphoria);

        mAddTextEditText.requestFocus();


        //Setup the color picker for text color
        RecyclerView addTextColorPickerRecyclerView = view.findViewById(R.id.add_text_color_picker_recycler_view);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        addTextColorPickerRecyclerView.setLayoutManager(layoutManager);
        addTextColorPickerRecyclerView.setHasFixedSize(true);
        ColorPickerAdapter colorPickerAdapter = new ColorPickerAdapter(getActivity());
        //This listener will change the text color when clicked on any color from picker
        colorPickerAdapter.setOnColorPickerClickListener(new ColorPickerAdapter.OnColorPickerClickListener() {
            @Override
            public void onColorPickerClickListener(int colorCode) {
                mColorCode = colorCode;
                mAddTextEditText.setTextColor(colorCode);
            }
        });
        addTextColorPickerRecyclerView.setAdapter(colorPickerAdapter);
        mAddTextEditText.setText(getArguments().getString(EXTRA_INPUT_TEXT));
        mColorCode = getArguments().getInt(EXTRA_COLOR_CODE);
        mAddTextEditText.setTextColor(mColorCode);
        mInputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);

        //Make a callback on activity when user is done with text editing
        mAddTextDoneTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mInputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
                dismiss();
                String inputText = mAddTextEditText.getText().toString();
                if (!TextUtils.isEmpty(inputText) && mTextEditor != null) {
                    mTextEditor.onDone(inputText, mColorCode);
                }
            }
        });


        allignment_TV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (allignmentStyle == 1) {
                    allignmentStyle++;
                    mAddTextEditText.setGravity(Gravity.RIGHT | Gravity.CENTER);
                    PhotoEditor.setTextAllignment("right");
                    allignment_TV.setBackgroundResource(R.drawable.right_align);
                } else if (allignmentStyle == 2) {
                    allignmentStyle++;
                    mAddTextEditText.setGravity(Gravity.CENTER);
                    PhotoEditor.setTextAllignment("center");
                    allignment_TV.setBackgroundResource(R.drawable.center_align);
                } else if (allignmentStyle == 3) {
                    allignmentStyle = 1;
                    mAddTextEditText.setGravity(Gravity.LEFT | Gravity.CENTER);
                    PhotoEditor.setTextAllignment("left");
                    allignment_TV.setBackgroundResource(R.drawable.left_align);
                }
            }
        });


        bebas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/Bebas-Regular.ttf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/Bebas-Regular.ttf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });


        sans.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/SourceSansPro-Regular.otf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/SourceSansPro-Regular.otf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        chunk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/ChunkFive-Regular.otf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/ChunkFive-Regular.otf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        great_vibes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/GreatVibes_Regular.otf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/GreatVibes_Regular.otf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        kaushan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/KaushanScript-Regular.otf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/KaushanScript-Regular.otf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        edo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/edo.ttf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/edo.ttf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        gothic_tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/LeagueGothic-Regular.otf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/LeagueGothic-Regular.otf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        sea_side.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/SEASRN.ttf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/SEASRN.ttf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        exo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/Exo2-Medium.ttf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/Exo2-Medium.ttf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });

        euphoria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PhotoEditor.setCustomText("fonts/EuphoriaScript-Regular.otf");
                custom_Font = Typeface.createFromAsset(typeFaceContext.getAssets(), "fonts/EuphoriaScript-Regular.otf");
                mAddTextEditText.setTypeface(custom_Font);
            }
        });


    }


    //Callback to listener if user is done with text editing
    public void setOnTextEditorListener(TextEditor textEditor) {
        mTextEditor = textEditor;
    }


}
