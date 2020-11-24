package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.Button;

import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.constants.Constants_InstaDownloader;


/**
 * Created by nitin on 19/05/19.
 */

@SuppressLint("AppCompatCustomView")
public class RegularButton extends Button {

    public RegularButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    public RegularButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RegularButton(Context context) {
        super(context);
        init();
    }

    private void init() {
        Typeface tf = Typeface.createFromAsset(getContext().getAssets(),
                Constants_InstaDownloader.REGULAR_FONT);
        setTypeface(tf);
    }
}
