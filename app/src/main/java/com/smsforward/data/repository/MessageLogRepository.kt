package com.smsforward.data.repository

import androidx.paging.PagingSource
import com.smsforward.data.local.dao.MessageLogDao
import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.local.entity.MessageLog
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageLogRepository @Inject constructor(
    private val dao: MessageLogDao
) {
    fun pagingAll(): PagingSource<Int, MessageLog> = dao.pagingAll()
    fun pagingByStatus(status: ForwardStatus): PagingSource<Int, MessageLog> = dao.pagingByStatus(status)
    fun observeById(id: Long): Flow<MessageLog?> = dao.observeById(id)
    fun observeTotalCount(): Flow<Int> = dao.observeTotalCount()
    fun observeCountByStatus(status: ForwardStatus): Flow<Int> = dao.observeCountByStatus(status)
    fun observeRecent(limit: Int = 5): Flow<List<MessageLog>> = dao.observeRecent(limit)

    suspend fun getById(id: Long): MessageLog? = dao.getById(id)
    suspend fun getByStatus(status: ForwardStatus): List<MessageLog> = dao.getByStatus(status)
    suspend fun insert(log: MessageLog): Long = dao.insert(log)
    suspend fun updateStatus(id: Long, status: ForwardStatus, error: String? = null) = dao.updateStatus(id, status, error)
    suspend fun markSent(id: Long) = dao.markSent(id)
    suspend fun deleteOlderThan(before: Long) = dao.deleteOlderThan(before)
}
