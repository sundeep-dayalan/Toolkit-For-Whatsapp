package com.cradoapps.toolkit_for_whatsapp.Addons.InstaDownloader.Stories.StorySearch;

import android.os.Parcel;

import com.arlib.floatingsearchview.suggestions.model.SearchSuggestion;

public class StorySuggestions implements SearchSuggestion {

    private String username_name;
    private boolean mIsHistory = false;

    public StorySuggestions(String suggestion) {
        this.username_name = suggestion;
    }

    public StorySuggestions(Parcel source) {
        this.username_name = source.readString();
        this.mIsHistory = source.readInt() != 0;
    }

    public void setIsHistory(boolean isHistory) {
        this.mIsHistory = isHistory;
    }

    public boolean getIsHistory() {
        return this.mIsHistory;
    }


    @Override
    public String getBody() {
        return username_name;
    }

    public static final Creator<StorySuggestions> CREATOR = new Creator<StorySuggestions>() {
        @Override
        public StorySuggestions createFromParcel(Parcel in) {
            return new StorySuggestions(in);
        }

        @Override
        public StorySuggestions[] newArray(int size) {
            return new StorySuggestions[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(username_name);
        dest.writeInt(mIsHistory ? 1 : 0);
    }
}
