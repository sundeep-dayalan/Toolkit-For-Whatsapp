package com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;


import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cradoapps.toolkit_for_whatsapp.Addons.StickerGenerator.utils.StickerGenerator_JSON;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.cradoapps.whatsapp_toolkit.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static android.app.Activity.RESULT_OK;


public class Create_New_Sticker_MODAL_FRAGMENT extends BottomSheetDialogFragment {

    public static String PACK_NAME = "";
    public static String CREATOR_NAME = "";
    LinearLayout root_LL;
    TextView error_CreatorName, error_PackName, head_TV;
    EditText packName, creatorName;
    Typeface customFont_B, customFont_L;
    private static final int PICK_REQUEST = 53;
    public static ArrayList<String> availableStickerPacks = new ArrayList<>();
    //    public static String FILE_LOCATION=Environment.getExternalStorageDirectory()+"/Rado/.temp/StickerData/";
    public static String FILE_LOCATION = Constants.STICKERS_DATABASE_FILE_LOCATION;
    Context context;
    Button btnCreate;


    public Create_New_Sticker_MODAL_FRAGMENT() {
        // Required empty public constructor
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        // Toast.makeText(getContext(),"Closed",Toast.LENGTH_SHORT).show();
        // StickerPackListActivity.create_pack_btn.setVisibility(View.VISIBLE);
        ((StickerPackListActivity) context).create_pack_btn.setVisibility(View.VISIBLE);
        packName.setText("");
        creatorName.setText("");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.sg_createnew_bottom_sheet, container, false);

        View layoutOutView = v;
        context = getContext();
        root_LL = v.findViewById(R.id.root_LL);
        //v.setAlpha(0);

        customFont_B = Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_L = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        head_TV = v.findViewById(R.id.head_TV);
        head_TV.setTypeface(customFont_B);
        packName = v.findViewById(R.id.pack_Name_ET);
        creatorName = v.findViewById(R.id.creator_Name_ET);
        String defaultAuthor = "by " + Constants.COMPANY_NAME;
        creatorName.setText(defaultAuthor);
        packName.setTypeface(customFont_L);
        creatorName.setTypeface(customFont_L);

//        AsyncTask_getPackNames asyncTask=new AsyncTask_getPackNames();
//        asyncTask.execute();


        btnCreate = v.findViewById(R.id.btn_create);
        btnCreate.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("IntentReset")
            @Override
            public void onClick(View v) {
                //  startActivity(new Intent(getActivity(),YourActivity.class));
                if (valid_PackName(layoutOutView) && valid_CreatorName(layoutOutView)) {
                    PACK_NAME = packName.getText().toString().trim();
                    CREATOR_NAME = creatorName.getText().toString().trim();
                    btnCreate.setVisibility(View.GONE);
                    //Toast.makeText(getContext(),"Done",Toast.LENGTH_SHORT).show();
//                    Intent intent = new Intent();
//                    intent.setType("image/*");
//                    intent.setAction(Intent.ACTION_GET_CONTENT);
//                    startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_REQUEST);

                    Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    i.setType("image/*");
                    // i.putExtra("crop", "true");
                    startActivityForResult(i, PICK_REQUEST);
                }
            }
        });
        return v;
    }

    private boolean valid_PackName(View v) {
        boolean result = false;
        error_PackName = v.findViewById(R.id.error_PackName);

        Pattern pattern = Pattern.compile("[a-zA-Z0-9 ]*");

        String packName_str = packName.getText().toString();
        String creatorName_str = creatorName.getText().toString();
        Matcher packNameMatcher = pattern.matcher(packName_str);
        Matcher creatorNameMatcher = pattern.matcher(creatorName_str);

        if (TextUtils.isEmpty(packName_str)) {
            error_PackName.setVisibility(View.VISIBLE);
            error_PackName.setText("Pack Name could not be empty");
            result = false;
        } else if (!packNameMatcher.matches()) {
            error_PackName.setVisibility(View.VISIBLE);
            error_PackName.setText("Invalid Pack Name");
            result = false;
        } else {
            error_PackName.setVisibility(View.INVISIBLE);
            result = true;
        }
        return result;
    }

    private boolean valid_CreatorName(View v) {
        boolean result = false;
        error_CreatorName = v.findViewById(R.id.error_CreatorName);

        Pattern pattern = Pattern.compile("[a-zA-Z0-9 ]*");

        String packName_str = packName.getText().toString();
        String creatorName_str = creatorName.getText().toString();
        Matcher packNameMatcher = pattern.matcher(packName_str);
        Matcher creatorNameMatcher = pattern.matcher(creatorName_str);

        if (TextUtils.isEmpty(creatorName_str)) {
            error_CreatorName.setVisibility(View.VISIBLE);
            error_CreatorName.setText("Creator Name could not be empty");
            result = false;
        } else if (!creatorNameMatcher.matches()) {
            error_CreatorName.setVisibility(View.VISIBLE);
            error_CreatorName.setText("Invalid Creator Name");
            result = false;
        } else {
            error_CreatorName.setVisibility(View.INVISIBLE);
            result = true;
        }
        return result;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d("CALLED", "result code " + requestCode);
        if (resultCode == RESULT_OK) {

            Log.d("IMAGE_PICK_SUCCESS", "result");
            btnCreate.setVisibility(View.VISIBLE);
            switch (requestCode) {
                case PICK_REQUEST:

//                    Bundle bundle = data.getExtras();
//                    Bitmap photo = null;
//                    if (bundle != null) {
//                        photo = bundle.getParcelable("data");
//                    }

                    Uri uri = data.getData();
                    Intent in = new Intent(getContext(), EditMode.class);   //took from photo editor
                    //in.putExtra("URI", getImageUri(getContext(),photo).toString());
                    //   in.setData(getImageUri(getContext(),photo));
                    in.setData(uri);
                    startActivity(in);
                    Log.d("IMAGE_SET_SUCCESS", "success");
                    break;
            }
        } else {
            Log.d("IMAGE_PICK_FAILURE", "result");
            btnCreate.setVisibility(View.VISIBLE);
        }
    }

    public static class AsyncTask_getPackNames extends AsyncTask<String, String, JSONObject> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected JSONObject doInBackground(String... paths) {

            JSONObject obj = null;
            try {
                System.out.println("EXECUTING :" + StickerGenerator_JSON.getJsonFile_Availability());
//
                //     StickerGenerator_JSON.createJsonFile("pack1","PACK1","SUNNY","1","file.png");
                //   StickerGenerator_JSON.updateImageVersion("pack1");
                // obj=new JSONObject(loadJSONFromAsset());
                //      StickerGenerator_JSON.addStickerPack("pack2","PACK2","RAT","1","smile.png");

                //   StickerGenerator_JSON.deleteStickerPack("pack2");
                // System.out.println("DELETE STATUS :"+StickerGenerator_JSON.deleteSticker("pack1","file8.png"));
                // System.out.println("ADD STATUS :"+StickerGenerator_JSON.addSticker("pack1","file80.png"));

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
                System.out.println("ERROR :" + "error in fetching file data");
            }
            return obj;
        }

        @Override
        protected void onPostExecute(JSONObject resultObj) {
            super.onPostExecute(resultObj);

            try {
                //  availableStickerPacks=getAvailableStickerPacks(resultObj);
                //  System.out.println("DATA :"+availableStickerPacks);
                //  System.out.println("DONE :");
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }

        }
    }

    public static ArrayList<String> getAvailableStickerPacks(JSONObject resultObj) throws JSONException {
        ArrayList<String> availableStickerPacks = new ArrayList<>();

        int available_Packs_Count = resultObj.getJSONArray("sticker_packs").length();
        JSONArray Packs_arr_obj = resultObj.getJSONArray("sticker_packs");
        System.out.println("OBJ :" + resultObj.toString());
        for (int i = 0; i < available_Packs_Count; i++) {
            JSONObject arr = Packs_arr_obj.getJSONObject(i);
            availableStickerPacks.add(arr.getString("image_data_version"));

        }

        return availableStickerPacks;
    }


    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.PNG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    public static String loadJSONFromAsset() {
        String json = null;
        File file = new File(FILE_LOCATION + "contents.json");
        try {
            InputStream contentsInputStream = new FileInputStream(file);
            InputStream is = contentsInputStream;
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, App.getAppContext());
            ex.printStackTrace();
            return null;
        }
        return json;
    }


}
