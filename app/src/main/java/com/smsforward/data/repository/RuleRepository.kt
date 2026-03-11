package com.smsforward.data.repository

import com.smsforward.data.local.dao.ForwardingRuleDao
import com.smsforward.data.local.entity.ForwardingRule
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RuleRepository @Inject constructor(
    private val dao: ForwardingRuleDao
) {
    fun observeAll(): Flow<List<ForwardingRule>> = dao.observeAll()
    fun observeById(id: Long): Flow<ForwardingRule?> = dao.observeById(id)
    fun observeCount(): Flow<Int> = dao.observeCount()

    suspend fun getEnabled(): List<ForwardingRule> = dao.getEnabled()
    suspend fun getById(id: Long): ForwardingRule? = dao.getById(id)
    suspend fun save(rule: ForwardingRule): Long = dao.upsert(rule)
    suspend fun delete(rule: ForwardingRule) = dao.delete(rule)
    suspend fun setEnabled(id: Long, enabled: Boolean) = dao.setEnabled(id, enabled)
}
