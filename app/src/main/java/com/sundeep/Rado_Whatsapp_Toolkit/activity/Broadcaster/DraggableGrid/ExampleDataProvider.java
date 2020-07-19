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

package com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid;

//import com.h6ah4i.android.widget.advrecyclerview.swipeable.RecyclerViewSwipeManager;

import android.net.Uri;
import android.os.Environment;

import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_JSON;

import org.apache.commons.lang.ArrayUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import androidx.annotation.NonNull;

public class ExampleDataProvider extends AbstractDataProvider {
    private List<ConcreteData> mData;
    private ConcreteData mLastRemovedData;
    private int mLastRemovedPosition = -1;
    ArrayList<JSONObject> sourceJsonArray;
    String mBroadcastId;

    public ExampleDataProvider(String broadcastId) {

        mData = new LinkedList<>();
        System.out.println("Broadcast Id:"+broadcastId);
        mBroadcastId=broadcastId;
//        initJsonArray();
        Broadcaster_JSON.writeDummyData();
//        setSourceJsonArrayToList();
        try {
            sourceJsonArray=Broadcaster_JSON.getLocalFilesDetailsObject(mBroadcastId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

//        sourceJsonArray.;
//        ArrayUtils.toObject(sourceJsonArray);
        setSourceJsonArrayToList();

//
//        File sdCard = Environment.getExternalStorageDirectory();
//
//
//        String rootFolder=Environment.getExternalStorageDirectory().getAbsolutePath()+"/Pictures/Screenshots";
////        File sdCard = new File(rootFolder);
//        File parDir = new File(sdCard, "Pictures");
//        File dir=new File(parDir,"Screenshots");
//        int i=0;
//        for (File f : dir.listFiles()) {
//            if (f.isFile()) {
//                Uri uri;
//                String caption="This is beautiful";
//                String name = f.getName();
//                String filePath =rootFolder+"/"+name;
//                System.out.println("Corrupt:"+filePath);
//                uri=Uri.fromFile(new File(filePath));
//                mData.add(new ConcreteData(uri,caption,i));
//                i++;
//            }
//            // do whatever you want with filename
//        }
//        System.out.println("Printing i:"+i);
//
//
//        for (int i = 0; i < 100; i++)  {
//        Uri uri;
//        String caption="This is beautiful";
//        int buffer=6*i;
//        String filePath= Environment.getExternalStorageDirectory()+"/Pictures/1591813045841.jpg";
//        uri=Uri.fromFile(new File(filePath));
//        mData.add(new ConcreteData(uri,caption,6*i+1));
//
//        filePath= Environment.getExternalStorageDirectory()+"/Pictures/4.jpg";
//        uri=Uri.fromFile(new File(filePath));
//        mData.add(new ConcreteData(uri,caption,6*i+2));
//
//        filePath= Environment.getExternalStorageDirectory()+"/Pictures/abc.png";
//        uri=Uri.fromFile(new File(filePath));
//        mData.add(new ConcreteData(uri,caption,6*i+3));
//
//        filePath= Environment.getExternalStorageDirectory()+"/Pictures/1.jpg";
//        uri=Uri.fromFile(new File(filePath));
//        mData.add(new ConcreteData(uri,caption,6*i+4));
//
//        filePath= Environment.getExternalStorageDirectory()+"/Pictures/2.jpg";
//        uri=Uri.fromFile(new File(filePath));
//        mData.add(new ConcreteData(uri,caption,6*i+5));
//
//        filePath= Environment.getExternalStorageDirectory()+"/Pictures/3.jpg";
//        uri=Uri.fromFile(new File(filePath));
//        mData.add(new ConcreteData(uri,caption,6*i+6));

//        }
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
    public void setSourceJsonArray(ArrayList<JSONObject> sourceJsonArray){
        this.sourceJsonArray=sourceJsonArray;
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

            JSONObject object=sourceJsonArray.remove(fromPosition);
            sourceJsonArray.add(toPosition,object);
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

        ConcreteData(Uri uri,String caption,int id) {
            mUri = uri;
            mCaption = caption;
            mId=id;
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
        public Uri getImageUri(){
            return mUri;
        }
    }

    void initJsonArray(){
        JSONArray array=new JSONArray();
        File sdCard = Environment.getExternalStorageDirectory();
        String rootFolder=Environment.getExternalStorageDirectory().getAbsolutePath()+"/Pictures";
//        File sdCard = new File(rootFolder);
        File parDir = new File(sdCard, "Pictures");
//        File dir=new File(parDir,"Screenshots");
        int i=0;
        for (File f : parDir.listFiles()) {
            if (f.isFile()) {
//                Uri uri;
                String caption="Index"+i;
                String name = f.getName();
                String filePath =rootFolder+"/"+name;
//                System.out.println("Corrupt:"+filePath);
//                uri=Uri.fromFile(new File(filePath));
//                mData.add(new ConcreteData(uri,caption,i));
                JSONObject object=new JSONObject();
                try {
                    object.put("path",filePath);
                    object.put("caption",caption);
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

    void setSourceJsonArrayToList(){
        mData.clear();
        if(sourceJsonArray!=null){
            for(int i=0;i<sourceJsonArray.size();i++){
//            String filePath= null;
                try {
                    JSONObject object=sourceJsonArray.get(i);
                    String filePath = (String)object.get("path");
                    String caption=(String)object.get("caption");
                    Uri uri=Uri.fromFile(new File(filePath));
                    mData.add(new ConcreteData(uri,caption,i));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    @Override
    public void deleteButtonClicked(){
        Broadcaster_JSON.deleteBroadcasterFiles(mBroadcastId,sourceJsonArray);
    }

}
