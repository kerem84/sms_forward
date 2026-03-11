package com.smsforward.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.local.entity.MessageLog
import com.smsforward.data.repository.MessageLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@HiltViewModel
class LogsViewModel @Inject constructor(
    private val messageLogRepository: MessageLogRepository
) : ViewModel() {

    private val _statusFilter = MutableStateFlow<ForwardStatus?>(null)
    val statusFilter = _statusFilter.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val logs: Flow<PagingData<MessageLog>> = _statusFilter.flatMapLatest { status ->
        Pager(PagingConfig(pageSize = 20, enablePlaceholders = false)) {
            if (status != null) {
                messageLogRepository.pagingByStatus(status)
            } else {
                messageLogRepository.pagingAll()
            }
        }.flow
    }.cachedIn(viewModelScope)

    fun setFilter(status: ForwardStatus?) {
        _statusFilter.value = status
    }
}
