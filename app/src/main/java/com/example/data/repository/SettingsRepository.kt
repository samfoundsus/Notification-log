package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "notification_log_settings"
)

enum class ThemeOption(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeOption =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

enum class ContrastOption(val storageKey: String) {
    DEFAULT("default"),
    MEDIUM("medium"),
    HIGH("high");

    companion object {
        fun fromKey(key: String?): ContrastOption =
            entries.firstOrNull { it.storageKey == key } ?: DEFAULT
    }
}

enum class AutoDeleteOption(val storageKey: String, val days: Int?) {
    OFF("off", null),
    DAYS_7("7_days", 7),
    DAYS_30("30_days", 30),
    DAYS_90("90_days", 90);

    companion object {
        fun fromKey(key: String?): AutoDeleteOption =
            entries.firstOrNull { it.storageKey == key } ?: DAYS_30
    }
}

data class UserSettings(
    val themeOption: ThemeOption = ThemeOption.SYSTEM,
    val contrastOption: ContrastOption = ContrastOption.DEFAULT,
    val dynamicColorEnabled: Boolean = true,
    val hideOngoingAndSystem: Boolean = false,
    val autoDeleteEnabled: Boolean = false,
    val autoDeleteOption: AutoDeleteOption = AutoDeleteOption.OFF,
    val autoCheckUpdates: Boolean = true,
    val lastUpdateCheckEpochMs: Long = 0L
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_option")
        val CONTRAST = stringPreferencesKey("contrast_option")
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val HIDE_ONGOING_AND_SYSTEM = booleanPreferencesKey("hide_ongoing_and_system")
        val AUTO_DELETE_ENABLED = booleanPreferencesKey("auto_delete_enabled")
        val AUTO_DELETE_OPTION = stringPreferencesKey("auto_delete_option")
        val LAST_NON_OFF_AUTO_DELETE = stringPreferencesKey("last_non_off_auto_delete")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val LAST_UPDATE_CHECK_EPOCH_MS = longPreferencesKey("last_update_check_epoch_ms")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val theme = ThemeOption.fromKey(prefs[Keys.THEME])
        val contrast = ContrastOption.fromKey(prefs[Keys.CONTRAST])
        val dynamicColor = prefs[Keys.DYNAMIC_COLOR_ENABLED] ?: true
        val hideOngoing = prefs[Keys.HIDE_ONGOING_AND_SYSTEM] ?: false
        val rawAutoDelete = prefs[Keys.AUTO_DELETE_OPTION]
        val autoDeleteOption = if (rawAutoDelete == null) {
            AutoDeleteOption.OFF
        } else {
            AutoDeleteOption.fromKey(rawAutoDelete)
        }
        val enabled = prefs[Keys.AUTO_DELETE_ENABLED] ?: (autoDeleteOption != AutoDeleteOption.OFF)
        val autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true
        val lastUpdateCheckEpochMs = prefs[Keys.LAST_UPDATE_CHECK_EPOCH_MS] ?: 0L
        UserSettings(
            themeOption = theme,
            contrastOption = contrast,
            dynamicColorEnabled = dynamicColor,
            hideOngoingAndSystem = hideOngoing,
            autoDeleteEnabled = enabled,
            autoDeleteOption = if (enabled && autoDeleteOption == AutoDeleteOption.OFF) {
                AutoDeleteOption.DAYS_30
            } else if (!enabled) {
                AutoDeleteOption.OFF
            } else {
                autoDeleteOption
            },
            autoCheckUpdates = autoCheckUpdates,
            lastUpdateCheckEpochMs = lastUpdateCheckEpochMs
        )
    }

    suspend fun getSettingsSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setThemeOption(option: ThemeOption) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME] = option.storageKey
        }
    }

    suspend fun setContrastOption(option: ContrastOption) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CONTRAST] = option.storageKey
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DYNAMIC_COLOR_ENABLED] = enabled
        }
    }

    suspend fun setHideOngoingAndSystem(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HIDE_ONGOING_AND_SYSTEM] = enabled
        }
    }

    suspend fun setAutoDeleteEnabled(enabled: Boolean): AutoDeleteOption {
        var resolvedOption = AutoDeleteOption.OFF
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_DELETE_ENABLED] = enabled
            if (enabled) {
                val restored = AutoDeleteOption.fromKey(prefs[Keys.LAST_NON_OFF_AUTO_DELETE])
                val target = if (restored == AutoDeleteOption.OFF) AutoDeleteOption.DAYS_30 else restored
                prefs[Keys.AUTO_DELETE_OPTION] = target.storageKey
                resolvedOption = target
            } else {
                prefs[Keys.AUTO_DELETE_OPTION] = AutoDeleteOption.OFF.storageKey
                resolvedOption = AutoDeleteOption.OFF
            }
        }
        return resolvedOption
    }

    suspend fun setAutoDeleteOption(option: AutoDeleteOption) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_DELETE_OPTION] = option.storageKey
            if (option == AutoDeleteOption.OFF) {
                prefs[Keys.AUTO_DELETE_ENABLED] = false
            } else {
                prefs[Keys.AUTO_DELETE_ENABLED] = true
                prefs[Keys.LAST_NON_OFF_AUTO_DELETE] = option.storageKey
            }
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_CHECK_UPDATES] = enabled
        }
    }

    suspend fun setLastUpdateCheckEpochMs(timestampMs: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LAST_UPDATE_CHECK_EPOCH_MS] = timestampMs
        }
    }
}
