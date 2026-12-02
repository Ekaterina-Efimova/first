package com.example.first.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.first.data.db.dao.AppDetailsDao
import com.example.first.data.db.entity.AppDetailsEntity

@Database(
    entities = [AppDetailsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}