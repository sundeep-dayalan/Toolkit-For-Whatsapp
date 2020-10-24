package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class dummy_Broadcaster extends AppCompatActivity {

    public String BROADCASTER_ID;
    boolean isAllFilesSaved=true;
    private ArrayList<Uri> FILES = new ArrayList<>();
    private static final int FILES_PICK_REQUEST = 53;

    ImageView image;
    TextView count;

    //content://com.android.providers.downloads.documents/document/2619

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dummy_broadcaster);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));

        image=findViewById(R.id.image);
        count=findViewById(R.id.count);



//        try {
//            final int takeFlags =
//                    (Intent.FLAG_GRANT_READ_URI_PERMISSION
//                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
//            getContentResolver().takePersistableUriPermission(Uri.parse("content://com.android.providers.downloads.documents/document/2619"), takeFlags);
//        }
//        catch (SecurityException e){
//            e.printStackTrace();
//        }

       // image.setImageURI(Uri.parse("content://com.android.providers.downloads.documents/document/2619"));

         Intent intent = getIntent();
         BROADCASTER_ID = intent.getStringExtra("broadcaster_id");

//        isAllFilesSaved = intent.getBooleanExtra("status",true);
//
//        if( ! isAllFilesSaved){
//            Toast.makeText(getApplicationContext(),"Failed to save.\nLarge file size!",Toast.LENGTH_LONG).show();
//        }

         System.out.println("Received ID: "+BROADCASTER_ID);

        JSONObject resultObject = null;
        try{
            resultObject=Broadcaster_JSON.getBroadcastDetailsObject(BROADCASTER_ID);
            JSONArray arr=resultObject.getJSONArray("localFilePaths");
            count.setText(arr.length()+"");
        }
        catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void open(View view) {



        //*****************  REPLACE  ********************************************
        JSONObject resultObject = null;

        try{
            resultObject=Broadcaster_JSON.getBroadcastDetailsObject(BROADCASTER_ID);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        //************************************************************************

        Intent intent = new Intent(getApplicationContext(), Broadcast_Viewer.class);
        intent.putExtra("broadcaster_id", BROADCASTER_ID);
        intent.putExtra("mode", Broadcast_Viewer.MODE_BROADCAST_VIEWER);
        Bundle b = new Bundle();
        b.putString("broadcaster_object", resultObject.toString());
        intent.putExtras(b);
        intent.putExtra("position", 2);
        startActivity(intent);
    }

    public void pick(View view) {

        try{

            Intent intent = new Intent();
            intent.setType("*/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(Intent.createChooser(intent, "Add Media"), FILES_PICK_REQUEST);

        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {

            Log.d("FILE PICK SUCCESS", "result "+requestCode);

            if(requestCode == FILES_PICK_REQUEST)
            {

                Log.d("FILES RECEVED", "");

                try {
                    if(data.getClipData()!=null)
                    {
                        int count=data.getClipData().getItemCount();

                        Log.d("RECEIVED MULTIPLE FILES", ""+count+" files");

                        FILES.clear();

                        for(int i=0;i<count;i++)
                        {

                            FILES.add(data.getClipData().getItemAt(i).getUri());
                           // Log.d("Added FIle Type (Main)", ""+getMimeType(getApplicationContext(),data.getClipData().getItemAt(i).getUri()));
                        }

                        Log.d("Added MULTIPLE FILES", ""+FILES.size()+" files"+FILES);


                        Intent intent = new Intent(getApplicationContext(), Broadcast_Viewer.class);
                        Bundle bundle = new Bundle();
                        bundle.putParcelableArrayList("files", FILES);
                        intent.putExtra("broadcaster_id", BROADCASTER_ID);
                        intent.putExtra("mode", Broadcast_Viewer.MODE_INTENT_PICKER);
                        intent.putExtras(bundle);
                        startActivity(intent);


                    }
                    else {
                        Log.d("RECEIVED SINGLE FILE", "");
                        FILES.clear();
                        FILES.add(data.getData());

                        Intent intent = new Intent(getApplicationContext(), Broadcast_Viewer.class);
                        Bundle bundle = new Bundle();
                        bundle.putParcelableArrayList("files", FILES);
                        intent.putExtra("broadcaster_id", BROADCASTER_ID);
                        intent.putExtra("mode", Broadcast_Viewer.MODE_INTENT_PICKER);
                        intent.putExtras(bundle);
                        startActivity(intent);

                    }

                } catch (Exception e) {
                    e.printStackTrace();

                }
            }



        }
        else {
            Log.d("NOT PICKED", "result code "+requestCode);
        }
    }


}
