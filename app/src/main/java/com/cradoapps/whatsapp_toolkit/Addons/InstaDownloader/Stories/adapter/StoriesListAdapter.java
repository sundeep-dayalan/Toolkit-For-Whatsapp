package com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories.fragments.StoriesOverview;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories.utils.OverviewDialog;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.constants.Constants_InstaDownloader;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories.view.BoldTextView;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.Stories.view.RegularTextView;
import com.cradoapps.whatsapp_toolkit.Addons.InstaDownloader.models.UserObject;
import com.cradoapps.whatsapp_toolkit.BuildConfig;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.ClickEffectBouncer;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class StoriesListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Activity context;
    private List<UserObject> userObjects;
    private OverviewDialog overviewDialog;
    private FragmentManager fm;

    public List<Object> mDisplayedValues;


    public StoriesListAdapter(Activity context, boolean showFav) {
        this.userObjects = new ArrayList<>();
        this.mDisplayedValues = new ArrayList<>();
        this.context = context;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));

    }

    public void setUserObjects(List<UserObject> list, List<Object> objectList) {
        userObjects.clear();
        userObjects.addAll(list);
        mDisplayedValues.clear();
        mDisplayedValues.addAll(objectList);
        notifyDataSetChanged();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {

        switch (viewType) {
            case Constants_InstaDownloader.CONTENT_TYPE:
                View dataLayoutView = LayoutInflater.from(viewGroup.getContext()).inflate(
                        R.layout.story_list_object, viewGroup, false);
                return new StoriesListHolder(dataLayoutView);

            default:
                return null;
        }


    }

    @SuppressLint("StaticFieldLeak")
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder1, final int position) {

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(holder1.itemView.getContext()));

        int viewType = getItemViewType(position);

        switch (viewType) {
            case Constants_InstaDownloader.CONTENT_TYPE:

                StoriesListHolder holder = (StoriesListHolder) holder1;
                final UserObject object = (UserObject) mDisplayedValues.get(position);

                fm = ((Insta_Downloader) context).getSupportFragmentManager();

                holder.storyObject.setVisibility(View.VISIBLE);

                holder.realName.setText(object.getRealName());
                holder.userName.setText(object.getUserName());


                Glide.with(context).load(object.getImage()).thumbnail(0.2f).into(holder.userIcon);


                holder.userIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        ClickEffectBouncer.animate(holder.userIcon.getContext(), holder.userIcon);
                        overviewDialog = new OverviewDialog(context, object);
                        overviewDialog.show();
                    }
                });

                holder.storyObject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        ClickEffectBouncer.animate(holder.storyObject.getContext(), holder.storyObject);

                        if (BuildConfig.DEBUG)
                            Log.d(object.getUserName() + "userId", object.getUserId());

                        StoriesOverview overview = new StoriesOverview();
                        Bundle args = new Bundle();
                        args.putString("username", object.getUserName());
                        args.putString("user_id", object.getUserId());
                        overview.setArguments(args);
                        overview.show(fm, "Story Overview");


                    }
                });


                break;


        }


    }


    @Override
    public int getItemCount() {
        return mDisplayedValues.size();
    }


    public class StoriesListHolder extends RecyclerView.ViewHolder {
        private CircleImageView userIcon;
        private TextView userName;
        private TextView realName;
        private LinearLayout storyObject;


        public StoriesListHolder(View view) {
            super(view);

            userIcon = view.findViewById(R.id.story_icon);
            userName = view.findViewById(R.id.user_name);
            realName = view.findViewById(R.id.real_name);
            storyObject = view.findViewById(R.id.story_object);


        }
    }

    @Override
    public int getItemViewType(int position) {

        return Constants_InstaDownloader.CONTENT_TYPE;

        //return mDisplayedValues.get(position) instanceof UserObject ? Constants_InstaDownloader.CONTENT_TYPE : Constants_InstaDownloader.AD_TYPE;
    }


}