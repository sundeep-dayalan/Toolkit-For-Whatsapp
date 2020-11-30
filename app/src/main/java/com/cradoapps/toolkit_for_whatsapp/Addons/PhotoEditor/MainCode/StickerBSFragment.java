package com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

public class StickerBSFragment extends BottomSheetDialogFragment {

    public StickerBSFragment() {
        // Required empty public constructor
    }

    public StickerListener mStickerListener;

    public void setStickerListener(StickerListener stickerListener) {
        mStickerListener = stickerListener;
    }

    public interface StickerListener {
        void onStickerClick(Bitmap bitmap);
    }

    private BottomSheetBehavior.BottomSheetCallback mBottomSheetBehaviorCallback = new BottomSheetBehavior.BottomSheetCallback() {

        @Override
        public void onStateChanged(@NonNull View bottomSheet, int newState) {
            if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                dismiss();
            }

        }

        @Override
        public void onSlide(@NonNull View bottomSheet, float slideOffset) {
        }
    };


    @SuppressLint("RestrictedApi")
    @Override
    public void setupDialog(Dialog dialog, int style) {
        super.setupDialog(dialog, style);
        View contentView = View.inflate(getContext(), R.layout.pe_fragment_bottom_sticker_emoji_dialog, null);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(contentView.getContext()));
        dialog.setContentView(contentView);
        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) ((View) contentView.getParent()).getLayoutParams();
        CoordinatorLayout.Behavior behavior = params.getBehavior();

        if (behavior != null && behavior instanceof BottomSheetBehavior) {
            ((BottomSheetBehavior) behavior).setBottomSheetCallback(mBottomSheetBehaviorCallback);
        }
        ((View) contentView.getParent()).setBackgroundColor(getResources().getColor(android.R.color.white));
        RecyclerView rvEmoji = contentView.findViewById(R.id.rvEmoji);

        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 3);
        rvEmoji.setLayoutManager(gridLayoutManager);
        StickerAdapter stickerAdapter = new StickerAdapter();
        rvEmoji.setAdapter(stickerAdapter);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    public class StickerAdapter extends RecyclerView.Adapter<StickerAdapter.ViewHolder> {

        int[] stickerList = new int[]{
                R.drawable.hair_a,R.drawable.hair_b,R.drawable.hair_c,R.drawable.hair_d,R.drawable.hair_e,R.drawable.hair_f,R.drawable.hair_g,R.drawable.hair_h,R.drawable.hair_i,R.drawable.hair_j,
                R.drawable.love_a,R.drawable.love_b,R.drawable.love_c,R.drawable.love_d,R.drawable.love_e,
                R.drawable.mask_a,R.drawable.mask_b,R.drawable.mask_c,
                R.drawable.moustache_a,R.drawable.moustache_b,R.drawable.moustache_c,R.drawable.moustache_d,R.drawable.moustache_e,R.drawable.moustache_f,R.drawable.moustache_g,
                R.drawable.thug_life_a,R.drawable.thug_life_b,R.drawable.thug_life_c,R.drawable.thug_life_d,R.drawable.thug_life_e,R.drawable.thug_life_f,R.drawable.thug_life_g,R.drawable.thug_life_h,R.drawable.thug_life_i,R.drawable.thug_life_j,R.drawable.thug_life_k,R.drawable.thug_life_l,R.drawable.thug_life_m,
                R.drawable.bodymask_a,R.drawable.bodymask_b,R.drawable.bodymask_c,
                R.drawable.bubble_a,R.drawable.bubble_b,R.drawable.bubble_c,R.drawable.bubble_d,
                R.drawable.celebrations_a,R.drawable.celebrations_b,R.drawable.celebrations_c,R.drawable.celebrations_d,R.drawable.celebrations_e,R.drawable.celebrations_f,R.drawable.celebrations_g,R.drawable.celebrations_h,R.drawable.celebrations_i,R.drawable.celebrations_j,R.drawable.celebrations_k,R.drawable.celebrations_l,R.drawable.celebrations_m,R.drawable.celebrations_n,R.drawable.celebrations_o,R.drawable.celebrations_q,R.drawable.celebrations_r,
                R.drawable.glasses_a,R.drawable.glasses_b,R.drawable.glasses_c,R.drawable.glasses_d,R.drawable.glasses_e,R.drawable.glasses_f,R.drawable.glasses_g,R.drawable.glasses_h,R.drawable.glasses_i
        };

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.pe_row_sticker, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {


            Glide.with(holder.itemView.getContext())
                    .load(stickerList[position])
                    .into(holder.imgSticker);
            //holder.imgSticker.setImageResource(stickerList[position]);
        }

        @Override
        public int getItemCount() {
            return stickerList.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgSticker;

            ViewHolder(View itemView) {
                super(itemView);
                imgSticker = itemView.findViewById(R.id.imgSticker);

                itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (mStickerListener != null) {
                            mStickerListener.onStickerClick(
                                    BitmapFactory.decodeResource(getResources(),
                                            stickerList[getLayoutPosition()]));
                        }
                        dismiss();
                    }
                });
            }
        }
    }

    private String convertEmoji(String emoji) {
        String returnedEmoji = "";
        try {
            int convertEmojiToInt = Integer.parseInt(emoji.substring(2), 16);
            returnedEmoji = getEmojiByUnicode(convertEmojiToInt);
        } catch (NumberFormatException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            returnedEmoji = "";
        }
        return returnedEmoji;
    }

    private String getEmojiByUnicode(int unicode) {
        return new String(Character.toChars(unicode));
    }


}