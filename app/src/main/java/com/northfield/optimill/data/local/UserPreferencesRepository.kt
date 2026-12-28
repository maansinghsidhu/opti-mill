package com.northfield.optimill.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.optiMillDataStore by preferencesDataStore(name = "optimill_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val dynamicColorEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val readingDistanceMm: Int = 400,
    val debugProPreview: Boolean = false,
    val activeProfileId: Long = 1L,
    val lastSyncedAtMillis: Long = 0L,
    val cloudEmail: String = "",
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val READING_DISTANCE = intPreferencesKey("reading_distance_mm")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at_millis")
        val CLOUD_EMAIL = stringPreferencesKey("cloud_email")
    }

    val preferencesFlow: Flow<UserPreferences> = context.optiMillDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        UserPreferences(
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            themeMode = themeMode,
            readingDistanceMm = prefs[Keys.READING_DISTANCE] ?: 400,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L,
            lastSyncedAtMillis = prefs[Keys.LAST_SYNCED_AT] ?: 0L,
            cloudEmail = prefs[Keys.CLOUD_EMAIL] ?: "",
        )
    }

    suspend fun snapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.optiMillDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.optiMillDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setReadingDistanceMm(distanceMm: Int) {
        withContext(Dispatchers.IO) {
            context.optiMillDataStore.edit { it[Keys.READING_DISTANCE] = distanceMm.coerceIn(250, 750) }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.optiMillDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setActiveProfileId(id: Long) {
        withContext(Dispatchers.IO) {
            context.optiMillDataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = id }
        }
    }

    suspend fun updateCloudSyncMeta(email: String, syncedAtMillis: Long) {
        withContext(Dispatchers.IO) {
            context.optiMillDataStore.edit {
                it[Keys.CLOUD_EMAIL] = email
                it[Keys.LAST_SYNCED_AT] = syncedAtMillis
            }
        }
    }
}
