package com.example.ivanapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CleaningRecordDao {
    @Insert
    void insert(CleaningRecord record);

    @Delete
    void delete(CleaningRecord record);

    @Query("SELECT * FROM cleaning_records WHERE userId = :userId ORDER BY date DESC")
    List<CleaningRecord> getRecordsForUser(int userId);
}
