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
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.adapter.StoriesListAdapter;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.SharedPrefs;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.UserObject;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StoriesFragment extends Fragment {
    private String TAG = StoriesFragment.class.getName();
    private LinearLayout adContainer;

    boolean isPreloaderHided=false;

    public StoriesFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }


    public  static  List<Object> userObjectList = new ArrayList<>();  //user for story search funcality
    public List<UserObject> userObjectListCopy = new ArrayList<>();
    public List<UserObject> userObjectListForSearching = new ArrayList<>();
    private RecyclerView recyclerView;
    private StoriesListAdapter adapter;
   // private SpinKitView wave;
    //private LinearLayout noNet;
   // private ImageButton noNetRefresh;
    private SwipeRefreshLayout refreshLayout;



    @Override
    public void onStart() {
        super.onStart();
    }

    public void stopAllAsyncTask() {
        GetStoriesFeed getStoriesFeed=new GetStoriesFeed();
        getStoriesFeed.cancel(true);
    }

    public class GetStoriesFeed extends AsyncTask<Boolean, String, String> {
        private String response;

        public GetStoriesFeed() {
        }

        @Override
        public void onPreExecute() {
            super.onPreExecute();
            if (!refreshLayout.isRefreshing())
            {

            }
               // wave.setVisibility(View.VISIBLE);
//            if (noNet.isShown())
//                noNet.setVisibility(View.GONE);
            if (!userObjectList.isEmpty()) {
                userObjectList.clear();
                userObjectListCopy.clear();
                userObjectListForSearching.clear();
            }
//            addNativeExpressAds();
            adapter.setUserObjects(userObjectListCopy,userObjectList);
        }

        @Override
        public String doInBackground(Boolean... booleans) {
            try {

                userObjectList.clear();
                userObjectList.addAll(InstaUtils.usersList(getActivity()));
                userObjectListCopy.addAll(InstaUtils.usersList(getActivity()));

                userObjectListForSearching.addAll(userObjectListCopy);

            } catch (Exception e) {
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

                try{
                    ((Insta_Downloader) Objects.requireNonNull(getContext())).noRecentStories();
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }


            } else {



                try{
                    if(! isPreloaderHided){
                        isPreloaderHided=true;
                        adapter.setUserObjects(userObjectListCopy,userObjectList);
                        System.out.println("hidePreloader2");
                        ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(true);


                    }

                }catch (Exception e)
                {
                    e.printStackTrace();
                }
            }



            //wave.setVisibility(View.GONE);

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
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_stories, container, false);

        Log.d("StoriesFragment", "Loading stories");

        recyclerView = view.findViewById(R.id.stories_rv);
       // wave = view.findViewById(R.id.loading_stories);
      //  noNet = view.findViewById(R.id.no_net_stories);
        refreshLayout = view.findViewById(R.id.refresh_stories);
        //noNetRefresh = view.findViewById(R.id.refresh_stories_button);


        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new StoriesListAdapter(getActivity(), true);
//        adapter.setUserObjects(userObjectListCopy, userObjectList);
        recyclerView.setAdapter(adapter);

//        recyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
//            @Override
//            public void onGlobalLayout() {
//                try {
//                    System.out.println("hidePreloaderAfterLayingItems");
//                    ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(false);
//                    recyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
//
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//        });

        try{
            loadStories();
        }
        catch (Exception e){
            System.out.println("hidePreloader3");
            ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(false);
            e.printStackTrace();
        }




//        noNetRefresh.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                loadStories();
//            }
//        });
        refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
               refresStories();

               isPreloaderHided=false;
            }
        });



        return view;
    }

    public void refresStories(){
        if (!userObjectList.isEmpty()) {
            userObjectList.clear();
            userObjectListCopy.clear();
            userObjectListForSearching.clear();
        }

        try{
            loadStories();
        }
        catch (Exception e){
            System.out.println("hidePreloader4");
            ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(false);
            e.printStackTrace();
        }
    }


    private void loadStories() {
        if (SharedPrefs.haveNetworkConnection(getActivity())) {
            new GetStoriesFeed().execute(new Boolean[]{Boolean.FALSE});
        } else {

            Boolean status=false;
            System.out.println("hidePreloader5");
            ((Insta_Downloader) Objects.requireNonNull(getContext())).hidePreloader(status);
           // noNet.setVisibility(View.VISIBLE);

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
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case R.id.action_search:
//                Intent intent = new Intent(getActivity(), SearchActivity.class);
//                intent.putParcelableArrayListExtra("userObjectList", (ArrayList<? extends Parcelable>) userObjectListCopy);
//                startActivity(intent);

                return true;
            default:
                break;
        }

        return false;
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

    public void setMargins(View v, int l, int t, int r, int b) {

        final TypedArray styledAttributes = context.getTheme().obtainStyledAttributes(
                new int[]{android.R.attr.actionBarSize});
        t = (int) styledAttributes.getDimension(0, 0);
        if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            p.setMargins(l, t, r, b);
            v.requestLayout();
        }
    }



}
