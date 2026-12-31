package com.example.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.repository.AutoDeleteOption
import com.example.data.repository.ContrastOption
import com.example.data.repository.NotificationRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.ThemeOption
import com.example.data.repository.UserSettings
import com.example.util.UpdateCheckResult
import com.example.util.UpdateChecker
import com.example.work.AutoDeleteScheduler
import com.example.work.AutoDeleteWorker
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UpdateCheckUiState {
    data object Idle : UpdateCheckUiState()
    data object Checking : UpdateCheckUiState()
    data object UpToDate : UpdateCheckUiState()
    data class Available(val version: String, val downloadUrl: String) : UpdateCheckUiState()
    data object Failed : UpdateCheckUiState()
}

class SettingsViewModel(
    private val appContext: Context,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    val settingsState: StateFlow<UserSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    val savedNotificationsCount: StateFlow<Int> = notificationRepository.totalSavedCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    private val _updateCheckState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Idle)
    val updateCheckState: StateFlow<UpdateCheckUiState> = _updateCheckState.asStateFlow()

    private val _isClearingAll = MutableStateFlow(false)
    val isClearingAll: StateFlow<Boolean> = _isClearingAll.asStateFlow()

    private val _allClearedChannel = Channel<Unit>(Channel.CONFLATED)
    val allClearedEvents: Flow<Unit> = _allClearedChannel.receiveAsFlow()

    private val _updateAvailableChannel = Channel<UpdateCheckResult.UpdateAvailable>(Channel.CONFLATED)
    val updateAvailableEvents: Flow<UpdateCheckResult.UpdateAvailable> = _updateAvailableChannel.receiveAsFlow()

    private var hasRunAutoCheckThisSession = false

    fun updateTheme(option: ThemeOption) {
        viewModelScope.launch {
            settingsRepository.setThemeOption(option)
        }
    }

    fun updateContrast(option: ContrastOption) {
        viewModelScope.launch {
            settingsRepository.setContrastOption(option)
        }
    }

    fun updateDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColorEnabled(enabled)
        }
    }

    fun updateHideOngoingAndSystem(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHideOngoingAndSystem(enabled)
        }
    }

    fun updateAutoDeleteEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val resolvedOption = settingsRepository.setAutoDeleteEnabled(enabled)
            AutoDeleteScheduler.updatePeriodicSchedule(
                context = appContext,
                option = resolvedOption,
                rescheduleOnValueChange = true
            )
            val days = resolvedOption.days
            if (enabled && days != null && days > 0) {
                val cutoff = System.currentTimeMillis() - days * AutoDeleteWorker.MILLIS_PER_DAY
                notificationRepository.deleteOlderThan(cutoff)
            }
        }
    }

    fun updateAutoDeleteOption(option: AutoDeleteOption) {
        viewModelScope.launch {
            settingsRepository.setAutoDeleteOption(option)
            AutoDeleteScheduler.updatePeriodicSchedule(
                context = appContext,
                option = option,
                rescheduleOnValueChange = true
            )
            val days = option.days
            if (days != null && days > 0) {
                val cutoff = System.currentTimeMillis() - days * AutoDeleteWorker.MILLIS_PER_DAY
                notificationRepository.deleteOlderThan(cutoff)
            }
        }
    }

    fun updateAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoCheckUpdates(enabled)
        }
    }

    fun checkForUpdates() {
        val repo = BuildConfig.GITHUB_REPO
        if (repo.isBlank() || _updateCheckState.value is UpdateCheckUiState.Checking) return
        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckUiState.Checking
            val result = UpdateChecker.checkForUpdate(
                githubRepo = repo,
                currentVersion = BuildConfig.VERSION_NAME
            )
            settingsRepository.setLastUpdateCheckEpochMs(System.currentTimeMillis())
            _updateCheckState.value = when (result) {
                UpdateCheckResult.UpToDate -> UpdateCheckUiState.UpToDate
                is UpdateCheckResult.UpdateAvailable -> UpdateCheckUiState.Available(
                    version = result.latestVersion,
                    downloadUrl = result.downloadUrl
                )
                UpdateCheckResult.Failed -> UpdateCheckUiState.Failed
            }
        }
    }

    fun autoCheckForUpdatesIfNeeded() {
        val repo = BuildConfig.GITHUB_REPO
        if (repo.isBlank() || hasRunAutoCheckThisSession) return
        hasRunAutoCheckThisSession = true

        viewModelScope.launch {
            val settings = settingsRepository.getSettingsSnapshot()
            if (!settings.autoCheckUpdates) return@launch
            val now = System.currentTimeMillis()
            if (now - settings.lastUpdateCheckEpochMs < UpdateChecker.AUTO_CHECK_INTERVAL_MS) {
                return@launch
            }
            val result = UpdateChecker.checkForUpdate(
                githubRepo = repo,
                currentVersion = BuildConfig.VERSION_NAME
            )
            settingsRepository.setLastUpdateCheckEpochMs(now)
            if (result is UpdateCheckResult.UpdateAvailable) {
                _updateCheckState.value = UpdateCheckUiState.Available(
                    version = result.latestVersion,
                    downloadUrl = result.downloadUrl
                )
                _updateAvailableChannel.trySend(result)
            }
        }
    }

    fun clearAllNotifications() {
        if (_isClearingAll.value) return
        viewModelScope.launch {
            _isClearingAll.value = true
            try {
                notificationRepository.deleteAll()
                _allClearedChannel.trySend(Unit)
            } finally {
                _isClearingAll.value = false
            }
        }
    }

    class Factory(
        private val appContext: Context,
        private val settingsRepository: SettingsRepository,
        private val notificationRepository: NotificationRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(
                appContext.applicationContext,
                settingsRepository,
                notificationRepository
            ) as T
        }
    }
}
