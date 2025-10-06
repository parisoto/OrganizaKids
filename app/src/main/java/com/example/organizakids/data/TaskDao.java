package com.example.organizakids.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    List<Task> getAll();

    @Query("SELECT * FROM tasks WHERE childId = :childId ORDER BY createdAt DESC")
    List<Task> getByChildId(long childId);

    @Query("SELECT * FROM tasks WHERE childId = :childId AND completed = 0 ORDER BY createdAt DESC")
    List<Task> getActiveByChild(long childId);

    // ✅ Versão observável com LiveData (é essa que seu Fragment usa):
    @Query("SELECT * FROM tasks WHERE childId = :childId AND completed = 0 ORDER BY createdAt DESC")
    LiveData<List<Task>> getActiveByChildLive(long childId);

    @Insert
    long insert(Task t);

    @Update
    int update(Task t);

    @Delete
    int delete(Task t);
}