package com.cradoapps.whatsapp_toolkit.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;

import java.io.File;

public class Grid_View_Adapter_for_Stories extends BaseAdapter {


    private Context context;
    Typeface customFont;
    private String[] FilesARR = null;

    public Grid_View_Adapter_for_Stories(Context context, String[] files) {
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

            //  gridView = new View(context);

            gridView = inflater.inflate(R.layout.grid_item_for_stories, null);

//            TextView count = (TextView) gridView
//                    .findViewById(R.id.count);
//            customFont = Typeface.createFromAsset(context.getAssets(), "fonts/GOTHICB.TTF");
//            count.setTypeface(customFont);
//            count.setText(String.valueOf(position+1));

            // set image based on selected text
            ImageView imageView = (ImageView) gridView
                    .findViewById(R.id.gridImage);


            TextView playSymbol = gridView.findViewById(R.id.playSymbol);

            TextView path_TV = gridView.findViewById(R.id.path);

            String filepath = FilesARR[position];

            path_TV.setText(filepath);

            if (filepath.contains("mp4") | filepath.contains("mp4")) {
                playSymbol.setVisibility(View.VISIBLE);
//                Bitmap thumb = ThumbnailUtils.createVideoThumbnail(filepath,
//                        MediaStore.Images.Thumbnails.MINI_KIND);
                //Bitmap bmImg = BitmapFactory.decodeFile(filepath);
                // imageView.setImageBitmap(thumb);

                //     System.out.println("PATH "+filepath);

//                Picasso.get()
//                        .load(new File(filepath)) // Add this
//                        .config(Bitmap.Config.RGB_565)
//                        .fit().centerCrop()
//                        .into(imageView);

                Glide.with(context)
                        .load(new File(filepath))
                        .into(imageView);

            } else {
                playSymbol.setVisibility(View.GONE);
                //Bitmap bmImg = BitmapFactory.decodeFile(filepath);
//                imageView.setImageBitmap(bmImg);


                // System.out.println("PATH "+filepath);
//                Picasso.get()
//                        .load(new File(filepath)) // Add this
//                        .config(Bitmap.Config.RGB_565)
//                        .fit().centerCrop()
//                        .into(imageView);

                Glide.with(context)
                        .load(new File(filepath)) // Add this
                        .centerCrop()
                        .into(imageView);
            }
//


//            if (mobile.equals("Windows")) {
//                imageView.setImageResource(R.drawable.windows_logo);
//            } else if (mobile.equals("iOS")) {
//                imageView.setImageResource(R.drawable.ios_logo);
//            } else if (mobile.equals("Blackberry")) {
//                imageView.setImageResource(R.drawable.blackberry_logo);
//            } else {
//                imageView.setImageResource(R.drawable.android_logo);
//            }

        } else {
            gridView = (View) convertView;
        }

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
        return position;
    }


    @Override
    public int getItemViewType(int position) {
        return position;
    }


}