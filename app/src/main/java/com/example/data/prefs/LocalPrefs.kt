package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.betterEverydayDataStore by preferencesDataStore(name = "better_everyday_prefs")

data class LocalAppearancePrefs(
    val darkTheme: Boolean = true,
    val dynamicReflections: Boolean = true,
    val reducedMotion: Boolean = false,
    val defaultRestSec: Int = 90
)

class LocalPrefs(private val context: Context) {
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")
    private val keyDynamicReflections = booleanPreferencesKey("dynamic_reflections")
    private val keyReducedMotion = booleanPreferencesKey("reduced_motion")
    private val keyDefaultRest = intPreferencesKey("default_rest_sec")

    val prefs: Flow<LocalAppearancePrefs> = context.betterEverydayDataStore.data.map { p ->
        LocalAppearancePrefs(
            darkTheme = p[keyDarkTheme] ?: true,
            dynamicReflections = p[keyDynamicReflections] ?: true,
            reducedMotion = p[keyReducedMotion] ?: false,
            defaultRestSec = p[keyDefaultRest] ?: 90
        )
    }

    suspend fun update(
        darkTheme: Boolean? = null,
        dynamicReflections: Boolean? = null,
        reducedMotion: Boolean? = null,
        defaultRestSec: Int? = null
    ) {
        context.betterEverydayDataStore.edit { p ->
            darkTheme?.let { p[keyDarkTheme] = it }
            dynamicReflections?.let { p[keyDynamicReflections] = it }
            reducedMotion?.let { p[keyReducedMotion] = it }
            defaultRestSec?.let { p[keyDefaultRest] = it.coerceIn(10, 600) }
        }
    }
}
