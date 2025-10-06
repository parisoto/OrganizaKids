package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "rewards")
public class Reward {
    @PrimaryKey(autoGenerate = true) public long id;
    public String title;
    public String description;
    public int costPoints;

    public Reward(String title, String description, int costPoints) {
        this.title = title;
        this.description = description;
        this.costPoints = costPoints;
    }
}