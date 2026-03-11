package com.smsforward.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smsforward.data.local.entity.ForwardingRule
import com.smsforward.data.local.entity.MessageLog
import com.smsforward.data.repository.MessageLogRepository
import com.smsforward.data.repository.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LogDetailState(
    val log: MessageLog? = null,
    val rule: ForwardingRule? = null
)

@HiltViewModel
class LogDetailViewModel @Inject constructor(
    private val messageLogRepository: MessageLogRepository,
    private val ruleRepository: RuleRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LogDetailState())
    val state = _state.asStateFlow()

    fun load(logId: Long) {
        viewModelScope.launch {
            messageLogRepository.observeById(logId).collect { log ->
                val rule = log?.ruleId?.let { ruleRepository.getById(it) }
                _state.update { LogDetailState(log = log, rule = rule) }
            }
        }
    }
}
