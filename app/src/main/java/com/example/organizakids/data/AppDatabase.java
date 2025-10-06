package com.example.organizakids.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                Task.class,
                Child.class,
                Reward.class,
                RewardHistory.class,
                Points.class
        },
        version = 10,               // 🔼 aumenta a versão p/ recriar schema
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract ChildDao childDao();
    public abstract TaskDao taskDao();
    public abstract RewardDao rewardDao();
    public abstract RewardHistoryDao rewardHistoryDao();
    public abstract PointsDao pointsDao();

    public static AppDatabase getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "organizakids.db"
                            )
                            .fallbackToDestructiveMigration() // simples p/ TCC
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}