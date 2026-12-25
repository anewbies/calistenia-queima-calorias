package br.com.calisteniaqueimacalorias.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.calisteniaqueimacalorias.domain.model.ThemeMode
import br.com.calisteniaqueimacalorias.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calistenia_user_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val WEIGHT_KG = doublePreferencesKey("weight_kg")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val HEALTH_CONNECT_SYNC_ENABLED = booleanPreferencesKey("health_connect_sync_enabled")
    }

    val settingsFlow: Flow<UserSettings> = context.userPreferencesDataStore.data.map { prefs ->
        val weight = prefs[Keys.WEIGHT_KG]
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
        UserSettings(
            weightKg = weight,
            themeMode = themeMode,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            healthConnectSyncEnabled = prefs[Keys.HEALTH_CONNECT_SYNC_ENABLED] ?: false
        )
    }

    suspend fun setWeightKg(weightKg: Double?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (weightKg == null || weightKg <= 0.0) {
                prefs.remove(Keys.WEIGHT_KG)
            } else {
                prefs[Keys.WEIGHT_KG] = weightKg.coerceIn(25.0, 300.0)
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setHealthConnectSyncEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.HEALTH_CONNECT_SYNC_ENABLED] = enabled
        }
    }
}
