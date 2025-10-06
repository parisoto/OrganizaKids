package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "points")
public class Points {
    @PrimaryKey(autoGenerate = true)
    public long id;

    // positivo = ganho; negativo = gasto
    public int value;

    public String description;

    // epoch millis
    public long createdAt;

    public Points(int value, String description, long createdAt) {
        this.value = value;
        this.description = description;
        this.createdAt = createdAt;
    }

    // construtor vazio exigido pelo Room (opcional mas ajuda)
    public Points() {}
}