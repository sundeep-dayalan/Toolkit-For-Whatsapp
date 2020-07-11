package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.data.room.tables.Downloads;

import java.util.List;

@Dao
public interface Downloadsdao {

    @Query("Select * From downloads_table")
    LiveData<List<Downloads>> getAllDownloads();

    @Query("Select * From downloads_table Where id = :id")
    Downloads getSelectedDownload(int id);

    @Insert
    long insert(Downloads downloads);

    @Query("Delete From downloads_table Where id = :id")
    int delete(int id);

}
