package com.sundeep.Rado_Whatsapp_Toolkit.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

public class HelpActivity extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

//        Toolbar toolbar =  findViewById(R.id.toolbarhowitworks);
//        toolbar.setTitleTextColor(Color.WHITE);
//        setSupportActionBar(toolbar);
//
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        getSupportActionBar().setDisplayShowHomeEnabled(true);





        Button buttonmail = findViewById(R.id.buttonmail);
        buttonmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendToMail();
            }
        });



    }




    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void sendToMail(){


        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", "sundeep0412@gmail.com", null));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "RADO-Whatsapp Toolkit {your subject}");
        startActivity(Intent.createChooser(emailIntent, null));



    }

    public void goBack(View view) {
        super.onBackPressed();
    }
}
