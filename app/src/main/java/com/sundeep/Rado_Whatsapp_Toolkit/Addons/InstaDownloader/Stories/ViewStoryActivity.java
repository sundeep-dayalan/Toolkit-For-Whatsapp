package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories;

import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;

import androidx.viewpager.widget.ViewPager;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.adapter.StoryViewPagerAdapter;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.DataHolder;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.StoryListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.SharedPrefs;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.StoryModel;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;
import java.util.List;

public class ViewStoryActivity extends BaseActivity implements ViewPager.OnPageChangeListener, StoryListener {
    private String TAG = ViewStoryActivity.class.getName();
    private ViewPager viewPager;
    private StoryViewPagerAdapter adapter;
    private ArrayList<StoryModel> modelList;
    private int position = 0, totalPages;
    private List<String> urls;
    private Boolean isFromNet;
    boolean isDownloadPostImage, isAlreadyDownloaded, isFromDownloadScreen;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_view_story);
        viewPager = findViewById(R.id.story_view_pager);



        modelList = new ArrayList<>();
        urls = new ArrayList<>();
        if (getIntent() != null) {
            isDownloadPostImage = getIntent().getBooleanExtra("isDownloadPostImage", false);
            isAlreadyDownloaded = getIntent().getBooleanExtra("isAlreadyDownloaded", false);
            isFromDownloadScreen = getIntent().getBooleanExtra("isFromDownloadScreen", false);

        }

        loadStories();
        adapter = new StoryViewPagerAdapter(getSupportFragmentManager(), modelList, isFromNet, urls, isDownloadPostImage, isAlreadyDownloaded, isFromDownloadScreen);
        viewPager.setAdapter(adapter);
        viewPager.addOnPageChangeListener(this);
        viewPager.setOffscreenPageLimit(2);
        viewPager.setCurrentItem(position);


    }



    private void loadStories() {
        isFromNet = getIntent().getBooleanExtra("isFromNet", false);
        Boolean isLarge = getIntent().getBooleanExtra("isLarge", false);
        if (!isFromNet) {
            if (isLarge) {
                Log.d("data", "Receiving large data...");
                modelList = (ArrayList<StoryModel>) DataHolder.getData();

            } else {
                modelList = getIntent().getParcelableArrayListExtra("storylist");
                Log.d("data", "Data received is small");

            }
            position = getIntent().getIntExtra("pos", 0);
            totalPages = modelList.size();
        } else {
            urls = getIntent().getStringArrayListExtra("urls");
            position = getIntent().getIntExtra("pos", 0);
            totalPages = urls.size();
        }

    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

    }

    @Override
    public void onPageSelected(int position) {
        this.position = position;


    }

    @Override
    public void onPageScrollStateChanged(int state) {

    }





    @Override
    public void onBackPressed() {
        super.onBackPressed();

    }

    @Override
    public void deletePage(Boolean delete) {
        if (delete)
            adapter.deletePage(viewPager.getCurrentItem());

        if (viewPager.getChildCount() == 0) {

            finish();
        }
    }


}
