package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpHeaders;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.cookie.SM;


import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.navigation.NavigationView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
//import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.localpojo.DrawerMenuPojo;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.prefs.PreferencesManager;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments.StoriesFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.constants.GlobalConstant;
import com.sundeep.Rado_Whatsapp_Toolkit.Bottom_Fragment.Instadownloader_signin;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.AppNotice;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.SharedPrefs;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.StickerGenerator.constants.Constants;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.ViewFiles_GridView;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.HomeActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.ImageViewerActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.VideoViewerActivity;
import com.treebo.internetavailabilitychecker.InternetAvailabilityChecker;
import com.treebo.internetavailabilitychecker.InternetConnectivityListener;
import com.wang.avi.AVLoadingIndicatorView;

import org.apache.commons.lang.StringEscapeUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import antonkozyriatskyi.circularprogressindicator.CircularProgressIndicator;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;
import de.hdodenhof.circleimageview.CircleImageView;


import static com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils.buildResultString;
import static com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils.getSessionid;
import static com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils.getUserId;
import static com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils.setSessionId;
import static com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils.setUserId;

public class Insta_Downloader extends AppCompatActivity implements InternetConnectivityListener {

    TextView head,open_insta,custom_progress_TV,bottom_bar_top;
    Typeface customFont_B,customFont_L,customFont_M;
    CircularProgressIndicator circularProgress;
    RelativeLayout progres_layout,bottom_bar,download_complete_layout;
    LinearLayout paste_url_layout;
    TextView bottom_head;
    TextView downloaded_head,downloaded_desc,downloaded_head_2,downloaded_desc_2;
    CardView downloaded_card,downloaded_card_2;
    ImageView image_thumbnail;
    TextView play_button,duration_tv,share_btn,share_with_whatsapp_head;
    RelativeLayout share_with_whatsapp,bottom_bar_login;
    TextView share_with_whatsapp_main_head,error_head,error_desc,desc;
    String postURL;
    EditText link_edit_text;
    RelativeLayout error_layout;
    AlertDialog alertDialog;
    InternetAvailabilityChecker mInternetAvailabilityChecker;
    TextView no_internet_desc,login_head;
    TextView bottom_bar_top_login,clear_text,paste_text;
    ImageView downloaded_profilepic;
    TextView username_tv;
    ImageView user_profile_picImage;

    RelativeLayout no_internet_layout;
    String username,description,profilePicUrl;
    private boolean type;
    String fileName = null;
    Boolean isAlreadyAvailable=false;
    ArrayList<String> details=new ArrayList<>();
    ArrayList<String> user_details=new ArrayList<>();
    String FilePath;
    ImageView image_thumbnail_2;
    AVLoadingIndicatorView download_avi;
    TextView download_button;
    boolean validLink_runtimeValidation=false;
    ArrayList<String> outPutFiles=new ArrayList<String>();
    ArrayList<String> array=new ArrayList<String>();

    //for stories
    String Storyusername = "", profileImage = "";
    private String user_id = "", database_id = "";
//    private List<DrawerMenuPojo> allLoginUserList = new ArrayList<>();

    NavigationView navigationView;
    DrawerLayout drawer;
    private TextView mUsername, mEmail;
    private CircleImageView mProfileImage;
    public ScrollView preloader;
    public TextView recent_stories_head;
    RelativeLayout stories_layout;
    TextView storyRefreshBTN;

    View stories_mainContent;
    String presentUserName;
    RelativeLayout openInstaBTN;
    boolean isStoriesLayoutExpanded=false;
    TextView compress_button;
    RelativeLayout multipost_logo;

    Instadownloader_signin signinBottomFragment=null;

    boolean isLoginExpired=false;



    /** Change this to {@code false} when you want to use the downloadable Emoji font. */
    private static final boolean USE_BUNDLED_EMOJI = true;

    // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F4BB] (PERSONAL COMPUTER)
    private static final String WOMAN_TECHNOLOGIST = "\uD83D\uDC69\u200D\uD83D\uDCBB";

    // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F3A4] (MICROPHONE)
    private static final String WOMAN_SINGER = "\uD83D\uDC69\u200D\uD83C\uDFA4";

    static final String EMOJI = WOMAN_TECHNOLOGIST + " " + WOMAN_SINGER;

    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        setContentView(R.layout.insta_downloader);



        setTheme();
        initViews();
        createDirectory();


            try {
                if (DownloadRecords.getJsonFile_Availability()) {
                    SimpleDateFormat myFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                    String inputString1 = DownloadRecords.getLastLogin();
                    if(inputString1==null){
                        return;
                    }

                    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                    Date date = new Date();
                    System.out.println(formatter.format(date));
                    String inputString2 = formatter.format(date);

                    Date date1 = myFormat.parse(inputString1);
                    Date date2 = myFormat.parse(inputString2);
                    long diff = date2.getTime() - date1.getTime();
                    long days=TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                    System.out.println ("Days: " + days);
                    System.out.println ("Days limit: " + Constants.INSTAGRAM_SIGNIN_AUTO_SIGNOUT_DAYS_LIMIT);

                    if(Constants.INSTAGRAM_SIGNIN_AUTO_SIGNOUT_DAYS_LIMIT<days){
                        logoutUser();
                        System.out.println("%%%%%%%%%%%%%%%%%%%%%  Auto logout- %%%%%%%%%%%%%%%%%%%%%%%%%%%%%");


                        isLoginExpired=true;
                    }
                    else{

                        isLoginExpired=false;
                    }
                }

            } catch (ParseException | JSONException | IOException e) {
                e.printStackTrace();
            }



        ValidateAndStartBgProcess bgProcess=new ValidateAndStartBgProcess();
        bgProcess.execute();




    }//on create


    private class ValidateAndStartBgProcess extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        /*    runOnUiThread(new Runnable() {
                public void run() {

                }
            });*/

        }

        @Override
        protected Long doInBackground(String... paths) {



            try {

                //to show login successfull message

                boolean isNewLogin =  getIntent().getBooleanExtra("isNewLogin", false);

                if(isNewLogin){

                    runOnUiThread(new Runnable() {
                        public void run() {

                            AppNotice notice=new AppNotice(Insta_Downloader.this);
                            notice.setGravityCenter();
                            notice.setCancelable(false);
                            notice.showSuccessPopup("Login successful",getString(R.string.insta_login_successful));
                        }
                    });

                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            try {
                if(!DownloadRecords.getJsonFile_Availability())
                {
                    ArrayList<String> dummyPaths=new ArrayList<>();
                    dummyPaths.add("test1");
                    dummyPaths.add("test2");
                    DownloadRecords.new_createJsonFile("testurl",dummyPaths,"test_pro_url","test_uname","test_desc");
                    logoutUser();
                }

            } catch (IOException e) {
                e.printStackTrace();
            } catch (JSONException e) {
                e.printStackTrace();
            }


            if(!isLoggedIn())
            {

                if(isConnected()){

                    showLogin();
                    username_tv.setVisibility(View.GONE);
                    System.out.println("HIDING");
                    user_profile_picImage.setVisibility(View.GONE);
                    stories_layout.setVisibility(View.GONE);
                }
                else{
                    no_internet_layout.setVisibility(View.VISIBLE);
                }



            }
            else{

                if(isConnected())
                {
                    showPasteURLLayout(true);
                    getStories();  //Async Task

                    try {
                        if(DownloadRecords.getJsonFile_Availability())
                        {
                            updateRecords updateRecords=new updateRecords();
                            updateRecords.execute();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    getUserDetails getUdetails=new getUserDetails();
                    getUdetails.execute();

                }else{
                    no_internet_layout.setVisibility(View.VISIBLE);
                }



            }

        }
    }



    public void  setTheme(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.parseColor("#41424E"));
        }

    }

    private void initViews(){

        head=findViewById(R.id.head);
        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L= Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M= Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        head.setTypeface(customFont_B);
        username_tv=findViewById(R.id.username_tv);
        username_tv.setTypeface(customFont_L);
        circularProgress = findViewById(R.id.circular_progress);
        custom_progress_TV=findViewById(R.id.custom_progress_TV);
        custom_progress_TV.setTypeface(customFont_B);
        progres_layout=findViewById(R.id.progres_layout);
        paste_url_layout=findViewById(R.id.paste_url_layout);
        bottom_bar_top=findViewById(R.id.bottom_bar_top);
        bottom_bar=findViewById(R.id.bottom_bar);
        bottom_head=findViewById(R.id.bottom_head);
        bottom_head.setTypeface(customFont_L);
        download_complete_layout=findViewById(R.id.download_complete_layout);
        downloaded_head=findViewById(R.id.downloaded_head);
        downloaded_head.setTypeface(customFont_B);
        downloaded_desc=findViewById(R.id.downloaded_desc);
        //downloaded_desc.setTypeface(customFont_L);
        downloaded_head_2=findViewById(R.id.downloaded_head_2);
        downloaded_head_2.setTypeface(customFont_B);
        downloaded_desc_2=findViewById(R.id.downloaded_desc_2);

        downloaded_card=findViewById(R.id.downloaded_card);
        downloaded_card_2=findViewById(R.id.downloaded_card_2);

        image_thumbnail=findViewById(R.id.image_thumbnail);
        play_button=findViewById(R.id.play_button);
        duration_tv=findViewById(R.id.duration_tv);
        share_btn=findViewById(R.id.share_btn);
        share_with_whatsapp=findViewById(R.id.share_with_whatsapp);
        share_with_whatsapp_head=findViewById(R.id.share_with_whatsapp_head);
        share_with_whatsapp_head.setTypeface(customFont_B);
        share_with_whatsapp_main_head=findViewById(R.id.share_with_whatsapp_main_head);
        share_with_whatsapp_main_head.setTypeface(customFont_L);
        link_edit_text=findViewById(R.id.link_edit_text);
        error_layout=findViewById(R.id.error_layout);
        error_head=findViewById(R.id.error_head);
        error_desc=findViewById(R.id.error_desc);
        error_head.setTypeface(customFont_L);
        desc=findViewById(R.id.desc);
        no_internet_desc=findViewById(R.id.no_internet_desc);
        no_internet_desc.setTypeface(customFont_M);
        login_head=findViewById(R.id.login_head);
        login_head.setTypeface(customFont_L);
        bottom_bar_login=findViewById(R.id.bottom_bar_login);
        bottom_bar_top_login=findViewById(R.id.bottom_bar_top_login);
        no_internet_layout=findViewById(R.id.no_internet_layout);
        clear_text=findViewById(R.id.clear_text);
        paste_text=findViewById(R.id.paste_text);
        downloaded_profilepic=findViewById(R.id.downloaded_profilepic);
        image_thumbnail_2=findViewById(R.id.image_thumbnail_2);
        download_avi=findViewById(R.id.download_avi);
        download_avi.show();
        download_button=findViewById(R.id.download_button);
        user_profile_picImage=findViewById(R.id.user_profile_picImage);
        preloader=findViewById(R.id.preloader);
        recent_stories_head=findViewById(R.id.recent_stories_head);
        recent_stories_head.setTypeface(customFont_M);
        stories_layout=findViewById(R.id.stories_layout);
        storyRefreshBTN=findViewById(R.id.storyRefreshBTN);
        stories_mainContent=findViewById(R.id.stories_mainContent);
        openInstaBTN=findViewById(R.id.openInstaBTN);
        compress_button=findViewById(R.id.compress_button);
        multipost_logo=findViewById(R.id.multipost_logo);

        circularProgress.setMaxProgress(100);

        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        if(clipboard.getText()!=null)
        {
            if(clipboard.getText().toString().contains("https://www.instagram.com/") || clipboard.getText().toString().contains("https://i.instagram.com/") )
            {
                postURL=clipboard.getText().toString();
                link_edit_text.setText(postURL);
            }
        }

        InternetAvailabilityChecker.init(this);
        mInternetAvailabilityChecker = InternetAvailabilityChecker.getInstance();
        mInternetAvailabilityChecker.addInternetConnectivityListener(this);


    } //initViews

    private void createDirectory() {
        File dir=new File(Constants.INSTA_DOWNLOADS_FILES_PATH);
        if(!dir.exists())
        {
            dir.mkdir();
        }

        File dir2=new File(Constants.INSTA_DOWNLOADS_STORIES_FILES_PATH);
        if(!dir2.exists())
        {
            dir2.mkdir();
        }

        File dir3=new File(Constants.INSTA_DOWNLOADS_PROPIC_FILES_PATH);
        if(!dir3.exists())
        {
            dir3.mkdir();
        }
    }



    public void share(View view) {
        //Toast.makeText(getApplicationContext(),"Share",Toast.LENGTH_SHORT).show();
        ArrayList<Uri> uris = new ArrayList<>();

        for(int i=0;i<outPutFiles.size();i++)
        {

            File file = new File(outPutFiles.get(i));
            Uri fileURI = FileProvider.getUriForFile(
                    getApplicationContext(),
                    getApplicationContext()
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);
        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

        String [] mimeTypes = {"image/*", "video/*"};
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivity(Intent.createChooser(intent,"Sharing "+outPutFiles.size()+" files.."));
    }

    public void myDownloads(View view) {
        Intent in=new Intent(Insta_Downloader.this, ViewFiles_GridView.class);
        in.putExtra("title","DOWNLOADS");
        in.putExtra("path",Constants.INSTA_DOWNLOADS_FILES_PATH);
        startActivity(in);
    }



    public void openInstagram(View view) {
        gotoinstagram();
    }

    public void gotoinstagram()
    {

        Uri uri = Uri.parse("http://instagram.com");
        Intent likeIng = new Intent(Intent.ACTION_VIEW, uri);

        likeIng.setPackage("com.instagram.android");

        try {
            startActivity(likeIng);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("http://instagram.com")));
        }

    }

    public void videoDownloadComplete(String path)
    {
        bottom_bar_top.setVisibility(View.VISIBLE);
        bottom_bar.setVisibility(View.VISIBLE);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 900, 0);
        anim2.setDuration(400);
        bottom_bar_top.setAnimation(anim2);
        bottom_bar.setAnimation(anim2);

        progres_layout.setVisibility(View.GONE);
        downloaded_card_2.setVisibility(View.GONE);


        Glide.with(getApplicationContext())
                .load(profilePicUrl)
                .apply(new RequestOptions().circleCrop())
                .into(downloaded_profilepic);

        downloaded_head.setText(username);

        String Title = StringEscapeUtils.unescapeJava(description);
        System.out.println("CONVERTED DESC: "+Title);

        downloaded_desc.setText(Title);


        System.out.println("FILENAME "+path);


        if(path.endsWith(".mp4") )
        {
            duration_tv.setVisibility(View.VISIBLE);
            play_button.setVisibility(View.VISIBLE);

            try{
                duration_tv.setText(getDuration(path));
            }
            catch (Exception e){
               System.out.println("Error geting duration: "+e);
               showErrorDiolog();
               e.printStackTrace();
            }

        }
        else {
            play_button.setVisibility(View.GONE);
            duration_tv.setVisibility(View.GONE);
        }

        Glide
                .with(Insta_Downloader.this)
                .load(new File(path))
                .fitCenter()
                .into(image_thumbnail);

        if(outPutFiles.size()>1)
        {
            multipost_logo.setVisibility(View.VISIBLE);

        }
        else{
            multipost_logo.setVisibility(View.GONE);
        }


        if(!isAlreadyAvailable)
        {
            try {
                DownloadRecords.new_addRecords(link_edit_text.getText().toString(),outPutFiles,profilePicUrl,username,description);
            } catch (IOException | JSONException e) {
                e.printStackTrace();
                showErrorDiolog();
                System.out.println("Error in addding records: "+e);
            }
        }

        isAlreadyAvailable=false;



    }



    public void download() throws JSONException
    {

        if(link_edit_text.getText().toString().trim().equals(""))
        {
            Toast.makeText(getApplicationContext(),"Please provide URL",Toast.LENGTH_LONG).show();
            download_button.setVisibility(View.VISIBLE);

        }
        else if(link_edit_text.getText().toString().contains("https://www.instagram.com/") || link_edit_text.getText().toString().contains("https://i.instagram.com/") )
            {


        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm.isAcceptingText()) {
            imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
        }


        if(DownloadRecords.new_getLocalFileAvailability(link_edit_text.getText().toString()))
        {
            try {
                getDetails details=new getDetails();
                details.execute();
                showPasteURLLayout(false);
            }catch (Exception e)
            {
                System.out.println("Error while initiating Already Downloaded: "+e);
                showErrorDiolog();
                e.printStackTrace();
            }

            isAlreadyAvailable=true;

        }
        else{

            isAlreadyAvailable=false;

            try {
                downloadVideo(link_edit_text.getText().toString());
            }catch (Exception e)
            {
                System.out.println("Error while initiating Download: "+e);
                showErrorDiolog();
                e.printStackTrace();
            }
        }






        //InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);




        }
        else{
            Toast.makeText(getApplicationContext(),"Invalid URL",Toast.LENGTH_LONG).show();
            download_button.setVisibility(View.VISIBLE);
        }



    }


    public void download(View view) {

        try {
            download_button.setVisibility(View.GONE);
            download();
        }catch (Exception e)
        {
            System.out.println("Error while Downloading: "+e);
            showErrorDiolog();
            e.printStackTrace();
        }

    }

    public void showErrorDiolog(){
        error_layout.setVisibility(View.VISIBLE);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 400, 0);
        anim2.setDuration(400);
        error_layout.setAnimation(anim2);


        progres_layout.setVisibility(View.GONE);
        bottom_bar.setVisibility(View.GONE);
        bottom_bar_top.setVisibility(View.GONE);
        downloaded_card_2.setVisibility(View.GONE);


        showPasteURLLayout(false);

    }

    @Override
    public void onInternetConnectivityChanged(boolean isConnected) {

        //Toast.makeText(getApplicationContext(),isConnected+"",Toast.LENGTH_SHORT).show();

        if(isConnected)
        {
            no_internet_layout.setVisibility(View.GONE);

            preloader.setVisibility(View.VISIBLE);

            if(isLoggedIn())
            {
                enableDownload();

                getStories();

                username_tv.setVisibility(View.VISIBLE);
                user_profile_picImage.setVisibility(View.VISIBLE);

//                if (!TextUtils.isEmpty(user_id)) {
//                    new GetUserInfo(user_id).execute();
//                } else {
//                    changeFragment(new StoriesFragment());
//                }

            }
            else{
                showLogin();
            }

        }
        else{

            if(!isConnected())
            {
                no_internet_layout.setVisibility(View.VISIBLE);
                hideAllViews();
            }


        }

//        if (isConnected) {
//            alertDialog = new AlertDialog.Builder(this).create();
//            alertDialog.setTitle(" internet is connected or not");
//            alertDialog.setMessage("connected");
//            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK",
//                    new DialogInterface.OnClickListener() {
//                        public void onClick(DialogInterface dialog, int which) {
//                            dialog.dismiss();
//                        }
//                    });
//            alertDialog.show();
//
//        }
//        else {
//            alertDialog = new AlertDialog.Builder(this).create();
//            alertDialog.setTitle("internet is connected or not");
//            alertDialog.setMessage("not connected");
//            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK",
//                    new DialogInterface.OnClickListener() {
//                        public void onClick(DialogInterface dialog, int which) {
//                            dialog.dismiss();
//                        }
//                    });
//            alertDialog.show();
//
//        }

    }

    private void enableDownload() {
        hideAllViews();


        user_profile_picImage.setVisibility(View.VISIBLE);
        username_tv.setVisibility(View.VISIBLE);
        showPasteURLLayout(true);
    }

    private void hideAllViews() {
        bottom_bar_login.setVisibility(View.GONE);
        bottom_bar_top_login.setVisibility(View.GONE);
        bottom_bar_top.setVisibility(View.GONE);
        bottom_bar.setVisibility(View.GONE);
        paste_url_layout.setVisibility(View.GONE);
        progres_layout.setVisibility(View.GONE);
        paste_text.setVisibility(View.GONE);
        clear_text.setVisibility(View.GONE);
        openInstaBTN.setVisibility(View.GONE);
        stories_layout.setVisibility(View.GONE);

        try {

            if(signinBottomFragment!=null){
                signinBottomFragment.dismiss();
                signinBottomFragment=null;
            }


        }  catch (IllegalStateException ignore) {

        }catch (Exception e) {
            e.printStackTrace();
        }

    }


    public void showLogin()
    {


        //signinBottomFragment.show(getSupportFragmentManager(), signinBottomFragment.getTag());

        try {


            if (signinBottomFragment==null) {
                signinBottomFragment=new Instadownloader_signin();
                signinBottomFragment.setCancelable(false);
                signinBottomFragment.show(this.getSupportFragmentManager(),
                        signinBottomFragment.getTag());
            }


        } catch (IllegalStateException ignored) {

        }catch (Exception e) {
          e.printStackTrace();
        }

        showPasteURLLayout(false);

        if(isLoginExpired){
            AppNotice autoLogoutNotice=new AppNotice(Insta_Downloader.this);
            autoLogoutNotice.showAutoLogoutPopup();
        }

        //bottom_bar_login.setVisibility(View.VISIBLE);
        //bottom_bar_top_login.setVisibility(View.VISIBLE);

       // TranslateAnimation anim1 = new TranslateAnimation(0, 0, 900, 0);
       // anim1.setDuration(400);
        //bottom_bar_login.setAnimation(anim1);
       // bottom_bar_top_login.setAnimation(anim1);

    }

    public boolean isLoggedIn()
    {

        boolean result=false;

        if(SharedPrefs.getStringPreference(App.getAppContext(), "userid")!=null){

            if( SharedPrefs.getStringPreference(App.getAppContext(), "userid").length()<4)
            {
                System.out.println("isLoggedIn = False UserID: "+ SharedPrefs.getStringPreference(App.getAppContext(), "userid"));

                result=false;

            }else{
                System.out.println("isLoggedIn = True UserID: "+ SharedPrefs.getStringPreference(App.getAppContext(), "userid"));

                result=true;
            }

        }
        else{
            result=false;

            System.out.println("isLoggedIn = False UserID: Not Found");

        }

        return result;
    }


    public void clearText(View view) {
        link_edit_text.setText("");
    }

    public void pasteFromClipboard(View view) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        if(clipboard.getPrimaryClip()!=null)
        {
            if(clipboard.getText().toString().contains("https://www.instagram.com/") || clipboard.getText().toString().contains("https://i.instagram.com/") )
            {
                postURL=clipboard.getText().toString();
                link_edit_text.setText("");
                link_edit_text.setText(clipboard.getText().toString());
            }
            else{
                Toast.makeText(getApplicationContext(),"Invalid link",Toast.LENGTH_SHORT).show();
            }
        }
        else{
            Toast.makeText(getApplicationContext(),"Nothing to paste",Toast.LENGTH_SHORT).show();
        }



    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public String getInternetSpeed(){

        String speed="1";

        ConnectivityManager manager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);


        //For 3G check
        boolean is3g = manager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE)
                .isConnectedOrConnecting();
        //For WiFi Check
        boolean isWifi = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)
                .isConnectedOrConnecting();

        if(is3g)
        {
            NetworkCapabilities nc = manager.getNetworkCapabilities(manager.getActiveNetwork());
            int  downSpeed = nc.getLinkDownstreamBandwidthKbps();
            int upSpeed = nc.getLinkUpstreamBandwidthKbps();

            speed=String.valueOf(upSpeed/8000);
        }
        else{
//            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//            int linkSpeed = wifiManager.getConnectionInfo().getRssi();
//            int level = WifiManager.calculateSignalLevel(linkSpeed, 5);
//            speed=String.valueOf(level);

            NetworkCapabilities nc = manager.getNetworkCapabilities(manager.getActiveNetwork());
            int  downSpeed = nc.getLinkDownstreamBandwidthKbps();
            int upSpeed = nc.getLinkUpstreamBandwidthKbps();

            speed=String.valueOf(upSpeed/8000);
        }

        return speed;

    }

    private void downloadVideo(String videoUrl){
       // Toast.makeText(this, videoUrl, Toast.LENGTH_SHORT).show();
        new Insta_Downloader.downloadFIle(videoUrl).execute();
    }

    public void login(View view) {
        loginToIntragram();
    }

    public void loginToIntragram(){
        Intent intent =new Intent(this, InstagramOfficalLoginActivity.class);
        startActivity(intent);
    }

    public void goBack(View view) {
        Intent intent =new Intent(this, HomeActivity.class);
        startActivity(intent);
    }

    public void viewProfile(View view) {
        final String[] Options = {"View profile", "Logout"};
        AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
       // window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if(which == 0){
                    Toast.makeText(getApplicationContext(), "View Profile", Toast.LENGTH_LONG).show();

                     String intentURL="https://www.instagram.com/_u/"+presentUserName;

                    Uri uri = Uri.parse(intentURL);
                    Intent likeIng = new Intent(Intent.ACTION_VIEW, uri);
                    likeIng.setPackage("com.instagram.android");
                    try {
                        startActivity(likeIng);
                    } catch (ActivityNotFoundException e) {
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse(intentURL)));

                        e.printStackTrace();
                    }


                }else if(which == 1){
                   // Toast.makeText(getApplicationContext(), "Log out", Toast.LENGTH_LONG).show();
                    logoutUser();

                }
            }
        });

        window.show();
    }

    private void logoutUser() {

        System.out.println("Logout Initiated");

        String UserID= SharedPrefs.getStringPreference(App.getAppContext(), "userid");

//        SharedPreferences settings = App.getAppContext().getSharedPreferences("Rado", Context.MODE_PRIVATE);
//        settings.edit().remove("userid").commit();

//        SharedPreferences settings = App.getAppContext().getSharedPreferences("Rado", Context.MODE_PRIVATE);
//        settings.edit().clear().commit();
//
//        getSharedPreferences("Rado", 0).edit().clear().commit();
        SharedPrefs.clearPref(App.getAppContext());

//        SharedPreferences preferences = getSharedPreferences("Rado", 0);
//        preferences.edit().remove(UserID).commit();

        hideAllViews();
        username_tv.setVisibility(View.GONE);
        System.out.println("HIDING");
        user_profile_picImage.setVisibility(View.GONE);
        showLogin();
    }

    public void trimAndShare(View view) {
        Toast.makeText(getApplicationContext(),""+FilePath,Toast.LENGTH_LONG).show();
        System.out.println(outPutFiles);
        System.out.println(outPutFiles.size());
    }


    private class downloadFIle extends AsyncTask<String, Integer, String> {
        String urlString;
        //ProgressDialog progressDialog;

        private downloadFIle(String url) {
            this.urlString = url;
        }

        protected void onPreExecute() {
            super.onPreExecute();
//            progressDialog = new ProgressDialog(Insta_Downloader.this);
//            progressDialog.setMessage("Downloading ...");
//            progressDialog.setProgressStyle(1);
//            progressDialog.setCanceledOnTouchOutside(false);
//            progressDialog.setMax(100);
//            progressDialog.show();
            //Toast.makeText(getActivity(), "Downloading video....", Toast.LENGTH_SHORT).show();
        }

        protected String doInBackground(String... args) {

            int count;
            type = false;
            try {
                String strCaption = null;


                HttpURLConnection httpConn = (HttpURLConnection) new URL(urlString).openConnection();
                httpConn.setRequestMethod(HttpGet.METHOD_NAME);
                httpConn.setRequestProperty("accept-encoding", "gzip, deflate, br");
                httpConn.setRequestProperty("x-ig-capabilities", "3w==");
                httpConn.setRequestProperty(HttpHeaders.ACCEPT_LANGUAGE, "en-GB,en-US;q=0.8,en;q=0.6");
//                httpConn.setRequestProperty(HTTP.USER_AGENT, "Instagram 9.5.2 (iPhone7,2; iPhone OS 9_3_3; en_US; en-US; scale=2.00; 750x1334) AppleWebKit/420+");
                httpConn.setRequestProperty(HttpHeaders.ACCEPT, "*/*");
                httpConn.setRequestProperty(HttpHeaders.REFERER, "https://www.instagram.com/");
                httpConn.setRequestProperty("authority", "i.instagram.com/");
                if (getUserId() == null) {
                    setUserId(SharedPrefs.getStringPreference(App.getAppContext(), "userid"));
                }
                if (getSessionid() == null) {
                    setSessionId(SharedPrefs.getStringPreference(App.getAppContext(), "sessionid"));
                }
                httpConn.setRequestProperty(SM.COOKIE, "ds_user_id=" + getUserId() + "; sessionid=" + getSessionid() + ";");
                int responseCode = httpConn.getResponseCode();
                System.out.println("RESPONSE_CODE: "+responseCode);


//                Document response = Jsoup.connect(urlString)
//                        .header("accept-encoding", "gzip, deflate, br")
//                        .header("x-ig-capabilities", "3w==")
//                        .header(HttpHeaders.ACCEPT_LANGUAGE, "en-GB,en-US;q=0.8,en;q=0.6")
////                        .header(HTTP.USER_AGENT, "Instagram 9.5.2 (iPhone7,2; iPhone OS 9_3_3; en_US; en-US; scale=2.00; 750x1334) AppleWebKit/420+")
//                        .header(HttpHeaders.ACCEPT, "*/*")
//                        .header(HttpHeaders.REFERER, "https://www.instagram.com/")
//                        .header("authority", "i.instagram.com/")
//                        .header(SM.COOKIE, "ds_user_id=" + getUserId() + "; sessionid=" + getSessionid() + ";")
//                        .get();


                Log.d("BEFORE123", "doInBackground: ");


                String result=null;
                try{
                    result = buildResultString(httpConn);
                    validLink_runtimeValidation=true;
                }
                catch (Exception e)
                {
                    System.out.println("Error with link: "+e);
                    validLink_runtimeValidation=false;



                    runOnUiThread(new Runnable() {
                        public void run() {
                            download_button.setVisibility(View.VISIBLE);
                            link_edit_text.setText("");
                            Toast.makeText(getApplicationContext(),"Invalid link",Toast.LENGTH_LONG).show();
                        }
                    });

                }

//                String result=response.toString();
//                InputStream inputStream;
//                int status = httpConn.getResponseCode();
//
//                if (status != HttpURLConnection.HTTP_OK)  {
//                    inputStream = httpConn.getErrorStream();
//                }
//                else  {
//                    inputStream = httpConn.getInputStream();
//                }
//                String result;
//                try (Scanner scanner = new Scanner(inputStream)) {
//                    result = scanner.useDelimiter("\\A").next();
////                    System.out.println(responseBody);
//                }
//                System.out.println("result : "+result);
////                String result=responseBody;




//                if (urlString == null) urlString = "";
//                Document doc = Jsoup.connect(urlString).get();
                URL url = null;
//                String html = doc.toString();
                String html=result;

                System.out.println("HTML : "+html);

//                int descriptionStartIndex=html.indexOf("\"title\":");
//                int descriptionEndIndex=html.indexOf("\"",descriptionStartIndex+10);
//                int usernameStartIndex=html.lastIndexOf("\"username\":\"",descriptionStartIndex);
//                int usernameEndIndex=html.indexOf("\"",usernameStartIndex+12);
//                int profilePicUrlStartIndex=html.lastIndexOf("\"profile_pic_url\"",descriptionStartIndex);
//                int profilePicUrlEndIndex=html.indexOf("\"",profilePicUrlStartIndex+19);
//                username=result.substring(usernameStartIndex,usernameEndIndex);
//                description=result.substring(descriptionStartIndex,descriptionEndIndex);
//                profilePicUrl=result.substring(profilePicUrlStartIndex,profilePicUrlEndIndex);
//                profilePicUrl = profilePicUrl.replace("\\u0026", "&");


//                Log.d("BEFORE123", "doInBackground: ");
//
//                int mainStartIndex=html.indexOf("\"edge_media_to_caption\":");
//                int descriptionStartIndex=html.indexOf("\"text\":",mainStartIndex);
//                descriptionStartIndex+=8;
//                int descriptionEndIndex=html.indexOf("\"",descriptionStartIndex);
//                int usernameRefIndex=html.indexOf("\"title\":");
//                int usernameStartIndex=html.lastIndexOf("\"username\":\"",usernameRefIndex);
//                usernameStartIndex+=12;
//                int usernameEndIndex=html.indexOf("\"",usernameStartIndex);
//                int profilePicUrlStartIndex=html.lastIndexOf("\"profile_pic_url\"",usernameRefIndex);
//                profilePicUrlStartIndex+=19;
//                int profilePicUrlEndIndex=html.indexOf("\"",profilePicUrlStartIndex);
//                username=result.substring(usernameStartIndex,usernameEndIndex);
//                if(descriptionStartIndex==7){
//                    description="";
//                } else{
//                    description=result.substring(descriptionStartIndex,descriptionEndIndex);
//                }
//
//                profilePicUrl=result.substring(profilePicUrlStartIndex,profilePicUrlEndIndex);
//                profilePicUrl = profilePicUrl.replace("\\u0026", "&");
//                System.out.println("username:"+username+" description:"+description+" "+"profilePicUrl:"+profilePicUrl);
//
//                Log.d("BEFORE123", "doInBackground: ");


//                int mainStartIndex=html.indexOf("\"edge_media_to_caption\":");
//                int descriptionStartIndex=html.indexOf("\"text\":",mainStartIndex);
//                descriptionStartIndex+=8;
//                int descriptionEndIndex=html.indexOf("\"",descriptionStartIndex);
//                int usernameRefIndex=html.indexOf("\"title\":");
//                int usernameStartIndex;
//                if(usernameRefIndex==-1){
//                    usernameRefIndex=html.length();
//                }
//                usernameStartIndex=html.lastIndexOf("\"username\":\"",usernameRefIndex);
//                usernameStartIndex+=12;
//                int usernameEndIndex=html.indexOf("\"",usernameStartIndex);
//                int profilePicUrlStartIndex=html.lastIndexOf("\"profile_pic_url\"",usernameRefIndex);
//                profilePicUrlStartIndex+=19;
//                int profilePicUrlEndIndex=html.indexOf("\"",profilePicUrlStartIndex);
//                username=result.substring(usernameStartIndex,usernameEndIndex);
//                if(descriptionStartIndex==7){
//                    description="";
//                } else{
//                    description=result.substring(descriptionStartIndex,descriptionEndIndex);
//                }
//
//                profilePicUrl=result.substring(profilePicUrlStartIndex,profilePicUrlEndIndex);
//                profilePicUrl = profilePicUrl.replace("\\u0026", "&");
//                System.out.println("username:"+username+" description:"+description+" "+"profilePicUrl:"+profilePicUrl);
//
//
//
//                File file=null;



                int mainStartIndex=html.indexOf("\"edge_media_to_caption\":");
                int descriptionStartIndex=html.indexOf("\"text\":",mainStartIndex);
                descriptionStartIndex+=8;
                int descriptionEndIndex=html.indexOf("\"",descriptionStartIndex);
                int usernameRefIndex=html.indexOf("\"edge_media_to_sponsor_user\"");
                int usernameStartIndex;
//                if(usernameRefIndex==-1){
//                    usernameRefIndex=html.length();
//                }
                usernameStartIndex=html.indexOf("\"username\":\"",usernameRefIndex);
                usernameStartIndex+=12;
                int usernameEndIndex=html.indexOf("\"",usernameStartIndex);
                int profilePicUrlStartIndex=html.indexOf("\"profile_pic_url\"",usernameRefIndex);
                profilePicUrlStartIndex+=19;
                int profilePicUrlEndIndex=html.indexOf("\"",profilePicUrlStartIndex);
                username=html.substring(usernameStartIndex,usernameEndIndex);
                if(descriptionStartIndex==7){
                    description="";
                } else{
                    description=html.substring(descriptionStartIndex,descriptionEndIndex);
                  //  description=description.replaceAll("\\\\", " \\\\");
                }

                profilePicUrl=html.substring(profilePicUrlStartIndex,profilePicUrlEndIndex);
                profilePicUrl = profilePicUrl.replace("\\u0026", "&");
                System.out.println("username:"+username+" description:"+description+" "+"profilePicUrl:"+profilePicUrl);

                if(validLink_runtimeValidation)
                {
                    runOnUiThread(new Runnable() {

                        @Override
                        public void run() {

                            setDownloadCardData();

                        }
                    });
                }

//                System.out.println("out123: "+html.indexOf("vijayviruz"));
//                for(int i=0;i<html.length();i+=200){
//                    if(html.length()<i+200){
//                        System.out.println(html.substring(i,html.length()));
//                        break;
//                    }
//                    System.out.println(html.substring(i,i+200));
//                }



                //
                //	url = new URL(urlVid);
                //	type =false;
                //}else {
                // for image url

                int htmlLength=html.length();
                int index;
                int buffer;
                String urlImage=null;
                int image_index = html.indexOf("display_url");
                if(image_index==-1){
                    image_index=htmlLength;
                }
                int video_index=html.indexOf("video_url");
                if(video_index==-1){
                    video_index=htmlLength;
                }
                if(image_index<video_index){
                    index=image_index;
                    buffer=13;
                }else{
                    index=video_index;
                    buffer=11;
                }
                Log.d("Error:",String.valueOf(index));
                while(index<htmlLength){
                    index += buffer;
                    int start = html.indexOf("\"", index);
                    start += 1;
                    int end = html.indexOf("\"", start);
                    urlImage = html.substring(start, end);
                    urlImage = urlImage.replace("\\u0026", "&");
                    System.out.println("123456!!"+urlImage);
                    array.add(urlImage);
//                        index=html.indexOf("display_url",end);
                    image_index = html.indexOf("display_url",index);
                    if(image_index==-1){
                        image_index=htmlLength;
                    }
                    video_index=html.indexOf("video_url",index);
                    if(video_index==-1){
                        video_index=htmlLength;
                    }
                    if(image_index<video_index){
                        index=image_index;
                        buffer=13;
                    }else{
                        index=video_index;
                        buffer=11;
                    }
                    Log.d("Error:",String.valueOf(index));
                }
//                    index += 13;
//                    int start = html.indexOf("\"", index);
//                    start += 1;
//                    int end = html.indexOf("\"", start);
//                    String urlImage = html.substring(start, end);
//                    urlImage = urlImage.replace("\\u0026", "&");






                downloadImagesInArrayList(array);






//                System.out.println("out123: "+html.indexOf("vijayviruz"));
//                    for (int i = 0; i < html.length(); i += 200) {
//                        if (html.length() < i + 200) {
//                            System.out.println(html.substring(i, html.length()));
//                            break;
//                        }
//                        System.out.println(html.substring(i, i + 200));
//                    }
//
//                    String urlVid = null;
//
//                    //for video
//                    int indexVid = html.indexOf("\"video_url\"");
//                    indexVid += 11;
//                    int startVid = html.indexOf("\"", indexVid);
//                    startVid += 1;
//                    int endVid = html.indexOf("\"", startVid);
//
//                    urlVid = html.substring(startVid, endVid);
//                    urlVid = urlVid.replace("\\u0026", "&");
//                    if (urlVid.equalsIgnoreCase("en")) {
//                        //
//                        //	url = new URL(urlVid);
//                        //	type =false;
//                        //}else {
//                        // for image url
//
//                        array.clear();
//                        String urlImage=null;
//                        int index = html.indexOf("display_url");
//
//                        while(index!=-1){
//
//                            index += 13;
//                            int start = html.indexOf("\"", index);
//                            start += 1;
//                            int end = html.indexOf("\"", start);
//                            urlImage = html.substring(start, end);
//                            urlImage = urlImage.replace("\\u0026", "&");
//                            System.out.println("123456!!"+urlImage);
//                            array.add(urlImage);
//                            index=html.indexOf("display_url",end);
//                        }
//
//                        if(array.size()>1){
//                            array.remove(0);
//                        }
//                        urlImage=array.get(0);
//                        System.out.println("Received Count: "+array.size());
//
//
////                        int index = html.indexOf("display_url");
////                        index += 13;
////                        int start = html.indexOf("\"", index);
////                        start += 1;
////                        int end = html.indexOf("\"", start);
////                        //                System.out.println("start:"+start+ "end:"+ end);
////                        String urlImage = html.substring(start, end);
////                        urlImage = urlImage.replace("\\u0026", "&");
//
//                        type = false;
//                        url = new URL(urlImage);
//
//                    } else {
//
//                        url = new URL(urlVid);
//                        type = true;
//                    }
//
//                    System.out.println("URL: " + urlVid);
//
//                    // true is for video and false is image
//
//
//                    //for caption
//                    int indexcaption = html.indexOf("edge_media_to_caption");
//                    indexcaption += 53;
//
//                    int startCaption = html.indexOf("\"", indexcaption);
//                    startCaption += 1;
//                    int endCaption = html.indexOf("\"", startCaption);
//
//                    strCaption = html.substring(startCaption, endCaption);
//
//
//                    URLConnection conection = url.openConnection();
//                    conection.connect();
//                    // getting file length
//                    int lenghtOfFile = conection.getContentLength();
//
//                    // input stream to read file - with 8k buffer
//                    InputStream input = new BufferedInputStream(url.openStream(), 8192);
//
//                    //generate a unique name
//
//                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-mm-dd-hh-mm-ss");
//                    //File myFile = null;
//
//
//                    // Output stream to write file
//
//                    File direct = new File(Constants.INSTA_DOWNLOADS_FILES_PATH);
//
////                if (!direct.exists()) {
////                    direct = new File(Environment.getExternalStorageDirectory() + "/" + GlobalConstant.SAVED_FILE_NAME);
////                    direct.mkdirs();
////                }
//
//
//                    if (!type) {
//                        fileName = "-" + System.currentTimeMillis() + ".jpg";
//                    } else {
//
//                        fileName = "-" + System.currentTimeMillis() + ".mp4";
//                    }
//
//                    file = new File(direct, fileName);
//                    if (file.exists()) {
//                        file.delete();
//                    }
//
//                    OutputStream output = new FileOutputStream(file);
//
//                    byte data[] = new byte[1024];
//
//                    long total = 0;
//
//                    while ((count = input.read(data)) != -1) {
//                        total += count;
//                        // publishing the progress....
//                        // After this onProgressUpdate will be called
//                        publishProgress(Integer.valueOf("" + ((total * 100) / lenghtOfFile)));
//
//                        // writing data to file
//                        output.write(data, 0, count);
//                    }
//
//                    // flushing output
//                    output.flush();
//
//                    // closing streams
//                    output.close();
//                    input.close();
//
//                    // add image into the database
////                edt_url.setText("");
//
////                Downloads downloads = new Downloads();
////                downloads.setUser_id("");
////                downloads.setPath(file.getAbsolutePath());
////                downloads.setUsername("");
////                if (type)
////                    downloads.setType(1);
////                else
////                    downloads.setType(0);
////                downloads.setFilename(fileName);
////                if (storyModels != null) storyModels.clear();
////                else storyModels = new ArrayList<>();
////
////
////                StoryModel storyModel = new StoryModel();
////                storyModel.setFileName(fileName);
////                storyModel.setFilePath(downloads.getPath());
////                storyModel.setId(downloads.getId());
////                storyModel.setType(downloads.getType());
////                storyModel.setSaved(true);
////                storyModels.add(storyModel);
////
////                DataObjectRepositry.dataObjectRepositry.addDownloadedData(downloads);
//
//                outPutFiles.clear();
//                outPutFiles.add(file.getAbsolutePath());
//

                return "";




            } catch (Exception e) {
                Log.e("Error", Log.getStackTraceString(e));
            }

            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);
            //circularProgress.setProgress();
            circularProgress.setCurrentProgress(values[0].doubleValue());
            custom_progress_TV.setText(String.valueOf(values[0].intValue())+"%");
        }

        protected void onPostExecute(String string) {
//            circularProgress.dismiss();

            if(outPutFiles.size()>0){    //new if logic
                FilePath=outPutFiles.get(0);
            }


                videoDownloadComplete(FilePath);



        }

        void downloadImagesInArrayList(ArrayList<String> imageUrlArray){

            int count;

            outPutFiles.clear();

            if(imageUrlArray.size()<3){
                if(imageUrlArray.size()==2 && imageUrlArray.get(1).contains(".mp4")){
                    imageUrlArray.remove(0);
                }
            }else{
                imageUrlArray.remove(0);
                if(imageUrlArray.size()>0){   //new if logic
                    for(int i=0;i<imageUrlArray.size();i++){
                        if(imageUrlArray.get(i).contains(".mp4")){
                            imageUrlArray.remove(i-1);
                        }
                    }
                }

            }


            int imageUrlArraySize=imageUrlArray.size();
            System.out.println("UrlSize:"+imageUrlArraySize);

            for(int i=0;i<imageUrlArraySize;i++){

                try {
                    URL url=new URL(imageUrlArray.get(i));
                    URLConnection conection = url.openConnection();
                    conection.connect();
                    // getting file length
                    int lenghtOfFile = conection.getContentLength();

                    // input stream to read file - with 8k buffer
                    InputStream input = new BufferedInputStream(url.openStream(), 8192);

                    //generate a unique name

                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-mm-dd-hh-mm-ss");
                    //File myFile = null;

                    File direct = new File(Constants.INSTA_DOWNLOADS_FILES_PATH);
                    if (!direct.exists()) {
                        direct.mkdirs();
                    }

                    String fileName = null;
                    if (imageUrlArray.get(i).contains(".jpg")) {
                        fileName = username + "-" + System.currentTimeMillis()+"-"+i+".jpg";
                    } else {
                        fileName = username + "-" + System.currentTimeMillis()+"-"+i+".mp4";
                    }

                    File file = new File(direct, fileName);
                    if (file.exists()) {
                        file.delete();
                    }

                   outPutFiles.add(file.getAbsolutePath());

                    OutputStream output = null;

                    output = new FileOutputStream(file);


                    byte data[] = new byte[1024];

                    long total = 0;

                    while ((count = input.read(data)) != -1) {
                        total += count;
                        // publishing the progress....
                        // After this onProgressUpdate will be called
                        publishProgress(Integer.valueOf("" + (((total * 100) / (lenghtOfFile*imageUrlArraySize))+((100/imageUrlArraySize)*i))));

                        // writing data to file
                        output.write(data, 0, count);
                    }

                    // flushing output
                    output.flush();

                    // closing streams
                    output.close();
                    input.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }  //For loop end


        }    //

    }

    private void setDownloadCardData() {

        showPasteURLLayout(false);

        progres_layout.setVisibility(View.VISIBLE);
        downloaded_card_2.setVisibility(View.VISIBLE);

        TranslateAnimation anim1 = new TranslateAnimation(0, 0, 900, 0);
        anim1.setDuration(200);
        progres_layout.setAnimation(anim1);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 900, 0);
        anim2.setDuration(400);
        downloaded_card_2.setAnimation(anim2);

        downloaded_head_2.setText(username);
        downloaded_desc_2.setText(StringEscapeUtils.unescapeJava(description));


//        GlideApp
//                .with(Insta_Downloader.this)
//                .load(profilePicUrl)
//                .fitCenter()
//                .into(image_thumbnail_2);

        Glide.with(Insta_Downloader.this)
                .load(profilePicUrl)
                .apply(new RequestOptions().fitCenter())
                //.apply(new RequestOptions().circleCrop())
                .into(image_thumbnail_2);

    }

    private String getDuration(String path)
    {
        MediaPlayer mp = MediaPlayer.create(this, Uri.fromFile(new File(path)));
        int duration = mp.getDuration();
        mp.release();
        /*convert millis to appropriate time*/
        return String.format("%d min, %d sec",
                TimeUnit.MILLISECONDS.toMinutes(duration),
                TimeUnit.MILLISECONDS.toSeconds(duration) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration))
        );
    }


    private static class updateRecords extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            try {
                if(DownloadRecords.getJsonFile_Availability())
                {
                    try {
                         DownloadRecords.new_updateRecords();
                    } catch (IOException e) {
                        e.printStackTrace();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

//            if(DownloadRecords.getJsonFile_Availability())
//            {
//                try {
//                   // DownloadRecords.updateRecords();
//                    DownloadRecords.addRecords("testurl2","testpath2");
//                } catch (IOException e) {
//                    e.printStackTrace();
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//
//            }


        }
    }

    private class getDetails extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            try {
                if(DownloadRecords.getJsonFile_Availability())
                {
                    try {
                        details=DownloadRecords.getUrlDetails(link_edit_text.getText().toString());
                        // DownloadRecords.addRecords("testurl2","testpath2");
                    } catch (IOException e) {
                        e.printStackTrace();
                        showErrorDiolog();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        showErrorDiolog();
                        System.out.println("Erro getting url details");
                    }

                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try{
                profilePicUrl=details.get(1);
                username=details.get(2);
                description=details.get(3);
                //description=description.replaceAll("\\\\", " \\\\");

                bottom_head.setText("Already Downloaded");

                outPutFiles.clear();
                outPutFiles=DownloadRecords.new_getLocalFileDetails(link_edit_text.getText().toString());

                FilePath=outPutFiles.get(0);
                videoDownloadComplete(FilePath);

            }
            catch (Exception e)
            {
                System.out.println("Error in fetched details from JSON: "+e);
                showErrorDiolog();
            }








        }
    }



    public void closeDownloadCompleteLayout(View view) {

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 1300);
        anim2.setDuration(200);
        bottom_bar_top.setAnimation(anim2);
        bottom_bar.setAnimation(anim2);

        bottom_bar_top.setVisibility(View.GONE);
        bottom_bar.setVisibility(View.GONE);


        showPasteURLLayout(true);


    }



    public void openViewer(View view) {

        if(FilePath.endsWith(".mp4"))
        {

            if(outPutFiles.size()>1)
            {
                Intent in=new Intent(Insta_Downloader.this,ViewFiles_GridView.class);
                in.putExtra("title","DOWNLOADS");
                in.putExtra("path",Constants.INSTA_DOWNLOADS_FILES_PATH);
                startActivity(in);
            }
            else{
                Intent in=new Intent(Insta_Downloader.this, VideoViewerActivity.class);
                in.putExtra("path",FilePath);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(in);
            }
        }
        else{


            if(outPutFiles.size()>1)
            {
                Intent in=new Intent(Insta_Downloader.this,ViewFiles_GridView.class);
                in.putExtra("title","DOWNLOADS");
                in.putExtra("path",Constants.INSTA_DOWNLOADS_FILES_PATH);
                startActivity(in);
            }
            else{
                Intent in=new Intent(Insta_Downloader.this, ImageViewerActivity.class);
                in.putExtra("path",FilePath);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(in);
            }
        }
    }

    public void showPasteURLLayout(boolean show)
    {

        if(show)
        {
            paste_url_layout.setVisibility(View.VISIBLE);
            clear_text.setVisibility(View.VISIBLE);
            paste_text.setVisibility(View.VISIBLE);
            openInstaBTN.setVisibility(View.VISIBLE);
            //download_avi.setVisibility(View.GONE);
            download_button.setVisibility(View.VISIBLE);
            stories_layout.setVisibility(View.VISIBLE);
        }
        else{
            paste_url_layout.setVisibility(View.GONE);
            clear_text.setVisibility(View.GONE);
            paste_text.setVisibility(View.GONE);
            openInstaBTN.setVisibility(View.GONE);
            //download_avi.setVisibility(View.VISIBLE);
            stories_layout.setVisibility(View.GONE);
        }

    }

    private class getUserDetails extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            try {
                if(DownloadRecords.getJsonFile_Availability())
                {
                    try {
                        user_details=DownloadRecords.getUserDetails();
                        // DownloadRecords.addRecords("testurl2","testpath2");
                    } catch (JSONException e) {
                        e.printStackTrace();
                        System.out.println("Erro getting user details");
                        showErrorDiolog();
                    }

                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            username_tv.setText(user_details.get(0));

            presentUserName=user_details.get(0);

            Glide.with(getApplicationContext())
                    .load(user_details.get(1))
                    .apply(new RequestOptions().circleCrop())
                    .into(user_profile_picImage);

            username_tv.setVisibility(View.VISIBLE);
            user_profile_picImage.setVisibility(View.VISIBLE);


        }
    }


    private class addUserDetails extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            String username=paths[0];
            String profilePicURL=paths[1];

            try {
                if(DownloadRecords.getJsonFile_Availability())
                {
                    try {

                        DownloadRecords.addUserDetails(username,profilePicURL);

                    } catch (JSONException | IOException e) {
                        e.printStackTrace();
                        System.out.println("Erro adding user details");
                        showErrorDiolog();
                    }

                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

//            Glide.with(getApplicationContext())
//                    .load(user_details.get(1))
//                    .apply(new RequestOptions().circleCrop())
//                    .into(user_profile_picImage);


        }
    }


    //for Stories

    @Override
    public void onBackPressed() {
        goBack(null);
    }

    public void changeFragment(Fragment targetFragment) {

        try{

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frame_container, targetFragment, "fragment")
                    .addToBackStack(null)
                    .setTransitionStyle(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                    .commit();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            hidePreloader(false);
        }


    }



    private class GetUserInfo extends AsyncTask<Void, String, String> {

        String url = "https://i.instagram.com/api/v1/users/";
        String userid = "";
        String end_url = "/info/";
        String final_url = "";

        public GetUserInfo(String userid) {
            this.userid = userid;
            this.final_url = url + userid + end_url;
        }

        @Override
        protected String doInBackground(Void... params) {
            HttpClient httpClient = new DefaultHttpClient();
            HttpGet httpGet = new HttpGet(final_url);
            try {
                HttpResponse response = httpClient.execute(httpGet);
                HttpEntity httpEntity = response.getEntity();
                return EntityUtils.toString(httpEntity);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String response) {
            super.onPostExecute(response);
            // hideLoading();
            if (response != null) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    Log.d("response", jsonObject.toString());
                    String _username = "", full_name = "", profile_pic = "", bio = "", followed_by = "", follows = "", media = "";

                    if (jsonObject.has("user")) {

                        JSONObject usersObject = jsonObject.getJSONObject("user");
                        if (usersObject.has("username"))
                            _username = usersObject.getString("username");

                        if (usersObject.has("full_name"))
                            full_name = usersObject.getString("full_name");

                        if (usersObject.has("profile_pic_url"))
                            profile_pic = usersObject.getString("profile_pic_url");

                        if (usersObject.has("follower_count"))
                            followed_by = usersObject.getString("follower_count");

                        if (usersObject.has("following_count"))
                            follows = usersObject.getString("following_count");

                        if (usersObject.has("media_count"))
                            media = usersObject.getString("media_count");

                        if (usersObject.has("biography"))
                            bio = usersObject.getString("biography");

                        PreferencesManager.savePref(GlobalConstant.USERNAME, _username);
                        PreferencesManager.savePref(GlobalConstant.PROFILE_PIC, profile_pic);
                        PreferencesManager.savePref(GlobalConstant.FULL_NAME, full_name);
                        PreferencesManager.savePref(GlobalConstant.BIO, bio);
                        PreferencesManager.savePref(GlobalConstant.FOLLOWED_BY, followed_by);
                        PreferencesManager.savePref(GlobalConstant.FOLLOWS, follows);
                        PreferencesManager.savePref(GlobalConstant.MEDIA, media);

                        Integer existinguserId = -1;
//                        existinguserId = DataObjectRepositry.dataObjectRepositry.checkIfUserExist(_username);
                        if (existinguserId == null && existinguserId == -1) {

                            if (database_id != null && !database_id.isEmpty()) {
//                                DataObjectRepositry.dataObjectRepositry.updateUserNameInfo(Integer.parseInt(database_id),
//                                        _username, profile_pic);
                            }


                        } else {
//                            DataObjectRepositry.dataObjectRepositry.deleteExistingUser(existinguserId);
//                            if (database_id != null && !database_id.isEmpty()) {
//                                DataObjectRepositry.dataObjectRepositry.updateUserNameInfo(Integer.parseInt(database_id),
//                                        _username, profile_pic);
//                            }
                        }

//
//                        DrawerMenuPojo drawerMenuPojo1 = new DrawerMenuPojo();
//                        drawerMenuPojo1.setMenuName(_username);
//                        drawerMenuPojo1.setImage(R.drawable.rounded_bg);
//                        allLoginUserList.add(drawerMenuPojo1);

                        String finalProfile_pic = profile_pic;
                        String final_username = _username;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {


//                                if (finalProfile_pic != null && !TextUtils.isEmpty(finalProfile_pic))
//                                {
//                                   // Glide.with(dummy.this).load(finalProfile_pic).into(mProfileImage);
//                                }
//
//                                if (final_username != null && !TextUtils.isEmpty(final_username))
//                                  //  mUsername.setText(final_username);
////                                    StoriesFragment storiesFragment = new StoriesFragment();
////                                    Bundle bundle = new Bundle();
////                                    bundle.putParcelableArrayList("feed_list", (ArrayList<? extends Parcelable>) edgeList);
////                                    storiesFragment.setArguments(bundle);
                                try {
                                    //toolbar.setTitle("Stories");
                                    changeFragment(new StoriesFragment());
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });

                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }

            } else {
                Toast toast = Toast.makeText(getApplicationContext(), getString(R.string.some_error), Toast.LENGTH_LONG);
                toast.show();
            }
        }
    }


    public void hidePreloader(boolean status){
        if(status)
        {
            recent_stories_head.setText("Recent stories");
            preloader.setVisibility(View.GONE);
            storyRefreshBTN.setVisibility(View.GONE);
            stories_mainContent.setVisibility(View.VISIBLE);
            compress_button.setVisibility(View.VISIBLE);
        }
        else{
            recent_stories_head.setText("Couldn't load stories");
            preloader.setVisibility(View.GONE);
            storyRefreshBTN.setVisibility(View.VISIBLE);
            stories_mainContent.setVisibility(View.GONE);
            compress_button.setVisibility(View.GONE);
        }

    }

    public void noRecentStories(){

            recent_stories_head.setText("No stories found");
            storyRefreshBTN.setVisibility(View.VISIBLE);
            preloader.setVisibility(View.GONE);
        stories_mainContent.setVisibility(View.GONE);

        compress_button.setVisibility(View.GONE);

    }


    public void refreshStories(View view) {

        preloader.setVisibility(View.VISIBLE);
        recent_stories_head.setText("Fetching stories");
        storyRefreshBTN.setVisibility(View.GONE);

        if (!TextUtils.isEmpty(user_id)) {

            //showLoading();
            System.out.println("Getting USER_ID");
            new GetUserInfo(user_id).execute();
        } else {

            System.out.println("LOADING STORIES");

            changeFragment(new StoriesFragment());
            //toolbar.setTitle("Stories");
        }

    }

    public void getStories(){
        //stories

        fetchStories stories=new fetchStories();
        stories.execute();


        //stories

    }

    public boolean isConnected(){
        boolean status=true;
        ConnectivityManager mgr = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = mgr.getActiveNetworkInfo();

        if (netInfo != null) {
            if (!netInfo.isConnected()) {
               status=false;
            }
        } else {
            status=false;
        }

        return status;
    }

    public void expandStoriesView(View view) {

        if(isStoriesLayoutExpanded)
        {
            isStoriesLayoutExpanded=false;

            compressAnimation();
            compress_button.setBackgroundResource(R.drawable.expand);
        }
        else{
            isStoriesLayoutExpanded=true;
            expandAnimation();

            compress_button.setBackgroundResource(R.drawable.compress_view);

        }

    }

    private void setMargins (View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }

    private void expandAnimation(){

        ObjectAnimator animation1 = ObjectAnimator.ofFloat(head, "translationY",-2000f);
        animation1.setDuration(300);
        animation1.start();

        ObjectAnimator animation2 = ObjectAnimator.ofFloat(desc, "translationY",-1800f);
        animation2.setDuration(300);
        animation2.start();

        ObjectAnimator animation3 = ObjectAnimator.ofFloat(paste_url_layout, "translationY",-1600f);
        animation3.setDuration(300);
        animation3.start();

        ObjectAnimator animation4 = ObjectAnimator.ofFloat(clear_text, "translationY",-1400f);
        animation4.setDuration(300);
        animation4.start();

        ObjectAnimator animation5 = ObjectAnimator.ofFloat(paste_text, "translationY",-1200f);
        animation5.setDuration(300);
        animation5.start();

        ObjectAnimator animation6 = ObjectAnimator.ofFloat(openInstaBTN, "translationY",-1000f);
        animation6.setDuration(300);
        animation6.start();


        animation5.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) stories_layout.getLayoutParams();
                params.addRule(RelativeLayout.BELOW, R.id.user_profile_picImage);
                stories_layout.setLayoutParams(params);
                setMargins(stories_layout,0,230,0,0);

                recent_stories_head.setTextSize(25);
                setMargins(compress_button,0,25,0,0);

            }
        });


    }

    private void compressAnimation(){
        clear_text.setVisibility(View.INVISIBLE);
        paste_text.setVisibility(View.INVISIBLE);
        openInstaBTN.setVisibility(View.INVISIBLE);

        ObjectAnimator animation1 = ObjectAnimator.ofFloat(head, "translationY",0f);
        animation1.setDuration(100);
        //animation1.start();

        ObjectAnimator animation2 = ObjectAnimator.ofFloat(desc, "translationY",0f);
        animation2.setDuration(200);
        //animation2.start();

        ObjectAnimator animation3 = ObjectAnimator.ofFloat(paste_url_layout, "translationY",0f);
        animation3.setDuration(300);
        //animation3.start();

        ObjectAnimator animation4 = ObjectAnimator.ofFloat(clear_text, "translationY",0f);
        animation4.setDuration(100);
       // animation4.start();

        ObjectAnimator animation5 = ObjectAnimator.ofFloat(paste_text, "translationY",0f);
        animation5.setDuration(100);
        //animation5.start();

        ObjectAnimator animation6 = ObjectAnimator.ofFloat(openInstaBTN, "translationY",0f);
        animation6.setDuration(100);
        //animation6.start();

        animation5.start();
        animation6.start();
        animation4.start();

        animation5.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);

                clear_text.setVisibility(View.VISIBLE);
                paste_text.setVisibility(View.VISIBLE);
                openInstaBTN.setVisibility(View.VISIBLE);


                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) stories_layout.getLayoutParams();
                params.addRule(RelativeLayout.BELOW, R.id.clear_text);
                stories_layout.setLayoutParams(params);
                setMargins(stories_layout,0,90,0,0);
                recent_stories_head.setTextSize(18);
                setMargins(compress_button,0,0,0,0);

            }
        });



        animation4.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                animation3.start();
                animation2.start();
                animation1.start();
            }
        });


    }

    private class fetchStories extends AsyncTask<String, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected Long doInBackground(String... paths) {

            if (!TextUtils.isEmpty(user_id)) {

                //showLoading();
                System.out.println("Getting USER_ID");
                new GetUserInfo(user_id).execute();
            } else {

                System.out.println("LOADING STORIES");

                changeFragment(new StoriesFragment());
                //toolbar.setTitle("Stories");
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);



        }
    }





}
