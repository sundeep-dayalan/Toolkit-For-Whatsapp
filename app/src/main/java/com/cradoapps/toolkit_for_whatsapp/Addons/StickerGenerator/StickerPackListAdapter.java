/*
 * Copyright (c) WhatsApp Inc. and its affiliates.
 * All rights reserved.
 *
 * This source code is licensed under the BSD-style license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Html;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.FileUtils;
import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.StickerGenerator_JSON;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.facebook.drawee.view.SimpleDraweeView;
import com.cradoapps.whatsapp_toolkit.R;

import org.json.JSONException;

import java.io.IOException;
import java.util.List;

public class StickerPackListAdapter extends RecyclerView.Adapter<StickerPackListItemViewHolder> {
    @NonNull
    private List<StickerPack> stickerPacks;
    @NonNull
    private final OnAddButtonClickedListener onAddButtonClickedListener;
    private int maxNumberOfStickersInARow;
    private int minMarginBetweenImages;
    Context context;


    StickerPackListAdapter(@NonNull List<StickerPack> stickerPacks, @NonNull OnAddButtonClickedListener onAddButtonClickedListener) {
        this.stickerPacks = stickerPacks;
        this.onAddButtonClickedListener = onAddButtonClickedListener;
    }

    @NonNull
    @Override
    public StickerPackListItemViewHolder onCreateViewHolder(@NonNull final ViewGroup viewGroup, final int i) {
        context = viewGroup.getContext();
        final LayoutInflater layoutInflater = LayoutInflater.from(context);
        final View stickerPackRow = layoutInflater.inflate(R.layout.sg_sticker_packs_list_item, viewGroup, false);
        return new StickerPackListItemViewHolder(stickerPackRow);
    }

    @Override
    public void onBindViewHolder(@NonNull final StickerPackListItemViewHolder viewHolder, final int index) {
        StickerPack pack = stickerPacks.get(index);
        final Context context = viewHolder.publisherView.getContext();
        viewHolder.publisherView.setText(pack.publisher);
        //viewHolder.filesizeView.setText(Formatter.formatShortFileSize(context, pack.getTotalSize()));
        viewHolder.filesizeView.setText(FileUtils.getFolderSizeLabel(Constants.STICKERS_DIRECTORY_PATH + pack.identifier));

        try {
            List<Sticker> availableStickers=pack.getStickers();
            if(availableStickers.size()>=3){
                viewHolder.add_to_whatsapp_button_bg.setVisibility(View.VISIBLE);
            }
            else{
                viewHolder.add_to_whatsapp_button_bg.setVisibility(View.GONE);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }


        viewHolder.titleView.setText(pack.name);
        viewHolder.container.setOnClickListener(view -> {
            Intent intent = new Intent(view.getContext(), StickerPackDetailsActivity.class);
            intent.putExtra(StickerPackDetailsActivity.EXTRA_SHOW_UP_BUTTON, true);
            intent.putExtra(StickerPackDetailsActivity.EXTRA_STICKER_PACK_DATA, pack);
            view.getContext().startActivity(intent);
        });
        viewHolder.imageRowView.removeAllViews();
        //if this sticker pack contains less stickers than the max, then take the smaller size.
        int actualNumberOfStickersToShow = Math.min(maxNumberOfStickersInARow, pack.getStickers().size());

        for (int i = 0; i < actualNumberOfStickersToShow; i++) {

//            for (int i=0;i<stickerPackList.size();i++)
//            {
            //    Log.i("LIST_SIZE "+i, "\n" +  stickerPackList.get(i).getStickers().get(0).imageFileName);
//            }


            try {

                final SimpleDraweeView rowImage = (SimpleDraweeView) LayoutInflater.from(context).inflate(R.layout.sg_sticker_packs_list_image_item, viewHolder.imageRowView, false);
                //  Log.d("URI_PATH", "Setting URI from "+ StickerPackLoader.getStickerAssetUri(pack.identifier, pack.getStickers().get(i).imageFileName).getPath());

                rowImage.setImageURI(StickerPackLoader.getStickerAssetUri(pack.identifier, pack.getStickers().get(i).imageFileName));
                // rowImage.setImageURI(StickerPackLoader.getStickerAssetUri(pack.identifier, "1abcd.webp"));
                //rowImage.setImageURI(ImageUtils.getStickerImageAsset(pack.identifier, pack.getStickers().get(i).imageFileName));
                final LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rowImage.getLayoutParams();
                final int marginBetweenImages = minMarginBetweenImages - lp.leftMargin - lp.rightMargin;
                if (i != actualNumberOfStickersToShow - 1 && marginBetweenImages > 0) { //do not set the margin for the last image
                    lp.setMargins(lp.leftMargin, lp.topMargin, lp.rightMargin + marginBetweenImages, lp.bottomMargin);
                    rowImage.setLayoutParams(lp);
                }
                viewHolder.imageRowView.addView(rowImage);


            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);

                e.printStackTrace();
            }
        }
        setAddButtonAppearance(viewHolder.addButton, pack, viewHolder.add_to_whatsapp_button_bg, viewHolder.add_to_whatsapp_button_TV);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        viewHolder.container.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {


                builder.setTitle("Delete sticker pack");
                builder.setMessage("Are you sure?");
                builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int which) {
                        // Do nothing but close the dialog

                        Toast.makeText(context, "Sticker pack deleted ", Toast.LENGTH_SHORT).show();
                        try {
                            StickerGenerator_JSON.deleteStickerPack(pack.identifier);
                            ((StickerPackListActivity) context).updateStickerList();
                        } catch (JSONException | IOException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                            e.printStackTrace();
                        }

                        dialog.dismiss();
                    }
                });

                builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        // Do nothing
                        dialog.dismiss();
                    }
                });

                builder.show();

                return false;
            }
        });
    }

    private void setAddButtonAppearance(ImageView addButton, StickerPack pack, RelativeLayout bg, TextView txt) {
        if (pack.getIsWhitelisted()) {
            addButton.setImageResource(R.drawable.sticker_3rdparty_added);
            addButton.setClickable(false);
            addButton.setOnClickListener(null);
            setBackground(addButton, null);

            //new
            bg.setBackgroundColor(Color.parseColor("#ffffff"));
            String s = "<i>Added to WhatsApp</i>";
            txt.setText(Html.fromHtml(s));
            txt.setTextColor(Color.parseColor("#ABB5A0A0"));
            bg.setClickable(false);
            txt.setClickable(false);
            //txt.setText("Added to WhatsApp");

        } else {
            addButton.setImageResource(R.drawable.sticker_3rdparty_add);
            bg.setOnClickListener(v ->  onAddButtonClickedListener.onAddButtonClicked(pack));
            TypedValue outValue = new TypedValue();
            addButton.getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
            addButton.setBackgroundResource(outValue.resourceId);

            //new
            bg.setBackgroundResource(R.drawable.ash_rounded_button);
            txt.setText("Add to WhatsApp");
        }
    }

    private void setBackground(View view, Drawable background) {
        if (Build.VERSION.SDK_INT >= 16) {
            view.setBackground(background);
        } else {
            view.setBackgroundDrawable(background);
        }
    }

    @Override
    public int getItemCount() {
        return stickerPacks.size();
    }

    void setImageRowSpec(int maxNumberOfStickersInARow, int minMarginBetweenImages) {
        this.minMarginBetweenImages = minMarginBetweenImages;
        if (this.maxNumberOfStickersInARow != maxNumberOfStickersInARow) {
            this.maxNumberOfStickersInARow = maxNumberOfStickersInARow;
            notifyDataSetChanged();
        }
    }

    void setStickerPackList(List<StickerPack> stickerPackList) {
        this.stickerPacks = stickerPackList;
    }

    public interface OnAddButtonClickedListener {
        void onAddButtonClicked(StickerPack stickerPack);
    }
}
