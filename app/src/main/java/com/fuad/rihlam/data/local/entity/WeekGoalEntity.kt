package com.fuad.rihlam.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "week_goals",
    primaryKeys = ["weekNumber", "goalId"],
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("weekNumber")],
)
data class WeekGoalEntity(
    val weekNumber: Int,
    val goalId: String,
    val outcome: String? = null,
    val skipped: Boolean = false,
    val note: String = "",
)
