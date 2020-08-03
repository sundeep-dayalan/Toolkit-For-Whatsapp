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

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.NinePatchDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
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
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcast_Viewer;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_Backup_BTM_FRGMNT;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.Broadcaster_JSON;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DriveBackup.DriveServiceHelper;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.Broadcaster.DriveBackup.DriveUploadService;
import com.wang.avi.AVLoadingIndicatorView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import jahirfiquitiva.libs.fabsmenu.FABsMenu;
import jahirfiquitiva.libs.fabsmenu.FABsMenuLayout;
import jahirfiquitiva.libs.fabsmenu.TitleFAB;

import static android.app.Activity.RESULT_OK;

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

    static DriveServiceHelper driveServiceHelper;


    TextView prevScreenBtn;
    TextView headerText;
    Button selectBtn;
    Button selectAllBtn,share_all_btn;
    Button deselectAllBtn;
    TextView selectedCountTv;
    Button cancelBtn;
    CardView deleteShareLayout;
    Button shareBtn;
    Button deleteBtn;
    Typeface gothicBold,customFont_B,customFont_L,customFont_M;
    //TextView addFiles;
    private ArrayList<Uri> FILES = new ArrayList<>();
    //AVLoadingIndicatorView filepicker_avi;
    TextView no_files_found_info;
    TitleFAB addMessage, addMediaFiles;
    public static TextView backupFiles;
    RelativeLayout toolbar;
    FABsMenu fabs_menu;


    private static final int FILES_PICK_REQUEST = 53;
    private static final int DRIVE_OAUTH_REQUEST = 400;




    public DraggableGridExampleFragment() {
        super();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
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
        final DraggableGridExampleAdapter myItemAdapter = new DraggableGridExampleAdapter(getDataProvider(),this,getContext());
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
        deleteShareLayout=getView().findViewById(R.id.deleteShare_toolbox);
        shareBtn=(Button)getView().findViewById(R.id.share_btn);
        deleteBtn=(Button)getView().findViewById(R.id.delete_btn);
        gothicBold=  Typeface.createFromAsset(getContext().getAssets(), "fonts/GOTHICB.TTF");
        customFont_B = Typeface.createFromAsset(getContext().getAssets(),  "fonts/googlesans_bold.ttf");
        customFont_L =  Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M =  Typeface.createFromAsset(getContext().getAssets(),  "fonts/googlesans_regular.ttf");
        headerText.setTypeface(gothicBold);
        share_all_btn=getView().findViewById(R.id.share_all_btn);
        backupFiles=getView().findViewById(R.id.backupFiles);
        fabs_menu=getView().findViewById(R.id.fabs_menu);

        //addFiles=getView().findViewById(R.id.addFiles);
//        filepicker_avi=getView().findViewById(R.id.filepicker_avi);
//        filepicker_avi.show();
        no_files_found_info=getView().findViewById(R.id.no_files_found_info);
        no_files_found_info.setTypeface(customFont_M);
        toolbar=getView().findViewById(R.id.toolbar);

        System.out.println("Item Count: "+ExampleDataProvider.itemsCount);

        try {
            String BACKUP_STATUS= Broadcaster_JSON.getBackupStatus(Broadcaster_ViewFiles.BROADCASTER_ID);


            if(BACKUP_STATUS.equals(Constants.BROADCASTER_UPTODATE_STATUS)){
                backupFiles.setBackgroundResource(R.drawable.uptodate_drive);
            }else {
                backupFiles.setBackgroundResource(R.drawable.yettobackup_drive);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        if(ExampleDataProvider.itemsCount==0){
            no_files_found_info.setVisibility(View.VISIBLE);
            toolbar.setVisibility(View.GONE);
        }
        else {
            no_files_found_info.setVisibility(View.GONE);
            toolbar.setVisibility(View.VISIBLE);
        }

        addMessage=getView().findViewById(R.id.addMessage);
        addMediaFiles=getView().findViewById(R.id.addFiles);

        prevScreenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Toast.makeText(App.getAppContext(),"Prev button clicked",Toast.LENGTH_SHORT).show();
//                try{
//                    getDataProvider().deleteButtonClicked();
//                }catch (Exception e){
//                    e.printStackTrace();
//                }
//                Intent in =new Intent(getContext(), Broadcaster.class);
//                startActivity(in);

                startActivity(new Intent(getContext(), Broadcaster.class));
                Animatoo.animateSlideRight(getContext());  //fire the zoom animation
            }
        });

        selectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectButtonAction();

//                try{
//                    getDataProvider().deleteButtonClicked();  //to save position
//                }catch (Exception e){
//                    e.printStackTrace();
//                }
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
//                        try{
//                            getDataProvider().deleteButtonClicked();
//                        }catch (Exception e){
//                            e.printStackTrace();
//                        }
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

                try{
                    getDataProvider().deleteButtonClicked();
                }catch (Exception e){
                 e.printStackTrace();
                }



            }
        });

        share_all_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

//
//                try{
//                    getDataProvider().deleteButtonClicked();  //to save position
//                }catch (Exception e){
//                    e.printStackTrace();
//                }

            }
        });

        addMediaFiles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try{

                    //addFiles.setVisibility(View.GONE);

//                    try{
//                        getDataProvider().deleteButtonClicked();  //to save position
//                    }catch (Exception e){
//                        e.printStackTrace();
//                    }

                    fabs_menu.collapse();

                    Intent intent = new Intent();
                    intent.setType("*/*");
                    intent.setAction(Intent.ACTION_GET_CONTENT);
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    startActivityForResult(Intent.createChooser(intent, "Add Media"), FILES_PICK_REQUEST);

                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }

            }
        });

        addMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try{

                    //addFiles.setVisibility(View.GONE);

//                    try{
//                        getDataProvider().deleteButtonClicked();   //to save position
//                    }catch (Exception e){
//                        e.printStackTrace();
//                    }


                    fabs_menu.collapse();


                    Intent intent = new Intent(getContext(), Broadcast_Viewer.class);
                    intent.putExtra("broadcaster_id", Broadcaster_ViewFiles.BROADCASTER_ID);
                    intent.putExtra("mode", Broadcast_Viewer.MODE_ADD_TEXT_MESSAGE);
                    startActivity(intent);

                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }

            }
        });


        backupFiles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                openBackupBottomFragment();
            }
        });



    }

    void openBackupBottomFragment(){
        Broadcaster_Backup_BTM_FRGMNT bottom_fragment_backup=new Broadcaster_Backup_BTM_FRGMNT();
        bottom_fragment_backup.show(getActivity().getSupportFragmentManager(), bottom_fragment_backup.getTag());
    }

    void selectButtonAction(){

        //prevScreenBtn.setVisibility(View.GONE);
        //headerText.setVisibility(View.GONE);
        share_all_btn.setVisibility(View.GONE);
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
//        prevScreenBtn.setVisibility(View.VISIBLE);
//        headerText.setVisibility(View.VISIBLE);
        share_all_btn.setVisibility(View.VISIBLE);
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

        if(sourceArray.size()==0){
            no_files_found_info.setVisibility(View.VISIBLE);
            toolbar.setVisibility(View.GONE);
        }
        else {
            no_files_found_info.setVisibility(View.GONE);
            toolbar.setVisibility(View.VISIBLE);
        }

        getDataProvider().setSourceJsonArray(sourceArray);
        cancelButtonAction();
    }


//    Abstract Data Provider methods


    @Override
    public void onDestroy() {
//        try{
//            getDataProvider().deleteButtonClicked();
//        }catch (Exception e){
//            e.printStackTrace();
//        }
        System.out.println("OnDestroy:");
        super.onDestroy();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {

            Log.d("FILE PICK SUCCESS", "result "+requestCode);

            if(requestCode == FILES_PICK_REQUEST)
            {

                Log.d("FILES RECEVED", "");

                try {
                    if(data.getClipData()!=null)
                    {
                        int count=data.getClipData().getItemCount();

                        Log.d("RECEIVED MULTIPLE FILES", ""+count+" files");

                        FILES.clear();

                        for(int i=0;i<count;i++)
                        {

                            FILES.add(data.getClipData().getItemAt(i).getUri());
                            // Log.d("Added FIle Type (Main)", ""+getMimeType(getApplicationContext(),data.getClipData().getItemAt(i).getUri()));
                        }

                        Log.d("Added MULTIPLE FILES", ""+FILES.size()+" files"+FILES);


                        Intent intent = new Intent(getContext(), Broadcast_Viewer.class);
                        Bundle bundle = new Bundle();
                        bundle.putParcelableArrayList("files", FILES);
                        intent.putExtra("broadcaster_id", Broadcaster_ViewFiles.BROADCASTER_ID);
                        intent.putExtra("mode", Broadcast_Viewer.MODE_INTENT_PICKER);
                        intent.putExtras(bundle);
                        startActivity(intent);


                    }
                    else {
                        Log.d("RECEIVED SINGLE FILE", "");
                        FILES.clear();
                        FILES.add(data.getData());

                        Intent intent = new Intent(getContext(), Broadcast_Viewer.class);
                        Bundle bundle = new Bundle();
                        bundle.putParcelableArrayList("files", FILES);
                        intent.putExtra("broadcaster_id", Broadcaster_ViewFiles.BROADCASTER_ID);
                        intent.putExtra("mode", Broadcast_Viewer.MODE_INTENT_PICKER);
                        intent.putExtras(bundle);
                        startActivity(intent);

                    }

                } catch (Exception e) {
                    e.printStackTrace();

                }
            }



        }
        else {
            Log.d("NOT PICKED", "result code "+requestCode);
            //addFiles.setVisibility(View.VISIBLE);

            fabs_menu.collapse();
        }
    }

//    //FOR DRIVE
//
//    private void handleSignInIntent(Intent data) {
//        GoogleSignIn.getSignedInAccountFromIntent(data)
//                .addOnSuccessListener(new OnSuccessListener<GoogleSignInAccount>() {
//                    @Override
//                    public void onSuccess(GoogleSignInAccount googleSignInAccount) {
//                        GoogleAccountCredential credential= GoogleAccountCredential.usingOAuth2(getContext(), Collections.singleton(DriveScopes.DRIVE_FILE));
//
//                        credential.setSelectedAccount(googleSignInAccount.getAccount());
//
//                        System.out.println("Google Account: "+googleSignInAccount.getAccount().toString());
//
//                        Drive googleDriveService=new Drive.Builder(
//                                AndroidHttp.newCompatibleTransport(),
//                                new GsonFactory(),
//                                credential)
//                                .setApplicationName("My Drive Tutorial")
//                                .build();
//                        System.out.println("Drive handle"+googleDriveService);
//                        driveServiceHelper=new DriveServiceHelper(googleDriveService,getContext());
//                        System.out.println("Called:"+driveServiceHelper);
//                        //driveServiceHelper.backupFiles(broadcastId);
//                        startService();
//                    }
//                })
//                .addOnFailureListener(new OnFailureListener() {
//                    @Override
//                    public void onFailure(@NonNull Exception e) {
//
//                    }
//                });
//    }
//
//
//    public void startService() {
//
//        try {
//            Intent serviceIntent = new Intent(getContext(), DriveUploadService.class);
//            System.out.println("Hello");
//            serviceIntent.putExtra("inputExtra", "Foreground Service Example in Android");
//            serviceIntent.putExtra("broadcastId",BROADCASTER_ID);
//            ContextCompat.startForegroundService(getContext(), serviceIntent);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void stopService() {
//        Intent serviceIntent = new Intent(getContext(), DriveUploadService.class);
//        stopService(serviceIntent);
//    }
//
//    public static DriveServiceHelper getDriveObject(){
//        return driveServiceHelper;
//    }
//
//    //FOR DRIVE

    public static void updateDriveStatus(){
        backupFiles.setBackgroundResource(R.drawable.uptodate_drive);
    }

    public static void updateDriveStatusAsIncomplete(){
        backupFiles.setBackgroundResource(R.drawable.yettobackup_drive);
    }


}
