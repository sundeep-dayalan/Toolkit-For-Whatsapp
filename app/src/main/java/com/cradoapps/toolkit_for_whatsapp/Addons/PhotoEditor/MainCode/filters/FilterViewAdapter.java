package com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.filters;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.PhotoFilter;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @author <a href="https://github.com/burhanrashid52">Burhanuddin Rashid</a>
 * @version 0.1.2
 * @since 5/23/2018
 */
public class FilterViewAdapter extends RecyclerView.Adapter<FilterViewAdapter.ViewHolder> {

    private FilterListener mFilterListener;
    private List<Pair<String, PhotoFilter>> mPairList = new ArrayList<>();

    public FilterViewAdapter(FilterListener filterListener) {
        mFilterListener = filterListener;
        setupFilters();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.pe_row_filter_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pair<String, PhotoFilter> filterPair = mPairList.get(position);
        Bitmap fromAsset = getBitmapFromAsset(holder.itemView.getContext(), filterPair.first);


        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(holder.itemView.getContext()));
        Glide.with(holder.itemView.getContext())
                .load(getBitmapFromAsset(holder.itemView.getContext(), filterPair.first))
                .apply(new RequestOptions()
                        .fitCenter())
                .into(holder.mImageFilterView);

        //holder.mImageFilterView.setImageBitmap(fromAsset);
        holder.mTxtFilterName.setText(filterPair.second.name().replace("_", " "));
    }

    @Override
    public int getItemCount() {
        return mPairList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView mImageFilterView;
        TextView mTxtFilterName;

        ViewHolder(View itemView) {
            super(itemView);
            mImageFilterView = itemView.findViewById(R.id.imgFilterView);
            mTxtFilterName = itemView.findViewById(R.id.txtFilterName);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    if(EditImageActivity.isEditingForSticker)
//                    {
                    //Toast.makeText(EditImageActivity,"",Toast.LENGTH_SHORT).show();
//                    }else{
                    mFilterListener.onFilterSelected(mPairList.get(getLayoutPosition()).second);
                    //}
                    //   mFilterListener.onFilterSelected(mPairList.get(getLayoutPosition()).second);
                }
            });
        }
    }

    private Bitmap getBitmapFromAsset(Context context, String strName) {
        AssetManager assetManager = context.getAssets();
        InputStream istr = null;
        try {
            istr = assetManager.open(strName);
            return BitmapFactory.decodeStream(istr);
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
            return null;
        }
    }

    private void setupFilters() {

        //replace .jpg to .png

//        mPairList.add(new Pair<>("filters/filter_dummy.jpg", PhotoFilter.NONE));
//        mPairList.add(new Pair<>("filters/auto_fix.jpg", PhotoFilter.AUTO_FIX));
//        mPairList.add(new Pair<>("filters/brightness.jpg", PhotoFilter.BRIGHTNESS));
//        mPairList.add(new Pair<>("filters/contrast.jpg", PhotoFilter.CONTRAST));
//        mPairList.add(new Pair<>("filters/documentary.jpg", PhotoFilter.DOCUMENTARY));
//        mPairList.add(new Pair<>("filters/dual_tone.jpg", PhotoFilter.DUE_TONE));
//        mPairList.add(new Pair<>("filters/fill_light.jpg", PhotoFilter.FILL_LIGHT));
//        mPairList.add(new Pair<>("filters/fish_eye.jpg", PhotoFilter.FISH_EYE));
//        mPairList.add(new Pair<>("filters/grain.jpg", PhotoFilter.GRAIN));
//        mPairList.add(new Pair<>("filters/gray_scale.jpg", PhotoFilter.GRAY_SCALE));
//        mPairList.add(new Pair<>("filters/lomish.jpg", PhotoFilter.LOMISH));
//        mPairList.add(new Pair<>("filters/negative.jpg", PhotoFilter.NEGATIVE));
//        mPairList.add(new Pair<>("filters/posterize.jpg", PhotoFilter.POSTERIZE));
//        mPairList.add(new Pair<>("filters/saturate.jpg", PhotoFilter.SATURATE));
//        mPairList.add(new Pair<>("filters/sepia.jpg", PhotoFilter.SEPIA));
//        mPairList.add(new Pair<>("filters/sharpen.jpg", PhotoFilter.SHARPEN));
//        mPairList.add(new Pair<>("filters/temprature.jpg", PhotoFilter.TEMPERATURE));
//        mPairList.add(new Pair<>("filters/tint.jpg", PhotoFilter.TINT));
//        mPairList.add(new Pair<>("filters/vignette.jpg", PhotoFilter.VIGNETTE));
//        mPairList.add(new Pair<>("filters/cross_process.jpg", PhotoFilter.CROSS_PROCESS));
//        mPairList.add(new Pair<>("filters/b_n_w.jpg", PhotoFilter.BLACK_WHITE));
//        mPairList.add(new Pair<>("filters/flip_horizental.jpg", PhotoFilter.FLIP_HORIZONTAL));
//        mPairList.add(new Pair<>("filters/flip_vertical.jpg", PhotoFilter.FLIP_VERTICAL));
//        mPairList.add(new Pair<>("filters/rotate.jpg", PhotoFilter.ROTATE));


        //OLD WORKING PAIRS
//        mPairList.add(new Pair<>("new_filters/none.jpg", PhotoFilter.NONE));
//        mPairList.add(new Pair<>("new_filters/brightness.jpg", PhotoFilter.BRIGHTNESS));
//        mPairList.add(new Pair<>("new_filters/contrast.jpg", PhotoFilter.CONTRAST));
//        mPairList.add(new Pair<>("new_filters/documentary.jpg", PhotoFilter.DOCUMENTARY));
//        mPairList.add(new Pair<>("new_filters/dual_tone.jpg", PhotoFilter.DUE_TONE));
//        mPairList.add(new Pair<>("new_filters/fill_light.jpg", PhotoFilter.FILL_LIGHT));
//        mPairList.add(new Pair<>("new_filters/auto_fix.jpg", PhotoFilter.AUTO_FIX));
//        mPairList.add(new Pair<>("new_filters/fish_eye.jpg", PhotoFilter.FISH_EYE));
//        mPairList.add(new Pair<>("new_filters/grain.jpg", PhotoFilter.GRAIN));
//        mPairList.add(new Pair<>("new_filters/gray_scale.jpg", PhotoFilter.GRAY_SCALE));
//        mPairList.add(new Pair<>("new_filters/lomish.jpg", PhotoFilter.LOMISH));
//        mPairList.add(new Pair<>("new_filters/negative.jpg", PhotoFilter.NEGATIVE));
//        mPairList.add(new Pair<>("new_filters/posterize.jpg", PhotoFilter.POSTERIZE));
//        mPairList.add(new Pair<>("new_filters/saturate.jpg", PhotoFilter.SATURATE));
//        mPairList.add(new Pair<>("new_filters/sepia.jpg", PhotoFilter.SEPIA));
//        mPairList.add(new Pair<>("new_filters/sharpen.jpg", PhotoFilter.SHARPEN));
//        mPairList.add(new Pair<>("new_filters/temprature.jpg", PhotoFilter.TEMPERATURE));
//        mPairList.add(new Pair<>("new_filters/tint.jpg", PhotoFilter.TINT));
//        mPairList.add(new Pair<>("new_filters/vignette.jpg", PhotoFilter.VIGNETTE));
//        mPairList.add(new Pair<>("new_filters/cross_process.jpg", PhotoFilter.CROSS_PROCESS));
//        mPairList.add(new Pair<>("new_filters/b_n_w.jpg", PhotoFilter.BLACK_WHITE));
//        mPairList.add(new Pair<>("new_filters/flip_horizental.jpg", PhotoFilter.FLIP_HORIZONTAL));
//        mPairList.add(new Pair<>("new_filters/flip_vertical.jpg", PhotoFilter.FLIP_VERTICAL));
//        mPairList.add(new Pair<>("new_filters/rotate.jpg", PhotoFilter.ROTATE));

        //UDATED ARRANGEMENT AS RATHISH REQUESTED
        mPairList.add(new Pair<>("new_filters/none.jpg", PhotoFilter.NONE));
        mPairList.add(new Pair<>("new_filters/contrast.jpg", PhotoFilter.CONTRAST));
        mPairList.add(new Pair<>("new_filters/auto_fix.jpg", PhotoFilter.AUTO_FIX));
        mPairList.add(new Pair<>("new_filters/gray_scale.jpg", PhotoFilter.GRAY_SCALE));
        mPairList.add(new Pair<>("new_filters/saturate.jpg", PhotoFilter.SATURATE));
        mPairList.add(new Pair<>("new_filters/temprature.jpg", PhotoFilter.TEMPERATURE));
        mPairList.add(new Pair<>("new_filters/cross_process.jpg", PhotoFilter.CROSS_PROCESS));
        mPairList.add(new Pair<>("new_filters/brightness.jpg", PhotoFilter.BRIGHTNESS));
        mPairList.add(new Pair<>("new_filters/documentary.jpg", PhotoFilter.DOCUMENTARY));
        mPairList.add(new Pair<>("new_filters/dual_tone.jpg", PhotoFilter.DUE_TONE));
        mPairList.add(new Pair<>("new_filters/fill_light.jpg", PhotoFilter.FILL_LIGHT));
        mPairList.add(new Pair<>("new_filters/fish_eye.jpg", PhotoFilter.FISH_EYE));
        mPairList.add(new Pair<>("new_filters/grain.jpg", PhotoFilter.GRAIN));
        mPairList.add(new Pair<>("new_filters/lomish.jpg", PhotoFilter.LOMISH));
        mPairList.add(new Pair<>("new_filters/negative.jpg", PhotoFilter.NEGATIVE));
        mPairList.add(new Pair<>("new_filters/posterize.jpg", PhotoFilter.POSTERIZE));
        mPairList.add(new Pair<>("new_filters/sepia.jpg", PhotoFilter.SEPIA));
        mPairList.add(new Pair<>("new_filters/sharpen.jpg", PhotoFilter.SHARPEN));
        mPairList.add(new Pair<>("new_filters/tint.jpg", PhotoFilter.TINT));
        mPairList.add(new Pair<>("new_filters/vignette.jpg", PhotoFilter.VIGNETTE));
        mPairList.add(new Pair<>("new_filters/b_n_w.jpg", PhotoFilter.BLACK_WHITE));
        mPairList.add(new Pair<>("new_filters/flip_horizental.jpg", PhotoFilter.FLIP_HORIZONTAL));
        mPairList.add(new Pair<>("new_filters/flip_vertical.jpg", PhotoFilter.FLIP_VERTICAL));
        mPairList.add(new Pair<>("new_filters/rotate.jpg", PhotoFilter.ROTATE));


    }
}
