package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChildProfile::class,
        PracticeSession::class,
        RecordingItem::class,
        AssessmentResult::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class NotqniDatabase : RoomDatabase() {
    abstract fun notqniDao(): NotqniDao

    companion object {
        @Volatile
        private var INSTANCE: NotqniDatabase? = null

        fun getInstance(context: Context): NotqniDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NotqniDatabase::class.java,
                    "notqni_speech.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
