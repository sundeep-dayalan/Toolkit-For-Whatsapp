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

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;


import com.bumptech.glide.Glide;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.AppController;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.AbstractDataProvider;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.DrawableUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.DraggableItemAdapter;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.DraggableItemState;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.ItemDraggableRange;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.RecyclerViewDragDropManager;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DraggableGrid.AbstractDraggableItemViewHolder;


//import com.h6ah4i.android.example.advrecyclerview.common.data.AbstractDataProvider;
//import com.h6ah4i.android.example.advrecyclerview.common.utils.DrawableUtils;
//import com.h6ah4i.android.widget.advrecyclerview.draggable.DraggableItemAdapter;
//import com.h6ah4i.android.widget.advrecyclerview.draggable.DraggableItemState;
//import com.h6ah4i.android.widget.advrecyclerview.draggable.ItemDraggableRange;
//import com.h6ah4i.android.widget.advrecyclerview.draggable.RecyclerViewDragDropManager;
//import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractDraggableItemViewHolder;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

class DraggableGridExampleAdapter
        extends RecyclerView.Adapter<DraggableGridExampleAdapter.MyViewHolder>
        implements DraggableItemAdapter<DraggableGridExampleAdapter.MyViewHolder> {
    private static final String TAG = "MyDraggableItemAdapter";
    private int mItemMoveMode = RecyclerViewDragDropManager.ITEM_MOVE_MODE_DEFAULT;

    private AbstractDataProvider mProvider;

    private OnGridClickListener mOnGridClickListener;

    private boolean select=false;

    ArrayList<Integer> mSelectedArray;

//    private static ArrayList<Boolean> selectedItemsArray=new ArrayList<Boolean>();



    public static class MyViewHolder extends AbstractDraggableItemViewHolder  {
        public RelativeLayout mContainer;
        public View mDragHandle;
        public TextView mCaption;
        public ImageView mImageView;
        public CheckBox selectCheckBox;
        public RelativeLayout mClickListener;

        OnGridClickListener onGridClickListener;
        public ArrayList<Integer> selectedArray=new ArrayList<>();



        public MyViewHolder(View v,OnGridClickListener onGridClickListener) {
            super(v);
            mContainer = v.findViewById(R.id.container);
            mDragHandle = v.findViewById(R.id.drag_handle);
            mCaption = v.findViewById(R.id.caption);
            selectCheckBox=v.findViewById(R.id.select_check_box);
            mImageView=v.findViewById(R.id.grid_image);
            mClickListener=v.findViewById(R.id.clickListener);
            this.onGridClickListener=onGridClickListener;

//            System.out.println("Inside myViewHolder");
//            this.selectedArray=selectedArray;

//            if(select){
//
//                selectCheckBox.setVisibility(View.VISIBLE);
//            }else{
//                selectCheckBox.setVisibility(View.GONE);
//            }
//
//            if(selectAll){
////                selectedArray.add(getAdapterPosition());
//                selectCheckBox.setChecked(true);
//                System.out.println("selected count:"+selectedArray.size());
//            }
//
//
////            System.out.println("selectedItemsArray"+selectedItemsArray.size());
//
////            mImageView.setOnClickListener(new View.OnClickListener() {
////                @Override
////                public void onClick(View view) {
//////                    System.out.println("Click received1");
////                    Toast.makeText(App.getAppContext(),"Hello"+getAdapterPosition(),Toast.LENGTH_SHORT).show();
////                }
////            });
////            v.setOnClickListener(this);
//            mClickListener.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    if(select){
//                        if(selectCheckBox.isChecked()){
//                            //remove from list
//                            selectedArray.remove(new Integer(getAdapterPosition()));
//                            selectCheckBox.setChecked(false);
//                        }else{
//                            //Add to list
//                            selectedArray.add(getAdapterPosition());
//                            selectCheckBox.setChecked(true);
//                        }
//                        onGridClickListener.onGridClick(getAdapterPosition());
//                        System.out.println("Hello12345678");
//                    }
//                }
//            });
        }
    }

    public DraggableGridExampleAdapter(AbstractDataProvider dataProvider,OnGridClickListener onGridClickListener) {
        mProvider = dataProvider;
        this.mOnGridClickListener=onGridClickListener;

        // DraggableItemAdapter requires stable ID, and also
        // have to implement the getItemId() method appropriately.
        setHasStableIds(true);
        mSelectedArray=new ArrayList<>();
    }

    public void setItemMoveMode(int itemMoveMode) {
        mItemMoveMode = itemMoveMode;
    }

    @Override
    public long getItemId(int position) {
        return mProvider.getItem(position).getId();
    }

    @Override
    public int getItemViewType(int position) {
        return mProvider.getItem(position).getViewType();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        final LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        final View v = inflater.inflate(R.layout.dg_list_grid_item, parent, false);
        return new MyViewHolder(v,mOnGridClickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        final AbstractDataProvider.Data item = mProvider.getItem(position);

        // set text
//        holder.mImageView.setImageURI(item.getImageUri());
        Glide.with(holder.mImageView.getContext())
                .load(item.getImageUri().getPath())
                //.override(900, 900)
                .centerCrop()
                .into(holder.mImageView);

        holder.mCaption.setText(item.getText());

        // set background resource (target view ID: container)
        final DraggableItemState dragState = holder.getDragState();

        System.out.println("Hello123"+position);

//        if(mSelectedArray.contains(position)){
//
//        }

//        holder.selectCheckBox.setButtonDrawable(R.drawable.audio);

        if(select){
            holder.selectCheckBox.setVisibility(View.VISIBLE);

            if(mSelectedArray.contains(position)){
                holder.selectCheckBox.setChecked(true);
            }else{
                holder.selectCheckBox.setChecked(false);
            }

        }else{
            holder.selectCheckBox.setVisibility(View.GONE);
        }


//        Start
//        mContainer = v.findViewById(R.id.container);
//        mDragHandle = v.findViewById(R.id.drag_handle);
////            mTextView = v.findViewById(android.R.id.text1);
//        selectCheckBox=v.findViewById(R.id.select_check_box);
//        mImageView=v.findViewById(R.id.grid_image);
//        mClickListener=v.findViewById(R.id.clickListener);
//        this.onGridClickListener=onGridClickListener;
//        System.out.println("Inside myViewHolder");
//            this.selectedArray=selectedArray;

//        if(select){
//
//            selectCheckBox.setVisibility(View.VISIBLE);
//        }else{
//            selectCheckBox.setVisibility(View.GONE);
//        }
//
//        if(selectAll){
////                selectedArray.add(getAdapterPosition());
//            selectCheckBox.setChecked(true);
//            System.out.println("selected count:"+selectedArray.size());
//        }


//            System.out.println("selectedItemsArray"+selectedItemsArray.size());

//            mImageView.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
////                    System.out.println("Click received1");
//                    Toast.makeText(App.getAppContext(),"Hello"+getAdapterPosition(),Toast.LENGTH_SHORT).show();
//                }
//            });
//            v.setOnClickListener(this);
        holder.mClickListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(select){
                    if(holder.selectCheckBox.isChecked()){
                        //remove from list
//
                        mSelectedArray.remove(new Integer(position));
                        holder.selectCheckBox.setChecked(false);
                        holder.onGridClickListener.sendSelectedArray(mSelectedArray);
                    }else{
                        //Add to list
                        mSelectedArray.add(position);
                        holder.selectCheckBox.setChecked(true);
                        holder.onGridClickListener.sendSelectedArray(mSelectedArray);
                    }
//                    holder.onGridClickListener.onGridClick(position);
//                    System.out.println("Hello12345678");
                }
            }
        });
//        End





//        if (dragState.isUpdated()) {
//            int bgResId;
//
//            if (dragState.isActive()) {
//                bgResId = R.drawable.bg_item_dragging_active_state;
//
//                // need to clear drawable state here to get correct appearance of the dragging item.
//                DrawableUtils.clearState(holder.mContainer.getForeground());
//            } else if (dragState.isDragging()) {
//                bgResId = R.drawable.bg_item_dragging_state;
//            } else {
//                bgResId = R.drawable.bg_item_normal_state;
//            }
//
//            holder.mContainer.setBackgroundResource(bgResId);
//        }
    }

    @Override
    public int getItemCount() {
        return mProvider.getCount();
    }

    @Override
    public void onMoveItem(int fromPosition, int toPosition) {
        Log.d(TAG, "onMoveItem(fromPosition = " + fromPosition + ", toPosition = " + toPosition + ")");

        if (mItemMoveMode == RecyclerViewDragDropManager.ITEM_MOVE_MODE_DEFAULT) {
            mProvider.moveItem(fromPosition, toPosition);
        } else {
            mProvider.swapItem(fromPosition, toPosition);
        }
    }

    @Override
    public boolean onCheckCanStartDrag(@NonNull MyViewHolder holder, int position, int x, int y) {
        return true;
    }

    @Override
    public ItemDraggableRange onGetItemDraggableRange(@NonNull MyViewHolder holder, int position) {
        // no drag-sortable range specified
        return null;
    }

    @Override
    public boolean onCheckCanDrop(int draggingPosition, int dropPosition) {
        return true;
    }

    @Override
    public void onItemDragStarted(int position) {
        notifyDataSetChanged();
    }

    @Override
    public void onItemDragFinished(int fromPosition, int toPosition, boolean result) {
        notifyDataSetChanged();
    }

//    @Override
//    public void onItemDragFinished(int a,int b,boolean res){
//
//    }


    public interface OnGridClickListener{
//        void onGridClick(int position);

        void sendSelectedArray(ArrayList<Integer> selectedArray);
    }

    public void setSelect(boolean value){
        select=value;
    }

//    public void setSelectedItemsArray(ArrayList<Boolean>)

    public void setSelectedArray(ArrayList<Integer> selectedArray){
        this.mSelectedArray=selectedArray;
    }



}
