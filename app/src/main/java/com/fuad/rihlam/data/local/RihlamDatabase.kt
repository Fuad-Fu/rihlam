package com.fuad.rihlam.data.local

import android.content.Context
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.fuad.rihlam.data.local.dao.DayDao
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.dao.WeekGoalDao
import com.fuad.rihlam.data.local.entity.DayActionEntity
import com.fuad.rihlam.data.local.entity.DayEntity
import com.fuad.rihlam.data.local.entity.GoalEntity
import com.fuad.rihlam.data.local.entity.WeekGoalEntity

@Database(
    entities = [DayEntity::class, DayActionEntity::class, GoalEntity::class, WeekGoalEntity::class],
    version = 4,
    exportSchema = false,
)
@ColumnTypeConverters(Converters::class)
abstract class RihlamDatabase : RoomDatabase() {
    abstract fun dayDao(): DayDao
    abstract fun goalDao(): GoalDao
    abstract fun weekGoalDao(): WeekGoalDao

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
