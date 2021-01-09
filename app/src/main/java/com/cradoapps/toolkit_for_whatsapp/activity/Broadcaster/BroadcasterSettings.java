package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ExpandableListView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.balysv.materialripple.MaterialRippleLayout;
import com.chivorn.smartmaterialspinner.SmartMaterialSpinner;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FirebaseAnalyticsHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs;
import com.cradoapps.toolkit_for_whatsapp.Widgets.Instructor_Floating_Service;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.adapters.ExpandableListAdapter;
import com.cradoapps.whatsapp_toolkit.R;
import com.wang.avi.AVLoadingIndicatorView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import me.grantland.widget.AutofitTextView;

//import static com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_JSON.getPinnedJsonFile_Availability;

public class BroadcasterSettings extends AppCompatActivity {


    ExpandableListAdapter listAdapter;
    ExpandableListView expListView;
    List<String> FolderHeaderArray;
    List<String> TempFolderHeaderArray;

    HashMap<String, ArrayList<JSONObject>> listDataChild;

    final int REQUEST_CODE_PICK_WHATSAPP = 200;
    final int GLOBAL_SHARE_WHATSAPP = 195;
    private static final int SYSTEM_ALERT_WINDOW_PERMISSION = 2084;

    ArrayList<JSONObject> intentUrlArray;
    String gFolderName;
    SmartMaterialSpinner searchFolder_Dropdown;
    MaterialRippleLayout shareButton;
    RelativeLayout shareLayoutRl;

    @Override
    protected void onResume() {
        super.onResume();

        if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (android.provider.Settings.canDrawOverlays(BroadcasterSettings.this)))) {

            runOnUiThread(() -> {
                floating_window_permission.setVisibility(View.VISIBLE);
            });

        } else {


            runOnUiThread(() -> {
                floating_window_permission.setVisibility(View.GONE);
            });

        }
    }

    //Button btnAddFolder;
    TextView btnResetFilter;
    boolean isFilterApplied = false;
    Switch superShareSwitch;


    TextView header_text;

    Typeface gothic_B, customFont_M, customFont_R;

    public static boolean isShareInLoop = false;

    RelativeLayout permissions, searchResults_desc,floating_window_permission;
    TextView permisions_head, allowAutostart_Btn_TV, autoStart_desc, quickAccess_head, btnAddFolder, quickAccess_desc, searchResult;

    TextView noFoldersFound;

    RelativeLayout guide;

    RelativeLayout addNewFolder_Btn_RL;
//
//    TextView folderLogo;

    RelativeLayout shareLayout;

    TextView superShare_head;

    AVLoadingIndicatorView avi;

    TextView share_TV;

    public static boolean isSettingsMode = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcaster_settings);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        new FirebaseAnalyticsHelper(this).logEvent(
                456,
                Constants.BROADCASTER_SETTINGS_ACTIVITY_LABEL,
                Constants.BROADCASTER_SETTINGS_ACTIVITY_LABEL);

        gothic_B = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");

        //btnAddFolder = (Button) findViewById(R.id.btn_add_folder);

        TempFolderHeaderArray = new ArrayList<String>();
        expListView = findViewById(R.id.lvExp);
        shareButton = findViewById(R.id.btn_share);
        shareLayoutRl=findViewById(R.id.shareLayoutRl);
        searchFolder_Dropdown = findViewById(R.id.category_Dropdown);
        btnResetFilter = findViewById(R.id.reset_filter);
        superShareSwitch = findViewById(R.id.cb_description);

        header_text = findViewById(R.id.header_text);
        header_text.setTypeface(gothic_B);

        permissions = findViewById(R.id.reminder_permission);
        permisions_head = findViewById(R.id.permisions_head);
        permisions_head.setTypeface(customFont_R);
        floating_window_permission=findViewById(R.id.floating_window_permission);
        allowAutostart_Btn_TV = findViewById(R.id.allowAutostart_Btn_TV);
        allowAutostart_Btn_TV.setTypeface(customFont_R);
        autoStart_desc = findViewById(R.id.autoStart_desc);
        //autoStart_desc.setTypeface(customFont_R);
        quickAccess_head = findViewById(R.id.quickAccess_head);
        quickAccess_head.setTypeface(customFont_R);
        btnAddFolder = findViewById(R.id.addNewFolder_Btn_TV);
        btnAddFolder.setTypeface(customFont_R);
        quickAccess_desc = findViewById(R.id.quickAccess_desc);
        //quickAccess_desc.setTypeface(customFont_R);
        searchResults_desc = findViewById(R.id.searchResults_desc);
        searchResult = findViewById(R.id.searchResult);

        noFoldersFound = findViewById(R.id.noFoldersFound);
        noFoldersFound.setVisibility(View.GONE);
        guide = findViewById(R.id.guide);
        guide.setVisibility(View.GONE);
        noFoldersFound.setTypeface(customFont_R);

        //folderLogo=findViewById(R.id.folderLogo);

        shareLayout = findViewById(R.id.share);

        superShare_head = findViewById(R.id.superShare_head);

        superShare_head.setTypeface(customFont_M);

        avi = findViewById(R.id.avi);

        avi.show();

        avi.setVisibility(View.GONE);

        share_TV = findViewById(R.id.share_TV);
        share_TV.setTypeface(customFont_M);


        addNewFolder_Btn_RL = findViewById(R.id.addNewFolder_Btn_RL);

        if (!Broadcaster_JSON.getJsonFile_Availability()) {
            try {
                Broadcaster_JSON.createJsonFile();
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }


        //System.out.println("Saved Shared Preferences: \n"+SharedPrefs.getAllSharePreferences(getApplicationContext()));


/*        getIntentData(); //1

        prepareListData();  //1
        initSearchFolderDropdown(); //2
        initView(); //3    */


        GetIntentData getIntentData = new GetIntentData();
        getIntentData.execute();

        PrepareListData prepareListData = new PrepareListData();
        prepareListData.execute();

        // clickListeners();


    } // ONCREATE *********************

    public void addFolder(View view) {
        showAddFolderPopup();
    }

    public void openFloatingWindowPermission(View view) {

        Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION);
    }

//    public void shareBroadcaster(View view) {
//        if (superShareSwitch.isChecked()) {
////                    shareWithDescription();
//            shareFilesInLoop();
//        } else {
////                    shareWithoutDescription();
//            ArrayList<String> filesList = getFilesList();
//            shareFiles(filesList);
//        }
//    }

    private class GetIntentData extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {

            getIntentData();

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            InitViews initViews = new InitViews();
            initViews.execute();

        }

    }

    private class PrepareListData extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {

            prepareListData();

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            InitSearchFolderDropdown initSearchFolderDropdown = new InitSearchFolderDropdown();
            initSearchFolderDropdown.execute();

            clickListeners();

        }
    }

    private class InitSearchFolderDropdown extends AsyncTask<String, String, Long> {


        @Override
        protected Long doInBackground(String... paths) {


            initSearchFolderDropdown();

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }

    private class InitViews extends AsyncTask<String, String, Long> {

        @Override
        protected Long doInBackground(String... paths) {


            initView();

            return null;

        }
    }

    private void clickListeners() {

        superShareSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isEnabled) {

                if (isEnabled) {

                    if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (Settings.canDrawOverlays(BroadcasterSettings.this)))) {
                        superShareSwitch.setChecked(false);


                        askPermission();

//                        Intent serviceIntent = new Intent(BroadcasterSettings.this, Instructor_Floating_Service.class);
//                        serviceIntent.putExtra("type","widget");
//                        startService(serviceIntent);


                    } else {
                        isShareInLoop = true;


                    }

                    // isShareInLoop = true;


                } else {

                    isShareInLoop = false;
                }

                //save state in SharePreferences

                try {
                    SharedPrefs.saveSuperShareState(getApplicationContext(), isEnabled);
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

                //save state in SharePreferences

            }
        });


        listAdapter = new ExpandableListAdapter(this, FolderHeaderArray, listDataChild, intentUrlArray == null, intentUrlArray);

        // setting list adapter
        expListView.setAdapter(listAdapter);

        //  setExpandableListViewHeight(expListView);

        // Listview Group click listener


        expListView.setOnGroupClickListener(new ExpandableListView.OnGroupClickListener() {

            @Override
            public boolean onGroupClick(ExpandableListView parent, View v,
                                        int groupPosition, long id) {
//                Toast.makeText(getApplicationContext(),
//                        "Group Clicked " + FolderHeaderArray.get(groupPosition),
//                        Toast.LENGTH_SHORT).show();
                return false;
            }
        });


        expListView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {

            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                long packedPosition = expListView.getExpandableListPosition(position);

                if (isSettingsMode()) {
                    //Group menu
                    if (ExpandableListView.getPackedPositionType(packedPosition) ==
                            ExpandableListView.PACKED_POSITION_TYPE_CHILD) {
                        // get item ID's


//                        TextView tvFolderName=view.findViewById(R.id.lblListItem);
//                        String folderName=tvFolderName.getText().toString();
//                        TextView tvGroupName=view.findViewById(R.id.lblListItem);
//                        String folderName=tvGroupName.getText().toString();

//                        int flatPosition = expListView.getFlatListPosition(packedPosition);
//                        int first = expListView.getFirstVisiblePosition();
//                        View folderView=expListView.getChildAt(flatPosition - first);
//                        TextView tvFolderName=folderView.findViewById(R.id.lblListHeader);
//                        String folderName=tvFolderName.getText().toString();
                        int folderPosition = ExpandableListView.getPackedPositionGroup(packedPosition);
                        int groupPosition = ExpandableListView.getPackedPositionChild(packedPosition);
                        View folderView = getGroupView(expListView, folderPosition);
//                        String folderName=(String)parent.getItemAtPosition(folderPosition);
                        TextView tvFolderName = folderView.findViewById(R.id.lblListHeader);


                        String folderName = tvFolderName.getText().toString();

                        System.out.println("Bug:" + folderName + groupPosition);

//                        gFolderName=FolderHeaderArray.get(folderPosition);
                        // handle data
                        if (groupPosition == 0) {
//                        Toast.makeText(getApplicationContext(),
//                                "Group Long Clicked " + groupPosition+" "+groupPosition,Toast.LENGTH_SHORT).show();
                        } else {
                            showEditMenuForGroup(folderName, groupPosition);
                        }
                        return true;
                    }
                    //Folder menu
                    else {
                        TextView tvFolderName = view.findViewById(R.id.lblListHeader);
                        String folderName = tvFolderName.getText().toString();
//                        int groupPosition = ExpandableListView.getPackedPositionGroup(packedPosition);
//                        gFolderName=FolderHeaderArray.get(groupPosition);
                        showEditMenuForFolder(folderName);
                        return true;
                    }

                }

                return false;
            }
        });


        // Listview Group expanded listener
        expListView.setOnGroupExpandListener(new ExpandableListView.OnGroupExpandListener() {

            @Override
            public void onGroupExpand(int groupPosition) {
//                Toast.makeText(getApplicationContext(),
//                        listDataHeader.get(groupPosition) + " Expanded",
//                        Toast.LENGTH_SHORT).show();
            }
        });

        // Listview Group collasped listener
        expListView.setOnGroupCollapseListener(new ExpandableListView.OnGroupCollapseListener() {

            @Override
            public void onGroupCollapse(int groupPosition) {
//                Toast.makeText(getApplicationContext(),
//                        listDataHeader.get(groupPosition) + " Collapsed",
//                        Toast.LENGTH_SHORT).show();
            }
        });

        // Listview on child click listener
        expListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {

            @Override
            public boolean onChildClick(ExpandableListView parent, View v,
                                        int groupPosition, int childPosition, long id) {

                View folderView = getGroupView(parent, groupPosition);
                String folderName = ((TextView) folderView.findViewById(R.id.lblListHeader)).getText().toString();

                if (isSettingsMode()) {

                    if (childPosition == 0) {

                        gFolderName = folderName;
                        System.out.println("Test:" + folderName);
                        makeIntentToWhatsappGroupPicker(REQUEST_CODE_PICK_WHATSAPP);

                    } else {
                        try {
                            String groupAddress = (String) (listDataChild.get(
                                    folderName).get(
                                    childPosition).get("groupAddress"));
                            sendIntentToWhatsapp(groupAddress);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                } else {
                    try {

                        String groupAddress = (String) (listDataChild.get(
                                folderName).get(
                                childPosition).get("groupAddress"));

                        if(intentUrlArray.size()==1){
                            sendIntentForSingleJsonObject(intentUrlArray.get(0),groupAddress);
                        }else if(getIfOnlyMessages()){
                            if (superShareSwitch.isChecked()) {
//                    shareWithDescription();
//                                shareFilesInLoop();
                                sendDataToWhatsapp(groupAddress);
                            }else{
                                Toast.makeText(getApplicationContext(),"Please enable super share since the broadcast only contains messages",Toast.LENGTH_LONG).show();
                            }

                        }
                        else{
                            if (superShareSwitch.isChecked()) {
//                    shareWithDescription();
//                                shareFilesInLoop();
                                sendDataToWhatsapp(groupAddress);
                            } else {
//                    shareWithoutDescription();
                                ArrayList<String> filesList = getFilesList();
                                shareFilesToWhatsappWithoutDes(filesList, groupAddress);
                            }
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

        /*        if(childPosition==0 && intentUrlArray==null){
//                    String folderView=(String)parent.getAdapter().getItem(groupPosition);
//                    TextView tvFolderName=folderView.findViewById(R.id.lblListHeader);
//                    parent.getChildAt(groupPosition).findViewById(R.id.lblListHeader);

                    gFolderName=folderName;
                    System.out.println("Test:"+folderName);
                    makeIntentToWhatsappGroupPicker(REQUEST_CODE_PICK_WHATSAPP);

                }
                else{
                    try {
//                        Toast.makeText(
//                                getApplicationContext(),
//                                listDataHeader.get(groupPosition)
//                                        + " : "
//                                        + listDataChild.get(
//                                        listDataHeader.get(groupPosition)).get(
//                                        childPosition).get("groupAddress"), Toast.LENGTH_SHORT)
//                                .show();
                        String groupAddress=(String)(listDataChild.get(
                                folderName).get(
                                childPosition).get("groupAddress"));

                        if(descriptionCheckBox.isChecked()){
                            sendDataToWhatsapp(groupAddress);
                        }else{
                            ArrayList<String> filesList=getFilesList();
                            shareFilesToWhatsappWithoutDes(filesList,groupAddress);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }*/


                return false;
            }
        });
//
//        btnAddFolder.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                //Show popup with editText and a button
//                showAddFolderPopup();
//            }
//        });

        addNewFolder_Btn_RL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAddFolderPopup();

//                Intent serviceIntent = new Intent(BroadcasterSettings.this, FloatingViewService.class);
//                /*Bundle args = new Bundle();
//                JSONArray urlJsonArray = new JSONArray(intentUrlArray);
//                args.putSerializable("UrlArray", (Serializable) urlJsonArray.toString());
//                serviceIntent.putExtra("BUNDLE", args);
//                serviceIntent.putExtra("WhatsappAddress", groupAddress);*/
//                startService(serviceIntent);
            }
        });

        btnResetFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                isFilterApplied = false;
                resetFilter();
            }
        });

        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                avi.setVisibility(View.VISIBLE);

                if(intentUrlArray.size()==1){
                    sendIntentForSingleJsonObject(intentUrlArray.get(0),null);
                }else if(getIfOnlyMessages()){
                    if (superShareSwitch.isChecked()) {
//                    shareWithDescription();
                        shareFilesInLoop();
                    }else{
                        Toast.makeText(getApplicationContext(),getApplicationContext().getResources().getString(R.string.superShareWarning),Toast.LENGTH_LONG).show();
                    }

                }
                else{
                    if (superShareSwitch.isChecked()) {
//                    shareWithDescription();
                        shareFilesInLoop();
                    } else {
//                    shareWithoutDescription();
                        ArrayList<String> filesList = getFilesList();
                        shareFiles(filesList);
                    }
                }
            }
        });
    }

    private boolean getIfOnlyMessages()  {
        try {
            for (int i = 0; i < intentUrlArray.size(); i++) {
                JSONObject currentObject = intentUrlArray.get(i);
                if (!currentObject.getString("path").trim().equals("")) {
                    System.out.println("get only message:false");
                    return false;
                }
            }
        }catch(Exception e){
            return false;
        }
        System.out.println("get only message:true");
        return true;
    }

    void sendIntentForSingleJsonObject(JSONObject obj,String jidAddress) {
        try {
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);
            System.out.println("Error in strcit mode");
            e.printStackTrace();
        }

        System.out.println("Step1");
//        String textBody="Hello";

//        PackageManager pm = getPackageManager();
        try {
            Intent waIntent = new Intent(Intent.ACTION_SEND);
            waIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            System.out.println("GroupTest1");
            waIntent.setType("text/txt");


//            PackageInfo info = pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
            if (jidAddress !=null) {
                waIntent.putExtra("jid", jidAddress);
                waIntent.setPackage("com.whatsapp");
            }
            String filePath = new String();
            String textBody = new String();
            //JSONObject obj = urlArray.get(currentFileCount - 1);
//            System.out.println("Object:"+obj);
            try {
                filePath = obj.getString("path");
//                System.out.println("Object:" + filePath);
                textBody = obj.getString("caption");
//                textBody="abc";
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, this);
                e.printStackTrace();
            }

            Uri fileUri = null;
            if (!filePath.trim().isEmpty()) {
                fileUri = Uri.fromFile(new File(filePath));
                System.out.println("insideIf:" + fileUri);
            }

//            System.out.println("URI:" + fileUri);

            if (!TextUtils.isEmpty(textBody)) {
                waIntent.putExtra(Intent.EXTRA_TEXT, textBody);
            }
            if (fileUri != null) {
                waIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
                waIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                waIntent.setType("image/*");
            }

//            System.out.println("Step2");

            Intent chooserIntent = Intent.createChooser(waIntent, "Share with");
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(chooserIntent);

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, this);

            e.printStackTrace();
        }
    }


    void getIntentData() {


        try {

            intentUrlArray = new ArrayList<JSONObject>();

            Bundle args = getIntent().getBundleExtra("BUNDLE");
            if (args != null) {
                String urlArrayString = (String) args.getSerializable("UrlArray");
                JSONArray jsonArray = new JSONArray();
                jsonArray = new JSONArray(urlArrayString);

                for (int i = 0; i < jsonArray.length(); i++) {
                    try {
                        intentUrlArray.add(jsonArray.getJSONObject(i));
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                }
            }


            System.out.println("intentUrlArray:  " + intentUrlArray.size() + "\n" + intentUrlArray);

            if(intentUrlArray.size()==1){
                LinearLayout superShareLayout= findViewById(R.id.superShare);
                AutofitTextView superShareDesc=findViewById(R.id.superShareDesc);
                superShareDesc.setVisibility(View.GONE);
                superShareLayout.setVisibility(View.GONE);
            }

            //intentUrlArray = null;

        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
    }

    public View getGroupView(ExpandableListView listView, int groupPosition) {
        long packedPosition = ExpandableListView.getPackedPositionForGroup(groupPosition);
        int flatPosition = listView.getFlatListPosition(packedPosition);
        int first = listView.getFirstVisiblePosition();
        return listView.getChildAt(flatPosition - first);
    }

    void initView() {


        runOnUiThread(new Runnable() {
            public void run() {

                if (isSettingsMode()) {


                    initiateSettingsMode();

                } else {

                    initiateShareMode();

                }

                btnResetFilter.setVisibility(View.GONE);
                searchResults_desc.setVisibility(View.GONE);

            }
        });
    }

    private boolean isSettingsMode() {

        boolean result = false;
        if (intentUrlArray.size() == 0) {
            result = true;
            isSettingsMode = true;
        } else {
            isSettingsMode = false;
            result = false;
        }

        return result;

    }

    private void initiateShareMode() {


        runOnUiThread(new Runnable() {
            public void run() {

                getSuperShareState();

                searchFolder_Dropdown.setBackgroundResource(R.drawable.folder_logo_withsearch);

                shareLayout.setVisibility(View.VISIBLE);

                animateContents();

                permissions.setVisibility(View.GONE);
                floating_window_permission.setVisibility(View.GONE);

                addNewFolder_Btn_RL.setVisibility(View.GONE);

                shareButton.setVisibility(View.VISIBLE);
                btnAddFolder.setVisibility(View.GONE);
                superShareSwitch.setVisibility(View.VISIBLE);
                header_text.setText("SUPER SHARE");


            }
        });


    }

    private void animateContents() {


        runOnUiThread(new Runnable() {
            public void run() {

                TranslateAnimation anim2 = new TranslateAnimation(0, 0, 100, 0);
                anim2.setDuration(400);
                //shareLayoutRl.setAnimation(anim2);

                anim2.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {

                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });


            }
        });

      /*  TranslateAnimation anim2 = new TranslateAnimation(0, 0, 300, 0);
        anim2.setDuration(200);
        shareButton.setAnimation(anim2);

        avi.setVisibility(View.VISIBLE);*/

    }

    private void getSuperShareState() {

        try {
//            superShareSwitch.setChecked(SharedPrefs.getSuperShareState(getApplicationContext()));

            runOnUiThread(new Runnable() {
                public void run() {
                    superShareSwitch.setChecked(SharedPrefs.getSuperShareState(getApplicationContext()));
                }
            });


        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
    }

    private void initiateSettingsMode() {


        runOnUiThread(new Runnable() {
            public void run() {
                searchFolder_Dropdown.setBackgroundResource(R.drawable.search_semidark_small_inside);

                shareLayout.setVisibility(View.GONE);

                permissions.setVisibility(View.GONE);  // make visible after providing reminder functionality



                if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (android.provider.Settings.canDrawOverlays(BroadcasterSettings.this)))) {

                    runOnUiThread(() -> {
                        floating_window_permission.setVisibility(View.VISIBLE);
                    });

                } else {


                    runOnUiThread(() -> {
                        floating_window_permission.setVisibility(View.GONE);
                    });

                }

                //folderLogo.setVisibility(View.GONE);

                addNewFolder_Btn_RL.setVisibility(View.VISIBLE);

                shareButton.setVisibility(View.GONE);
                btnAddFolder.setVisibility(View.VISIBLE);
                superShareSwitch.setVisibility(View.GONE);
                header_text.setText("SETTINGS");
            }
        });

    }


    void initSearchFolderDropdown() {


//        searchFolder_Dropdown.setSearchable(true);
//        searchFolder_Dropdown.setItem(FolderHeaderArray);

        runOnUiThread(new Runnable() {
            public void run() {
                searchFolder_Dropdown.setItem(FolderHeaderArray);
            }
        });

        searchFolder_Dropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                String selectedFolder = FolderHeaderArray.get(position);
                TempFolderHeaderArray.addAll(FolderHeaderArray);
                FolderHeaderArray.clear();
                FolderHeaderArray.add(selectedFolder);
                ResetExpandableList();
                searchFolder_Dropdown.setVisibility(View.GONE);
                btnResetFilter.setVisibility(View.VISIBLE);

                //new
                String searchResultInfo = "Showing results for " + selectedFolder;
                searchResult.setText(searchResultInfo);
                //new

                searchResults_desc.setVisibility(View.VISIBLE);
                System.out.println("ItemSelect - Folder:"+FolderHeaderArray);
                System.out.println("ItemSelect - Temp:"+TempFolderHeaderArray);
                isFilterApplied = true;
                expListView.expandGroup(0, true);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }

        });
    }


    void showAddFolderPopup() {
// custom dialog
        final Dialog dialog = new Dialog(BroadcasterSettings.this);
        dialog.setContentView(R.layout.popup_add_file_or_group);
        // set the custom dialog components - text, image and button
//        Button dialogButton = (Button) dialog.findViewById(R.id.dialogButtonOK);
        TextView popupHeader = (TextView) dialog.findViewById(R.id.tv_custom_popup_header);
        popupHeader.setText("Adding new folder");
        popupHeader.setTypeface(customFont_R);

        EditText etFolderName = dialog.findViewById(R.id.et_popup_text);
        etFolderName.setHint("Enter folder name");
        TextView btnAddGroup = dialog.findViewById(R.id.btn_add_group);

        TextView btnAddFolder = dialog.findViewById(R.id.btn_add_folder);
        btnAddGroup.setVisibility(View.GONE);
        btnAddFolder.setVisibility(View.VISIBLE);
        btnAddFolder.setTypeface(customFont_R);

        btnAddFolder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String folderName = etFolderName.getText().toString().trim();
                boolean isFolderExists = checkIfFolderExists(folderName);
                boolean isFolderNameEmpty = folderName.trim().length() == 0;
                if (!isFolderExists && !isFolderNameEmpty) {
                    if (isFilterApplied) {
                        resetFilter();
                    }
                    FolderHeaderArray.add(folderName);
                    searchFolder_Dropdown.setItem(FolderHeaderArray);
                    ArrayList<JSONObject> groupArrayList = new ArrayList<JSONObject>();
                    JSONObject obj = new JSONObject();

                    try {
                        obj.put("groupName", "Add New Group/Contact");
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                    groupArrayList.add(obj);
                    listDataChild.put(folderName, groupArrayList);

                    try {
                        Broadcaster_JSON.addFolderInJson(folderName);
                    } catch (JSONException | IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    listAdapter = new ExpandableListAdapter(BroadcasterSettings.this, FolderHeaderArray, listDataChild, intentUrlArray == null, intentUrlArray);

                    // setting list adapter
                    expListView.setAdapter(listAdapter);
                    //  setExpandableListViewHeight(expListView);

                    refreshUiElements();

                    expListView.expandGroup(FolderHeaderArray.size() - 1, true);
                    dialog.dismiss();

                } else if (isFolderNameEmpty) {
                    Toast.makeText(BroadcasterSettings.this, "Folder name cannot be empty", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(BroadcasterSettings.this, "Folder already exists", Toast.LENGTH_LONG).show();
                }
            }
        });

        TextView btnCancel = dialog.findViewById(R.id.btn_cancel);
        btnCancel.setTypeface(customFont_R);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Close dialog
                dialog.dismiss();
            }
        });
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            System.out.println("TESTTEST");
//            showKeyboard(etFolderName);
//        }
        dialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        dialog.show();

    }

    private void refreshUiElements() {

        runOnUiThread(() -> {

            if (FolderHeaderArray.size() == 0) {     //to check presence of folders

                if (isSettingsMode()) {
                    guide.setVisibility(View.GONE);  //in settings mode
                } else {
                    guide.setVisibility(View.VISIBLE);  //in share mode

                }
                noFoldersFound.setVisibility(View.VISIBLE);
                quickAccess_desc.setVisibility(View.VISIBLE);
                searchFolder_Dropdown.setVisibility(View.GONE);

            } else {
                guide.setVisibility(View.GONE);
                noFoldersFound.setVisibility(View.GONE);
                quickAccess_desc.setVisibility(View.GONE);
            }
        });
    }

/*    private void setExpandableListViewHeight(ExpandableListView listView) {
        try {
            ExpandableListAdapter listAdapter = (ExpandableListAdapter) listView.getExpandableListAdapter();
            int totalHeight = 0;
            for (int i = 0; i < listAdapter.getGroupCount(); i++) {
                View listItem = listAdapter.getGroupView(i, false, null, listView);
                listItem.measure(0, 0);
                totalHeight += listItem.getMeasuredHeight();
            }

            ViewGroup.LayoutParams params = listView.getLayoutParams();
            int height = totalHeight + (listView.getDividerHeight() * (listAdapter.getGroupCount() - 1));
            if (height < 10) height = 200;
            params.height = height;
            listView.setLayoutParams(params);
            listView.requestLayout();
            scrollView.post(new Runnable() {
                public void run() {
                    scrollView.fullScroll(ScrollView.FOCUS_UP);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/

    private void prepareListData() {
        FolderHeaderArray = new ArrayList<String>();
        listDataChild = new HashMap<String, ArrayList<JSONObject>>();
        try {
            if (!Broadcaster_JSON.getJsonFile_Availability()) {
                Broadcaster_JSON.createJsonFile();
            }
            JSONObject groupDetailsFromJson = Broadcaster_JSON.getGroupDetailsFromJsonFile();
            JSONArray folderNamesJsonArray = (JSONArray) groupDetailsFromJson.getJSONArray("FolderNames");
            JSONObject folderGroupDetailsJsonObject = (JSONObject) groupDetailsFromJson.getJSONObject("FolderDetailsHashmap");
            if (folderNamesJsonArray != null) {
                for (int i = 0; i < folderNamesJsonArray.length(); i++) {
                    FolderHeaderArray.add(folderNamesJsonArray.getString(i));
                    ArrayList<JSONObject> folderGroupArray = new ArrayList<JSONObject>();
                    if (isSettingsMode()) {
                        //Add add new group json details
                        JSONObject obj = new JSONObject();

                        try {
                            obj.put("groupName", "Add New Group/Contact");
                            obj.put("groupAddress", "12345");
                        } catch (JSONException e) {
                            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                            e.printStackTrace();
                        }
                        folderGroupArray.add(obj);
                    }
                    JSONArray folderGroupArrayJson = (JSONArray) folderGroupDetailsJsonObject.get(folderNamesJsonArray.getString(i));
                    for (int j = 0; j < folderGroupArrayJson.length(); j++) {
                        folderGroupArray.add((JSONObject) folderGroupArrayJson.get(j));
                    }
                    listDataChild.put(folderNamesJsonArray.getString(i), folderGroupArray);
                }
            }

            //UI Update

            refreshUiElements();

            //UI Update


        } catch (JSONException | IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }


    }

    void showEditMenuForGroup(String folderName, int groupPosition) {

        final String[] Options = {"Update Contact/Group", "Delete Contact/Group"};
        AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
// window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {


                if (which == 0) {
                    showUpdateGroupPopup(folderName, groupPosition);
                    //Toast.makeText(getApplicationContext(), "Update Group", Toast.LENGTH_LONG).show();

                } else if (which == 1) {
                    deleteGroup(folderName, groupPosition);
                    //Toast.makeText(getApplicationContext(), "Delete Group", Toast.LENGTH_LONG).show();
                }
            }
        });

        window.show();
    }


    void showEditMenuForFolder(String folderName) {

        final String[] Options = {"Update Folder", "Delete Folder"};
        AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
// window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {


                if (which == 0) {
                    //Toast.makeText(getApplicationContext(), "Update Folder", Toast.LENGTH_LONG).show();
                    showUpdateFolderPopup(folderName);
                } else if (which == 1) {
                    deleteFolder(folderName);
                    Toast.makeText(getApplicationContext(), "Deleted!", Toast.LENGTH_LONG).show();
                }
            }
        });

        window.show();
    }


    void showUpdateGroupPopup(String folderName, int groupPosition) {
// custom dialog
        final Dialog dialog = new Dialog(BroadcasterSettings.this);
        dialog.setContentView(R.layout.popup_add_file_or_group);

        // set the custom dialog components - text, image and button
//        Button dialogButton = (Button) dialog.findViewById(R.id.dialogButtonOK);

        TextView popupHeader = (TextView) dialog.findViewById(R.id.tv_custom_popup_header);
        popupHeader.setText("Adding new Contact/Group");
        popupHeader.setTypeface(customFont_R);


        EditText etGroupName = dialog.findViewById(R.id.et_popup_text);
        etGroupName.setHint("Enter Contact/Group alias name");
        TextView btnAddGroup = dialog.findViewById(R.id.btn_add_group);

        TextView btnAddFolder = dialog.findViewById(R.id.btn_add_folder);
        btnAddGroup.setVisibility(View.VISIBLE);
        btnAddGroup.setTypeface(customFont_R);
        btnAddFolder.setVisibility(View.GONE);
        btnAddGroup.setText("Update");
        btnAddGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newGroupName = etGroupName.getText().toString().trim();
                boolean isGroupExists = checkIfGroupExists(folderName, newGroupName);
                boolean isTextEntered = newGroupName.trim().length() > 0;
                if (!isGroupExists && isTextEntered) {
//                    String folderName=FolderHeaderArray.get(folderPosition);

                    try {
                        listDataChild.get(folderName).get(groupPosition).put("groupName", newGroupName);
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    try {
                        Broadcaster_JSON.updateGroupInJson(folderName, groupPosition - 1, newGroupName);
                    } catch (JSONException | IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    ResetExpandableList();
                    expListView.expandGroup(FolderHeaderArray.indexOf(folderName), true);
                    dialog.dismiss();

                } else if (!isTextEntered) {
                    Toast.makeText(BroadcasterSettings.this, "Contact/Group name cannot be empty", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(BroadcasterSettings.this, "Contact/Group already exists", Toast.LENGTH_LONG).show();
                }
            }
        });

        TextView btnCancel = dialog.findViewById(R.id.btn_cancel);
        btnCancel.setTypeface(customFont_R);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Close dialog
                dialog.dismiss();
            }
        });
        dialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        dialog.show();

    }


    void deleteGroup(String folderName, int groupPosition) {
        ArrayList<JSONObject> groupArray = listDataChild.get(folderName);
        groupArray.remove(groupPosition);
        try {
            Broadcaster_JSON.deleteGroupInJson(folderName, groupPosition - 1);
        } catch (JSONException | IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        ResetExpandableList();
        expListView.expandGroup(FolderHeaderArray.indexOf(folderName), true);

    }

    void deleteFolder(String folderName) {
//        String folderName=FolderHeaderArray.get(folderPosition);
        if (isFilterApplied) {
            resetFilter();
        }
        listDataChild.remove(folderName);
        FolderHeaderArray.remove(FolderHeaderArray.indexOf(folderName));
        searchFolder_Dropdown.setItem(FolderHeaderArray);

        try {
            Broadcaster_JSON.deleteFolderInJson(folderName);
        } catch (JSONException | IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
        ResetExpandableList();
    }


    void showUpdateFolderPopup(String oldFolderName) {
// custom dialog
        final Dialog dialog = new Dialog(BroadcasterSettings.this);
        dialog.setContentView(R.layout.popup_add_file_or_group);

        // set the custom dialog components - text, image and button
//        Button dialogButton = (Button) dialog.findViewById(R.id.dialogButtonOK);

        EditText etFolderName = dialog.findViewById(R.id.et_popup_text);
        TextView btnAddGroup = dialog.findViewById(R.id.btn_add_group);
        TextView popupHeader = dialog.findViewById(R.id.tv_custom_popup_header);
        popupHeader.setText("Enter new folder name");
        popupHeader.setTypeface(customFont_M);

        TextView btnAddFolder = dialog.findViewById(R.id.btn_add_folder);
        btnAddGroup.setVisibility(View.GONE);
        btnAddFolder.setVisibility(View.VISIBLE);
        btnAddFolder.setTypeface(customFont_R);
        btnAddFolder.setText("Update");
        btnAddFolder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newFolderName = etFolderName.getText().toString().trim();
                boolean isFolderExists = checkIfFolderExists(newFolderName);
                boolean isFolderNameEmpty = newFolderName.trim().length() == 0;
                if (!isFolderExists && !isFolderNameEmpty) {
//                    String oldFolderName=FolderHeaderArray.get(folderPosition);
                    if (isFilterApplied) {
                        resetFilter();
                    }
                    int folderPosition = FolderHeaderArray.indexOf(oldFolderName);
                    FolderHeaderArray.set(folderPosition, newFolderName);

                    //new
                    ResetExpandableList();
                    //new

                    searchFolder_Dropdown.setItem(FolderHeaderArray);
                    ArrayList<JSONObject> groupArrayList = listDataChild.get(oldFolderName);
                    listDataChild.remove(oldFolderName);
                    listDataChild.put(newFolderName, groupArrayList);
                    try {
                        Broadcaster_JSON.updateFolderInJson(oldFolderName, newFolderName);
                    } catch (JSONException | IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                    dialog.dismiss();
                } else if (isFolderNameEmpty) {
                    Toast.makeText(BroadcasterSettings.this, "Folder name cannot be empty", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(BroadcasterSettings.this, "Folder name already exists", Toast.LENGTH_LONG).show();
                }
            }
        });

        TextView btnCancel = dialog.findViewById(R.id.btn_cancel);
        btnCancel.setTypeface(customFont_R);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Close dialog
                dialog.dismiss();
            }
        });
        dialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        dialog.show();


    }

    boolean checkIfFolderExists(String folderName) {
        return FolderHeaderArray.contains(folderName);
    }


    void ResetExpandableList() {


        listAdapter = new ExpandableListAdapter(BroadcasterSettings.this, FolderHeaderArray, listDataChild, intentUrlArray == null, intentUrlArray);

        // setting list adapter
        expListView.setAdapter(listAdapter);
        // setExpandableListViewHeight(expListView);

        refreshUiElements();

    }

    boolean checkIfGroupExists(String folderName, String groupName) {

        ArrayList<JSONObject> folderObjects = listDataChild.get(folderName);
        for (int i = 0; i < folderObjects.size(); i++) {
            try {
                if (((String) (folderObjects.get(i).get("groupName"))).equals(groupName)) {
                    return true;
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        return false;
    }

    void makeIntentToWhatsappGroupPicker(int activitycode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setPackage("com.whatsapp");
        try {
            startActivityForResult(intent, activitycode);
        } catch (Exception e) {
            e.printStackTrace();
            new AppNotice(this).showErrorMessage("WhatsApp not found", getApplicationContext().getString(R.string.whatsappNotFound));
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            //Toast.makeText(BroadcasterSettings.this, "Error", Toast.LENGTH_SHORT).show();  //no activity found to handle this intent means whatsapp is not installed
        }
    }


    void sendDataToWhatsapp(String groupAddress) {

        Intent serviceIntent = new Intent(BroadcasterSettings.this, FloatingViewService.class);
        Bundle args = new Bundle();
        JSONArray urlJsonArray = new JSONArray(intentUrlArray);
        args.putSerializable("UrlArray", (Serializable) urlJsonArray.toString());
        serviceIntent.putExtra("BUNDLE", args);
        serviceIntent.putExtra("WhatsappAddress", groupAddress);
        startService(serviceIntent);


////        PackageManager pm=getPackageManager();
//        ArrayList<Uri> imageUriArray=new ArrayList<Uri>();
//        Intent waIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
//        waIntent.setType("text/txt");
////            PackageInfo info=pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
//        waIntent.putExtra("jid", groupAddress);
//        waIntent.setPackage("com.whatsapp");
//        waIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//
//        if(intentUrlArray==null){
//            String text="Rado";
//            waIntent.putExtra(Intent.EXTRA_TEXT, text);
//        }
//        else{
//            for(int i=0;i<intentUrlArray.size();i++){
//                Uri fileUri=Uri.fromFile(new File(intentUrlArray.get(i)));
//                imageUriArray.add(fileUri);
//            }
//            waIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageUriArray);
//        }
//
//
//
//        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
//        StrictMode.setVmPolicy(builder.build());
//
//        startActivity(Intent.createChooser(waIntent, "Share with"));

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);

        switch (requestCode) {
            case REQUEST_CODE_PICK_WHATSAPP:
                if (resultCode == RESULT_OK) {

                    if (intent.hasExtra("contact")) {
                        String address = intent.getStringExtra("contact");
                        showAddGroupPopup(address);
                    }
                }
                break;

            case GLOBAL_SHARE_WHATSAPP:
                if (resultCode == RESULT_OK) {

                    if (intent.hasExtra("contact")) {
                        String address = intent.getStringExtra("contact");
                        sendDataToWhatsapp(address);
                    }
                }
                break;

            default:
                System.out.print("ActivityResult:" + requestCode + " " + resultCode);
                break;
        }

        if (resultCode != RESULT_OK) {
            System.out.println("CAnceled");
            shareButton.setVisibility(View.VISIBLE);
        } else {
            shareButton.setVisibility(View.VISIBLE);
        }
    }


    void showAddGroupPopup(String address) {
// custom dialog
        final Dialog dialog = new Dialog(BroadcasterSettings.this);
        dialog.setContentView(R.layout.popup_add_file_or_group);

        TextView popupHeader = (TextView) dialog.findViewById(R.id.tv_custom_popup_header);
        popupHeader.setText("Adding new Contact/Group");
        popupHeader.setTypeface(customFont_R);

        // set the custom dialog components - text, image and button
//        Button dialogButton = (Button) dialog.findViewById(R.id.dialogButtonOK);

        EditText etGroupName = dialog.findViewById(R.id.et_popup_text);
        etGroupName.setHint("Enter Contact/Group alias name");
        TextView btnAddGroup = dialog.findViewById(R.id.btn_add_group);

        TextView btnAddFolder = dialog.findViewById(R.id.btn_add_folder);
        btnAddGroup.setVisibility(View.VISIBLE);
        btnAddGroup.setTypeface(customFont_R);
        btnAddFolder.setVisibility(View.GONE);
        btnAddGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String groupName = etGroupName.getText().toString().trim();
                boolean isGroupExists = checkIfGroupExists(gFolderName, groupName);
                boolean isTextEntered = groupName.trim().length() > 0;

                if (!isGroupExists && isTextEntered) {
                    JSONObject obj = new JSONObject();
                    try {
                        obj.put("groupName", groupName);
                        obj.put("groupAddress", address);
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }
                    ArrayList<JSONObject> groupArrayList = listDataChild.get(gFolderName);
                    groupArrayList.add(obj);
                    listDataChild.put(gFolderName, groupArrayList);
                    try {
                        Broadcaster_JSON.addGroupInJson(gFolderName, obj);
                    } catch (JSONException | IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    ResetExpandableList();
                    expListView.expandGroup(FolderHeaderArray.indexOf(gFolderName), true);

                    dialog.dismiss();

                } else if (!isTextEntered) {
                    Toast.makeText(BroadcasterSettings.this, "Contact/Group name cannot be empty", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(BroadcasterSettings.this, "Contact/Group already exists", Toast.LENGTH_LONG).show();
                }
            }
        });

        TextView btnCancel = dialog.findViewById(R.id.btn_cancel);
        btnCancel.setTypeface(customFont_R);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Close dialog
                dialog.dismiss();
            }
        });
        dialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        dialog.show();
    }

    void resetFilter() {
        isFilterApplied = false;
        //searchFolder_Dropdown.setVisibility(View.VISIBLE);
        animateAndMakeVisible_SearchIcon(searchFolder_Dropdown);
        btnResetFilter.setVisibility(View.GONE);
        searchResults_desc.setVisibility(View.GONE);
        FolderHeaderArray.clear();
        FolderHeaderArray.addAll(TempFolderHeaderArray);
        TempFolderHeaderArray.clear();
        ResetExpandableList();
        searchFolder_Dropdown.setItem(FolderHeaderArray);

        System.out.println("Reset - Folder:"+FolderHeaderArray);
        System.out.println("Reset - Temp:"+TempFolderHeaderArray);
    }


    ArrayList<String> getFilesList() {
//        Toast.makeText(getApplicationContext(),"Without Description",Toast.LENGTH_SHORT).show();
        ArrayList<String> shareFilesList = new ArrayList<String>();

        for (int i = 0; i < intentUrlArray.size(); i++) {
            JSONObject obj = intentUrlArray.get(i);
            try {
                String filePath = obj.getString("path");
                if (!(filePath.trim().isEmpty())) {
                    shareFilesList.add(filePath);
                }
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
        }
        return shareFilesList;
//        shareFiles(shareFilesList);
    }


    public void shareFiles(ArrayList<String> list) {


        shareButton.setVisibility(View.GONE);

        ArrayList<Uri> uris = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            File file = new File(list.get(i));
            Uri fileURI = FileProvider.getUriForFile(
                    getApplicationContext(),
                    getApplicationContext()
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);
        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

        String[] mimeTypes = {"image/*", "video/*", "application/*", "text/*", "audio/*", "application/vnd.android.package-archive"};
        intent.setType("*/*");
        //intent.setPackage("com.whatsapp");   // restrict to whatsapp
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        //intent.putExtra(Intent.EXTRA_SUBJECT, "Subject");   //new
//        intent.putExtra(Intent.EXTRA_TEXT, "I'm the body.");    //new
        //intent.putCharSequenceArrayListExtra(Intent.EXTRA_TEXT, desc);  //new
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivityForResult(Intent.createChooser(intent, "Sharing " + list.size() + " files.."), 0412);
    }


    public void shareFilesToWhatsappWithoutDes(ArrayList<String> list, String jid) {
        ArrayList<Uri> uris = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            File file = new File(list.get(i));
            Uri fileURI = FileProvider.getUriForFile(
                    getApplicationContext(),
                    getApplicationContext()
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);
        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

        String[] mimeTypes = {"image/*", "video/*", "application/*", "text/*", "audio/*", "application/vnd.android.package-archive"};
        intent.setType("*/*");
        intent.setPackage("com.whatsapp");   // restrict to whatsapp
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);//
        intent.putExtra("jid", jid);
        //intent.putExtra(Intent.EXTRA_SUBJECT, "Subject");   //new
        //intent.putExtra(Intent.EXTRA_TEXT, "I'm the body.");    //new
        //intent.putCharSequenceArrayListExtra(Intent.EXTRA_TEXT, desc);  //new
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivity(Intent.createChooser(intent, "Sharing " + list.size() + " files.."));
    }


    void shareFilesInLoop() {
        makeIntentToWhatsappGroupPicker(GLOBAL_SHARE_WHATSAPP);
//
////        checkWidgetPermission();
//        Intent intent = new Intent(BroadcasterSettings.this, FloatingViewService.class);
//        Bundle args = new Bundle();
//        JSONArray urlJsonArray=new JSONArray(intentUrlArray);
////        JSONObject urlObject=new JSONObject();
////        try {
////            urlObject.put("urls",urlJsonArray);
////        } catch (JSONException e) {
////            e.printStackTrace();
////        }
////        urlObject.put("")
//        args.putSerializable("UrlArray",(Serializable)urlJsonArray.toString());
//        intent.putExtra("BUNDLE",args);
//        startService(intent);

    }

    void checkWidgetPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            startService(new Intent(BroadcasterSettings.this, FloatingViewService.class));
            finish();
        } else if (Settings.canDrawOverlays(this)) {
            startService(new Intent(BroadcasterSettings.this, FloatingViewService.class));
            finish();
        } else {
            askPermission();
            Toast.makeText(this, "You need System Alert Window Permission to do this", Toast.LENGTH_SHORT).show();
        }
    }

    private void askPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION);
    }

    void sendIntentToWhatsapp(String address) {
        try {
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Error in strcit mode");
            e.printStackTrace();
        }
        PackageManager pm = getPackageManager();
        try {
            Intent waIntent = new Intent(Intent.ACTION_SEND);
            waIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            System.out.println("GroupTest1 - NORMAL");
            System.out.println("groupAddress: " + address);
            waIntent.setType("text/txt");

            waIntent.putExtra(Intent.EXTRA_TEXT, "\u200E");   // a unicode space


            PackageInfo info = pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
            waIntent.putExtra("jid", address);
            waIntent.setPackage("com.whatsapp");

            //waIntent.putExtra(Intent.EXTRA_TEXT, "Rado");


            Intent chooserIntent = Intent.createChooser(waIntent, "Share with");
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(chooserIntent);

        } catch (Exception e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

            e.printStackTrace();
        }
    }

    public void goBack(View view) {
//        Intent in = new Intent(this, Broadcaster.class);
//        startActivity(in);

        super.onBackPressed();
    }

    public void animateAndMakeVisible_SearchIcon(SmartMaterialSpinner searchIcon) {
        searchIcon.setVisibility(View.VISIBLE);
        TranslateAnimation anim2 = new TranslateAnimation(100, 0, 0, 0);
        anim2.setDuration(300);
        searchIcon.setAnimation(anim2);
    }

    public void openAutostartPermission(View view) {

        //Toast.makeText(getApplicationContext(), "ALLOW", Toast.LENGTH_SHORT).show();

        getAutostartPermission();

        Intent serviceIntent = new Intent(BroadcasterSettings.this, Instructor_Floating_Service.class);
        serviceIntent.putExtra(Instructor_Floating_Service.TYPE_INTENT_KEY, Instructor_Floating_Service.TYPE_AUTOSTART);
        startService(serviceIntent);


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
}
