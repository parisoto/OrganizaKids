package com.example.organizakids.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RewardHistoryDao {
    @Insert
    long insert(RewardHistory history);

    @Query("SELECT * FROM RewardHistory WHERE childId = :childId ORDER BY redeemedAt DESC")
    List<RewardHistory> getByChild(long childId);

    @Query("DELETE FROM RewardHistory")
    void clear();
}