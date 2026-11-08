package com.fuad.rihlam.data.local

import androidx.room3.ColumnTypeConverter
import kotlinx.datetime.LocalDate

class Converters {
    @ColumnTypeConverter
    fun localDateToString(date: LocalDate): String = date.toString()

    @ColumnTypeConverter
    fun stringToLocalDate(value: String): LocalDate = LocalDate.parse(value)
}
