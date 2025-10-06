package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "points_ledger")
public class PointsEntry {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** "EARN" (ganho) ou "SPEND" (gasto) */
    public String type;

    /** Quantidade de pontos (sempre positiva) */
    public int amount;

    /** Texto livre: ex. "Concluiu: Arrumar o quarto" ou "Recompensa: 30 min de tablet" */
    public String description;

    /** Snapshot opcional do título da tarefa concluída (pode ser null) */
    public String taskTitle;

    /** Epoch millis do registro */
    public long timestampMillis;
}
