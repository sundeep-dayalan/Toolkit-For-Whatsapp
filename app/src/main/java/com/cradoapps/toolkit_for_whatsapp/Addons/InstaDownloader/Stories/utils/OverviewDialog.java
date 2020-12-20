package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.ApiUtils_InstaDownloader;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.ViewProfileActivity;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.models.UserObject;
import com.google.gson.Gson;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.data.retrofit_insta_downloader.response.IntagramProfileResponse;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpHeaders;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.protocol.HTTP;
import cz.msebera.android.httpclient.util.EntityUtils;

/**
 * Created by Crado on 04-09-2020.
 */

public class OverviewDialog extends Dialog implements View.OnClickListener {
    private Activity activity;
    private String image;
    private String username;
    private Button openInsta;
    private ImageView imageView, user_profile_picImage;
    private TextView userText;
    private String link = null;
    private Bitmap bitmap = null;
    private ProgressBar progressBar;
    private String userId;
    private Boolean isFave = false;
    private UserObject object;
    private Boolean isMe = false;
    Typeface customFont_M, customFont_R;
    boolean isVerified;
    String biography;
    TextView verifiedTV, biographyTV;

    public OverviewDialog(Activity activity, Bitmap bitmap, String username, Boolean isMe) {
        super(activity);

        this.activity = activity;
        this.bitmap = bitmap;
        this.username = username;
        this.isMe = isMe;
    }

    public OverviewDialog(Activity activity, UserObject userObject) {
        super(activity);

        this.activity = activity;
        this.object = userObject;
        this.image = userObject.getImage();
        this.username = userObject.getUserName();
        this.isFave = userObject.getFaved();
        this.userId = userObject.getUserId();

        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(activity.getApplicationContext()));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.user_prof_overview);

        imageView = findViewById(R.id.overview_image);
        openInsta = findViewById(R.id.overview_button);
        userText = findViewById(R.id.overview_username);
        progressBar = findViewById(R.id.loading_overview_image);
        user_profile_picImage = findViewById(R.id.user_profile_picImage);
        customFont_M = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_medium.ttf");
        customFont_R = Typeface.createFromAsset(getContext().getAssets(), "fonts/googlesans_regular.ttf");
        verifiedTV = findViewById(R.id.isVerfied);
        biographyTV = findViewById(R.id.biography);

        userText.setTypeface(customFont_M);

        openInsta.setTypeface(customFont_M);


        progressBar.setVisibility(View.VISIBLE);
        new RequestInstagramAPI(ApiUtils_InstaDownloader.getUsernameUrl(username)).execute();
        if (!isMe) {
            Glide.with(activity).load(image).thumbnail(0.2f).into(imageView);

            Glide.with(activity)
                    .load(image)
                    .circleCrop()
                    .into(user_profile_picImage);


        } else {
            imageView.setImageBitmap(bitmap);

            Glide.with(activity)
                    .load(bitmap)
                    .circleCrop()
                    .into(user_profile_picImage);

        }

        userText.setText(username);

        openInsta.setOnClickListener(this);
        imageView.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.overview_button:
                final String appLink = "http://instagram.com/_u/" + username;
                final String webLink = "http://instagram.com/" + username;

                Uri uri = Uri.parse(appLink);
                Intent insta = new Intent(Intent.ACTION_VIEW, uri);
                insta.setPackage("com.instagram.android");

                if (isIntentAvailable(activity, insta)) {
                    activity.startActivity(insta);
                } else {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(webLink)));
                }

                break;

            case R.id.overview_image:
                if (bitmap == null)
                    Toast.makeText(activity, "Hang tight! Loading", Toast.LENGTH_SHORT).show();
                break;

            default:
                break;
        }
    }

    private boolean isIntentAvailable(Context ctx, Intent intent) {
        final PackageManager packageManager = ctx.getPackageManager();
        List<ResolveInfo> list = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return list.size() > 0;
    }


    private class RequestInstagramAPI extends AsyncTask<Void, String, String> {

        String url = "";

        public RequestInstagramAPI(String url) {
            this.url = url + "?__a=1";
        }

        @Override
        protected String doInBackground(Void... params) {
            HttpClient httpClient = new DefaultHttpClient();
            System.out.println("Requesting URL: "+url);
            HttpGet httpGet = new HttpGet(url);
            httpGet.setHeader(HTTP.USER_AGENT, "Instagram 9.5.2 (iPhone7,2; iPhone OS 9_3_3; en_US; en-US; scale=2.00; 750x1334) AppleWebKit/420+");
            httpGet.setHeader(HttpHeaders.ACCEPT, "*/*");

            try {
                HttpResponse response = httpClient.execute(httpGet);
                HttpEntity httpEntity = response.getEntity();
                return EntityUtils.toString(httpEntity);
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String response) {
            super.onPostExecute(response);


            if (response != null) {
                try {
                    Log.e("response", response.toString());
                   // JSONObject jsonObject = new JSONObject(response);

                    IntagramProfileResponse intagramProfileResponse = new Gson().fromJson(response, IntagramProfileResponse.class);
                    if (intagramProfileResponse.getGraphql() != null && intagramProfileResponse.getGraphql().getUser() != null) {
                        final String newLink = intagramProfileResponse.getGraphql().getUser().getProfilePicUrlHd();

                        isVerified = intagramProfileResponse.getGraphql().getUser().getIsVerified();
                        biography = intagramProfileResponse.getGraphql().getUser().getBiography();


                        System.out.println("isVerified: " + isVerified + "\nbiography: " + biography);

                        if (isVerified) {
                            verifiedTV.setVisibility(View.VISIBLE);
                            System.out.println(" Verified account");
                        } else {
                            verifiedTV.setVisibility(View.GONE);
                            System.out.println(" not Verified account");
                        }

                        if (biography != null && !(biography.isEmpty())) {
                            biographyTV.setVisibility(View.VISIBLE);
                            biographyTV.setText(biography);
                        } else {
                            biographyTV.setVisibility(View.GONE);
                        }

                        new RequestProfileInstagramAPI(newLink).execute();

                    }

                } catch (Exception e) {

                    progressBar.setVisibility(View.GONE);
                    e.printStackTrace();

                    biographyTV.setVisibility(View.VISIBLE);
                    biographyTV.setText("Couldn't load information");
                }

            } else {

                progressBar.setVisibility(View.GONE);
                Toast toast = Toast.makeText(getContext(), getContext().getString(R.string.some_error), Toast.LENGTH_LONG);
                toast.show();
            }
        }
    }


    private class RequestProfileInstagramAPI extends AsyncTask<Void, String, String> {

        String url = "";
        HttpURLConnection connection = null;

        public RequestProfileInstagramAPI(String url) {
            this.url = url;
        }

        @Override
        protected String doInBackground(Void... params) {
            connection = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.connect();
                bitmap = BitmapFactory.decodeStream(connection.getInputStream());
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String response) {
            super.onPostExecute(response);


            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (bitmap != null) {
                        imageView.setImageBitmap(null);
                        imageView.setImageBitmap(bitmap);
                        progressBar.setVisibility(View.GONE);
                        imageView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if (bitmap != null) {
                                    Intent intent = new Intent(activity, ViewProfileActivity.class);
                                    intent.putExtra("username", username);
                                    intent.putExtra("user_id", userId);
                                    createImageFromBitmap(activity, bitmap);
                                    activity.startActivity(intent);

                                    dismiss();
                                }
                            }
                        });

                    }


                    link = null;
                }
            });


        }
    }


    public String createImageFromBitmap(Context context, Bitmap bitmap) {
        String fileName = "myImage";
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
            FileOutputStream fo = context.openFileOutput(fileName, Context.MODE_PRIVATE);
            fo.write(bytes.toByteArray());

            fo.close();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getContext());
            e.printStackTrace();
            fileName = null;
        }
        return fileName;
    }

}
