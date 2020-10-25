package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader;

import android.annotation.TargetApi;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.widget.Toolbar;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.constants.Constants_InstaDownloader;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.InstaUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.Utils.SharedPrefs;
import com.sundeep.Rado_Whatsapp_Toolkit.R;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import androidx.appcompat.app.AppCompatActivity;

import cz.msebera.android.httpclient.HttpEntity;
import cz.msebera.android.httpclient.HttpHeaders;
import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.protocol.HTTP;
import cz.msebera.android.httpclient.util.EntityUtils;

//import com.storyPost.PhotoVideoDownloader.data.room.tables.Logins;

//import fr.castorflex.android.smoothprogressbar.SmoothProgressBar;

public class InstagramOfficalLoginActivity extends AppCompatActivity {
    private WebView mWebView;
    private String mURL = Constants_InstaDownloader.INSTAGRAM_LOGIN_URL;
    private Toolbar toolbar;
    //    private SmoothProgressBar progressBar;
    private String cookies;
    private Boolean isSessionid = false;
    private String username = "";
    private String redirect_url;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(this));
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
//                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_instagram_offical_login);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

//        PreferencesManager.init(this);
//        if(ZoomstaUtil.getStringPreference(App.getAppContext(), "userid")!=null){
//            System.out.println("Before Intent "+ ZoomstaUtil.getStringPreference(App.getAppContext(), "userid"));
//            Intent intent =new Intent(this, Insta_Downloader.class);
//            startActivity(intent);
//        }
        initUI();
    }

    public void initUI() {
        redirect_url = getResources().getString(R.string.redirect_url);
        mWebView = findViewById(R.id.webview);
        mWebView.clearHistory();
        mWebView.clearFormData();
        mWebView.clearCache(true);
        mWebView.getSettings().setJavaScriptEnabled(true);
//        mWebView.addJavascriptInterface(new MyBridge(InstagramOfficalLoginActivity.this), "bridge");

        startWebView();

    }


    private void startWebView() {

        mWebView.setWebViewClient(new WebViewClient() {


            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Log.e("InstagramLogin", "shouldOverrideUrlLoading: " + url);
                if (url.equalsIgnoreCase(redirect_url)) {
                    try {
                        view.loadUrl(url);
//                        UrlQuerySanitizer.ValueSanitizer sanitizer = UrlQuerySanitizer.getAllButNulLegal();
//                        sanitizer.sanitize(url);
//                        String value = sanitizer.sanitize("username"); // get your value
//                        if(MyBridge.getUsername()!=null)username = MyBridge.getUsername();


                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        Log.e("WebViewClient", "shouldOverrideUrlLoading: " + e);
                    }
                    return true;
                } else {
                    return false;
                }


            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                CookieManager.getInstance().removeAllCookies(null);
//                progressBar.setVisibility(View.VISIBLE);

            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

//                progressBar.setVisibility(View.GONE);

//                if (url.equalsIgnoreCase(mURL)) {
//                    view.addJavascriptInterface(new MyBridge(InstagramOfficalLoginActivity.this), "bridge");
//                    String javascript = "javascript: document.getElementsByClassName(\"_0mzm- sqdOP  L3NKy       \")[0].onclick = function() {\n" +
//                            "        var username = document.getElementsByName(\"username\").value;\n" +
//                            "        var password = document.getElementsByName(\"password\").value;\n" +
//                            "        bridge.saveData(username, password);\n" +
//                            "    };";
//                    view.loadUrl(javascript);
//
//
//
//
//                }


                if (isSessionid) {
//                        username = MyBridge.getUsername();
                    //сохранение данных пользователя
//                        Logins logins = new Logins();
//                        logins.setUserId(InstaUtils.getUserId());
//                        logins.setUserName("");
//                        logins.setProfilePic("");
//                        logins.setSession_id(InstaUtils.getSessionid());
//                        logins.setCooki(InstaUtils.getCookies());
//                        logins.setCsrf(InstaUtils.getCsrf());

//                        long id = DataObjectRepositry.dataObjectRepositry.addNewUser(logins);

                    SharedPrefs.savePref(Constants_InstaDownloader.USERNAME, username);
                    //System.out.println("USERNAME: "+username);
                    SharedPrefs.savePref(Constants_InstaDownloader.USER_ID, InstaUtils.getUserId());
                    SharedPrefs.savePref(Constants_InstaDownloader.TOKEN, InstaUtils.getSessionid());
                    SharedPrefs.savePref(Constants_InstaDownloader.PROFILE_PIC, "");

                    SharedPrefs.setStringPreference(App.getAppContext(), InstaUtils.getCookies(), "cooki");
                    SharedPrefs.setStringPreference(App.getAppContext(), InstaUtils.getCsrf(), "csrf");
                    SharedPrefs.setStringPreference(App.getAppContext(), InstaUtils.getSessionid(), "sessionid");
                    SharedPrefs.setStringPreference(App.getAppContext(), InstaUtils.getUserId(), "userid");
                    SharedPrefs.setStringPreference(App.getAppContext(), "", "username");


//                        Intent intent = new Intent(InstagramOfficalLoginActivity.this, Insta_Downloader.class);
//
//                        PreferencesManager.savePref("isLogin",true);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
////                        intent.putExtra("user", InstaUtils.getUserId());
////                        intent.putExtra("database_id", String.valueOf(id));
//                        mWebView.destroy();
//                        mWebView = null;
//                        Toast.makeText(context, "Login Successfull", Toast.LENGTH_SHORT).show();
//                        startActivity(intent);


                    mWebView.destroy();
                    mWebView = null;

                    new GetUserInfo(InstaUtils.getUserId()).execute();


                }

            }

            @Override
            public void onLoadResource(WebView view, String url) {
                super.onLoadResource(view, url);
//                progressBar.setVisibility(View.GONE);
                cookies = CookieManager.getInstance().getCookie(url);

                try {
                    System.out.println("URL: " + url);
                    String session_id = getCookie(url, "sessionid");
                    System.out.println("SESSION_ID: " + session_id);
                    String csrftoken = getCookie(url, "csrftoken");
                    System.out.println("COOKIE_TOKEN: " + csrftoken);
                    String userid = getCookie(url, "ds_user_id");
                    System.out.println("USER_ID: " + userid);
                    if (session_id != null && csrftoken != null && userid != null) {
                        isSessionid = true;
                        InstaUtils.setSessionId(session_id);
                        InstaUtils.setUserId(userid);
                        InstaUtils.setCookies(cookies);
                        InstaUtils.setCsrf(csrftoken, cookies);

                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }


            }

            @SuppressWarnings("deprecation")
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {

                Toast.makeText(getApplicationContext(), description, Toast.LENGTH_SHORT).show();
            }

            @TargetApi(android.os.Build.VERSION_CODES.M)
            @Override
            public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError rerr) {
                // Redirect to deprecated method, so you can use it in all SDK versions
                onReceivedError(view, rerr.getErrorCode(), rerr.getDescription().toString(), req.getUrl().toString());
            }


        });

        mWebView.loadUrl(mURL);


    }

    public String getCookie(String siteName, String CookieName) {
        String CookieValue = null;

        CookieManager cookieManager = CookieManager.getInstance();
        String cookies = cookieManager.getCookie(siteName);
        if (cookies != null && !cookies.isEmpty()) {
            String[] temp = cookies.split(";");
            for (String ar1 : temp) {
                if (ar1.contains(CookieName)) {
                    String[] temp1 = ar1.split("=");
                    CookieValue = temp1[1];
                    break;
                }
            }
        }
        return CookieValue;
    }

//    private void handleReturnCode(String error) {
//        System.out.println("======  handleReturnCode error ====" + error);
//        Intent intent = new Intent();
//        if (error == null) {
//            intent.putExtra("username", MyBridge.getUsername());
//            intent.putExtra("password", MyBridge.getPassword());
//            setResult(RESULT_OK, intent);
//        } else {
//            setResult(RESULT_CANCELED, intent);
//        }
//        finish();
//
//    }


    private class GetUserInfo extends AsyncTask<Void, String, String> {

        String url = "https://i.instagram.com/api/v1/users/";
        String userid = "";
        String end_url = "/info/";
        String final_url = "";

        public GetUserInfo(String userid) {
            this.userid = userid;
            this.final_url = url + userid + end_url;
            System.out.println("url123:" + final_url);
        }

        @Override
        protected String doInBackground(Void... params) {


            HttpClient httpClient = new DefaultHttpClient();
            HttpGet httpGet = new HttpGet(final_url);
            httpGet.setHeader(HTTP.USER_AGENT, "Instagram 9.5.2 (iPhone7,2; iPhone OS 9_3_3; en_US; en-US; scale=2.00; 750x1334) AppleWebKit/420+");
            httpGet.setHeader(HttpHeaders.ACCEPT, "*/*");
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

            System.out.println("USER DETAILS RESPONSE: " + response);

            if (response != null) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    Log.d("response", jsonObject.toString());
                    String _username = "", full_name = "", profile_pic = "", bio = "", followed_by = "", follows = "", media = "";

                    if (jsonObject.has("user")) {

                        JSONObject usersObject = jsonObject.getJSONObject("user");
                        if (usersObject.has("username"))
                            _username = usersObject.getString("username");
//
//                        if (usersObject.has("full_name"))
//                            full_name = usersObject.getString("full_name");

                        if (usersObject.has("profile_pic_url"))
                            profile_pic = usersObject.getString("profile_pic_url");

//                        if (usersObject.has("follower_count"))
//                            followed_by = usersObject.getString("follower_count");
//
//                        if (usersObject.has("following_count"))
//                            follows = usersObject.getString("following_count");
//
//                        if (usersObject.has("media_count"))
//                            media = usersObject.getString("media_count");
//
//                        if (usersObject.has("biography"))
//                            bio = usersObject.getString("biography");

                        DownloadRecords.addUserDetails(_username, profile_pic);


                    }

                    Intent intent = new Intent(InstagramOfficalLoginActivity.this, Insta_Downloader.class);

                    SharedPrefs.savePref("isLogin", true);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
//                        intent.putExtra("user", InstaUtils.getUserId());
//                        intent.putExtra("database_id", String.valueOf(id));
                    intent.putExtra("isNewLogin", true);

                    try {
                        DownloadRecords.addLastLogin();
                    } catch (IOException | JSONException e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                        e.printStackTrace();
                    }

                    Toast.makeText(getApplicationContext(), "Login Successfull", Toast.LENGTH_SHORT).show();
                    startActivity(intent);


                } catch (JSONException | IOException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
                    e.printStackTrace();
                }

            } else {
                Toast.makeText(getApplicationContext(), "Error in getting user details - LOGIN", Toast.LENGTH_LONG).show();

            }
        }
    }


}
