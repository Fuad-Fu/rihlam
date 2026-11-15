package com.fuad.rihlam.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.fuad.rihlam.data.local.entity.DayActionEntity
import com.fuad.rihlam.data.local.entity.DayEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface DayDao {

    @Query("SELECT * FROM days WHERE date = :date")
    fun observeDay(date: LocalDate): Flow<DayEntity?>

    @Query("SELECT * FROM day_actions WHERE dayDate = :date ORDER BY sortOrder")
    fun observeActions(date: LocalDate): Flow<List<DayActionEntity>>

    @Upsert
    suspend fun upsertDay(day: DayEntity)

    @Upsert
    suspend fun upsertAction(action: DayActionEntity)

    @Query("DELETE FROM day_actions WHERE id = :id")
    suspend fun deleteAction(id: String)

    @Query("DELETE FROM day_actions WHERE dayDate = :date")
    suspend fun deleteActionsForDay(date: LocalDate)

    @Query("INSERT OR IGNORE INTO days (date, isRestDay, reflection) VALUES (:date, 0, '')")
    suspend fun insertDayIfMissing(date: LocalDate)

    @Transaction
    suspend fun upsertActionEnsuringDay(action: DayActionEntity) {
        insertDayIfMissing(action.dayDate)
        upsertAction(action)
    }

    @Query("SELECT * FROM days")
    fun observeAllDays(): Flow<List<DayEntity>>

    @Query("SELECT * FROM day_actions")
    fun observeAllActions(): Flow<List<DayActionEntity>>

    @Query("DELETE FROM days")
    suspend fun clearAllDays()
}
