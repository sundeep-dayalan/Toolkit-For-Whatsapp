package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.ybq.android.spinkit.SpinKitView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.formats.UnifiedNativeAd;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.adapter.StoriesOverViewAdapter;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.StoryModel;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.UserObject;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.ZoomstaUtil;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by tirgei on 11/4/17.
 */

public class StoriesOverview extends DialogFragment {
    private String TAG = StoriesOverview.class.getName();
    private TextView username;
    private RecyclerView recyclerView;
    private ArrayList<Object> modelList;
    private ArrayList<String> modelListCopy;
    private ArrayList<StoryModel> stories;
    private StoriesOverViewAdapter adapter;
    private UserObject user;
    private String name, id;
    private LinearLayout noNet, noStories;
    //private SpinKitView wave;
    private TextView back;
    private AdView adView;
    int spaceBetweenAds = 7;
    RelativeLayout progressBarLayout;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialogStyle);
       // getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//  set status text dark






    }


    private Context context;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.stories_overview, container, false);
        //showBannerAd();

        username = view.findViewById(R.id.stories_overview_username);
        Typeface customFont_B = Typeface.createFromAsset( getContext().getResources().getAssets(), "fonts/googlesans_bold.ttf");
        Typeface customFont_L= Typeface.createFromAsset(getContext().getResources().getAssets(), "fonts/googlesans_medium.ttf");
        Typeface customFont_M= Typeface.createFromAsset(getContext().getResources().getAssets(), "fonts/googlesans_regular.ttf");
        username.setTypeface(customFont_B);
        recyclerView = view.findViewById(R.id.stories_overview_rv);
        noNet = view.findViewById(R.id.no_net_overview_stories);
       // wave = view.findViewById(R.id.loading_stories_overview);
        noStories = view.findViewById(R.id.no_stories_found);
        back = view.findViewById(R.id.back);
        progressBarLayout=view.findViewById(R.id.progressBarLayout);

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        //recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        modelList = new ArrayList<>();
        modelListCopy = new ArrayList<>();
        stories = new ArrayList<>();
        adapter = new StoriesOverViewAdapter(getActivity(), spaceBetweenAds);
        recyclerView.setAdapter(adapter);

        name = getArguments().getString("username");
        id = getArguments().getString("user_id");
        username.setText(name);


        int count = ZoomstaUtil.getIntegerPreference(getActivity(), "clickCount");
        count++;
        if (count < 6562)
            ZoomstaUtil.setIntegerPreference(getActivity(), count, "clickCount");
        else
            ZoomstaUtil.setIntegerPreference(getActivity(), 1, "clickCount");
        setStories();

        back.setOnClickListener(v -> {
            dismiss();
            //Toast.makeText(getContext(),"BACK",Toast.LENGTH_SHORT).show();
            ((Insta_Downloader)getContext()).setTheme();
        });

        return view;
    }

    private void setStories() {
        if (ZoomstaUtil.haveNetworkConnection(getActivity())) {
            new GetStoriesFeed().execute(new String[0]);
        } else {
            noNet.setVisibility(View.VISIBLE);
        }

    }

    private class GetStoriesFeed extends AsyncTask<String, String, String> {
        private String response;

        private GetStoriesFeed() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
          //  wave.setVisibility(View.VISIBLE);
            if (noNet.isShown())
                noNet.setVisibility(View.GONE);
        }

        @Override
        protected String doInBackground(String... args) {
            try {

                modelList.addAll(InstaUtils.stories(id, getActivity()));
                modelListCopy.addAll(InstaUtils.stories(id, getActivity()));
                stories.addAll(InstaUtils.fetchStories(id, getActivity()));
            } catch (Exception e) {
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String s) {
            //wave.setVisibility(View.GONE);
            progressBarLayout.setVisibility(View.GONE);

            if (modelList.size() == 0)
                noStories.setVisibility(View.VISIBLE);
            else {
                adapter.addAll(modelList, modelListCopy);
            }

        }
    }

//    @Override
//    public void onDestroyView() {
//        super.onDestroyView();
//    }
//
//
//    @Override
//    public void onResume() {
//        super.onResume();
//        if (adView != null) {
//            adView.resume();
//        }
//    }
//
//    @Override
//    public void onDestroy() {
//        if (adView != null) {
//            adView.destroy();
//        }
//        if (adFbView != null) {
//            adFbView.destroy();
//        }
//        super.onDestroy();
//    }
//
//
//    @Override
//    public void onPause() {
//        super.onPause();
//        if (adView != null) {
//            adView.pause();
//        }
//
//    }


//    private void showBannerAd() {
//        try {
//            adView = new AdView(getActivity());
//            adView.setAdSize(AdSize.BANNER);
//            adView.setAdUnitId(getString(R.string.banner_home_footer));
//            adContainer.addView(adView);
//            AdRequest adRequest = new AdRequest.Builder()
//                    .build();
//            adView.loadAd(adRequest);
//            adView.setAdListener(new AdListener() {
//                @Override
//                public void onAdLoaded() {
//                    adContainer.setVisibility(View.VISIBLE);
//                }
//
//                @Override
//                public void onAdFailedToLoad(int errorCode) {
//                    showFbBannerAd();
//                }
//
//                @Override
//                public void onAdOpened() {
//                    // Code to be executed when an ad opens an overlay that
//                    // covers the screen.
//                }
//
//                @Override
//                public void onAdLeftApplication() {
//                    // Code to be executed when the user has left the app.
//                }
//
//                @Override
//                public void onAdClosed() {
//                    // Code to be executed when the user is about to return
//                    // to the app after tapping on an ad.
//                }
//            });
//        } catch (Exception e) {
//            Log.e(TAG, "showBannerAd: " + e);
//        }
//    }


//    private void showFbBannerAd() {
//        try {
//            adFbView = new com.facebook.ads.AdView(getActivity(), getString(R.string.facebook_banner), com.facebook.ads.AdSize.BANNER_HEIGHT_90);
//            adContainer.removeAllViews();
//            adContainer.addView(adFbView);
//            adFbView.loadAd();
//            adFbView.setAdListener(new com.facebook.ads.AdListener() {
//                @Override
//                public void onError(Ad ad, AdError adError) {
//                    adContainer.setVisibility(View.GONE);
//                }
//
//                @Override
//                public void onAdLoaded(Ad ad) {
//                    adContainer.setVisibility(View.VISIBLE);
//                }
//
//                @Override
//                public void onAdClicked(Ad ad) {
//                }
//
//                @Override
//                public void onLoggingImpression(Ad ad) {
//
//                }
//            });
//        } catch (Exception e) {
//            Log.e(TAG, "showBannerAd: " + e);
//        }
//    }
}
