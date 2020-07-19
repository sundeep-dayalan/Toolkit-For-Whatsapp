package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.media.Image;
import android.net.Uri;
import android.opengl.Visibility;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.bumptech.glide.Glide;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.ViewFiles_GridView;
import com.viewpagerindicator.CirclePageIndicator;

import java.io.File;
import java.util.ArrayList;

public class Broadcast_Viewer extends AppCompatActivity {
    private static ViewPager mPager;
    private static int currentPage = 0;
     int NUM_PAGES = 0;
    private ArrayList<Uri> FILES = new ArrayList<>();
    private static final int FILES_PICK_REQUEST = 53;

    EditText whatsApp_ET;

    Typeface customFont_B,customFont_M,customFont_L,customFont_EXO,gothic;
    TextView add_shareFiles,view_pager_count;
    public TextView add_caption;
    RelativeLayout rootLayout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcast__viewer);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        initViews();

        //content://com.android.externalstorage.documents/document/primary%3ARado%2FTestfiles%2Fmp3Files%2Fsample1.aac
        //content://com.android.externalstorage.documents/document/primary%3ARado%2FTestfiles%2Fmp3Files%2Fexample.amr
        //content://com.android.externalstorage.documents/document/primary%3ARado%2FTestfiles%2Fmp3Files%2Fsample1.m4a
        //content://com.android.externalstorage.documents/document/primary%3ARado%2FTestfiles%2Fmp3Files%2Ffile_example_MP3_700KB.mp3

//        try{
//            AudioWife.getInstance().init(getApplicationContext(), Uri.parse("content://com.android.externalstorage.documents/document/primary%3ARado%2FTestfiles%2Fmp3Files%2Ffile_example_MP3_700KB.mp3"))
//                    .useDefaultUi(rootLayout, getLayoutInflater());
//        }catch (Exception e)
//        {
//            e.printStackTrace();
//        }


//        whatsApp_ET=findViewById(R.id.whatsApp_ET);
//
//        WhatsappViewCompat.applyFormatting(whatsApp_ET);



    }

    private void initViews() {

        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L= Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M= Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        customFont_EXO= Typeface.createFromAsset(getAssets(), "fonts/Exo2-Medium.ttf");
        gothic= Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");

        add_shareFiles=findViewById(R.id.add_shareFiles);
        add_shareFiles.setTypeface(customFont_L);
        view_pager_count=findViewById(R.id.view_pager_count);
        view_pager_count.setTypeface(customFont_M);
        add_caption=findViewById(R.id.add_caption);
        add_caption.setTypeface(customFont_M);
        rootLayout=findViewById(R.id.rootLayout);
    }

    private void populateSliderAdapter(ArrayList<Uri> Files) {



        mPager =findViewById(R.id.pager);
        mPager.setAdapter(new Broadcaster_Slider_Adapter(Broadcast_Viewer.this,Files));

        CirclePageIndicator indicator = findViewById(R.id.indicator);
        indicator.setViewPager(mPager);
        final float density = getResources().getDisplayMetrics().density;
        indicator.setRadius(5 * density);
        NUM_PAGES =Files.size();
        currentPage=1;

        mPager.setCurrentItem(0);

        view_pager_count.setText(1+"/"+NUM_PAGES);
        // Pager listener over indicator
        indicator.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {

            @Override
            public void onPageSelected(int position) {
                currentPage = position+1;
                view_pager_count.setText((position+1)+"/"+NUM_PAGES);


                for(int i=0;i<mPager.getChildCount();i++){
                    View pagerView=mPager.getChildAt(i);
                    if(pagerView!=null){
                        VideoView vv=(VideoView)pagerView.findViewById(R.id.audioPlayerContainer);
                        if(vv!=null){
                            vv.seekTo(0);
//                            vv.get
                            vv.pause();
                            TextView play_button=pagerView.findViewById(R.id.play_button);
                            if(play_button!=null){
                                play_button.setVisibility(View.VISIBLE);
                            }
                            final ImageView imageView = (ImageView) pagerView
                                    .findViewById(R.id.image);
                            if(imageView!=null){
                                imageView.setVisibility(View.VISIBLE);
                                Glide.with(Broadcast_Viewer.this)
                                        .load(FILES.get(position))
                                        .fitCenter()
                                        .placeholder(R.drawable.image_placeholder)
                                        .into(imageView);
//                                play_button.setVisibility(View.VISIBLE);

                            }

                        }
                    }
                }
//

//                System.out.println("Current position"+(position));
//
//                View prevView=mPager.getChildAt(position-1);
//                System.out.println(prevView==null);
//                if(prevView!=null){
//                    System.out.println("View paused"+(position-1));
//                    VideoView vv=((VideoView)prevView.findViewById(R.id.audioPlayerContainer));
//                    System.out.println(vv!=null);
//                    if(vv!=null){
//                        vv.setVisibility(View.GONE);
//                    }
//                }
//
//                View nextView=mPager.getChildAt(position+1);
//                System.out.println(nextView==null);
//                if(nextView!=null){
//                    System.out.println("View paused"+(position+1));
//                    //((VideoView)nextView.findViewById(R.id.audioPlayerContainer)).pause();
//                    VideoView vv=((VideoView)nextView.findViewById(R.id.audioPlayerContainer));
//                    System.out.println(vv!=null);
//                    if(vv!=null){
//                        vv.setVisibility(View.GONE);
//                    }
//                }


            }

            @Override
            public void onPageScrolled(int pos, float arg1, int arg2) {
            }

            @Override
            public void onPageScrollStateChanged(int pos) {
//                System.out.println(pos);
                System.out.println("onPageScrollStateChanged:"+pos);
//                System.out.println("onPageScrolled:"+pos);


            }
        });

    }

    public void openFilePicker(View view) {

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

        Log.d("CALLED", "result code "+requestCode);
        if (resultCode == RESULT_OK) {

            Log.d("IMAGE_PICK_SUCCESS", "result");

            if(requestCode == FILES_PICK_REQUEST)
            {
                try {
                    if(data.getClipData()!=null)
                    {
                        int count=data.getClipData().getItemCount();
                        Log.d("RECEIVED MULTIPLE FILES", ""+count+" files");

                        FILES.clear();

                        for(int i=0;i<count;i++)
                        {

                            FILES.add(data.getClipData().getItemAt(i).getUri());
                            Log.d("Added FIle Type (Main)", ""+getMimeType(getApplicationContext(),data.getClipData().getItemAt(i).getUri()));
                        }

                        Log.d("Added MULTIPLE FILES", ""+FILES.size()+" files"+FILES);

                        populateSliderAdapter(FILES);
                    }
                    else {
                        Log.d("RECEIVED SINGLE FILE", "");
                        FILES.clear();
                        FILES.add(data.getData());
                        populateSliderAdapter(FILES);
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

    public static String getMimeType(Context context, Uri uri) {


//        D/Added FIle Type (Main): zip
//        D/Added FIle Type (Main): txt
//        D/Added FIle Type (Main): pdf
//        D/Added FIle Type (Main): txt
//        D/Added FIle Type (Main): mp3
//        D/Added FIle Type (Main): pptx
//        D/Added FIle Type (Main): jpg
//        D/Added FIle Type (Main): jpg
//        D/Added FIle Type (Main): mp4
//        D/Added FIle Type (Main): doc

        String extension;

        //Check uri format to avoid null
        if (uri.getScheme().equals(ContentResolver.SCHEME_CONTENT)) {
            //If scheme is a content
            final MimeTypeMap mime = MimeTypeMap.getSingleton();
            extension = mime.getExtensionFromMimeType(context.getContentResolver().getType(uri));
        } else {
            //If scheme is a File
            //This will replace white spaces with %20 and also other special characters. This will avoid returning null values on file name with spaces and special characters.
            extension = MimeTypeMap.getFileExtensionFromUrl(Uri.fromFile(new File(uri.getPath())).toString());

        }

        return extension;
    }

    public void goBack(View view) {
        Toast.makeText(getApplicationContext(),"BACK",Toast.LENGTH_SHORT).show();
    }

    public void removeFileFromTray(View view) {
        Toast.makeText(getApplicationContext(),"REMOVE "+currentPage,Toast.LENGTH_SHORT).show();
        int temp=currentPage-1;
        FILES.remove(currentPage-1);

        populateSliderAdapter(FILES);

        if(FILES.size()!=1 && FILES.size()!=0){
            mPager.setCurrentItem(temp);
        }


    }

    public void add_shareFiles(View view) {
        Toast.makeText(getApplicationContext(),"ADD/SHARE",Toast.LENGTH_SHORT).show();
    }


//    public void openFilePicker(View view) {
//        ArrayList<String>st= new ArrayList<String>();
//        st.add("string1"); // Add your text here
//        st.add("string 2");
//
//
//
//        PackageManager packageManager = getApplicationContext().getPackageManager();
//        Intent i = new Intent(Intent.ACTION_VIEW);
//        String phone="+919994114106";
//        String message="abc";
//        //phone="+911593440781";
////
////        try {
//////            String url = "https://api.whatsapp.com/send?id="+ phone +"&text=" + URLEncoder.encode(message, "UTF-8");
////            String url = "https://wa.me/"+ phone +"?text=" + URLEncoder.encode(message, "UTF-8");
////            i.setPackage("com.whatsapp");
////            i.setData(Uri.parse(url));
////            if (i.resolveActivity(packageManager) != null) {
////                startActivity(i);
////            }
////        } catch (Exception e){
////            e.printStackTrace();
////        }
//
////        Intent intent = new Intent(Intent.ACTION_PICK);
////        intent.setPackage("com.whatsapp");
////        try{
////            startActivityForResult(intent, PICK_REQUEST);
////        } catch (Exception e) {
////            e.printStackTrace();
////           // Toast.makeText(SettingsActivity.this, "Error", Toast.LENGTH_SHORT).show();  //no activity found to handle this intent means whatsapp is not installed
////        }
//
//
////        for(int ii=0; ii<20;ii++)
////        {
//        // sendDataToWhatsapp("919444469397-1457620461@g.us","txt1");
//
////            Intent in=new Intent(this, ViewFiles_GridView.class);
////            startActivity(in);
//
////        }
//
//
//
//        Toast.makeText(getApplicationContext(), whatsApp_ET.getText().toString(),Toast.LENGTH_LONG).show();
//
//
//
//
//
////        Intent shareIntent = new Intent(Intent.ACTION_PICK);
////        //shareIntent.setAction(Intent.ACTION_PICK);
////        //shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, st);
////        //shareIntent.setType("text/*");
////        shareIntent.setPackage("com.whatsapp");
////        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT,"DATA");
////        startActivityForResult(shareIntent, PICK_REQUEST);
//
//
////                    Intent intent = new Intent();
////            intent.setType("text/*");
////            intent.setAction(Intent.ACTION_SEND);
////           // intent.putExtra(android.content.Intent.EXTRA_TEXT,getApplicationContext().getResources().getString(R.string.noteForNotification_general));
////       intent.putExtra(android.content.Intent.EXTRA_TEXT,Html.fromHtml(new StringBuilder()
////               .append("<p><b>Some Content</b></p>")
////               .append("<small><p>More content</p></small>")
////               .toString()));
////            startActivityForResult(Intent.createChooser(intent, "Add Media"), PICK_REQUEST);
//
////        Intent sendIntent = new Intent();
////        sendIntent.setAction(Intent.ACTION_SEND);
////        sendIntent.setPackage("com.whatsapp");
////        sendIntent.putExtra(Intent.EXTRA_TEXT, Html.fromHtml(new StringBuilder()
////                .append("<p><b>Some Content</b></p>")
////                .append("<small><p>More content</p></small>")
////                .toString()));
////        //sendIntent.setType("text/html");
////        sendIntent.setType("*/*");
////        startActivity(sendIntent);
//
////        Cursor c = null;
////
////        Uri uri = Uri.parse("smsto:" + "9962253567");
////        Intent i = new Intent(Intent.ACTION_SEND, uri);
////        i.putExtra(Intent.EXTRA_TEXT, "TEST");
////        i.setPackage("com.whatsapp");
////        startActivityForResult(i, PICK_REQUEST);
//
//
////        Uri uri = Uri.parse("smsto:" + "9962253567");
////                            Intent intent = new Intent(Intent.ACTION_SENDTO,uri);
////            intent.setType("text/*");
////            //intent.setAction(Intent.ACTION_SENDTO,uri);
////            intent.setPackage("com.whatsapp");
////           // intent.putExtra(android.content.Intent.EXTRA_TEXT,getApplicationContext().getResources().getString(R.string.noteForNotification_general));
////       intent.putExtra(android.content.Intent.EXTRA_TEXT,"TEST");
////            startActivityForResult(Intent.createChooser(intent, "Add Media"), PICK_REQUEST);
//
//
//
//
////        try{
////
////            Intent intent = new Intent();
////            intent.setType("*/*");
////            intent.setAction(Intent.ACTION_GET_CONTENT);
////            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
////            startActivityForResult(Intent.createChooser(intent, "Add Media"), PICK_REQUEST);
////
////        }
////        catch (Exception e)
////        {
////            e.printStackTrace();
////        }
//
//    }




}
