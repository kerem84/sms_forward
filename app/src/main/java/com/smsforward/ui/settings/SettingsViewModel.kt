package com.smsforward.ui.settings

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smsforward.data.repository.MessageLogRepository
import com.smsforward.service.SmsForwarderService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val isBatteryOptimized: Boolean = true,
    val logRetentionDays: Int = 30,
    val logsCleared: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val app: Application,
    private val messageLogRepository: MessageLogRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    init {
        checkBatteryOptimization()
    }

    fun checkBatteryOptimization() {
        val pm = app.getSystemService(Context.POWER_SERVICE) as PowerManager
        _state.update {
            it.copy(isBatteryOptimized = !pm.isIgnoringBatteryOptimizations(app.packageName))
        }
    }

    fun getBatteryOptimizationIntent(): Intent {
        return Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${app.packageName}")
        }
    }

    fun startServiceOnBoot() {
        val intent = Intent(app, SmsForwarderService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            app.startForegroundService(intent)
        } else {
            app.startService(intent)
        }
    }

    fun setLogRetentionDays(days: Int) {
        _state.update { it.copy(logRetentionDays = days) }
    }

    fun clearOldLogs() {
        viewModelScope.launch {
            val cutoff = System.currentTimeMillis() - (_state.value.logRetentionDays * 24L * 60 * 60 * 1000)
            messageLogRepository.deleteOlderThan(cutoff)
            _state.update { it.copy(logsCleared = true) }
        }
    }
}
