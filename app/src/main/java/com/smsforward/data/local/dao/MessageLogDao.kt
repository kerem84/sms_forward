package com.smsforward.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.local.entity.MessageLog
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageLogDao {

    @Query("SELECT * FROM message_logs ORDER BY receivedAt DESC")
    fun pagingAll(): PagingSource<Int, MessageLog>

    @Query("SELECT * FROM message_logs WHERE status = :status ORDER BY receivedAt DESC")
    fun pagingByStatus(status: ForwardStatus): PagingSource<Int, MessageLog>

    @Query("SELECT * FROM message_logs WHERE id = :id")
    suspend fun getById(id: Long): MessageLog?

    @Query("SELECT * FROM message_logs WHERE id = :id")
    fun observeById(id: Long): Flow<MessageLog?>

    @Query("SELECT * FROM message_logs WHERE status = :status")
    suspend fun getByStatus(status: ForwardStatus): List<MessageLog>

    @Insert
    suspend fun insert(log: MessageLog): Long

    @Query("UPDATE message_logs SET status = :status, errorMessage = :error, retryCount = retryCount + 1 WHERE id = :id")
    suspend fun updateStatus(id: Long, status: ForwardStatus, error: String? = null)

    @Query("UPDATE message_logs SET status = :status, forwardedAt = :forwardedAt WHERE id = :id")
    suspend fun markSent(id: Long, status: ForwardStatus = ForwardStatus.SENT, forwardedAt: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM message_logs")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM message_logs WHERE status = :status")
    fun observeCountByStatus(status: ForwardStatus): Flow<Int>

    @Query("SELECT * FROM message_logs ORDER BY receivedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 5): Flow<List<MessageLog>>

    @Query("DELETE FROM message_logs WHERE receivedAt < :before")
    suspend fun deleteOlderThan(before: Long)
}
