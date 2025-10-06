package com.example.organizakids.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PointsDao {

    @Insert
    long insert(Points p);

    @Query("SELECT * FROM points ORDER BY createdAt DESC")
    List<Points> getAll();

    // saldo = soma(value)
    @Query("SELECT COALESCE(SUM(value), 0) FROM points")
    int getBalance();

    // ganhos = soma(value > 0)
    @Query("SELECT COALESCE(SUM(value), 0) FROM points WHERE value > 0")
    int getTotalGains();

    // gastos = soma ABS(value < 0) para exibir como número positivo
    @Query("SELECT COALESCE(ABS(SUM(value)), 0) FROM points WHERE value < 0")
    int getTotalSpends();
}