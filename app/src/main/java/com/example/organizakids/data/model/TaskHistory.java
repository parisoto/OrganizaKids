package com.example.organizakids.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Lançamentos de tarefas concluídas (ganho de pontos) */
@Entity(tableName = "task_history")
public class TaskHistory {
    @PrimaryKey(autoGenerate = true) public long id;

    public long childId;           // opcional se quiser por criança
    public String taskTitle;
    public int pointsGained;       // sempre positivo
    public long timestamp;         // System.currentTimeMillis()

    public TaskHistory(long childId, String taskTitle, int pointsGained, long timestamp) {
        this.childId = childId;
        this.taskTitle = taskTitle;
        this.pointsGained = pointsGained;
        this.timestamp = timestamp;
    }
}
