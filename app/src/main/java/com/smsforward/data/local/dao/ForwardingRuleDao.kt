package com.smsforward.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smsforward.data.local.entity.ForwardingRule
import kotlinx.coroutines.flow.Flow

@Dao
interface ForwardingRuleDao {

    @Query("SELECT * FROM forwarding_rules ORDER BY id DESC")
    fun observeAll(): Flow<List<ForwardingRule>>

    @Query("SELECT * FROM forwarding_rules WHERE isEnabled = 1")
    suspend fun getEnabled(): List<ForwardingRule>

    @Query("SELECT * FROM forwarding_rules WHERE id = :id")
    suspend fun getById(id: Long): ForwardingRule?

    @Query("SELECT * FROM forwarding_rules WHERE id = :id")
    fun observeById(id: Long): Flow<ForwardingRule?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: ForwardingRule): Long

    @Delete
    suspend fun delete(rule: ForwardingRule)

    @Query("SELECT COUNT(*) FROM forwarding_rules")
    fun observeCount(): Flow<Int>

    @Query("UPDATE forwarding_rules SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)
}
