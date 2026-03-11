package com.smsforward.ui.dashboard

import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.local.entity.MessageLog
import com.smsforward.data.repository.MessageLogRepository
import com.smsforward.data.repository.RuleRepository
import com.smsforward.service.SmsForwarderService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardState(
    val isServiceRunning: Boolean = false,
    val totalMessages: Int = 0,
    val sentCount: Int = 0,
    val failedCount: Int = 0,
    val pendingCount: Int = 0,
    val ruleCount: Int = 0,
    val recentMessages: List<MessageLog> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val app: Application,
    private val messageLogRepository: MessageLogRepository,
    ruleRepository: RuleRepository
) : ViewModel() {

    private val _serviceRunning = MutableStateFlow(false)

    private val statsFlow = combine(
        messageLogRepository.observeTotalCount(),
        messageLogRepository.observeCountByStatus(ForwardStatus.SENT),
        messageLogRepository.observeCountByStatus(ForwardStatus.FAILED),
        messageLogRepository.observeCountByStatus(ForwardStatus.PENDING)
    ) { total, sent, failed, pending ->
        Stats(total, sent, failed, pending)
    }

    val state: StateFlow<DashboardState> = combine(
        _serviceRunning,
        statsFlow,
        ruleRepository.observeCount(),
        messageLogRepository.observeRecent()
    ) { running, stats, ruleCount, recent ->
        DashboardState(
            isServiceRunning = running,
            totalMessages = stats.total,
            sentCount = stats.sent,
            failedCount = stats.failed,
            pendingCount = stats.pending,
            ruleCount = ruleCount,
            recentMessages = recent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    fun toggleService(start: Boolean) {
        val intent = Intent(app, SmsForwarderService::class.java)
        if (start) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                app.startForegroundService(intent)
            } else {
                app.startService(intent)
            }
            _serviceRunning.value = true
        } else {
            app.stopService(intent)
            _serviceRunning.value = false
        }
    }

    private data class Stats(val total: Int, val sent: Int, val failed: Int, val pending: Int)
}
