/*
 * Copyright (c) WhatsApp Inc. and its affiliates.
 * All rights reserved.
 *
 * This source code is licensed under the BSD-style license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator;

import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.sundeep.Rado_Whatsapp_Toolkit.R;


class StickerPackListItemViewHolder extends RecyclerView.ViewHolder {

    final View container;
    final TextView titleView;
    final TextView publisherView;
    final TextView filesizeView, add_to_whatsapp_button_TV;
    final ImageView addButton;
    final LinearLayout imageRowView;
    Typeface customFont_B, customFont_L, customFont_google_regular;
    RelativeLayout add_to_whatsapp_button_bg;

    StickerPackListItemViewHolder(final View itemView) {
        super(itemView);
        container = itemView;
        titleView = itemView.findViewById(R.id.sticker_pack_title);
        publisherView = itemView.findViewById(R.id.sticker_pack_publisher);
        filesizeView = itemView.findViewById(R.id.sticker_pack_filesize);
        addButton = itemView.findViewById(R.id.add_button_on_list);
        imageRowView = itemView.findViewById(R.id.sticker_packs_list_item_image_list);
        add_to_whatsapp_button_bg = itemView.findViewById(R.id.add_to_whatsapp_button_bg);
        add_to_whatsapp_button_TV = itemView.findViewById(R.id.add_to_whatsapp_button_TV);

        customFont_B = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_google_regular = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/googlesans_regular.ttf");
        titleView.setTypeface(customFont_B);
        publisherView.setTypeface(customFont_L);
        filesizeView.setTypeface(customFont_L);
        add_to_whatsapp_button_TV.setTypeface(customFont_google_regular);
    }
}