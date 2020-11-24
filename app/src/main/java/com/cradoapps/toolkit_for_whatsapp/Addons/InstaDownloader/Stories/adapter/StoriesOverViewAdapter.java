package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.ViewStoryActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.utils.SquareLayout;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.constants.Constants_InstaDownloader;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.InternetConnectivityHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Crado on 04-09-2020.
 */

public class StoriesOverViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<Object> modelList = new ArrayList<>();
    private List<String> storyModels = new ArrayList<>();
    private Context context;


    public StoriesOverViewAdapter(Context context) {
        this.context = context;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
    }


    public void addAll(List<Object> m, List<String> s) {
        modelList.clear();
        storyModels.clear();
        modelList.addAll(m);
        storyModels.addAll(s);
        notifyDataSetChanged();
    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {

        switch (viewType) {
            case Constants_InstaDownloader.CONTENT_TYPE:
                View dataLayoutView = LayoutInflater.from(viewGroup.getContext()).inflate(
                        R.layout.stories_overview_object, viewGroup, false);
                return new StoriesOverViewHolder(dataLayoutView);

            default:
                return null;
        }


    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder1, final int position) {

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(holder1.itemView.getContext()));


        int viewType = getItemViewType(position);

        switch (viewType) {
            case Constants_InstaDownloader.CONTENT_TYPE:
                StoriesOverViewHolder holder = (StoriesOverViewHolder) holder1;

                holder.setIsRecyclable(false);
                final String model = (String) modelList.get(position);

                if (!model.endsWith(".jpg")) {
                    holder.isVideo.setVisibility(View.VISIBLE);
                    Glide.with(context).load(model).thumbnail(0.2f).into(holder.imageView);
                } else {
                    holder.isVideo.setVisibility(View.GONE);
                    String url = model.substring(0, model.length() - 4);

                    Glide.with(context).load(url).thumbnail(0.2f).into(holder.imageView);
                }

                holder.layout.setVisibility(View.VISIBLE);

                holder.layout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        ClickEffectBouncer.animate(holder.layout.getContext(), holder.layout);

                        if (new InternetConnectivityHelper(App.getAppContext()).isOnline()) {
                            System.out.println("URL REQ: " + storyModels.get(position));

                            Intent intent = new Intent(context, ViewStoryActivity.class);
                            intent.putExtra("isFromNet", true);
                            intent.putStringArrayListExtra("urls", (ArrayList<String>) storyModels);
                            intent.putExtra("pos", position);
                            context.startActivity(intent);
                            //((Activity) context).overridePendingTransition(R.anim.enter_main, R.anim.exit_splash);
                        } else {
                            Toast.makeText(App.getAppContext(), "No internet connection!", Toast.LENGTH_SHORT).show();
                        }


                    }
                });

                break;


        }


    }

    @Override
    public int getItemCount() {
        return modelList.size();
    }


    public class StoriesOverViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageView;
        private ImageView isVideo;
        private SquareLayout layout;

        public StoriesOverViewHolder(View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.overview_media_holder);
            isVideo = itemView.findViewById(R.id.overview_is_video);
            this.layout = itemView.findViewById(R.id.select_stories_overview_item);
        }
    }


    @Override
    public int getItemViewType(int position) {
        return Constants_InstaDownloader.CONTENT_TYPE;
        // return modelList.get(position) instanceof String?Constants_InstaDownloader.CONTENT_TYPE:Constants_InstaDownloader.AD_TYPE;
    }


}
