package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.github.chrisbanes.photoview.PhotoView;
import com.github.ybq.android.spinkit.SpinKitView;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.DialogOnDeniedPermissionListener;
import com.karumi.dexter.listener.single.PermissionListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.DownloadHistoryActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.repositry.DataObjectRepositry;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.tables.Downloads;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.StoryListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.ToastUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.ZoomstaUtil;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.view.BoldTextView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.view.RegularTextView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.constants.GlobalConstant;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.StoryModel;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.OnSwipeTouchListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.ViewFiles_GridView;
import com.universalvideoview.UniversalMediaController;
import com.universalvideoview.UniversalVideoView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

//import com.github.chrisbanes.photoview.PhotoView;

public class StoryFragment extends Fragment {
    private PhotoView imageView;
    private TextView save, share ;
    TextView back,downloads,progress_text;
    private Bitmap bitmap;
    private LinearLayout buttons;
    private StoryModel storyItem;
    private String url;
    private boolean isDownloadImagePost;
    private SpinKitView wave;
    private StoryListener storyListener;
    private FrameLayout video;
    private DataObjectRepositry dataObjectRepositry;
    private UniversalVideoView videoView;
    private UniversalMediaController mediaController;
    private ImageButton play;
    private Context context;
    private static Boolean isFromNet;
    private String vidUrl;
    private File cachedFile;
    private LinearLayout adView;
    private View view;
    private String TAG= StoriesFragment.class.getName();
    RelativeLayout progressBarLayout;


    public boolean isDownloadedFile() {
        return isDownloadedFile;
    }

    public void setDownloadedFile(boolean downloadedFile) {
        isDownloadedFile = downloadedFile;
    }

    boolean isDownloadedFile = false;

    public boolean isAlreadyDownloaded() {
        return isAlreadyDownloaded;
    }

    public void setAlreadyDownloaded(boolean alreadyDownloaded) {
        isAlreadyDownloaded = alreadyDownloaded;
    }

    private boolean isAlreadyDownloaded;

    public StoryFragment() {
        // Required empty public constructor
    }

    public void setUserVisibleHint(boolean isVisibleToUser)
    {
        super.setUserVisibleHint(isVisibleToUser);
        if (this.isVisible())
        {
            if (!isVisibleToUser)   // If we are becoming invisible, then...
            {
               if(videoView!=null) {

                   play.setVisibility(View.VISIBLE);
                   videoView.stopPlayback();
                   videoView.resume();
               }
            }
        }
    }

    public static StoryFragment newInstance(Boolean isFromNet) {
        StoryFragment storyFragment = new StoryFragment();
        isFromNet(isFromNet);

        return storyFragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof StoryListener)
            storyListener = (StoryListener) context;
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_story, container, false);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
//        loadNativeAd();
        dataObjectRepositry = DataObjectRepositry.dataObjectRepositry;
        imageView = view.findViewById(R.id.story_imageview);

        downloads = view.findViewById(R.id.downloads);
        save = view.findViewById(R.id.button_save);
        share = view.findViewById(R.id.button_share);
        back = view.findViewById(R.id.back);
        buttons = view.findViewById(R.id.story_button_options);
        wave = view.findViewById(R.id.loading_saved_item);
        video = view.findViewById(R.id.video_layout);
        videoView = view.findViewById(R.id.video_view);
        mediaController = view.findViewById(R.id.media_controller);
        videoView.setMediaController(mediaController);
        play = view.findViewById(R.id.story_video);
        progressBarLayout=view.findViewById(R.id.progressBarLayout);
        progress_text=view.findViewById(R.id.progress_text);
        setupVideo();
        setStory();

        if (isDownloadedFile) {
            save.setVisibility(View.GONE);
        }


        imageView.setOnTouchListener(new OnSwipeTouchListener(view.getContext()) {
            public void onSwipeBottom() {
                // Toast.makeText(ImageViewerActivity.this, "bottom", Toast.LENGTH_SHORT).show();
                if (getFragmentManager().getBackStackEntryCount() == 0) {
                    getActivity().finish();
                } else {
                    getFragmentManager().popBackStack();
                }
            }

        });

        video.setOnTouchListener(new OnSwipeTouchListener(view.getContext()) {
            public void onSwipeBottom() {
                // Toast.makeText(ImageViewerActivity.this, "bottom", Toast.LENGTH_SHORT).show();
                if (getFragmentManager().getBackStackEntryCount() == 0) {
                    getActivity().finish();
                } else {
                    getFragmentManager().popBackStack();
                }
            }

        });


        back.setOnClickListener(v -> {
//            Intent in=new Intent(getActivity(), Insta_Downloader.class);
//            startActivity(in);

            if (getFragmentManager().getBackStackEntryCount() == 0) {
                getActivity().finish();
            } else {
                getFragmentManager().popBackStack();
            }


        });

        downloads.setOnClickListener(v -> {

                Intent in=new Intent(getActivity(), ViewFiles_GridView.class);
            in.putExtra("title","STORIES");
            in.putExtra("path",Constants.INSTA_DOWNLOADS_STORIES_FILES_PATH);
            view.getContext().startActivity(in);

        });

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (buttons.isShown())
                    buttons.setVisibility(View.GONE);
                else
                    buttons.setVisibility(View.VISIBLE);
            }
        });



        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Dexter.withActivity(getActivity())
                        .withPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        .withListener(new PermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {

//                                delete.setVisibility(View.VISIBLE);
                                if (isAlreadyDownloaded) {
                                    ToastUtils.SuccessToast(context, "Already downloaded");
                                } else {
                                    if (url.endsWith(".jpg") && bitmap != null) {
                                        saveImage(bitmap);
                                    } else {
                                        if (url.contains(".jpg") && isDownloadImagePost) {
                                            saveImage(bitmap);
                                            ToastUtils.SuccessToast(context, "Already downloaded");
                                        } else
                                            new saveVideo(vidUrl).execute(new String[0]);
                                    }
                                }
                            }

                            @Override
                            public void onPermissionDenied(PermissionDeniedResponse response) {
                                PermissionListener dialogPermissionListener = DialogOnDeniedPermissionListener.Builder
                                        .withContext(getActivity())
                                        .withTitle("Storage permission")
                                        .withMessage("Storage permission is needed to save pictures")
                                        .withButtonText(android.R.string.ok)
                                        .build();
                            }

                            @Override
                            public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                                token.continuePermissionRequest();
                            }
                        }).check();
            }
        });

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!isFromNet) {
                    if (storyItem.getType() == 0) {
                        shareLocalImage(storyItem.getFilePath());
                    } else {
                        shareLocalVideo(storyItem.getFilePath());
                    }
                } else {
                    if (url.endsWith(".jpg")) {
                        if (bitmap != null) {
                            String bitmapPath = MediaStore.Images.Media.insertImage(getActivity().getContentResolver(), bitmap, "title", null);
                            Uri bitmapUri = Uri.parse(bitmapPath);

                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.setType("image/png");
                            intent.putExtra(Intent.EXTRA_STREAM, bitmapUri);
                            startActivity(Intent.createChooser(intent, "Share via..."));
                        } else {
                            ToastUtils.ErrorToast(getContext(), "Something went wrong.");
                        }
                    } else {
                        if (url.contains(".jpg") && isDownloadImagePost) {
                            if (bitmap != null) {
                                String bitmapPath = MediaStore.Images.Media.insertImage(getActivity().getContentResolver(), bitmap, "title", null);
                                Uri bitmapUri = Uri.parse(bitmapPath);

                                Intent intent = new Intent(Intent.ACTION_SEND);
                                intent.setType("image/png");
                                intent.putExtra(Intent.EXTRA_STREAM, bitmapUri);
                                startActivity(Intent.createChooser(intent, "Share via..."));
                            } else {
                                ToastUtils.ErrorToast(getContext(), "Something went wrong.");
                            }
                        } else
                            new ShareVid().execute(new String[0]);
                    }
                }
            }
        });

        int count = ZoomstaUtil.getIntegerPreference(getActivity(), "itemCount");
        count++;
        if (count < 3376)
            ZoomstaUtil.setIntegerPreference(getActivity(), count, "itemCount");
        else
            ZoomstaUtil.setIntegerPreference(getActivity(), 1, "itemCount");

        return view;
    }

    public void setStoryList(StoryModel story) {
        this.storyItem = story;
    }

    public void getStories(String url) {
        this.url = url;
    }

    public void setIsDownloadImagePost(Boolean isDownloadImagePost) {
        this.isDownloadImagePost = isDownloadImagePost;
    }


    private void setStory() {

        if (!isFromNet) {
            if (storyItem.getSaved()) {

                Glide.with(getActivity()).load(storyItem.getFilePath()).thumbnail(0.5f).listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        return false;
                    }


                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        if (wave.isShown())
                            wave.setVisibility(View.GONE);

                        return false;
                    }
                }).into(imageView);

                if (storyItem.getType() == 1) {
                    video.setVisibility(View.VISIBLE);
                    play.setVisibility(View.VISIBLE);
                    videoView.setVideoURI(Uri.parse(storyItem.getFilePath()));
                    videoView.start();
                    play.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            play.setVisibility(View.GONE);
                            imageView.setVisibility(View.GONE);
                            videoView.start();
                        }
                    });

                }

//                delete.setVisibility(View.VISIBLE);

            }
        } else {
            Glide.with(getActivity()).asBitmap().load(url).thumbnail(0.5f).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                    bitmap = resource;
                    imageView.setImageBitmap(bitmap);
                }
            });

            if (!url.endsWith(".jpg")) {
                if (url.contains(".jpg") && isDownloadImagePost) {
                } else {

                    vidUrl = InstaUtils.vids.get(url);
                    if (vidUrl == null) vidUrl = url;
                    video.setVisibility(View.VISIBLE);
                    play.setVisibility(View.VISIBLE);
                    videoView.setVideoURI(Uri.parse(vidUrl));
                    Log.d("playing_vid", "" + vidUrl);
                    play.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            play.setVisibility(View.GONE);
                            imageView.setVisibility(View.GONE);
                            videoView.start();
                        }
                    });
                }

            }

            save.setVisibility(View.VISIBLE);
        }

    }


    private void setupVideo() {
        videoView.setVideoViewCallback(new UniversalVideoView.VideoViewCallback() {
            @Override
            public void onScaleChange(boolean isFullscreen) {

            }

            @Override
            public void onPause(MediaPlayer mediaPlayer) {
                if (!play.isShown())
                    play.setVisibility(View.VISIBLE);

                if (!buttons.isShown())
                    buttons.setVisibility(View.VISIBLE);

                if (mediaController.isShowing())
                    mediaController.setVisibility(View.GONE);
            }

            @Override
            public void onStart(MediaPlayer mediaPlayer) {
                if (play.isShown())
                    play.setVisibility(View.GONE);

                if (buttons.isShown())
                    buttons.setVisibility(View.VISIBLE);

                if (!mediaController.isShowing())
                    mediaController.setVisibility(View.VISIBLE);
            }


            @Override
            public void onBufferingStart(MediaPlayer mediaPlayer) {

            }

            @Override
            public void onBufferingEnd(MediaPlayer mediaPlayer) {
                if (!buttons.isShown())
                    buttons.setVisibility(View.VISIBLE);
            }


        });
    }

    private void saveImage(Bitmap bitmap) {
        File file = new File(Constants.INSTA_DOWNLOADS_STORIES_FILES_PATH);
        if (!file.exists())
            file.mkdirs();

        String fileName = "04-12-97-" + System.currentTimeMillis() + ".jpg";

        File newImage = new File(file, fileName);
        if (newImage.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(newImage);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();

            Toast.makeText(getActivity(), "Download Complete", Toast.LENGTH_SHORT).show();

            if (Build.VERSION.SDK_INT >= 19) {
                MediaScannerConnection.scanFile(getActivity(), new String[]{newImage.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener() {
                    public void onScanCompleted(String path, Uri uri) {
                    }
                });
            } else {
                getActivity().sendBroadcast(new Intent("android.intent.action.MEDIA_MOUNTED", Uri.fromFile(newImage)));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void shareLocalImage(String path) {
        Uri bitmapUri = Uri.parse(path);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_STREAM, bitmapUri);
        startActivity(Intent.createChooser(intent, "Share via..."));
    }

    private void shareLocalVideo(String path) {
        Uri uri = Uri.parse(path);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("video/*");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        startActivity(Intent.createChooser(intent, "Share via..."));
    }

    private void repostLocalImage(String path) {
        Uri bitmapUri = Uri.parse(path);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_STREAM, bitmapUri);

        intent.setPackage("com.instagram.android");
        startActivity(Intent.createChooser(intent, "Share via..."));
    }

    private void repostLocalVideo(String path) {
        Uri uri = Uri.parse(path);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("video/*");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.setPackage("com.instagram.android");
        startActivity(Intent.createChooser(intent, "Share via..."));
    }

    private static void isFromNet(Boolean val) {
        if (val == null) isFromNet = false;
        else
            isFromNet = val;
    }

    @Override
    public void onPause() {
        super.onPause();
        if (videoView.isPlaying())
            videoView.stopPlayback();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isFromNet == null)
            isFromNet(false);

        if (!isFromNet) {
            if (storyItem.getType() == 1 && !videoView.isPlaying())
                play.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (videoView.isPlaying())
            videoView.stopPlayback();


    }


    private class saveVideo extends AsyncTask<String, Integer, List<String>> {
        File newVid;
        String url;

        private saveVideo(String url) {
            this.url = url;
        }

        protected void onPreExecute() {
            super.onPreExecute();


            showProgressDiolog();
            messageProgressDiolog("Downloading");

            //Toast.makeText(getActivity(), "Downloading video....", Toast.LENGTH_SHORT).show();
        }

        protected List<String> doInBackground(String... args) {
            String fileName = "04-12-97" + "-" + System.currentTimeMillis() + ".mp4";

            File file = new File(Constants.INSTA_DOWNLOADS_STORIES_FILES_PATH);
            if (storyItem == null) storyItem = new StoryModel();
            storyItem.setFilePath(file.getPath());
            storyItem.setFileName(fileName);
            if (!file.exists()) file.mkdirs();



            newVid = new File(file, fileName);
            if (!newVid.exists())
                try {
                    newVid.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }

            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                connection.connect();
                int lenghtOfFile = connection.getContentLength();
                FileOutputStream out = new FileOutputStream(newVid);
                InputStream is = connection.getInputStream();
                byte[] buffer = new byte[1024];
                long total = 0;
                while (true) {
                    int len1 = is.read(buffer);
                    total += (long) len1;
                    publishProgress(new Integer[]{Integer.valueOf((int) ((100 * total) / ((long) lenghtOfFile)))});
                    if (len1 == -1) {
                        break;
                    }
                    out.write(buffer, 0, len1);
                }
                out.close();
                is.close();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);
//            progressDialog.setProgress(values[0].intValue());
            messageProgressDiolog("Downloading "+values[0].intValue()+"%");
        }

        protected void onPostExecute(List<String> list) {

            try {
                dismissProgressDiolog();
                Toast.makeText(getActivity(), "Download Complete", Toast.LENGTH_SHORT).show();
                if (Build.VERSION.SDK_INT >= 19) {
                    MediaScannerConnection.scanFile(getActivity(), new String[]{newVid.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener() {
                        public void onScanCompleted(String path, Uri uri) {
                        }
                    });
                } else {
                    getActivity().sendBroadcast(new Intent("android.intent.action.MEDIA_MOUNTED", Uri.fromFile(newVid)));
                }
            } catch (Exception e) {
                try {
                    Toast.makeText(getActivity(), "Error downloading video. Please try again", Toast.LENGTH_SHORT).show();
                }catch (Exception ew){

                }

            }
        }
    }

    public Uri getLocalBitmapUri() {

        if (Environment.getExternalStorageState().equals("mounted")) {
            this.cachedFile = new File(getActivity().getExternalCacheDir() + "/.data");
        } else {
            this.cachedFile = new File(getActivity().getCacheDir() + "/.data");
        }

        if (!this.cachedFile.exists()) {
            this.cachedFile.mkdir();
        }
        File file = new File(this.cachedFile.getAbsolutePath() + "/" + String.valueOf(System.currentTimeMillis()) + ".mp4");
        file.getParentFile().mkdirs();
        if (file.exists()) {
            file.delete();
        }
        try {
            FileOutputStream out = new FileOutputStream(file);
            InputStream is = (InputStream) new URL(vidUrl).getContent();
            byte[] buffer = new byte[1024];
            while (true) {
                int len1 = is.read(buffer);
                if (len1 == -1) {
                    out.close();
                    is.close();
                    return Uri.fromFile(file);
                }
                out.write(buffer, 0, len1);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    private class ShareVid extends AsyncTask<String, String, List<String>> {

        Uri uri;

        private ShareVid() {
        }

        protected void onPreExecute() {
            showProgressDiolog();
            messageProgressDiolog("Preparing to share");
            super.onPreExecute();
        }

        protected List<String> doInBackground(String... args) {
            try {

                this.uri = getLocalBitmapUri();

                shareFiles(this.uri);


            } catch (Exception e) {
            }
            return null;
        }

        protected void onPostExecute(List<String> list) {
          dismissProgressDiolog();
//            try {
//
//
//                Intent shareIntent = new Intent("android.intent.action.SEND");
//                shareIntent.setType("video/*");
//                shareIntent.putExtra(Intent.EXTRA_STREAM, this.uri);
//                getActivity().startActivity(Intent.createChooser(shareIntent, "Share video"));
//
//
//
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
        }
    }

    public void shareFiles(Uri uri)
    {
        ArrayList<Uri> uris = new ArrayList<>();
        uris.add(uri);

//        for(int i=0;i<list.size();i++)
//        {
//
//            File file = new File(list.get(i));
//            Uri fileURI = FileProvider.getUriForFile(
//                    context,
//                    context
//                            .getPackageName() + ".provider", file);
//            uris.add(fileURI);
//        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

        String [] mimeTypes = {"video/*"};
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivity(Intent.createChooser(intent,"Sharing story.."));


    }

    private class RepostVideo extends AsyncTask<String, String, List<String>> {

        Uri uri;

        private RepostVideo() {
        }

        protected void onPreExecute() {


            showProgressDiolog();
            messageProgressDiolog("Preparing to share");

            super.onPreExecute();
        }

        protected List<String> doInBackground(String... args) {
            try {
                this.uri = getLocalBitmapUri();
            } catch (Exception e) {
            }
            return null;
        }

        protected void onPostExecute(List<String> list) {

            dismissProgressDiolog();
            try {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("video/*");
                intent.putExtra(Intent.EXTRA_STREAM, this.uri);

                intent.setPackage("com.instagram.android");
                startActivity(Intent.createChooser(intent, "Share via..."));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }



    public void showProgressDiolog(){
        progressBarLayout.setVisibility(View.VISIBLE);
    }

    public void dismissProgressDiolog(){
        progressBarLayout.setVisibility(View.GONE);
    }

    public void messageProgressDiolog(String message){
        progress_text.setText(message);
    }

}
