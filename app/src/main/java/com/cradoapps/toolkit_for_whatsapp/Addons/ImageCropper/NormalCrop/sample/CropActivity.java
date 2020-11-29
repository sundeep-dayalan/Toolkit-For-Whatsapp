package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.FreeHandCrop.FreeHandCropActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.CropIwaView;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample.config.CropViewConfigurator;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.Utils.DoubleClickPreventer;
import com.yarolegovich.mp.MaterialPreferenceScreen;

import me.grantland.widget.AutofitTextView;

public class CropActivity extends AppCompatActivity {

    private static final String EXTRA_URI = "URI";
    private TextView rotateImage, flipHorizontal, flipVertical;
    private TextView freeHandCrop;
    String IDENTIFIER = "IDENTIFIER";
    public static String identifier_data;

    public String identifier_data_1;


    public static Intent callingIntent(Context context, Uri imageUri) {

        Intent intent = new Intent(context, CropActivity.class);
        intent.putExtra(EXTRA_URI, imageUri);
        return intent;
    }

    private CropIwaView cropView;
    private CropViewConfigurator configurator;
    private Uri imageUri;
    TextView headerText, btn_continue;
    Typeface customfont, sans_bold, sans_light, sans_medium;
    AutofitTextView upNextDesc;
    RelativeLayout continue_section;
    TextView skipBtn;

    ProgressDialog progressBar;


    @Override
    protected void onResume() {
        System.out.println("Back to Crop Activity");
        continue_section.setVisibility(View.VISIBLE);
        skipBtn.setVisibility(View.VISIBLE);
        if (progressBar!=null) {
            progressBar.dismiss();
        }
        super.onResume();
    }


    @Override
    @SuppressWarnings("ConstantConditions")
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.crp_activity_crop);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

         progressBar= new ProgressDialog(this);
//        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
//
//        toolbar.setTitle(R.string.title_crop);
//        setSupportActionBar(toolbar);
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        identifier_data = getIntent().getStringExtra(IDENTIFIER);


        imageUri = getIntent().getParcelableExtra(EXTRA_URI);
        cropView = (CropIwaView) findViewById(R.id.crop_view);
        cropView.setImageUri(imageUri);
        MaterialPreferenceScreen cropPrefScreen = (MaterialPreferenceScreen) findViewById(R.id.crop_preference_screen);
        configurator = new CropViewConfigurator(cropView, cropPrefScreen);
        cropPrefScreen.setStorageModule(configurator);
        Log.d("InsideCropActivity", "SyncTest123");
        headerText = findViewById(R.id.header_text);
        customfont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        sans_bold = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        sans_light = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        sans_medium = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        headerText.setTypeface(customfont);
        btn_continue = findViewById(R.id.btn_continue);
        btn_continue.setTypeface(sans_medium);
        upNextDesc = findViewById(R.id.upNextDesc);
        //String desc = "Upnext: " + Constants.STICKER_MAKER_ACTIVITY_LABEL;
        //upNextDesc.setText(desc);

        upNextDesc.setTypeface(sans_light);
        freeHandCrop = findViewById(R.id.free_hand_crop);
        rotateImage = findViewById(R.id.rotate_image);
        flipHorizontal = findViewById(R.id.flip_horizontal);
        flipVertical = findViewById(R.id.flip_vertical);

        continue_section=findViewById(R.id.continue_section);
        skipBtn=findViewById(R.id.skipBtn);
        scaleAnimateView(freeHandCrop);

        freeHandCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ClickEffectBouncer.animate(getApplicationContext(),v);

//                CropIwaResultReceiver cropResultReceiver = new CropIwaResultReceiver();
//                cropResultReceiver.setListener(null);
//                Log.d("FreeHandCrop","Success");
//                Intent intent=new Intent(getApplicationContext(), FreeHandCropActivity.class);
//                intent.putExtra("imgUri", imageUri);
//                Log.d("Intent","Intent");
//                startActivity(intent);

                if (identifier_data == null) {
                    //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
                    Intent in = new Intent(CropActivity.this, FreeHandCropActivity.class);
                    //Log.d("SENDING", " "+uri.getPath());
                    //in.setData(imageUri);
                    in.putExtra("imgUri", imageUri);
                    // in.putExtra("URI", imageUri);
                    startActivity(in);
                } else {
                    Intent in = new Intent(CropActivity.this, FreeHandCropActivity.class);
                    //in.setData(imageUri);
                    // in.putExtra("URI", imageUri);
                    in.putExtra("imgUri", imageUri);
                    in.putExtra(IDENTIFIER, identifier_data);
                    startActivity(in);
                }


            }
        });

        rotateImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(getApplicationContext(),view);
                cropView.RotateBitmap(90);
            }
        });

        flipHorizontal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(getApplicationContext(),view);
                cropView.flipHorizontalBitmap();
            }
        });

        flipVertical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClickEffectBouncer.animate(getApplicationContext(),view);
                cropView.flipVerticalBitmap();
            }
        });
    }

    private void scaleAnimateView(TextView freeHandCrop) {

//        ScaleAnimation scal=new ScaleAnimation(0, 1f, 0, 1f, Animation.RELATIVE_TO_SELF, (float)0.5,Animation.RELATIVE_TO_SELF, (float)0.5);
//        scal.setDuration(2000);
//        scal.setFillAfter(true);
//        freeHandCrop.setAnimation(scal);

        ScaleAnimation scal1 = new ScaleAnimation(1f, 2f, 1f, 2f, Animation.RELATIVE_TO_SELF, (float) 0.5, Animation.RELATIVE_TO_SELF, (float) 0.5);
        scal1.setDuration(500);
        scal1.setFillAfter(true);
        freeHandCrop.setAnimation(scal1);

        ScaleAnimation scal2 = new ScaleAnimation(2f, 1f, 2f, 1f, Animation.RELATIVE_TO_SELF, (float) 0.5, Animation.RELATIVE_TO_SELF, (float) 0.5);
        scal2.setDuration(500);
        scal2.setFillAfter(true);
        freeHandCrop.setAnimation(scal2);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_crop, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.done) {
//            cropView.crop(configurator.getSelectedSaveConfig());
//            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    public void goBack(View view) {
        super.onBackPressed();
    }

    public void continueMethod(View view) {

        progressBar.setCancelable(false);
        progressBar.setMessage("Processing ...");
        progressBar.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progressBar.show();


        continue_section.setVisibility(View.GONE);
        //ClickEffectBouncer.animate(getApplicationContext(),view);
        DoubleClickPreventer.preventTwoClick(view);
//        view.setClickable(false);
//        view.setEnabled(false);
        cropView.crop(configurator.getSelectedSaveConfig());

        // finish();
    }

    public void skip(View view) {

        skipBtn.setVisibility(View.GONE);
//        view.setEnabled(false);
//        view.setClickable(false);
        //DoubleClickPreventer.preventTwoClick(view);

        if (identifier_data == null) {
            //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            Intent in = new Intent(CropActivity.this, EditImageActivity.class);
            //Log.d("SENDING", " "+uri.getPath());
            in.setData(imageUri);
            // in.putExtra("URI", imageUri);
            startActivity(in);
        } else {
            Intent in = new Intent(CropActivity.this, EditImageActivity.class);
            in.setData(imageUri);
            // in.putExtra("URI", imageUri);
            in.putExtra(IDENTIFIER, identifier_data);
            startActivity(in);
        }

    }
}
