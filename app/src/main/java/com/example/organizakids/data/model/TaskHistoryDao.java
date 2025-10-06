package com.example.organizakids.data.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TaskHistoryDao {
    @Insert long insert(TaskHistory h);

    @Query("SELECT * FROM task_history ORDER BY timestamp DESC")
    List<TaskHistory> getAll();

    @Query("SELECT * FROM task_history WHERE childId = :childId ORDER BY timestamp DESC")
    List<TaskHistory> getByChild(long childId);
}
