package com.djconnect.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DjDao {
    @Query("SELECT * FROM djs")
    LiveData<List<DjEntity>> getAllDjs();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<DjEntity> djs);

    @Query("DELETE FROM djs")
    void deleteAll();
}