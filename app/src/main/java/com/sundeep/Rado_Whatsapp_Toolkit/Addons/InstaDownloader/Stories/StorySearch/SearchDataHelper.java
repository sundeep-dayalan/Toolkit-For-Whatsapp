package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.StorySearch;

import android.content.Context;
import android.widget.Filter;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments.StoriesFragment;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.UserObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class SearchDataHelper {

    private static List<StorySuggestions> userObjects =new ArrayList<>();

    boolean isPopulated=false;

    public static HashMap<String, String> profilePicUrls = new HashMap<>();

    public static HashMap<String, String> userId = new HashMap<>();

    public static HashMap<String, String> userNames = new HashMap<>();

    public List<String> imageUrls = new ArrayList<>();

    Context context;

//    private static List<StorySuggestions> usernames =
//            new ArrayList<>(Arrays.asList(
//                    new StorySuggestions("SUN\nsun"),
//                    new StorySuggestions("DEEP\ndeep")
//                    ));

//    private static List<StorySuggestions> usernames =
//            new ArrayList<>(Arrays.asList(
//                    new StorySuggestions("SUN\nsun"),
//                    new StorySuggestions("DEEP\ndeep")
//            ));

    static ArrayList  <String> toCheckDup=new ArrayList<>();

    public  void findSuggestions(Context context, String query, final int limit, final long simulatedDelay,
                                       final OnFindSuggestionsListener listener) {

        this.context=context;
        new Filter() {

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {

                //if (! ((Insta_Downloader)context).isSearchDataPopulatedInDataHelper) {
                    populateStoriesList();
               // }

                try {
                    Thread.sleep(simulatedDelay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                SearchDataHelper.resetSuggestionsHistory();
                List<StorySuggestions> suggestionList = new ArrayList<>();
                if (!(constraint == null || constraint.length() == 0)) {

                    for (StorySuggestions suggestion : userObjects) {
                        if (suggestion.getBody().toUpperCase()
                                .contains(constraint.toString().toUpperCase()) && !( toCheckDup.contains(suggestion.getBody()))) {


                            toCheckDup.add(suggestion.getBody());
                            suggestionList.add(suggestion);

                            if (limit != -1 && suggestionList.size() == limit) {
                                break;
                            }
                        }
                    }

                    toCheckDup.clear();
                }

                FilterResults results = new FilterResults();
                Collections.sort(suggestionList, new Comparator<StorySuggestions>() {
                    @Override
                    public int compare(StorySuggestions lhs, StorySuggestions rhs) {
                        return lhs.getIsHistory() ? -1 : 0;
                    }
                });
                results.values = suggestionList;
                results.count = suggestionList.size();

                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {

                if (listener != null) {
                    listener.onResults((List<StorySuggestions>) results.values);
                }
            }
        }.filter(query);

    }

    private  void populateStoriesList() {

//        UserObject object = (UserObject) StoriesFragment.userObjectList.get(StoriesFragment.userObjectList.size()-1);
//        System.out.println(object.getRealName());

        userObjects.clear();
        profilePicUrls.clear();
        userId.clear();
        userNames.clear();



        for(int i=0;i< StoriesFragment.userObjectList.size();i++){
            UserObject object = (UserObject) StoriesFragment.userObjectList.get(i);
            String realName=object.getRealName();
            String userName=object.getUserName();

            profilePicUrls.put(realName+"\n"+userName,object.getImage());
            userId.put(realName+"\n"+userName,object.getUserId());
            userNames.put(realName+"\n"+userName,object.getUserName());



            //System.out.println("getImage().........................."+object.getImage());
            //System.out.println("getBitmap().........................."+object.getBitmap().toString());

            System.out.println("Populating..........................");

           // if( ! (toCheckDup.contains(userName))){
                userObjects.add( new StorySuggestions(realName+"\n"+userName));
              //  toCheckDup.add(userName);
           // }

        }

        //((Insta_Downloader)context).isSearchDataPopulatedInDataHelper=true;


    }

    public interface OnFindSuggestionsListener {
        void onResults(List<StorySuggestions> results);
    }

    public static void resetSuggestionsHistory() {
        for (StorySuggestions colorSuggestion : userObjects) {
            colorSuggestion.setIsHistory(false);
        }
    }

}
