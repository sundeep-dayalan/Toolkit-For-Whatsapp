package com.sundeep.Rado_Whatsapp_Toolkit.activity.FileViewer;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Parcelable;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import com.jsibbold.zoomage.ZoomageView;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcast_Viewer;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

public class FileViewer_Adapter extends PagerAdapter {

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

    public FileViewer_Adapter(Context context,ArrayList<Uri> IMAGES) {


        this.context = context;
        this.FILES=IMAGES;
        inflater = LayoutInflater.from(context);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(context));
        System.out.println("Received FIles count in Adapter "+FILES.size());
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View) object);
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



    @Override
    public int getCount() {
        return FILES.size();
    }

    @Override
    public Object instantiateItem(ViewGroup view, int position) {
        View viewLayout = inflater.inflate(R.layout.fileviewer_slider, view, false);


        assert viewLayout != null;
        final ZoomageView imageView =   viewLayout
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

        if(((All_Format_File_Viewer)context).isFileViewerMode()){

            try{
                String UriString=DATA.toString();
                String arr[]=UriString.split("/");
                fileName=arr[arr.length-1];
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

            imageView.setZoomable(true);

        }  else if(getMimeType(context,DATA).equals("mp4") ||
                getMimeType(context,DATA).equals("3gp") ||
                getMimeType(context,DATA).equals("3gpp") ||
                getMimeType(context,DATA).equals("wmv")){

            imageView.setZoomable(false);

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
        else if(getMimeType(context,DATA).equals("zip")){


            imageView.setZoomable(false);
            //setFileName(fileName);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);
            Glide.with(context)
                    .load(R.drawable.zip)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);



        }  else if(getMimeType(context,DATA).equals("txt")){

            imageView.setZoomable(false);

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

            imageView.setZoomable(false);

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

            imageView.setZoomable(false);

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

            imageView.setZoomable(false);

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

            imageView.setZoomable(false);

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


            imageView.setZoomable(false);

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

            imageView.setZoomable(false);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" BLOCK"+" "+position);

            Glide.with(context)
                    .load(R.drawable.audio)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);


        }


        else{

            audioPlayerContainer.setVisibility(View.GONE);
            play_button.setVisibility(View.GONE);

            imageView.setZoomable(false);

            System.out.println("ENTERING "+getMimeType(context,DATA)+" ?? BLOCK"+" "+position);

            Glide.with(context)
                    .load(R.drawable.unknown_big)
                    .fitCenter()
                    .placeholder(R.drawable.image_placeholder)
                    .into(imageView);



        }

//        imageView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                System.out.println("CLICKED " );
//                ((All_Format_File_Viewer)view.getContext()).toggleHeadersFooters(false);
//
//            }
//        });



        view.addView(viewLayout, 0);

        return viewLayout;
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



}
