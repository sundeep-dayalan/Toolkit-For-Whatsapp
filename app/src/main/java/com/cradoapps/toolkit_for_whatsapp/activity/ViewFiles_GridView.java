package com.cradoapps.toolkit_for_whatsapp.activity;


import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.view.animation.TranslateAnimation;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.DoubleClickPreventer;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.FileViewer.All_Format_File_Viewer;
import com.cradoapps.toolkit_for_whatsapp.adapters.GridView_Adapter_for_View_files;
import com.cradoapps.toolkit_for_whatsapp.Bottom_Fragment.sort_viewfiles;
import com.wang.avi.AVLoadingIndicatorView;

import java.io.File;
import java.io.FileFilter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class ViewFiles_GridView extends AppCompatActivity {

    public RecyclerView recyclerView;
    public GridView_Adapter_for_View_files gridView_adapter_for_view_files;
    private static final int CONFIRM_TO_DELETE = 1;
    //public static List filesList = new ArrayList<>();


    public String ROOT_FOLDER = "WhatsApp";
    @SuppressLint("StaticFieldLeak")
    public static Context context;

//    public static String WHATSAPP_MEDIA="/"+ROOT_FOLDER;

    public String WHATSAPP_MEDIA_PHOTOS = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Images/Sent";
    public String WHATSAPP_MEDIA_DOCUMENTS = Constants.get_WHATSAPP_CACHE_DIRECTORY_ROOT() + "/" + ROOT_FOLDER + "/Media/WhatsApp Documents";

    // public static String directoryPath= WHATSAPP_MEDIA_PHOTOS;
    // public static String directoryPath= Environment.getExternalStorageDirectory()+"/"+"Rado"+"/"+"Testfiles";
    //public static String directoryPath= WHATSAPP_MEDIA_DOCUMENTS;
    public String directoryPath;

    public String header = "My Files";

    TextView headerText,sort_btn;
    Typeface customFont, sans;

    public RelativeLayout menu_layout;
    public TextView menu_selectall, menu_selected_count_TV, menu_share, menu_delete, menu_cancel, menu_delete_TV, menu_share_TV;
    public static boolean isAllItemsSelected = false, editMode = false;
    public CardView bottom_menu;
    public boolean go_back = false;
    public static File[] files_arr;
    File[] directories_arr;
    sort_viewfiles bottom_bar;
    //public static String availableYears[];
    public boolean newestOnTop = true;
    public boolean yearSort = false;
    public String searchYear = "2020";
    public ArrayList<String> availableYears = new ArrayList<>();
    boolean firstTime = true;
    int iteration = 0;
    File parentDir;
    int Progress_iteration = 0;
    ArrayList<File> both;
    AVLoadingIndicatorView avi;
    RelativeLayout progressBarLayout;
    TextView progressText;
    //boolean isDeleting=false;
    //GridView_Adapter_for_View_files grid_Layout=new GridView_Adapter_for_View_files(null);
    static int directoryCount = 0;


    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_files_grid_view);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        context = getApplicationContext();


        both = new ArrayList<>();


        headerText = findViewById(R.id.header_text);
        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        sans = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        headerText.setTypeface(customFont);
        menu_layout = findViewById(R.id.menu);
        menu_selectall = findViewById(R.id.menu_selectall);
        menu_selectall.setTypeface(sans);
        menu_selected_count_TV = findViewById(R.id.menu_selected_count);
        menu_selected_count_TV.setTypeface(sans);
        menu_share = findViewById(R.id.menu_share);
        menu_delete = findViewById(R.id.menu_delete);
        menu_cancel = findViewById(R.id.menu_cancel);
        menu_cancel.setTypeface(sans);
        menu_delete_TV = findViewById(R.id.menu_delete_TV);
        menu_delete_TV.setTypeface(sans);
        menu_share_TV = findViewById(R.id.menu_share_TV);
        menu_share_TV.setTypeface(sans);
        bottom_menu = findViewById(R.id.bottom_menu);
        bottom_bar = new sort_viewfiles();
        avi = findViewById(R.id.avi);
        progressBarLayout = findViewById(R.id.progressBarLayout);
        progressText = findViewById(R.id.progress_text);
        progressText.setTypeface(sans);
        sort_btn=findViewById(R.id.sort_btn);


        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        headerText.setText(title);

        directoryPath = intent.getStringExtra("path");


        go_back = intent.getBooleanExtra("go_back", false);

        parentDir = null;

        if (directoryPath != null) {
            parentDir = new File(directoryPath);
        }


//        Async_getDirectories_andFiles asyncTask=new Async_getDirectories_andFiles();
//        asyncTask.execute(directoryPath);
        getDirFiles();

        GridView_Adapter_for_View_files.isLongPressed = false;


    }

    public void getDirFiles() {

        try {
            //if(bottom_bar.isAdded()){
                bottom_bar.dismiss();
            //}

        } catch (Exception e) {

            //CrashReport.convertAndWriteExceptionToCrashReport(e, this);
        }

        Progress_iteration = 0;
        both.clear();
        directoryCount = 0;

        runOnUiThread(new Runnable() {

            @Override
            public void run() {


                try {
                    //progressDialog.setMessage("Fetching files ...");
                    // progressDialog.show();

                    showProgressDiolog();
                    messageProgressDiolog("Fetching files ...");
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    System.out.println("ERROR Showing Progress " + e);
                }
            }
        });


        try {
            Async_getDirectories_andFiles asyncTask = new Async_getDirectories_andFiles();
            asyncTask.execute(directoryPath);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Error in fethcing DIr files");
        }

    }


    public void getFiles() {


        try {
            // progressDialog.show();

            AsyncTaskgetFiles asyncTask = new AsyncTaskgetFiles();
            asyncTask.execute(directoryPath);
            System.out.println("Started to fetch files");
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Failed to fetch files\n" + e);
        }

    }

//    public void test(View view) {
//        if(GridView_Adapter_for_View_files.selectedItems!=null)
//      System.out.println("SIZE: " +GridView_Adapter_for_View_files.selectedItems.size());
//        else{
//            System.out.println("SIZE: null");
//        }
//    }

    @Override
    public void onBackPressed() {
        finish();

        if (go_back) {
            Intent in = new Intent(ViewFiles_GridView.this, HomeActivity.class);
            startActivity(in);

            Async_deleteGlideCache asyncTask = new Async_deleteGlideCache();
            asyncTask.execute();

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Glide.get(ViewFiles_GridView.this).clearMemory();
                }
            });
//            filesList.clear();
        } else {

            Async_deleteGlideCache asyncTask = new Async_deleteGlideCache();
            asyncTask.execute();

            super.onBackPressed();

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Glide.get(ViewFiles_GridView.this).clearMemory();
                }
            });


//            filesList.clear();
        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Runtime.getRuntime().gc();
        finish();
    }

    public void goBack(View view) {

        finish();

        if (go_back) {
            Intent in = new Intent(ViewFiles_GridView.this, HomeActivity.class);
            startActivity(in);

            Async_deleteGlideCache asyncTask = new Async_deleteGlideCache();
            asyncTask.execute();

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Glide.get(ViewFiles_GridView.this).clearMemory();
                }
            });
//            filesList.clear();
        } else {
            Async_deleteGlideCache asyncTask = new Async_deleteGlideCache();
            asyncTask.execute();

            super.onBackPressed();

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Glide.get(ViewFiles_GridView.this).clearMemory();
                }
            });

//            filesList.clear();du
        }


        // recyclerView.scrollToPosition(100);

    }

    public void closeMenu(View view) {
        cancel();

    }

    public void cancel() {
        // menu_layout.setVisibility(View.GONE);
        GridView_Adapter_for_View_files.isLongPressed = false;
        update();
        menu_selected_count_TV.setText("");
        menu_selectall.setText("Select");
        isAllItemsSelected = false;

//        Animation aniSlide = AnimationUtils.loadAnimation(context,R.anim.slide_down);
//        bottom_menu.startAnimation(aniSlide);
        TranslateAnimation anim = new TranslateAnimation(0, 0, 0, 200);
        anim.setDuration(350);
        bottom_menu.setAnimation(anim);
        bottom_menu.setVisibility(View.GONE);

        menu_cancel.setVisibility(View.GONE);


        if (both.size() == 0) {
            menu_selectall.setText("No items found");
            sort_btn.setVisibility(View.GONE);
        } else if (both.size() == 1) {
            menu_selectall.setText(both.size() + " item");
            sort_btn.setVisibility(View.VISIBLE);
        } else {
            menu_selectall.setText(both.size() + " items");
            sort_btn.setVisibility(View.VISIBLE);
        }

        menu_selected_count_TV.setVisibility(View.GONE);
        editMode = false;
    }

    public void enableSelect(View view) {

        if (editMode) {
            if (isAllItemsSelected) {
                enableSelect();
                GridView_Adapter_for_View_files.isSelectAll = false;
                //Toast.makeText(getApplicationContext(),"SELECT",Toast.LENGTH_SHORT).show();
                menu_selectall.setText("Select all");
                isAllItemsSelected = false;
                gridView_adapter_for_view_files.select();
            } else {
                GridView_Adapter_for_View_files.isSelectAll = true;
                selectAll();
                menu_selectall.setText("Deselect all");
                isAllItemsSelected = true;
                gridView_adapter_for_view_files.select();
                //Toast.makeText(getApplicationContext(), "SELECTED " + GridView_Adapter_for_View_files.selectedItems.size(), Toast.LENGTH_SHORT).show();
                //Toast.makeText(getApplicationContext(), "BOTH " + both.size(), Toast.LENGTH_SHORT).show();

            }
        }


    }

    public void share(View view) {

        if (GridView_Adapter_for_View_files.selectedItems.size() == 0) {
            Toast.makeText(getApplicationContext(), "No selection", Toast.LENGTH_SHORT).show();
        } else {
            shareFiles(GridView_Adapter_for_View_files.selectedItems);
        }

    }

    public void delete(View view) {

        DoubleClickPreventer.preventTwoClick(view);

        if (GridView_Adapter_for_View_files.selectedItems.size() == 0) {
            Toast.makeText(getApplicationContext(), "No selection", Toast.LENGTH_SHORT).show();
        } else {

                AppNotice notice = new AppNotice(ViewFiles_GridView.this);
                notice.setCancelable(true);
                notice.setGravityCenter();
                notice.askForConfirmationToMyFiles(ViewFiles_GridView.this,
                        Constants.approachingClassForConfirmToDelete_MY_FILES);


        }

    }


    private class AsyncTaskgetFiles extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @RequiresApi(api = Build.VERSION_CODES.N)
        @Override
        protected Long doInBackground(String... paths) {

            File file = new File(paths[0]);


            if (yearSort) {
                getYearFiles(searchYear);

                System.out.println("Getting Year based Photos");
            } else {
                if (newestOnTop) {
                    Arrays.sort(files_arr, Comparator.comparingLong(File::lastModified).reversed());

                    System.out.println("Getting Latest Photos");


                } else {

                    Arrays.sort(files_arr, Comparator.comparingLong(File::lastModified));

                    System.out.println("Getting oldest Photos");
                }
            }


            return null;

            //return getFolderCount(file);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


//            Arrays.sort( filesList.toArray(new String[filesList.size()]), new Comparator(){
//                public int compare(Object o1, Object o2) {
//
//                    if (((File)o1).lastModified() > ((File)o2).lastModified()) {
//                        return -1;
//                    } else if (((File)o1).lastModified() < ((File)o2).lastModified()) {
//                        return +1;
//                    } else {
//                        return 0;
//                    }
//                }
//            });


            //String[] both = ArrayUtils.addAll(directories_arr, files_arr);
            //ArrayList<File> both=new ArrayList<>();


            System.out.println("yearSort: " + yearSort);

            try {
                if (yearSort) {
                    both.addAll(Arrays.asList(files_arr));
                } else {

                    both.addAll(Arrays.asList(directories_arr));
                    both.addAll(Arrays.asList(files_arr));
                }
            } catch (Exception exception) {
                CrashReport.convertAndWriteExceptionToCrashReport(exception,ViewFiles_GridView.this);
                exception.printStackTrace();
            }

            //String [] concatedArgs = new String[directories_arr.length+files_arr.length];
            // String[] concatedArgs = both.toArray(new String[directories_arr.length+files_arr.length]);


            recyclerView = findViewById(R.id.recycler_view);
            recyclerView.setNestedScrollingEnabled(false);
            gridView_adapter_for_view_files = new GridView_Adapter_for_View_files(both, ViewFiles_GridView.this);
            RecyclerView.LayoutManager manager = new GridLayoutManager(ViewFiles_GridView.this, 4);
            recyclerView.setLayoutManager(manager);
            // recyclerView.addItemDecoration(new DividerItemDecoration(ViewFiles_GridView.this, LinearLayoutManager.VERTICAL));
            recyclerView.setAdapter(gridView_adapter_for_view_files);

            runOnUiThread(new Runnable() {

                @Override
                public void run() {

                    //progressDialog.hide();

                    dismissProgressDiolog();

                }
            });


            if (both.size() == 0) {
                menu_selectall.setText("No items found");
                sort_btn.setVisibility(View.GONE);


            } else if (both.size() == 1) {
                menu_selectall.setText(both.size() + " item");
                sort_btn.setVisibility(View.VISIBLE);

            } else {
                menu_selectall.setText(both.size() + " items");
                sort_btn.setVisibility(View.VISIBLE);
            }


            if (firstTime) {
                getAvailableYears_for_sort();
                firstTime = false;
            }


        }
    }

    public class FileLmWrapper implements Comparable<FileLmWrapper> {
        public final File f;
        public final long lastModified;

        public FileLmWrapper(File f) {
            this.f = f;
            lastModified = f.lastModified();
        }

        public int compareTo(FileLmWrapper other) {
            return Long.compare(this.lastModified, other.lastModified);
        }
    }


    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getAvailableYears_for_sort() {

        try {
            if (files_arr != null) {
                for (int i = 0; i < files_arr.length; i++) {
                    Path path = Paths.get(files_arr[i].getAbsolutePath());
                    FileTime fileTime = null;
                    try {
                        fileTime = Files.getLastModifiedTime(path);
                    } catch (IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                    String date = dateFormat.format(fileTime.toMillis());
                    String date_arr[] = date.split("/");

                    if (!availableYears.contains(date_arr[2])) {

                        System.out.println("FOUND " + date_arr[2]);
                        availableYears.add(date_arr[2]);
                    }
                    // System.out.println("LAST MODIFIED "+dateFormat.format(fileTime.toMillis()));
                }
            }
        } catch (Exception exception) {
            CrashReport.convertAndWriteExceptionToCrashReport(exception,ViewFiles_GridView.this);
            exception.printStackTrace();
        }


    }


    public void getYearFiles(String year) {

        System.out.println("Searching for " + searchYear);

        files_arr = null;

        //File parentDir = new File(directoryPath);

        File parentDir = new File(directoryPath);
        files_arr = parentDir.listFiles(new FileFilter() {
            @Override
            public boolean accept(File file) {
                return file.isFile() || file.isDirectory();
            }
        });

        System.out.println("File count " + files_arr.length);


        files_arr = parentDir.listFiles(new FilenameFilter() {


            @RequiresApi(api = Build.VERSION_CODES.O)
            public boolean accept(File dir, String name) {

                System.out.println("ITERATION " + iteration);
                System.out.println("LOOP File count " + files_arr.length);

                boolean result = false;

                Path path = Paths.get(files_arr[iteration].getAbsolutePath());
                FileTime fileTime = null;
                try {
                    fileTime = Files.getLastModifiedTime(path);
                } catch (IOException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

                DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                String date = dateFormat.format(fileTime.toMillis());
                String date_arr[] = date.split("/");

//                String date_str=dateFormat.format(fileTime.toMillis());

                if (year.equals(date_arr[2])) {
                    result = true;

                    System.out.println("PASSING LAST MODIFIED " + date_arr[2]);
                } else {
                    result = false;
                    System.out.println("FAILING LAST MODIFIED " + date_arr[2]);
                }

                if (files_arr[iteration].isDirectory()) {
                    result = false;
                }

                iteration++;


                return result;
            }
        });

        System.out.println("Final File count " + files_arr.length);

        iteration = 0;
    }


    public void selectAll() {

        GridView_Adapter_for_View_files.isLongPressed = true;
//        filesList.clear();
        File ff = new File(directoryPath);
        //getFolderCount(ff);
        recyclerView.removeAllViews();
        gridView_adapter_for_view_files.notifyDataSetChanged();


        recyclerView.scrollToPosition(GridView_Adapter_for_View_files.currentPosition);
    }

    public void enableSelect() {


        GridView_Adapter_for_View_files.isLongPressed = true;
//        filesList.clear();
        //File ff=new File(directoryPath);
        //getFolderCount(ff);
        recyclerView.removeAllViews();
        gridView_adapter_for_view_files.notifyDataSetChanged();
        recyclerView.setAdapter(gridView_adapter_for_view_files);

        recyclerView.scrollToPosition(GridView_Adapter_for_View_files.currentPosition);
    }

    public void update() {

//        filesList.clear();
        //File ff=new File(directoryPath);
        //getFolderCount(ff);
        recyclerView.removeAllViews();
        gridView_adapter_for_view_files.notifyDataSetChanged();
        recyclerView.setAdapter(gridView_adapter_for_view_files);
        recyclerView.scrollToPosition(GridView_Adapter_for_View_files.currentPosition);
    }


    public void loadImageFromPicasso(String path) {
        //  progressDialog.hide();
//        Picasso.get()
//                .load(new File(path)) // Add this
//                .config(Bitmap.Config.RGB_565)                        //glide is loading faster
//                .placeholder(R.drawable.image_placeholder)
//                .fit().centerCrop()
//                .into(GridView_Adapter_for_View_files.image);


        //new
        Glide.with(context)
                .load(new File(path))
                .placeholder(R.drawable.image_placeholder)
                .into(GridView_Adapter_for_View_files.image);

        //new
    }

    public void loadFolderLogo() {
        // progressDialog.hide();

        //new
//        Picasso.get()
//                .load(R.drawable.folder_logo) // Add this
//                .config(Bitmap.Config.RGB_565)                        //glide is loading faster
//                .placeholder(R.drawable.image_placeholder)
//                .into(GridView_Adapter_for_View_files.image);


        Glide.with(context)
                .load(R.drawable.folder_logo)
                .placeholder(R.drawable.image_placeholder)
                .fitCenter()
                .into(GridView_Adapter_for_View_files.image);

        //new
    }

    public void loadGIFFromGlide(String path) {

        // progressDialog.hide();

        Glide.with(context)
                .load(new File(path))
                .placeholder(R.drawable.image_placeholder)
                .into(GridView_Adapter_for_View_files.image);
    }

    public void loadOtherFileFormats(String path) {

        // progressDialog.hide();

        String extension = "";
        try {
            extension = path.substring(path.lastIndexOf("."));
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("error " + path);
        }

        if (extension.toLowerCase().equals(".pdf")) {
//            Picasso.get()
//                    .load(R.drawable.pdf) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.pdf)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".docx")) {
//            Picasso.get()
//                    .load(R.drawable.docx) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.docx)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".doc")) {
//            Picasso.get()
//                    .load(R.drawable.doc) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.doc)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);


            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".apk")) {
//            Picasso.get()
//                    .load(R.drawable.apk) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.apk)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".txt")) {
//            Picasso.get()
//                    .load(R.drawable.txt) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.txt)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            // System.out.println(path);
        } else if (extension.toLowerCase().equals(".mp3") || extension.toLowerCase().equals(".m4a") || extension.toLowerCase().equals(".aac") || extension.toLowerCase().equals(".amr")) {
//            Picasso.get()
//                    .load(R.drawable.audio) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.audio)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".zip")) {
//            Picasso.get()
//                    .load(R.drawable.zip) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.zip)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".ppt") || extension.toLowerCase().equals(".pptx")) {
//            Picasso.get()
//                    .load(R.drawable.ppt) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.ppt)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else if (extension.toLowerCase().equals(".xls") || extension.toLowerCase().equals(".xlsx") || extension.toLowerCase().equals(".xlw") || extension.toLowerCase().equals(".csv")) {
//            Picasso.get()
//                    .load(R.drawable.xls) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.xls)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        } else {
//            Picasso.get()
//                    .load(R.drawable.unknown) // Add this
//                    .config(Bitmap.Config.RGB_565)
//                    .fit().centerCrop()
//                    .into(GridView_Adapter_for_View_files.image);

            Glide.with(context)
                    .load(R.drawable.unknown)
                    .placeholder(R.drawable.image_placeholder)
                    .fitCenter()
                    .into(GridView_Adapter_for_View_files.image);

            //System.out.println(path);
        }
    }

    public void showMenu() {

        System.out.println("Menu showing 1 ");

        menu_layout.setVisibility(View.VISIBLE);
//        bottom_menu.setVisibility(View.VISIBLE);
//        Animation aniSlide = AnimationUtils.loadAnimation(context,R.anim.slide_up);
//        bottom_menu.startAnimation(aniSlide);

        menu_cancel.setVisibility(View.VISIBLE);
        menu_selected_count_TV.setVisibility(View.VISIBLE);
        //menu_selected_count_TV.setText("");
        // menu_selectall.setText("Select");

        System.out.println("Menu showing 2");

        menu_selectall.setText("Select all");

        GridView_Adapter_for_View_files.selectedItems.clear();

        System.out.println("Menu showing 3");

        bottom_menu.setVisibility(View.VISIBLE);
        TranslateAnimation anim = new TranslateAnimation(0, 0, 200, 0);
        anim.setDuration(200);
        bottom_menu.setAnimation(anim);
        editMode = true;

        System.out.println("Menu showing 4");

    }

    public void shareFiles(ArrayList<String> list) {
        ArrayList<Uri> uris = new ArrayList<>();
        ArrayList<CharSequence> desc = new ArrayList<>();
        desc.add("1T");
        desc.add("2T");

        String desc_arr[] = new String[2];
        desc_arr[0] = "Test1";
        desc_arr[1] = "Test2";


        for (int i = 0; i < list.size(); i++) {

            File file = new File(list.get(i));
            Uri fileURI = FileProvider.getUriForFile(
                    context,
                    context
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);
        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

        String[] mimeTypes = {"image/*", "video/*", "application/*", "text/*", "audio/*", "application/vnd.android.package-archive"};
        intent.setType("*/*");
        // intent.setPackage("com.whatsapp");   // restrict to whatsapp
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        //intent.putExtra(Intent.EXTRA_SUBJECT, "Subject");   //new
        //intent.putExtra(Intent.EXTRA_TEXT, "I'm the body.");    //new
        //intent.putCharSequenceArrayListExtra(Intent.EXTRA_TEXT, desc);  //new
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivity(Intent.createChooser(intent, "Sharing " + list.size() + " files.."));


    }

    // Function to remove the element
    public static File[] removeTheElement(File[] arr,int indexToBeRemoved)
    {
        if (arr == null
                || indexToBeRemoved < 0
                || indexToBeRemoved >= arr.length) {

            return arr;
        }

        File[] anotherArray = new File[arr.length - 1];

        for (int i = 0, k = 0; i < arr.length; i++) {

            if (i == indexToBeRemoved) {
                continue;
            }

            anotherArray[k++] = arr[i];
        }

        return anotherArray;
    }

    public void deleteFiles(ArrayList<String> list) {


        //remove  files_arr that is used in All fomart viewer

        // Function to remove the element
        System.out.println("GridView_Adapter_for_View_files.selectedPositions: "+GridView_Adapter_for_View_files.selectedPositions);
//        for (int i = 0; i < GridView_Adapter_for_View_files.selectedPositions.size(); i++) {
//            files_arr=removeTheElement(files_arr,GridView_Adapter_for_View_files.selectedPositions.get(i));
//        }


        for (int i = 0; i < list.size(); i++) {
            File file = new File(list.get(i));

            if (file.isDirectory()) {
                deleteRecursive(file);
            } else {
                file.delete();
            }

        }

        System.out.println("Files selected to delete: " + list);

        if (list.size() == 1) {
            Toast.makeText(getApplicationContext(), "Deleted successfully", Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(getApplicationContext(), list.size() + " items deleted", Toast.LENGTH_SHORT).show();
        }

        System.out.println("Both SIze  " + both.size());

        //new logic
        for (int i = both.size() - 1; i >= 0; i--) {

            for (int j = 0; j < list.size(); j++) {
                System.out.println("ITERATION: i=" + i + " j=" + j);
                if (new File(list.get(j)).getName().equalsIgnoreCase(both.get(i).getName())) {
                    both.remove(i);

                    System.out.println("FOUND FFF" + i);
                    break;
                }

            }

        }

        System.out.println("After Both SIze  " + both.size() + "\n" + both);

        if (GridView_Adapter_for_View_files.isSelectAll) {
            both.clear();
        }

        if (both.size() == 0) {
            menu_selectall.setText("No items found");
            sort_btn.setVisibility(View.GONE);


        } else if (both.size() == 1) {
            menu_selectall.setText(both.size() + " item");
            sort_btn.setVisibility(View.VISIBLE);

        } else {
            menu_selectall.setText(both.size() + " items");
            sort_btn.setVisibility(View.VISIBLE);
        }


//        progressDialog.setMessage("Deleting "+list.size()+" items");
//        progressDialog.show();
//        isDeleting=true;


        GridView_Adapter_for_View_files.isLongPressed = false;

        //new

        //update();

        // System.out.println("Both SIze 2 "+both.size());
//
//        for(int i=0;i<GridView_Adapter_for_View_files.selectedPositions.size();i++)
//        {
//            System.out.println("POSITION "+GridView_Adapter_for_View_files.selectedPositions.get(i));
//            System.out.println("Removing "+both.get(GridView_Adapter_for_View_files.selectedPositions.get(i)).getAbsolutePath());
//            both.remove((int)GridView_Adapter_for_View_files.selectedPositions.get(i));
//        }
//
//        GridView_Adapter_for_View_files.selectedPositions.clear();
//
//        System.out.println("Both SIze 2 "+both.size());
//
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setNestedScrollingEnabled(false);
        gridView_adapter_for_view_files = new GridView_Adapter_for_View_files(both, ViewFiles_GridView.this);
        RecyclerView.LayoutManager manager = new GridLayoutManager(ViewFiles_GridView.this, 4);
        recyclerView.setLayoutManager(manager);
        // recyclerView.addItemDecoration(new DividerItemDecoration(ViewFiles_GridView.this, LinearLayoutManager.VERTICAL));
        recyclerView.setAdapter(gridView_adapter_for_view_files);

        recyclerView.scrollToPosition(GridView_Adapter_for_View_files.currentPosition);
//
//        System.out.println("Both SIze 2 "+both.size());
//
//        recyclerView.scrollToPosition(GridView_Adapter_for_View_files.currentPosition);

        //progressDialog.setMessage("Deleteing..");
        //progressDialog.show();


        //new

//        both.clear();
//        Async_getDirectories_andFiles asyncTask=new Async_getDirectories_andFiles();
//        asyncTask.execute(directoryPath);

//        for (int i=0;i<both.size();i++)
//        {
//            if(new File(String.valueOf(both.get(i))).getAbsolutePath().equals(list))
//            {
//                both.remove(i);
//            }
//        }
//
//        gridView_adapter_for_view_files = new GridView_Adapter_for_View_files(both);
//        recyclerView.setAdapter(gridView_adapter_for_view_files);


        menu_selected_count_TV.setText("");
        menu_selectall.setText("Select");
        isAllItemsSelected = false;

//        Animation aniSlide = AnimationUtils.loadAnimation(context,R.anim.slide_down);
//        bottom_menu.startAnimation(aniSlide);
        TranslateAnimation anim = new TranslateAnimation(0, 0, 0, 200);
        anim.setDuration(350);
        bottom_menu.setAnimation(anim);
        bottom_menu.setVisibility(View.GONE);

        menu_cancel.setVisibility(View.GONE);

        if (both.size() == 0) {
            menu_selectall.setText("No items found");
            sort_btn.setVisibility(View.GONE);


        } else if (both.size() == 1) {
            menu_selectall.setText(both.size() + " item");
            sort_btn.setVisibility(View.VISIBLE);

        } else {
            menu_selectall.setText(both.size() + " items");
            sort_btn.setVisibility(View.VISIBLE);
        }

        menu_selected_count_TV.setVisibility(View.GONE);
        editMode = false;

    }

    public void deleteFilesInFolder(String path) {

        Boolean result = false;

        File f = new File(path);

        if (f.exists()) {
            File[] flist = f.listFiles();
            System.out.println("DELETING ALL FILES IN THIS PATH : " + f.getAbsolutePath());
            System.out.println("FILE CONTAINS " + flist.length + " FILES");

            for (int i = 0; i < flist.length; i++) {
                if (flist[i].isDirectory()) {
                    if (path.contains("WhatsApp Voice Notes")) {
                        System.out.println("Deleting directory " + flist[i].getAbsolutePath());
                        deleteRecursive(flist[i]);

                    }
                } else {
                    flist[i].delete();
                }
            }

            result = true;


        } else {
            result = false;
        }

    }

    void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory())
            for (File child : fileOrDirectory.listFiles())
                deleteRecursive(child);

        fileOrDirectory.delete();
    }

    public void openFile(String path, int clickedPosition) {
        //if (directories_arr!=null) {
        try {
            System.out.println("DIR ARRAY SIZE: " + directoryCount);
            clickedPosition = clickedPosition - directoryCount;
        } catch (Exception e) {
            e.printStackTrace();
        }
        //}

        String extension = "";
        try {
            extension = path.substring(path.lastIndexOf("."));
        } catch (Exception e) {
            System.out.println("error " + path);
        }

        if (new File(path).isDirectory()) {
//            Intent in = new Intent(ViewFiles_GridView.this,ViewFiles_GridView.class);
//            in.putExtra("title",new File(path).getName());
//            in.putExtra("path",path);
//            startActivity(in);

        } else {
            // supported file formats : .jpg,jpeg,png,webp,gif,mp4,wmv,3gp,pdf,doc,docx,apk,txt,mp3,zip,csv,xls,xlsx,ppt,pptx

            if (extension.toLowerCase().equals(".jpg") || extension.toLowerCase().equals(".jpeg") || extension.toLowerCase().equals(".png") || extension.toLowerCase().equals(".webp")) {
                System.out.println("Sending files fileViewerArray" + files_arr.length);

                Intent in = new Intent(context, All_Format_File_Viewer.class);
                in.putExtra("goback", true);
                in.putExtra("position", clickedPosition);
//                Bundle args = new Bundle();
//                args.putSerializable("files",(Serializable)fileViewerArray);
//                in.putExtra("BUNDLE",args);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);

            } else if (extension.toLowerCase().equals(".gif")) {
                System.out.println("Sending files fileViewerArray" + files_arr.length);

                Intent in = new Intent(context, All_Format_File_Viewer.class);
                in.putExtra("goback", true);
                in.putExtra("position", clickedPosition);
//                Bundle args = new Bundle();
//                args.putSerializable("files",(Serializable)fileViewerArray);
//                in.putExtra("BUNDLE",args);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);
            } else if (extension.toLowerCase().equals(".mp4") || extension.toLowerCase().equals(".wmv") || extension.toLowerCase().equals(".3gp")) {
                System.out.println("Sending files fileViewerArray" + files_arr.length);

                Intent in = new Intent(context, All_Format_File_Viewer.class);
                in.putExtra("goback", true);
                in.putExtra("position", clickedPosition);
//                Bundle args = new Bundle();
//                args.putSerializable("files",(Serializable)fileViewerArray);
//                in.putExtra("BUNDLE",args);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(in);
            }
//        else if( extension.toLowerCase().equals(".pdf") || extension.toLowerCase().equals(".docx") || extension.toLowerCase().equals(".doc")  || extension.toLowerCase().equals(".txt") )
//        {
////                            try{
////                    File file = new File(path);
////                    String mimeType = "application/*";
////                    String [] mimeTypes = {"image/*", "video/*","application/*","text/*","audio/*","application/vnd.android.package-archive"};
////                    Uri fileURI = FileProvider.getUriForFile(
////                          context,
////                            context
////                                    .getPackageName() + ".provider", file);
////                    Intent intent = new Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER);
////                    intent.setAction(android.content.Intent.ACTION_VIEW);
//////                    intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
//////                    intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri.parse(path));
////                    intent.setDataAndType(fileURI, mimeType);
////                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
////                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////                    context.startActivity(intent);
////                }catch (Exception e){
////                    Log.e("ERROR WITH SONG INTENT","-------------------------------------------------------FAILED TO PLAY SONG "+e);
////                }
////
//
//            Intent intent=new Intent();
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                File file=new File(path);
//                Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
//                intent = new Intent(Intent.ACTION_VIEW);
//                intent.setData(uri);
//                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            } else {
//                intent = new Intent(Intent.ACTION_VIEW);
//                intent.setDataAndType(Uri.parse(path), "*/*");
//                intent = Intent.createChooser(intent, "Open File");
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            }
//
//
//
//
//
//        }
//        else if(  extension.toLowerCase().equals(".apk"))
//        {
//            Intent intent=new Intent();
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                File file=new File(path);
//                Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
//                intent = new Intent(Intent.ACTION_VIEW);
//                intent.setData(uri);
//                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            } else {
//                intent = new Intent(Intent.ACTION_VIEW);
//                intent.setDataAndType(Uri.parse(path), "*/*");
//                intent = Intent.createChooser(intent, "Open File");
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            }
//        }
//        else if( extension.toLowerCase().equals(".mp3") ||  extension.toLowerCase().equals(".m4a") ||  extension.toLowerCase().equals(".opus")  ||  extension.toLowerCase().equals(".aac")  ||  extension.toLowerCase().equals(".amr"))
//        {
//
//
//
//            //works for all format
//
////                Intent intent = new Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER);
////                intent.setAction(android.content.Intent.ACTION_VIEW);
////                //File file = new File(YOUR_SONG_URI);
////                intent.setDataAndType(Uri.parse(path), "audio/*");
////                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////                context.startActivity(intent);
//
//
//            Intent intent=new Intent();
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                File file=new File(path);
//                Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
//                intent = new Intent(Intent.ACTION_VIEW);
//                intent.setData(uri);
//                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            } else {
//                intent = new Intent(Intent.ACTION_VIEW);
//                intent.setDataAndType(Uri.parse(path), "audio/*");
//                intent = Intent.createChooser(intent, "Open File");
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            }
//
//
//        }
//        else if( extension.toLowerCase().equals(".zip") || extension.toLowerCase().equals(".ppt") || extension.toLowerCase().equals(".pptx") || extension.toLowerCase().equals(".xls") || extension.toLowerCase().equals(".xlsx") || extension.toLowerCase().equals(".xlw")|| extension.toLowerCase().equals(".csv"))
//        {
//
//        }
            else {
                try {
                    Intent intent = new Intent();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        File file = new File(path);
                        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
                        intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(uri);
                        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(path), "*/*");
                        intent = Intent.createChooser(intent, "Open File");
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show();

                }

            }
        }


    }

    public void openSortMenu(View v) {
        DoubleClickPreventer.preventTwoClick(v);

        ClickEffectBouncer.animate(getApplicationContext(), v);

        if (!bottom_bar.isAdded()) {
            bottom_bar.show(getSupportFragmentManager(), bottom_bar.getTag());
        } else {
            bottom_bar.dismiss();
        }

    }


    private class Async_deleteGlideCache extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @RequiresApi(api = Build.VERSION_CODES.N)
        @Override
        protected Long doInBackground(String... paths) {


            Glide.get(ViewFiles_GridView.this).clearDiskCache();

            return null;

        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            System.out.println("Glide cache removed successfuly");


        }
    }

    private class Async_getDirectories_andFiles extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @RequiresApi(api = Build.VERSION_CODES.N)
        @Override
        protected Long doInBackground(String... paths) {


            files_arr = null;
            directories_arr = null;
            directoryCount = 0;

            if (parentDir != null && parentDir.exists()) {
                files_arr = parentDir.listFiles(new FileFilter() {

                    @Override
                    public boolean accept(File file) {

                        return file.isFile();

                    }
                });

                //populating array for new fileviewer Activity
               /* for(File file : files_arr) {
                    //System.out.println("Adding File path: "+file.getAbsolutePath());
                    fileViewerArray.add(file.getAbsolutePath());
                }
*/
                System.out.println("VIEWFILES_GridView populated files count: " + files_arr.length);
                //populating array for new fileviewer Activity


                directories_arr = new File(directoryPath).listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File file) {


                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                //progressDialog.setMessage("Fetching files ... "+Progress_iteration+"/"+(int)(files_arr.length+1));
                                // progressDialog.setMessage("Fetching files ... ");

                                try {
                                    //progressDialog.setMessage("Fetching files ... ");

                                    showProgressDiolog();
                                    messageProgressDiolog("Fetching files ...");
                                } catch (Exception e) {
                                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                }
                            }
                        });

                        //to hide .temp folders

                        boolean result;
                        if (file.getName().startsWith(".") && file.isDirectory()) {
                            System.out.println("Temp Folder Found :" + file.getName());
                            result = false;
                        } else if (!file.getName().startsWith(".") && file.isDirectory()) {
                            System.out.println("Valid Folder Found :" + file.getName());
                            directoryCount++;
                            result = true;
                        } else {
                            result = false;
                        }

                        Progress_iteration++;
                        return result;
                        //to hide .temp folders

                        //                        Progress_iteration++;           //if old method needed uncomment this
                        //return file.isDirectory();        //if old method needed uncomment this
                    }
                });


            } else {
                menu_selectall.setText("Empty folder");


                runOnUiThread(new Runnable() {

                    @Override
                    public void run() {
                        //progressDialog.setMessage("Fetching files ... "+Progress_iteration+"/"+(int)(files_arr.length+1));
                        // progressDialog.setMessage("Fetching files ... ");

                        try {
                            dismissProgressDiolog();
                        } catch (Exception e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        }
                    }
                });
            }


            return null;

        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {

                if (parentDir.exists()) {
                    getFiles();
                }

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                Log.d("ERROR", "onCreate: " + e);
            }

            System.out.println("Successfuly Started");


        }
    }

    public void showProgressDiolog() {
        progressBarLayout.setVisibility(View.VISIBLE);
    }

    public void dismissProgressDiolog() {
        progressBarLayout.setVisibility(View.GONE);
    }

    public void messageProgressDiolog(String message) {
        progressText.setText(message);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        System.out.println("requestCode: " + requestCode);

        switch (requestCode) {


            case CONFIRM_TO_DELETE: {

                if (resultCode == RESULT_OK) {
                    deleteFiles(GridView_Adapter_for_View_files.selectedItems);
                }
                else{
                    cancel();
                    Toast.makeText(getApplicationContext(),"Authentication failed! Try again later",Toast.LENGTH_SHORT).show();
                }

            }

        }
    }

}
