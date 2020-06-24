package com.sundeep.Rado_Whatsapp_Toolkit.fragments;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sundeep.Rado_Whatsapp_Toolkit.adapters.RecyclerInstances;
import com.sundeep.Rado_Whatsapp_Toolkit.data.FilesData;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.adapters.RecyclerAdapter;

public class ImageFragment extends Fragment {



    public ImageFragment(){


    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.st_video_image_fragment,container,false);




        if(FilesData.getRecentOrSaved().equals("recent")) {
            RecyclerInstances.recentImageRecyclerview =  v.findViewById(R.id.videoImageRecyclerView);

            // use this setting to improve performance if you know that changes
            // in content do not change the layout size of the RecyclerView
            RecyclerInstances.recentImageRecyclerview.setHasFixedSize(true);

            // use a linear layout manager
            RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getContext());
            RecyclerInstances.recentImageRecyclerview.setLayoutManager(mLayoutManager);

            if(FilesData.getWhatsAppFilesImages().isEmpty()){
                    FilesData.scrapWhatsAppFiles();

            }
            RecyclerInstances.recentImageAdapter = new RecyclerAdapter(FilesData.getWhatsAppFilesImages(), getContext(), 'i');
            RecyclerInstances.recentImageRecyclerview.setAdapter(RecyclerInstances.recentImageAdapter);

        }else{

            RecyclerInstances.savedImageRecyclerview =  v.findViewById(R.id.videoImageRecyclerView);

            // use this setting to improve performance if you know that changes
            // in content do not change the layout size of the RecyclerView
            RecyclerInstances.savedImageRecyclerview.setHasFixedSize(true);


            // use a linear layout manager
            RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getContext());
            RecyclerInstances.savedImageRecyclerview.setLayoutManager(mLayoutManager);







            if(FilesData.getSavedFilesImages().isEmpty()){

                    FilesData.scrapSavedFiles();

            }


            RecyclerInstances.savedImageAdapter = new RecyclerAdapter(FilesData.getSavedFilesImages(), getContext(), 'i');
            RecyclerInstances.savedImageRecyclerview.setAdapter(RecyclerInstances.savedImageAdapter);
        }




        return v;
    }




}







