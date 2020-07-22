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

import android.graphics.drawable.NinePatchDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

//import com.h6ah4i.android.example.advrecyclerview.R;
//
//import com.h6ah4i.android.example.advrecyclerview.common.data.AbstractDataProvider;
//import com.h6ah4i.android.widget.advrecyclerview.animator.DraggableItemAnimator;
//import com.h6ah4i.android.widget.advrecyclerview.animator.GeneralItemAnimator;
//import com.h6ah4i.android.widget.advrecyclerview.decoration.ItemShadowDecorator;
//import com.h6ah4i.android.widget.advrecyclerview.draggable.RecyclerViewDragDropManager;
//import com.h6ah4i.android.widget.advrecyclerview.utils.WrapperAdapterUtils;

public class DraggableGridExampleFragment extends Fragment implements DraggableGridExampleAdapter.OnGridClickListener {
    private RecyclerView mRecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private DraggableGridExampleAdapter mAdapter;
    private RecyclerView.Adapter mWrappedAdapter;
    private RecyclerViewDragDropManager mRecyclerViewDragDropManager;
    private ArrayList<Integer> selectedArray=new ArrayList<>();


    TextView prevScreenBtn;
    TextView headerText;
    Button selectBtn;
    Button selectAllBtn;
    Button deselectAllBtn;
    TextView selectedCountTv;
    Button cancelBtn;
    RelativeLayout deleteShareLayout;
    Button shareBtn;
    Button deleteBtn;





    public DraggableGridExampleFragment() {
        super();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dg_fragment_recycler_list_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initView();

        //noinspection ConstantConditions
        mRecyclerView = getView().findViewById(R.id.recycler_view);
        mLayoutManager = new GridLayoutManager(requireContext(), 3, RecyclerView.VERTICAL, false);

        // drag & drop manager
        mRecyclerViewDragDropManager = new RecyclerViewDragDropManager();
        mRecyclerViewDragDropManager.setDraggingItemShadowDrawable(
                (NinePatchDrawable) ContextCompat.getDrawable(requireContext(), R.drawable.material_shadow_z3));
        // Start dragging after long press
        mRecyclerViewDragDropManager.setInitiateOnLongPress(true);
        mRecyclerViewDragDropManager.setInitiateOnMove(false);
        mRecyclerViewDragDropManager.setLongPressTimeout(750);

        // setup dragging item effects (NOTE: DraggableItemAnimator is required)
        mRecyclerViewDragDropManager.setDragStartItemAnimationDuration(250);
        mRecyclerViewDragDropManager.setDraggingItemAlpha(0.8f);
        mRecyclerViewDragDropManager.setDraggingItemScale(1.3f);
        mRecyclerViewDragDropManager.setDraggingItemRotation(15.0f);

        //adapter
        final DraggableGridExampleAdapter myItemAdapter = new DraggableGridExampleAdapter(getDataProvider(),this);
        mAdapter = myItemAdapter;


        System.out.println(getDataProvider().getCount());

        mWrappedAdapter = mRecyclerViewDragDropManager.createWrappedAdapter(myItemAdapter);      // wrap for dragging

        GeneralItemAnimator animator = new DraggableItemAnimator(); // DraggableItemAnimator is required to make item animations properly.

        mRecyclerView.setLayoutManager(mLayoutManager);
        mRecyclerView.setAdapter(mWrappedAdapter);  // requires *wrapped* adapter
        mRecyclerView.setItemAnimator(animator);

        // additional decorations
        //noinspection StatementWithEmptyBody
        if (supportsViewElevation()) {
            // Lollipop or later has native drop shadow feature. ItemShadowDecorator is not required.
        } else {
            mRecyclerView.addItemDecoration(new ItemShadowDecorator((NinePatchDrawable) ContextCompat.getDrawable(requireContext(), R.drawable.material_shadow_z1)));
        }

        mRecyclerViewDragDropManager.attachRecyclerView(mRecyclerView);

        // for debugging
//        animator.setDebug(true);
//        animator.setMoveDuration(2000);
    }

    @Override
    public void onPause() {
        mRecyclerViewDragDropManager.cancelDrag();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        if (mRecyclerViewDragDropManager != null) {
            mRecyclerViewDragDropManager.release();
            mRecyclerViewDragDropManager = null;
        }

        if (mRecyclerView != null) {
            mRecyclerView.setItemAnimator(null);
            mRecyclerView.setAdapter(null);
            mRecyclerView = null;
        }

        if (mWrappedAdapter != null) {
            WrapperAdapterUtils.releaseAll(mWrappedAdapter);
            mWrappedAdapter = null;
        }
        mAdapter = null;
        mLayoutManager = null;

        super.onDestroyView();
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.dg_menu_drag_grid, menu);



        // setting up the item move mode selection switch
        MenuItem menuSwitchItem = menu.findItem(R.id.menu_switch_swap_mode);
        CompoundButton actionView = menuSwitchItem.getActionView().findViewById(R.id.switch_view);

        actionView.setOnCheckedChangeListener((buttonView, isChecked) -> updateItemMoveMode(isChecked));
    }

    private void updateItemMoveMode(boolean swapMode) {
        int mode = (swapMode)
                ? RecyclerViewDragDropManager.ITEM_MOVE_MODE_SWAP
                : RecyclerViewDragDropManager.ITEM_MOVE_MODE_DEFAULT;

        mRecyclerViewDragDropManager.setItemMoveMode(mode);
        mAdapter.setItemMoveMode(mode);

        Snackbar.make(getView(), "Item move mode: " + (swapMode ? "SWAP" : "DEFAULT"), Snackbar.LENGTH_SHORT).show();
    }

    private boolean supportsViewElevation() {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP);
    }

    public AbstractDataProvider getDataProvider() {
        return ((Broadcaster_ViewFiles) getActivity()).getDataProvider();
    }

//    @Override
//    public void onGridClick(int position) {
//        System.out.println("Position clicked:"+position);
//        Toast.makeText(getContext(), "TOAST:"+position, Toast.LENGTH_SHORT).show();
//    }

    @Override
    public void sendSelectedArray(ArrayList<Integer> selectedArray) {
        this.selectedArray=selectedArray;
        selectedCountTv.setText(selectedArray.size()+" Selected");
    }


    void initView(){
        prevScreenBtn=(TextView) getView().findViewById(R.id.back);
        headerText=(TextView)getView().findViewById(R.id.header_text);
        selectBtn=(Button)getView().findViewById(R.id.select_btn);
        selectAllBtn=(Button)getView().findViewById(R.id.select_all_btn);
        deselectAllBtn=(Button)getView().findViewById(R.id.deselect_all_btn);
        selectedCountTv=(TextView) getView().findViewById(R.id.selected_count_text);
        cancelBtn=(Button)getView().findViewById(R.id.cancel_btn);
        deleteShareLayout=(RelativeLayout)getView().findViewById(R.id.select_toolbox);
        shareBtn=(Button)getView().findViewById(R.id.share_btn);
        deleteBtn=(Button)getView().findViewById(R.id.delete_btn);

        prevScreenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(App.getAppContext(),"Prev button clicked",Toast.LENGTH_SHORT).show();
                getDataProvider().deleteButtonClicked();
            }
        });

        selectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectButtonAction();
            }
        });

        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cancelButtonAction();
            }
        });

        selectAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectAllButtonAction();
            }
        });

        deselectAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                deselectAllButtonAction();
            }
        });

        shareBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(selectedArray.size()>0){
                ArrayList<JSONObject> sourceArray=getDataProvider().getSourceJsonArray();
                ArrayList<JSONObject> shareArray=new ArrayList<JSONObject>();
                    for(int i=0;i<selectedArray.size();i++){
//                        AbstractDataProvider.Data data=getDataProvider().getItem(selectedArray.get(i));
//                        String path= null;
//                        try {
//                            path = (String)((JSONObject)(getDataProvider().getSourceJsonArray().get(selectedArray.get(i)))).get("path");
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                        System.out.println("DataId:"+data.getId()+"  "+data.getImageUri()+"  "+path);
                        shareArray.add(sourceArray.get(i));
                        getDataProvider().deleteButtonClicked();
                    }

//                    Toast.makeText(getContext(),""+data.getId(),Toast.LENGTH_SHORT).show();
                }else{
                    Toast.makeText(getContext(),"Nothing to share, Select atleast one item to share",Toast.LENGTH_SHORT).show();
                }
            }
        });

        deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println("Before sort:"+selectedArray);
                deleteButtonAction();
                getDataProvider().deleteButtonClicked();
            }
        });
    }

    void selectButtonAction(){
        prevScreenBtn.setVisibility(View.GONE);
        headerText.setVisibility(View.GONE);
        selectBtn.setVisibility(View.GONE);
        selectAllBtn.setVisibility(View.VISIBLE);
        deselectAllBtn.setVisibility(View.GONE);
        selectedCountTv.setVisibility(View.VISIBLE);
        cancelBtn.setVisibility(View.VISIBLE);
        deleteShareLayout.setVisibility(View.VISIBLE);

        mRecyclerViewDragDropManager.setInitiateOnLongPress(false);
        mAdapter.setSelect(true);
//        mRecyclerView.setAdapter(mWrappedAdapter);
        mWrappedAdapter.notifyDataSetChanged();
    }

    void cancelButtonAction(){
        prevScreenBtn.setVisibility(View.VISIBLE);
        headerText.setVisibility(View.VISIBLE);
        selectBtn.setVisibility(View.VISIBLE);
        selectAllBtn.setVisibility(View.GONE);
        deselectAllBtn.setVisibility(View.GONE);
        selectedCountTv.setVisibility(View.GONE);
        cancelBtn.setVisibility(View.GONE);
        deleteShareLayout.setVisibility(View.GONE);

        mRecyclerViewDragDropManager.setInitiateOnLongPress(true);
        mAdapter.setSelect(false);
        clearSelectedArray();
        mWrappedAdapter.notifyDataSetChanged();
//        mRecyclerView.setAdapter(mWrappedAdapter);
    }

    void selectAllButtonAction(){
        fillSelectedArray();
        selectAllBtn.setVisibility(View.GONE);
        deselectAllBtn.setVisibility(View.VISIBLE);

//        mRecyclerView.setAdapter(mWrappedAdapter);
        mWrappedAdapter.notifyDataSetChanged();
    }

    void deselectAllButtonAction(){
        clearSelectedArray();
        selectAllBtn.setVisibility(View.VISIBLE);
        deselectAllBtn.setVisibility(View.GONE);
//        mRecyclerView.setAdapter(mWrappedAdapter);
        mWrappedAdapter.notifyDataSetChanged();
    }

    void fillSelectedArray(){
        selectedArray.clear();
        int count=mAdapter.getItemCount();
        System.out.println("count:"+count);
        for(int i=0;i<count;i++){
            selectedArray.add(i);
        }
        mAdapter.setSelectedArray(selectedArray);
        selectedCountTv.setText(selectedArray.size()+" Selected");
    }

    void clearSelectedArray(){
        selectedArray.clear();
        mAdapter.setSelectedArray(selectedArray);
        selectedCountTv.setText(selectedArray.size()+" Selected");
    }


    void deleteButtonAction(){
//        ArrayList<Integer> jsonPositionArray=new ArrayList();
//        for(int i=0;i<selectedArray.size();i++){
//            AbstractDataProvider.Data data=getDataProvider().getItem(selectedArray.get(i));
//            jsonPositionArray.add(data.getId());
//        }
//        Comparator c = Collections.reverseOrder();
//        Collections.sort(jsonPositionArray,c);
//        System.out.println("Sorted array:"+jsonPositionArray);
//        JSONArray sourceArray=getDataProvider().getSourceJsonArray();
//        for(int i=0;i<jsonPositionArray.size();i++){
//            sourceArray.remove(jsonPositionArray.get(i));
//        }
//        getDataProvider().setSourceJsonArray(sourceArray);

        Comparator c = Collections.reverseOrder();


        //Remove from view
        Collections.sort(selectedArray,c);

        ArrayList<JSONObject> sourceArray=getDataProvider().getSourceJsonArray();

        System.out.println("SourceArraySize:"+sourceArray.size());
        for(int i=0;i<selectedArray.size();i++){
            getDataProvider().removeItem(selectedArray.get(i));
            sourceArray.remove((int)(selectedArray.get(i)));
        }
        System.out.println("SourceArraySize:"+sourceArray.size());
        getDataProvider().setSourceJsonArray(sourceArray);
        cancelButtonAction();
    }


//    Abstract Data Provider methods


    @Override
    public void onDestroy() {
        getDataProvider().deleteButtonClicked();
        System.out.println("OnDestroy:");
        super.onDestroy();
    }
}
