package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.Nullable;

@Entity(tableName = "ledger")
public class LedgerEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;

    // "TASK_COMPLETED" ou "REWARD_REDEEMED"
    public String type;

    public String description;   // ex.: "Concluiu: Arrumar cama"
    public int pointsChange;     // ganho: +10, gasto: -20
    public long timestampMillis; // System.currentTimeMillis()

    @Nullable
    public Long relatedId; // id da tarefa ou recompensa (opcional)
}
