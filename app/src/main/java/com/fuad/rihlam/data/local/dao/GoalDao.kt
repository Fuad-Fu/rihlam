package com.fuad.rihlam.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.fuad.rihlam.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Query(
        """
            SELECT * FROM goals
            ORDER BY
            CASE tier
               WHEN 'primary' THEN 0
               WHEN 'secondary' THEN 1
               WHEN 'optional' THEN 2
               ELSE 3
            END,
            sortOrder
        """
    )
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT COUNT(*) FROM goals")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(goal: GoalEntity)

    @Upsert
    suspend fun upsertAll(goals: List<GoalEntity>)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM goals")
    suspend fun clearAll()
}
