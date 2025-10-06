package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.Nullable;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    @Nullable public String description;
    public int points;
    public int hour;
    public int minute;

    // persistido como String: "DAILY" | "WEEKLY" | "SPECIFIC_DATES"
    @Nullable public String recurrenceType;
    @Nullable public Integer weeklyDayOfWeek;
    @Nullable public String specificDatesMillisCsv;

    // vínculo com o filho
    public long childId;

    // 🔹 Campos necessários para suas queries:
    /** 0 = não concluída, 1 = concluída */
    public boolean completed = false;

    /** epoch millis para ordenação */
    public long createdAt = System.currentTimeMillis();
}