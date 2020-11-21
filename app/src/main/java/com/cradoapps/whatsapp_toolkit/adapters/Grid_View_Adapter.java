package com.cradoapps.whatsapp_toolkit.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.media.ThumbnailUtils;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;

public class Grid_View_Adapter extends BaseAdapter {


    private Context context;
    Typeface customFont;
    private final String[] FilesARR;

    int Rowcount = 1;

    public Grid_View_Adapter(Context context, String[] files) {
        this.context = context;
        this.FilesARR = files;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
    }

    @SuppressLint("InflateParams")
    public View getView(int position, View convertView, ViewGroup parent) {

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View gridView;

        if (convertView == null) {

            gridView = new View(context);

            // get layout from mobile.xml
            gridView = inflater.inflate(R.layout.grid_item, null);

            // set value into textview
//            TextView textView = (TextView) gridView
//                    .findViewById(R.id.grid_item_label);
//            textView.setText(FilesARR[position]);

            TextView count = (TextView) gridView
                    .findViewById(R.id.count);
            customFont = Typeface.createFromAsset(context.getAssets(), "fonts/GOTHICB.TTF");
            count.setTypeface(customFont);
            count.setText(String.valueOf(Rowcount));

            // set image based on selected text
            ImageView imageView = (ImageView) gridView
                    .findViewById(R.id.grid_item_thumbnail);

            String filepath = FilesARR[position];

            System.out.println("Adapter position: " + position);
            System.out.println("Adapter File Path: " + filepath);

            Bitmap thumb = ThumbnailUtils.createVideoThumbnail(filepath,
                    MediaStore.Images.Thumbnails.MINI_KIND);

            imageView.setImageBitmap(thumb);

//            Glide.with(context)
//                    .load(new File(filepath))
//                    .fitCenter()
//                    .placeholder(R.drawable.image_placeholder)
//                    .into(imageView);


        } else {
            gridView = (View) convertView;
        }

        Rowcount++;
        return gridView;
    }

    @Override
    public int getCount() {
        return FilesARR.length;
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

}
