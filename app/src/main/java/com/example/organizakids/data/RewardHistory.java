package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class RewardHistory {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long childId;
    public long rewardId;

    public String title;
    public int costPoints;
    public long redeemedAt; // timestamp do resgate

    public RewardHistory(long childId, long rewardId, String title, int costPoints, long redeemedAt) {
        this.childId = childId;
        this.rewardId = rewardId;
        this.title = title;
        this.costPoints = costPoints;
        this.redeemedAt = redeemedAt;
    }
}