package com.appuiy67ghultra.taskora.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val taskCount: Int,
    val colorRes: Int,
    val iconRes: Int? = null
)
