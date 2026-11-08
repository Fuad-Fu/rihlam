package com.fuad.rihlam.data.local

import android.content.Context
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [DayEntity::class, DayActionEntity::class],
    version = 1,
    exportSchema = false,
)
@ColumnTypeConverters(Converters::class)
abstract class RihlamDatabase : RoomDatabase() {

    abstract fun dayDao(): DayDao

    companion object {
        @Volatile
        private var INSTANCE: RihlamDatabase? = null

        fun get(context: Context): RihlamDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RihlamDatabase::class.java,
                    "rihlam.db",
                ).build().also { INSTANCE = it }
            }
    }
}
