package com.cradoapps.whatsapp_toolkit.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.bumptech.glide.Glide;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.activity.HomeActivity;

import me.grantland.widget.AutofitTextView;


public class QuickAccessGridAdapter extends BaseAdapter {

    private final Context mContext;
    private final String[] ActivitiesList;
    RelativeLayout grid_item_RL;
    View grid;

    // 1
    public QuickAccessGridAdapter(Context context, String[] ActivitiesList) {
        this.mContext = context;
        this.ActivitiesList = ActivitiesList;
    }

    // 2
    @Override
    public int getCount() {
        return ActivitiesList.length;
    }

    // 3
    @Override
    public long getItemId(int position) {
        return 0;
    }

    // 4
    @Override
    public Object getItem(int position) {
        return null;
    }

    // 5
    @SuppressLint("InflateParams")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        LayoutInflater inflater = (LayoutInflater) mContext
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {

            grid = new View(mContext);
            grid = inflater.inflate(R.layout.recents_grid, null);
            AutofitTextView textView =  grid.findViewById(R.id.grid_text);
            ImageView imageView =  grid.findViewById(R.id.grid_image);
            textView.setText(ActivitiesList[position]);
            setLogo(ActivitiesList[position],imageView);
            grid_item_RL=grid.findViewById(R.id.grid_item_RL);

            grid_item_RL.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ((HomeActivity)grid.getContext()).openActivityFromRecents(ActivitiesList[position],null);
                }
            });


        } else {
            grid = (View) convertView;
        }

        return grid;
    }

    public void setLogo(String ActivityName,ImageView view){

        if(Constants.BROADCASTER_ACTIVITY_LABEL.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.broadcaster_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_DP_EDITOR_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.dpeditor_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_INSTA_DOWNLOADER_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.instadownloader_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_MEMORY_MANAGER_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.memory_manager_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_MY_FILES_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.myfiles_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_PHOTO_EDITOR_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.photoeditor_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_STICKER_MAKER_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.sticker_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_VIDEO_TRIMMER_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.videotrimmer_logo_black)
                    .into(view);
        }else if(Constants.QUICKACCESS_WHATSAPP_STATUS_Activity.equals(ActivityName)){
            Glide.with(mContext)
                    .load(R.drawable.wa_status_logo_black)
                    .into(view);
        }


    }
}
