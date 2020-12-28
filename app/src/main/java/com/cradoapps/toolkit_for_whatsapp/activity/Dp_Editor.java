package com.cradoapps.toolkit_for_whatsapp.activity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.os.Bundle;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.balysv.materialripple.MaterialRippleLayout;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.CropIwaView;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image.CropIwaResultReceiver;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample.config.CropViewConfigurator;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.BrowserHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.RecentGalleryRefresher;
import com.otaliastudios.zoom.ZoomLayout;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.wang.avi.AVLoadingIndicatorView;
import com.yarolegovich.mp.MaterialPreferenceScreen;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URISyntaxException;

//import io.alterac.blurkit.BlurLayout;
import me.grantland.widget.AutofitTextView;
import top.defaults.colorpicker.ColorPickerPopup;

public class Dp_Editor extends AppCompatActivity  implements   CropIwaResultReceiver.Listener{
    private static final String TEMP_PHOTO_FILE = "rado.jpg";
    private static final int REQ_CODE_PICK_IMAGE = 2;
    private final int RESULT_CROP = 400;
    ImageView imageView, bg_image;
    SeekBar seekBarFont, seekbar_margin_size, seekbar_margin_color, seekbar_background_color;
    AVLoadingIndicatorView avi;
    TextView uploadVideo, circle_indication;
    MaterialRippleLayout uploadVideoRipple;
    RelativeLayout editArea;
    RelativeLayout.LayoutParams lp;
    RelativeLayout margin_layout;
    String[] styles;
    int number_Of_Styles = 0;
    int applied_style = 0;
    ImageView blurLayout;
    Uri Image_uri = null;
    String Image_path = null;
    ZoomLayout zoomLayout;
    ImageView overLay_Frame;
    TextView background_color_TV, margin_color_TV, margin_TV;
    Typeface customFont, customFont_B, customFont_M, customFont_R;
    Boolean isUploaded = false;
    RelativeLayout editor;
    TextView header_text, info_bg, save_TV;
    RelativeLayout btn_save;
    TextView dp_editor_info_tv, styles_TV;
    AutofitTextView info_head;

    TextView style_blur, style_solid_bg, style_love, style_scrub, style_birthday, style_fame, style_holy, style_black, style_dark, style_tint;
    float initialZoom, initialX, initialY;

    boolean isStyleApplied = false;
    String currentlyAppliedStyle = "";
    int initialMarginColor=15394791;
    int initialBackgroundColor=15394791;
    TextView marginSizeText;

    TextView infoIcon;
    public static boolean isCropingForDpEditor=false;
    private CropIwaResultReceiver cropResultReceiver;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dp_editor);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        marginSizeText=findViewById(R.id.marginSizeText);
        imageView = findViewById(R.id.imageView);
        //imageView.setImageResource(R.drawable.logo);
//        lp= (RelativeLayout.LayoutParams) imageView
//                .getLayoutParams();

        avi = findViewById(R.id.avi);
        avi.show();
        uploadVideo = findViewById(R.id.uploadVideo);
        uploadVideoRipple=findViewById(R.id.uploadVideoRipple);
        editArea = findViewById(R.id.editArea);
        circle_indication = findViewById(R.id.circle_indication);
        seekbar_margin_size = findViewById(R.id.seekbar_margin_size);
//        seekbar_margin_color = findViewById(R.id.seekbar_margin_color);
//        seekbar_background_color = findViewById(R.id.seekbar_background_color);
        margin_layout = findViewById(R.id.margin_layout);
        blurLayout = findViewById(R.id.blurLayout);
        bg_image = findViewById(R.id.bg_image);
        zoomLayout = findViewById(R.id.ZoomLayout);
        overLay_Frame = findViewById(R.id.overLay_Frame);
        background_color_TV = findViewById(R.id.background_color_TV);
        margin_color_TV = findViewById(R.id.margin_color_TV);
        margin_TV = findViewById(R.id.margin_TV);
        editor = findViewById(R.id.editor);
        // editor.setVisibility(View.GONE);
        header_text = findViewById(R.id.header_text);
        info_bg = findViewById(R.id.info_bg);


        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        uploadVideo.setTypeface(customFont_M);
        background_color_TV.setTypeface(customFont_R);
        margin_TV.setTypeface(customFont_R);
        margin_color_TV.setTypeface(customFont_R);
        header_text.setTypeface(customFont);

        save_TV = findViewById(R.id.save_TV);
        save_TV.setTypeface(customFont_R);
        btn_save = findViewById(R.id.btn_save);
        btn_save.setVisibility(View.GONE);
        infoIcon=findViewById(R.id.infoIcon);
        infoIcon.setVisibility(View.VISIBLE);

        dp_editor_info_tv = findViewById(R.id.dp_editor_info_tv);
        dp_editor_info_tv.setTypeface(customFont_R);
        styles_TV = findViewById(R.id.styles_TV);
        styles_TV.setTypeface(customFont_R);

        style_blur = findViewById(R.id.style_blur);
        style_blur.setTypeface(customFont_B);
        style_solid_bg = findViewById(R.id.style_solid_bg);
        style_solid_bg.setTypeface(customFont_B);
        info_head = findViewById(R.id.info_head);
        info_head.setTypeface(customFont_B);

        style_love = findViewById(R.id.style_love);
        style_love.setTypeface(customFont_B);

        style_scrub = findViewById(R.id.scrub_love);
        style_scrub.setTypeface(customFont_B);

        style_birthday = findViewById(R.id.style_birthday);
        style_birthday.setTypeface(customFont_B);

        style_birthday = findViewById(R.id.style_birthday);
        style_birthday.setTypeface(customFont_B);

        style_fame = findViewById(R.id.style_fame);
        style_fame.setTypeface(customFont_B);

        style_holy = findViewById(R.id.style_holy);
        style_holy.setTypeface(customFont_B);

        style_black = findViewById(R.id.style_black);
        style_black.setTypeface(customFont_B);

        style_dark = findViewById(R.id.style_dark);
        style_dark.setTypeface(customFont_B);

        style_tint = findViewById(R.id.style_tint);
        style_tint.setTypeface(customFont_B);


        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 800, 0);
        anim1.setDuration(300);
        avi.setAnimation(anim1);

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 800, 0);
        anim2.setDuration(300);
        uploadVideoRipple.setAnimation(anim2);


        styles = new String[]{"BLUR", "SOLID_BG", "RADO", "OVAL", "RUGGED", "MY_LIFE", "ETHINIC", "HEART", "AAPNA", "FLOWER"};
        number_Of_Styles = styles.length;


        seekbar_margin_size.setMin(0);
        seekbar_margin_size.setMax(200);


        seekbar_margin_size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

                RelativeLayout.LayoutParams relativeParams = (RelativeLayout.LayoutParams) margin_layout.getLayoutParams();
                relativeParams.setMargins(i, i, i, i);  // left, top, right, bottom
                margin_layout.setLayoutParams(relativeParams);
                marginSizeText.setText(String.valueOf(i/10));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        cropResultReceiver = new CropIwaResultReceiver();
        cropResultReceiver.setListener(this);
        cropResultReceiver.register(this);

    }

    public void setMarginColor(View view){
        new ColorPickerPopup.Builder(this)

                .initialColor(initialMarginColor) // Set initial color
                .enableBrightness(true) // Enable brightness slider or not
                .enableAlpha(false) // Enable alpha slider or not
                .okTitle("SELECT")
                .cancelTitle("CANCEL")
                .showIndicator(true)
                .showValue(false)
                .build()
                .show(view, new ColorPickerPopup.ColorPickerObserver() {
                    @Override
                    public void onColorPicked(int selectedColor) {


                        try {
                            editArea.setBackgroundColor(Color.argb(
                                    (selectedColor >> 24) & 0xFF,
                                    (selectedColor >> 16) & 0xFF,
                                    (selectedColor >> 8) & 0xFF,
                                    (selectedColor) & 0xFF
                            ));

//                            margin_layout.setBackgroundColor(Color.argb(255, r, g, b));
                        } catch (Exception e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            editArea.setBackgroundColor(Color.parseColor("#636161"));
                            e.printStackTrace();
                        }

                        TextView marginColorTextView=(TextView)findViewById(R.id.marginColor);
                        marginColorTextView.setBackgroundColor(selectedColor);
                        initialMarginColor=selectedColor;
//                        selectedStickerOutlineColorFromColorPalette = selectedColor;
//                        StickerOutline_r= (selectedColor >> 16) & 0xFF;
//                        StickerOutline_g = (selectedColor >> 8) & 0xFF;
//                        StickerOutline_b = (selectedColor) & 0xFF;
//                        StickerOutline_a = (selectedColor >> 24) & 0xFF;

                        //Toast.makeText(getApplicationContext(),"Color: "+ String.format("#%06X", (0xFFFFFF & selectedColor)),Toast.LENGTH_SHORT).show();
                    }


                });
    }


    public void setBackgroundColor(View view){
        new ColorPickerPopup.Builder(this)

                .initialColor(initialBackgroundColor) // Set initial color
                .enableBrightness(true) // Enable brightness slider or not
                .enableAlpha(false) // Enable alpha slider or not
                .okTitle("SELECT")
                .cancelTitle("CANCEL")
                .showIndicator(true)
                .showValue(false)
                .build()
                .show(view, new ColorPickerPopup.ColorPickerObserver() {
                    @Override
                    public void onColorPicked(int selectedColor) {

                        System.out.println("Selected bg color: "+selectedColor );

                        try {
                            margin_layout.setBackgroundColor(Color.argb(
                                    (selectedColor >> 24) & 0xFF,
                                    (selectedColor >> 16) & 0xFF,
                                    (selectedColor >> 8) & 0xFF,
                                    (selectedColor) & 0xFF
                            ));

//                            margin_layout.setBackgroundColor(Color.argb(255, r, g, b));
                        } catch (Exception e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            margin_layout.setBackgroundColor(Color.parseColor("#636161"));
                            e.printStackTrace();
                        }

                        TextView backgroundColorTextView=(TextView)findViewById(R.id.backgroundColor);
                        backgroundColorTextView.setBackgroundColor(selectedColor);
                        initialBackgroundColor=selectedColor;
//                        selectedStickerOutlineColorFromColorPalette = selectedColor;
//                        StickerOutline_r= (selectedColor >> 16) & 0xFF;
//                        StickerOutline_g = (selectedColor >> 8) & 0xFF;
//                        StickerOutline_b = (selectedColor) & 0xFF;
//                        StickerOutline_a = (selectedColor >> 24) & 0xFF;

                        //Toast.makeText(getApplicationContext(),"Color: "+ String.format("#%06X", (0xFFFFFF & selectedColor)),Toast.LENGTH_SHORT).show();
                    }


                });
    }


    @SuppressLint("IntentReset")
    public void pick(View view) throws IOException {

        if (isUploaded) {
            saveDP();
            //info_bg.setBackgroundResource(R.drawable.success_bg);
            //info_bg.setVisibility(View.VISIBLE);
            uploadVideo.setVisibility(View.GONE);
            editor.setVisibility(View.GONE);
            avi.hide();

        } else {
            uploadVideo.setVisibility(View.INVISIBLE);

            Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            i.setType("image/*");
            // i.putExtra("crop", "true");
            startActivityForResult(i, REQ_CODE_PICK_IMAGE);
        }


    }

    private Uri getTempUri() {
        return Uri.fromFile(getTempFile());
    }

    private File getTempFile() {
        if (isSDCARDMounted()) {

            File f = new File(Environment.getExternalStorageDirectory(), TEMP_PHOTO_FILE);
            try {
                f.createNewFile();
            } catch (IOException e) {

            }
            return f;
        } else {
            return null;
        }
    }

    private boolean isSDCARDMounted() {
        String status = Environment.getExternalStorageState();
        if (status.equals(Environment.MEDIA_MOUNTED))
            return true;
        return false;
    }


    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent imageReturnedIntent) {
        super.onActivityResult(requestCode, resultCode, imageReturnedIntent);
        Log.d("CALLED", "result code " + resultCode);

        switch (requestCode) {
            case REQ_CODE_PICK_IMAGE:
                if (resultCode == RESULT_OK && imageReturnedIntent.getData() != null) {
                    if (imageReturnedIntent != null) {

                        Image_uri = imageReturnedIntent.getData();
                        System.out.println("DATA" + Image_uri.getPath().toString());

                        Bitmap bitmap = null;
                        try {
                            bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), Image_uri);
                        } catch (IOException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            e.printStackTrace();
                        }

                        try {
                            Image_path = getFullPath(this, Image_uri);
                        } catch (URISyntaxException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            e.printStackTrace();
                        }

                        //uploadVideo.setVisibility(View.VISIBLE);
                        uploadVideo.setVisibility(View.GONE);
                        avi.setVisibility(View.GONE);

                        imageView.setImageBitmap(bitmap);
                        Bitmap a=blur(getApplicationContext(),bitmap,0.1f,15f);
                        blurLayout.setImageBitmap(a);

                        editor.setVisibility(View.VISIBLE);
                        //uploadVideo.setBackgroundResource(R.drawable.dp_save_button);
                        btn_save.setVisibility(View.VISIBLE);
                        infoIcon.setVisibility(View.GONE);
                        isUploaded = true;
                        info_bg.setVisibility(View.GONE);

                        info_head.setVisibility(View.GONE);


                    } else {
                        System.out.println("Empty Data ");

                    }
                } else {
                    uploadVideo.setVisibility(View.VISIBLE);
                }
        }
    }


    public static String getFullPath(Context context, Uri uri) throws URISyntaxException {
        final boolean needToCheckUri = Build.VERSION.SDK_INT >= 19;
        String selection = null;
        String[] selectionArgs = null;

        if (needToCheckUri && DocumentsContract.isDocumentUri(context.getApplicationContext(), uri)) {
            if (isExternalStorageDocument(uri)) {
                final String docId = DocumentsContract.getDocumentId(uri);
                final String[] split = docId.split(":");
                return Environment.getExternalStorageDirectory() + "/" + split[1];
            } else if (isDownloadsDocument(uri)) {
                final String id = DocumentsContract.getDocumentId(uri);
                uri = ContentUris.withAppendedId(
                        Uri.parse("content://downloads/public_downloads"), Long.valueOf(id));
            } else if (isMediaDocument(uri)) {
                final String docId = DocumentsContract.getDocumentId(uri);
                final String[] split = docId.split(":");
                final String type = split[0];
                if ("image".equals(type)) {
                    uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                } else if ("video".equals(type)) {
                    uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                } else if ("audio".equals(type)) {
                    uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                }
                selection = "_id=?";
                selectionArgs = new String[]{split[1]};
            }
        }
        if ("content".equalsIgnoreCase(uri.getScheme())) {
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = null;
            try {
                cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                if (cursor.moveToFirst()) {
                    return cursor.getString(column_index);
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            }
        } else if ("file".equalsIgnoreCase(uri.getScheme())) {
            return uri.getPath();
        }
        return null;
    }


    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is ExternalStorageProvider.
     */
    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is DownloadsProvider.
     */
    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is MediaProvider.
     */
    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    public void alignLeft(View view) {

        lp.removeRule(RelativeLayout.CENTER_HORIZONTAL);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);

        lp.addRule(RelativeLayout.CENTER_VERTICAL);
        lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);

        imageView.setLayoutParams(lp);
    }

    public void alignRight(View view) {

        lp.removeRule(RelativeLayout.CENTER_HORIZONTAL);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_LEFT);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);

        lp.addRule(RelativeLayout.CENTER_VERTICAL);
        lp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);

        imageView.setLayoutParams(lp);
    }

    public void alignDown(View view) {

        lp.removeRule(RelativeLayout.CENTER_VERTICAL);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_LEFT);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);

        lp.addRule(RelativeLayout.CENTER_HORIZONTAL);
        lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);

        imageView.setLayoutParams(lp);
    }

    public void alignUp(View view) {

        lp.removeRule(RelativeLayout.CENTER_VERTICAL);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_LEFT);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        lp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM);

        lp.addRule(RelativeLayout.CENTER_HORIZONTAL);

        lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);

        imageView.setLayoutParams(lp);
    }

    public void saveDP() throws IOException {

        try {
            circle_indication.setVisibility(View.GONE);
            Bitmap bitmap = null;
            editArea.setDrawingCacheEnabled(true);

            editArea.buildDrawingCache();

            bitmap = editArea.getDrawingCache();


            // Bitmap bitmap = Bitmap.createBitmap(root_layout.getWidth(), root_layout.getHeight(), Bitmap.Config.ARGB_8888);
            //  Bitmap bitmap = Bitmap.createBitmap(root_layout.getDrawingCache());
//        Canvas canvas = new Canvas(bitmap);
//        root_layout.draw(canvas);

            File tempDir = Environment.getExternalStorageDirectory();
            tempDir = new File(Constants.DP_EDITOR_FILES_PATH);
            if (tempDir.exists()) {

            } else {
                tempDir.mkdir();
            }

            File tempFile = new File(tempDir, Constants.DP_EDITOR_FILES_FILENAME_PREFIX + System.currentTimeMillis() + Constants.DP_EDITOR_FILES_FILEEXTENSION);

            System.out.println("Saving DP");

            //File tempFile = File.createTempFile("MyAwesomeDP", ".jpg", tempDir);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
            byte[] bitmapData = bytes.toByteArray();

            //write the bytes in file
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(bitmapData);
            fos.flush();
            fos.close();

            System.out.println("DP save successfull\n" + tempFile.getAbsolutePath());

            ///storage/emulated/0/Rado/DP Editor/MyAwesomeDP_1598882568211.jpg
            ///storage/emulated/0/Rado/DP Editor/MyAwesomeDP_1598882568211.jpg
            try {
                new RecentGalleryRefresher().addToRecents(this, tempFile);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


            Intent in = new Intent(Dp_Editor.this, ViewFiles_GridView.class);
            in.putExtra("title", "DP Editor");
            in.putExtra("go_back", true);
            in.putExtra("path", Constants.DP_EDITOR_FILES_PATH);
            startActivity(in);
/*
            Uri uri = Uri.fromFile(tempFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Star App");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            startActivity(Intent.createChooser(shareIntent, "hello hello"));*/
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Log.d("SCREEN", "ScreenShot: " + e);

        }

    }






    public void goBack(View view) {
        super.onBackPressed();
    }

    public void saveImage(View view) {

        try {
            saveDP();
            //info_bg.setBackgroundResource(R.drawable.success_bg);
            //info_bg.setVisibility(View.VISIBLE);
            uploadVideo.setVisibility(View.GONE);
            editor.setVisibility(View.GONE);
            avi.hide();
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
    }


    public void apply_blur_style() {


        if (isStyleApplied && currentlyAppliedStyle.equals(style_blur.getText().toString())) {
            isStyleApplied = false;
            resetStyles();

        } else {

            isStyleApplied = true;

            try {
                String zoom = "0.8";
                zoomLayout.zoomTo(Float.parseFloat(zoom), true);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            currentlyAppliedStyle = style_blur.getText().toString();

            overLay_Frame.setVisibility(View.GONE);
            bg_image.setVisibility(View.VISIBLE);
            bg_image.setImageURI(Image_uri);
            blurLayout.setVisibility(View.VISIBLE);
        }


    }

    public void apply_solid_bg_style() {


        if (isStyleApplied && currentlyAppliedStyle.equals(style_solid_bg.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {
            isStyleApplied = true;
            try {
                String zoom = "0.8";
                zoomLayout.zoomTo(Float.parseFloat(zoom), true);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            currentlyAppliedStyle = style_solid_bg.getText().toString();


            overLay_Frame.setVisibility(View.GONE);
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }


    }

    private void resetStyles() {

        try {
            String zoom = "0.8";
            zoomLayout.zoomTo(Float.parseFloat(zoom), true);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        overLay_Frame.setVisibility(View.GONE);
        bg_image.setVisibility(View.GONE);
        blurLayout.setVisibility(View.GONE);
    }

    public void applyBlurStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);

       /* if(isStyleApplied)
        {
            isStyleApplied=false;
               resetStyles();
        }else {
            isStyleApplied=true;
        }*/
        apply_blur_style();
    }

    public void applySolidBg(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_solid_bg_style();
    }

    public void applyFameStyle(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_fame_style();

    }

    private void apply_fame_style() {


        if (isStyleApplied && currentlyAppliedStyle.equals(style_fame.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_fame.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_fame_overlay); //~70 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }


    }

    public void applyBirthdayStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_birthday_style();
    }

    private void apply_birthday_style() {


        if (isStyleApplied && currentlyAppliedStyle.equals(style_birthday.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_birthday.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_birthday_overlay);  //190 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }


    }

    public void applyLoveStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_love_style();
    }

    private void apply_love_style() {


        if (isStyleApplied && currentlyAppliedStyle.equals(style_love.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_love.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_love_overlay);  //290 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }


    }

    public void applyScrubStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_scrub_style();
    }

    private void apply_scrub_style() {


        if (isStyleApplied && currentlyAppliedStyle.equals(style_scrub.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_scrub.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_scrub_overlay);  //~90 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }

    }

    public void applyHolyStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_holy_style();
    }

    private void apply_holy_style() {
        if (isStyleApplied && currentlyAppliedStyle.equals(style_holy.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_holy.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_holy_overlay);  //~101 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }
    }

    public void applyBlackStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_black_style();
    }

    private void apply_black_style() {
        if (isStyleApplied && currentlyAppliedStyle.equals(style_black.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_black.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_blacky_overlay);  //~78 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }
    }

    public void applyDarkStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_dark_style();
    }

    private void apply_dark_style() {
        if (isStyleApplied && currentlyAppliedStyle.equals(style_dark.getText().toString())) {
            isStyleApplied = false;
            resetStyles();
        } else {

            currentlyAppliedStyle = style_dark.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_dark_overlay);  //~176 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }
    }

    public void applyTintStyle(View view) {
        ClickEffectBouncer.animate(getApplicationContext(),view);
        apply_tint_style();
    }

    private void apply_tint_style() {

        if (isStyleApplied && currentlyAppliedStyle.equals(style_tint.getText().toString())) {
            isStyleApplied = false;
            resetStyles();

        } else {

            currentlyAppliedStyle = style_tint.getText().toString();

            isStyleApplied = true;
            overLay_Frame.setVisibility(View.VISIBLE);
            overLay_Frame.setImageResource(R.drawable.style_tint_overlay);  //~176 KB
            bg_image.setVisibility(View.GONE);
            blurLayout.setVisibility(View.GONE);
        }
    }

    public static Bitmap blur(Context context, Bitmap image,float BITMAP_SCALE,float BLUR_RADIUS) {
        int width = Math.round(image.getWidth() * BITMAP_SCALE);
        int height = Math.round(image.getHeight() * BITMAP_SCALE);

        Bitmap inputBitmap = Bitmap.createScaledBitmap(image, width, height, false);
        Bitmap outputBitmap = Bitmap.createBitmap(inputBitmap);

        RenderScript rs = RenderScript.create(context);
        ScriptIntrinsicBlur theIntrinsic = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs));
        Allocation tmpIn = Allocation.createFromBitmap(rs, inputBitmap);
        Allocation tmpOut = Allocation.createFromBitmap(rs, outputBitmap);
        theIntrinsic.setRadius(BLUR_RADIUS);
        theIntrinsic.setInput(tmpIn);
        theIntrinsic.forEach(tmpOut);
        tmpOut.copyTo(outputBitmap);

        return outputBitmap;
    }

    public void openDpEditorInfo(View view) {
        new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_DP_EDITOR);
    }

    public void openCropTools(View view) {


        ClickEffectBouncer.animate(getApplicationContext(),view);

        isCropingForDpEditor = true;

        cropResultReceiver.setListener(this);

        System.out.println("Crop Clicked");
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Light_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.pe_crop_custom_dialog);
        CropIwaView cropView = (CropIwaView) dialog.findViewById(R.id.crop_view);
        MaterialPreferenceScreen cropPrefScreen = (MaterialPreferenceScreen) dialog.findViewById(R.id.crop_options);
        CropViewConfigurator configurator = new CropViewConfigurator(cropView, cropPrefScreen);
        cropPrefScreen.setStorageModule(configurator);
        cropView.setImageUri(Image_uri);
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


    @Override
    public void onCropSuccess(Uri croppedUri) {

        isCropingForDpEditor=false;
        if (croppedUri!=null) {
            imageView.setImageURI(croppedUri);
            System.out.println("Crop success!");
        }
    }

    @Override
    public void onCropFailed(Throwable e) {
        isCropingForDpEditor=false;
        System.out.println("Crop Failed!!!!!!!!!!!!!!!!!!!");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isCropingForDpEditor = false;
        cropResultReceiver.unregister(this);
    }
}