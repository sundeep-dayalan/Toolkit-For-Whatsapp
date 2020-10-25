package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments;

import android.content.Context;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.adapter.StoriesOverViewAdapter;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.StoryModel;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.UserObject;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.InternetConnectivityHelper;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.SharedPrefs;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import java.util.ArrayList;


/**
 * Created by Crado on 04-09-2020.
 */

public class StoriesOverview extends DialogFragment {

    private TextView username;
    private RecyclerView recyclerView;
    private ArrayList<Object> modelList;
    private ArrayList<String> modelListCopy;
    private ArrayList<StoryModel> stories;
    private StoriesOverViewAdapter adapter;
    private UserObject user;
    private String name, id;
    private LinearLayout noNet, noStories;

    private TextView back;

    RelativeLayout progressBarLayout;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialogStyle);

        //getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//  set status text dark

        //getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//  set status text dark
      //  getActivity().getWindow().setStatusBarColor(ContextCompat.getColor(getContext(),R.color.black));// set status background white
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

        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(view.getContext()));

        username = view.findViewById(R.id.stories_overview_username);
        Typeface customFont_B = Typeface.createFromAsset( getContext().getResources().getAssets(), "fonts/googlesans_bold.ttf");
        Typeface customFont_L= Typeface.createFromAsset(getContext().getResources().getAssets(), "fonts/googlesans_medium.ttf");
        Typeface customFont_M= Typeface.createFromAsset(getContext().getResources().getAssets(), "fonts/googlesans_regular.ttf");
        username.setTypeface(customFont_L);
        recyclerView = view.findViewById(R.id.stories_overview_rv);
        noNet = view.findViewById(R.id.no_net_overview_stories);

        noStories = view.findViewById(R.id.no_stories_found);
        back = view.findViewById(R.id.back);
        progressBarLayout=view.findViewById(R.id.progressBarLayout);

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 3));

        modelList = new ArrayList<>();
        modelListCopy = new ArrayList<>();
        stories = new ArrayList<>();
        adapter = new StoriesOverViewAdapter(getActivity());
        recyclerView.setAdapter(adapter);

        name = getArguments().getString("username");
        id = getArguments().getString("user_id");
        username.setText(name);


        setStories();

        back.setOnClickListener(v -> {
            dismiss();

            ((Insta_Downloader)getContext()).setTheme();
        });

        return view;
    }

    private void setStories() {

        InternetConnectivityHelper internetConnectivityHelper=new InternetConnectivityHelper(getContext());

        if (internetConnectivityHelper.isOnline()) {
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
                CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                e.printStackTrace();
            }

            return response;
        }

        @Override
        protected void onPostExecute(String s) {

            progressBarLayout.setVisibility(View.GONE);

            if (modelList.size() == 0)
                noStories.setVisibility(View.VISIBLE);
            else {
                adapter.addAll(modelList, modelListCopy);
            }

        }
    }

}
