package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.DialogOnDeniedPermissionListener;
import com.karumi.dexter.listener.single.PermissionListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.constants.GlobalConstant;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.repositry.DataObjectRepositry;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.tables.Downloads;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.ToastUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.ViewFiles_GridView;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

public class ViewProfileActivity extends BaseActivity {
    private String TAG= ViewProfileActivity.class.getName();
    private PhotoView imageView;
    private TextView save, share,downloads;
    private Bitmap bitmap;
    private LinearLayout buttons;
    private TextView back;
    private DataObjectRepositry dataObjectRepositry;
    private String username = "", userId = "";
    private AdView adView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_view_profile);
        dataObjectRepositry = DataObjectRepositry.dataObjectRepositry;

        imageView = findViewById(R.id.main_imageview);
        downloads = findViewById(R.id.downloads);
        save = findViewById(R.id.button_save);
        share = findViewById(R.id.button_share);
        buttons = findViewById(R.id.button_options);
        back = findViewById(R.id.back);

        save.setVisibility(View.VISIBLE);



        try {
            bitmap = BitmapFactory.decodeStream(ViewProfileActivity.this.openFileInput("myImage"));
            Glide.with(this).load(bitmap).into(imageView);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        if (getIntent() != null) {
            userId = getIntent().getStringExtra("user_id");
            username = getIntent().getStringExtra("username");

        }

        back.setOnClickListener(v -> {

            onBackPressed();

        });

        downloads.setOnClickListener(v->{
            Intent in=new Intent(ViewProfileActivity.this, ViewFiles_GridView.class);
            in.putExtra("title","PROFILE PICTURES");
            in.putExtra("path",Constants.INSTA_DOWNLOADS_PROPIC_FILES_PATH);
            startActivity(in);
        });

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (buttons.isShown())
                    buttons.setVisibility(View.GONE);
                else
                    buttons.setVisibility(View.VISIBLE);
            }
        });


        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Dexter.withActivity(ViewProfileActivity.this)
                        .withPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        .withListener(new PermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
//                                delete.setVisibility(View.VISIBLE);
                                saveImage(bitmap);
                            }

                            @Override
                            public void onPermissionDenied(PermissionDeniedResponse response) {
                                PermissionListener dialogPermissionListener = DialogOnDeniedPermissionListener.Builder
                                        .withContext(ViewProfileActivity.this)
                                        .withTitle("Storage permission")
                                        .withMessage("Storage permission is needed to save Profile Picture")
                                        .withButtonText(android.R.string.ok)
                                        .build();
                            }

                            @Override
                            public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                                token.continuePermissionRequest();
                            }
                        }).check();
            }
        });

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String bitmapPath = MediaStore.Images.Media.insertImage(getContentResolver(), bitmap, "title", null);
                if (bitmapPath != null) {
                    Uri bitmapUri = Uri.parse(bitmapPath);

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("image/png");
                    intent.putExtra(Intent.EXTRA_STREAM, bitmapUri);
                    startActivity(Intent.createChooser(intent, "Share via..."));
                } else {
                    ToastUtils.ErrorToast(ViewProfileActivity.this, "Something went wrong!");
                }
            }
        });


    }

    private void saveImage(Bitmap bitmap) {
        File file = new File(Constants.INSTA_DOWNLOADS_PROPIC_FILES_PATH);
        if (!file.exists())
            file.mkdirs();

        String fileName = username+"-"+ System.currentTimeMillis() + ".jpg";

        File newImage = new File(file, fileName);
        if (newImage.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(newImage);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();

            Toast.makeText(this, "Download Complete", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


//    private boolean verificaInstagram() {
//        boolean installed = false;
//
//        try {
//            ApplicationInfo info = getPackageManager().getApplicationInfo("com.instagram.android", 0);
//            installed = true;
//        } catch (PackageManager.NameNotFoundException e) {
//            installed = false;
//        }
//        return installed;
//    }



}
