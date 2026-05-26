package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val completed: Boolean = false,
    val priority: String = "Medium", // "High", "Medium", "Low"
    val timestamp: Long = System.currentTimeMillis()
)
