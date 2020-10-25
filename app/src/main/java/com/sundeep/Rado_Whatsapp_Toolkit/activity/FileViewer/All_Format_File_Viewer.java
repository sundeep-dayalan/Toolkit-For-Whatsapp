package com.sundeep.Rado_Whatsapp_Toolkit.activity.FileViewer;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.viewpager.widget.ViewPager;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.OpenableColumns;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Bottom_Fragment_Caption;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_Slider_Adapter;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.ViewFiles_GridView;
import com.viewpagerindicator.CirclePageIndicator;
import com.wang.avi.AVLoadingIndicatorView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileFilter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;

import me.grantland.widget.AutofitTextView;

public class All_Format_File_Viewer extends AppCompatActivity {

    ViewPager mPager;
    public int currentPage = 0;
    int NUM_PAGES = 0;
    private ArrayList<Uri> FILES = new ArrayList<>();
    public ArrayList<Integer> textMessagePositions = new ArrayList<>();
    public String broadcasterID="1593885043163";
    public JSONArray temp_localFilePaths=new JSONArray();;

    EditText whatsApp_ET;

    Typeface customFont_B,customFont_M,customFont_L,customFont_EXO,gothic;
    TextView add_shareFiles,view_pager_count;
    //ImageView removeFile;
    public AutofitTextView add_caption;
    RelativeLayout rootLayout;

    Bottom_Fragment_Caption bottom_fragment_caption=new Bottom_Fragment_Caption();

    public static String MODE_INTENT_PICKER="INTENT_PICKER";

    public static String MODE_BROADCAST_VIEWER="BROADCAST_VIEWER";

    public static String MODE_ADD_TEXT_MESSAGE="ADD_TEXT_MESSAGE";

    public static String MODE=MODE_INTENT_PICKER;

    public String BROADCASTER_ID;

    File rootDir,dir;

    TextView progress_text;

    RelativeLayout progressBarLayout;

    Intent intent;

    int fileViewerDefaultPosition=0;

    JSONObject receivedBroadcasterObject=new JSONObject();
    //ArrayList<String> intentArray;

    //public  String ROOT_FOLDER="WhatsApp";

    //public  String WHATSAPP_MEDIA_PHOTOS= Environment.getExternalStorageDirectory()+"/"+ROOT_FOLDER+"/Media/WhatsApp Images/Sent";

    File[] files_arr;

    Boolean isFileViewerMode,isGoBack;

    AVLoadingIndicatorView shareAviLoader;

    RelativeLayout header,footer;

    TextView openFile;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        //requestWindowFeature(Window.FEATURE_NO_TITLE);

        super.onCreate(savedInstanceState);
       // getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_all_format__file__viewer);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        initViews();


        // Create a file object
      //  File parentDir = new File(WHATSAPP_MEDIA_PHOTOS);
//          files_arr = parentDir.listFiles(new FileFilter() {
//            @Override
//            public boolean accept(File file) {
//                return file.isFile();
//            }
//        });

//        files_arr=ViewFiles_GridView.files_arr;

        try {
            InitalizeAndPopulateViewPager_FILEVIEWER_MODE popuate=new InitalizeAndPopulateViewPager_FILEVIEWER_MODE();
            popuate.execute();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }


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

        //removeFile=findViewById(R.id.removeFile);

        progress_text=findViewById(R.id.progress_text);
        progress_text.setTypeface(customFont_L);
        progressBarLayout=findViewById(R.id.progressBarLayout);

        shareAviLoader=findViewById(R.id.shareAviLoader);
        shareAviLoader.show();
        shareAviLoader.setVisibility(View.GONE);

        header=findViewById(R.id.header);
        footer=findViewById(R.id.footer);

        openFile=findViewById(R.id.openFile);
        openFile.setTypeface(customFont_M);
        openFile.setVisibility(View.GONE);

        openFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openFile.setText(Html.fromHtml("Opening shortly..."));
                openFile();
            }
        });

    }

    private void getFileUrisFromIntentArray() {

        try{

            FILES.clear();


            for(int i=0;i<files_arr.length;i++){


                    FILES.add(Uri.fromFile(files_arr[i]));


            }

            System.out.println("All_Format_File_Viewer received files count: "+FILES.size());



        }catch ( Exception e){
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }

    }

    public void goBack(View view) {

        if(isGoBack){
            super.onBackPressed();
        }
        else{
            Intent in=new Intent(All_Format_File_Viewer.this, HomeActivity.class);
            startActivity(in);

        }

    }

    @Override
    public void onBackPressed() {

        if(isGoBack){
            super.onBackPressed();
        }
        else{
            Intent in=new Intent(All_Format_File_Viewer.this, HomeActivity.class);
            startActivity(in);

        }
    }

    public void shareFile(View view) {

        shareAviLoader.setVisibility(View.VISIBLE);
        add_shareFiles.setVisibility(View.GONE);

        try {
            shareFile(files_arr[currentPage]);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }

    }

    public void shareFile(File file)
    {
        try {
            ArrayList<Uri> uris = new ArrayList<>();


            Uri fileURI = FileProvider.getUriForFile(
                    getApplicationContext(),
                    getApplicationContext()
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);


            Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

            String [] mimeTypes = {"image/*", "video/*","application/*","text/*","audio/*","application/vnd.android.package-archive"};
            intent.setType("*/*");
            //intent.setPackage("com.whatsapp");   // restrict to whatsapp
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            //intent.putExtra(Intent.EXTRA_TEXT, "I'm the body.");    //new
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            startActivityForResult(Intent.createChooser(intent,"Sharing "+uris.size()+" files.."),200);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e,this);
            e.printStackTrace();
        }


    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        System.out.println("requestCode "+requestCode);
        System.out.println("resultCode "+resultCode);
            add_shareFiles.setVisibility(View.VISIBLE);
        shareAviLoader.setVisibility(View.GONE);

//        if (requestCode==500) {
//
//            if (resultCode == RESULT_OK) {

        openFile.setText(Html.fromHtml("<u>"+getString(R.string.open_file)+"</u>"));
//            }else{
//
//            }
     //   }

    }

    private class InitalizeAndPopulateViewPager_FILEVIEWER_MODE extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            //removeFile.setVisibility(View.GONE);
            add_shareFiles.setText("Share ➜");

            isFileViewerMode=true;

            try {
                intent = getIntent();
                fileViewerDefaultPosition=intent.getIntExtra("position",0);
                isGoBack=intent.getBooleanExtra("goback",true);
                //Bundle args = intent.getBundleExtra("BUNDLE");
               // intentArray=(ArrayList<String>) args.getSerializable("files");
                //intentArray=ViewFiles_GridView.fileViewerArray;
                files_arr=ViewFiles_GridView.files_arr;

            }catch (Exception e){
                CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                e.printStackTrace();
            }


        }

        @Override
        protected Long doInBackground(String... paths) {

            try{
                getFileUrisFromIntentArray();
            }catch (Exception e){
                CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {
                populateSliderAdapter(FILES);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                e.printStackTrace();
            }

        }
    }


    private void populateSliderAdapter(ArrayList<Uri> Files) {

        try {
            mPager =findViewById(R.id.pager);
            mPager.setAdapter(new FileViewer_Adapter(All_Format_File_Viewer.this,Files));

            CirclePageIndicator indicator = findViewById(R.id.indicator);
            indicator.setViewPager(mPager);
            final float density = getResources().getDisplayMetrics().density;
            indicator.setRadius(5 * density);
            NUM_PAGES =Files.size();
            currentPage=0;


            if(isFileViewerMode()){
                mPager.setCurrentItem(fileViewerDefaultPosition);
                setFileName(fileViewerDefaultPosition);
                view_pager_count.setText((fileViewerDefaultPosition+1)+"/"+NUM_PAGES);
                currentPage=fileViewerDefaultPosition;
            }
            else {
                mPager.setCurrentItem(0);
                setFileName(currentPage);
                view_pager_count.setText(1+"/"+NUM_PAGES);
            }


            // Pager listener over indicator
            indicator.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {

                @Override
                public void onPageSelected(int position) {
                    currentPage = position;
                    view_pager_count.setText((position+1)+"/"+NUM_PAGES);

                    System.out.println("CURRENT PAGE: "+position);


                    setFileName(currentPage);


                    if(isFileViewerMode()){
                        fileViewerDefaultPosition=position;
                    }

                    // for Video Support @Authro Rathish
                    for(int i=0;i<mPager.getChildCount();i++){
                        View pagerView=mPager.getChildAt(i);
                        if(pagerView!=null){
                            VideoView vv=(VideoView)pagerView.findViewById(R.id.audioPlayerContainer);
                            if(vv!=null){
                                vv.seekTo(0);
    //                            vv.get
                                vv.pause();
                                TextView play_button=pagerView.findViewById(R.id.play_button);
                                if(play_button!=null && (vv.getVisibility() == View.VISIBLE) ){

                                    play_button.setVisibility(View.VISIBLE);
                                }

                            }
                        }
                    }


                }

                @Override
                public void onPageScrolled(int pos, float arg1, int arg2) {

                }

                @Override
                public void onPageScrollStateChanged(int pos) {

                }
            });
        } catch (Exception e){

            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());

        }

    }

    public boolean isFileViewerMode() {

        return isFileViewerMode;
    }

    private void setFileName(int index) {

        if(isImageVideoExtension(index)){

            add_caption.setText("");


            openFile.setVisibility(View.GONE);

        }
        else{

            openFile.setVisibility(View.VISIBLE);

            if(isFileViewerMode()){

                String fileName="Unsupported File Format";
                try{
                    String UriString=FILES.get(index).toString();
                    String arr[]=UriString.split("/");
                    fileName=arr[arr.length-1];
                }catch (Exception e){
                    CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                    e.printStackTrace();
                    fileName="Unsupported File Format";
                }

                try {
                    fileName= URLDecoder.decode(fileName, "UTF-8");
                } catch (UnsupportedEncodingException e) {

                    CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                    e.printStackTrace();
                }

                add_caption.setText(fileName);


            }else{
                try {
                    add_caption.setText(getFileName(getContentResolver(),FILES.get(index)));
                }
                catch (Exception e){
                    CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                    e.printStackTrace();
                    add_caption.setText("Unsupported File Format");

                }

            }

        }


    }

    public boolean isImageVideoExtension(int position){
        boolean result=false;

        Context context=getApplicationContext();
        Uri DATA=FILES.get(position);
        String extension=getMimeType(context,DATA);

        if(extension.equals("jpg") ||
                extension.equals("jpeg") ||
                extension.equals("gif") ||
                extension.equals("png") ||
                extension.equals("webp")||
                extension.equals("mp4") ||
                extension.equals("3gp") ||
                extension.equals("3gpp")||
                extension.equals("wmv")){

            result=true;

        }

        return result;

    }

    public static String getMimeType(Context context, Uri uri) {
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

        if(extension==null){
            extension="unknown";
        }

        return extension;
    }

    private String getFileName(ContentResolver resolver, Uri uri) {

        String name;
        Cursor returnCursor =
                resolver.query(uri, null, null, null, null);

        if(returnCursor==null){
            name="Unsupported File Format";
        }else{
            assert returnCursor != null;
            int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            returnCursor.moveToFirst();
            Log.d("FILE NAME/PATH", "getFileName: "+returnCursor.toString());
            name = returnCursor.getString(nameIndex);
            returnCursor.close();
        }


        if(name==null){
            name="Unsupported File Format";
        }

        try {
            name = URLDecoder.decode(name, "UTF-8");
        } catch (UnsupportedEncodingException e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
            e.printStackTrace();
        }

        return name;
    }

    public void toggleHeadersFooters(boolean makeVisible){

        if(makeVisible){

            header.setVisibility(View.VISIBLE);
            footer.setVisibility(View.VISIBLE);

        }else{

            header.setVisibility(View.GONE);
            footer.setVisibility(View.GONE);

        }

    }

    public  void openFile()
    {

        String path=files_arr[currentPage].getAbsolutePath();


     /*   String extension = "";
        try {
            extension = path.substring(path.lastIndexOf("."));
        }
        catch (Exception e)
        {
            System.out.println("error "+path);
        }*/


                try{
                    Intent intent=new Intent();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        File file=new File(path);
                        Uri uri = FileProvider.getUriForFile(getApplicationContext(), getApplicationContext().getPackageName() + ".provider", file);
                        intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(uri);
                        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivityForResult(Intent.createChooser(intent,"Opening file.."),500);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(path), "*/*");
                        intent = Intent.createChooser(intent, "Open File");
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivityForResult(Intent.createChooser(intent,"Opening file.."),500);
                    }
                }catch (Exception e)
                {
                    CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                    Toast.makeText(getApplicationContext(),"No app found to open this file",Toast.LENGTH_SHORT).show();

                }


    }

}