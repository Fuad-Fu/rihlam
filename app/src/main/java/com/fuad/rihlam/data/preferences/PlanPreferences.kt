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
import androidx.datastore.preferences.core.booleanPreferencesKey
private val Context.planDataStore by preferencesDataStore(name = "plan_prefs")

class PlanPreferences private constructor(private val context: Context) {

    val planFlow: Flow<PlanConfig?> = context.planDataStore.data.map { prefs ->
        val startStr = prefs[START_DATE]
        val endStr = prefs[END_DATE]
        if (startStr != null && endStr != null) {
            PlanConfig(LocalDate.parse(startStr), LocalDate.parse(endStr))
        } else {
            null
        }
    }

    val firstLaunchCompleteFlow: Flow<Boolean> = context.planDataStore.data.map { prefs ->
        prefs[FIRST_LAUNCH_COMPLETE] ?: false
    }

    suspend fun markFirstLaunchComplete() {
        context.planDataStore.edit { it[FIRST_LAUNCH_COMPLETE] = true }
    }

    suspend fun clearAll() {
        context.planDataStore.edit { it.clear() }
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

        private val START_DATE = stringPreferencesKey("plan_start_date")
        private val END_DATE = stringPreferencesKey("plan_end_date")

        private val GOALS_ONBOARDING_DONE = booleanPreferencesKey("goals_onboarding_done")

        private val FIRST_LAUNCH_COMPLETE = booleanPreferencesKey("first_launch_complete")
    }


    val goalsOnboardingDoneFlow: Flow<Boolean> = context.planDataStore.data.map { prefs ->
        prefs[GOALS_ONBOARDING_DONE] ?: false
    }

    suspend fun markGoalsOnboardingDone() {
        context.planDataStore.edit { prefs ->
            prefs[GOALS_ONBOARDING_DONE] = true
        }
    }
}
