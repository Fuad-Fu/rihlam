package com.fuad.rihlam.data.preferences

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

private val Context.planDataStore by preferencesDataStore(name = "plan_prefs")

class PlanPreferences private constructor(private val context: Context) {

    val planFlow: Flow<PlanConfig> = context.planDataStore.data.map { prefs ->
        val startStr = prefs[START_DATE]
        val endStr = prefs[END_DATE]
        if (startStr != null && endStr != null) {
            PlanConfig(LocalDate.parse(startStr), LocalDate.parse(endStr))
        } else {
            PlanConfig(DEFAULT_START, DEFAULT_END)
        }
    }

    suspend fun savePlan(start: LocalDate, end: LocalDate) {
        context.planDataStore.edit { prefs ->
            prefs[START_DATE] = start.toString()
            prefs[END_DATE] = end.toString()
        }
    }

    companion object {
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var INSTANCE: PlanPreferences? = null

        fun get(context: Context): PlanPreferences =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: PlanPreferences(context.applicationContext).also { INSTANCE = it }
            }

        private val DEFAULT_START = LocalDate(2026, 10, 25)
        private val DEFAULT_END = LocalDate(2027, 1, 22)

        private val START_DATE = stringPreferencesKey("plan_start_date")
        private val END_DATE = stringPreferencesKey("plan_end_date")
    }
}
