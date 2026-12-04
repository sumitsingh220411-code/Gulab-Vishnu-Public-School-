package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SchoolProfile::class,
        SchoolAccount::class,
        ClassSchedule::class,
        Assignment::class,
        AssignmentProgress::class,
        AttendanceRecord::class,
        Notice::class,
        MessageThread::class,
        ThreadMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GvpsDatabase : RoomDatabase() {
    abstract fun gvpsDao(): GvpsDao

    companion object {
        @Volatile
        private var INSTANCE: GvpsDatabase? = null

        fun getInstance(context: Context): GvpsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GvpsDatabase::class.java,
                    "gvps_portal.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
