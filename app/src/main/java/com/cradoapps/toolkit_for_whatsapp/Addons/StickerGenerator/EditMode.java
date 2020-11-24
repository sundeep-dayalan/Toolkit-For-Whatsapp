package com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator;


import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balysv.materialripple.MaterialRippleLayout;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.sample.CropActivity;
import com.cradoapps.whatsapp_toolkit.R;

import me.grantland.widget.AutofitTextView;

public class EditMode extends AppCompatActivity {
    Uri uri;
    ImageView image;
    String IDENTIFIER = "IDENTIFIER";
    String identifier_data;
    Typeface customfont, sans_bold, sans_light, sans_medium;
    TextView header_text;
    RelativeLayout option_1, option_2;
    MaterialRippleLayout option_1_ripple,option_2_ripple;

    AutofitTextView option_1_head, option_1_desc, option_2_head, option_2_desc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sg_activity_edit_mode);


        customfont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        sans_bold = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        sans_light = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        sans_medium = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        header_text = findViewById(R.id.header_text);
        header_text.setTypeface(customfont);
        uri = getIntent().getData();
        image = findViewById(R.id.image);
        image.setImageURI(uri);
        identifier_data = getIntent().getStringExtra(IDENTIFIER);
        option_1 = findViewById(R.id.option_1);
        option_2 = findViewById(R.id.option_2);

        option_1_head = findViewById(R.id.option_1_head);
        option_1_desc = findViewById(R.id.option_1_desc);
        option_1_head.setTypeface(sans_medium);
        option_1_desc.setTypeface(sans_light);

        option_2_head = findViewById(R.id.option_2_head);
        option_2_desc = findViewById(R.id.option_2_desc);
        option_2_head.setTypeface(sans_medium);
        option_2_desc.setTypeface(sans_light);

        option_1_ripple=findViewById(R.id.option_1_ripple);
        option_2_ripple=findViewById(R.id.option_2_ripple);

        Log.d(IDENTIFIER, "onEdit: " + identifier_data);

        //dummy
//        uri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE +
//                "://" + getResources().getResourcePackageName(R.drawable.logo)
//                + '/' + getResources().getResourceTypeName(R.drawable.logo) + '/' + getResources().getResourceEntryName(R.drawable.logo) );
//        image.setImageURI(uri);
        //dummy

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 200, 0);
        anim1.setDuration(400);
        option_1_ripple.setAnimation(anim1);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 200, 0);
        anim2.setDuration(500);
        option_2_ripple.setAnimation(anim2);


    }

    public void gotoEditor(View view) {

        view.setClickable(false);

        if (identifier_data == null) {
            //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            Intent in = new Intent(EditMode.this, CropActivity.class);
            Log.d("SENDING", " " + uri.getPath());
            //in.setData(uri);
            in.putExtra("URI", uri);
            startActivity(in);
        } else {
            Intent in = new Intent(EditMode.this, CropActivity.class);
            //in.setData(uri);
            in.putExtra("URI", uri);
            in.putExtra(IDENTIFIER, identifier_data);
            startActivity(in);
        }

    }

    public void addImage(View view) {

        view.setEnabled(false);
        view.setClickable(false);

        if (identifier_data == null) {
            Intent in = new Intent(EditMode.this, StickerPackListActivity.class);
            //Intent in=new Intent(EditMode.this, EditImageActivity.class);
            Log.d("SENDING", " " + uri.getPath());
            in.setData(uri);
            startActivity(in);
        } else {
            Intent in = new Intent(EditMode.this, StickerPackDetailsActivity.class);
            in.setData(uri);
            in.putExtra(IDENTIFIER, identifier_data);
            startActivity(in);
        }


    }

    public void goBack(View view) {
        super.onBackPressed();
    }

    public void dummy(View view) {
        view.setClickable(false);
        Toast.makeText(getApplicationContext(), "Clicked", Toast.LENGTH_SHORT).show();
    }
}
