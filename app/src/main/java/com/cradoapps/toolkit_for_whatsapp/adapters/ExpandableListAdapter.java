package com.cradoapps.toolkit_for_whatsapp.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.chivorn.smartmaterialspinner.SmartMaterialSpinner;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.BroadcasterSettings;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.FloatingViewService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ExpandableListAdapter extends BaseExpandableListAdapter {

    private Context _context;
    private List<String> _listDataHeader; // header titles
    // child data in format of header title, child title
    private HashMap<String, ArrayList<JSONObject>> _listDataChild;
    private boolean _isUrlArrayNull;
    ArrayList<JSONObject> _intentUrlArray;

    Typeface customFont_M, customFont_R;

    public ExpandableListAdapter(Context context, List<String> listDataHeader,
                                 HashMap<String, ArrayList<JSONObject>> listChildData, boolean isUrlArrayNull, ArrayList<JSONObject> intentUrlArray) {
        this._context = context;
        this._listDataHeader = listDataHeader;
        this._listDataChild = listChildData;
        this._isUrlArrayNull = isUrlArrayNull;
        _intentUrlArray = intentUrlArray;

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(_context));
    }

    @Override
    public Object getChild(int groupPosition, int childPosititon) {
        return this._listDataChild.get(this._listDataHeader.get(groupPosition))
                .get(childPosititon);
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @SuppressLint("InflateParams")
    @Override
    public View getChildView(int groupPosition, final int childPosition,
                             boolean isLastChild, View convertView, ViewGroup parent) {

        String childText = "";
        String groupAddress = "";
        try {
            childText = ((JSONObject) getChild(groupPosition, childPosition)).getString("groupName");
            groupAddress = ((JSONObject) getChild(groupPosition, childPosition)).getString("groupAddress");
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, _context);
            e.printStackTrace();
        }

        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) this._context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.group_list_item, null);
        }

        ImageView listIcon = (ImageView) convertView.findViewById(R.id.list_icon);

        if (childPosition == 0 && _isUrlArrayNull) {
            listIcon.setImageResource(R.drawable.add_user_wa);
            listIcon.setVisibility(View.GONE);
        } else if (groupAddress.contains("@g.us")) {
            listIcon.setImageResource(R.drawable.group_wa);
            listIcon.setVisibility(View.VISIBLE);
        } else {
            listIcon.setImageResource(R.drawable.contact_wa);
            listIcon.setVisibility(View.VISIBLE);
        }


        TextView txtListChild = (TextView) convertView
                .findViewById(R.id.lblListItem);

        txtListChild.setText(childText);
        return convertView;
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return this._listDataChild.get(this._listDataHeader.get(groupPosition))
                .size();
    }

    @Override
    public Object getGroup(int groupPosition) {
        return this._listDataHeader.get(groupPosition);
    }

    @Override
    public int getGroupCount() {
        return this._listDataHeader.size();
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @SuppressLint("InflateParams")
    @Override
    public View getGroupView(int groupPosition, boolean isExpanded,
                             View convertView, ViewGroup parent) {
        String headerTitle = (String) getGroup(groupPosition);
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) this._context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.group_folder_view, null);

            //group_folder_view
            //group_list_item
            //layout_folating_widget

            //settings_activity

        }

        customFont_M = Typeface.createFromAsset(_context.getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(_context.getAssets(), "fonts/googlesans_regular.ttf");

        TextView lblListHeader = (TextView) convertView
                .findViewById(R.id.lblListHeader);


        //lblListHeader.setTypeface(customFont_M);

        lblListHeader.setTypeface(customFont_R);
        lblListHeader.setText(headerTitle);


        SmartMaterialSpinner groupNamesSpinner = (SmartMaterialSpinner) convertView.findViewById(R.id.groupSearchDropdown);

        groupNamesSpinner.setFocusable(false);
        ArrayList<String> groupStringArrayList = new ArrayList<String>();
        ArrayList<JSONObject> groupJsonArray = _listDataChild.get(headerTitle);
        int start = BroadcasterSettings.isSettingsMode ? 1 : 0;

        int groupSize = groupJsonArray.size() == 0 ? 0 : groupJsonArray.size();

        System.out.println("isSettingsMode: " + BroadcasterSettings.isSettingsMode);


        //System.out.println("groupSize: "+groupSize);

        for (int i = start; i < groupSize; i++) {
            try {
                //System.out.println("Adding Group: "+i+"   "+(String)groupJsonArray.get(i).get("groupName"));
                groupStringArrayList.add((String) groupJsonArray.get(i).get("groupName"));
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, _context);
                e.printStackTrace();
            }
        }


        groupNamesSpinner.setItem(groupStringArrayList);

        addSmartSpinnerListener(groupNamesSpinner, headerTitle);

        return convertView;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }


    private void addSmartSpinnerListener(SmartMaterialSpinner materialSpinner, String folderName) {
        materialSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {

                if (BroadcasterSettings.isSettingsMode) {
                    position += 1;
                }

                System.out.println("BugCheck:" + _isUrlArrayNull);

                //Toast.makeText(_context, position + "", Toast.LENGTH_SHORT).show();
                String groupAddress = "";
                try {
                    groupAddress = (String) (_listDataChild.get(folderName).get(position).get("groupAddress"));
                    System.out.println("groupAddress: " + groupAddress);
                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, _context);
                    e.printStackTrace();
                }
                sendDataToWhatsapp(groupAddress);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }


    void sendDataToWhatsapp(String groupAddress) {

        if (_intentUrlArray.size() == 0) {
            try {
                StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
                StrictMode.setVmPolicy(builder.build());
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, _context);
                System.out.println("Error in strcit mode");
                e.printStackTrace();
            }

            try {
                Intent waIntent = new Intent(Intent.ACTION_SEND);
                waIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                System.out.println("GroupTest1");
                System.out.println("groupAddress: " + groupAddress);
                waIntent.setType("text/txt");

                waIntent.putExtra("jid", groupAddress);
                waIntent.setPackage("com.whatsapp");

                waIntent.putExtra(Intent.EXTRA_TEXT, "\u200E");   // a unicode space


                Intent chooserIntent = Intent.createChooser(waIntent, "Share with");
                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                _context.startActivity(chooserIntent);


            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, _context);
                e.printStackTrace();
            }

        /*    try {
                StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
                StrictMode.setVmPolicy(builder.build());
            } catch (Exception e) {
                System.out.println("Error in strcit mode");
                e.printStackTrace();
            }
            PackageManager pm = App.getAppContext().getPackageManager();
            try {
                Intent waIntent = new Intent(Intent.ACTION_SEND);
                waIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                System.out.println("GroupTest1");
                waIntent.setType("text/txt");

                waIntent.putExtra(Intent.EXTRA_TEXT, "\u200E");   // a unicode space


                PackageInfo info = pm.getPackageInfo("com.whatsapp", PackageManager.GET_META_DATA);
                waIntent.putExtra("jid", groupAddress);
                waIntent.setPackage("com.whatsapp");

                //waIntent.putExtra(Intent.EXTRA_TEXT, "Rado");


                Intent chooserIntent = Intent.createChooser(waIntent, "Share with");
                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                App.getAppContext().startActivity(chooserIntent);

            } catch (PackageManager.NameNotFoundException e) {
                //error message

                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }*/


        } else {

            if (BroadcasterSettings.isShareInLoop) {
                sendData(groupAddress);
            } else {
                ArrayList<String> filesList = getFilesList();
                shareFilesToWhatsappWithoutDes(filesList, groupAddress);
            }

        }

    }

    private void sendData(String groupAddress) {

        Intent serviceIntent = new Intent(_context, FloatingViewService.class);
        serviceIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Bundle args = new Bundle();
        JSONArray urlJsonArray = new JSONArray(_intentUrlArray);
        args.putSerializable("UrlArray", (Serializable) urlJsonArray.toString());
        serviceIntent.putExtra("BUNDLE", args);
        serviceIntent.putExtra("WhatsappAddress", groupAddress);
        _context.startService(serviceIntent);


    }

    ArrayList<String> getFilesList() {
//        Toast.makeText(_context,"Without Description",Toast.LENGTH_SHORT).show();
        ArrayList<String> shareFilesList = new ArrayList<String>();

        for (int i = 0; i < _intentUrlArray.size(); i++) {
            JSONObject obj = _intentUrlArray.get(i);
            try {
                String filePath = obj.getString("path");
                if (!(filePath.trim().isEmpty())) {
                    shareFilesList.add(filePath);
                }
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, _context);
                e.printStackTrace();
            }
        }
        return shareFilesList;
//        shareFiles(shareFilesList);
    }


    public void shareFilesToWhatsappWithoutDes(ArrayList<String> list, String jid) {
        ArrayList<Uri> uris = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            File file = new File(list.get(i));
            Uri fileURI = FileProvider.getUriForFile(
                    _context,
                    _context
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);
        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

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
        _context.startActivity(Intent.createChooser(intent, "Sharing " + list.size() + " files.."));
    }

}




