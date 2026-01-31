package com.example.snoredetector.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SleepSessionEntity::class, SnoreEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SnoreDatabase : RoomDatabase() {
    abstract fun dao(): SnoreDao

    companion object {
        fun build(context: Context): SnoreDatabase =
            Room.databaseBuilder(context, SnoreDatabase::class.java, "snore.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
