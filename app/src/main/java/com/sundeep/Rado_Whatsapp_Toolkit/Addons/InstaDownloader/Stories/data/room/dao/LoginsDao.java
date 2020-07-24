package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.tables.Logins;

import java.util.List;


@Dao
public interface LoginsDao {

    @Query("Select * From login_table")
    LiveData<List<Logins>> getAllUsers();

    @Query("Select * From login_table Where id = :id")
    Logins getSelectedUser(int id);

    @Insert
    long insert(Logins logins);

    @Query("Delete From login_table Where id = :id")
    int delete(int id);



    @Query("UPDATE login_table\n" +
            "SET user_name = :username, profile_pic = :userProfileImage\n" +
            "WHERE id=:id;")
    void updateUserNameInfo(Integer id, String username, String userProfileImage);

    @Query("SELECT id FROM login_table WHERE user_name= :username")
    int checkIfUserExist(String username);


}

