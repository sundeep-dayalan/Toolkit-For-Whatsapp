/*
 *    Copyright (C) 2015 Haruki Hasegawa
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.DraggableGrid;

//import com.h6ah4i.android.widget.advrecyclerview.swipeable.RecyclerViewSwipeManager;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;

import androidx.annotation.AnyRes;
import androidx.annotation.NonNull;

import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcaster_JSON;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.Broadcaster_Slider_Adapter;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class ExampleDataProvider extends AbstractDataProvider {
    private List<ConcreteData> mData;
    private ConcreteData mLastRemovedData;
    private int mLastRemovedPosition = -1;
    public ArrayList<JSONObject> sourceJsonArray = new ArrayList<>();
    String mBroadcastId;
    public static int itemsCount = 0;

    public static JSONObject wholeBroadcasterData = new JSONObject();

    public ExampleDataProvider(String broadcastId) {

        mData = new LinkedList<>();
        System.out.println("Broadcast Id:" + broadcastId);
        mBroadcastId = broadcastId;


//        GetDataFromJson getDataFromJson=new GetDataFromJson();
//        getDataFromJson.execute();

        try {
            wholeBroadcasterData = Broadcaster_JSON.getBroadcastDetailsObject(mBroadcastId);  //also used in backupBTM Fragment

            JSONArray arr = new JSONArray();
            arr = wholeBroadcasterData.getJSONArray("localFilePaths");

            if (arr != null) {
                int jsonArrayLength = arr.length();
                for (int i = 0; i < jsonArrayLength; i++) {
                    sourceJsonArray.add((JSONObject) arr.get(i));
                }
            }

            itemsCount = sourceJsonArray.size();
            // sourceJsonArray = Broadcaster_JSON.getLocalFilesDetailsArrayList(mBroadcastId);
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
            e.printStackTrace();
        }


        setSourceJsonArrayToList();

    }

    private class GetDataFromJson extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


        }

        @Override
        protected Long doInBackground(String... paths) {

            try {
                wholeBroadcasterData = Broadcaster_JSON.getBroadcastDetailsObject(mBroadcastId);

                JSONArray arr = new JSONArray();
                arr = wholeBroadcasterData.getJSONArray("localFilePaths");

                if (arr != null) {
                    int jsonArrayLength = arr.length();
                    for (int i = 0; i < jsonArrayLength; i++) {
                        sourceJsonArray.add((JSONObject) arr.get(i));
                    }
                }
                // sourceJsonArray = Broadcaster_JSON.getLocalFilesDetailsArrayList(mBroadcastId);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            setSourceJsonArrayToList();


            System.out.println("POPULATED");
        }
    }

    @Override
    public int getCount() {
        return mData.size();
    }

    @Override
    public Data getItem(int index) {
        if (index < 0 || index >= getCount()) {
            throw new IndexOutOfBoundsException("index = " + index);
        }

        return mData.get(index);
    }

    @Override
    public int undoLastRemoval() {
        if (mLastRemovedData != null) {
            int insertedPosition;
            if (mLastRemovedPosition >= 0 && mLastRemovedPosition < mData.size()) {
                insertedPosition = mLastRemovedPosition;
            } else {
                insertedPosition = mData.size();
            }

            mData.add(insertedPosition, mLastRemovedData);

            mLastRemovedData = null;
            mLastRemovedPosition = -1;

            return insertedPosition;
        } else {
            return -1;
        }
    }

    @Override
    public ArrayList<JSONObject> getSourceJsonArray() {
        return this.sourceJsonArray;
    }

    @Override
    public void setSourceJsonArray(ArrayList<JSONObject> sourceJsonArray) {
        this.sourceJsonArray = sourceJsonArray;
//        setSourceJsonArrayToList();
    }

    @Override
    public void moveItem(int fromPosition, int toPosition) {
        if (fromPosition == toPosition) {
            return;
        }

        final ConcreteData item = mData.remove(fromPosition);
        System.out.println("Inside move");
        mData.add(toPosition, item);
        mLastRemovedPosition = -1;

        JSONObject object = sourceJsonArray.remove(fromPosition);
        sourceJsonArray.add(toPosition, object);
//            sourceJsonArray.put(toPosition,object);
    }

    @Override
    public void swapItem(int fromPosition, int toPosition) {
        if (fromPosition == toPosition) {
            return;
        }

        System.out.println("Inside swap");
//        Collections.swap(sourceJsonArray,toPosition,fromPosition);
//        try {
//            JSONObject object=(JSONObject)sourceJsonArray.get(fromPosition);
//            sourceJsonArray.put(fromPosition,sourceJsonArray.get(toPosition));
//            sourceJsonArray.put(toPosition,object);
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
        Collections.swap(mData, toPosition, fromPosition);
        mLastRemovedPosition = -1;
    }

    @Override
    public void removeItem(int position) {
        //noinspection UnnecessaryLocalVariable
        final ConcreteData removedItem = mData.remove(position);

        mLastRemovedData = removedItem;
        mLastRemovedPosition = position;
    }

    public static final class ConcreteData extends Data {

        private final Uri mUri;
        @NonNull
        private final String mCaption;
        private boolean mPinned;
        private final int mId;

        ConcreteData(Uri uri, String caption, int id) {
            mUri = uri;
            mCaption = caption;
            mId = id;
        }

        private static String makeText(long id, String text) {
            return String.valueOf(id) + " - " + text;
        }

        @Override
        public boolean isSectionHeader() {
            return false;
        }

        @Override
        public int getViewType() {
            return 0;
        }

        @Override
        public int getId() {
            return mId;
        }

        @NonNull
        @Override
        public String toString() {
            return "Hello";
        }

        @Override
        public String getText() {
            return mCaption;
        }

        @Override
        public boolean isPinned() {
            return mPinned;
        }

        @Override
        public void setPinned(boolean pinned) {
            mPinned = pinned;
        }

        @Override
        public Uri getImageUri() {
            return mUri;
        }
    }

    void initJsonArray() {
        JSONArray array = new JSONArray();
        File sdCard = Environment.getExternalStorageDirectory();
        String rootFolder = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Pictures";
//        File sdCard = new File(rootFolder);
        File parDir = new File(sdCard, "Pictures");
//        File dir=new File(parDir,"Screenshots");
        int i = 0;
        for (File f : parDir.listFiles()) {
            if (f.isFile()) {
//                Uri uri;
                String caption = "Index" + i;
                String name = f.getName();
                String filePath = rootFolder + "/" + name;
//                System.out.println("Corrupt:"+filePath);
//                uri=Uri.fromFile(new File(filePath));
//                mData.add(new ConcreteData(uri,caption,i));
                JSONObject object = new JSONObject();
                try {
                    object.put("path", filePath);
                    object.put("caption", caption);
                    array.put(object);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                i++;
            }
            // do whatever you want with filename
        }
//        sourceJsonArray=array;
    }

    public Uri getImageUri(Bitmap src, Bitmap.CompressFormat format, int quality) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        src.compress(format, quality, os);

        String path = MediaStore.Images.Media.insertImage(App.getAppContext().getContentResolver(), src, "title", null);
        return Uri.parse(path);
    }

    void setSourceJsonArrayToList() {

        mData.clear();
        if (sourceJsonArray != null) {
            for (int i = 0; i < sourceJsonArray.size(); i++) {
//            String filePath= null;

                System.out.println("Inside For loop123");
                String mimeType = new String();
                Uri uri = null;
                String caption = new String();
                String filePath = new String();
                boolean isTextMessage = false;

                try {
                    //System.out.println("Inside try 1");
                    JSONObject object = sourceJsonArray.get(i);
                    filePath = (String) object.get("path");
                    caption = (String) object.get("caption");
                    //System.out.println("Inside try 2");

                    //new code snippet TEXT MESSAGE INTEGRATION


                    if (TextUtils.isEmpty(filePath.trim())) {

                        //uri= Uri.parse("android.resource://" + App.getAppContext().getPackageName() + "/" + R.drawable.message_icon);
                        uri = Uri.fromFile(new File(Constants.BROADCASTER_MESSAGE_ICON_FILE_PATH));
                        isTextMessage = true;


                    } else {
                        uri = Uri.fromFile(new File(filePath));
                    }

                    //new code snippet TEXT MESSAGE INTEGRATION


                    // System.out.println("Inside try 3:"+uri);
                    mimeType = Broadcaster_Slider_Adapter.getMimeType(App.getAppContext(), uri);

//                    if(isTextMessage){
//                        mimeType="jpg";
//                    }
                    //System.out.println("Inside try 4"+mimeType);
                } catch (JSONException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }


                if (mimeType.equals("jpg") || mimeType.equals("jpeg") || mimeType.equals("gif") ||
                        mimeType.equals("png") || mimeType.equals("webp")) {
                    // System.out.println("Inside jpg");
                    //do nothing
//                        caption+=filePath.substring(filePath.lastIndexOf("/")+1);
                } else if (mimeType.equals("mp4") || mimeType.equals("3gp") || mimeType.equals("3gpp") || mimeType.equals("wmv")) {
                    // System.out.println("Inside mp4");
//                        caption+=filePath.substring(filePath.lastIndexOf("/")+1);

                }

//                    else if(mimeType.equals("wmv")){
//                        System.out.println("Inside wmv");
////                        caption+=filePath.substring(filePath.lastIndexOf("/")+1);
//                    }

                else if (mimeType.equalsIgnoreCase("zip")) {
                    //  System.out.println("Inside zip");
//                        uri=Uri.parse("res:///" + R.drawable.zip);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.zip);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("txt")) {
                    // System.out.println("Inside zip");
//                        uri=Uri.parse("res:///" + R.drawable.txt);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.txt);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("pdf")) {
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.pdf);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("apk")) {
                    // System.out.println("Inside apk");
//                        uri=Uri.parse("res:///" + R.drawable.apk);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.apk);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("ppt") || mimeType.equalsIgnoreCase("pptx")) {
                    //System.out.println("Inside ppt");
//                        uri=Uri.parse("res:///" + R.drawable.ppt);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.ppt);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("docx") || mimeType.equalsIgnoreCase("doc")) {
                    //  System.out.println("Inside doc");
//                        uri=Uri.parse("res:///" + R.drawable.doc);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.doc);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("xls") || mimeType.equalsIgnoreCase("xlsx") || mimeType.equalsIgnoreCase("xlw") || mimeType.equalsIgnoreCase("csv")) {
                    // System.out.println("Inside xls");
//                        uri=Uri.parse("res:///" + R.drawable.xls);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.xls);
                    caption = getFileName(filePath);

                } else if (mimeType.equalsIgnoreCase("mp3") || mimeType.equalsIgnoreCase("m4a") || mimeType.equalsIgnoreCase("aac") || mimeType.equalsIgnoreCase("amr")) {
                    // System.out.println("Inside mp3");
//                        uri=Uri.parse("res:///" + R.drawable.audio);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.audio);
                    caption = getFileName(filePath);

                } else {
                    // System.out.println("Inside unknown");
//                        uri=Uri.parse("res:///" + R.drawable.unknown_big);
                    caption = getFileName(filePath);
                    uri = getUriToDrawable(App.getAppContext(), R.drawable.unknown_big);

                }


                // System.out.println("Uri:"+uri);
                mData.add(new ConcreteData(uri, caption, i));

            }
        }

    }

    String getFileName(String path) {

        String name = "";

        try {
            String arr[] = path.split("/");
            name = arr[arr.length - 1];
        } catch (Exception e) {
            e.printStackTrace();
        }


        return name;
    }

    @Override
    public void deleteButtonClicked() {
//        System.out.println("deleteSize:"+sourceJsonArray.size());
        Broadcaster_JSON.deleteBroadcasterFiles(mBroadcastId, sourceJsonArray);
    }


    public static final Uri getUriToDrawable(@NonNull Context context,
                                             @AnyRes int drawableId) {
        Uri imageUri = Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE +
                "://" + context.getResources().getResourcePackageName(drawableId)
                + '/' + context.getResources().getResourceTypeName(drawableId)
                + '/' + context.getResources().getResourceEntryName(drawableId));
        return imageUri;
    }

}
