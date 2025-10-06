package com.example.organizakids.data;

import androidx.room.*;

import java.util.List;

@Dao
public interface RewardDao {
    @Insert long insert(Reward r);
    @Update int update(Reward r);
    @Delete int delete(Reward r);

    @Query("SELECT * FROM rewards ORDER BY costPoints ASC, title ASC")
    List<Reward> getAll();

    @Query("SELECT * FROM rewards WHERE id = :id LIMIT 1")
    Reward getById(long id);
}
