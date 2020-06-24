package com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator;



import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.CropActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class EditMode extends AppCompatActivity {
    Uri uri;
    ImageView image;
    String IDENTIFIER="IDENTIFIER";
    String identifier_data;
    Typeface customfont;
    TextView header_text,option_1,option_2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sg_activity_edit_mode);


        customfont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        header_text=findViewById(R.id.header_text);
        header_text.setTypeface(customfont);
       uri=getIntent().getData();
        image=findViewById(R.id.image);
        image.setImageURI(uri);
        identifier_data= getIntent().getStringExtra(IDENTIFIER);
        option_1=findViewById(R.id.option_1);
        option_2=findViewById(R.id.option_2);

        Log.d(IDENTIFIER, "onEdit: "+identifier_data);

        //dummy
//        uri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE +
//                "://" + getResources().getResourcePackageName(R.drawable.logo)
//                + '/' + getResources().getResourceTypeName(R.drawable.logo) + '/' + getResources().getResourceEntryName(R.drawable.logo) );
//        image.setImageURI(uri);
        //dummy

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 200, 0);
        anim1.setDuration(200);
        option_1.setAnimation(anim1);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 200, 0);
        anim2.setDuration(400);
        option_2.setAnimation(anim2);


    }

    public void gotoEditor(View view) {

//        TranslateAnimation anim1 = new TranslateAnimation(0, 200, 0, 0);
//        anim1.setDuration(2000);
//        option_1.setAnimation(anim1);



        if(identifier_data==null){
            //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            Intent in=new Intent(EditMode.this, CropActivity.class);
            Log.d("SENDING", " "+uri.getPath());
            //in.setData(uri);
            in.putExtra("URI", uri);
            startActivity(in);
        }
        else{
            Intent in=new Intent(EditMode.this,CropActivity.class);
            //in.setData(uri);
            in.putExtra("URI", uri);
            in.putExtra(IDENTIFIER,identifier_data);
            startActivity(in);
        }

    }

    public void addImage(View view) {

        if(identifier_data==null){
            Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            //Intent in=new Intent(EditMode.this, EditImageActivity.class);
            Log.d("SENDING", " "+uri.getPath());
            in.setData(uri);
            startActivity(in);
        }
        else{
            Intent in=new Intent(EditMode.this,StickerPackDetailsActivity.class);
            in.setData(uri);
            in.putExtra(IDENTIFIER,identifier_data);
            startActivity(in);
        }


    }

    public void goBack(View view) {
        super.onBackPressed();
    }
}
