package com.smsforward.ui.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smsforward.data.local.entity.ForwardingRule
import com.smsforward.data.repository.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RuleEditorState(
    val label: String = "",
    val senderFilter: String = "*",
    val contentFilter: String = "",
    val recipientEmails: String = "",
    val emailSubjectTemplate: String = "SMS from {sender}",
    val isEnabled: Boolean = true,
    val isEditing: Boolean = false,
    val isSaved: Boolean = false
)

@HiltViewModel
class RuleEditorViewModel @Inject constructor(
    private val ruleRepository: RuleRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RuleEditorState())
    val state = _state.asStateFlow()

    private var editingId: Long = 0

    fun loadRule(ruleId: Long) {
        if (ruleId == 0L) return
        viewModelScope.launch {
            val rule = ruleRepository.getById(ruleId) ?: return@launch
            editingId = rule.id
            _state.update {
                RuleEditorState(
                    label = rule.label,
                    senderFilter = rule.senderFilter,
                    contentFilter = rule.contentFilter ?: "",
                    recipientEmails = rule.recipientEmails,
                    emailSubjectTemplate = rule.emailSubjectTemplate,
                    isEnabled = rule.isEnabled,
                    isEditing = true
                )
            }
        }
    }

    fun updateLabel(value: String) = _state.update { it.copy(label = value) }
    fun updateSenderFilter(value: String) = _state.update { it.copy(senderFilter = value) }
    fun updateContentFilter(value: String) = _state.update { it.copy(contentFilter = value) }
    fun updateRecipientEmails(value: String) = _state.update { it.copy(recipientEmails = value) }
    fun updateSubjectTemplate(value: String) = _state.update { it.copy(emailSubjectTemplate = value) }
    fun updateEnabled(value: Boolean) = _state.update { it.copy(isEnabled = value) }

    fun save() {
        val s = _state.value
        if (s.label.isBlank() || s.recipientEmails.isBlank()) return

        viewModelScope.launch {
            ruleRepository.save(
                ForwardingRule(
                    id = editingId,
                    label = s.label.trim(),
                    senderFilter = s.senderFilter.ifBlank { "*" },
                    contentFilter = s.contentFilter.ifBlank { null },
                    recipientEmails = s.recipientEmails.trim(),
                    emailSubjectTemplate = s.emailSubjectTemplate.ifBlank { "SMS from {sender}" },
                    isEnabled = s.isEnabled
                )
            )
            _state.update { it.copy(isSaved = true) }
        }
    }
}
