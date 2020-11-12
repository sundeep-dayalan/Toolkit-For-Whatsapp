package com.cradoapps.whatsapp_toolkit.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.cradoapps.whatsapp_toolkit.R;


public class RecentActivitiesAdapter extends BaseAdapter {

    private final Context mContext;
    private final String[] ActivitiesList;

    // 1
    public RecentActivitiesAdapter(Context context, String[] ActivitiesList) {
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
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View grid;
        LayoutInflater inflater = (LayoutInflater) mContext
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {

            grid = new View(mContext);
            grid = inflater.inflate(R.layout.recents_grid, null);
            TextView textView = (TextView) grid.findViewById(R.id.grid_text);
            ImageView imageView = (ImageView)grid.findViewById(R.id.grid_image);
            textView.setText(ActivitiesList[position]);
            imageView.setImageResource(R.drawable.broadcaster_logo_black);
        } else {
            grid = (View) convertView;
        }

        return grid;
    }
}
