package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.adapter.StoriesListAdapter;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.InternetConnectivityHelper;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.SharedPrefs;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.UserObject;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StoriesFragment extends Fragment {

    boolean isPreloaderHided = false;

    public StoriesFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setHasOptionsMenu(true);
    }


    public static List<Object> userObjectList = new ArrayList<>();  //user for story search funcality
    public List<UserObject> userObjectListCopy = new ArrayList<>();
    public List<UserObject> userObjectListForSearching = new ArrayList<>();
    private RecyclerView recyclerView;
    private StoriesListAdapter adapter;

    private SwipeRefreshLayout refreshLayout;


    @Override
    public void onStart() {
        super.onStart();
    }

    public void stopAllAsyncTask() {
        GetStoriesFeed getStoriesFeed = new GetStoriesFeed();
        getStoriesFeed.cancel(true);
    }

    public class GetStoriesFeed extends AsyncTask<Boolean, String, String> {
        private String response;

        public GetStoriesFeed() {
        }

        @Override
        public void onPreExecute() {
            super.onPreExecute();
            if (!refreshLayout.isRefreshing()) {

            }

            if (!userObjectList.isEmpty()) {
                userObjectList.clear();
                userObjectListCopy.clear();
                userObjectListForSearching.clear();
            }

            adapter.setUserObjects(userObjectListCopy, userObjectList);
        }

        @Override
        public String doInBackground(Boolean... booleans) {
            try {

                userObjectList.clear();
                userObjectList.addAll(InstaUtils.usersList(getActivity()));
                userObjectListCopy.addAll(InstaUtils.usersList(getActivity()));

                userObjectListForSearching.addAll(userObjectListCopy);

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                e.printStackTrace();
                System.out.println("hidePreloader1");
                ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(false);
            }

            return response;
        }

        @Override
        public void onPostExecute(String s) {
            super.onPostExecute(s);

            if (userObjectList.size() == 0) {

                try {
                    ((Insta_Downloader) Objects.requireNonNull(getContext())).noRecentStories();
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }


            } else {


                try {
                    if (!isPreloaderHided) {
                        isPreloaderHided = true;
                        adapter.setUserObjects(userObjectListCopy, userObjectList);
                        System.out.println("hidePreloader2");
                        ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(true);


                    }

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                    e.printStackTrace();
                }
            }


            if (refreshLayout.isRefreshing()) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        refreshLayout.setRefreshing(false);
                    }
                }, 1500);
            }


            if (!recyclerView.isShown())
                recyclerView.setVisibility(View.VISIBLE);


        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_stories, container, false);

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(view.getContext()));

        Log.d("StoriesFragment", "Loading stories");

        recyclerView = view.findViewById(R.id.stories_rv);

        refreshLayout = view.findViewById(R.id.refresh_stories);

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new StoriesListAdapter(getActivity(), true);

        recyclerView.setAdapter(adapter);

        try {
            loadStories();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            System.out.println("hidePreloader3");
            ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(false);
            e.printStackTrace();
        }

        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refreshStories();

                isPreloaderHided = false;
            }
        });


        return view;
    }

    public void refreshStories() {
        if (!userObjectList.isEmpty()) {
            userObjectList.clear();
            userObjectListCopy.clear();
            userObjectListForSearching.clear();
        }

        try {
            loadStories();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            System.out.println("hidePreloader4");
            ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(false);
            e.printStackTrace();
        }
    }


    private void loadStories() {
        InternetConnectivityHelper internetConnectivityHelper=new InternetConnectivityHelper(getContext());

        if (internetConnectivityHelper.isOnline()) {
            new GetStoriesFeed().execute(new Boolean[]{Boolean.FALSE});
        } else {

            Boolean status = false;
            System.out.println("hidePreloader5");
            ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(status);


            if (refreshLayout.isRefreshing())
                refreshLayout.setRefreshing(false);
        }
    }


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_search_icon, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }


    @Override
    public void onPause() {
        super.onPause();
        if (refreshLayout.isRefreshing())
            refreshLayout.setRefreshing(false);
    }

    private Context context;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }


}
