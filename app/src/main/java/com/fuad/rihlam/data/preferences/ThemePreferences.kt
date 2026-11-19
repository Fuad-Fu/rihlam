package com.fuad.rihlam.data.preferences

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "theme_prefs")

class ThemePreferences private constructor(private val context: Context) {

    val themeModeFlow: Flow<Boolean?> = context.themeDataStore.data.map { prefs ->
        prefs[THEME_DARK]
    }

    suspend fun setThemeMode(dark: Boolean) {
        context.themeDataStore.edit { it[THEME_DARK] = dark }
    }

    suspend fun clearThemeMode() {
        context.themeDataStore.edit { it.remove(THEME_DARK) }
    }

    companion object {
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var INSTANCE: ThemePreferences? = null

        fun get(context: Context): ThemePreferences =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemePreferences(context.applicationContext).also { INSTANCE = it }
            }

        private val THEME_DARK = booleanPreferencesKey("theme_dark")
    }
}
