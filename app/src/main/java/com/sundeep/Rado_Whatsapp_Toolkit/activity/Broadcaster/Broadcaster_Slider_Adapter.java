package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.TranslateAnimation;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import com.google.android.exoplayer2.Player;
import com.jarvanmo.exoplayerview.media.SimpleMediaSource;
import com.jarvanmo.exoplayerview.ui.ExoVideoView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.OnSwipeTouchListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.ArrayList;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

public class Broadcaster_Slider_Adapter extends PagerAdapter {

    private ArrayList<Uri> FILES;
    private LayoutInflater inflater;
    private Context context;
    boolean play=true;
   // boolean isThumbNailClosed=false;
   // static VideoView audioPlayerContainer;
    int currentPosition=0;
//
//    private ArrayList<Integer> IMAGES;
//    private LayoutInflater inflater;
//    private Context context;

    public void pageChanged(int position) {
        // Do something
    }



    public Broadcaster_Slider_Adapter(Context context,ArrayList<Uri> IMAGES) {
//        this.context = context;
//        this.FILES=files;
//        inflater = LayoutInflater.from(context);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(context));
        this.context = context;
        this.FILES=IMAGES;
        inflater = LayoutInflater.from(context);



        System.out.println("Received FIles count in Adapter "+FILES.size());
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View) object);
    }



    @Override
    public int getCount() {
        return FILES.size();
    }

    @Override
    public Object instantiateItem(ViewGroup view, int position) {
        View viewLayout = inflater.inflate(R.layout.broadcaster_slider, view, false);


        assert viewLayout != null;
        final ImageView imageView = (ImageView) viewLayout
                .findViewById(R.id.image);
         VideoView audioPlayerContainer=viewLayout.findViewById(R.id.audioPlayerContainer);
        TextView play_button=viewLayout.findViewById(R.id.play_button);
         play=false;


        Uri DATA=FILES.get(position);

        File myFile = new File(DATA.toString());
        String path = myFile.getAbsolutePath();

        System.out.println("ADAPTER POSITION "+position);
        System.out.println("ADAPTER URI PATH "+DATA.getPath());
        System.out.println("ADAPTER URI DATA"+DATA.toString());
        System.out.println("FILE TYPE"+getMimeType(context,DATA));

        String fileName="Unsupported File Format";

        if(((Broadcast_Viewer)context).isBroadcastViewerMode()){

            try{
                String UriString=DATA.toString();
                String arr[]=UriString.split("/");
                fileName=arr[arr.length-1];
            }catch (Exception e){
                CrashReport.convertAndWriteExceptionToCrashReport(e,context);
                e.printStackTrace();
                fileName="Unsupported File Format";
            }


        }else {

            try{
                fileName=getFileName(context.getContentResolver(),FILES.get(((Broadcast_Viewer)context).currentPage));
            }catch (Exception e){
                CrashReport.convertAndWriteExceptionToCrashReport(e,context);
                e.printStackTrace();
                fileName="Unsupported File Format";
            }

        }


        //String fileName=getFileNameForAdapter(FILES,position);
        System.out.println("FILE NAME "+fileName);






        if(getMimeType(context,DATA).equals("jpg") ||
                getMimeType(context,DATA).equals("jpeg") ||
                    getMimeType(context,DATA).equals("gif") ||
                        getMimeType(context,DATA).equals("png") ||
                            getMimeType(context,DATA).equals("webp")){

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);

            Glide.with(context)
                    .load(DATA)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);

        }  else if(getMimeType(context,DATA).equals("mp4") ||
                         getMimeType(context,DATA).equals("3gp") ||
                            getMimeType(context,DATA).equals("3gpp") ||
                                getMimeType(context,DATA).equals("wmv")){

//            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);
//
//            play_button.setVisibility(VISIBLE);
//            audioPlayerContainer.setVisibility(View.GONE);
//
//            Glide.with(context)
//                    .load(DATA)
//                    .fitCenter()
//                    .placeholder(R.drawable.image_placeholder)
//                    .into(imageView);


            //new

            //            imageView.setVisibility(View.VISIBLE);
            audioPlayerContainer.setVisibility(VISIBLE);
            audioPlayerContainer.setVideoURI(DATA);
            audioPlayerContainer.seekTo(0);

            try {


//                Glide.with(context)
//                        .load(DATA)
//                        .fitCenter()
//                        .placeholder(R.drawable.image_placeholder)
//                        .into(imageView);
                play_button.setVisibility(View.VISIBLE);




                play_button.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        if(play){
                            audioPlayerContainer.pause();
                            play=false;
                            play_button.setVisibility(View.VISIBLE);
                        }
                        else {
                            audioPlayerContainer.start();
                            play=true;
                            play_button.setVisibility(GONE);
                        }
                    }
                });


                audioPlayerContainer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mediaPlayer) {
                        audioPlayerContainer.start();
                    }
                });



                audioPlayerContainer.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(play){
                            audioPlayerContainer.pause();
                            play=false;
                            play_button.setVisibility(View.VISIBLE);
                        }
                        else {
                            audioPlayerContainer.start();
                            play=true;
                            play_button.setVisibility(GONE);
                        }
                    }
                });





            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e,context);
                e.printStackTrace();
            }


        }
//        else if(getMimeType(context,DATA).equals("wmv")){
//
//            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);
//
//            audioPlayerContainer.setVisibility(View.GONE);
//            imageView.setVisibility(View.VISIBLE);
//            play_button.setVisibility(View.GONE);
//            Glide.with(context)
//                    .load(DATA)
//                    .fitCenter()
//                    .placeholder(R.drawable.image_placeholder)
//                    .into(imageView);
//
//            //setFileName(getFileName(context.getContentResolver(),DATA));
//
//        }
        else if(getMimeType(context,DATA).equals("zip")){


            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.zip)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);



        }  else if(getMimeType(context,DATA).equals("txt")){

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.txt)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);


        }
        else if(getMimeType(context,DATA).equals("pdf")){

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.pdf)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);


        }
        else if(getMimeType(context,DATA).equals("apk")){

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.apk)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);


        }
        else if(getMimeType(context,DATA).equals("ppt") ||
                    getMimeType(context,DATA).equals("pptx")){

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.ppt)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);


        }
        else if(getMimeType(context,DATA).equals("docx") ||
                getMimeType(context,DATA).equals("doc")){

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.doc)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);

        }
        else if(getMimeType(context,DATA).equals("xls") ||
                    getMimeType(context,DATA).equals("xlsx")  ||
                         getMimeType(context,DATA).equals("xlw") ||
                             getMimeType(context,DATA).equals("csv")){


            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.xls)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);


        }
        else if(getMimeType(context,DATA).equals("mp3") ||
                 getMimeType(context,DATA).equals("m4a")  ||
                     getMimeType(context,DATA).equals("aac") ||
                          getMimeType(context,DATA).equals("amr")){

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            Glide.with(context)
                    .load(R.drawable.audio)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);



            try{

            }catch (Exception e)
            {
                CrashReport.convertAndWriteExceptionToCrashReport(e,context);
                e.printStackTrace();
            }
        }


        else{

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);

            setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" ?? BLOCK"+" "+position);

            Glide.with(context)
                    .load(R.drawable.unknown_big)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);



        }


        view.addView(viewLayout, 0);

        return viewLayout;
    }

    private String getFileNameForAdapter(ArrayList<Uri> files, int position) {
        String fileName="Unknown";

//        position--;

        if((position-1)==-1){
            fileName=getFileName(context.getContentResolver(),files.get(files.size()-1));
        }
        else {
            fileName=getFileName(context.getContentResolver(),files.get(position-1));
        }

        return fileName;


    }

    private void setFileName(String fileName) {

//        new Handler(Looper.getMainLooper()).post(new Runnable() {
//            @Override
//            public void run() {
//                ((Broadcast_Viewer)context).add_caption.setText(fileName);
//                System.out.println("Setting "+fileName+" as filename...");
//            }
//        });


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
            CrashReport.convertAndWriteExceptionToCrashReport(e,context);
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return name;
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view.equals(object);
    }

    @Override
    public void restoreState(Parcelable state, ClassLoader loader) {
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

    public void swipeListener(View view,VideoView videoView)
    {
        view.setOnTouchListener(new OnSwipeTouchListener(context) {
            public void onSwipeTop() {
                // Toast.makeText(ImageViewerActivity.this, "top", Toast.LENGTH_SHORT).show();
            }
            public void onSwipeRight() {
                // Toast.makeText(ImageViewerActivity.this, "right", Toast.LENGTH_SHORT).show();
                System.out.println("RIGHT");
                videoView.stopPlayback();
            }
            public void onSwipeLeft() {
                // Toast.makeText(ImageViewerActivity.this, "left", Toast.LENGTH_SHORT).show();
                videoView.stopPlayback();
                System.out.println("LEFT");
            }
            public void onSwipeBottom() {


            }

        });
    }





}

//
//
//
//
// imageView.setVisibility(View.VISIBLE);
//         audioPlayerContainer.setVisibility(View.GONE);
//         audioPlayerContainer.setVideoURI(DATA);
//
//
//         try {
//
//
//         Glide.with(context)
//         .load(DATA)
//         .fitCenter()
//         .placeholder(R.drawable.image_placeholder)
//         .into(imageView);
//         play_button.setVisibility(View.VISIBLE);
//
//
//
//
//         play_button.setOnClickListener(new View.OnClickListener() {
//@Override
//public void onClick(View view) {
//
//        if(isThumbNailClosed){
//        if(play){
//        audioPlayerContainer.pause();
//        play=false;
//        play_button.setVisibility(View.VISIBLE);
//        }
//        else {
//        audioPlayerContainer.start();
//        play=true;
//        play_button.setVisibility(View.GONE);
//        }
//        }
//        else{
//        imageView.setVisibility(View.GONE);
//        audioPlayerContainer.setVisibility(View.VISIBLE);
//        play_button.setVisibility(View.GONE);
//
//        audioPlayerContainer.start();
//        }
//
//
//
//
//
//        }
//        });
//
//        imageView.setOnClickListener(new View.OnClickListener() {
//@Override
//public void onClick(View view) {
//
//        imageView.setVisibility(View.GONE);
//
//        audioPlayerContainer.setVisibility(View.VISIBLE);
//        audioPlayerContainer.start();
//        play_button.setVisibility(View.GONE);
//        isThumbNailClosed=true;
//        }
//        });
//
//        audioPlayerContainer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
//@Override
//public void onCompletion(MediaPlayer mediaPlayer) {
//        audioPlayerContainer.start();
//        }
//        });
//
//
//
//        audioPlayerContainer.setOnClickListener(new View.OnClickListener() {
//@Override
//public void onClick(View view) {
//        if(play){
//        audioPlayerContainer.pause();
//        play=false;
//        play_button.setVisibility(View.VISIBLE);
//        }
//        else {
//        audioPlayerContainer.start();
//        play=true;
//        play_button.setVisibility(View.GONE);
//        }
//        }
//        });
//
//
//
//
//
//        } catch (Exception e) {
//        e.printStackTrace();
//        }