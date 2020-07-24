package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.repositry;

import androidx.lifecycle.LiveData;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.tables.Downloads;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.tables.Logins;

import java.util.List;


public interface DataRepositry {


  LiveData<List<Logins>> getAllUsers();

    Logins getSelectedUser(int id);

    long addNewUser(Logins logins);

    int deleteExistingUser(int id);


    LiveData<List<Downloads>> getAllDownloads();


    Downloads getSelectedDownload(int id);


    long addDownloadedData(Downloads downloads);

    int deleteDownloadedData(int id);


    int checkIfUserExist(String username);


    void updateUserNameInfo(Integer id, String username, String userProfileImage);
}
