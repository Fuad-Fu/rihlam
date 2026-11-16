package com.fuad.rihlam.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val tier: String = "secondary",
    val sortOrder: Int = 0,
    val isAchieved: Boolean = false
)
