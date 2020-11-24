package com.cradoapps.toolkit_for_whatsapp.Bottom_Fragment;


import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.activity.ViewFiles_GridView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.whatsapp_toolkit.R;

public class sort_viewfiles extends BottomSheetDialogFragment {

    ListView list;
    TextView desc, head;
    RelativeLayout newest, oldest;
    Typeface customFont_B, customFont_L;

    public sort_viewfiles() {
        // Required empty public constructor
    }


    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_sort_viewfiles, container, false);
        View layoutOutView = v;

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(v.getContext()));

        list = v.findViewById(R.id.list);
        desc = v.findViewById(R.id.desc);
        head = v.findViewById(R.id.head);
        newest = v.findViewById(R.id.newest);
        oldest = v.findViewById(R.id.oldest);
        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_L = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        head.setTypeface(customFont_L);
        desc.setTypeface(customFont_L);

//        String[] values = new String[] { "2019",
//                "2020",
//        };

        String years[] = ((ViewFiles_GridView) getContext()).availableYears.toArray(new String[((ViewFiles_GridView) getContext()).availableYears.size()]);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(v.getContext(),
                android.R.layout.simple_list_item_1, android.R.id.text1, years);
        list.setAdapter(adapter);

        if (years.length == 1) {
            list.setVisibility(View.GONE);
            desc.setVisibility(View.GONE);
        }


        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {

                // ListView Clicked item index
                int itemPosition = position;

                // ListView Clicked item value
                String itemValue = (String) list.getItemAtPosition(position);

                // Show Alert
//                Toast.makeText(v.getContext(),
//                        "Position :"+itemPosition+"  ListItem : " +itemValue , Toast.LENGTH_LONG)
//                        .show();


                ((ViewFiles_GridView) getContext()).yearSort = true;
                ((ViewFiles_GridView) getContext()).searchYear = itemValue;
                ((ViewFiles_GridView) getContext()).getDirFiles();
                ((ViewFiles_GridView) getContext()).cancel();

            }

        });

        newest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((ViewFiles_GridView) getContext()).newestOnTop = true;
                ((ViewFiles_GridView) getContext()).yearSort = false;
                ((ViewFiles_GridView) getContext()).getDirFiles();
                ((ViewFiles_GridView) getContext()).cancel();
            }
        });

        oldest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((ViewFiles_GridView) getContext()).newestOnTop = false;
                ((ViewFiles_GridView) getContext()).yearSort = false;
                ((ViewFiles_GridView) getContext()).getDirFiles();
                ((ViewFiles_GridView) getContext()).cancel();


            }
        });

        return v;
    }
}
