package com.cradoapps.toolkit_for_whatsapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FileOperations;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.ImageViewerActivity;
import com.cradoapps.toolkit_for_whatsapp.activity.VideoViewerActivity;
import com.cradoapps.toolkit_for_whatsapp.data.FilesData;
import com.google.android.gms.ads.InterstitialAd;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerAdapter.ViewHolder> {


    private ArrayList<File> mDataset = new ArrayList<>();
    private Context mContext;
    private char contentType;

    private InterstitialAd mInterstitialAd;


    public RecyclerAdapter(ArrayList<File> myDataset, Context c, char k) {

        mDataset = myDataset;
        mContext = c;
        contentType = k;

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(mContext));

    }


    // Create new views (invoked by the layout manager)
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,
                                         int viewType) {


        CardView v;


        if (mDataset != null && !mDataset.isEmpty()) {


            if (contentType == 'i') {
                v = (CardView) LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.st_recyclerview_image_item, parent, false);


            } else {

                v = (CardView) LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.st_recyclerview_video_item, parent, false);


            }

        } else {

            v = (CardView) LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.st_empty_warning, parent, false);

        }


        return new ViewHolder(v);

    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(final ViewHolder holder, final int position) {

        if (mDataset != null) {


            if (!mDataset.isEmpty()) {


                final int ourPosition = (position);

                if (contentType == 'i') {

                    Glide.with(mContext)
                            .load(mDataset.get(ourPosition).getPath())
                            //.override(900, 900)
                            .fitCenter()
                            .into(holder.mImageView);

                    holder.mImageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {


                            Intent i = new Intent(mContext, ImageViewerActivity.class);
                            i.putExtra("path", mDataset.get(ourPosition).getPath());
                            i.putExtra(ImageViewerActivity.INTENT_KEY_SAVE,true);
                            i.putExtra(ImageViewerActivity.INTENT_KEY_SHARE,true);
                            mContext.startActivity(i);

                        }
                    });


                } else {


                    Glide.with(mContext)
                            .load(mDataset.get(ourPosition).getPath())
                            //.override(600, 400)
                            .fitCenter()
                            .into(holder.mImageView);


                    holder.mImageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {


                            Intent i = new Intent(mContext, VideoViewerActivity.class);
                            i.putExtra("position", ourPosition);
                            i.putExtra("path", "");
                            i.putExtra(VideoViewerActivity.INTENT_KEY_SAVE,true);
                            i.putExtra(VideoViewerActivity.INTENT_KEY_SHARE,true);
                            mContext.startActivity(i);


                        }
                    });


                }


                holder.shareButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        //FileOperations.shareFile(mDataset.get(ourPosition), mContext, contentType);
                        shareFile(mDataset.get(ourPosition));


                    }
                });


                if (!FilesData.getRecentOrSaved().equals("recent")) {

                    holder.saveOrDelete.setBackgroundResource(R.drawable.delete_button);

                }
                holder.saveOrDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        if (FilesData.getRecentOrSaved().equals("recent")) {

                            try {
                                //Toast.makeText(mContext,mDataset.get(ourPosition).toString(), Toast.LENGTH_SHORT).show();

                                System.out.println("Saving");
                                FileOperations.saveAndRefreshFiles(mDataset.get(ourPosition));
                                String msg = "Saved to - " + Constants.MY_FILES_ACTIVITY_LABEL + "/" + Constants.WHATSAPP_STATUS_ACTIVITY_LABEL;
                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show();


                            } catch (IOException e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, mContext);
                                e.printStackTrace();
                                //Toast.makeText(mContext, mContext.getString(R.string.saving_failed), Toast.LENGTH_SHORT).show();
                                //Toast.makeText(mContext, "" + e, Toast.LENGTH_SHORT).show();


                            }


                        } else {


                            if (contentType == 'i') {


                                FileOperations.deleteAndRefreshFiles(FilesData.getSavedFilesImages().get(ourPosition));
                                mDataset = FilesData.getSavedFilesImages();


                                RecyclerInstances.savedImageAdapter.notifyDataSetChanged();
                                RecyclerInstances.savedImageRecyclerview.setAdapter(RecyclerInstances.savedImageAdapter);


                            } else {

                                FileOperations.deleteAndRefreshFiles(FilesData.getSavedFilesVideos().get(ourPosition));
                                mDataset = FilesData.getSavedFilesVideos();

                                RecyclerInstances.savedVideoAdapter.notifyDataSetChanged();
                                RecyclerInstances.savedVideoRecyclerview.setAdapter(RecyclerInstances.savedVideoAdapter);


                            }


                        }
                    }
                });


            }
        }
    }

    public void shareFile(File file) {
        try {
            ArrayList<Uri> uris = new ArrayList<>();


            Uri fileURI = FileProvider.getUriForFile(
                    mContext,
                    mContext
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);


            Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

            String[] mimeTypes = {"image/*", "video/*"};
            intent.setType("*/*");
            //intent.setPackage("com.whatsapp");   // restrict to whatsapp
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            //intent.putExtra(Intent.EXTRA_TEXT, "I'm the body.");    //new
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            mContext.startActivity(Intent.createChooser(intent, "Sharing " + uris.size() + " files.."));
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, mContext);
            e.printStackTrace();
        }


    }


    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {

        if (mDataset != null) {
            if (mDataset.isEmpty()) {

                return 1;
            } else {
                return (mDataset.size());
            }
        } else {
            return 0;
        }
    }


    //viewHolder InnerClass

    protected class ViewHolder extends RecyclerView.ViewHolder {

        private ImageView mImageView;
        private TextView shareButton, saveOrDelete;


        public ViewHolder(CardView v) {
            super(v);

            mImageView = v.findViewById(R.id.vvr);
            shareButton = v.findViewById(R.id.sharefilebutton);
            saveOrDelete = v.findViewById(R.id.saveORdelete);

        }


    }


}






