package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.FreeHandCrop;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import com.alexvasilkov.gestures.views.interfaces.GestureView;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.BitmapTransform;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

import belka.us.androidtoggleswitch.widgets.ToggleSwitch;
import me.grantland.widget.AutofitTextView;

public class FreeHandCropAdjust extends AppCompatActivity {
    private Bitmap mBitmap;
    private SomeView mSomeView;
    private Uri imageUri;
    ToggleButton toggleButton1;
    private GestureView gestureView;
    public boolean isAdd = true;
    private static final float MAX_ZOOM = 4F;
    public Boolean isZoom = false;
    String IDENTIFIER = "IDENTIFIER";
    public String identifier_data;
    TextView headerText, Brush_info, add, remove, brush_size;
    Typeface customFont, sans, sans_medium;
    ToggleSwitch toggle;
    AutofitTextView upNextDesc;
    RelativeLayout continue_section;
    TextView btn_continue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.crp_activity_free_hand_crop_adjust);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        FreeHandCropAdjustView freeHandCropAdjustView = (FreeHandCropAdjustView) findViewById(R.id.adjust_view);
        gestureView = findViewById(R.id.gestureView);

        identifier_data = getIntent().getStringExtra(IDENTIFIER);
        headerText = findViewById(R.id.header_text);
        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        sans = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        sans_medium = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        headerText.setTypeface(customFont);
        Brush_info = findViewById(R.id.Brush_info);
        Brush_info.setTypeface(sans);
        add = findViewById(R.id.add);
        remove = findViewById(R.id.remove);
        brush_size = findViewById(R.id.brush_size);
        upNextDesc = findViewById(R.id.upNextDesc);
        upNextDesc.setTypeface(sans);
        continue_section = findViewById(R.id.continue_section);
        btn_continue = findViewById(R.id.btn_continue);
        btn_continue.setTypeface(sans_medium);

        toggle = findViewById(R.id.toggle);

        toggle.setOnToggleSwitchChangeListener(new ToggleSwitch.OnToggleSwitchChangeListener() {
            @Override
            public void onToggleSwitchChangeListener(int position, boolean isChecked) {

                //Toast.makeText(getApplicationContext(),""+position,Toast.LENGTH_SHORT).show();

                //   isZoom=!isZoom;
                if (position == 1) {   //inZoom
                    activateGestureView();
                    isZoom = true;

//                    add.setVisibility(View.INVISIBLE);
//                    remove.setVisibility(View.INVISIBLE);


                } else {
                    deactivateGestureView();
                    isZoom = false;

//                    add.setVisibility(View.VISIBLE);
//                    remove.setVisibility(View.VISIBLE);

                }
            }
        });


        continue_section.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ClickEffectBouncer.animate(getApplicationContext(),view);
                view.setClickable(false);
                saveImageAndPassToIntent();
            }
        });


        SeekBar seekbar = findViewById(R.id.seekBar);
        seekbar.setMax(50);
        seekbar.setProgress(25);
        seekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                freeHandCropAdjustView.setBrushSize(i);
//                Brush_info.setText(i+"");

//                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
//                params.weight = 1.0f;
//                params.gravity = Gravity.CENTER_VERTICAL;
//                brush_size.setLayoutParams(params);


                //setMargins(brush_size,0,51-i,0,0);


                brush_size.setLayoutParams(new LinearLayout.LayoutParams(i * 3, i * 3));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });


        deactivateGestureView();
    }

    private void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();

            final float scale = getBaseContext().getResources().getDisplayMetrics().density;
            // convert the DP into pixel
            int l = (int) (left * scale + 0.5f);
            int r = (int) (right * scale + 0.5f);
            int t = (int) (top * scale + 0.5f);
            int b = (int) (bottom * scale + 0.5f);

            p.setMargins(l, t, r, b);
            view.requestLayout();
        }
    }

    void saveImageAndPassToIntent() {
        Bitmap background = FreeHandCropAdjustView.backgroundBitmap;
        Bitmap originalBitmap = FreeHandCropActivity.fullBitmap;
        Bitmap originalBitmapMutable = Bitmap.createBitmap(originalBitmap.getWidth() + (int) FreeHandCropActivity.bitmapLeftAdjustTemp, originalBitmap.getHeight() + (int) FreeHandCropActivity.bitmapTopAdjustTemp, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(originalBitmapMutable);
//        Paint p1=new Paint();

        canvas.drawBitmap(originalBitmap, FreeHandCropActivity.bitmapLeftAdjustTemp, FreeHandCropActivity.bitmapTopAdjustTemp, new Paint());
        Paint paint = new Paint();
        Canvas backgroundCanvas = new Canvas();
        backgroundCanvas.setBitmap(background);
        Paint paintBackground = new Paint();
        paintBackground.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        backgroundCanvas.drawBitmap(background, 0, 0, paintBackground);
        backgroundCanvas.drawBitmap(background, 0, 0, paintBackground);
        backgroundCanvas.drawBitmap(background, 0, 0, paintBackground);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        canvas.drawBitmap(background, 0, 0, paint);

        Bitmap clippedBitmap = BitmapTransform.trim(originalBitmapMutable);

        // Uri uri=getImageUri(getApplicationContext(),clippedBitmap);
//        Intent intent = new Intent(getApplicationContext(), CropResultReceiver.class);
//        intent.putExtra("CroppedUri", uri);
////        Log.d("Intent","Intent");
//        startActivity(intent);
//        CutOut.activity()
//                .src(uri)
//                .bordered()
//                .noCrop()
//                .start(this);

        makeIntentToEditor(clippedBitmap);


    }

    public void makeIntentToEditor(Bitmap croppedBitmap) {

        File dir = new File(Constants.FREEHANDCROP_OUTPUT_TEMP);
        if (!dir.exists()) {
            dir.mkdir();
        }

        File file = null;
        try {
            file = new File(Constants.FREEHANDCROP_OUTPUT_TEMP + "DUMMY_ADJUST.png");
            FileOutputStream out = new FileOutputStream(file);
            croppedBitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
        } catch (Exception e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
        }


        if (identifier_data == null) {
            //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            Intent in = new Intent(FreeHandCropAdjust.this, EditImageActivity.class);
            //Log.d("SENDING", " "+uri.getPath());
            in.setData(Uri.fromFile(file));
            // in.putExtra("URI", imageUri);
            startActivity(in);
        } else {
            Intent in = new Intent(FreeHandCropAdjust.this, EditImageActivity.class);
            in.setData(Uri.fromFile(file));
            // in.putExtra("URI", imageUri);
            in.putExtra(IDENTIFIER, identifier_data);
            startActivity(in);
        }

        // file.delete();   delete this folder in sticker list and details method name = deleteTempDataOfFreeHandCrop


    }


    public Uri getImageUri(Context inContext, Bitmap inImage) {
//        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        String root = Environment.getExternalStorageDirectory().getPath();
        String fname = "Image4.png";
        File file = new File(root, fname);
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(file);
        } catch (FileNotFoundException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
//        mBitmap.setHasAlpha(true);

        inImage.compress(Bitmap.CompressFormat.PNG, 100, out);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    private void activateGestureView() {
        gestureView.getController().getSettings()
                .setMaxZoom(MAX_ZOOM)
                .setDoubleTapZoom(-1f) // Falls back to max zoom level
                .setPanEnabled(true)
                .setZoomEnabled(true)
                .setDoubleTapEnabled(true)
                .setOverscrollDistance(0f, 0f)
                .setOverzoomFactor(2f);
    }

    private void deactivateGestureView() {
        gestureView.getController().getSettings()
                .setPanEnabled(false)
                .setZoomEnabled(false)
                .setDoubleTapEnabled(false);
    }


    public void goBack(View view) {
        super.onBackPressed();
    }

    public void add(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);
        add.setBackgroundResource(R.drawable.adjust_add);
        remove.setBackgroundResource(R.drawable.adjust_remove_false);
        isAdd = true;
    }

    public void remove(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);

        add.setBackgroundResource(R.drawable.adjust_add_false);
        remove.setBackgroundResource(R.drawable.adjust_remove);
        isAdd = false;
    }
}

