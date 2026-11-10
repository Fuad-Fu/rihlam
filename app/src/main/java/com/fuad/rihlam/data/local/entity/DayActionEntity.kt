package com.fuad.rihlam.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "day_actions",
    foreignKeys = [
        ForeignKey(
            entity = DayEntity::class,
            parentColumns = ["date"],
            childColumns = ["dayDate"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("dayDate")],
)
data class DayActionEntity(
    @PrimaryKey val id: String,
    val dayDate: LocalDate,
    val text: String,
    val time: String,
    val state: String?,
    val sortOrder: Int,
)
