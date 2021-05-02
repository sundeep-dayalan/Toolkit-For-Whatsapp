package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.whatsapp_toolkit.R;
import com.viewpagerindicator.CirclePageIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.DecimalFormat;
import java.util.ArrayList;

import me.grantland.widget.AutofitTextView;

public class Broadcast_Viewer extends AppCompatActivity {
    ViewPager mPager;
    public int currentPage = 0;
    int NUM_PAGES = 0;
    private ArrayList<Uri> FILES = new ArrayList<>();
    public ArrayList<Integer> textMessagePositions = new ArrayList<>();
    public String broadcasterID = "1593885043163";
    public JSONArray temp_localFilePaths = new JSONArray();
    ;

    EditText whatsApp_ET;

    Typeface customFont_B, customFont_M, customFont_L, customFont_EXO, gothic;
    TextView add_shareFiles, view_pager_count;
    ImageView removeFile;
    public AutofitTextView add_caption;
    RelativeLayout rootLayout;

    Bottom_Fragment_Caption bottom_fragment_caption = new Bottom_Fragment_Caption();

    public static String MODE_INTENT_PICKER = "INTENT_PICKER";

    public static String MODE_BROADCAST_VIEWER = "BROADCAST_VIEWER";

    public static String MODE_ADD_TEXT_MESSAGE = "ADD_TEXT_MESSAGE";

    public static String MODE = MODE_INTENT_PICKER;

    public String BROADCASTER_ID;

    File rootDir, dir;

    TextView progress_text;

    RelativeLayout progressBarLayout;

    Intent intent;

    int broadcasterViewerDefaultPosition;

    JSONObject receivedBroadcasterObject = new JSONObject();

    public static boolean isoverload=false; //broadcasterv view files add over 240 MB
    public static  String overloadSize;

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        if(bottom_fragment_caption.isVisible()){
            Toast.makeText(getApplicationContext(),"Click Done",Toast.LENGTH_SHORT).show();
            bottom_fragment_caption.dismiss();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcast__viewer);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        isoverload=false;


        initViews();

//        Thread t = Thread.currentThread();
//        t.setDefaultUncaughtExceptionHandler(new CrashReportListener(getApplicationContext()));

        intent = getIntent();
        MODE = intent.getStringExtra("mode");
        BROADCASTER_ID = intent.getStringExtra("broadcaster_id");

        if (isIntentPickerMode()) {

            try {

                InitalizeAndPopulateViewPager_BROADCASTERPICKER_MODE initalizeAndPopulateViewPager = new InitalizeAndPopulateViewPager_BROADCASTERPICKER_MODE();
                initalizeAndPopulateViewPager.execute();

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }

        } else if (isBroadcastViewerMode()) {


            try {
                InitalizeAndPopulateViewPager_BROADCASTERVIEWER_MODE initalizeAndPopulateViewPager = new InitalizeAndPopulateViewPager_BROADCASTERVIEWER_MODE();
                initalizeAndPopulateViewPager.execute();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }

        } else if (isTextMessageAdderMode()) {


            try {
                InitalizeAndPopulateViewPager_TEXTMESSAGE_ADDER initalizeAndPopulateViewPager = new InitalizeAndPopulateViewPager_TEXTMESSAGE_ADDER();
                initalizeAndPopulateViewPager.execute();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }

        }


    }//ONCREATE**********************************************************************************

//    private void initializeBroadcastViewerMode() {
//
//        removeFile.setVisibility(View.GONE);
//        add_shareFiles.setText("Share ➜");
//
//        broadcasterViewerDefaultPosition=intent.getIntExtra("position",0);
//
//        String jsonObject= intent.getStringExtra("broadcaster_object");
//
//        try{
//            receivedBroadcasterObject=new JSONObject(jsonObject);
//            getFileUrisFromJsonObject(receivedBroadcasterObject);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//
//
//
//
//
//    }

    private class InitalizeAndPopulateViewPager_TEXTMESSAGE_ADDER extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            removeFile.setVisibility(View.GONE);
            view_pager_count.setText("New Message");
            add_shareFiles.setText("Add");


        }

        @Override
        protected Long doInBackground(String... paths) {

            try {

                JSONObject details_obj = new JSONObject();
                details_obj.put("path", "");
                details_obj.put("caption", "");
                temp_localFilePaths.put(details_obj);


//                AssetManager am = getApplicationContext().getAssets();
//                InputStream is = am.open(foldername+"/"+filename)
//                Bitmap myNewImage = BitmapFactory.decodeStream(is);

                // Bitmap myLogo = BitmapFactory.decodeResource(getApplicationContext().getResources(), R.drawable.message_icon);
//                Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.drawable.addfiles);

                FILES.clear();
                // FILES.add(getImageUri(myLogo, Bitmap.CompressFormat.PNG,100));

                FILES.add(Uri.fromFile(new File(Constants.BROADCASTER_MESSAGE_ICON_FILE_PATH)));
                System.out.println("temp_localFilePaths CREATED: \n" + temp_localFilePaths.toString());
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            System.out.println("TEXT MESSAGE ADDER MODE INITIALIZED");
            System.out.println("BROADCASTER ID: " + BROADCASTER_ID);
            System.out.println("FILES COUNT: " + FILES.size());
            System.out.println("CREATED JSONArray: " + temp_localFilePaths);

            try {
                populateSliderAdapter(FILES);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            try {
                if (!bottom_fragment_caption.isAdded()) {
                    bottom_fragment_caption.show(getSupportFragmentManager(), bottom_fragment_caption.getTag());
                    bottom_fragment_caption.setCancelable(false);
                } else {
                    bottom_fragment_caption.dismiss();
                }
            } catch (IllegalStateException ignored) {
                CrashReport.convertAndWriteExceptionToCrashReport(ignored, getApplicationContext());
                ignored.printStackTrace();
            }


        }
    }

    private class InitalizeAndPopulateViewPager_BROADCASTERVIEWER_MODE extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            removeFile.setVisibility(View.GONE);
            add_shareFiles.setText("Share ➜");

            broadcasterViewerDefaultPosition = intent.getIntExtra("position", 0);

            // String jsonObject= intent.getStringExtra("broadcaster_object");

          /*  try{
                receivedBroadcasterObject=new JSONObject(jsonObject);
            }catch (Exception e){
                e.printStackTrace();
            }*/

        }

        @Override
        protected Long doInBackground(String... paths) {

            try {
                textMessagePositions.clear();
                getFileUrisFromJsonObject();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            System.out.println("BROADCASTER VIEWER MODE INITIALIZED");
            System.out.println("BROADCASTER ID: " + BROADCASTER_ID);
            System.out.println("SELECTED POSITION: " + broadcasterViewerDefaultPosition);
            System.out.println("FILES COUNT: " + FILES.size());
            System.out.println("RECEIVED JSON OBJECT: " + receivedBroadcasterObject);
            System.out.println("FETCHED JSONArray(LocaFilePaths): " + temp_localFilePaths);

            populateSliderAdapter(FILES);

        }
    }

    private class InitalizeAndPopulateViewPager_BROADCASTERPICKER_MODE extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            FILES = intent.getExtras().getParcelableArrayList("files");



            removeFile.setVisibility(View.VISIBLE);
            add_shareFiles.setText("Add All");


            calculateTotalFileSize(FILES);


        }

        @Override
        protected Long doInBackground(String... paths) {


            try {
                create_Temp_localFilePaths_JsonArray(FILES.size());
                populateSliderAdapter(FILES);
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            System.out.println("BROADCASTER PICKER MODE INITIALIZED");
            System.out.println("BROADCASTER ID: " + BROADCASTER_ID);
            System.out.println("FILES COUNT: " + FILES.size());

        }
    }



    private void calculateTotalFileSize(ArrayList<Uri> files) {

        long size=0;
        for (int i=0; i<files.size();i++) {
            try {
                File f = new File(files.get(i).getPath());
                System.out.println("Added files Size: "+getSize(getApplicationContext(),files.get(i)));
                size = size + (Long.parseLong(getSize(getApplicationContext(),files.get(i)))) ;
            } catch (NumberFormatException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e,getApplicationContext());
                e.printStackTrace();
            }
        }

        // Get current size of heap in bytes
        long heapSize = Runtime.getRuntime().totalMemory();

// Get maximum size of heap in bytes. The heap cannot grow beyond this size.// Any attempt will result in an OutOfMemoryException.
        long heapMaxSize = Runtime.getRuntime().maxMemory();

        // Get amount of free memory within the heap in bytes. This size will increase // after garbage collection and decrease as new objects are created.
        long heapFreeSize = Runtime.getRuntime().freeMemory();
        System.out.println("HEAP MEMORY DETAILS: \n"+
                "heapSize: "+heapSize+
                "\nheapMaxSize: "+heapMaxSize+
                "\nheapFreeSize: "+heapFreeSize);
        //Toast.makeText(getApplicationContext(),convertToStringRepresentation(size),Toast.LENGTH_LONG).show();
        System.out.println("Added files TOTAL Size: "+size);

        if(size >0 && size>Constants.BROADCASTER_ADD_MEDIA_FILES_LIMIT_AT_A_TIME_IN_VIEWFILES){

            isoverload=true;
            overloadSize=convertToStringRepresentation(size);
            onBackPressed();
        }
        else{
            isoverload=false;
        }
    }



    public static String getSize(Context context, Uri uri) {
        String fileSize = null;
        Cursor cursor = context.getContentResolver()
                .query(uri, null, null, null, null, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {

                // get file size
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (!cursor.isNull(sizeIndex)) {
                    fileSize = cursor.getString(sizeIndex);
                }
            }
        } finally {
            cursor.close();
        }
        return fileSize;
    }


    public String convertToStringRepresentation(final long value) {

        long K = 1024;
        final long M = K * K;
        final long G = M * K;
        final long T = G * K;
        final long[] dividers = new long[]{T, G, M, K, 1};
        final String[] units = new String[]{"TB", "GB", "MB", "KB", "B"};
        if (value < 1)
            return "Empty";
        String result = null;
        for (int i = 0; i < dividers.length; i++) {
            final long divider = dividers[i];
            if (value >= divider) {
                result = format(value, divider, units[i]);
                break;
            }
        }

        if (result == null) {
            result = "Empty";
            System.out.println("Error in convertToStringRepresentation");
        }

        return result;
    }

    private String format(final long value,
                          final long divider,
                          final String unit) {
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;


        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
    }

    public Uri getImageUri(Bitmap src, Bitmap.CompressFormat format, int quality) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        src.compress(format, quality, os);

        String path = MediaStore.Images.Media.insertImage(getContentResolver(), src, "title", null);
        return Uri.parse(path);
    }

    private void getFileUrisFromJsonObject() {

        try {
            FILES.clear();

            temp_localFilePaths = Broadcaster_JSON.getLocalFilesDetailsObject(BROADCASTER_ID);

            JSONObject singleObject = new JSONObject();

            for (int i = 0; i < temp_localFilePaths.length(); i++) {
                singleObject = temp_localFilePaths.getJSONObject(i);
                String filePath = singleObject.getString("path");

                if (TextUtils.isEmpty(filePath.trim())) {

                    // Uri  uri= Uri.parse("android.resource://" + App.getAppContext().getPackageName() + "/" + R.drawable.message_icon);

                    // FILES.add(uri);

                    //  Bitmap messageIcon = BitmapFactory.decodeResource(getApplicationContext().getResources(), R.drawable.message_icon);

                    FILES.add(Uri.fromFile(new File(Constants.BROADCASTER_MESSAGE_ICON_FILE_PATH)));
                    textMessagePositions.add(i);

                } else {
                    FILES.add(Uri.fromFile(new File(filePath)));
                }

                //FILES.add(Uri.parse(new File(filePath).toString()));

                //System.out.println("FILE to URI Convertion: "+FILES.get(i).toString());


            }


        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

    }


    public boolean isIntentPickerMode() {

        boolean result = false;

        if (MODE.equals(MODE_INTENT_PICKER)) {

            result = true;

        }
        return result;
    }

    public boolean isTextMessageAdderMode() {

        boolean result = false;

        if (MODE.equals(MODE_ADD_TEXT_MESSAGE)) {

            result = true;

        }
        return result;
    }

    public boolean isBroadcastViewerMode() {

        boolean result = false;

        if (MODE.equals(MODE_BROADCAST_VIEWER)) {

            result = true;

        }
        return result;
    }

    private void initViews() {

        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        customFont_EXO = Typeface.createFromAsset(getAssets(), "fonts/Exo2-Medium.ttf");
        gothic = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");

        add_shareFiles = findViewById(R.id.add_shareFiles);
        add_shareFiles.setTypeface(customFont_L);
        view_pager_count = findViewById(R.id.view_pager_count);
        view_pager_count.setTypeface(customFont_M);
        add_caption = findViewById(R.id.add_caption);
        add_caption.setTypeface(customFont_M);
        rootLayout = findViewById(R.id.rootLayout);

        removeFile = findViewById(R.id.removeFile);

        progress_text = findViewById(R.id.progress_text);
        progress_text.setTypeface(customFont_L);
        progressBarLayout = findViewById(R.id.progressBarLayout);
    }

    private void populateSliderAdapter(ArrayList<Uri> Files) {

        mPager = findViewById(R.id.pager);
        mPager.setAdapter(new Broadcaster_Slider_Adapter(Broadcast_Viewer.this, Files));

        CirclePageIndicator indicator = findViewById(R.id.indicator);
        indicator.setViewPager(mPager);
        final float density = getResources().getDisplayMetrics().density;
        indicator.setRadius(5 * density);
        NUM_PAGES = Files.size();
        currentPage = 0;


        if (isBroadcastViewerMode()) {
            mPager.setCurrentItem(broadcasterViewerDefaultPosition);
            setFileName(broadcasterViewerDefaultPosition);
            view_pager_count.setText((broadcasterViewerDefaultPosition + 1) + "/" + NUM_PAGES);
            currentPage = broadcasterViewerDefaultPosition;
        } else {
            mPager.setCurrentItem(0);
            setFileName(currentPage);
            view_pager_count.setText(1 + "/" + NUM_PAGES);
        }

        if (isTextMessageAdderMode()) {
            view_pager_count.setText("New Message");
        }


        // Pager listener over indicator
        indicator.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {

            @Override
            public void onPageSelected(int position) {
                try {
                    currentPage = position;
                    view_pager_count.setText((position + 1) + "/" + NUM_PAGES);

                    System.out.println("CURRENT PAGE: " + position);


                    setFileName(currentPage);


                    if (isBroadcastViewerMode()) {
                        broadcasterViewerDefaultPosition = position;
                    }

                    // for Video Support @Authro Rathish
                    for (int i = 0; i < mPager.getChildCount(); i++) {
                        View pagerView = mPager.getChildAt(i);
                        if (pagerView != null) {
                            VideoView vv = (VideoView) pagerView.findViewById(R.id.audioPlayerContainer);
                            if (vv != null) {
                                vv.seekTo(0);
                                //                            vv.get
                                vv.pause();
                                TextView play_button = pagerView.findViewById(R.id.play_button);
                                if (play_button != null && (vv.getVisibility() == View.VISIBLE)) {

                                    play_button.setVisibility(View.VISIBLE);
                                }
                                //                            final ImageView imageView = (ImageView) pagerView
                                //                                    .findViewById(R.id.image);
                                //                            if(imageView!=null){
                                //                                imageView.setVisibility(View.VISIBLE);
                                //                                Glide.with(Broadcast_Viewer.this)
                                //                                        .load(FILES.get(position))
                                //                                        .fitCenter()
                                //                                        .placeholder(R.drawable.image_placeholder)
                                //                                        .into(imageView);
                                ////                                play_button.setVisibility(View.VISIBLE);
                                //
                                //                            }

                            }
                        }
                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }


            }

            @Override
            public void onPageScrolled(int pos, float arg1, int arg2) {

            }

            @Override
            public void onPageScrollStateChanged(int pos) {

            }
        });

//
//        mPager.setOnTouchListener(new OnSwipeTouchListener(getApplicationContext()) {
//
//            public void onSwipeBottom() {
//
//                Broadcast_Viewer.super.onBackPressed();
//            }
//
//        });

    }

    private void setFileName(int index) {

        if (isImageVideoExtension(index)) {


            String caption = "";


            try {
                JSONObject currentObject = new JSONObject();
                currentObject = temp_localFilePaths.getJSONObject(index);
                caption = currentObject.getString("caption");
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            if (caption.trim().equals("") || caption == null) {

                add_caption.setText("Add caption...");

            } else {

                add_caption.setText("Click to View caption");
            }

            if (isTextMessageAdderMode()) {

                if (caption.trim().equals("") || caption == null) {

                    add_caption.setText("Add message...");

                } else {

                    add_caption.setText("Click to edit message");
                }
            }

            if (isBroadcastViewerMode()) {
                if (textMessagePositions.contains(index)) {

                    if (caption.trim().equals("") || caption == null) {

                        add_caption.setText("Add message...");

                    } else {

                        add_caption.setText("Click to edit message");
                    }
                }
            }

        } else {

            if (isBroadcastViewerMode()) {

                String fileName = "Unsupported File Format";
                try {
                    String UriString = FILES.get(index).toString();
                    String arr[] = UriString.split("/");
                    fileName = arr[arr.length - 1];
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                    fileName = "Unsupported File Format";
                }

                try {
                    fileName = URLDecoder.decode(fileName, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

                add_caption.setText(fileName);


            } else {
                try {
                    add_caption.setText(getFileName(getContentResolver(), FILES.get(index)));
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                    add_caption.setText("Unsupported File Format");

                }

            }

        }


    }

    public boolean isImageVideoExtension(int position) {
        boolean result = false;

        Context context = getApplicationContext();
        Uri DATA = FILES.get(position);
        String extension = getMimeType(context, DATA);

        if (extension.equals("jpg") ||
                extension.equals("jpeg") ||
                extension.equals("gif") ||
                extension.equals("png") ||
                extension.equals("webp") ||
                extension.equals("mp4") ||
                extension.equals("3gp") ||
                extension.equals("3gpp") ||
                extension.equals("wmv")) {

            result = true;

        }

        return result;

        //        getMimeType(context,DATA).equals("zip")
//                ||getMimeType(context,DATA).equals("txt")
//                || getMimeType(context,DATA).equals("pdf")
//                ||getMimeType(context,DATA).equals("apk")
//                ||getMimeType(context,DATA).equals("ppt")
//                ||getMimeType(context,DATA).equals("pptx")
//                ||getMimeType(context,DATA).equals("docx")
//                ||getMimeType(context,DATA).equals("doc")
//                ||getMimeType(context,DATA).equals("xls") ||
//                getMimeType(context,DATA).equals("xlsx")  ||
//                getMimeType(context,DATA).equals("xlw") ||
//                getMimeType(context,DATA).equals("csv")||
//                getMimeType(context,DATA).equals("mp3") ||
//                getMimeType(context,DATA).equals("m4a")  ||
//                getMimeType(context,DATA).equals("aac") ||
//                getMimeType(context,DATA).equals("amr")

    }


    public boolean isVideoExtension(int position) {
        boolean result = false;

        Context context = getApplicationContext();
        Uri DATA = FILES.get(position);
        String extension = getMimeType(context, DATA);

        if (
                extension.equals("mp4") ||
                        extension.equals("3gp") ||
                        extension.equals("3gpp") ||
                        extension.equals("wmv")) {

            result = true;

        }

        return result;

    }

//    public void openFilePicker(View view) {
//
//        try{
//
//            Intent intent = new Intent();
//            intent.setType("*/*");
//            intent.setAction(Intent.ACTION_GET_CONTENT);
//            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
//            startActivityForResult(Intent.createChooser(intent, "Add Media"), FILES_PICK_REQUEST);
//
//        }
//        catch (Exception e)
//        {
//            e.printStackTrace();
//        }
//
//    }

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

        if (extension == null) {
            extension = "unknown";
        }

        return extension;
    }

    private String getFileName(ContentResolver resolver, Uri uri) {

        String name;
        Cursor returnCursor =
                resolver.query(uri, null, null, null, null);

        if (returnCursor == null) {
            name = "Unsupported File Format";
        } else {
            assert returnCursor != null;
            int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            returnCursor.moveToFirst();
            Log.d("FILE NAME/PATH", "getFileName: " + returnCursor.toString());
            name = returnCursor.getString(nameIndex);
            returnCursor.close();
        }


        if (name == null) {
            name = "Unsupported File Format";
        }

        try {
            name = URLDecoder.decode(name, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        return name;
    }


    private void create_Temp_localFilePaths_JsonArray(int size) throws JSONException {

        for (int i = 0; i < size; i++) {
            JSONObject details_obj = new JSONObject();
            details_obj.put("path", "");
            details_obj.put("caption", "");
            temp_localFilePaths.put(details_obj);
        }

        System.out.println("temp_localFilePaths CREATED: \n" + temp_localFilePaths.toString());
    }

    public void update_caption_in_Temp_localFilePaths_JsonArray(int position, String Updatedcaption) throws JSONException {


        try {
            JSONObject respectiveObject = new JSONObject();
            respectiveObject = temp_localFilePaths.getJSONObject(position);

            System.out.println("respectiveObject BEFORE_UPDATE: \n" + respectiveObject.toString());

            respectiveObject.put("caption", Updatedcaption.trim());

            System.out.println("respectiveObject AFTER_UPDATE: \n" + respectiveObject.toString());

            System.out.println("temp_localFilePaths UPDATED: \n" + temp_localFilePaths.toString());
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
    }

    public void update_filePath_in_Temp_localFilePaths_JsonArray(int position, String path) throws JSONException {


        try {
            JSONObject respectiveObject = new JSONObject();
            respectiveObject = temp_localFilePaths.getJSONObject(position);


            respectiveObject.put("path", path);
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

    }

    public String get_caption_in_Temp_localFilePaths_JsonArray(int position) throws JSONException {


        String caption = "";
        JSONObject respectiveObject = new JSONObject();
        respectiveObject = temp_localFilePaths.getJSONObject(position);


        caption = respectiveObject.getString("caption");

        return caption;


    }

    private void delete_object_in_Temp_localFilePaths_JsonArray(int position) throws JSONException {


        try {
            temp_localFilePaths.remove(position);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }


        System.out.println("temp_localFilePaths UPDATED: \n" + temp_localFilePaths.toString());
    }


    public void goBack(View view) {
        super.onBackPressed();
        //finish();
    }

    public void removeFileFromTray(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);

        if (FILES.size() == 1) {
            super.onBackPressed();
        } else {
            //Toast.makeText(getApplicationContext(), "REMOVE " + currentPage, Toast.LENGTH_SHORT).show();
            int temp = currentPage;
            FILES.remove(currentPage);

            populateSliderAdapter(FILES);

            if (FILES.size() != 1 && FILES.size() != 0) {
                mPager.setCurrentItem(temp);
            }

            try {
                delete_object_in_Temp_localFilePaths_JsonArray(currentPage);
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }


    }

    public void add_shareFiles(View view) {
        //Toast.makeText(getApplicationContext(),"ADD/SHARE",Toast.LENGTH_SHORT).show();

        ClickEffectBouncer.animate(getApplicationContext(),view);

        if (isIntentPickerMode() || isTextMessageAdderMode()) {
            saveFiles();
        } else {
            try {
                JSONArray shareArray_JsonArr = new JSONArray();
                shareArray_JsonArr.put(temp_localFilePaths.get(currentPage));
                System.out.println("File PATH BUG:"+temp_localFilePaths);
                Intent settingsIntent = new Intent(getApplicationContext(), BroadcasterSettings.class);
                Bundle args = new Bundle();
                args.putSerializable("UrlArray", shareArray_JsonArr.toString());
                settingsIntent.putExtra("BUNDLE", args);
                startActivity(settingsIntent);
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }

    }

    private void saveFiles() {


        try {

            rootDir = new File(Constants.BROADCASTER_FILES_PATH);

            if (!rootDir.exists()) {
                rootDir.mkdir();
            }

            dir = new File(Constants.BROADCASTER_FILES_PATH + BROADCASTER_ID + "/");

            if (!dir.exists()) {
                dir.mkdir();
            }

            SaveFiles writeFiles = new SaveFiles();
            writeFiles.execute();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }


    }

    @SuppressLint("StaticFieldLeak")
    private class SaveFiles extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            progressBarLayout.setVisibility(View.VISIBLE);


        }

        @Override
        protected Long doInBackground(String... paths) {

            try {

                for (int i = 0; i < FILES.size(); i++) {

                    //https://gist.github.com/walkingError/915c73ae48882072dc0e8467a813046f   LocalSaveFiles

                    String FileSavedPath = "unknown";


                    Log.d("File saved", i + "  " + FileSavedPath);

                    if (isTextMessageAdderMode()) {
                        FileSavedPath = "";
                    } else {
                        try {
                            FileSavedPath = PathUtil.saveFileIntoExternalStorageByUri(dir, getApplicationContext(), FILES.get(i)).getAbsolutePath();

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    update_filePath_in_Temp_localFilePaths_JsonArray(i, FileSavedPath);


                }

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            System.out.println("SAVED SUCCESSFULLY!\n" + temp_localFilePaths.toString());

            progressBarLayout.setVisibility(View.GONE);

            try {
                Broadcaster_JSON.addLocalFiles(BROADCASTER_ID, temp_localFilePaths);

                if (!(isTextMessageAdderMode())) {
                    Broadcaster_JSON.addDriveFiles(BROADCASTER_ID, temp_localFilePaths);
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("Error Saving JSON!\n !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            }


            goBackOnSuccess();


        }

        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);

            Log.d("WRITING", "onProgressUpdate: " + values);

            progress_text.setText("Saving files... " + values[0] + "%");


        }
    }

    private void goBackOnSuccess() {
        Toast.makeText(getApplicationContext(), "Added successfully!", Toast.LENGTH_SHORT).show();
//        super.onBackPressed();
        Intent intent = new Intent(this, Broadcaster_ViewFiles.class);
        intent.putExtra("broadcaster_id", BROADCASTER_ID);
        startActivity(intent);
    }




    public void updateCaption(View view) throws JSONException {

        try {
            if (isBroadcastViewerMode()) {

                if (isImageVideoExtension(broadcasterViewerDefaultPosition)) {

                    if (!bottom_fragment_caption.isAdded()) {
                        bottom_fragment_caption.show(getSupportFragmentManager(), bottom_fragment_caption.getTag());
                        bottom_fragment_caption.setCancelable(false);
                    } else {
                        bottom_fragment_caption.dismiss();
                    }

                }

            } else {
                if (isImageVideoExtension(currentPage)) {

                    if (!bottom_fragment_caption.isAdded()) {
                        bottom_fragment_caption.show(getSupportFragmentManager(), bottom_fragment_caption.getTag());
                        bottom_fragment_caption.setCancelable(false);
                    } else {
                        bottom_fragment_caption.dismiss();
                    }

                }
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }


    }


}
