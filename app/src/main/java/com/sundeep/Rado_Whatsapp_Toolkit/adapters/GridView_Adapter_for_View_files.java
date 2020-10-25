package com.sundeep.Rado_Whatsapp_Toolkit.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.ViewFiles_GridView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class GridView_Adapter_for_View_files extends RecyclerView.Adapter<GridView_Adapter_for_View_files.MyViewHolder> {


    public static boolean isLongPressed=false;
    public static boolean isSelectAll=false;
    //public  static CheckBox select;
    public  static  ImageView image;
    public static ArrayList<String> selectedItems=new ArrayList<String>();
    //public static List<FilesData> filesDataList_static;
    public static RelativeLayout fileName_Layout;
    public  static  TextView fileName_TV,play,folderSize;
    public static int count=0;
    public static int currentPosition=0;
    //File[] files;
    //public static File[] files_arr_static;
    ArrayList<File> new_file_list=new ArrayList<>();
    public static ArrayList<File> new_file_list_static=new ArrayList<>();
    //ViewFiles_GridView viewFilesContext=new ViewFiles_GridView();
    ViewFiles_GridView viewFilesContext;
    public static ArrayList<Integer> selectedPositions=new ArrayList<>();
 

    //List<FilesData> filesDataList;
    public GridView_Adapter_for_View_files(ArrayList<File> files, ViewFiles_GridView viewFilesContext) {
//        this.files = files;
//        files_arr_static=files;


        System.out.println("Received files in Adapter: "+files.size());
        this.new_file_list=files;
        new_file_list_static=files;
        this.viewFilesContext=viewFilesContext;
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(viewFilesContext));

    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.files_view_grid_item, viewGroup, false);
        return new MyViewHolder(itemView);
    }


    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onBindViewHolder(@NonNull GridView_Adapter_for_View_files.MyViewHolder myViewHolder, int i) {


        String file_path=new_file_list.get(i).getAbsolutePath();
        System.out.println("Processing item in adapter file path: "+file_path);
//        Random rnd = new Random();
//        int currentColor = Color.argb(255, rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));
//        myViewHolder.parent.setBackgroundColor(currentColor);
        myViewHolder.name.setText(file_path);
        File imagefile=new File(file_path.toString());

        //currentPosition=i;
        Path path = Paths.get(file_path);
        FileTime fileTime=null;
        try {
             fileTime= Files.getLastModifiedTime(path);
        } catch (IOException e) {
            e.printStackTrace();
        }

        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy - hh:mm:ss");
       // System.out.println("LAST MODIFIED "+dateFormat.format(fileTime.toMillis()));

       // System.out.println("LAST MODIFIED "+new_file_list.get(i).lastModified());


        String extension = "";
        try {
            extension = file_path.substring(file_path.lastIndexOf("."));
        }
        catch (Exception e)
        {
            CrashReport.convertAndWriteExceptionToCrashReport(e, viewFilesContext);
            System.out.println("error "+file_path);
        }

       // supported file formats : .jpg,jpeg,png,webp,gif,mp4,wmv,3gp,pdf,doc,docx,apk,txt,mp3,zip,csv,xls,xlsx,ppt,pptx

        if(new File(file_path).isDirectory())
        {

            folderSize.setVisibility(View.VISIBLE);             //new Functionality
            folderSize.setText(getSize(new File(file_path)));  //new Functionality

            viewFilesContext.loadFolderLogo();
            //viewFilesActivity.getApplicationContext().loadFolderLogo();
           // ViewFiles_GridView.loadFolderLogo();
            fileName_Layout.setVisibility(View.VISIBLE);
            fileName_TV.setText(new File(file_path).getName());
        }
        else{

            folderSize.setVisibility(View.GONE);

            if(extension.toLowerCase().equals(".jpg") || extension.toLowerCase().equals(".jpeg") || extension.toLowerCase().equals(".png")  || extension.toLowerCase().equals(".webp"))
            {

               // System.out.println(file_path);
               viewFilesContext.loadImageFromPicasso(file_path);
            }
            else if( extension.toLowerCase().equals(".gif"))
            {
                //System.out.println(file_path);
               viewFilesContext.loadGIFFromGlide(file_path);
            }
            else if(extension.toLowerCase().equals(".mp4") || extension.toLowerCase().equals(".wmv") || extension.toLowerCase().equals(".3gp") )
            {

//            Bitmap bitmap=ThumbnailUtils.createVideoThumbnail(file_path,MediaStore.Video.Thumbnails.MINI_KIND);
//            image.setImageBitmap(bitmap);
//            play.setVisibility(View.VISIBLE);

               viewFilesContext.loadGIFFromGlide(file_path);
                play.setVisibility(View.VISIBLE);
            }
            else if( extension.toLowerCase().equals(".pdf") || extension.toLowerCase().equals(".docx") || extension.toLowerCase().equals(".doc") || extension.toLowerCase().equals(".apk")  || extension.toLowerCase().equals(".txt") )
            {

                fileName_Layout.setVisibility(View.VISIBLE);
                Path p = Paths.get(file_path);
                String file_name = p.getFileName().toString();
                fileName_TV.setText(file_name.substring(0,file_name.indexOf(".")));

               viewFilesContext.loadOtherFileFormats(file_path);
            }
            else if( extension.toLowerCase().equals(".mp3") ||  extension.toLowerCase().equals(".m4a")  ||  extension.toLowerCase().equals(".aac")  ||  extension.toLowerCase().equals(".amr"))
            {
                fileName_Layout.setVisibility(View.VISIBLE);
                Path p = Paths.get(file_path);
                String file_name = p.getFileName().toString();
                fileName_TV.setText(file_name.substring(0,file_name.indexOf(".")));

               viewFilesContext.loadOtherFileFormats(file_path);
            }
            else if( extension.toLowerCase().equals(".zip") || extension.toLowerCase().equals(".ppt") || extension.toLowerCase().equals(".pptx") || extension.toLowerCase().equals(".xls") || extension.toLowerCase().equals(".xlsx") || extension.toLowerCase().equals(".xlw")|| extension.toLowerCase().equals(".csv"))
            {
                fileName_Layout.setVisibility(View.VISIBLE);
                Path p = Paths.get(file_path);
                String file_name = p.getFileName().toString();
                fileName_TV.setText(file_name.substring(0,file_name.indexOf(".")));

               viewFilesContext.loadOtherFileFormats(file_path);
            }
            else{
                try{
                    System.out.println("Skipped"+extension);


                    Path p = Paths.get(file_path);
                    String file_name = p.getFileName().toString();
                    if(file_name.substring(0,file_name.indexOf(".")).length()!=0)
                    {
                        fileName_Layout.setVisibility(View.VISIBLE);
                        fileName_TV.setText(file_name.substring(0,file_name.indexOf(".")));
                    }
                    else{

                        fileName_Layout.setVisibility(View.VISIBLE);
                        fileName_TV.setText("Unknown file format");
                    }

                   viewFilesContext.loadOtherFileFormats(file_path);

                }catch (Exception e)
                {       CrashReport.convertAndWriteExceptionToCrashReport(e, viewFilesContext);

                }

            }
        }





                myViewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(!isLongPressed)
                {
                   // Toast.makeText(ViewFiles_GridView.context,file_path+"\n"+ myViewHolder.getAdapterPosition(),Toast.LENGTH_SHORT).show();

//                    try {
//                        Toast.makeText(ViewFiles_GridView.context,file_path+"\n"+ dateFormat.format(Files.getLastModifiedTime(path).toMillis()),Toast.LENGTH_SHORT).show();
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                    }

                    if(new File(file_path).isDirectory())
                    {
                        Intent in = new Intent(ViewFiles_GridView.context,ViewFiles_GridView.class);
                        in.putExtra("title",new File(file_path).getName().toUpperCase());
                        in.putExtra("path",file_path);
                        in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ViewFiles_GridView.context.startActivity(in);
                    }
                    else{
                       viewFilesContext.openFile(file_path,myViewHolder.getAdapterPosition());
                    }


                }
                else{
                    System.out.println("ENABLE");
                    //this.select.setChecked(true);


                    if(myViewHolder.select.isChecked()){

                        myViewHolder.select.setChecked(false);
                        myViewHolder.select.setVisibility(View.GONE);
                    }else{
                        myViewHolder.select.setChecked(true);
                        myViewHolder.select.setVisibility(View.VISIBLE);
                    }
                }


            }
        });

        myViewHolder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {

//                Toast.makeText(ViewFiles_GridView.context,"Long Pressed"+myViewHolder.name.getText().toString(),Toast.LENGTH_SHORT).show();
//
                isLongPressed=true;

                //new
                myViewHolder.select.setVisibility(View.VISIBLE);
                //GridView_Adapter_for_View_files.this.notify();
                //viewFilesContext.enableSelect();

                currentPosition= myViewHolder.getAdapterPosition()-10;

                try
                {
                   viewFilesContext.showMenu();

                }catch (Exception e)
                {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, viewFilesContext);
                      System.out.println("ERROR :"+e);
                }


                return false;
            }
        });

        myViewHolder.select.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {


               if(b)
               {
                   addToList(myViewHolder.name.getText().toString());
                   selectedPositions.add(myViewHolder.getAdapterPosition());

                   if(selectedItems.size()==0)
                   {
                       viewFilesContext.menu_selected_count_TV.setText(" ");

                   }else if(selectedItems.size()==1)
                   {
                      viewFilesContext.menu_selected_count_TV.setText(selectedItems.size()+" item");
                   }

                   else {
                      viewFilesContext.menu_selected_count_TV.setText(selectedItems.size()+" items");
                   }

                   System.out.println("Added: Pos="+myViewHolder.getAdapterPosition()+" "+myViewHolder.name.getText().toString());

               }
               else{
                   removeFromList(myViewHolder.name.getText().toString());
                   removePositionFromList(myViewHolder.getAdapterPosition());

                   if(selectedItems.size()==0)
                   {
                      viewFilesContext.menu_selected_count_TV.setText(" ");

                   }else if(selectedItems.size()==1)
                   {
                      viewFilesContext.menu_selected_count_TV.setText(selectedItems.size()+" item");
                   }
                   else {
                      viewFilesContext.menu_selected_count_TV.setText(selectedItems.size()+" items");
                   }

                   isSelectAll=false;

                   System.out.println("Removed: Pos="+myViewHolder.getAdapterPosition()+" "+myViewHolder.name.getText().toString());
               }
            }
        });




/*        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 200, 0);
        anim2.setDuration(400);
        myViewHolder.itemView.setAnimation(anim2);*/



    }

    private void addToList(String toString) {
        selectedItems.add(toString);
    }

    private void removeFromList(String path) {
        for(int i=0;i<selectedItems.size();i++)
        {
            if(selectedItems.get(i).toString().equals(path))
            {
                selectedItems.remove(i);
            }
        }
    }

    private void removePositionFromList(Integer position) {
        for(int i=0;i<selectedPositions.size();i++)
        {
            if(selectedPositions.get(i)==position)
            {
                selectedPositions.remove(i);
            }
        }
    }

    @Override
    public int getItemCount() {
        return new_file_list.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView name,age;
        LinearLayout parent;
        CheckBox select;

        public MyViewHolder(View itemView) {
            super(itemView);
            parent = itemView.findViewById(R.id.parent);
            name = itemView.findViewById(R.id.name);
            image=itemView.findViewById(R.id.imageView);
            select=itemView.findViewById(R.id.select);
            play=itemView.findViewById(R.id.play);
            fileName_Layout=itemView.findViewById(R.id.fileName_layout);
            fileName_TV=itemView.findViewById(R.id.fileName_TV);
            folderSize=itemView.findViewById(R.id.folderSize);

            System.out.println("Initializing");
            if(isLongPressed)
            {
                //select.setVisibility(View.VISIBLE);

                if(isSelectAll)
                {
                    select.setVisibility(View.VISIBLE);
                    select.setChecked(true);
                }
                else{
                    select.setVisibility(View.GONE);
                }

            }
            else{
                select.setVisibility(View.INVISIBLE);
                select.setChecked(false);
            }




        }
    }


    public boolean isVideo(String path){
        boolean result=false;
        String[] arr=path.split(".");

        if(arr.length!=0)
        {
            if(arr[arr.length-1].toLowerCase().contains("mp4")  || arr[arr.length-1].toLowerCase().contains("3gp") || arr[arr.length-1].toLowerCase().contains("wmv") )
            {
                result=true;
            }
        }

        return result;
    }


    public  void select(){
        if(isSelectAll)
        {
            selectedItems.clear();

            for(int i=0;i<new_file_list_static.size();i++)
            {
                selectedItems.add(new_file_list_static.get(i).getAbsolutePath());
            }


            if(selectedItems.size()==0)
            {
               viewFilesContext.menu_selected_count_TV.setText(" ");

            }else if(selectedItems.size()==1)
            {
               viewFilesContext.menu_selected_count_TV.setText(selectedItems.size()+" item");
            }
            else {
               viewFilesContext.menu_selected_count_TV.setText(selectedItems.size()+" items");
            }
        }
        else {
            selectedItems.clear();
           viewFilesContext.menu_selected_count_TV.setText("");
        }
    }



    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }


    public String getSize(File dir){
        String size="";

        long KB_SIZE=getFolderSize(dir);
        size=convertToStringRepresentation(KB_SIZE);

        return size.trim();
    }


    public long getFolderSize(File dir) {
        long size = 0;


        if(dir.exists())
        {
            for (File file : dir.listFiles()) {
                if (file.isFile()) {
                    //System.out.println(file.getName() + " " + file.length());
                    size += file.length();
                }
                else
                    size += getFolderSize(file);
            }
        }
        else{
            size=0;

        }


        return size;
    }

    public static String convertToStringRepresentation(final long value){

        long K = 1024;
        final long M = K * K;
        final long G = M * K;
        final long T = G * K;
        final long[] dividers = new long[] { T, G, M, K, 1 };
        final String[] units = new String[] { "TB", "GB", "MB", "KB", "B" };
        if(value < 1)
            return "Empty";
        String result = null;
        for(int i = 0; i < dividers.length; i++){
            final long divider = dividers[i];
            if(value >= divider){
                result = format(value, divider, units[i]);
                break;
            }
        }

        if(result==null)
        {
            result="";
        }

        return result;
    }

    private static String format(final long value,
                                 final long divider,
                                 final String unit){
        final double result =
                divider > 1 ? (double) value / (double) divider : (double) value;
        return new DecimalFormat("#,##0.#").format(result) + " " + unit;
    }

}
