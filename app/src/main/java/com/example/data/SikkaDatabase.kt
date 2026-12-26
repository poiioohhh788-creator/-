package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SikkaOrderEntity::class], version = 1, exportSchema = false)
abstract class SikkaDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: SikkaDatabase? = null

        fun getInstance(context: Context): SikkaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SikkaDatabase::class.java,
                    "sikka_database.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
