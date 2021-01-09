package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Activity;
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
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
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


import com.arlib.floatingsearchview.FloatingSearchView;
import com.arlib.floatingsearchview.suggestions.SearchSuggestionsAdapter;
import com.arlib.floatingsearchview.suggestions.model.SearchSuggestion;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.StorySearch.SearchDataHelper;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.StorySearch.StorySuggestions;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.fragments.StoriesFragment;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.fragments.StoriesOverview;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.constants.Constants_InstaDownloader;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.utils.HtmlParser;
import com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.utils.InstaUtils;
import com.cradoapps.toolkit_for_whatsapp.Bottom_Fragment.Instadownloader_download_result;
import com.cradoapps.toolkit_for_whatsapp.Bottom_Fragment.Instadownloader_signin;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.toolkit_for_whatsapp.Utils.ActivityTransitionStyle;
import com.cradoapps.toolkit_for_whatsapp.Utils.App;
import com.cradoapps.toolkit_for_whatsapp.Utils.AppNotice;
import com.cradoapps.toolkit_for_whatsapp.Utils.BrowserHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.ClickEffectBouncer;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Utils.FirebaseAnalyticsHelper;
import com.cradoapps.toolkit_for_whatsapp.Utils.RecentGalleryRefresher;
import com.cradoapps.toolkit_for_whatsapp.Utils.SharedPrefs;
import com.cradoapps.toolkit_for_whatsapp.Widgets.Instructor_Floating_Service;
import com.cradoapps.toolkit_for_whatsapp.activity.Broadcaster.BroadcasterSettings;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;
import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.cradoapps.toolkit_for_whatsapp.activity.ImageViewerActivity;
import com.cradoapps.toolkit_for_whatsapp.activity.VideoViewerActivity;
import com.cradoapps.toolkit_for_whatsapp.activity.ViewFiles_GridView;
import com.google.android.material.navigation.NavigationView;
//import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.localpojo.DrawerMenuPojo;

import com.cradoapps.whatsapp_toolkit.R;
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
import java.security.InvalidParameterException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import antonkozyriatskyi.circularprogressindicator.CircularProgressIndicator;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;
import de.hdodenhof.circleimageview.CircleImageView;

public class Insta_Downloader extends AppCompatActivity implements InternetConnectivityListener {

    TextView head, open_insta, custom_progress_TV;
    Typeface customFont_B, customFont_L, customFont_M;
    CircularProgressIndicator circularProgress;
    RelativeLayout progres_layout;
    LinearLayout paste_url_layout;
    TextView downloaded_head_2, downloaded_desc_2;
    CardView downloaded_card_2;
    TextView error_head, error_desc, desc;
    String postURL;
    public EditText link_edit_text;
    RelativeLayout error_layout;
    AlertDialog alertDialog;
    InternetAvailabilityChecker mInternetAvailabilityChecker;
    TextView no_internet_desc;
    TextView clear_text, paste_text, Opentext;
    TextView username_tv;
    ImageView user_profile_picImage;

    RelativeLayout no_internet_layout;
    public String username, description, profilePicUrl;
    private boolean type;
    String fileName = null;
    Boolean isAlreadyAvailable = false;
    ArrayList<String> details = new ArrayList<>();
    ArrayList<String> user_details = new ArrayList<>();
    public String FilePath;
    ImageView image_thumbnail_2;
    AVLoadingIndicatorView download_avi;
    TextView download_button;
    boolean validLink_runtimeValidation = false;
    public ArrayList<String> outPutFiles = new ArrayList<String>();
    ArrayList<String> array = new ArrayList<String>();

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
    boolean isStoriesLayoutExpanded = false;
    TextView compress_button;

    Instadownloader_signin signinBottomFragment = null;
    Instadownloader_download_result downloadCompleteBottomFragment = null;

    boolean isLoginExpired = false;

    public String downloadMessage;

    FloatingSearchView floating_story_search_view;

    public static final long FIND_SUGGESTION_SIMULATED_DELAY = 250;

    public boolean isSearchDataPopulatedInDataHelper = false;

    TextView search_button;
    boolean isInstaDownload = false;
    downloadFIle downloadTask;
    HttpURLConnection httpConn;
    boolean isDownloading=false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        setContentView(R.layout.insta_downloader);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));

        try {
            setTheme();
            initViews();
            createDirectory();


            ValidateAndStartBgProcess bgProcess = new ValidateAndStartBgProcess();
            bgProcess.execute();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }


    }//on create


    public void openStoriesSearchLayout(View view) {

        floating_story_search_view.setVisibility(View.VISIBLE);
        floating_story_search_view.setSearchText("");
        floating_story_search_view.setSearchFocused(true);

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);

    }

    public void openInstadownloaderInfo(View view) {
        new BrowserHelper(this).openUrl(Constants.CRADO_WHATSAPPTOOLKIT_WEBSITE_INSTADOWNLOADER);
    }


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

                //auto logout
                try {
                    if (Instadownloader_JSON.getJsonFile_Availability() && !(Instadownloader_JSON.getLastLogin().equals("null"))) {
                        SimpleDateFormat myFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                        String inputString1 = Instadownloader_JSON.getLastLogin();
                        System.out.println("Last login: " + inputString1);
                        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                        Date date = new Date();
                        String inputString2 = formatter.format(date);
                        System.out.println("Today date: " + inputString2);

                        Date date1 = myFormat.parse(inputString1);
                        Date date2 = myFormat.parse(inputString2);
                        long diff = date2.getTime() - date1.getTime();
                        long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                        System.out.println("Difference Days: " + days);
                        System.out.println("Days limit: " + Constants.INSTADOWNLOADER_SIGNIN_AUTO_SIGNOUT_DAYS_LIMIT);

                        if (Constants.INSTADOWNLOADER_SIGNIN_AUTO_SIGNOUT_DAYS_LIMIT < days) {
                            logoutUser();
                            System.out.println("%%%%%%%%%%%%%%%%%%%%%  Auto logout- %%%%%%%%%%%%%%%%%%%%%%%%%%%%%");


                            isLoginExpired = true;
                        } else {

                            isLoginExpired = false;
                        }
                    }

                } catch (ParseException | JSONException | IOException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }


                //to show login successfull message

                boolean isNewLogin = getIntent().getBooleanExtra("isNewLogin", false);

                if (isNewLogin) {

                    runOnUiThread(new Runnable() {
                        public void run() {

                            AppNotice notice = new AppNotice(Insta_Downloader.this);
                            notice.setGravityCenter();
                            notice.setCancelable(false);
                            notice.showSuccessPopup("Login successful", getString(R.string.insta_login_successful));
                        }
                    });

                }
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


            try {
                if (!Instadownloader_JSON.getJsonFile_Availability()) {
                    System.out.println("Creating new Json dummy object");
                    ArrayList<String> dummyPaths = new ArrayList<>();
                    dummyPaths.add("test1");
                    dummyPaths.add("test2");
                    Instadownloader_JSON.new_createJsonFile("testurl", dummyPaths, "test_pro_url", "test_uname", "test_desc");
                    logoutUser();
                }

            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }


            if (!isLoggedIn()) {

                System.out.println("not logged in");

                if (isConnected()) {
                    System.out.println("Showing login screen");

                    showLogin();
                    username_tv.setVisibility(View.GONE);
                    System.out.println("HIDING");
                    user_profile_picImage.setVisibility(View.GONE);
                    stories_layout.setVisibility(View.GONE);
                } else {
                    no_internet_layout.setVisibility(View.VISIBLE);
                }


            } else {

                if (isConnected()) {

                    System.out.println("Instadownloaded started working");

                    showPasteURLLayout(true);
                    getStories();  //Async Task

                    performInstantDownload();

                    try {
                        if (Instadownloader_JSON.getJsonFile_Availability()) {
                            updateRecords updateRecords = new updateRecords();
                            updateRecords.execute();
                        }
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    getUserDetails getUdetails = new getUserDetails();
                    getUdetails.execute();

                } else {
                    no_internet_layout.setVisibility(View.VISIBLE);
                }


            }

        }
    }

    private void performInstantDownload() {


        if (Constants.isInstantDownload) {
            Constants.isInstantDownload = false;
            //Toast.makeText(getApplicationContext(), "Click download to start", Toast.LENGTH_SHORT).show();
            Toast.makeText(getApplicationContext(), "Preparing to download...", Toast.LENGTH_SHORT).show();
            pasteFromClipboard(null);
            download_button.performClick();
        }
    }


    public void setTheme() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            Window window = getWindow();
//            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//            window.setStatusBarColor(Color.parseColor("#41424E"));
//        }


        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

    }

    private void initViews() {

        head = findViewById(R.id.head);
        customFont_B = Typeface.createFromAsset(getAssets(), "fonts/googlesans_bold.ttf");
        customFont_L = Typeface.createFromAsset(getAssets(), "fonts/googlesans_medium.ttf");
        customFont_M = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        head.setTypeface(customFont_B);
        username_tv = findViewById(R.id.username_tv);
        username_tv.setTypeface(customFont_L);
        circularProgress = findViewById(R.id.circular_progress);
        custom_progress_TV = findViewById(R.id.custom_progress_TV);
        custom_progress_TV.setTypeface(customFont_B);
        progres_layout = findViewById(R.id.progres_layout);
        paste_url_layout = findViewById(R.id.paste_url_layout);

        //downloaded_desc.setTypeface(customFont_L);
        downloaded_head_2 = findViewById(R.id.downloaded_head_2);
        downloaded_head_2.setTypeface(customFont_B);
        downloaded_desc_2 = findViewById(R.id.downloaded_desc_2);

        downloaded_card_2 = findViewById(R.id.downloaded_card_2);

        link_edit_text = findViewById(R.id.link_edit_text);
        error_layout = findViewById(R.id.error_layout);
        error_head = findViewById(R.id.error_head);
        error_desc = findViewById(R.id.error_desc);
        error_head.setTypeface(customFont_L);
        desc = findViewById(R.id.desc);
        no_internet_desc = findViewById(R.id.no_internet_desc);
        no_internet_desc.setTypeface(customFont_M);
        no_internet_layout = findViewById(R.id.no_internet_layout);
        clear_text = findViewById(R.id.clear_text);
        clear_text.setTypeface(customFont_M);
        paste_text = findViewById(R.id.paste_text);
        paste_text.setTypeface(customFont_M);
        Opentext = findViewById(R.id.Opentext);
        Opentext.setTypeface(customFont_M);
        image_thumbnail_2 = findViewById(R.id.image_thumbnail_2);
        download_avi = findViewById(R.id.download_avi);
        download_avi.show();
        download_button = findViewById(R.id.download_button);
        user_profile_picImage = findViewById(R.id.user_profile_picImage);
        preloader = findViewById(R.id.preloader);
        recent_stories_head = findViewById(R.id.recent_stories_head);
        recent_stories_head.setTypeface(customFont_M);
        stories_layout = findViewById(R.id.stories_layout);
        storyRefreshBTN = findViewById(R.id.storyRefreshBTN);
        stories_mainContent = findViewById(R.id.stories_mainContent);
        openInstaBTN = findViewById(R.id.openInstaBTN);
        compress_button = findViewById(R.id.compress_button);

        search_button = findViewById(R.id.search_button);

        circularProgress.setMaxProgress(100);

        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        if (clipboard.getText() != null) {
            if (clipboard.getText().toString().contains("https://www.instagram.com/") || clipboard.getText().toString().contains("https://i.instagram.com/")) {
                postURL = clipboard.getText().toString();
                link_edit_text.setText(postURL);
            }
        }

        InternetAvailabilityChecker.init(this);
        mInternetAvailabilityChecker = InternetAvailabilityChecker.getInstance();
        mInternetAvailabilityChecker.addInternetConnectivityListener(this);

        floating_story_search_view = findViewById(R.id.floating_story_search_view);
        floating_story_search_view.setVisibility(View.GONE);


        setup_floating_story_search_view();

        if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (Settings.canDrawOverlays(Insta_Downloader.this)))) {
            Opentext.setText("Open");
        }
        else{
            Opentext.setText("How to use on");
        }


        } //initViews

    private void setup_floating_story_search_view() {


        floating_story_search_view.setDismissOnOutsideClick(true);

        floating_story_search_view.setOnQueryChangeListener(new FloatingSearchView.OnQueryChangeListener() {
            @Override
            public void onSearchTextChanged(String oldQuery, String newQuery) {
                if (!oldQuery.equals("") && newQuery.equals("")) {
                    floating_story_search_view.clearSuggestions();
                } else {

                    floating_story_search_view.showProgress();

                    SearchDataHelper searchDataHelper = new SearchDataHelper();

                    searchDataHelper.findSuggestions(getApplicationContext(), newQuery, 20,
                            FIND_SUGGESTION_SIMULATED_DELAY, new SearchDataHelper.OnFindSuggestionsListener() {

                                @Override
                                public void onResults(List<StorySuggestions> results) {
                                    if (results != null) {
                                        floating_story_search_view.swapSuggestions(results);
                                    }

                                    floating_story_search_view.hideProgress();
                                }
                            });
                }
            }
        });

        floating_story_search_view.setOnBindSuggestionCallback(new SearchSuggestionsAdapter.OnBindSuggestionCallback() {
            @Override
            public void onBindSuggestion(View suggestionView, ImageView leftIcon,
                                         TextView textView, SearchSuggestion item, int itemPosition) {

                try {
                    textView.setTypeface(customFont_M);
                    textView.setTextColor(Color.parseColor("#000000"));
                    textView.setTextSize(16);

                    String picUrl = null;
                    if (SearchDataHelper.profilePicUrls != null) {
                        picUrl = SearchDataHelper.profilePicUrls.get(item.getBody());
                        Glide.with(getApplicationContext())
                                .load(picUrl)
                                .circleCrop()
                                .into(leftIcon);
                    }


                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        });

        floating_story_search_view.setOnSearchListener(new FloatingSearchView.OnSearchListener() {
            @Override
            public void onSuggestionClicked(SearchSuggestion searchSuggestion) {
                System.out.println("searchSuggestion " + searchSuggestion.getBody());

                try {

                    hideKeyboardFrom(getApplicationContext(), floating_story_search_view);

                    floating_story_search_view.setVisibility(View.GONE);

                    System.out.println("username: " + SearchDataHelper.userNames.get(searchSuggestion.getBody()));
                    System.out.println("user_id: " + SearchDataHelper.userId.get(searchSuggestion.getBody()));


                    StoriesOverview overview = new StoriesOverview();
                    Bundle args = new Bundle();
                    args.putString("username", SearchDataHelper.userNames.get(searchSuggestion.getBody()));
                    args.putString("user_id", SearchDataHelper.userId.get(searchSuggestion.getBody()));
                    overview.setArguments(args);
                    overview.show(getSupportFragmentManager(), "Story Overview");

                    try {
                        SearchDataHelper.userId.clear();
                        SearchDataHelper.profilePicUrls.clear();
                        SearchDataHelper.userNames.clear();
                        SearchDataHelper.userObjects.clear();
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }
            }

            @Override
            public void onSearchAction(String currentQuery) {

            }
        });


        floating_story_search_view.setOnFocusChangeListener(new FloatingSearchView.OnFocusChangeListener() {
            @Override
            public void onFocus() {

            }

            @Override
            public void onFocusCleared() {

                floating_story_search_view.setVisibility(View.GONE);
//                SearchDataHelper.userId.clear();
//                SearchDataHelper.profilePicUrls.clear();
//                SearchDataHelper.userNames.clear();
//                SearchDataHelper.userObjects.clear();
            }

        });


    }

    public void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }


    private void createDirectory() {
        File dir = new File(Constants.INSTADOWNLOADER_FILES_PATH);
        if (!dir.exists()) {
            dir.mkdir();
        }

        File dir2 = new File(Constants.INSTADOWNLOADER_STORIES_FILES_PATH);
        if (!dir2.exists()) {
            dir2.mkdir();
        }

        File dir3 = new File(Constants.INSTADOWNLOADER_PROPIC_FILES_PATH);
        if (!dir3.exists()) {
            dir3.mkdir();
        }
    }


    public void share() {
        //Toast.makeText(getApplicationContext(),"Share",Toast.LENGTH_SHORT).show();
        ArrayList<Uri> uris = new ArrayList<>();

        for (int i = 0; i < outPutFiles.size(); i++) {

            File file = new File(outPutFiles.get(i));
            Uri fileURI = FileProvider.getUriForFile(
                    getApplicationContext(),
                    getApplicationContext()
                            .getPackageName() + ".provider", file);
            uris.add(fileURI);
        }

        Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);

        String[] mimeTypes = {"image/*", "video/*"};
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        startActivity(Intent.createChooser(intent, "Sharing " + outPutFiles.size() + " files.."));
    }

    public void myDownloads() {
        Intent in = new Intent(Insta_Downloader.this, ViewFiles_GridView.class);
        in.putExtra("title", "DOWNLOADS");
        in.putExtra("path", Constants.INSTADOWNLOADER_FILES_PATH);
        startActivity(in);
    }


    public void openInstagram(View view) {

        ClickEffectBouncer.animate(getApplicationContext(), view);

        if (!((Build.VERSION.SDK_INT < Build.VERSION_CODES.M) || (Settings.canDrawOverlays(Insta_Downloader.this)))) {
            gotoinstagram();
        }
        else{
            Intent serviceIntent = new Intent(Insta_Downloader.this, Instructor_Floating_Service.class);
            serviceIntent.putExtra(Instructor_Floating_Service.TYPE_INTENT_KEY, Instructor_Floating_Service.TYPE_INSTAGRAM_INSTRUCTOR);
            startService(serviceIntent);
            gotoinstagram();
        }



    }

    public void gotoinstagram() {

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

    public void closeDownloadCompleteBottomFragment() {

        if (downloadCompleteBottomFragment != null) {
            downloadCompleteBottomFragment.dismiss();
            downloadCompleteBottomFragment = null;
        }
    }

    public void videoDownloadComplete(String path) {

        if (downloadCompleteBottomFragment == null) {
            downloadCompleteBottomFragment = new Instadownloader_download_result();
            downloadCompleteBottomFragment.setCancelable(false);
            downloadCompleteBottomFragment.show(this.getSupportFragmentManager(),
                    downloadCompleteBottomFragment.getTag());
        }


        progres_layout.setVisibility(View.GONE);
        downloaded_card_2.setVisibility(View.GONE);


        if (!isAlreadyAvailable) {
            try {
                Instadownloader_JSON.new_addRecords(link_edit_text.getText().toString(), outPutFiles, profilePicUrl, username, description);
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                showErrorDiolog();
                System.out.println("Error in addding records: " + e);
            }
        }

        isAlreadyAvailable = false;


    }


    public void download() throws JSONException, IOException {

        new FirebaseAnalyticsHelper(Insta_Downloader.this).logEvent(
                789,
                Constants.INSTA_DOWNLOADER_POST_DOWNLOAD_BUTTON,
                Constants.INSTA_DOWNLOADER_POST_DOWNLOAD_BUTTON);


        if (link_edit_text.getText().toString().trim().equals("")) {
            Toast.makeText(getApplicationContext(), "Please provide URL", Toast.LENGTH_LONG).show();
            download_button.setVisibility(View.VISIBLE);

        } else if (link_edit_text.getText().toString().contains("https://www.instagram.com/") || link_edit_text.getText().toString().contains("https://i.instagram.com/")) {


            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm.isAcceptingText()) {
                imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
            }


            if (Instadownloader_JSON.isAlreadyDownloaded(link_edit_text.getText().toString())) {
                try {

                    System.out.println("Already downloaded link - getting details ");
                    getDetails details = new getDetails();
                    details.execute();
                    showPasteURLLayout(false);
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    System.out.println("Error while initiating Already Downloaded: " + e);
                    showErrorDiolog();
                    e.printStackTrace();
                }

                isAlreadyAvailable = true;

            } else {

                isAlreadyAvailable = false;

                System.out.println("Not Already downloaded link - downloading ");

                try {
                    downloadVideo(link_edit_text.getText().toString());
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    System.out.println("Error while initiating Download: " + e);
                    showErrorDiolog();
                    e.printStackTrace();
                }
            }


            //InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);


        } else {
            Toast.makeText(getApplicationContext(), "Invalid URL", Toast.LENGTH_LONG).show();
            download_button.setVisibility(View.VISIBLE);
        }


    }


    public void download(View view) {

       // ClickEffectBouncer.animate(getApplicationContext(), view);

        try {
            download_button.setVisibility(View.INVISIBLE);
            download_button.setVisibility(View.GONE);
            download();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            System.out.println("Error while Downloading: " + e);
            showErrorDiolog();
            e.printStackTrace();
        }

    }

    public void showErrorDiolog() {
        error_layout.setVisibility(View.VISIBLE);
        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 400, 0);
        anim2.setDuration(400);
        error_layout.setAnimation(anim2);


        progres_layout.setVisibility(View.GONE);
        downloaded_card_2.setVisibility(View.GONE);


        showPasteURLLayout(false);

    }

    @Override
    public void onInternetConnectivityChanged(boolean isConnected) {

        //Toast.makeText(getApplicationContext(),isConnected+"",Toast.LENGTH_SHORT).show();

        if (isConnected) {
            no_internet_layout.setVisibility(View.GONE);

            preloader.setVisibility(View.VISIBLE);

            if (isLoggedIn()) {
                enableDownload();

                getStories();

                username_tv.setVisibility(View.VISIBLE);
                user_profile_picImage.setVisibility(View.VISIBLE);

//                if (!TextUtils.isEmpty(user_id)) {
//                    new GetUserInfo(user_id).execute();
//                } else {
//                    changeFragment(new StoriesFragment());
//                }

            } else {
                showLogin();
            }

        } else {

            if (!isConnected()) {
                if (no_internet_layout != null) {
                    no_internet_layout.setVisibility(View.VISIBLE);
                }
                hideAllViews();

                if (floating_story_search_view != null) {
                    floating_story_search_view.setVisibility(View.GONE);
                    hideKeyboardFrom(getApplicationContext(), floating_story_search_view);
                }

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

        closeDownloadCompleteBottomFragment();

        paste_url_layout.setVisibility(View.GONE);
        progres_layout.setVisibility(View.GONE);
        paste_text.setVisibility(View.GONE);
        clear_text.setVisibility(View.GONE);
        openInstaBTN.setVisibility(View.GONE);
        stories_layout.setVisibility(View.GONE);

        try {

            if (signinBottomFragment != null) {
                signinBottomFragment.dismiss();
                signinBottomFragment = null;
            }


        } catch (IllegalStateException e) {
            e.printStackTrace();
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

    }


    public void showLogin() {


        //signinBottomFragment.show(getSupportFragmentManager(), signinBottomFragment.getTag());

        try {


            if (signinBottomFragment == null) {
                signinBottomFragment = new Instadownloader_signin();
                signinBottomFragment.setCancelable(false);
                signinBottomFragment.show(this.getSupportFragmentManager(),
                        signinBottomFragment.getTag());
            }


        } catch (IllegalStateException ignored) {

            CrashReport.convertAndWriteExceptionToCrashReport(ignored, getApplicationContext());
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }

        showPasteURLLayout(false);

        if (isLoginExpired) {
            AppNotice autoLogoutNotice = new AppNotice(Insta_Downloader.this);
            autoLogoutNotice.showAutoLogoutPopup();
        }

        //bottom_bar_login.setVisibility(View.VISIBLE);
        //bottom_bar_top_login.setVisibility(View.VISIBLE);

        // TranslateAnimation anim1 = new TranslateAnimation(0, 0, 900, 0);
        // anim1.setDuration(400);
        //bottom_bar_login.setAnimation(anim1);
        // bottom_bar_top_login.setAnimation(anim1);

    }

    public boolean isLoggedIn() {

        boolean result = false;

        if (SharedPrefs.getStringPreference(App.getAppContext(), "userid") != null) {

            if (SharedPrefs.getStringPreference(App.getAppContext(), "userid").length() < 4) {
                System.out.println("userid: "+SharedPrefs.getStringPreference(App.getAppContext(), "userid"));
                System.out.println("isLoggedIn = False UserID: " + SharedPrefs.getStringPreference(App.getAppContext(), "userid"));

                result = false;

            } else {
                System.out.println("userid: "+SharedPrefs.getStringPreference(App.getAppContext(), "userid"));
                System.out.println("isLoggedIn = True UserID: " + SharedPrefs.getStringPreference(App.getAppContext(), "userid"));

                result = true;
            }

        } else {
            result = false;

            System.out.println("isLoggedIn = False UserID: Not Found");

        }

        return result;
    }


    public void clearText(View view) {
        ClickEffectBouncer.animate(getApplicationContext(), view);
        link_edit_text.setText("");
    }

    public void pasteFromClipboard(View view) {
        ClickEffectBouncer.animate(getApplicationContext(), view);
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        if (clipboard.getPrimaryClip() != null) {
            if (clipboard.getText().toString().contains("https://www.instagram.com/") || clipboard.getText().toString().contains("https://i.instagram.com/")) {
                postURL = clipboard.getText().toString();
                link_edit_text.setText("");
                link_edit_text.setText(clipboard.getText().toString());
            } else {
                Toast.makeText(getApplicationContext(), "Invalid link", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getApplicationContext(), "Nothing to paste", Toast.LENGTH_SHORT).show();
        }


    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public String getInternetSpeed() {

        String speed = "1";

        ConnectivityManager manager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);


        //For 3G check
        boolean is3g = manager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE)
                .isConnectedOrConnecting();
        //For WiFi Check
        boolean isWifi = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)
                .isConnectedOrConnecting();

        if (is3g) {
            NetworkCapabilities nc = manager.getNetworkCapabilities(manager.getActiveNetwork());
            int downSpeed = nc.getLinkDownstreamBandwidthKbps();
            int upSpeed = nc.getLinkUpstreamBandwidthKbps();

            speed = String.valueOf(upSpeed / 8000);
        } else {
//            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//            int linkSpeed = wifiManager.getConnectionInfo().getRssi();
//            int level = WifiManager.calculateSignalLevel(linkSpeed, 5);
//            speed=String.valueOf(level);

            NetworkCapabilities nc = manager.getNetworkCapabilities(manager.getActiveNetwork());
            int downSpeed = nc.getLinkDownstreamBandwidthKbps();
            int upSpeed = nc.getLinkUpstreamBandwidthKbps();

            speed = String.valueOf(upSpeed / 8000);
        }

        return speed;

    }

    private void downloadVideo(String videoUrl) {
        // Toast.makeText(this, videoUrl, Toast.LENGTH_SHORT).show();
        //new Insta_Downloader.downloadFIle(videoUrl).execute();

        downloadTask=new downloadFIle(videoUrl);
        downloadTask.execute();

    }

    public void login(View view) {
        loginToIntragram();
    }

    public void loginToIntragram() {
        Intent intent = new Intent(this, InstagramOfficalLoginActivity.class);
        startActivity(intent);
    }

    public void goBack(View view) {

        if(  isDownloading ){
            AlertDialog.Builder builder1 = new AlertDialog.Builder(Insta_Downloader.this);
            builder1.setMessage("Download in progress..\nAre you sure to stop downloading?");
            builder1.setCancelable(true);

            builder1.setPositiveButton(
                    "Stop",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            Constants.isInstantDownload = false;

                            try {
                                SearchDataHelper.userId.clear();
                                SearchDataHelper.profilePicUrls.clear();
                                SearchDataHelper.userNames.clear();
                                SearchDataHelper.userObjects.clear();
                            } catch (Exception e) {
                                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                e.printStackTrace();
                            }

                            stopAllAsyncTasks();

                            new ActivityTransitionStyle().animateAndMakeTransition(Insta_Downloader.this, HomeActivity.class);
                        }
                    });

            builder1.setNegativeButton(
                    "Cancel",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });

            AlertDialog alert11 = builder1.create();
            alert11.show();

        }
        else{
            Constants.isInstantDownload = false;

            try {
                SearchDataHelper.userId.clear();
                SearchDataHelper.profilePicUrls.clear();
                SearchDataHelper.userNames.clear();
                SearchDataHelper.userObjects.clear();
            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }

            stopAllAsyncTasks();

            new ActivityTransitionStyle().animateAndMakeTransition(this, HomeActivity.class);
        }


    }

    public void viewProfile(View view) {

        ClickEffectBouncer.animate(getApplicationContext(), view);

        final String[] Options = {"View profile", "Logout", "My Downloads"};
        AlertDialog.Builder window;

        window = new AlertDialog.Builder(this);
        // window.setTitle("Pick a color");
        window.setItems(Options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int position) {
                if (position == 0) {
                    Toast.makeText(getApplicationContext(), "View Profile", Toast.LENGTH_LONG).show();

                    String intentURL = "https://www.instagram.com/_u/" + presentUserName;

                    Uri uri = Uri.parse(intentURL);
                    Intent likeIng = new Intent(Intent.ACTION_VIEW, uri);
                    likeIng.setPackage("com.instagram.android");
                    try {
                        startActivity(likeIng);
                    } catch (ActivityNotFoundException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse(intentURL)));

                        e.printStackTrace();
                    }


                } else if (position == 1) {
                    // Toast.makeText(getApplicationContext(), "Log out", Toast.LENGTH_LONG).show();
                    logoutUser();

                } else if (position == 2) {
                    Intent in = new Intent(Insta_Downloader.this, ViewFiles_GridView.class);
                    in.putExtra("title", "DOWNLOADS");
                    in.putExtra("path", Constants.INSTADOWNLOADER_FILES_PATH);
                    startActivity(in);
                }
            }
        });

        window.show();
    }

    public void logoutUser() {

        System.out.println("Logout Initiated");

        String UserID = SharedPrefs.getStringPreference(App.getAppContext(), "userid");

//        SharedPreferences settings = App.getAppContext().getSharedPreferences("Rado", Context.MODE_PRIVATE);
//        settings.edit().remove("userid").commit();

//        SharedPreferences settings = App.getAppContext().getSharedPreferences("Rado", Context.MODE_PRIVATE);
//        settings.edit().clear().commit();
//
//        getSharedPreferences("Rado", 0).edit().clear().commit();
        //SharedPrefs.clearPref(App.getAppContext());   //     ALERT!!!!!!!!!!******************************************************

        clearSharedPreferences();

//        SharedPreferences preferences = getSharedPreferences("Rado", 0);
//        preferences.edit().remove(UserID).commit();

        hideAllViews();
        username_tv.setVisibility(View.GONE);
        System.out.println("HIDING");
        user_profile_picImage.setVisibility(View.GONE);
        showLogin();
    }

    private void clearSharedPreferences() {
        //PREFS: {Status Downloader=1, opennumber=16, adinterval=1}
        SharedPrefs.deleteSharedPref(this,"cooki");
        SharedPrefs.deleteSharedPref(this,"profile_pic");
        SharedPrefs.deleteSharedPref(this,"csrf");
        SharedPrefs.deleteSharedPref(this,"sessionid");
        SharedPrefs.deleteSharedPref(this,"userid");
        SharedPrefs.deleteSharedPref(this,"token");
        SharedPrefs.deleteSharedPref(this,"isLogin");
        SharedPrefs.deleteSharedPref(this,"user_id");
        SharedPrefs.deleteSharedPref(this,"username");

    }

    public void trimAndShare(View view) {
        Toast.makeText(getApplicationContext(), "" + FilePath, Toast.LENGTH_LONG).show();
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
            isDownloading=true;
        }

        protected String doInBackground(String... args) {

            int count;
            type = false;
            try {
                String strCaption = null;


                httpConn = (HttpURLConnection) new URL(urlString).openConnection();
                httpConn.setRequestMethod(HttpGet.METHOD_NAME);
                httpConn.setRequestProperty("accept-encoding", "gzip, deflate, br");
                httpConn.setRequestProperty("x-ig-capabilities", "3w==");
                httpConn.setRequestProperty(HttpHeaders.ACCEPT_LANGUAGE, "en-GB,en-US;q=0.8,en;q=0.6");
//                httpConn.setRequestProperty(HTTP.USER_AGENT, "Instagram 9.5.2 (iPhone7,2; iPhone OS 9_3_3; en_US; en-US; scale=2.00; 750x1334) AppleWebKit/420+");
                httpConn.setRequestProperty(HttpHeaders.ACCEPT, "*/*");
                httpConn.setRequestProperty(HttpHeaders.REFERER, "https://www.instagram.com/");
                httpConn.setRequestProperty("authority", "i.instagram.com/");
                if (InstaUtils.getUserId() == null) {
                    InstaUtils.setUserId(SharedPrefs.getStringPreference(App.getAppContext(), "userid"));
                }
                if (InstaUtils.getSessionid() == null) {
                    InstaUtils.setSessionId(SharedPrefs.getStringPreference(App.getAppContext(), "sessionid"));
                }
                httpConn.setRequestProperty(SM.COOKIE, "ds_user_id=" + InstaUtils.getUserId() + "; sessionid=" + InstaUtils.getSessionid() + ";");
                int responseCode = httpConn.getResponseCode();
                System.out.println("RESPONSE_CODE: " + responseCode);


                Log.d("BEFORE123", "doInBackground: ");


                String result = null;
                try {
                    result = InstaUtils.buildResultString(httpConn);
                    validLink_runtimeValidation = true;
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    System.out.println("Error with link: " + e);
                    validLink_runtimeValidation = false;


                    runOnUiThread(new Runnable() {
                        public void run() {
                            download_button.setVisibility(View.VISIBLE);
                            link_edit_text.setText("");
                            Toast.makeText(getApplicationContext(), "Invalid link", Toast.LENGTH_LONG).show();
                        }
                    });

                }

                URL url = null;
//                String html = doc.toString();
                String html = result;

                System.out.println("FULL HTML DATA: ");
                try {
                    for (int j = 0; j < html.length(); j++) {
                        if ((j + 3000) < html.length() - 1) {
                            System.out.println(html.substring(j, j + 3000));
                        } else {
                            System.out.println(html.substring(j, html.length()));
                        }

                        j += 3000;
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                    runOnUiThread(new Runnable() {

                        @Override
                        public void run() {

                            showErrorDiolog();

                        }
                    });

                }


                //getData

                boolean isFollowing = false;
                try {
                    isFollowing = new HtmlParser().getIsFollowing(html);
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {

                        @Override
                        public void run() {

                            showErrorDiolog();

                        }
                    });

                    // throw new InvalidParameterException("getIsFollowing method exception");
                }

                if (isFollowing) {

                    HashMap<String, String> htmlData = new HtmlParser().getFollowedUserDataAndMediaDescription(html);

                    if (htmlData.get("username") != null && htmlData.get("profilepicurl") != null && htmlData.get("description") != null) {
                        username = htmlData.get("username");
                        description = htmlData.get("description");
                        profilePicUrl = htmlData.get("profilepicurl");

                        System.out.println("username:" + username + " description:" + description + " " + "profilePicUrl:" + profilePicUrl);

                    } else {

                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {

                                showErrorDiolog();

                            }
                        });


                        //throw new InvalidParameterException("getFollowedUserDataAndMediaDescription returned null values");
                    }


                    if (validLink_runtimeValidation) {
                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {

                                setDownloadCardData();

                            }
                        });
                    }


                    try {
                        array = new HtmlParser().getMediaData(html);
                        downloadImagesInArrayList(array);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                        showErrorDiolog();
                        //throw new InvalidParameterException("getMediaData method exception");

                    }

                } else {
                    //Toast.makeText(getApplicationContext(),"Not following",Toast.LENGTH_LONG).show();
                    HashMap<String, String> userDetails = new HtmlParser().getUnfollowedUserData(html);

                    if (userDetails.get("username") != null
                            && userDetails.get("profilepicurl") != null
                            && userDetails.get("fullname") != null) {

                        System.out.println("username: " + userDetails.get("username") + "\n profilepicurl: " + userDetails.get("profilepicurl") +
                                "\n fullname: " + userDetails.get("fullname"));


                        runOnUiThread(() -> {
                            AppNotice notice = new AppNotice(Insta_Downloader.this);
                            notice.setCancelable(true);
                            notice.setGravityCenter();
                            notice.showUnfollowedNotice(
                                    Insta_Downloader.this,
                                    userDetails.get("username"),
                                    userDetails.get("fullname"));
                        });


                    }

                }


                return "";


            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                Log.e("Error", Log.getStackTraceString(e));
            }

            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);
            //circularProgress.setProgress();
            circularProgress.setCurrentProgress(values[0].doubleValue());
            custom_progress_TV.setText(values[0].intValue() + "%");
        }

        protected void onPostExecute(String string) {
//            circularProgress.dismiss();


            custom_progress_TV.setText("");

            if (outPutFiles.size() > 0) {    //new if logic
                FilePath = outPutFiles.get(0);
            }


            if (FilePath != null) {
                downloadMessage = "Download Complete";
                videoDownloadComplete(FilePath);
            } else {
                showErrorDiolog();
            }


            isDownloading=false;
        }

        void downloadImagesInArrayList(ArrayList<String> imageUrlArray) {

            int count;

            outPutFiles.clear();

//            if (imageUrlArray.size() < 3) {
//                if (imageUrlArray.size() == 2 && imageUrlArray.get(1).contains(".mp4")) {
//                    imageUrlArray.remove(0);
//                }
//            } else {
//                imageUrlArray.remove(0);
//                if (imageUrlArray.size() > 0) {   //new if logic
//                    for (int i = 0; i < imageUrlArray.size(); i++) {
//                        if (imageUrlArray.get(i).contains(".mp4")) {
//                            imageUrlArray.remove(i - 1);
//                        }
//                    }
//                }
//
//            }


            int imageUrlArraySize = imageUrlArray.size();
            System.out.println("UrlSize:" + imageUrlArraySize);

            for (int i = 0; i < imageUrlArraySize; i++) {

                try {
                    URL url = new URL(imageUrlArray.get(i));
                    URLConnection conection = url.openConnection();
                    conection.connect();
                    // getting file length
                    int lenghtOfFile = conection.getContentLength();

                    // input stream to read file - with 8k buffer
                    InputStream input = new BufferedInputStream(url.openStream(), 8192);

                    //generate a unique name

                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-mm-dd-hh-mm-ss");
                    //File myFile = null;

                    File direct = new File(Constants.INSTADOWNLOADER_FILES_PATH);
                    if (!direct.exists()) {
                        direct.mkdirs();
                    }

                    String fileName = null;
                    if (imageUrlArray.get(i).contains(".jpg")) {
                        fileName = username + "-" + System.currentTimeMillis() + "-" + i + ".jpg";
                    } else {
                        fileName = username + "-" + System.currentTimeMillis() + "-" + i + ".mp4";
                    }

                    File file = new File(direct, fileName);
                    if (file.exists()) {
                        file.delete();
                    }

                    outPutFiles.add(file.getAbsolutePath());

                    OutputStream output = null;

                    output = new FileOutputStream(file);


                    byte[] data = new byte[1024];

                    long total = 0;

                    while ((count = input.read(data)) != -1) {
                        total += count;
                        // publishing the progress....
                        // After this onProgressUpdate will be called
                        publishProgress(Integer.valueOf("" + (((total * 100) / (lenghtOfFile * imageUrlArraySize)) + ((100 / imageUrlArraySize) * i))));

                        // writing data to file
                        output.write(data, 0, count);
                    }

                    // flushing output
                    output.flush();

                    // closing streams
                    output.close();
                    input.close();

                    try {
                        new RecentGalleryRefresher().addToRecents(getApplicationContext(), file);
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }


                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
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

    public String getDuration(String path) {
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
                if (Instadownloader_JSON.getJsonFile_Availability()) {
                    try {
                        Instadownloader_JSON.new_updateRecords();
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }

                }
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

//            if(Instadownloader_JSON.getJsonFile_Availability())
//            {
//                try {
//                   // Instadownloader_JSON.updateRecords();
//                    Instadownloader_JSON.addRecords("testurl2","testpath2");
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
                if (Instadownloader_JSON.getJsonFile_Availability()) {
                    try {
                        details = Instadownloader_JSON.getUrlDetails(link_edit_text.getText().toString());
                        // Instadownloader_JSON.addRecords("testurl2","testpath2");
                    } catch (IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                        showErrorDiolog();
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                        showErrorDiolog();
                        System.out.println("Erro getting url details");
                    }

                }
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            try {
                profilePicUrl = details.get(1);
                username = details.get(2);
                description = details.get(3);
                //description=description.replaceAll("\\\\", " \\\\");

                downloadMessage = "Already Downloaded";

                outPutFiles.clear();
                outPutFiles = Instadownloader_JSON.new_getLocalFileDetails(link_edit_text.getText().toString());

                FilePath = outPutFiles.get(0);
                videoDownloadComplete(FilePath);

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                System.out.println("Error in fetched details from JSON: " + e);
                showErrorDiolog();
            }


        }
    }



    /*public void closeDownloadCompleteLayout() {

        TranslateAnimation anim2 = new TranslateAnimation(0, 0, 0, 1300);
        anim2.setDuration(200);
        bottom_bar_top.setAnimation(anim2);
        bottom_bar.setAnimation(anim2);

        bottom_bar_top.setVisibility(View.GONE);
        bottom_bar.setVisibility(View.GONE);


        showPasteURLLayout(true);


    }*/


    public void openViewer() {

        if (FilePath.endsWith(".mp4")) {

            if (outPutFiles.size() > 1) {
                Intent in = new Intent(Insta_Downloader.this, ViewFiles_GridView.class);
                in.putExtra("title", "DOWNLOADS");
                in.putExtra("path", Constants.INSTADOWNLOADER_FILES_PATH);
                startActivity(in);
            } else {
                Intent in = new Intent(Insta_Downloader.this, VideoViewerActivity.class);
                in.putExtra("path", FilePath);
                in.putExtra(VideoViewerActivity.INTENT_KEY_SAVE,false);
                in.putExtra(VideoViewerActivity.INTENT_KEY_SHARE,true);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(in);
            }
        } else {


            if (outPutFiles.size() > 1) {
                Intent in = new Intent(Insta_Downloader.this, ViewFiles_GridView.class);
                in.putExtra("title", "DOWNLOADS");
                in.putExtra("path", Constants.INSTADOWNLOADER_FILES_PATH);
                startActivity(in);
            } else {
                Intent in = new Intent(Insta_Downloader.this, ImageViewerActivity.class);
                in.putExtra("path", FilePath);
                in.putExtra(ImageViewerActivity.INTENT_KEY_SAVE, false);
                in.putExtra(ImageViewerActivity.INTENT_KEY_SHARE, true);
                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(in);
            }
        }
    }

    public void showPasteURLLayout(boolean show) {

        if (show) {
            paste_url_layout.setVisibility(View.VISIBLE);
            clear_text.setVisibility(View.VISIBLE);
            paste_text.setVisibility(View.VISIBLE);
            openInstaBTN.setVisibility(View.VISIBLE);
            //download_avi.setVisibility(View.GONE);
            download_button.setVisibility(View.VISIBLE);
            stories_layout.setVisibility(View.VISIBLE);
        } else {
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
                if (Instadownloader_JSON.getJsonFile_Availability()) {
                    try {
                        user_details = Instadownloader_JSON.getUserDetails();
                        // Instadownloader_JSON.addRecords("testurl2","testpath2");
                    } catch (JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                        System.out.println("Erro getting user details");
                        showErrorDiolog();
                    }

                }
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);

            if(user_details!=null && !(user_details.get(0).equals("null")) && !(user_details.get(0)).isEmpty()){
                username_tv.setText(user_details.get(0));
            }
            else{
                username_tv.setText("Instagram user");
            }


            presentUserName = user_details.get(0);

            Glide.with(getApplicationContext())
                    .load(user_details.get(1))
                    .apply(new RequestOptions().circleCrop())
                    .placeholder(R.drawable.user_logo)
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

            String username = paths[0];
            String profilePicURL = paths[1];

            try {
                if (Instadownloader_JSON.getJsonFile_Availability()) {
                    try {

                        Instadownloader_JSON.addUserDetails(username, profilePicURL);

                    } catch (JSONException | IOException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                        System.out.println("Erro adding user details");
                        showErrorDiolog();
                    }

                }
            } catch (IOException | JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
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

        try {

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frame_container, targetFragment, "fragment")
                    .addToBackStack(null)
                    .setTransitionStyle(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                    .commit();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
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
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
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

                        SharedPrefs.savePref(Constants_InstaDownloader.USERNAME, _username);
                        SharedPrefs.savePref(Constants_InstaDownloader.PROFILE_PIC, profile_pic);
                        SharedPrefs.savePref(Constants_InstaDownloader.FULL_NAME, full_name);
                        SharedPrefs.savePref(Constants_InstaDownloader.BIO, bio);
                        SharedPrefs.savePref(Constants_InstaDownloader.FOLLOWED_BY, followed_by);
                        SharedPrefs.savePref(Constants_InstaDownloader.FOLLOWS, follows);
                        SharedPrefs.savePref(Constants_InstaDownloader.MEDIA, media);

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
                                    //changeFragment(new StoriesFragment());

                                    populateStoryFragment populateStoryFragment = new populateStoryFragment();
                                    populateStoryFragment.execute(new StoriesFragment());

                                } catch (Exception e) {
                                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                                    e.printStackTrace();
                                }
                            }
                        });

                    }


                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

            } else {
                Toast toast = Toast.makeText(getApplicationContext(), getString(R.string.some_error), Toast.LENGTH_LONG);
                toast.show();
            }
        }
    }


    public void hidePreloader(boolean status) {

        System.out.println("hidePreloader");
        if (status) {


            runOnUiThread(new Runnable() {
                public void run() {
                    recent_stories_head.setText("Recent stories");
                    preloader.setVisibility(View.GONE);
                    storyRefreshBTN.setVisibility(View.GONE);
                    stories_mainContent.setVisibility(View.VISIBLE);
                    compress_button.setVisibility(View.VISIBLE);
                    search_button.setVisibility(View.VISIBLE);
                }
            });

        } else {


            runOnUiThread(new Runnable() {
                public void run() {

                    recent_stories_head.setText("Couldn't load stories");
                    preloader.setVisibility(View.GONE);
                    storyRefreshBTN.setVisibility(View.VISIBLE);
                    stories_mainContent.setVisibility(View.GONE);
                    compress_button.setVisibility(View.GONE);
                    search_button.setVisibility(View.GONE);
                }
            });

        }

    }

    public void noRecentStories() {

        recent_stories_head.setText("No stories found");
        storyRefreshBTN.setVisibility(View.VISIBLE);
        preloader.setVisibility(View.GONE);
        stories_mainContent.setVisibility(View.GONE);

        compress_button.setVisibility(View.GONE);
        search_button.setVisibility(View.GONE);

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

            //changeFragment(new StoriesFragment());

            populateStoryFragment populateStoryFragment = new populateStoryFragment();
            populateStoryFragment.execute(new StoriesFragment());
            //toolbar.setTitle("Stories");
        }

    }

    public void getStories() {
        //stories

        fetchStories stories = new fetchStories();
        stories.execute();


        //stories

    }

    public boolean isConnected() {
        boolean status = true;
        ConnectivityManager mgr = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = mgr.getActiveNetworkInfo();

        if (netInfo != null) {
            if (!netInfo.isConnected()) {
                status = false;
            }
        } else {
            status = false;
        }

        return status;
    }

    public void expandStoriesView(View view) {

        if (isStoriesLayoutExpanded) {
            isStoriesLayoutExpanded = false;

            compressAnimation();
            compress_button.setBackgroundResource(R.drawable.expand_matt_black);
        } else {
            isStoriesLayoutExpanded = true;
            expandAnimation();

            compress_button.setBackgroundResource(R.drawable.compress_matt_black);

        }

    }

    private void setMargins(View view, int left, int top, int right, int bottom) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            p.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
    }

    private void expandAnimation() {

        ObjectAnimator animation1 = ObjectAnimator.ofFloat(head, "translationY", -2000f);
        animation1.setDuration(300);
        animation1.start();

        ObjectAnimator animation2 = ObjectAnimator.ofFloat(desc, "translationY", -1800f);
        animation2.setDuration(300);
        animation2.start();

        ObjectAnimator animation3 = ObjectAnimator.ofFloat(paste_url_layout, "translationY", -1600f);
        animation3.setDuration(300);
        animation3.start();

        ObjectAnimator animation4 = ObjectAnimator.ofFloat(clear_text, "translationY", -1400f);
        animation4.setDuration(300);
        animation4.start();

        ObjectAnimator animation5 = ObjectAnimator.ofFloat(paste_text, "translationY", -1200f);
        animation5.setDuration(300);
        animation5.start();

        ObjectAnimator animation6 = ObjectAnimator.ofFloat(openInstaBTN, "translationY", -1000f);
        animation6.setDuration(300);
        animation6.start();


        animation5.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) stories_layout.getLayoutParams();
                params.addRule(RelativeLayout.BELOW, R.id.user_profile_picImage);
                stories_layout.setLayoutParams(params);
                setMargins(stories_layout, 0, 230, 0, 0);

                recent_stories_head.setTextSize(25);
                setMargins(compress_button, 0, 25, 0, 0);
                setMargins(search_button, 0, 25, 0, 0);

            }
        });


    }

    private void compressAnimation() {
        clear_text.setVisibility(View.INVISIBLE);
        paste_text.setVisibility(View.INVISIBLE);
        openInstaBTN.setVisibility(View.INVISIBLE);

        ObjectAnimator animation1 = ObjectAnimator.ofFloat(head, "translationY", 0f);
        animation1.setDuration(100);
        //animation1.start();

        ObjectAnimator animation2 = ObjectAnimator.ofFloat(desc, "translationY", 0f);
        animation2.setDuration(200);
        //animation2.start();

        ObjectAnimator animation3 = ObjectAnimator.ofFloat(paste_url_layout, "translationY", 0f);
        animation3.setDuration(300);
        //animation3.start();

        ObjectAnimator animation4 = ObjectAnimator.ofFloat(clear_text, "translationY", 0f);
        animation4.setDuration(100);
        // animation4.start();

        ObjectAnimator animation5 = ObjectAnimator.ofFloat(paste_text, "translationY", 0f);
        animation5.setDuration(100);
        //animation5.start();

        ObjectAnimator animation6 = ObjectAnimator.ofFloat(openInstaBTN, "translationY", 0f);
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
                setMargins(stories_layout, 0, 90, 0, 0);
                recent_stories_head.setTextSize(18);
                setMargins(compress_button, 0, 0, 0, 0);
                setMargins(search_button, 0, 0, 0, 0);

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
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        new GetUserInfo(user_id).execute();
                    }
                });

            } else {

                System.out.println("LOADING STORIES");

                //changeFragment(new StoriesFragment());

                populateStoryFragment populateStoryFragment = new populateStoryFragment();
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        populateStoryFragment.execute(new StoriesFragment());
                    }
                });

            }
            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }


    private class populateStoryFragment extends AsyncTask<Fragment, String, Long> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

 /*           runOnUiThread(new Runnable() {
                public void run() {

                }
            });*/

        }

        @Override
        protected Long doInBackground(Fragment... fragments) {


            Fragment targetFragment = fragments[0];

            try {

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frame_container, targetFragment, "fragment")
                        .addToBackStack(null)
                        .setTransitionStyle(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                        .commit();
            } catch (IllegalStateException ignore) {
                CrashReport.convertAndWriteExceptionToCrashReport(ignore, getApplicationContext());

            } catch (Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                e.printStackTrace();
                hidePreloader(false);
            }

            return null;

        }

        @Override
        protected void onPostExecute(Long aLong) {
            super.onPostExecute(aLong);


        }
    }


    public void stopAllAsyncTasks() {

        System.out.println("Stopping BG Process.........");

        try {
            if(downloadTask!=null){
                downloadTask.cancel(true);
            }

            if( httpConn !=null ){
                httpConn.disconnect();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        populateStoryFragment populateStoryFragment = new populateStoryFragment();
        // if(populateStoryFragment.getStatus() == AsyncTask.Status.RUNNING){
        // System.out.println("Stopping BG Process.........populateStoryFragment");
        populateStoryFragment.cancel(true);
        // }

        downloadFIle fIle = new downloadFIle("");
        //  if(fIle.getStatus() == AsyncTask.Status.RUNNING){
        //   System.out.println("Stopping BG Process.........downloadFIle");
        fIle.cancel(true);
        //}

        ValidateAndStartBgProcess bgProcess = new ValidateAndStartBgProcess();
        if (bgProcess.getStatus() == AsyncTask.Status.RUNNING) {
            System.out.println("Stopping BG Process.........ValidateAndStartBgProcess");
            bgProcess.cancel(true);
        }

        updateRecords records = new updateRecords();
        //  if(records.getStatus() == AsyncTask.Status.RUNNING){
        //    System.out.println("Stopping BG Process.........updateRecords");
        records.cancel(true);
        //  }

        getDetails details = new getDetails();
        // if(details.getStatus() == AsyncTask.Status.RUNNING){
        //   System.out.println("Stopping BG Process.........getDetails");
        details.cancel(true);
        //}

        getUserDetails userDetails = new getUserDetails();
        // if(userDetails.getStatus() == AsyncTask.Status.RUNNING){
        //    System.out.println("Stopping BG Process.........getUserDetails");
        userDetails.cancel(true);
        //}

        GetUserInfo getUserInfo = new GetUserInfo("");
        // if(getUserInfo.getStatus() == AsyncTask.Status.RUNNING){
        //    System.out.println("Stopping BG Process.........GetUserInfo");
        getUserInfo.cancel(true);
        // }

        fetchStories fetchStory = new fetchStories();
        // if(fetchStory.getStatus() == AsyncTask.Status.RUNNING){
        //    System.out.println("Stopping BG Process.........fetchStories");
        fetchStory.cancel(true);
        //}

        StoriesFragment storiesFragment = new StoriesFragment();
        storiesFragment.stopAllAsyncTask();

    }


}
