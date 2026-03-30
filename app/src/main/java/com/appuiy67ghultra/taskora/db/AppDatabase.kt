package com.appuiy67ghultra.taskora.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.appuiy67ghultra.taskora.model.Project
import com.appuiy67ghultra.taskora.model.Subtask
import com.appuiy67ghultra.taskora.model.Task

@Database(entities = [Project::class, Task::class, Subtask::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "taskora_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
