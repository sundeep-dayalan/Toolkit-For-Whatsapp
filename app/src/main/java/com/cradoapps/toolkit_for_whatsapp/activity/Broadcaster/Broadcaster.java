package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.WorkManager;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.chivorn.smartmaterialspinner.SmartMaterialSpinner;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Listeners.OnSwipeTouchListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.ActivityTransitionStyle;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.BrowserHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.DoubleClickPreventer;
import com.cradoapps.toolkit_for_whatsapp.Widgets.Instructor_Floating_Service;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.dpro.widgets.OnWeekdaysChangeListener;
import com.dpro.widgets.WeekdaysPicker;
import com.cradoapps.whatsapp_toolkit.R;
import com.wang.avi.AVLoadingIndicatorView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jahirfiquitiva.libs.fabsmenu.FABsMenu;

import static android.view.View.VISIBLE;

public class Broadcaster extends AppCompatActivity implements TimePickerDialog.OnTimeSetListener {


    RecyclerView recyclerView;
    RecyclerViewAdapter mAdapter;
    ArrayList<String> stringArrayList = new ArrayList<>();
    RelativeLayout rootLayout;
    Typeface customFont_B, customFont_L, customFont_M, gothic, customFont_EXO;
    TextView header_text, once_repeat_TV;
    FABsMenu fabs_menu;
    //TitleFAB FAB_messagebroadcast,FAB_statusbroadcast;
    //new

    WeekdaysPicker weekdays;
    CardView date_card, time_card;
    TextView day, month, year_TV, time, time_desc, details_head, notification_head, note_for_notification_service, Backup_head;
    EditText broadcaster_desc_ET, broadcaster_name_ET;
    CheckBox show_reminder_checkBox, autoBackupCheckBox;
    RelativeLayout once_repeat_RL, autostart_RL;
    LinearLayout time_date_LL;
    TextView save_broadcaster, cancel_broadcaster;
    RelativeLayout createNew_Broadcaster_SV;
    //FABsMenuLayout FAB_BTN;
    public static RelativeLayout broadcaster_Listview;

    String DATA_Name;
    String DATA_New_Category;
    String DATA_Category;
    String DATA_reminderMode = "Once";
    boolean DATA_remindMe = false;
    String DATA_Time;
    String DATA_Date;
    ArrayList<String> DATA_Days = new ArrayList<>();
    boolean DATA_isAutoBackupRequired = false;
    boolean DATA_isStatusBroadcaster = false;
    String DATA_WorkManagerID;
    boolean isUpdatingForm = false;

    boolean isNewCategory = false;

    JSONObject wholeBroadcasterDetailsJsonObject;
    public static JSONObject copyof_wholeBroadcasterDetailsJsonObject;
    JSONObject searchObject;

    public static TextView add_broadcaster_head, noteForAddBroadcaster_STATUS, status_thumb, add_broadcaster_thumb;
    public static RelativeLayout addBroadcaster_Layout;

    SmartMaterialSpinner category_Dropdown;
    ArrayList<String> categories_list = new ArrayList<>();

    String selectedItemID;
    EditText search_category_ET;
    TextView category_icon_search;

    public static boolean isSearching = false;
    public String searchText;
    SmartMaterialSpinner searchCategory_Dropdown;
    public static TextView no_broadcast_found_info;

    ArrayList<String> All_category_list = new ArrayList<>();
    boolean isCategorySearch = false;

    RelativeLayout categorySearch_Info, searchLayout;
    TextView categorySearch_Info_TV;
    TextView autoStart_Head, autoStart_desc, allowAutostart_Btn_TV, general_note_for_notification_service;

    TextView addBroadcaster;

    AVLoadingIndicatorView avi;

    int currentHours_Time_12hrs, currentMinutes_Time, currentHours_Time_24hrs;
    String currentPM_AM_Time, currentDate;


    String SelectedTime_TimePicker = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcaster);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        try {
            initViews();

            FetchFromJSON fetchFromJSON = new FetchFromJSON();
            fetchFromJSON.execute();


            enableSwipeToDeleteAndUndo();

            swipeDownListener();

            //adding textmessage logo used for broadcaster   g

            LogoCreatorForTextMessageTmp logoCreatorForTextMessageTmp = new LogoCreatorForTextMessageTmp();
            logoCreatorForTextMessageTmp.execute();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }


    }//oncreate******************************************************************


    private void initViews() {


        try {
            avi = findViewById(R.id.avi);
            avi.show();

            category_Dropdown = findViewById(R.id.category_Dropdown);
            category_Dropdown.setTypeface(customFont_M);
            category_Dropdown.setSearchTypeFace(customFont_M);

            searchCategory_Dropdown = findViewById(R.id.searchCategory_Dropdown);
            searchCategory_Dropdown.setTypeface(customFont_M);
            searchCategory_Dropdown.setSearchTypeFace(customFont_M);

            //category_Dropdown.setTypeface(customFont_M);


            //setting default values
            DATA_Days.clear();
            DATA_Days.add("Sun");
            DATA_Days.add("Mon");
            DATA_Days.add("Tue");
            DATA_Days.add("Wed");
            DATA_Days.add("Thu");
            DATA_Days.add("Fri");
            DATA_Days.add("Sat");


            //category_Dropdown.setItems(DATA_Days);


            customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
            customFont_L = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
            customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
            customFont_EXO = Typeface.createFromAsset(getAssets(), "fonts/Exo2-Medium.ttf");
            gothic = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
            once_repeat_TV = findViewById(R.id.once_repeat_TV);
            once_repeat_TV.setTypeface(customFont_M);
            date_card = findViewById(R.id.date_card);
            time_card = findViewById(R.id.time_card);
            day = findViewById(R.id.day);
            month = findViewById(R.id.month);
            time = findViewById(R.id.time);
            time_desc = findViewById(R.id.time_desc);
            day.setTypeface(gothic);
            time.setTypeface(gothic);
            month.setTypeface(customFont_L);
            year_TV = findViewById(R.id.year);
            year_TV.setTypeface(customFont_L);
            time_desc.setTypeface(customFont_L);
            details_head = findViewById(R.id.details_head);
            details_head.setTypeface(customFont_B);
            notification_head = findViewById(R.id.notification_head);
            notification_head.setTypeface(customFont_B);
            broadcaster_desc_ET = findViewById(R.id.broadcaster_desc_ET);
            broadcaster_name_ET = findViewById(R.id.broadcaster_name_ET);
            note_for_notification_service = findViewById(R.id.note_for_notification_service);
            note_for_notification_service.setTypeface(customFont_M);
            Backup_head = findViewById(R.id.Backup_head);
            Backup_head.setTypeface(customFont_B);
            show_reminder_checkBox = findViewById(R.id.show_reminder_checkBox);
            save_broadcaster = findViewById(R.id.save_broadcaster);
            save_broadcaster.setTypeface(customFont_M);
            cancel_broadcaster = findViewById(R.id.cancel_broadcaster);
            cancel_broadcaster.setTypeface(customFont_M);
            autoBackupCheckBox = findViewById(R.id.autoBackupCheckBox);

            show_reminder_checkBox_listener();
            autoBackupCheckBox_Listener();

            once_repeat_RL = findViewById(R.id.once_repeat_RL);
            time_date_LL = findViewById(R.id.time_date_LL);
            autostart_RL = findViewById(R.id.autostart_RL);
            createNew_Broadcaster_SV = findViewById(R.id.createNew_Broadcaster_SV);
            //FAB_BTN=findViewById(R.id.FAB_BTN);
            broadcaster_Listview = findViewById(R.id.broadcaster_Listview);


            setTimeDate();


            header_text = findViewById(R.id.header_text);
            header_text.setTypeface(gothic);
            fabs_menu = findViewById(R.id.fabs_menu);
            //FAB_messagebroadcast=findViewById(R.id.FAB_messagebroadcast);
            //FAB_statusbroadcast=findViewById(R.id.FAB_statusbroadcast);
            addBroadcaster = findViewById(R.id.addBroadcaster);
            //fabListener();
            weekdays = findViewById(R.id.weekdays);
            weekdaysListener();
            ArrayList<Integer> days_arr = new ArrayList<>();

            days_arr.add(2);
            days_arr.add(3);
            days_arr.add(4);
            days_arr.add(5);
            days_arr.add(6);
//
            weekdays.setSelectedDays(days_arr);

            recyclerView = findViewById(R.id.recyclerView);
            rootLayout = findViewById(R.id.rootLayout);

            add_broadcaster_head = findViewById(R.id.add_broadcaster_head);
            add_broadcaster_head.setTypeface(customFont_L);
            noteForAddBroadcaster_STATUS = findViewById(R.id.noteForAddBroadcaster_STATUS);
            noteForAddBroadcaster_STATUS.setTypeface(customFont_M);
            status_thumb = findViewById(R.id.status_thumb);
            add_broadcaster_thumb = findViewById(R.id.add_broadcaster_thumb);

            addBroadcaster_Layout = findViewById(R.id.addBroadcaster_Layout);


            category_Dropdown_listener();
            search_category_Dropdown_listener();
            searchCategory_Dropdown.setItem(categories_list);

            search_category_ET = findViewById(R.id.search_category_ET);
            search_category_ET.setTypeface(customFont_M);

            search_category_ET_Listener();

            category_icon_search = findViewById(R.id.category_icon_search);

            category_icon_search_listener();

            no_broadcast_found_info = findViewById(R.id.no_broadcast_found_info);
            no_broadcast_found_info.setTypeface(customFont_M);

            categorySearch_Info = findViewById(R.id.categorySearch_Info);
            categorySearch_Info_TV = findViewById(R.id.categorySearch_Info_TV);
            categorySearch_Info_TV.setTypeface(customFont_M);

            searchLayout = findViewById(R.id.searchLayout);

            autoStart_Head = findViewById(R.id.autoStart_Head);
            autoStart_Head.setTypeface(customFont_B);
            autoStart_desc = findViewById(R.id.autoStart_desc);
            autoStart_desc.setTypeface(customFont_B);
            allowAutostart_Btn_TV = findViewById(R.id.allowAutostart_Btn_TV);
            allowAutostart_Btn_TV.setTypeface(customFont_B);

            general_note_for_notification_service = findViewById(R.id.general_note_for_notification_service);
        } catch (Exception e) {
            System.out.println("Initializing_views_failed");
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }

    }//initViews*************************************************************************************************

    public void openBroadcasterSettings(View view) {

        DoubleClickPreventer.preventTwoClick(view);
//        view.setEnabled(false);
//        view.setClickable(false);

        try {
            Intent in = new Intent(this, BroadcasterSettings.class);
            startActivity(in);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }

    }

    public void openTimePicker(View view) {
        try {
            Calendar mCalendar = Calendar.getInstance();

            int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
            int minute = mCalendar.get(Calendar.MINUTE);

//        if(currentPM_AM_Time.equalsIgnoreCase("PM")){
//            hour= currentHours_Time_12hrs +12;
//        }else{
//            hour= currentHours_Time_12hrs;
//        }
//
//        minute=currentMinutes_Time;

            System.out.println("hour: " + hour);
            System.out.println("currentHours_Time_24hrs: " + currentHours_Time_24hrs);

            new TimePickerDialog(Broadcaster.this, this, currentHours_Time_12hrs,
                    currentMinutes_Time, false).show();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }


    }

    @Override
    public void onTimeSet(TimePicker timePicker, int hourOfDay, int minute) {

        try {
            Calendar mCalendar = Calendar.getInstance();
            mCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            mCalendar.set(Calendar.MINUTE, minute);


            SimpleDateFormat mFormat = new SimpleDateFormat("hh:mm:aa", Locale.getDefault());

            //Toast.makeText(getApplicationContext(),""+mFormat.format(mCalendar.getTime()),Toast.LENGTH_LONG).show();

            SimpleDateFormat mFormat_AM_PM = new SimpleDateFormat("aa", Locale.getDefault());
            SimpleDateFormat mFormat_hour_minutes = new SimpleDateFormat("hh:mm", Locale.getDefault());
            SimpleDateFormat mFormat_hour_minutes_24hrs = new SimpleDateFormat("HH:mm", Locale.getDefault());
            SimpleDateFormat mFormat_hour_24hrs = new SimpleDateFormat("HH", Locale.getDefault());
            SimpleDateFormat mFormat_hour_12hrs = new SimpleDateFormat("hh", Locale.getDefault());
            SimpleDateFormat mFormat_minutes = new SimpleDateFormat("mm", Locale.getDefault());

            currentHours_Time_24hrs = Integer.parseInt(mFormat_hour_24hrs.format(mCalendar.getTime()));
            currentHours_Time_12hrs = Integer.parseInt(mFormat_hour_12hrs.format(mCalendar.getTime()));
            currentMinutes_Time = Integer.parseInt(mFormat_minutes.format(mCalendar.getTime()));

            String AM_PM = mFormat_AM_PM.format(mCalendar.getTime());
            String hour_minutes = mFormat_hour_minutes.format(mCalendar.getTime());

            time.setText(hour_minutes);
            time_desc.setText(AM_PM);
            SelectedTime_TimePicker = mFormat_hour_minutes_24hrs.format(mCalendar.getTime());
            DATA_Time = mFormat.format(mCalendar.getTime()).toString();
        } catch (NumberFormatException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            e.printStackTrace();
        }

    }

    public void openBroadcasterInfo(View view) {
        try {
            new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_YOUTUBE_VIDEO_BROADCASTER);
        } catch (Exception exception) {
            CrashReport.convertAndWriteExceptionToCrashReport(exception,this);
            exception.printStackTrace();
        }
    }


    private class FetchFromJSON extends AsyncTask<String, String, Long> {

        @Override
        protected Long doInBackground(String... paths) {

            try {
                if (!Broadcaster_JSON.getJsonFile_Availability()) {
                    Broadcaster_JSON.createJsonFile();
                }

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("Error creating/checking JSON File");
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            RemoveDeletedFileObjects removeDeletedFileObjects = new RemoveDeletedFileObjects();
            removeDeletedFileObjects.execute();


        }
    }

    private class RemoveDeletedFileObjects extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {


            try {
                if (Broadcaster_JSON.getJsonFile_Availability()) {
                    Broadcaster_JSON.removeDeletedLocalFiles();
                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("Error removeDeletedLocalFiles");
            }


            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            GetCategoryData getCategoryData = new GetCategoryData();
            getCategoryData.execute();

            GetBroadcasterDataData getBroadcasterDataData = new GetBroadcasterDataData();
            getBroadcasterDataData.execute();


        }
    }

    private class GetCategoryData extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {

            All_category_list.clear();

            try {
                All_category_list.addAll(Broadcaster_JSON.getCategories());

                runOnUiThread(new Runnable() {
                    public void run() {
                        searchCategory_Dropdown.setItem(All_category_list);
                    }
                });

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("Error geting Categories");
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }

    private class GetBroadcasterDataData extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {


            try {
                if (Broadcaster_JSON.getJsonFile_Availability()) {
                    try {
                        wholeBroadcasterDetailsJsonObject = Broadcaster_JSON.getBroadcastDetailsAsJsonObject();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("Error geting Broadcaster DAta");
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {
                avi.hide();
                populateRecyclerView();
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                System.out.println("Error populating details\n");
                e.printStackTrace();
            }

        }
    }

    private class LogoCreatorForTextMessageTmp extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {

            File file = new File(Constants.BROADCASTER_MESSAGE_ICON_FILE_PATH);

            File dir = new File(Constants.BROADCASTER_DATABASE_JSON_FILE_LOCATION);

            if (!file.exists()) {
                Bitmap bm = BitmapFactory.decodeResource(getApplicationContext().getResources(), R.drawable.message_icon);
                saveBitmapToFile(dir, Constants.BROADCASTER_TEMP_MESSAGE_ICON_FILENAME, bm, Bitmap.CompressFormat.PNG, 100);
            }

            return null;

        }

    }


    private void category_icon_search_listener() {
        category_icon_search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (isSearching) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(getApplicationContext().INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(search_category_ET.getWindowToken(), 0);
                    search_category_ET.clearFocus();
                    search_category_ET.setText("");
                    searchText = "";
                    try {

                        populateRecyclerView();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                } else {
                    Toast.makeText(getApplicationContext(), "Search Category", Toast.LENGTH_SHORT).show();

                    searchCategory_Dropdown.setItem(All_category_list);
                    searchCategory_Dropdown.setVisibility(VISIBLE);
                }
            }
        });

    }

    private void search_category_ET_Listener() {
        search_category_ET.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {

                if (hasFocus) {
                    //Toast.makeText(getApplicationContext(), "Got the focus", Toast.LENGTH_SHORT).show();
                    category_icon_search.setBackgroundResource(R.drawable.close_search_semidark);
                    searchCategory_Dropdown.setVisibility(View.GONE);
                    isSearching = true;

                } else {
                    //Toast.makeText(getApplicationContext(), "Lost the focus", Toast.LENGTH_SHORT).show();
                    category_icon_search.setBackgroundResource(R.drawable.category_tag_icon_search);
                    searchCategory_Dropdown.setVisibility(VISIBLE);
                    isSearching = false;
                }

            }
        });

        search_category_ET.addTextChangedListener(new TextWatcher() {

            public void afterTextChanged(Editable s) {
            }

            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            public void onTextChanged(CharSequence typedText, int start,
                                      int before, int count) {
                System.out.println(typedText + " - " + count);
                searchText = String.valueOf(typedText);


                try {
                    filterBroadcasts(searchText);
                    populateRecyclerView();
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

            }
        });


    }


    private void category_Dropdown_listener() {

        category_Dropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {

                if (position == 0) {
                    broadcaster_desc_ET.setVisibility(VISIBLE);
                    isNewCategory = true;
                    //Toast.makeText(getApplicationContext(),"NEW",Toast.LENGTH_SHORT).show();

                    System.out.println("Getting focus to ET");

                    try {
                        broadcaster_desc_ET.requestFocus();
                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.showSoftInput(broadcaster_desc_ET, InputMethodManager.SHOW_IMPLICIT);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                } else {
                    broadcaster_desc_ET.setVisibility(View.GONE);
                    DATA_Category = categories_list.get(position);
                    isNewCategory = false;
                    //Toast.makeText(getApplicationContext(),"OLD: "+DATA_Category,Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void search_category_Dropdown_listener() {

//        searchCategory_Dropdown.setOnSpinnerEventListener(new SmartMaterialSpinner.OnSpinnerEventListener() {
//            @Override
//            public void onSpinnerOpened(SmartMaterialSpinner spinner) {
//                Toast.makeText(getApplicationContext(),"Opened",Toast.LENGTH_SHORT).show();
//
//
//            }
//
//            @Override
//            public void onSpinnerClosed(SmartMaterialSpinner spinner) {
//                Toast.makeText(getApplicationContext(),"Closed",Toast.LENGTH_SHORT).show();
//            }
//        });
        searchCategory_Dropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
//
//                Toast.makeText(getApplicationContext(),"Search enabled for "+All_category_list.get(position),0).show();
//
//

                isCategorySearch = true;
                try {
                    System.out.println("Searching for " + All_category_list.get(position));
                    filterCategory(All_category_list.get(position));
                    populateRecyclerView();
                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

                categorySearch_Info.setVisibility(VISIBLE);
                categorySearch_Info_TV.setText("Showing results for " + All_category_list.get(position));

                searchLayout.setVisibility(View.GONE);


            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                isCategorySearch = false;
                categorySearch_Info.setVisibility(View.GONE);
                searchLayout.setVisibility(VISIBLE);
            }
        });
    }

    public void closeCategoryFilter(View view) {
        categorySearch_Info.setVisibility(View.GONE);
        searchLayout.setVisibility(VISIBLE);

        try {
            wholeBroadcasterDetailsJsonObject = Broadcaster_JSON.getBroadcastDetailsAsJsonObject();
            mAdapter = new RecyclerViewAdapter(wholeBroadcasterDetailsJsonObject);
            recyclerView.setAdapter(mAdapter);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
    }

    private void autoBackupCheckBox_Listener() {
        autoBackupCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isAutoBackupRequired) {

                if (isAutoBackupRequired) {
                    DATA_isAutoBackupRequired = true;
                } else {
                    DATA_isAutoBackupRequired = false;
                }
            }
        });
    }

    private void show_reminder_checkBox_listener() {
        show_reminder_checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean enabled) {

                if (enabled) {
                    DATA_remindMe = true;
                    once_repeat_RL.setVisibility(VISIBLE);
                    time_date_LL.setVisibility(VISIBLE);
                    //weekdays.setVisibility(View.VISIBLE);
                    note_for_notification_service.setVisibility(VISIBLE);

                    if (isBlacklistedManufactures()) {
                        autostart_RL.setVisibility(VISIBLE);
                    } else {
                        general_note_for_notification_service.setVisibility(VISIBLE);
                    }

                } else {
                    DATA_remindMe = false;
                    once_repeat_RL.setVisibility(View.GONE);
                    time_date_LL.setVisibility(View.GONE);
                    weekdays.setVisibility(View.GONE);
                    note_for_notification_service.setVisibility(View.GONE);

                    if (isBlacklistedManufactures()) {
                        autostart_RL.setVisibility(View.GONE);
                    } else {
                        general_note_for_notification_service.setVisibility(View.GONE);
                    }
                }
            }
        });
    }

    private void setTimeDate() {


        try {
            DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd hh:mm:ss aa");
            Calendar cal = Calendar.getInstance();
            System.out.println(dateFormat.format(new Date()));

            String arr[] = dateFormat.format(cal.getTime()).toString().split(" ");
            String date_arr[] = arr[0].split("/");
            day.setText(date_arr[2]);
            month.setText(getMonthName(Integer.parseInt(date_arr[1]) - 1));
            year_TV.setText(date_arr[0]);

            String time_arr[] = arr[1].split(":");
            time.setText(time_arr[0] + ":" + time_arr[1]);

            time_desc.setText(arr[2]);

            if (time_arr[0].charAt(0) == '0') {
                time_arr[0] = time_arr[0].substring(1);
            }

            System.out.println("Today Date: " + date_arr[2]);
            System.out.println("month: " + date_arr[1]);
            System.out.println("year: " + date_arr[0]);
            System.out.println("Time: " + time_arr[0] + ":" + time_arr[1]);
            System.out.println("time_desc: " + arr[2]);

            currentHours_Time_12hrs = Integer.parseInt(time_arr[0]);
            currentMinutes_Time = Integer.parseInt(time_arr[1]);
            currentPM_AM_Time = arr[2];
            currentDate = date_arr[2] + "-" + date_arr[1] + "-" + date_arr[0];

            DATA_Time = time_arr[0] + ":" + time_arr[1] + ":" + arr[2];
            DATA_Date = date_arr[2] + "-" + date_arr[1] + "-" + date_arr[0];

            DateFormat date_24hrs_Format = new SimpleDateFormat("HH");
            Calendar cal2 = Calendar.getInstance();
            currentHours_Time_12hrs = Integer.parseInt(date_24hrs_Format.format(cal2.getTime()));

            System.out.println("currentHours_Time_12hrs: " + currentHours_Time_12hrs);

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        //DB Save format
     /*   Time: 6:03:PM
        Date: 08-08-2020
        I/System.out: Days: [Mon, Tue, Wed, Thu, Fri]*/

 /*       I/System.out: 2020/08/08 06:40:13 PM
        I/System.out: Today Date: 08
        month: 08
        year: 2020
        I/System.out: Time:  6:40
        time_desc: PM*/


    }

    public String getMonthName(int monthIndex) {
        return new DateFormatSymbols().getMonths()[monthIndex].toString();
    }

    private void weekdaysListener() {

        // System.out: [1, 2, 3, 4, 5, 6, 7]  Sunday-Saturday

//        List<Integer> days = Arrays.asList(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY, Calendar.SUNDAY);
//
//        weekdays.setSelectedDays(days);
        weekdays.setOnWeekdaysChangeListener(new OnWeekdaysChangeListener() {
            @Override
            public void onChange(View view, int clickedDayOfWeek, List<Integer> selectedDays) {

                DATA_Days.clear();
                for (int i = 0; i < selectedDays.size(); i++) {
                    if (selectedDays.get(i) == 1) {
                        DATA_Days.add("Sun");
                    } else if (selectedDays.get(i) == 2) {
                        DATA_Days.add("Mon");

                    } else if (selectedDays.get(i) == 3) {
                        DATA_Days.add("Tue");

                    } else if (selectedDays.get(i) == 4) {
                        DATA_Days.add("Wed");

                    } else if (selectedDays.get(i) == 5) {
                        DATA_Days.add("Thu");

                    } else if (selectedDays.get(i) == 6) {
                        DATA_Days.add("Fri");

                    } else if (selectedDays.get(i) == 7) {
                        DATA_Days.add("Sat");
                    }
                }
                System.out.println("ORG: " + selectedDays);
                System.out.println("CON: " + DATA_Days);
            }
        });

    }

//    private void fabListener() {
//        FAB_statusbroadcast.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//               // Toast.makeText(getApplicationContext(),"Status Broadcast",Toast.LENGTH_LONG).show();
//
//
//                fabs_menu.collapse();
//
//                broadcaster_Listview.setVisibility(View.GONE);
//
//                createNew_Broadcaster_SV.setVisibility(VISIBLE);
//                TranslateAnimation anim2 = new TranslateAnimation(0, 0, 900, 0);
//                anim2.setDuration(200);
//                createNew_Broadcaster_SV.setAnimation(anim2);
//
//                FAB_BTN.setVisibility(View.GONE);
//
//                if(isUpdatingForm)
//                {
//                    save_broadcaster.setText("Update");
//                }
//                else {
//                    save_broadcaster.setText("Save");
//                }
//
//
//                DATA_isStatusBroadcaster=true;
//
//                addBroadcaster_Layout.setVisibility(View.GONE);
//
//                initialise_Form_Layout();
//
//                no_broadcast_found_info.setVisibility(View.GONE);
//
//
//            }
//        });
//
//        FAB_messagebroadcast.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Toast.makeText(getApplicationContext(),"Message Broadcast",Toast.LENGTH_LONG).show();
//
//                DATA_isStatusBroadcaster=false;
//            }
//        });
//    }


    public void addNewBroadcaster(View view) {

        //fabs_menu.collapse();

        save_broadcaster.setClickable(true);
        save_broadcaster.setEnabled(true);
        //save_broadcaster.setVisibility(VISIBLE);


        broadcaster_Listview.setVisibility(View.GONE);

        createNew_Broadcaster_SV.setVisibility(VISIBLE);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 900, 0);
        anim2.setDuration(200);
        createNew_Broadcaster_SV.setAnimation(anim2);

        //FAB_BTN.setVisibility(View.GONE);

        addBroadcaster.setVisibility(View.GONE);

        if (isUpdatingForm) {
            save_broadcaster.setText("Update");
        } else {
            save_broadcaster.setText("Save");
        }


        DATA_isStatusBroadcaster = true;

        addBroadcaster_Layout.setVisibility(View.GONE);

        initialise_Form_Layout();

        no_broadcast_found_info.setVisibility(View.GONE);
    }

    private void initialise_Form_Layout() {

        ArrayList<Integer> days_arr = new ArrayList<>();

        days_arr.add(2);
        days_arr.add(3);
        days_arr.add(4);
        days_arr.add(5);
        days_arr.add(6);

        once_repeat_TV.setText("Once");
        date_card.setVisibility(VISIBLE);
        time_card.setVisibility(VISIBLE);

        weekdays.setSelectedDays(days_arr);

        setTimeDate();
        broadcaster_name_ET.setText("");
        broadcaster_desc_ET.setText("");
        broadcaster_desc_ET.setVisibility(View.GONE);
        show_reminder_checkBox.setChecked(false);
        autoBackupCheckBox.setChecked(false);
        once_repeat_TV.setText("Once");

        //new
        //DATA_Time=null;
        //DATA_Date=null;
        //new

        DATA_Days.clear();
        DATA_Days.add("Mon");
        DATA_Days.add("Tue");
        DATA_Days.add("Wed");
        DATA_Days.add("Thu");
        DATA_Days.add("Fri");
        DATA_reminderMode = "Once";
        DATA_remindMe = false;
        DATA_isAutoBackupRequired = false;


        categories_list.clear();
        categories_list.add("Add New Category");


        try {
            categories_list.addAll(Broadcaster_JSON.getCategories());
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            System.out.println("Error geting Categories");
        }

        //categories_list.add("Others");

        category_Dropdown.setItem(categories_list);

//        ArrayAdapter<String> adapter =
//                new ArrayAdapter<String>(getApplicationContext(),  android.R.layout.simple_spinner_dropdown_item, categories_list);
//        adapter.setDropDownViewResource( android.R.layout.simple_spinner_dropdown_item);
//
//        category_Dropdown.setAdapter(adapter);

        isNewCategory = false;

    }

    private void populateRecyclerView() throws JSONException {


        if (isSearching == false && isCategorySearch == false) {
            try {
                wholeBroadcasterDetailsJsonObject = Broadcaster_JSON.getBroadcastDetailsAsJsonObject();
                System.out.println("GIVING ORIGINAL DATA " + isSearching + " " + isCategorySearch);
                mAdapter = new RecyclerViewAdapter(wholeBroadcasterDetailsJsonObject);
                //new code for items missing
                recyclerView.getRecycledViewPool().setMaxRecycledViews(0, 0);
                //new code for items missing
                recyclerView.setAdapter(mAdapter);
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        } else if (isCategorySearch) {
            System.out.println("GIVING FILTERED CATEGORY");
            try {
                mAdapter = new RecyclerViewAdapter(searchObject);
                //new code for items missing
                recyclerView.getRecycledViewPool().setMaxRecycledViews(0, 0);
                //new code for items missing
                recyclerView.setAdapter(mAdapter);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            isCategorySearch = false;
        } else if (isSearching) {
            System.out.println("GIVING FILTERED DATA");
            try {
                mAdapter = new RecyclerViewAdapter(searchObject);
                //new code for items missing
                recyclerView.getRecycledViewPool().setMaxRecycledViews(0, 0);
                //new code for items missing
                recyclerView.setAdapter(mAdapter);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }


    }

    private void enableSwipeToDeleteAndUndo() {
        SwipeToDelete swipeToDeleteCallback = new SwipeToDelete(this) {


            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int i) {

                //swipe left int i=4
                //swipe right int i=8

                System.out.println("INT: " + i);

                if (i == 4) {

                    AlertDialog.Builder builder = new AlertDialog.Builder(Broadcaster.this);

                    builder.setTitle("Delete Broadcaster");
                    builder.setMessage("All files in the broadcaster will be deleted and can't be reverted. Agree?");

                    builder.setPositiveButton("Agree and delete", new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface dialog, int which) {

                            dialog.dismiss();

                            final int position = viewHolder.getAdapterPosition();
                            //final String item = mAdapter.getData().get(position);

                            //new code for reminder
                            String reminderWorkId = Broadcaster_JSON.getCurrentRemainderWorkIdUsingPosition(position);
                            System.out.println("WorkId:" + reminderWorkId.equals("null"));

                            if (!(reminderWorkId.trim().equals("null"))) {
                                WorkManager workManager = WorkManager.getInstance(App.getAppContext());
                                workManager.cancelWorkById(UUID.fromString(reminderWorkId));
                            }
                            //new code for reminder

                            try {
                                mAdapter.removeItem(position);
                                mAdapter.notifyDataSetChanged();
                            } catch (JSONException e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                            }

                            try {
                                Broadcaster_JSON.deleteBroadcaster(position);
                            } catch (JSONException | IOException e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                            }

                            All_category_list.clear();

                            try {
                                All_category_list.addAll(Broadcaster_JSON.getCategories());
                                searchCategory_Dropdown.setItem(All_category_list);
                            } catch (Exception e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                                System.out.println("Error geting Categories");
                            }

                        }
                    });

                    builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            dialog.dismiss();
                            mAdapter.restoreItem();

                        }
                    });

                    AlertDialog alert = builder.create();
                    alert.setCancelable(false);
                    alert.show();


                } else if (i == 8) {


                    try {
                        //Toast.makeText(holder.itemView.getContext(),"-"+getId(holder.getAdapterPosition()),Toast.LENGTH_LONG).show();

                        save_broadcaster.setClickable(true);
                        save_broadcaster.setEnabled(true);
                        populateForm_andOpen(RecyclerViewAdapter.getId(viewHolder.getAdapterPosition()));
                        mAdapter.restoreItem();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                }


            }
        };

        ItemTouchHelper itemTouchhelper = new ItemTouchHelper(swipeToDeleteCallback);
        itemTouchhelper.attachToRecyclerView(recyclerView);
    }

    public void goBack(View view) {
        //super.onBackPressed();

        new ActivityTransitionStyle().animateAndMakeTransition(this, HomeActivity.class);
    }

    @Override
    public void onBackPressed() {
        new ActivityTransitionStyle().animateAndMakeTransition(this, HomeActivity.class);

    }

    public void openDatePicker(View view) {

        Calendar myCalendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {

                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {

                        monthOfYear++;

                        day.setText(String.valueOf(dayOfMonth));
                        String months[] = {"January", "February", "March", "April",
                                "May", "June", "July", "August", "September",
                                "October", "November", "December"};
                        month.setText(months[monthOfYear - 1]);
                        year_TV.setText(String.valueOf(year));


                        DATA_Date = dayOfMonth + "-" + monthOfYear + "-" + year;
                        Toast.makeText(getApplicationContext(), "" + DATA_Date, Toast.LENGTH_SHORT).show();

                    }
                }, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();


        //Toast.makeText(getApplicationContext(),""+selectedYear,Toast.LENGTH_SHORT).show();


    }

  /*  @Override
    public void onDateSet(DatePicker datePicker,int year,int month,int day) {
        Toast.makeText(getApplicationContext(),""+year,Toast.LENGTH_SHORT).show();
    }
*/

/*
    public void openTimePicker(View view) {

        TimeSheetPickerDialog dialog = new TimeSheetPickerDialog(Broadcaster.this);
        dialog.getView().setItemStyle(LinearTimePickerView.STYLE_CIRCLE);
        dialog.getView().setSelectionColor(Color.parseColor("#008EB5"));
        dialog.show();

        dialog.setListener(new PickerDialog.OnSelectedListener<LinearTimePickerView>() {
            @Override
            public void onSelect(PickerDialog<LinearTimePickerView> dialog, LinearTimePickerView view) {
                Toast.makeText(getApplicationContext(),view.getHourOfDay()+" : "+view.getMinute(),Toast.LENGTH_LONG).show();
                SelectedTime_TimePicker=view.getHourOfDay()+":"+view.getMinute();
                if(view.getHourOfDay()>12){

                    if(view.getMinute()<10)
                    {
                        time.setText(view.getHourOfDay()-12+":0"+view.getMinute());
                        DATA_Time=time.getText().toString();

                    }
                    else{
                        time.setText(view.getHourOfDay()-12+":"+view.getMinute());
                        DATA_Time=time.getText().toString();
                    }
                }
                else{

                    String time_str=view.getHourOfDay()+"";
                    String minute_str = view.getMinute()+"";

                    if(view.getHourOfDay()<10 && view.getHourOfDay()!=0)
                    {
                        time_str="0"+view.getHourOfDay();
                    }

                    if(view.getMinute()<10)
                    {
                        minute_str="0"+view.getMinute();
                    }

                    if(view.getHourOfDay()==0)
                    {
                        time.setText("12:"+minute_str);
                        DATA_Time=time.getText().toString();
                    }
                    else{
//                        if(view.getMinute()<10)
//                        {
//                            time.setText(view.getHourOfDay()+":0"+view.getMinute());
//                            DATA_Time=time.getText().toString();
//                        }
//                        else{
//                            time.setText(view.getHourOfDay()+":"+view.getMinute());
//                            DATA_Time=time.getText().toString();
//                        }

                        time.setText(time_str+":"+minute_str);
                        DATA_Time=time.getText().toString();

                    }

                }

                if(view.getHourOfDay()>12){
                    time_desc.setText("PM");
                    DATA_Time=DATA_Time.concat(":PM");
                }
                else{
                    time_desc.setText("AM");
                    DATA_Time=DATA_Time.concat(":AM");
                }
            }

            @Override
            public void onCancel(PickerDialog<LinearTimePickerView> dialog) {

            }
        });
    }
*/

    public void Once_OR_Repeat(View view) {

        final String[] Options = {"Once", "Repeat"};
        AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    DATA_reminderMode = "Once";
                    once_repeat_TV.setText("Once");
                    date_card.setVisibility(VISIBLE);
                    weekdays.setVisibility(View.GONE);


                } else if (which == 1) {

                    DATA_reminderMode = "Repeat";
                    once_repeat_TV.setText("Repeat");
                    date_card.setVisibility(View.GONE);
                    weekdays.setVisibility(VISIBLE);

                }
            }
        });

        window.show();
    }

    public void clearFocusEditText(View view1) {

        closeKeyboard();

    }

    public void saveBroadcaster(View view) {


        ClickEffectBouncer.animate(getApplicationContext(),save_broadcaster);
        //save_broadcaster.setVisibility(View.GONE);

        try {
            //Toast.makeText(getApplicationContext(),"save",Toast.LENGTH_SHORT).show();
            closeKeyboard();
            System.out.println("DATA_remindMe: " + DATA_remindMe);

            boolean isValid = true;

            DATA_Name = broadcaster_name_ET.getText().toString().trim();
            DATA_New_Category = broadcaster_desc_ET.getText().toString().trim().toUpperCase();


            if (DATA_Name.trim().length() == 0) {
                isValid = false;
                Toast.makeText(getApplicationContext(), "Enter broadcast name", Toast.LENGTH_SHORT).show();
            } else if (isNewCategory) {
                if (DATA_New_Category.trim().length() == 0) {
                    Toast.makeText(getApplicationContext(), "Enter new category", Toast.LENGTH_SHORT).show();
                    isValid = false;
                }
            } else if (!isNewCategory) {
                if (DATA_Category == null || DATA_Category.equals("") || DATA_Category.equals("null")) {
                    Toast.makeText(getApplicationContext(), "Select Category", Toast.LENGTH_SHORT).show();
                    isValid = false;
                }
            }

            if (DATA_remindMe) {
                System.out.println("Step1");

                //new condition

                if (DATA_reminderMode.trim().equals("Once")) {
                    System.out.println("Step11");
                    if (DATA_Time == null || DATA_Time.equals("") || DATA_Time.equals("null")) {
                        if (DATA_Date == null || DATA_Date.equals("") || DATA_Date.equals("null")) {
                            isValid = false;
                            Toast.makeText(getApplicationContext(), "Provide either Date or Time details", Toast.LENGTH_SHORT).show();
                        }
                    }


                } else {
                    System.out.println("Step12");
                    if (DATA_Time == null || DATA_Time.equals("") || DATA_Time.equals("null")) {

                        if (DATA_Days.size() == 0) {
                            isValid = false;
                            Toast.makeText(getApplicationContext(), "Provide either Date or Time", Toast.LENGTH_SHORT).show();
                        }

                    }
                }


                //validate past time  - new
                if (DATA_reminderMode.trim().equals("Once")) {

                    System.out.println("Past time validation");


                    try {

                        DateFormat df1 = new SimpleDateFormat("dd-MM-yyyy");
                        Date todayDate = df1.parse(currentDate);

                        DateFormat df2 = new SimpleDateFormat("dd-MM-yyyy");
                        Date selectedDate = df2.parse(DATA_Date);

                        if (todayDate.equals(selectedDate)) {
                           /*String time_arr[]=DATA_Time.split(":");
                           int selectedHours_Time=Integer.parseInt(time_arr[0]);
                           int selectedMinutes_Time=Integer.parseInt(time_arr[1]);
                           String selectedPM_AM_Time= time_arr[2];

                           System.out.println("selectedHours_Time: "+selectedHours_Time);
                           System.out.println("selectedMinutes_Time: "+selectedMinutes_Time);
                           System.out.println("selectedPM_AM_Time: "+selectedPM_AM_Time);

                           System.out.println("currentHours_Time: "+currentHours_Time);
                           System.out.println("currentMinutes_Time: "+currentMinutes_Time);
                           System.out.println("currentPM_AM_Time: "+currentPM_AM_Time);*/

                            System.out.println("Past time validation- Step0");


                          /* if(selectedHours_Time<=currentHours_Time || selectedMinutes_Time<=currentMinutes_Time){
                               System.out.println("Past time validation - Step1");
                               if(selectedPM_AM_Time.toLowerCase().trim().equals(currentPM_AM_Time.toLowerCase().trim())){
                                   System.out.println("Past time validation - Step2");
                                   isValid=false;
                                   Toast.makeText(getApplicationContext(),"Provide future time from now",Toast.LENGTH_SHORT).show();
                               }
                           }*/

                            Date date = new Date();
                            SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm");
                            dateFormat.format(date);
                            System.out.println("Right now time: " + dateFormat.format(date));
                            System.out.println("Spinner selected time: " + SelectedTime_TimePicker);

                            try {

                                if (!TextUtils.isEmpty(SelectedTime_TimePicker)) {

                                    System.out.println("Past time validation - Step1");

                                    if (dateFormat.parse(dateFormat.format(date)).after(dateFormat.parse(SelectedTime_TimePicker))) {
                                        System.out.println("Past time validation - Step2");
                                        Toast.makeText(getApplicationContext(), "Provide future time from now", Toast.LENGTH_SHORT).show();
                                        isValid = false;
                                    }

                                } else {
                                    System.out.println("Past time validation - Step3");

                                    Toast.makeText(getApplicationContext(), "Provide future time from now", Toast.LENGTH_SHORT).show();
                                    isValid = false;
                                }

                            } catch (ParseException e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                                isValid = false;
                            }
                        }
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                }

                //validate past time - new


                //validate past date  - new
                if (DATA_reminderMode.trim().equals("Once")) {

                    System.out.println("Past DATE validation");


                    try {
                        DateFormat df1 = new SimpleDateFormat("dd-MM-yyyy");
                        Date todayDate = df1.parse(currentDate);

                        DateFormat df2 = new SimpleDateFormat("dd-MM-yyyy");
                        Date selectedDate = df2.parse(DATA_Date);

                        if (selectedDate.before(todayDate)) {

                            System.out.println("Past DATE validation - Step1");

                            Toast.makeText(getApplicationContext(), "Provide present/future date from now", Toast.LENGTH_SHORT).show();
                            isValid = false;

                        }

                    } catch (ParseException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                }

                //validate past date - new


                //old condition

               /* if(DATA_reminderMode.trim().equals("Once"))
               {
                   System.out.println("Step11");
                   if(DATA_Time==null || DATA_Time.equals("") ||  DATA_Time.equals("null"))
                   {
                       isValid=false;
                       Toast.makeText(getApplicationContext(),"Please select reminder time",Toast.LENGTH_SHORT).show();
                   }
                   else if(DATA_Date ==null  || DATA_Date.equals("") ||  DATA_Date.equals("null"))
                   {
                       isValid=false;
                       Toast.makeText(getApplicationContext(),"Please select reminder date",Toast.LENGTH_SHORT).show();
                   }
               }
               else{
                   System.out.println("Step12");
                   if(DATA_Time==null  || DATA_Time.equals("") ||  DATA_Time.equals("null"))
                   {
                       isValid=false;
                       Toast.makeText(getApplicationContext(),"Please select reminder time",Toast.LENGTH_SHORT).show();
                   }
                   else if(DATA_Days.size()==0)
                   {
                       isValid=false;
                       Toast.makeText(getApplicationContext(),"Please select reminder days",Toast.LENGTH_SHORT).show();
                   }
               }
   */
            }

            if (isValid) {

                save_broadcaster.setEnabled(false);
                save_broadcaster.setClickable(false);


                System.out.println("Name: " + DATA_Name);
                System.out.println("New Catgpry: " + DATA_New_Category);
                System.out.println("reminderMode: " + DATA_reminderMode);
                System.out.println("Remind Me: " + DATA_remindMe);
                System.out.println("Time: " + DATA_Time);
                System.out.println("Date: " + DATA_Date);
                System.out.println("Days: " + DATA_Days);
                System.out.println("isAutoBackupRequired: " + DATA_isAutoBackupRequired);
                System.out.println("isStatusBroadcaster: " + DATA_isStatusBroadcaster);
                System.out.println("WorkManagerID: " + DATA_WorkManagerID);

                if (isUpdatingForm) {
                    System.out.println("***UPDATE FORM*****");
                }

                //            String name, String desc,boolean isStatusBroadcaster,
                //            String workManagerID, boolean remindMe,String reminderMode,
                //                String reminderTime, String reminderDate, ArrayList<String> reminderDays,            //parameters
                //            boolean isAutoBackupRequired

                try {

                    if (isUpdatingForm) {
                        if (Broadcaster_JSON.getJsonFile_Availability()) {
                            try {

                                if (isNewCategory) {
                                    Broadcaster_JSON.addCategories(DATA_New_Category);
                                }


                                String CategoryTemp;
                                if (isNewCategory) {
                                    CategoryTemp = DATA_New_Category.trim();
                                } else {
                                    CategoryTemp = DATA_Category.trim();
                                }

                                //new code for reminder
                                String reminderWorkId = Broadcaster_JSON.getCurrentRemainderWorkId(selectedItemID);
                                System.out.println("WorkId:" + reminderWorkId.equals("null"));
                                if (!(reminderWorkId.trim().equals("null"))) {
                                    WorkManager workManager = WorkManager.getInstance(App.getAppContext());
                                    workManager.cancelWorkById(UUID.fromString(reminderWorkId));
                                }
                                //new code for reminder

                                Broadcaster_JSON.updateBroadcastDetails(selectedItemID, DATA_Name,
                                        "", CategoryTemp, DATA_isStatusBroadcaster,
                                        DATA_remindMe, DATA_reminderMode,
                                        DATA_Time, DATA_Date, DATA_Days,
                                        DATA_isAutoBackupRequired);

                                //new code for reminder
                                if (DATA_remindMe) {
                                    System.out.println("Remind if");
                                    new Remainder(this, selectedItemID, DATA_Date, DATA_Time, DATA_reminderMode);
                                }
                                //new code for reminder

                                populateRecyclerView();
                                Toast.makeText(getApplicationContext(), "Update successful", Toast.LENGTH_SHORT).show();

                                TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
                                anim2.setDuration(300);
                                createNew_Broadcaster_SV.setAnimation(anim2);
                                createNew_Broadcaster_SV.setVisibility(View.GONE);

                            } catch (Exception e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                                Toast.makeText(getApplicationContext(), "Update unsuccessful!\nTry again", Toast.LENGTH_LONG).show();
                            }
                        }
                    } else {



                        if (Broadcaster_JSON.getJsonFile_Availability()) {
                            if (isNewCategory) {
                                Broadcaster_JSON.addCategories(DATA_New_Category);
                            }

                        }


                        if (Broadcaster_JSON.getJsonFile_Availability()) {
                            String CategoryTemp;
                            if (isNewCategory) {
                                CategoryTemp = DATA_New_Category.trim();
                            } else {
                                CategoryTemp = DATA_Category.trim();
                            }
                            String broadcastId = Broadcaster_JSON.addBroadcaster(
                                    DATA_Name,
                                    "",
                                    CategoryTemp,
                                    DATA_isStatusBroadcaster,
                                    DATA_WorkManagerID,
                                    DATA_remindMe,
                                    DATA_reminderMode,
                                    DATA_Time,
                                    DATA_Date,
                                    DATA_Days,
                                    DATA_isAutoBackupRequired
                            );

                            //new code for reminder
                            if (DATA_remindMe) {
                                System.out.println("Remind if");
                                new Remainder(this, broadcastId, DATA_Date, DATA_Time, DATA_reminderMode);
                            }
                            //new code for reminder

                            Toast.makeText(getApplicationContext(), "Broadcaster created successfully", Toast.LENGTH_SHORT).show();
                            //populateRecyclerView();
                            openCreatedBroadcaster(broadcastId);
                            isNewCategory = false;
                        } else {
                            Broadcaster_JSON.createJsonFile();

                            String CategoryTemp;
                            if (isNewCategory) {
                                CategoryTemp = DATA_New_Category;
                            } else {
                                CategoryTemp = DATA_Category;
                            }

                            String broadcastId = Broadcaster_JSON.addBroadcaster(DATA_Name,
                                    "",
                                    CategoryTemp,
                                    DATA_isStatusBroadcaster,
                                    DATA_WorkManagerID,
                                    DATA_remindMe,
                                    DATA_reminderMode,
                                    DATA_Time,
                                    DATA_Date,
                                    DATA_Days,
                                    DATA_isAutoBackupRequired);

                            //new code for reminder
                            if (DATA_remindMe) {
                                System.out.println("Remind if");
                                new Remainder(this, broadcastId, DATA_Date, DATA_Time, DATA_reminderMode);
                            }
                            //new code for reminder

                            Toast.makeText(getApplicationContext(), "Broadcaster created successfully", Toast.LENGTH_SHORT).show();
                            //populateRecyclerView();
                            openCreatedBroadcaster(broadcastId);
                            isNewCategory = false;
                        }
                    }

                    isUpdatingForm = false;

                    try {
                        All_category_list.clear();
                        All_category_list.addAll(Broadcaster_JSON.getCategories());
                        searchCategory_Dropdown.setItem(All_category_list);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                        System.out.println("Error geting Categories");
                    }

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    Toast.makeText(getApplicationContext(), "Something went wrong! Try again later", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                    isNewCategory = false;
                    isUpdatingForm = false;
                }



                //FAB_BTN.setVisibility(VISIBLE);

                addBroadcaster.setVisibility(VISIBLE);

                broadcaster_Listview.setVisibility(VISIBLE);

                closeKeyboard();


            }
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

    }

    private void openCreatedBroadcaster(String broadcasterId) {
        Intent intent = new Intent(getApplicationContext(), Broadcaster_ViewFiles.class);
        intent.putExtra("broadcaster_id", broadcasterId);
        startActivity(intent);
    }

    public void cancelBroadcaster(View view) {

        ClickEffectBouncer.animate(getApplicationContext(),view);

        int broadcasts_size = 0;

        try {
            broadcasts_size = wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts").length();

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        if (broadcasts_size == 0) {
            closeKeyboard();

            TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
            anim2.setDuration(300);
            createNew_Broadcaster_SV.setAnimation(anim2);

            createNew_Broadcaster_SV.setVisibility(View.GONE);
            //FAB_BTN.setVisibility(VISIBLE);

            addBroadcaster.setVisibility(VISIBLE);

            showAddBroadcasterInfo(true);

            isUpdatingForm = false;
        } else {
            closeKeyboard();

            TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
            anim2.setDuration(300);
            createNew_Broadcaster_SV.setAnimation(anim2);

            createNew_Broadcaster_SV.setVisibility(View.GONE);
            //FAB_BTN.setVisibility(VISIBLE);
            addBroadcaster.setVisibility(VISIBLE);

            if (RecyclerViewAdapter.dataPresent) {
                broadcaster_Listview.setVisibility(VISIBLE);
            } else {
                showAddBroadcasterInfo(true);
            }

            isUpdatingForm = false;
        }


    }

    public void closeKeyboard() {

        try {
            if (this.getCurrentFocus().getId() == broadcaster_name_ET.getId() || this.getCurrentFocus().getId() == broadcaster_desc_ET.getId()) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
                //imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);

                //new code
                imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
                //new code
            }
        } catch (Exception e) {
            //e.printStackTrace();
        }


        broadcaster_name_ET.clearFocus();
        broadcaster_desc_ET.clearFocus();
    }


    public static void showAddBroadcasterInfo(boolean show) {


        if (show) {
            try {
                System.out.println("Animating...");
                broadcaster_Listview.setVisibility(View.GONE);

                addBroadcaster_Layout.setVisibility(VISIBLE);

                TranslateAnimation add_broadcaster_thumb_anim = new TranslateAnimation(0, 0, 100, 0);
                add_broadcaster_thumb_anim.setDuration(300);
                add_broadcaster_thumb.setAnimation(add_broadcaster_thumb_anim);

                TranslateAnimation add_broadcaster_head_anim = new TranslateAnimation(0, 0, 150, 0);
                add_broadcaster_head_anim.setDuration(300);
                add_broadcaster_head.setAnimation(add_broadcaster_head_anim);

                no_broadcast_found_info.setVisibility(View.GONE);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }

//        TranslateAnimation status_thumb_anim = new TranslateAnimation(100, 0, 0, 0);
//        status_thumb_anim.setDuration(300);
//        status_thumb.setAnimation(status_thumb_anim);
//        TranslateAnimation noteForAddBroadcaster_STATUS_anim = new TranslateAnimation(100, 0, 0, 0);
//        noteForAddBroadcaster_STATUS_anim.setDuration(300);
//        noteForAddBroadcaster_STATUS.setAnimation(noteForAddBroadcaster_STATUS_anim);
        } else {
            broadcaster_Listview.setVisibility(View.VISIBLE);

            addBroadcaster_Layout.setVisibility(View.GONE);

        }


    }

    public void populateForm_andOpen(String ID) {

        //Toast.makeText(getApplicationContext(),""+ID,Toast.LENGTH_LONG).show();
        populateForm populateForm = new populateForm();
        populateForm.execute(ID);
        isUpdatingForm = true;

        selectedItemID = ID;


    }

    public void openAutostartHelperWebsite(View view) {

        String website = getResources().getString(getResources().getIdentifier("autoStartHelperWebsite", "string", getPackageName()));
        Intent intent = new Intent(Intent.ACTION_VIEW).setData(Uri.parse(website));
        startActivity(intent);

    }


    private class populateForm extends AsyncTask<String, String, JSONObject> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            runOnUiThread(new Runnable() {
                public void run() {
                    //fabs_menu.collapse();

                    broadcaster_Listview.setVisibility(View.GONE);

                    createNew_Broadcaster_SV.setVisibility(VISIBLE);
                    TranslateAnimation anim2 = new TranslateAnimation(0, 0, 900, 0);
                    anim2.setDuration(200);
                    createNew_Broadcaster_SV.setAnimation(anim2);

                    //FAB_BTN.setVisibility(View.GONE);
                    addBroadcaster.setVisibility(View.GONE);


                    DATA_isStatusBroadcaster = true;

                    addBroadcaster_Layout.setVisibility(View.GONE);

                    initialise_Form_Layout();
                }
            });

        }

        @Override
        protected JSONObject doInBackground(String... ID) {

            runOnUiThread(new Runnable() {
                public void run() {
                    if (isUpdatingForm) {
                        save_broadcaster.setText("Update");
                    } else {
                        save_broadcaster.setText("Save");
                    }
                }
            });

            JSONObject resultObject = null;

            try {
                resultObject = Broadcaster_JSON.getBroadcastDetailsObject(ID[0]);
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();

                runOnUiThread(new Runnable() {
                    public void run() {
                        Toast.makeText(getApplicationContext(), "Something went wrong!", Toast.LENGTH_SHORT).show();
                        closeForm();
                        System.out.println("Closing form3");

                    }
                });
            }

            return resultObject;

        }

        @Override
        protected void onPostExecute(JSONObject resultObject) {
            super.onPostExecute(resultObject);

            if (resultObject == null) {
                runOnUiThread(new Runnable() {
                    public void run() {
                        Toast.makeText(getApplicationContext(), "Something went wrong!", Toast.LENGTH_SHORT).show();
                        closeForm();
                        System.out.println("Closing form2");

                    }
                });
            } else {
                try {
                    DATA_isStatusBroadcaster = resultObject.getBoolean("isStatusBroadcaster");

                    broadcaster_name_ET.setText(resultObject.getString("name"));
                    //System.out.println("Category Search: "+resultObject.getString("category").trim());
                    // System.out.println("Category List: "+categories_list);
                    //System.out.println("Category Search Index: "+categories_list.indexOf(resultObject.getString("category").trim()));
//                    category_Dropdown.setSelection(categories_list.indexOf(resultObject.getString("category").trim()));

                    for (int i = 0; i < categories_list.size(); i++) {
                        if (categories_list.get(i).trim().contains(resultObject.getString("category").trim())) {
                            DATA_Category = resultObject.getString("category").trim();
                            category_Dropdown.setSelection(i);
                        }
                    }

                    if (resultObject.getBoolean("remindMe")) {
                        DATA_remindMe = true;
                        show_reminder_checkBox.setChecked(true);
                        JSONObject reminderObject = resultObject.getJSONObject("reminderDetails");
                        once_repeat_TV.setText(reminderObject.getString("reminderMode"));

                        if (reminderObject.getString("reminderMode").equals("Once")) {
                            DATA_reminderMode = "Once";
                            once_repeat_TV.setText("Once");
                            date_card.setVisibility(VISIBLE);
                            weekdays.setVisibility(View.GONE);


                        } else if (reminderObject.getString("reminderMode").equals("Repeat")) {

                            DATA_reminderMode = "Repeat";
                            once_repeat_TV.setText("Repeat");
                            date_card.setVisibility(View.GONE);
                            weekdays.setVisibility(VISIBLE);

                        }

                        //setting time
                        DATA_Time = reminderObject.getString("reminderTime");
                        String time_arr[] = reminderObject.getString("reminderTime").split(":");
                        time.setText(time_arr[0] + ":" + time_arr[1]);
                        time_desc.setText(time_arr[2]);
                        //setting time

                        //setting Date

                        if (reminderObject.getString("reminderMode").equals("Once")) {
                            DATA_Date = reminderObject.getString("reminderDate");
                            String[] date_arr = reminderObject.getString("reminderDate").split("-");
                            day.setText(date_arr[0]);
                            month.setText(getMonthName(Integer.parseInt(date_arr[1]) - 1));
                            year_TV.setText(date_arr[2]);
                        }

                        //setting Date

                        if (reminderObject.getString("reminderMode").equals("Repeat")) {
                            //setting weekdays
                            ArrayList<String> days = new ArrayList<>();
                            days.add("Sun");
                            days.add("Mon");
                            days.add("Tue");
                            days.add("Wed");
                            days.add("Thu");
                            days.add("Fri");
                            days.add("Sat");

                            ArrayList<Integer> values = new ArrayList<>();
                            DATA_Days.clear();

                            JSONArray days_arr_obg = reminderObject.getJSONArray("reminderDays");
                            for (int i = 0; i < days_arr_obg.length(); i++) {
                                values.add(days.indexOf(days_arr_obg.get(i)) + 1);
                                DATA_Days.add(days_arr_obg.get(i).toString());
                            }
                            weekdays.setSelectedDays(values);
                            //setting weekdays
                        }


                    } else {
                        DATA_remindMe = false;
                    }

                    if (resultObject.getBoolean("isAutoBackupRequired")) {
                        autoBackupCheckBox.setChecked(true);
                        DATA_isAutoBackupRequired = true;
                    } else {
                        DATA_isAutoBackupRequired = false;
                        autoBackupCheckBox.setChecked(false);
                    }

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                    System.out.println("Closing form1");
                    Toast.makeText(getApplicationContext(), "Something went wrong!", Toast.LENGTH_SHORT).show();
                    closeForm();
                }

            }


        }
    }


    public void closeForm() {

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
        anim2.setDuration(300);
        createNew_Broadcaster_SV.setAnimation(anim2);

        createNew_Broadcaster_SV.setVisibility(View.GONE);
        //FAB_BTN.setVisibility(VISIBLE);

        addBroadcaster.setVisibility(VISIBLE);


        broadcaster_Listview.setVisibility(VISIBLE);

        closeKeyboard();
    }

    private void filterBroadcasts(String searchText) throws JSONException {


        // wholeBroadcasterDetailsJsonObject=Broadcaster_JSON.getBroadcastDetailsAsJsonObject();
        //wholeBroadcasterDetailsJsonObject=copyof_wholeBroadcasterDetailsJsonObject;

        int broadcasts_size = wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts").length();
        JSONArray broadcasts_arr = wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts");
        JSONObject arr = null;

        searchObject = new JSONObject();

        JSONArray filteredBroadcasts = new JSONArray();


        for (int i = broadcasts_size - 1; i != -1; i--) {
            System.out.println("Iteration " + i);
            arr = broadcasts_arr.getJSONObject(i);

            if (arr.getString("name").trim().toLowerCase().contains(searchText)) {
                System.out.println("Adding " + arr.getString("name").trim().toLowerCase());
                //broadcasts_arr.remove(i);

                filteredBroadcasts.put(broadcasts_arr.get(i));


            }

        }

        searchObject.put("broadcasts", filteredBroadcasts);

        //int broadcasts_size_verify=wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts").length();

        int broadcasts_size_verify = searchObject.getJSONArray("broadcasts").length();

        System.out.println("FILTERED DATA LENGTH " + broadcasts_size_verify);

        if (broadcasts_size_verify == 0) {
            no_broadcast_found_info.setVisibility(VISIBLE);
        } else {
            no_broadcast_found_info.setVisibility(View.GONE);
        }

        if (searchText.length() == 0) {
            //wholeBroadcasterDetailsJsonObject=Broadcaster_JSON.getBroadcastDetailsAsJsonObject();

            //wholeBroadcasterDetailsJsonObject=copyof_wholeBroadcasterDetailsJsonObject;

            searchObject = wholeBroadcasterDetailsJsonObject;
        }


    }


    private void filterCategory(String category) throws JSONException {


        // wholeBroadcasterDetailsJsonObject=Broadcaster_JSON.getBroadcastDetailsAsJsonObject();
        //wholeBroadcasterDetailsJsonObject=copyof_wholeBroadcasterDetailsJsonObject;

        int category_size = wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts").length();
        JSONArray category_arr = wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts");
        JSONObject arr = null;

        searchObject = new JSONObject();

        JSONArray filteredCategories = new JSONArray();


        for (int i = category_size - 1; i != -1; i--) {
            System.out.println("Iteration " + i);
            arr = category_arr.getJSONObject(i);

            if (arr.getString("category").trim().toLowerCase().equals(category.toLowerCase().trim())) {
                System.out.println("Adding " + arr.getString("category").trim().toLowerCase());
                //broadcasts_arr.remove(i);

                filteredCategories.put(category_arr.get(i));


            }

        }

        searchObject.put("broadcasts", filteredCategories);

        //int broadcasts_size_verify=wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts").length();

        int broadcasts_size_verify = searchObject.getJSONArray("broadcasts").length();

        if (broadcasts_size_verify == 0) {
            no_broadcast_found_info.setVisibility(VISIBLE);
        } else {
            no_broadcast_found_info.setVisibility(View.GONE);
        }


    }

    public void swipeDownListener() {
        createNew_Broadcaster_SV.setOnTouchListener(new OnSwipeTouchListener(Broadcaster.this) {
            public void onSwipeTop() {
                // Toast.makeText(ImageViewerActivity.this, "top", Toast.LENGTH_SHORT).show();
            }

            public void onSwipeRight() {
                // Toast.makeText(ImageViewerActivity.this, "right", Toast.LENGTH_SHORT).show();
            }

            public void onSwipeLeft() {
                // Toast.makeText(ImageViewerActivity.this, "left", Toast.LENGTH_SHORT).show();
            }

            public void onSwipeBottom() {
                int broadcasts_size = 0;

                try {
                    broadcasts_size = wholeBroadcasterDetailsJsonObject.getJSONArray("broadcasts").length();

                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (broadcasts_size == 0) {
                    closeKeyboard();

                    TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
                    anim2.setDuration(300);
                    createNew_Broadcaster_SV.setAnimation(anim2);

                    createNew_Broadcaster_SV.setVisibility(View.GONE);
                    //FAB_BTN.setVisibility(VISIBLE);

                    addBroadcaster.setVisibility(VISIBLE);

                    showAddBroadcasterInfo(true);

                    isUpdatingForm = false;
                } else {
                    closeKeyboard();

                    TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 2000);
                    anim2.setDuration(300);
                    createNew_Broadcaster_SV.setAnimation(anim2);

                    createNew_Broadcaster_SV.setVisibility(View.GONE);
                    //FAB_BTN.setVisibility(VISIBLE);
                    addBroadcaster.setVisibility(VISIBLE);

                    if (RecyclerViewAdapter.dataPresent) {
                        broadcaster_Listview.setVisibility(VISIBLE);
                    } else {
                        showAddBroadcasterInfo(true);
                    }

                    isUpdatingForm = false;
                }

            }

        });
    }


    public void getAutostartPermission(View view) {

        Intent serviceIntent = new Intent(Broadcaster.this, Instructor_Floating_Service.class);
        serviceIntent.putExtra(Instructor_Floating_Service.TYPE_INTENT_KEY, Instructor_Floating_Service.TYPE_AUTOSTART);
        startService(serviceIntent);

        getAutostartPermission();

    }

    private void getAutostartPermission() {

        try {

            Intent intent = new Intent();
            String manufacturer = android.os.Build.MANUFACTURER;
            if ("xiaomi".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"));
            } else if ("oppo".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"));
            } else if ("vivo".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"));
            } else if ("Letv".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity"));
            } else if ("Honor".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"));
            } else if ("oneplus".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListAct‌​ivity"));
            } else if ("asus".equalsIgnoreCase(manufacturer)) {
                intent.setComponent(new ComponentName("com.asus.mobilemanager", "com.asus.mobilemanager.entry.FunctionActivity")).setData(android.net.Uri.parse("mobilemanager://function/entry/AutoStart"));
            }

            startActivity(intent);

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Toast.makeText(getApplicationContext(), R.string.AutostartNotSupported, Toast.LENGTH_LONG).show();
        }


    }

    public boolean isBlacklistedManufactures() {

        boolean result = false;

        try {

            String manufacturer = android.os.Build.MANUFACTURER;

            if ("xiaomi".equalsIgnoreCase(manufacturer)) {
                result = true;
            } else if ("oppo".equalsIgnoreCase(manufacturer)) {
                result = true;
            } else if ("vivo".equalsIgnoreCase(manufacturer)) {
                result = true;
            } else if ("Letv".equalsIgnoreCase(manufacturer)) {
                result = true;
            } else if ("Honor".equalsIgnoreCase(manufacturer)) {
                result = true;
            } else if ("oneplus".equalsIgnoreCase(manufacturer)) {
                result = true;
            } else if ("asus".equalsIgnoreCase(manufacturer)) {
                result = true;
            }

        } catch (Exception e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
        }

        return result;


    }

    boolean saveBitmapToFile(File dir, String fileName, Bitmap bm,
                             Bitmap.CompressFormat format, int quality) {

        File imageFile = new File(dir, fileName);

        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(imageFile);

            bm.compress(format, quality, fos);

            fos.close();

            return true;
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e1) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e1.printStackTrace();
                }
            }
        }
        return false;
    }


}
