// app/src/main/java/com/example/organizakids/data/ChildDao.java
package com.example.organizakids.data;

import androidx.room.*;
import java.util.List;

@Dao
public interface ChildDao {

    @Insert long insert(Child child);

    @Update int update(Child child);

    @Delete int delete(Child child);

    @Query("SELECT * FROM children ORDER BY nome")
    List<Child> getAll();

    // ⬇️ usado no login do filho
    @Query("SELECT * FROM children WHERE familyCode = :code AND pin = :pin LIMIT 1")
    Child getByFamilyAndPin(String code, String pin);

    @Query("SELECT * FROM children WHERE id = :id LIMIT 1")
    Child getById(long id);
}