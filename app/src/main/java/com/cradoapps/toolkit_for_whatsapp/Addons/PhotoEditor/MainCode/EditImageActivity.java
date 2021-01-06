package com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.transition.ChangeBounds;
import android.transition.TransitionManager;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.SeekBar;

import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balysv.materialripple.MaterialRippleLayout;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.Crop_Adjust_BOTTOM_FRAGMENT;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.CropIwaView;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image.CropIwaResultReceiver;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample.config.CropViewConfigurator;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.base.BaseActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.filters.FilterListener;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.filters.FilterViewAdapter;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.tools.EditingToolsAdapter;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.tools.ToolType;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.OnPhotoEditorListener;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.PhotoEditor;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.PhotoEditorView;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.PhotoFilter;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.SaveSettings;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.TextStyleBuilder;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.ViewType;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.StickerPackDetailsActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.StickerPackListActivity;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.BrowserHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.RecentGalleryRefresher;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.ViewFiles_GridView;

import com.cradoapps.whatsapp_toolkit.R;
import com.wang.avi.AVLoadingIndicatorView;
import com.yarolegovich.mp.MaterialPreferenceScreen;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;

import top.defaults.colorpicker.ColorPickerPopup;

public class EditImageActivity extends BaseActivity implements OnPhotoEditorListener,
        View.OnClickListener,
        PropertiesBSFragment.Properties,
        EmojiBSFragment.EmojiListener,
        StickerBSFragment.StickerListener, EditingToolsAdapter.OnItemSelected, FilterListener,
        CropIwaResultReceiver.Listener {
    private boolean isPhotoEditorDimensGot=false;
    private float photoEditorLayoutWidth=0;
    private float photoEditorLayoutHeight=0;
    private CropIwaResultReceiver cropResultReceiver;
    private static final String TAG = EditImageActivity.class.getSimpleName();
    public static final String FILE_PROVIDER_AUTHORITY = "com.sundeep.Rado_Whatsapp_Toolkit.Addons.PhotoEditor.MainCode.fileprovider";
    private static final int CAMERA_REQUEST = 52;
    private static final int PICK_REQUEST = 53;
    PhotoEditor mPhotoEditor;
    private PhotoEditorView mPhotoEditorView;
    private PropertiesBSFragment mPropertiesBSFragment;
    private EmojiBSFragment mEmojiBSFragment;
    private StickerBSFragment mStickerBSFragment;
    private TextView mTxtCurrentTool;
    private Typeface mWonderFont, sans_light, sans_bold;
    private RecyclerView mRvTools, mRvFilters;
    private EditingToolsAdapter mEditingToolsAdapter;
    private FilterViewAdapter mFilterViewAdapter = new FilterViewAdapter(this);
    private ConstraintLayout mRootView;
    private ConstraintSet mConstraintSet = new ConstraintSet();
    private boolean mIsFilterVisible;
    public static boolean isEditingForSticker = false;
    TextView header_text, header_text2;
    int allignmentStyle = 1;
    TextView allignment_TV, outline_width_size_TV, color_palette, makeSkip, stickerColor_palette;
    SeekBar sneek_outlineSize;
    float selectedTextOutlineSize = 0;
    public static LinearLayout textCustomizer, outlineCustomizer;
    ImageView pngBackground;
    Uri intent_uri;
    String IDENTIFIER = "IDENTIFIER";
    String identifier_data;
    RelativeLayout imgUndo;
    RelativeLayout imgRedo;
    RelativeLayout cropImageLayout;

    TextView save_button;

    RelativeLayout add_photo_RL_layout;
    TextView addPhoto_head, addPhoto_desc;
    Button fromCamera_BTN, fromGallery_BTN;
    MaterialRippleLayout fromCamera_BTN_ripple,fromGallery_BTN_ripple;
    Boolean addingImageLayer = false;
    public TextView discard_button, saveImage, pe_close_button;
    AVLoadingIndicatorView avi;
    RelativeLayout progressBarLayout;
    public LinearLayout undo_redo_tools_SUB_layout;
    TextView progressText;
    public static boolean previewForPhotoEditor = false;
    Switch stickerOutlineSwitch;
    LinearLayout stickerOutlineCustomizer;
    boolean addStickerOutline = false;
    int StickerOutline_r = 0;
    int StickerOutline_g = 0;
    int StickerOutline_b = 0;
    int StickerOutline_a = 0;
    int selectedStickerOutlineColorFromColorPalette = Color.argb(255, 255, 255, 255);
    int selectedTextOutlineColorFromColorPalette = Color.argb(255, 255, 255, 255);

    AVLoadingIndicatorView camera_avi, gallery_avi;


    public static boolean isCropingForPhotoEditor = false;


//    CustomListViewDialog customDialog;

    Bitmap bitmapCroppedImage;
    public Uri stickerUri;
    public Bitmap stickerBitmap;

    @Nullable
    @VisibleForTesting
    Uri mSaveImageUri;

    Bitmap compressedImageBitmap;
    Bitmap compressedRootImageBitmap;


    @SuppressLint("CutPasteId")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //makeFullScreen();
        setContentView(R.layout.pe_activity_edit_image);
        getWindow().setStatusBarColor(ContextCompat.getColor(EditImageActivity.this, R.color.black));// set status background white

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        initViews();

        //   handleIntentImage(mPhotoEditorView.getSource());
        mWonderFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        sans_bold = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        sans_light = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        header_text = findViewById(R.id.header_text);
        header_text2 = findViewById(R.id.header_text2);
        header_text.setTypeface(mWonderFont);
        header_text2.setTypeface(mWonderFont);
        makeSkip = findViewById(R.id.makeSkip);
        save_button = findViewById(R.id.save_button);
        save_button.setTypeface(sans_light);
        add_photo_RL_layout = findViewById(R.id.add_photo_RL_layout);
        addPhoto_head = findViewById(R.id.addPhoto_head);
        addPhoto_head.setTypeface(sans_bold);
        addPhoto_desc = findViewById(R.id.addPhoto_desc);
        addPhoto_desc.setTypeface(sans_light);
        fromCamera_BTN = findViewById(R.id.fromCamera_BTN);
        fromGallery_BTN = findViewById(R.id.fromGallery_BTN);
        fromCamera_BTN_ripple=findViewById(R.id.fromCamera_BTN_ripple);
        fromGallery_BTN_ripple=findViewById(R.id.fromGallery_BTN_ripple);
        //discard_button=findViewById(R.id.discard_button);
        saveImage = findViewById(R.id.save_button);
        pe_close_button = findViewById(R.id.pe_close_button);
        avi = findViewById(R.id.avi);
        progressBarLayout = findViewById(R.id.progressBarLayout);
        progressText = findViewById(R.id.progress_text);
        progressText.setTypeface(sans_light);

        intent_uri = getIntent().getData();
        identifier_data = getIntent().getStringExtra(IDENTIFIER);

        camera_avi = findViewById(R.id.camera_avi);
        gallery_avi = findViewById(R.id.gallery_avi);
        camera_avi.hide();
        gallery_avi.hide();

        cropImageLayout = findViewById(R.id.cropImageLayout);


        if (intent_uri != null) {
            isEditingForSticker = true;
            //imgGallery.setVisibility(View.GONE);
            //imgCamera.setVisibility(View.GONE);
            //imgShare.setVisibility(View.GONE);
            // save_button.setBackgroundResource(R.drawable.pe_create);
            save_button.setText("CREATE");

            Log.d("ENABLING_FILTER_REMOVAL", "sdgsdgds");


            try {
                setImage();   //disable clearAllViews before this
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                Log.d("PE_ERROR_E", e.toString());
            }
        } else {
            //  mPhotoEditor.clearAllViews();

            isEditingForSticker = false;

            makeSkip.setVisibility(View.GONE);
            showAddImageLayout();

        }


        mPropertiesBSFragment = new PropertiesBSFragment();
        mEmojiBSFragment = new EmojiBSFragment();
        mStickerBSFragment = new StickerBSFragment();
        mStickerBSFragment.setStickerListener(this);
        mEmojiBSFragment.setEmojiListener(this);
        mPropertiesBSFragment.setPropertiesChangeListener(this);
        allignment_TV = findViewById(R.id.allignment_TV);
        textCustomizer = findViewById(R.id.textCustomizer);
        sneek_outlineSize = findViewById(R.id.sneek_outlineSize);
        // sneek_outlineColor = findViewById(R.id.sneek_outlineColor);
        // sneek_stickerOutlineColor = findViewById(R.id.sneek_stickerOutlineColor);
        outlineCustomizer = findViewById(R.id.outlineCustomizer);
        outline_width_size_TV = findViewById(R.id.outline_width_size_TV);
        color_palette = findViewById(R.id.color_palette);
        pngBackground = findViewById(R.id.pngBackground);
        stickerColor_palette = findViewById(R.id.stickerColor_palette);
        stickerOutlineSwitch = findViewById(R.id.stickerOutlineSwitch);
        stickerOutlineCustomizer = findViewById(R.id.stickerOutlineCustomizer);
        undo_redo_tools_SUB_layout = findViewById(R.id.undo_redo_tools_SUB_layout);


        if (isEditingForSticker) {
            stickerOutlineCustomizer.setVisibility(View.VISIBLE);
            cropImageLayout.setVisibility(View.GONE);

        } else {
            stickerOutlineCustomizer.setVisibility(View.GONE);
            cropImageLayout.setVisibility(View.VISIBLE);
        }

        seekBarListeners();

        switchListener();

        mEditingToolsAdapter = new EditingToolsAdapter(this);

        LinearLayoutManager llmTools = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        mRvTools.setLayoutManager(llmTools);
        mRvTools.setAdapter(mEditingToolsAdapter);

        LinearLayoutManager llmFilters = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        mRvFilters.setLayoutManager(llmFilters);
        mRvFilters.setAdapter(mFilterViewAdapter);


        //Typeface mTextRobotoTf = ResourcesCompat.getFont(this, R.font.roboto_medium);
        //Typeface mEmojiTypeFace = Typeface.createFromAsset(getAssets(), "emojione-android.ttf");

        mPhotoEditor = new PhotoEditor.Builder(this, mPhotoEditorView)
                .setPinchTextScalable(true) // set flag to make text scalable when pinch
                //.setDefaultTextTypeface(mTextRobotoTf)
                //.setDefaultEmojiTypeface(mEmojiTypeFace)
                .build(); // build photo editor sdk

        mPhotoEditor.setOnPhotoEditorListener(this);
        mPhotoEditor.addImage(bitmapCroppedImage);
        // mPhotoEditor.clearAllViews();
        //Set Image Dynamically
        // mPhotoEditorView.getSource().setImageResource(R.drawable.color_palette);

        if (intent_uri == null) {
            mPhotoEditor.clearAllViews();
        }


        cropResultReceiver = new CropIwaResultReceiver();
        cropResultReceiver.setListener(this);
        cropResultReceiver.register(this);


    }

    private void switchListener() {
        stickerOutlineSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    Toast.makeText(getApplicationContext(), "Outline added!\n" +
                            "Click create to preview ", Toast.LENGTH_SHORT).show();
                }

                addStickerOutline = b;
            }
        });
    }


    private void showAddImageLayout() {
        add_photo_RL_layout.setVisibility(View.VISIBLE);


        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 800, 0);
        anim1.setDuration(300);
        fromCamera_BTN_ripple.setAnimation(anim1);
        //camera_avi.setAnimation(anim1);

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 800, 0);
        anim2.setDuration(500);
        fromGallery_BTN_ripple.setAnimation(anim2);
        //gallery_avi.setAnimation(anim2);

        anim2.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {

                camera_avi.show();
                gallery_avi.show();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });


    }

    private void deleteTempDataOfFreeHandCrop() {

        File dir = new File(Constants.FREEHANDCROP_OUTPUT_TEMP);
        if (dir.exists()) {
            deleteDirectory(dir);
        }


    }

    public static void deleteDirectory(File dir) {

        if (dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                File child = new File(dir, children[i]);
                if (child.isDirectory()) {
                    deleteDirectory(child);
                    child.delete();
                } else {
                    child.delete();

                }
            }
            dir.delete();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void seekBarListeners() {

        sneek_outlineSize.setMin(0);
        sneek_outlineSize.setMax(16);

        sneek_outlineSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

                PhotoEditor.outLineSize((float) getConvertedValue(i));
                selectedTextOutlineSize = (float) getConvertedValue(i);
                //outline_width_size_TV.setText(String.valueOf(getConvertedValue(i)*10));
                outline_width_size_TV.setText(String.valueOf(new DecimalFormat("#").format(getConvertedValue(i)*10)));

                if (!String.valueOf(getConvertedValue(i)).equals("0.0"))
                {
                    PhotoEditor.textView.setStrokeColor(selectedTextOutlineColorFromColorPalette);
                }else{
                    PhotoEditor.textView.setStrokeColor(PhotoEditor.textView.getCurrentTextColor());
                }

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                PhotoEditor.update();
            }
        });


//        sneek_outlineColor.setMax(256 * 7 - 1);
//        sneek_outlineColor.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                if (fromUser) {
//                    int r = 0;
//                    int g = 0;
//                    int b = 0;
//
//                    if (progress < 256) {
//                        b = progress;
//                    } else if (progress < 256 * 2) {
//                        g = progress % 256;
//                        b = 256 - progress % 256;
//                    } else if (progress < 256 * 3) {
//                        g = 255;
//                        b = progress % 256;
//                    } else if (progress < 256 * 4) {
//                        r = progress % 256;
//                        g = 256 - progress % 256;
//                        b = 256 - progress % 256;
//                    } else if (progress < 256 * 5) {
//                        r = 255;
//                        g = 0;
//                        b = progress % 256;
//                    } else if (progress < 256 * 6) {
//                        r = 255;
//                        g = progress % 256;
//                        b = 256 - progress % 256;
//                    } else if (progress < 256 * 7) {
//                        r = 255;
//                        g = 255;
//                        b = progress % 256;
//                    }
//
////                    editArea.setBackgroundColor(Color.argb(255, r, g, b));
//                    PhotoEditor.outLineColor(r, g, b);
//                    color_palette.setBackgroundColor(Color.argb(255, r, g, b));
//                }
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {
//
//            }
//
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {
//                PhotoEditor.update();
//            }
//        });


//        sneek_stickerOutlineColor.setMax(256 * 7 - 1);
//        sneek_stickerOutlineColor.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                if (fromUser) {
//                    int r = 0;
//                    int g = 0;
//                    int b = 0;
//
//                    if (progress < 256) {
//                        b = progress;
//                    } else if (progress < 256 * 2) {
//                        g = progress % 256;
//                        b = 256 - progress % 256;
//                    } else if (progress < 256 * 3) {
//                        g = 255;
//                        b = progress % 256;
//                    } else if (progress < 256 * 4) {
//                        r = progress % 256;
//                        g = 256 - progress % 256;
//                        b = 256 - progress % 256;
//                    } else if (progress < 256 * 5) {
//                        r = 255;
//                        g = 0;
//                        b = progress % 256;
//                    } else if (progress < 256 * 6) {
//                        r = 255;
//                        g = progress % 256;
//                        b = 256 - progress % 256;
//                    } else if (progress < 256 * 7) {
//                        r = 255;
//                        g = 255;
//                        b = progress % 256;
//                    }
//
////                    editArea.setBackgroundColor(Color.argb(255, r, g, b));
////                    PhotoEditor.outLineColor(r,g,b);
//                    stickerColor_palette.setBackgroundColor(Color.argb(255, r, g, b));
//                    StickerOutline_r = r;
//                    StickerOutline_g = g;
//                    StickerOutline_b = b;
//                }
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {
//
//            }
//
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {
//                PhotoEditor.update();
//            }
//        });


    }

    public double getConvertedValue(int intVal) {
        float floatVal;
        floatVal = .1f * intVal;
        double rounded2 = Math.round(floatVal * 10) / 10.0;
        return rounded2;
    }

    private void setImage() throws IOException {
        // mPhotoEditor.clearAllViews();
        //  Uri imageUri=Uri.fromFile(new File(Environment.getExternalStorageDirectory()+"/Image2.png"));
        Uri imageUri = intent_uri;
        header_text.setText("STICKER EDITOR");

        Drawable drawable;
//        drawable = getResources().getColor(android.R.color.transparent);
//
//        try {
//            InputStream inputStream = getContentResolver().openInputStream(imageUri);
//            drawable = Drawable.createFromStream(inputStream, imageUri.toString() );
//        } catch (FileNotFoundException e) {
//            drawable = getResources().getDrawable(R.drawable.default_image);
//        }
//
//        mPhotoEditorView.setBackground(drawable);

        // mPhotoEditor.clearAllViews();
//        Uri uri = imageUri;
//        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
//        mPhotoEditorView.getSource().setImageBitmap(bitmap);

        try {
            //mPhotoEditorView.setBackground(getResources().getColor(android.R.color.transparent));

            Uri imageUri_Draw = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE +
                    "://" + getResources().getResourcePackageName(R.drawable.dummy_png)
                    + '/' + getResources().getResourceTypeName(R.drawable.dummy_png) + '/' + getResources().getResourceEntryName(R.drawable.dummy_png));
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri_Draw);
            mPhotoEditorView.getSource().setImageBitmap(bitmap);

            bitmapCroppedImage = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            Log.d("SETTING_SUCCESSFULL", " " + intent_uri.getPath());

            //     mPhotoEditor.addImage(bitmap);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Log.d("PE_ERROR", e.toString());
        }
    }

    private void handleIntentImage(ImageView source) {
        Intent intent = getIntent();
        Uri imageUri = null;
        Log.d("EditImageActivity", "Success");
        if (intent != null) {
            imageUri = intent.getParcelableExtra("extra_uri");
            if (imageUri != null) {
                Log.d("EditImageActivity", "Success");
//                    source.setImageURI(imageUri);
            }
        }


    }


    private void initViews() {


        mPhotoEditorView = findViewById(R.id.photoEditorView);
        // mTxtCurrentTool = findViewById(R.id.txtCurrentTool);
//        mTxtCurrentTool.setTypeface(mWonderFont);
        mRvTools = findViewById(R.id.rvConstraintTools);
        mRvFilters = findViewById(R.id.rvFilterView);
        mRootView = findViewById(R.id.rootView);

        imgUndo = findViewById(R.id.imgUndo);
        imgUndo.setOnClickListener(this);

        imgRedo = findViewById(R.id.imgRedo);
        imgRedo.setOnClickListener(this);

//        imgCamera = findViewById(R.id.imgCamera);
//        imgCamera.setOnClickListener(this);

//        imgGallery = findViewById(R.id.imgGallery);
//        imgGallery.setOnClickListener(this);

//        imgSave = findViewById(R.id.imgSave);
//        imgSave.setOnClickListener(this);

//        imgClose = findViewById(R.id.imgClose);
//        imgClose.setOnClickListener(this);

//        imgShare = findViewById(R.id.imgShare);
//        imgShare.setOnClickListener(this);


    }

    @Override
    public void onEditTextChangeListener(final View rootView, String text, int colorCode) {
        text=text.trim();
        TextEditorDialogFragment textEditorDialogFragment =
                TextEditorDialogFragment.show(this, text, colorCode);
        textEditorDialogFragment.setOnTextEditorListener(new TextEditorDialogFragment.TextEditor() {
            @Override
            public void onDone(String inputText, int colorCode) {
                final TextStyleBuilder styleBuilder = new TextStyleBuilder();
                styleBuilder.withTextColor(colorCode);

                //fix for cursive fonts

                inputText="  "+inputText+"  ";
                //fix for cursive fonts

                mPhotoEditor.editText(rootView, inputText, styleBuilder);
                // mTxtCurrentTool.setText(R.string.label_text);
            }
        });
    }

    @Override
    public void onAddViewListener(ViewType viewType, int numberOfAddedViews) {
        Log.d(TAG, "onAddViewListener() called with: viewType = [" + viewType + "], numberOfAddedViews = [" + numberOfAddedViews + "]");
    }

    @Override
    public void onRemoveViewListener(ViewType viewType, int numberOfAddedViews) {
        Log.d(TAG, "onRemoveViewListener() called with: viewType = [" + viewType + "], numberOfAddedViews = [" + numberOfAddedViews + "]");
    }

    @Override
    public void onStartViewChangeListener(ViewType viewType) {
        Log.d(TAG, "onStartViewChangeListener() called with: viewType = [" + viewType + "]");
    }

    @Override
    public void onStopViewChangeListener(ViewType viewType) {
        Log.d(TAG, "onStopViewChangeListener() called with: viewType = [" + viewType + "]");
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {

            case R.id.imgUndo:
                ClickEffectBouncer.animate(getApplicationContext(),view);
                mPhotoEditor.undo();
                break;

            case R.id.imgRedo:
                ClickEffectBouncer.animate(getApplicationContext(),view);
                mPhotoEditor.redo();
                break;

//            case R.id.imgCrop:
//                enableCropDialog();
//                break;

//            case R.id.imgSave:
//                saveImage();
//                break;

//            case R.id.imgClose:
//                onBackPressed();
//                break;
//            case R.id.imgShare:
//                shareImage();
//                break;

//            case R.id.imgCamera:
//                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//                startActivityForResult(cameraIntent, CAMERA_REQUEST);
//                break;

//            case R.id.imgGallery:
//                Intent intent = new Intent();
//                intent.setType("image/*");
//                intent.setAction(Intent.ACTION_GET_CONTENT);
//                startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_REQUEST);
//
//                //new code
////                Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
////                i.setType("image/*");
////                // i.putExtra("crop", "true");
////                startActivityForResult(i, 100);
//                //newcode
//                break;
        }
    }


    // new crop diolog functionality -Rathish
    public void enableCropDialog(View v) {

        ClickEffectBouncer.animate(getApplicationContext(),v);

        isCropingForPhotoEditor = true;

        cropResultReceiver.setListener(this);

        System.out.println("Crop Clicked");
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Light_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.pe_crop_custom_dialog);

//        TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
//        text.setText(msg);

        CropIwaView cropView = (CropIwaView) dialog.findViewById(R.id.crop_view);
        //  cropView.setImageUri(Uri.fromFile(new File(Environment.getExternalStorageDirectory()+"/Temp/jpeg.jpeg")));
//        cropView.setImageUri(Uri.parse("android.resource://"+this.getPackageName()+"/"+mPhotoEditorView.getSource().getDrawable().getBitmap()));
        //  Bitmap bm=((BitmapDrawable)mPhotoEditorView.getSource().getDrawable()).getBitmap();
        System.out.println("bitmpa:" + compressedImageBitmap);
        MaterialPreferenceScreen cropPrefScreen = (MaterialPreferenceScreen) dialog.findViewById(R.id.crop_options);
        CropViewConfigurator configurator = new CropViewConfigurator(cropView, cropPrefScreen);
        cropPrefScreen.setStorageModule(configurator);

        // cropView.setImage(compressedImageBitmap);
//        mPhotoEditorView.getSource().setImageBitmap(bm);
        cropView.setImageUri(getImageUri(getApplicationContext(), compressedRootImageBitmap));
//        ImageView sampleImage=(ImageView) findViewById(R.id.sampleImage);
//        sampleImage.setImageBitmap(bm);


        TextView cropBtn =  dialog.findViewById(R.id.btn_crop);
        TextView cancelBtn =  dialog.findViewById(R.id.btn_cancel);

        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(dialog.getContext(),view);
                dialog.dismiss();
            }
        });


        cropBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClickEffectBouncer.animate(dialog.getContext(),v);
                cropView.crop(configurator.getSelectedSaveConfig());
                dialog.dismiss();
            }
        });

        TextView rotateImage, flipHorizontal, flipVertical;
        rotateImage = dialog.findViewById(R.id.rotate_image);
        flipHorizontal = dialog.findViewById(R.id.flip_horizontal);
        flipVertical = dialog.findViewById(R.id.flip_vertical);


        rotateImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(dialog.getContext(),view);
                cropView.RotateBitmap(90);
            }
        });

        flipHorizontal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(dialog.getContext(),view);
                cropView.flipHorizontalBitmap();
            }
        });

        flipVertical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(dialog.getContext(),view);
                cropView.flipVerticalBitmap();
            }
        });


        dialog.show();
    }

    // new crop diolog functionality -Rathish

    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    private void shareImage() {
        if (mSaveImageUri == null) {
            showSnackbar(getString(R.string.msg_save_image_to_share));
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_STREAM, buildFileProviderUri(mSaveImageUri));
        startActivity(Intent.createChooser(intent, getString(R.string.msg_share_image)));
    }

    private Uri buildFileProviderUri(@NonNull Uri uri) {
        return FileProvider.getUriForFile(this,
                FILE_PROVIDER_AUTHORITY,
                new File(uri.getPath()));
    }

    @SuppressLint("MissingPermission")
    private void saveImage() {
        if (requestPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
//            showLoading("Saving...");

            File file;

            if (intent_uri != null) {
                File dir = new File(Constants.PHOTOEDITOR_STICKERS_TEMP_STORAGE);
                if (!dir.exists()) {
                    dir.mkdir();
                }
                file = new File(Constants.PHOTOEDITOR_STICKERS_TEMP_STORAGE
                        + File.separator + ""
                        + System.currentTimeMillis() + ".jpg");
                //showLoading("Creating sticker...");
                showProgressDiolog();
                messageProgressDiolog("Creating sticker...");
            } else {

                File dir = new File(Constants.PHOTOEDITOR_FILES_STORAGE_PATH);
                if (!dir.exists()) {
                    dir.mkdir();
                }
                file = new File(Constants.PHOTOEDITOR_FILES_STORAGE_PATH
                        + File.separator + ""
                        + System.currentTimeMillis() + ".jpg");
                //showLoading("Saving...");

                showProgressDiolog();
                messageProgressDiolog("Saving...");
            }

            try {
                file.createNewFile();

//                mPhotoEditorView.setDrawingCacheEnabled(true);
//                Bitmap b = mPhotoEditorView.getDrawingCache();
//                b.compress(Bitmap.CompressFormat.PNG, 100, new FileOutputStream(file.getAbsolutePath()));
                // hideLoading();
//                showSnackbar("Image Saved Successfully");

                SaveSettings saveSettings = new SaveSettings.Builder()
                        .setClearViewsEnabled(false)
                        .setTransparencyEnabled(true)
                        .build();


                if (intent_uri != null) {
                    previewForPhotoEditor = true;
                    mPhotoEditor.saveAsFile_Sticker(file.getAbsolutePath(), saveSettings, new PhotoEditor.OnSaveListener() {
                        @Override
                        public void onSuccess(@NonNull String imagePath) {

                            try {
                                new RecentGalleryRefresher().addToRecents(getApplicationContext(), new File(imagePath));
                            } catch (Exception e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                            }

                            mSaveImageUri = Uri.fromFile(new File(imagePath));
                            stickerUri = mSaveImageUri;

                            dismissProgressDiolog();

                            // makeIntent();

                            try {
                                stickerBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), mSaveImageUri);
                                Crop_Adjust_BOTTOM_FRAGMENT bottom_fragment = new Crop_Adjust_BOTTOM_FRAGMENT();
                                bottom_fragment.show(getSupportFragmentManager(), bottom_fragment.getTag());

                            } catch (Exception e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                            }

                        }

                        @Override
                        public void onFailure(@NonNull Exception exception) {
                            //hideLoading();
                            dismissProgressDiolog();
                            //showSnackbar("Failed to save Image");
                            saveImage();
                        }
                    }, addStickerOutline, selectedStickerOutlineColorFromColorPalette);


                } else {
                    mPhotoEditor.saveAsFile(file.getAbsolutePath(), saveSettings, new PhotoEditor.OnSaveListener() {
                        @Override
                        public void onSuccess(@NonNull String imagePath) {


                            try {
                                new RecentGalleryRefresher().addToRecents(getApplicationContext(), new File(imagePath));
                            } catch (Exception e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                            }

                            mSaveImageUri = Uri.fromFile(new File(imagePath));
                            //mPhotoEditorView.getSource().setImageURI(mSaveImageUri);

                            stickerUri = mSaveImageUri;

                            dismissProgressDiolog();

                            Intent in = new Intent(EditImageActivity.this, ViewFiles_GridView.class);
                            in.putExtra("title", "EDITED");
                            in.putExtra("go_back", true);
                            in.putExtra("path", Constants.PHOTOEDITOR_FILES_STORAGE_PATH);
                            startActivity(in);


//                            if(intent_uri!=null)
//                            {
//                                //hideLoading();
////                                previewForPhotoEditor=true;
//                                try{
////                                stickerBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), stickerUri);
////                                Bitmap temp= MediaStore.Images.Media.getBitmap(getContentResolver(), stickerUri);
////                                if(addStickerOutline)
////                                {
////                                    Log.d("Adding_Outline", "onSuccess: ");
////
////                                    Bitmap workingBitmap = Bitmap.createBitmap(temp);
////                                    Bitmap mutableBitmap = workingBitmap.copy(Bitmap.Config.ARGB_8888, true);
////
////                                    stickerBitmap= BitmapTransform.addBorderCustom(mutableBitmap,10,"#ff0000");
//////
////                                    workingBitmap.recycle();
////                                    mutableBitmap.recycle();
//////                                    Bitmap temp1=BitmapTransform.addShadow(temp,croppedBitmap.getHeight(),croppedBitmap.getWidth(),Color.BLACK, 1, 1, 1);
//////                                    BitmapTransform.addShadow(temp1,croppedBitmap.getHeight(),croppedBitmap.getWidth(),Color.BLACK, 1, -1, -1);
////                                }
////                                else{
////                                    stickerBitmap=temp;
////                                }
//
//
//
//                                }
//                                catch (Exception e)
//                                {
//                                    System.out.println("ERR: "+e);
//                                }
//
////                                Crop_Adjust_BOTTOM_FRAGMENT bottom_fragment=new Crop_Adjust_BOTTOM_FRAGMENT();
////                                bottom_fragment.show(getSupportFragmentManager(), bottom_fragment.getTag());
//                                //bottom_fragment.setCancelable(false);
//
//
//                                //makeIntent();
//                            }
//                            else{
//                                //hideLoading();
//                                //dismissProgressDiolog();
////                                Intent in=new Intent(EditImageActivity.this, ViewFiles_GridView.class);
////                                in.putExtra("title","EDITED");
////                                in.putExtra("go_back",true);
////                                in.putExtra("path",Constants.PHOTO_EDITOR_FILES_PATH);
////                                startActivity(in);
//                                //showSnackbar("Image Saved Successfully");
//                            }


                        }

                        @Override
                        public void onFailure(@NonNull Exception exception) {
                            //hideLoading();
                            dismissProgressDiolog();
                            //showSnackbar("Failed to save Image");
                            saveImage();
                        }
                    });
                }


            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                //hideLoading();
                dismissProgressDiolog();
                showSnackbar(e.getMessage());
            }
        }
    }

    public void makeIntent() {
        try {

            //stickerUri=getImageUri(stickerBitmap, Bitmap.CompressFormat.PNG,100);

            if (identifier_data == null) {
                //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
                Intent in = new Intent(EditImageActivity.this, StickerPackListActivity.class);
                Log.d("SENDING", " " + stickerUri.getPath());
                in.setData(stickerUri);
                startActivity(in);
            } else {
                Intent in = new Intent(EditImageActivity.this, StickerPackDetailsActivity.class);
                in.setData(stickerUri);
                in.putExtra(IDENTIFIER, identifier_data);
                startActivity(in);
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            showSnackbar("Something went wroung! Try again later");
        }

    }

    public Uri getImageUri(Bitmap src, Bitmap.CompressFormat format, int quality) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        src.compress(format, quality, os);

        String path = MediaStore.Images.Media.insertImage(getContentResolver(), src, "title", null);
        return Uri.parse(path);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d("CALLED", "result code " + requestCode);
        if (resultCode == RESULT_OK) {

            Log.d("IMAGE_PICK_SUCCESS", "result");
            switch (requestCode) {
                case CAMERA_REQUEST:

                    add_photo_RL_layout.setVisibility(View.GONE);
                    mPhotoEditor.clearAllViews();
                    Bitmap photo = (Bitmap) data.getExtras().get("data");
                    compressedImageBitmap = photo;
                    setPhotoEditorWidthDynamically(photo);
                    mPhotoEditorView.getSource().setImageBitmap(photo);
                    compressedRootImageBitmap=compressedImageBitmap;
                    break;
                case PICK_REQUEST:
                    try {

                        if (addingImageLayer) {

                            Bitmap addBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), data.getData());

                            CompressAndSetImage compressAndSetImage = new CompressAndSetImage();
                            compressAndSetImage.execute(addBitmap);

                            Log.d("LAYER_IMAGE_SET_SUCCESS", "success");
                        } else {
                            add_photo_RL_layout.setVisibility(View.GONE);
                            mPhotoEditor.clearAllViews();
                            Uri uri = data.getData();
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);


                            showProgressDiolog();
                            messageProgressDiolog("Processing...");

                            CompressAndSetImage compressAndSetImage = new CompressAndSetImage();
                            compressAndSetImage.execute(bitmap);

//                            System.out.println("ORIGINAL SIZE: "+
//                                    convertToStringRepresentation((long)byteSizeOf(bitmap)));
//                           // compressImage(bitmap);
//                            Bitmap compressedBitmap=getResizedBitmap(bitmap,1000);
//                            System.out.println("COMPRESSED SIZE: "+
//                                    convertToStringRepresentation((long)byteSizeOf(compressedBitmap)));
//
//
//                            mPhotoEditorView.getSource().setImageBitmap(compressedBitmap);


                            //pngBackground.setImageResource(0);

                            //new
//                            Uri imageUri_Draw = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE +
//                                    "://" + getResources().getResourcePackageName(R.drawable.dummy_png)
//                                    + '/' + getResources().getResourceTypeName(R.drawable.dummy_png) + '/' + getResources().getResourceEntryName(R.drawable.dummy_png) );
//                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri_Draw);
//                            mPhotoEditorView.getSource().setImageBitmap(bitmap);
                            //new

                            Log.d("IMAGE_SET_SUCCESS", "success");
                        }

                    } catch (IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        Log.d("ERROR_IN_SETTING_IMAGE", "onActivityResult: " + e);
                        e.printStackTrace();
                        Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
                        showAddImageLayout();
                        fromGallery_BTN.setVisibility(View.VISIBLE);
                        fromCamera_BTN.setVisibility(View.VISIBLE);
                    }
                    break;
            }
        } else {
            Log.d("IMAGE_PICK_FAILURE", "result");

            fromGallery_BTN.setVisibility(View.VISIBLE);
            fromCamera_BTN.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onColorChanged(int colorCode) {
        mPhotoEditor.setBrushColor(colorCode);
        //  mTxtCurrentTool.setText(R.string.label_brush);
    }

    @Override
    public void onOpacityChanged(int opacity) {
        mPhotoEditor.setOpacity(opacity);
        // mTxtCurrentTool.setText(R.string.label_brush);
    }

    @Override
    public void onBrushSizeChanged(int brushSize) {
        mPhotoEditor.setBrushSize(brushSize);
        // mTxtCurrentTool.setText(R.string.label_brush);
    }

    @Override
    public void onEmojiClick(String emojiUnicode) {
        mPhotoEditor.addEmoji(emojiUnicode);
        //   mTxtCurrentTool.setText(R.string.label_emoji);
    }

    @Override
    public void onStickerClick(Bitmap bitmap) {
        mPhotoEditor.addImage(bitmap);
        // mTxtCurrentTool.setText(R.string.label_sticker);
    }

    @Override
    public void isPermissionGranted(boolean isGranted, String permission) {
        if (isGranted) {
            saveImage();
        }
    }

    public void openStickerOutlineColorPalette(View view) {

        save_button.setClickable(false);
        imgUndo.setClickable(false);
        imgRedo.setClickable(false);


        new ColorPickerPopup.Builder(this)


                .initialColor(selectedStickerOutlineColorFromColorPalette) // Set initial color
                .enableBrightness(true) // Enable brightness slider or not
                .enableAlpha(true) // Enable alpha slider or not
                .okTitle("SELECT")
                .cancelTitle("CANCEL")
                .showIndicator(true)
                .showValue(false)
                .build()
                .show(mRootView, new ColorPickerPopup.ColorPickerObserver() {
                    @Override
                    public void onColorPicked(int selectedColor) {

                        save_button.setClickable(true);
                        imgUndo.setClickable(true);
                        imgRedo.setClickable(true);


                        try {
                            stickerColor_palette.setBackgroundColor(Color.argb(
                                    (selectedColor >> 24) & 0xFF,
                                    (selectedColor >> 16) & 0xFF,
                                    (selectedColor >> 8) & 0xFF,
                                    (selectedColor) & 0xFF
                            ));
                        } catch (Exception e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            stickerColor_palette.setBackgroundColor(Color.parseColor("#636161"));
                            e.printStackTrace();
                        }

                        selectedStickerOutlineColorFromColorPalette = selectedColor;
//                        StickerOutline_r= (selectedColor >> 16) & 0xFF;
//                        StickerOutline_g = (selectedColor >> 8) & 0xFF;
//                        StickerOutline_b = (selectedColor) & 0xFF;
//                        StickerOutline_a = (selectedColor >> 24) & 0xFF;

                        //Toast.makeText(getApplicationContext(),"Color: "+ String.format("#%06X", (0xFFFFFF & selectedColor)),Toast.LENGTH_SHORT).show();
                    }


                });
    }

    public void openTextOutlineColorPalette(View view) {


        new ColorPickerPopup.Builder(this)


                .initialColor(selectedTextOutlineColorFromColorPalette) // Set initial color
                .enableBrightness(true) // Enable brightness slider or not
                .enableAlpha(true) // Enable alpha slider or not
                .okTitle("SELECT")
                .cancelTitle("CANCEL")
                .showIndicator(true)
                .showValue(false)
                .build()
                .show(mRootView, new ColorPickerPopup.ColorPickerObserver() {
                    @Override
                    public void onColorPicked(int selectedColor) {


                        try {

                            PhotoEditor.outLineColor(selectedColor);
                            color_palette.setBackgroundColor(Color.argb(
                                    (selectedColor >> 24) & 0xFF,
                                    (selectedColor >> 16) & 0xFF,
                                    (selectedColor >> 8) & 0xFF,
                                    (selectedColor) & 0xFF));


                            PhotoEditor.update();

                        } catch (Exception e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            color_palette.setBackgroundColor(Color.parseColor("#636161"));
                            e.printStackTrace();
                        }

                        selectedTextOutlineColorFromColorPalette = selectedColor;

                    }


                });
    }

    public void openPhotoEditorInfo(View view) {
        new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_PHOTOEDITOR);
    }


    private class CompressAndSetImage extends AsyncTask<Bitmap, String, Bitmap> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(() -> {

                showProgressDiolog();
                messageProgressDiolog("Processing...");

            });


        }

        @Override
        protected Bitmap doInBackground(Bitmap... bitmaps) {

            Bitmap receivedBitmap = bitmaps[0];

            System.out.println("ORIGINAL SIZE: " +
                    convertToStringRepresentation((long) byteSizeOf(receivedBitmap) / 1024));
            // compressImage(bitmap);
            //Bitmap compressedBitmap=receivedBitmap;
            compressedImageBitmap = getResizedBitmap(receivedBitmap, 1000);
            System.out.println("COMPRESSED SIZE: " +
                    convertToStringRepresentation((long) byteSizeOf(compressedImageBitmap) / 1024));


            return compressedImageBitmap;

        }

        @Override
        protected void onPostExecute(Bitmap compressedBitmap) {
            super.onPostExecute(compressedBitmap);


            if (addingImageLayer) {
                mPhotoEditor.addImage(compressedBitmap);
                addingImageLayer = false;
            } else {
                setPhotoEditorWidthDynamically(compressedBitmap);
                mPhotoEditorView.getSource().setImageBitmap(compressedBitmap);
                compressedRootImageBitmap=compressedImageBitmap;
            }


            runOnUiThread(() -> {

                dismissProgressDiolog();

            });


        }
    }

    private Bitmap compressImage(Bitmap image) {

        System.out.println("ORIGINAL SIZE: " + byteSizeOf(image));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.JPEG, 90, baos);//Compression quality, here 100 means no compression, the storage of compressed data to baos
        int options = 90;
        while (baos.toByteArray().length / 1024 > 400) {  //Loop if compressed picture is greater than 400kb, than to compression
            System.out.println("Compressing Image: baos.toByteArray().length :----------------" + baos.toByteArray().length);
            baos.reset();//Reset baos is empty baos
            image.compress(Bitmap.CompressFormat.JPEG, options, baos);//The compression options%, storing the compressed data to the baos
            options -= 10;//Every time reduced by 10
        }
        ByteArrayInputStream isBm = new ByteArrayInputStream(baos.toByteArray());//The storage of compressed data in the baos to ByteArrayInputStream
        Bitmap bitmap = BitmapFactory.decodeStream(isBm, null, null);//The ByteArrayInputStream data generation
        System.out.println("COMPRESSED SIZE: " + byteSizeOf(bitmap));
        return bitmap;
    }

    public Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    public int byteSizeOf(Bitmap data) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.HONEYCOMB_MR1) {
            return data.getRowBytes() * data.getHeight();
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
            return data.getByteCount();
        } else {
            return data.getAllocationByteCount();
        }
    }

    public String convertToStringRepresentation(final long value) {

        long K = 1024;
        final long M = K * K;
        final long G = M * K;
        final long T = G * K;
        final long[] dividers = new long[]{T, G, M, K, 1};
        final String[] units = new String[]{"TB", "GB", "MB", "KB", "B"};
        if (value < 1)
            return "Empty";
        String result = null;
        for (int i = 0; i < dividers.length; i++) {
            final long divider = dividers[i];
            if (value >= divider) {
                result = format(value, divider, units[i]);
                break;
            }
        }

        if (result == null) {
            result = "Empty";
            System.out.println("Error in convertToStringRepresentation");
        }

        return result;
    }

    private String format(final long value,
                          final long divider,
                          final String unit) {
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;


        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
    }

    private void showSaveDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Save your work before leaving!");
        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                saveImage();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.setNeutralButton("Discard", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.create().show();

    }

    @Override
    public void onFilterSelected(PhotoFilter photoFilter) {
        mPhotoEditor.setFilterEffect(photoFilter);
    }

    @Override
    public void onToolSelected(ToolType toolType) {
        switch (toolType) {
            case BRUSH:
                mPhotoEditor.setBrushDrawingMode(true);
                // mTxtCurrentTool.setText(R.string.label_brush);
                mPhotoEditor.addBrushView();
                mPropertiesBSFragment.show(getSupportFragmentManager(), mPropertiesBSFragment.getTag());
                break;
            case TEXT:
                mPhotoEditor.disableDrawingMode();
                PhotoEditor.isAddNewText=true;
                TextEditorDialogFragment textEditorDialogFragment = TextEditorDialogFragment.show(this);
                textEditorDialogFragment.setOnTextEditorListener(new TextEditorDialogFragment.TextEditor() {
                    @Override
                    public void onDone(String inputText, int colorCode) {
                        final TextStyleBuilder styleBuilder = new TextStyleBuilder();
                        styleBuilder.withTextColor(colorCode);

                        inputText="  "+inputText+"  ";

                        mPhotoEditor.addText(inputText, styleBuilder);
                        //  mTxtCurrentTool.setText(R.string.label_text);
                    }
                });
                break;
            case ERASER:
                mPhotoEditor.brushEraser();
                // mTxtCurrentTool.setText(R.string.label_eraser_mode);
                break;
            case FILTER:
                // mTxtCurrentTool.setText(R.string.label_filter);
                mPhotoEditor.disableDrawingMode();
                showFilter(true);
                break;
            case EMOJI:
                mPhotoEditor.disableDrawingMode();
                mEmojiBSFragment.show(getSupportFragmentManager(), mEmojiBSFragment.getTag());
                break;
            case STICKER:
                mPhotoEditor.disableDrawingMode();
                mStickerBSFragment.show(getSupportFragmentManager(), mStickerBSFragment.getTag());
                break;
        }
    }


    void showFilter(boolean isVisible) {
        mIsFilterVisible = isVisible;
        mConstraintSet.clone(mRootView);

        if (isVisible) {
            mConstraintSet.clear(mRvFilters.getId(), ConstraintSet.START);
            mConstraintSet.connect(mRvFilters.getId(), ConstraintSet.START,
                    ConstraintSet.PARENT_ID, ConstraintSet.START);
            mConstraintSet.connect(mRvFilters.getId(), ConstraintSet.END,
                    ConstraintSet.PARENT_ID, ConstraintSet.END);
        } else {
            mConstraintSet.connect(mRvFilters.getId(), ConstraintSet.START,
                    ConstraintSet.PARENT_ID, ConstraintSet.END);
            mConstraintSet.clear(mRvFilters.getId(), ConstraintSet.END);
        }

        ChangeBounds changeBounds = new ChangeBounds();
        changeBounds.setDuration(350);
        changeBounds.setInterpolator(new AnticipateOvershootInterpolator(1.0f));
        TransitionManager.beginDelayedTransition(mRootView, changeBounds);

        mConstraintSet.applyTo(mRootView);
    }

    @Override
    public void onBackPressed() {
        if (mIsFilterVisible) {
            showFilter(false);
            saveImage.setVisibility(View.VISIBLE);
            pe_close_button.setVisibility(View.GONE);
            undo_redo_tools_SUB_layout.setVisibility(View.VISIBLE);
            // mTxtCurrentTool.setText(R.string.app_name);
        } else if (!mPhotoEditor.isCacheEmpty()) {
            showSaveDialog();
        } else {
            super.onBackPressed();
        }
    }


    public void clickHere() {

        //this.stickerUri=stickerUri;
//        ArrayList<StickerPack> stickerPacks= StickerBook.allStickerPacks;
//
//        DataAdapter dataAdapter = new DataAdapter(stickerPacks, this);
//        customDialog = new CustomListViewDialog(this, dataAdapter,stickerUri);
//
//        customDialog.show();
//        customDialog.setCanceledOnTouchOutside(false);
//        stickerPacks.get(0).
    }


//       availableTextStyles.add("fonts/Bebas-Regular.ttf");
//        availableTextStyles.add("fonts/BRUSHSTP.ttf");
//        availableTextStyles.add("fonts/EuphoriaScript-Regular.otf");
//        availableTextStyles.add("fonts/FFF_Tusj.ttf");
//        availableTextStyles.add("fonts/GreatVibes_Regular.otf");
//        availableTextStyles.add("fonts/KaushanScript-Regular.otf");
//        availableTextStyles.add("fonts/LeagueGothic-Regular.otf");
//        availableTextStyles.add("fonts/SEASRN.ttf");
//        availableTextStyles.add("fonts/SourceSansPro-Regular.otf");
//        availableTextStyles.add("fonts/Exo2-Medium.ttf");


    //
    public void applyCustomText_bebas(View view) {
        PhotoEditor.setCustomText("fonts/Bebas-Regular.ttf");
    }

    public void applyCustomText_sans_pro(View view) {
        PhotoEditor.setCustomText("fonts/SourceSansPro-Regular.otf");
    }

    public void applyCustomText_ChunkFive(View view) {
        PhotoEditor.setCustomText("fonts/ChunkFive-Regular.otf");
    }

    public void applyCustomText_great_vibes(View view) {
        PhotoEditor.setCustomText("fonts/GreatVibes_Regular.otf");
    }

    public void applyCustomText_kaushan(View view) {
        PhotoEditor.setCustomText("fonts/KaushanScript-Regular.otf");
    }

    public void applyCustomText_edo(View view) {
        PhotoEditor.setCustomText("fonts/edo.ttf");
    }

    public void applyCustomText_gothic(View view) {
        PhotoEditor.setCustomText("fonts/LeagueGothic-Regular.otf");
    }

    public void applyCustomText_sea_side(View view) {
        PhotoEditor.setCustomText("fonts/SEASRN.ttf");
    }

    public void applyCustomText_exo(View view) {
        PhotoEditor.setCustomText("fonts/Exo2-Medium.ttf");
    }

    public void applyCustomText_euphoria(View view) {
        PhotoEditor.setCustomText("fonts/EuphoriaScript-Regular.otf");
    }

    public void apply_TV_Allignment(View view) {
        applyAllignment();
    }

    private void applyAllignment() {
        if (allignmentStyle == 1) {
            allignmentStyle++;
            PhotoEditor.setTextAllignment("right");
            allignment_TV.setBackgroundResource(R.drawable.right_align);
        } else if (allignmentStyle == 2) {
            allignmentStyle++;
            PhotoEditor.setTextAllignment("center");
            allignment_TV.setBackgroundResource(R.drawable.center_align);
        } else if (allignmentStyle == 3) {
            allignmentStyle = 1;
            PhotoEditor.setTextAllignment("left");
            allignment_TV.setBackgroundResource(R.drawable.left_align);
        }
    }

    //
//
    public static void hideTextStyle() {
        //textCustomizer.setVisibility(View.GONE);
        outlineCustomizer.setVisibility(View.GONE);

    }

    //
    public static void unHideTextStyle() {
        //textCustomizer.setVisibility(View.VISIBLE);
        outlineCustomizer.setVisibility(View.VISIBLE);

    }


    public void goBack(View view) {
        onBackPressed();
    }

    public void makeSkip(View view) {

        view.setClickable(false);
        view.setEnabled(false);
        view.setVisibility(View.GONE);

        // ClickEffectBouncer.animate(getApplicationContext(),view);

        try {

            if (identifier_data == null) {
                Intent in = new Intent(EditImageActivity.this, StickerPackListActivity.class);
                in.setData(intent_uri);
                startActivity(in);
            } else {
                Intent in = new Intent(EditImageActivity.this, StickerPackDetailsActivity.class);
                in.setData(intent_uri);
                in.putExtra(IDENTIFIER, identifier_data);
                startActivity(in);
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            showSnackbar("Something went wrong! Try again later");
        }


    }

    public void discard(View view) {
        onBackPressed();
    }

    public void saveImage(View view) {
        saveImage();
    }

    public void clearAll(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);
        // Toast.makeText(getApplicationContext(),""+mPhotoEditor.getAddedViews(),Toast.LENGTH_SHORT).show();


        if (intent_uri != null) {
            //mPhotoEditor.deleteAllViewsExceptSticker();

            mPhotoEditor.clearAllViews();
            try {
                setImage();   //disable clearAllViews before this
                mPhotoEditor.addImage(bitmapCroppedImage);
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                Log.d("PE_ERROR_E", e.toString());
            }

        } else {


            alertAndClearAllViews();

        }
        //


    }

    private void alertAndClearAllViews() {

        AlertDialog.Builder builder = new AlertDialog.Builder(EditImageActivity.this);
        builder.setTitle("Revert changes")
                .setMessage("Are you sure, you want to undo all changes?")
                .setCancelable(true)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mPhotoEditor.clearAllViews();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.show();

    }

    public void addPhotoViaCamera(View view) {

        fromCamera_BTN.setVisibility(View.INVISIBLE);

        //camera_avi.show();


        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);


    }

    public void addPhotoViaGallery(View view) {

        fromGallery_BTN.setVisibility(View.INVISIBLE);

        //gallery_avi.show();

        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_REQUEST);
    }

    @SuppressLint("IntentReset")
    public void addImageLayer(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);

//        Intent intent = new Intent();
//        intent.setType("image/*");
//        intent.setAction(Intent.ACTION_GET_CONTENT);
//        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_REQUEST);

        addingImageLayer = true;
        Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        i.setType("image/*");
        startActivityForResult(i, PICK_REQUEST);

    }

    public void closeFilters(View view) {

        //ClickEffectBouncer.animate(getApplicationContext(),view);

        if (mIsFilterVisible) {
            showFilter(false);
        }

        //discard_button.setVisibility(View.VISIBLE);
        saveImage.setVisibility(View.VISIBLE);
        pe_close_button.setVisibility(View.GONE);
        undo_redo_tools_SUB_layout.setVisibility(View.VISIBLE);
    }


    public void showProgressDiolog() {
        progressBarLayout.setVisibility(View.VISIBLE);
    }

    public void dismissProgressDiolog() {
        progressBarLayout.setVisibility(View.GONE);
    }

    public void messageProgressDiolog(String message) {
        progressText.setText(message);
    }

    @Override
    public void onCropSuccess(Uri croppedUri) {
        //cropGalleryAdapter.addImage(croppedUri);

        isCropingForPhotoEditor = false;

        if (croppedUri == null) {
            System.out.println("Received null URI");
        } else {
            System.out.println("Received not null URI");
        }

        Bitmap bitmap = null;
        try {
            bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), croppedUri);
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        setPhotoEditorWidthDynamically(bitmap);
        mPhotoEditorView.getSource().setImageBitmap(bitmap);
        System.out.println("Crop Success!!!!!!!!!!!!!!!!!!!");
        //Toast.makeText(this,"Crop failed",Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCropFailed(Throwable e) {

        isCropingForPhotoEditor = false;

        System.out.println("Crop Failed!!!!!!!!!!!!!!!!!!!");
        Toast.makeText(this, "Crop failed", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isCropingForPhotoEditor = false;
        cropResultReceiver.unregister(this);
    }

    private void setPhotoEditorWidthDynamically(Bitmap bitmap) {

        if(!isPhotoEditorDimensGot){
            RelativeLayout root=(RelativeLayout) findViewById(R.id.root);
            root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    root.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                    float imgWidth=bitmap.getWidth();
                    float imgHeight=bitmap.getHeight();
                    float imgRatio=imgHeight/imgWidth;
                    photoEditorLayoutWidth=root.getMeasuredWidth();
                    photoEditorLayoutHeight=root.getMeasuredHeight();
                    float layoutRatio=photoEditorLayoutHeight/photoEditorLayoutWidth;

                    if(imgRatio>layoutRatio){
                        float resultLayoutWidth=((float)imgWidth*(float)photoEditorLayoutHeight)/(float)imgHeight;
                        System.out.println("imgWidth:"+imgWidth);
                        System.out.println("imgHeight:"+imgHeight);
//                        System.out.println("layoutWidth:"+layoutWidth);
//                        System.out.println("layoutHeight:"+layoutHeight);
                        System.out.println("resultLayoutWidth:"+resultLayoutWidth);
//                        Toast.makeText(getApplicationContext(),"imgWidth:"+imgWidth+" "+"imgHeight:"+imgHeight+" "+"layoutWidth:"+layoutWidth+"layoutHeight:"+layoutHeight+"resultLayoutWidth:"+resultLayoutWidth,Toast.LENGTH_LONG).show();
                        mPhotoEditorView.getLayoutParams().width=(int)resultLayoutWidth;
                    }else{
                        mPhotoEditorView.getLayoutParams().width=(int)photoEditorLayoutWidth;
                    }


                }
            });
            isPhotoEditorDimensGot=true;
        }
        else{
            float imgWidth=bitmap.getWidth();
            float imgHeight=bitmap.getHeight();
            float imgRatio=imgHeight/imgWidth;
            float layoutRatio=photoEditorLayoutHeight/photoEditorLayoutWidth;

            if(imgRatio>layoutRatio){
                float resultLayoutWidth=((float)imgWidth*(float)photoEditorLayoutHeight)/(float)imgHeight;
                System.out.println("imgWidth:"+imgWidth);
                System.out.println("imgHeight:"+imgHeight);
                System.out.println("resultLayoutWidth:"+resultLayoutWidth);
//                Toast.makeText(getApplicationContext(),"imgWidth:"+imgWidth+" "+"imgHeight:"+imgHeight+" "+"layoutWidth:"+layoutWidth+"layoutHeight:"+layoutHeight+"resultLayoutWidth:"+resultLayoutWidth,Toast.LENGTH_LONG).show();
                mPhotoEditorView.getLayoutParams().width=(int)resultLayoutWidth;
            }else{
                mPhotoEditorView.getLayoutParams().width=(int)photoEditorLayoutWidth;
            }

        }

//        mPhotoEditorView.getLayoutParams().width=width;
    }

}
