package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils;

import android.text.Html;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.ImageCropper.NormalCrop.sample.App;
import com.sundeep.Rado_Whatsapp_Toolkit.activity.CrashReport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.HashMap;

public class HtmlParser {


    public HashMap<String, String> getFollowedUserDataAndMediaDescription(String html) {

        String description, username, profilePicUrl;
        HashMap<String, String> result = new HashMap<>();

        Document doc = Jsoup.parse(html);
        System.out.println("Document:");
        Elements scriptElements = doc.getElementsByTag("script");
        for (int j = 0; j < scriptElements.size(); j++) {

            String scriptData = scriptElements.get(j).data();
            if (scriptData.startsWith("window.__additionalDataLoaded")) {
                scriptData = scriptData.substring(scriptData.indexOf('{'), scriptData.length() - 2);


                html = scriptData;

                System.out.println("scriptData:");

                for (int k = 0; k < html.length(); k++) {
                    if ((k + 3000) < html.length() - 1) {
                        System.out.println(html.substring(k, k + 3000));
                    } else {
                        System.out.println(html.substring(k, html.length()));
                    }

                    k += 3000;
                }

                try {
                    JSONObject root = new JSONObject(html);
                    JSONObject graphql = root.getJSONObject("graphql");
                    JSONObject shortcodeMedia = graphql.getJSONObject("shortcode_media");
                    if(shortcodeMedia.has("product_type")){
                        String productType=shortcodeMedia.getString("product_type");
                        if(productType.equalsIgnoreCase("igtv")){
                            description=shortcodeMedia.getString("title");

                        } else{
                            JSONObject edge_media_to_caption = shortcodeMedia.getJSONObject("edge_media_to_caption");
                            JSONArray edgesOfMediaToCaption = edge_media_to_caption.getJSONArray("edges");
                            JSONObject edgeObject = edgesOfMediaToCaption.getJSONObject(0);
                            JSONObject node = edgeObject.getJSONObject("node");
                            description = node.getString("text");
                        }
                    }
                    else{
                        JSONObject edge_media_to_caption = shortcodeMedia.getJSONObject("edge_media_to_caption");
                        JSONArray edgesOfMediaToCaption = edge_media_to_caption.getJSONArray("edges");
                        JSONObject edgeObject = edgesOfMediaToCaption.getJSONObject(0);
                        JSONObject node = edgeObject.getJSONObject("node");
                        description = node.getString("text");
                    }

                    System.out.println("Text" + description);

                    JSONObject owner = shortcodeMedia.getJSONObject("owner");
                    username = owner.getString("username");
                    profilePicUrl = owner.getString("profile_pic_url");
                    profilePicUrl = profilePicUrl.replace("\\u0026", "&");


                    result.put("username", username);
                    result.put("profilepicurl", profilePicUrl);
                    result.put("description", description);


                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                    e.printStackTrace();
                }


            }

        }

        return result;

    }

    public ArrayList<String> getMediaData(String html) {
        ArrayList<String> array = new ArrayList<>();

        Document doc = Jsoup.parse(html);
        System.out.println("Document:");
        Elements scriptElements = doc.getElementsByTag("script");
        for (int j = 0; j < scriptElements.size(); j++) {
            //System.out.println(scriptElements.get(j).data());
            String scriptData = scriptElements.get(j).data();
            if (scriptData.startsWith("window.__additionalDataLoaded")) {
                scriptData = scriptData.substring(scriptData.indexOf('{'), scriptData.length() - 2);
                html = scriptData;

                try {
                    JSONObject root = new JSONObject(html);
                    array.clear();
                    JSONObject graphql = root.getJSONObject("graphql");
                    JSONObject shortcodeMedia = graphql.getJSONObject("shortcode_media");


                    try {
                        JSONObject edgeSidecarToChildren = shortcodeMedia.getJSONObject("edge_sidecar_to_children");
                        JSONArray edgesOfSidecarToChildren = edgeSidecarToChildren.getJSONArray("edges");
                        System.out.println("length::" + edgesOfSidecarToChildren.length());
                        for (int i = 0; i < edgesOfSidecarToChildren.length(); i++) {
                            JSONObject singleEdgeOfSidecarToChildren = edgesOfSidecarToChildren.getJSONObject(i);
                            JSONObject nodeOfSidecarToChildren = singleEdgeOfSidecarToChildren.getJSONObject("node");
                            if (nodeOfSidecarToChildren.has("video_url")) {
                                String urlString = nodeOfSidecarToChildren.getString("video_url");
                                urlString = urlString.replace("\\u0026", "&");
                                array.add(urlString);
                            } else {
                                String urlString = nodeOfSidecarToChildren.getString("display_url");
                                urlString = urlString.replace("\\u0026", "&");
                                array.add(urlString);
                            }
                        }
                    } catch (Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                        e.printStackTrace();
                    }

                    System.out.println("12345:" + array.size());
                    if (array.size() == 0) {

                        if (shortcodeMedia.has("video_url")) {
                            String urlString = shortcodeMedia.getString("video_url");
                            urlString = urlString.replace("\\u0026", "&");
                            array.add(urlString);
                        } else {
                            String urlString = shortcodeMedia.getString("display_url");
                            urlString = urlString.replace("\\u0026", "&");
                            array.add(urlString);
                        }
                    }


                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                    e.printStackTrace();
                }


            }

        }

        return array;
    }


    public boolean getIsFollowing(String html) {
        boolean isFollowing = false;


        Document doc = Jsoup.parse(html);
        System.out.println("Document: " + html);
        Elements scriptElements = doc.getElementsByTag("script");
        for (int j = 0; j < scriptElements.size(); j++) {
            //System.out.println(scriptElements.get(j).data());
            String scriptData = scriptElements.get(j).data();

            if (scriptData.startsWith("window.__additionalDataLoaded")) {
                isFollowing = true;
                break;
            }

        }

        return isFollowing;
    }


    public HashMap<String, String> getUnfollowedUserData(String html) {

        HashMap<String, String> result = new HashMap<>();

        Document doc = Jsoup.parse(html);
        System.out.println("Document: " + html);
        Elements scriptElements = doc.getElementsByTag("script");

        for (int i = 0; i < scriptElements.size(); i++) {

            String jsonString = scriptElements.get(i).data();
            if (jsonString.startsWith("window._sharedData =")) {
                try {
                    jsonString = jsonString.substring(jsonString.indexOf('{'), jsonString.length() - 1);

                    System.out.println("Start::");

                    JSONObject root = new JSONObject(jsonString);
                    JSONObject entryData = root.getJSONObject("entry_data");
                    JSONArray profilePageArray = entryData.getJSONArray("ProfilePage");
                    JSONObject profilePage = profilePageArray.getJSONObject(0);
                    JSONObject graphql = profilePage.getJSONObject("graphql");
                    JSONObject user = graphql.getJSONObject("user");
                    String fullName = user.getString("full_name");
                    String username = user.getString("username");
                    String profilePicUrl = user.getString("profile_pic_url");
                    profilePicUrl = profilePicUrl.replace("\\u0026", "&");

                    System.out.println("Fetched Profile Details");
                    System.out.println("fullName:" + fullName + " usernamme:" + username + " profilepic: " + profilePicUrl);

                    result.put("fullname", fullName);
                    result.put("username", username);
                    result.put("profilepicurl", profilePicUrl);


                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, App.getAppContext());
                    e.printStackTrace();
                }

            }


        }

        return result;

    }


}
