package com.cradoapps.whatsapp_toolkit.activity.Broadcaster;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.cradoapps.whatsapp_toolkit.Utils.App;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.whatsapp_toolkit.Utils.ClickEffectBouncer;
import com.cradoapps.whatsapp_toolkit.Utils.DoubleClickPreventer;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormatSymbols;

import me.grantland.widget.AutofitTextView;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder> {

    public static JSONObject JSON_Obj;
    private int dataLength;
    public static boolean dataPresent = false;

    boolean isLongPressed = false;


    public class MyViewHolder extends RecyclerView.ViewHolder {

        private TextView mTitle, time, time_desc;
        private TextView head, desc;
        private AutofitTextView days;
        private TextView no_reminder_icon;
        ImageView share_icon, broadcast_Type;
        RelativeLayout shareLayout;
        Typeface customFont_B, customFont_L, customFont_M, gothic;

        CardView detailsLayout;


        public MyViewHolder(View itemView) {
            super(itemView);

            //  mTitle = itemView.findViewById(R.id.txtTitle);
            time = itemView.findViewById(R.id.time);
            time_desc = itemView.findViewById(R.id.time_desc);
            head = itemView.findViewById(R.id.head);
            desc = itemView.findViewById(R.id.desc);
            days = itemView.findViewById(R.id.days);
//            backup_TV= itemView.findViewById(R.id.backup_TV);
//            share_TV= itemView.findViewById(R.id.share_TV);
            share_icon = itemView.findViewById(R.id.share_icon);
            no_reminder_icon = itemView.findViewById(R.id.no_reminder_icon);
            broadcast_Type = itemView.findViewById(R.id.broadcast_Type);

            customFont_B = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/googlesans_bold.ttf");
            customFont_L = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/googlesans_medium.ttf");
            customFont_M = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/googlesans_regular.ttf");
            gothic = Typeface.createFromAsset(itemView.getContext().getAssets(), "fonts/GOTHICB.TTF");

            time.setTypeface(gothic);
            time_desc.setTypeface(customFont_L);
            head.setTypeface(customFont_B);
            desc.setTypeface(customFont_M);
            days.setTypeface(customFont_M);
//            backup_TV.setTypeface(customFont_M);
//            share_TV.setTypeface(customFont_M);

            shareLayout = itemView.findViewById(R.id.shareLayout);

            detailsLayout = itemView.findViewById(R.id.detailsLayout);


        }
    }

    public RecyclerViewAdapter(JSONObject data) {

        this.JSON_Obj = data;
        try {
            this.dataLength = getSize(JSON_Obj);
            System.out.println("DATA LENGTH: " + this.dataLength);

            if (this.dataLength == 0) {
                if (!Broadcaster.isSearching) {
                    Broadcaster.showAddBroadcasterInfo(true);
                    this.dataPresent = false;
                }


            } else {

                if (!Broadcaster.isSearching) {
                    Broadcaster.showAddBroadcasterInfo(false);
                    this.dataPresent = true;
                }

            }
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.broadcast_list_item, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(holder.itemView.getContext()));

//        TranslateAnimation anim  = new TranslateAnimation(-100, 0, 0, 0);
//        anim.setDuration(300);
//        holder.detailsLayout.setAnimation(anim);


//           if ( ! ((Broadcaster) holder.itemView.getContext()).isSearching) {
//
//            }

//        if ( ! ((Broadcaster) holder.itemView.getContext()).isSearching) {

        try {
            if (position == getSize(JSON_Obj) - 1) {
                setMargins(holder.itemView, 0, 0, 0, 400);
            }
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }

//        }


        try {
            String DATA_Name = getName(position);
            //String DATA_Desc=getDesc(position);  // Discontinued and replaced by Category

//            if (((Broadcaster) holder.itemView.getContext()).isSearching) {
//                if( ! DATA_Name.toLowerCase().trim().contains(((Broadcaster) holder.itemView.getContext()).searchText.toLowerCase().trim()))
//                {
//                    //holder.itemView.setVisibility(View.GONE);
//                    notifyItemRemoved(holder.getAdapterPosition());
//
//                }
//            }

            String DATA_Desc = getCategory(position);
            String DATA_reminderMode = getReminderMode(position);
            boolean DATA_remindMe = remindMe(position);
            String DATA_Time = getTime(position);
            String DATA_Date = getDate(position);
            String DATA_Days = getdays(position);
            boolean DATA_isAutoBackupRequired = isAutoBackupRequired(position);
            boolean DATA_isStatusBroadcaster = isStatusBroadcaster(position);
            String DATA_Id = getId(position);

            holder.head.setText(DATA_Name);
            holder.desc.setText(DATA_Desc);

            if (DATA_isStatusBroadcaster) {
                holder.broadcast_Type.setImageResource(R.drawable.status_logo_white);
            }

            if (DATA_remindMe) {

                try {
                    String arr[] = DATA_Time.split(":");
                    holder.time.setText(arr[0] + ":" + arr[1]);
                    holder.time_desc.setText(arr[2]);
                    holder.no_reminder_icon.setVisibility(View.GONE);

                    if (DATA_reminderMode.equals("Once")) {
                        //02-07-2020
                        String date_arr[] = DATA_Date.split("-");
                        holder.days.setText("Once, " + date_arr[0] + "-" + getMonthName(Integer.parseInt(date_arr[1]) - 1) + "-" + date_arr[2]);
                    } else {
                        holder.days.setText(DATA_Days);
                    }

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                    e.printStackTrace();
                }


            } else {
                holder.time.setVisibility(View.GONE);
                holder.time_desc.setVisibility(View.GONE);
                holder.no_reminder_icon.setVisibility(View.VISIBLE);
                holder.days.setText("No reminder");
            }

//            if (isBackupUpToDate(position)) {
//                holder.backup_TV.setText("Up to date");
//            } else {
//                holder.backup_TV.setText("Backup");
//            }

            holder.share_icon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    DoubleClickPreventer.preventTwoClick(view);
//                    try {
//                        //Toast.makeText(holder.itemView.getContext(),"-"+getId(holder.getAdapterPosition()),Toast.LENGTH_LONG).show();
//
//                        ((Broadcaster) holder.itemView.getContext()).populateForm_andOpen(getId(holder.getAdapterPosition()));
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }

                    try {
                        share(getId(holder.getAdapterPosition()));
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }

                }
            });

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {


                    if (!isLongPressed) {

                        ClickEffectBouncer.animate(holder.itemView.getContext(), holder.itemView);

                        Intent intent = new Intent(holder.itemView.getContext(), Broadcaster_ViewFiles.class);
                        intent.putExtra("broadcaster_id", DATA_Id);
                        holder.itemView.getContext().startActivity(intent);

                        Broadcaster.isSearching = false;

                        System.out.println("Sending ID: " + DATA_Id);
                    } else {
                        isLongPressed = false;
                    }

                }
            });

            holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {

                    isLongPressed = true;

                    Toast.makeText(holder.itemView.getContext(), "Swipe left/right for more options", Toast.LENGTH_LONG).show();

                    return false;
                }
            });

            holder.shareLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    try {
                        share(getId(holder.getAdapterPosition()));
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }


                }
            });


        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            System.out.println("Item not added\n" + e);
            e.printStackTrace();
            holder.itemView.setVisibility(View.GONE);
        }


    }

    private void share(String broadcasterID) {
        //Toast.makeText(App.getAppContext(),"Share",Toast.LENGTH_LONG).show();
        try {

            JSONArray arr = new JSONArray();
            arr = Broadcaster_JSON.getLocalFilesDetailsJSONArray(broadcasterID);

            if (arr.length() == 0) {
                Toast.makeText(App.getAppContext(), "Empty broadcast!", Toast.LENGTH_SHORT).show();
            } else {

                Intent settingsIntent = new Intent(App.getAppContext(), BroadcasterSettings.class);
                settingsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                Bundle args = new Bundle();
                args.putSerializable("UrlArray", arr.toString());
                settingsIntent.putExtra("BUNDLE", args);
                App.getAppContext().startActivity(settingsIntent);
            }

            System.out.println(arr);


        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return dataLength;
    }


    public void removeItem(int position) throws JSONException {

        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        broadcasts.remove(position);

        notifyItemRemoved(position);
        //notifyItemRangeChanged(position, getSize(JSON_Obj));
        // notifyItemRangeChanged(position, getSize(JSON_Obj));
        //notifyDataSetChanged();

        try {
            if (getSize(JSON_Obj) == 0) {
                Broadcaster.showAddBroadcasterInfo(true);
            } else {
                Broadcaster.showAddBroadcasterInfo(false);
            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());

        }
    }

    public void restoreItem() {

        notifyDataSetChanged();
    }

//    public ArrayList<String> getData() {
//        return data;
//    }

    public int getSize(JSONObject object) throws JSONException {
        JSONArray broadcasts = object.getJSONArray("broadcasts");

        return broadcasts.length();
    }

    public String getName(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getString("name");
    }

    public String getDesc(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getString("description");
    }

    public String getCategory(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getString("category");
    }

    public boolean isStatusBroadcaster(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getBoolean("isStatusBroadcaster");
    }

    public String getReminderMode(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        JSONObject reminderObject = singleBroadcastRecord.getJSONObject("reminderDetails");

        return reminderObject.getString("reminderMode");
    }

    public boolean remindMe(int position) throws JSONException {

        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getBoolean("remindMe");
    }

    public String getTime(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        JSONObject reminderObject = singleBroadcastRecord.getJSONObject("reminderDetails");

        return reminderObject.getString("reminderTime");
    }

    public String getDate(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        JSONObject reminderObject = singleBroadcastRecord.getJSONObject("reminderDetails");

        return reminderObject.getString("reminderDate");
    }

    public String getdays(int position) throws JSONException {
        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        JSONObject reminderObject = singleBroadcastRecord.getJSONObject("reminderDetails");

        JSONArray days_Json_arr = reminderObject.getJSONArray("reminderDays");

        String days = null;

        for (int i = 0; i < days_Json_arr.length(); i++) {
            //System.out.println(position+" "+"ITERATION :"+i+" "+days_Json_arr.get(i));

            if (i == 0) {
                days = days_Json_arr.getString(i);
                //System.out.println("IF: "+days);
            } else {
                //days.concat(", "+days_Json_arr.getString(i));
                days = days + ", " + days_Json_arr.getString(i);
                //System.out.println("ELSE: "+days);
            }
        }

        if (days == null) {
            days = "No reminder set";
        }

        return days;
    }

    public static String getId(int position) throws JSONException {

        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getString("id");
    }

    public boolean isAutoBackupRequired(int position) throws JSONException {

        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getBoolean("isAutoBackupRequired");
    }

    public boolean isBackupUpToDate(int position) throws JSONException {

        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getBoolean("isBackupUpToDate");
    }

    public int getDriveFolderID(int position) throws JSONException {

        JSONArray broadcasts = JSON_Obj.getJSONArray("broadcasts");
        JSONObject singleBroadcastRecord = broadcasts.getJSONObject(position);

        return singleBroadcastRecord.getInt("driveFolderID");
    }

    public String getMonthName(int monthIndex) {
        return new DateFormatSymbols().getMonths()[monthIndex].toString();
    }

    private void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }


}
