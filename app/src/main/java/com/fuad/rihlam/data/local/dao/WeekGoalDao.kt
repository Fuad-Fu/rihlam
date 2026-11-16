package com.fuad.rihlam.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.fuad.rihlam.data.local.entity.WeekGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeekGoalDao {

    @Query("SELECT * FROM week_goals WHERE weekNumber = :weekNumber")
    fun observeWeek(weekNumber: Int): Flow<List<WeekGoalEntity>>

    @Query("""
        SELECT COUNT(*) FROM week_goals
        WHERE weekNumber = :week
          AND skipped = 0
          AND outcome IS NULL
    """)
    fun observeUnmarkedCount(week: Int): Flow<Int>

    @Upsert
    suspend fun upsert(entry: WeekGoalEntity)

    @Upsert
    suspend fun upsertAll(entries: List<WeekGoalEntity>)

    @Query("DELETE FROM week_goals WHERE weekNumber = :weekNumber")
    suspend fun deleteWeek(weekNumber: Int)

    @Query("SELECT * FROM week_goals ORDER BY weekNumber")
    fun observeAllWeekGoals(): Flow<List<WeekGoalEntity>>
}
