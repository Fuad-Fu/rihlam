package com.fuad.rihlam.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(tableName = "days")
data class DayEntity(
    @PrimaryKey val date: LocalDate,
    val isRestDay: Boolean = false,
    val reflection: String = "",
)
