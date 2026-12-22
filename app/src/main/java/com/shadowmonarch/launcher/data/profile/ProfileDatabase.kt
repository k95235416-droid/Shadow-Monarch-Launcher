package com.shadowmonarch.launcher.data.profile

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ProfileEntity::class], version = 1, exportSchema = false)
abstract class ProfileDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    companion object {
        fun create(context: Context): ProfileDatabase =
            Room.databaseBuilder(context, ProfileDatabase::class.java, "shadow_profiles.db")
                .build()
    }
}
