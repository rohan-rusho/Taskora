package com.appuiy67ghultra.taskora.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val date: String,
    val time: String,
    val priority: String, // High, Medium, Low
    val progress: Int,
    val category: String,
    val colorRes: Int,
    val isCompleted: Boolean = false,
    val projectId: Int? = null
)
