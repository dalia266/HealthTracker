package com.example.myhealthtracker.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MemoryTestDao {
    @Insert
    void insert(MemoryTestResult result);

    @Query("SELECT * FROM memory_tests ORDER BY date DESC")
    List<MemoryTestResult> getAllResults();
}