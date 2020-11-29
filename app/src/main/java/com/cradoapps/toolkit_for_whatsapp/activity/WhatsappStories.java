package com.cradoapps.toolkit_for_whatsapp.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.AsyncTask;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;


import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.Utils.ActivityTransitionStyle;
import com.cradoapps.toolkit_for_whatsapp.data.FilesData;
import com.google.android.material.tabs.TabLayout;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.adapters.Grid_View_Adapter_for_Stories;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.fragments.ImageFragment;
import com.cradoapps.toolkit_for_whatsapp.fragments.VideoFragment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class WhatsappStories extends AppCompatActivity {

    TabLayout tabLayout;
    TextView header;
    Typeface customFont;
    String[] WhatsAppImagesArr;
    String[] WhatsAppVidoesArr;
    String[] SavedImagesArr;
    String[] SavedVideosArr;
    ViewPager container;

    GridView gridView;
    private GestureDetectorCompat detector;

    private static ArrayList<File> whatsAppFilesImages = new ArrayList<>();
    private static ArrayList<File> whatsAppFilesVideos = new ArrayList<>();
    private static ArrayList<File> savedFilesImages = new ArrayList<>();
    private static ArrayList<File> savedFilesVideos = new ArrayList<>();

    TextView grid_icon, list_icon;

    String iconDimValue = "0.5";
    String iconNonDimValue = "1";

    Boolean inGridView = false, inVideoTab = false, inRecentStoriesPage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

//        try {
//            this.getSupportActionBar().hide();
//        } catch (NullPointerException e) {
//            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
//        }
        setContentView(R.layout.st_activity_saved_stories);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        header = findViewById(R.id.header_text);
        header.setTypeface(customFont);
        container = findViewById(R.id.container);
        grid_icon = findViewById(R.id.grid_icon);
        list_icon = findViewById(R.id.list_icon);
        list_icon.setAlpha(Float.parseFloat(iconDimValue));  //default activity

        gridView = findViewById(R.id.gridView);
        gridView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                detector.onTouchEvent(event);
                return false;
            }
        });

        detector = new GestureDetectorCompat(this, new MyGestureListener());

        AsyncTask_Get_files asyncTask = new AsyncTask_Get_files();
        asyncTask.execute();


        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setVisibility(View.GONE);

        if (FilesData.getRecentOrSaved().equals("recent")) {
            toolbar.setTitle(getString(R.string.title_activity_recent_stories));
            header.setText("WHATSAPP STATUS");
            inRecentStoriesPage = true;
        } else {
            toolbar.setTitle(getString(R.string.title_activity_saved_stories));
            header.setText("SAVED STATUS");
            inRecentStoriesPage = false;
        }
        setSupportActionBar(toolbar);

        //back button on toolbar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);


        // Create the adapter that will return a fragment for each of the three
        // primary sections of the activity.
        SectionsPagerAdapter mSectionsPagerAdapter = new SectionsPagerAdapter(getSupportFragmentManager());

        // Set up the ViewPager with the sections adapter.
        @SuppressLint("CutPasteId") ViewPager mViewPager = findViewById(R.id.container);
        mViewPager.setAdapter(mSectionsPagerAdapter);

        tabLayout = findViewById(R.id.tabs);
        tabLayout.setVisibility(View.GONE);

        mViewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        tabLayout.addOnTabSelectedListener(new TabLayout.ViewPagerOnTabSelectedListener(mViewPager));


    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    public void openImageTab(View view) {
        inVideoTab = false;
        // Toast.makeText(getApplicationContext(),"CLICKED"+inGridView,Toast.LENGTH_SHORT).show();
        if (inGridView) {
            if (inRecentStoriesPage) {
                if (!inVideoTab) {
                    // Toast.makeText(getApplicationContext(),"Opening images",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    //  Toast.makeText(getApplicationContext(),"Opening videos",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppVidoesArr));
                    tabLayout.getTabAt(1).select();
                }
            } else {
                if (inVideoTab) {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedVideosArr));
                    tabLayout.getTabAt(1).select();
                }
            }

        } else {
            tabLayout.getTabAt(0).select();
            inVideoTab = false;
        }

    }

    public void openVideoTab(View view) {
        inVideoTab = true;
        // Toast.makeText(getApplicationContext(),"CLICKED"+inGridView,Toast.LENGTH_SHORT).show();
        if (inGridView) {
            if (inRecentStoriesPage) {
                if (!inVideoTab) {
                    //Toast.makeText(getApplicationContext(),"Opening images",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    //Toast.makeText(getApplicationContext(),"Opening videos",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppVidoesArr));
                    tabLayout.getTabAt(1).select();
                }
            } else {
                if (inVideoTab) {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedVideosArr));
                    tabLayout.getTabAt(1).select();
                }
            }

        } else {
            tabLayout.getTabAt(1).select();
            inVideoTab = true;
        }


    }

    public void goBack(View view) {
        //super.onBackPressed();  to stop back animation
        new ActivityTransitionStyle().animateAndMakeTransition(this, HomeActivity.class);
    }

    public void openGridView(View view) {

        list_icon.setAlpha(Float.parseFloat(iconNonDimValue));
        grid_icon.setAlpha(Float.parseFloat(iconDimValue));

        inGridView = true;
        gridView.setVisibility(View.VISIBLE);
        container.setVisibility(View.GONE);

        if (inRecentStoriesPage) {
            if (tabLayout.getSelectedTabPosition() == 0) {
                gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppImagesArr));
                inVideoTab = false;
            } else {
                gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppVidoesArr));
                inVideoTab = true;

            }
        } else {
            if (tabLayout.getSelectedTabPosition() == 0) {
                gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedImagesArr));
                inVideoTab = false;
            } else {
                gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedVideosArr));
                inVideoTab = true;

            }
        }


    }

    public void openListView(View view) {

        grid_icon.setAlpha(Float.parseFloat(iconNonDimValue));
        list_icon.setAlpha(Float.parseFloat(iconDimValue));

        inGridView = false;
        gridView.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);
    }

//    public void move(View view) {
//        tabLayout.getTabAt(1).select();
//    }a


    public class SectionsPagerAdapter extends FragmentPagerAdapter {


        private final List<Fragment> fragments = new ArrayList<>();
        private final List<String> fragmentNames = new ArrayList<>();


        public SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
            fragments.clear();
            fragments.add(new ImageFragment());
            fragmentNames.add(getString(R.string.tab_image));
            fragments.add(new VideoFragment());
            fragmentNames.add(getString(R.string.tab_video));


        }

        @Override
        public Fragment getItem(int position) {

            return fragments.get(position);
        }

        @Override
        public int getCount() {

            return 2;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return fragmentNames.get(position);
        }
    }
    /**/


    @Override
    public void onBackPressed() {
//        Intent in=new Intent(WhatsappStories.this,HomeActivity.class);
//        startActivity(in);
        new ActivityTransitionStyle().animateAndMakeTransition(this, HomeActivity.class);
        //super.onBackPressed();
    }

    public static int removeDuplicates(String arr[]) {
        int n = arr.length;
        if (n == 0 || n == 1) {
            return n;
        }
        String[] temp = new String[n];
        int j = 0;
        for (int i = 0; i < n - 1; i++) {
            if (arr[i] != arr[i + 1]) {
                temp[j++] = arr[i];
            }
        }
        temp[j++] = arr[n - 1];
        // Changing original array
        for (int i = 0; i < j; i++) {
            arr[i] = temp[i];
        }
        return j;
    }

    private class AsyncTask_Get_files extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... strings) {

//            FilesData.scrapWhatsAppFiles();
//            FilesData.scrapSavedFiles();

            whatsAppFilesImages = FilesData.getWhatsAppFilesImages();
            whatsAppFilesVideos = FilesData.getWhatsAppFilesVideos();
            savedFilesImages = FilesData.getSavedFilesImages();
            savedFilesVideos = FilesData.getSavedFilesVideos();


            WhatsAppImagesArr = new String[whatsAppFilesImages.size()];
            WhatsAppVidoesArr = new String[whatsAppFilesVideos.size()];
            SavedImagesArr = new String[savedFilesImages.size()];
            SavedVideosArr = new String[savedFilesVideos.size()];

            for (int i = 0; i < whatsAppFilesImages.size(); i++) {

                WhatsAppImagesArr[i] = whatsAppFilesImages.get(i).getAbsolutePath();
            }

            for (int i = 0; i < whatsAppFilesVideos.size(); i++) {

                WhatsAppVidoesArr[i] = whatsAppFilesVideos.get(i).getAbsolutePath();
            }

            for (int i = 0; i < savedFilesImages.size(); i++) {

                SavedImagesArr[i] = savedFilesImages.get(i).getAbsolutePath();
            }

            for (int i = 0; i < savedFilesVideos.size(); i++) {

                SavedVideosArr[i] = savedFilesVideos.get(i).getAbsolutePath();
            }


            return null;
        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            gridView.setAdapter(new Grid_View_Adapter_for_Stories(WhatsappStories.this, WhatsAppImagesArr));

            gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                public void onItemClick(AdapterView<?> parent, View v,
                                        int position, long id) {

                    TextView path_TV = v.findViewById(R.id.path);

                    if (inRecentStoriesPage) {
                        if (tabLayout.getSelectedTabPosition() == 0) {
                            Intent i = new Intent(WhatsappStories.this, ImageViewerActivity.class);
                            i.putExtra("path", path_TV.getText().toString());
                            i.putExtra(ImageViewerActivity.INTENT_KEY_SAVE,true);
                            i.putExtra(ImageViewerActivity.INTENT_KEY_SHARE,true);
                            startActivity(i);
                        } else {
                            Intent i = new Intent(WhatsappStories.this, VideoViewerActivity.class);
                            i.putExtra("position", position);
                            i.putExtra("path", path_TV.getText().toString());
                            i.putExtra(VideoViewerActivity.INTENT_KEY_SAVE,true);
                            i.putExtra(VideoViewerActivity.INTENT_KEY_SHARE,true);
                            startActivity(i);

                        }
                    } else {
                        if (tabLayout.getSelectedTabPosition() == 0) {
                            Intent i = new Intent(WhatsappStories.this, ImageViewerActivity.class);
                            i.putExtra("path", path_TV.getText().toString());
                            i.putExtra(ImageViewerActivity.INTENT_KEY_SAVE,true);
                            i.putExtra(ImageViewerActivity.INTENT_KEY_SHARE,true);
                            startActivity(i);
                        } else {
                            Intent i = new Intent(WhatsappStories.this, VideoViewerActivity.class);
                            i.putExtra("position", position);
                            i.putExtra("path", path_TV.getText().toString());
                            i.putExtra(VideoViewerActivity.INTENT_KEY_SAVE,true);
                            i.putExtra(VideoViewerActivity.INTENT_KEY_SHARE,true);
                            startActivity(i);

                        }
                    }


                }
            });
        }
    }


    class MyGestureListener extends GestureDetector.SimpleOnGestureListener {

        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onDown(MotionEvent event) {
            return true;
        }

        @Override
        public boolean onFling(MotionEvent event1, MotionEvent event2,
                               float velocityX, float velocityY) {

            float diffY = event2.getY() - event1.getY();
            float diffX = event2.getX() - event1.getX();
            if (Math.abs(diffX) > Math.abs(diffY)) {
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        onSwipeRight();
                    } else {
                        onSwipeLeft();
                    }
                }
            } else {
                if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY > 0) {
                        onSwipeBottom();
                    } else {
                        onSwipeTop();
                    }
                }
            }
            return true;
        }
    }

    private void onSwipeLeft() {
        //  Toast.makeText(getApplicationContext(),"LEFT",Toast.LENGTH_SHORT).show();
        inVideoTab = true;
        // Toast.makeText(getApplicationContext(),"CLICKED"+inGridView,Toast.LENGTH_SHORT).show();
        if (inGridView) {
            if (inRecentStoriesPage) {
                if (!inVideoTab) {
                    //Toast.makeText(getApplicationContext(),"Opening images",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    //Toast.makeText(getApplicationContext(),"Opening videos",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppVidoesArr));
                    tabLayout.getTabAt(1).select();
                }
            } else {
                if (inVideoTab) {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedVideosArr));
                    tabLayout.getTabAt(1).select();
                }
            }

        } else {
            tabLayout.getTabAt(1).select();
            inVideoTab = true;
        }

    }

    private void onSwipeRight() {
        //  Toast.makeText(getApplicationContext(),"RIGHT",Toast.LENGTH_SHORT).show();
        inVideoTab = false;
        // Toast.makeText(getApplicationContext(),"CLICKED"+inGridView,Toast.LENGTH_SHORT).show();
        if (inGridView) {
            if (inRecentStoriesPage) {
                if (!inVideoTab) {
                    // Toast.makeText(getApplicationContext(),"Opening images",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    //  Toast.makeText(getApplicationContext(),"Opening videos",Toast.LENGTH_SHORT).show();
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, WhatsAppVidoesArr));
                    tabLayout.getTabAt(1).select();
                }
            } else {
                if (inVideoTab) {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedImagesArr));
                    tabLayout.getTabAt(0).select();
                } else {
                    gridView.setAdapter(new Grid_View_Adapter_for_Stories(this, SavedVideosArr));
                    tabLayout.getTabAt(1).select();
                }
            }

        } else {
            tabLayout.getTabAt(0).select();
            inVideoTab = false;
        }
    }

    private void onSwipeTop() {
        //  Toast.makeText(getApplicationContext(),"TOP",Toast.LENGTH_SHORT).show();
    }

    private void onSwipeBottom() {
        //  Toast.makeText(getApplicationContext(),"BOTTOM",Toast.LENGTH_SHORT).show();
    }
}
