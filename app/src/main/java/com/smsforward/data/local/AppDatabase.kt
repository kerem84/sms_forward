package com.smsforward.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.smsforward.data.local.dao.ForwardingRuleDao
import com.smsforward.data.local.dao.MessageLogDao
import com.smsforward.data.local.dao.SmtpConfigDao
import com.smsforward.data.local.entity.ForwardingRule
import com.smsforward.data.local.entity.MessageLog
import com.smsforward.data.local.entity.SmtpConfig

@Database(
    entities = [ForwardingRule::class, MessageLog::class, SmtpConfig::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun forwardingRuleDao(): ForwardingRuleDao
    abstract fun messageLogDao(): MessageLogDao
    abstract fun smtpConfigDao(): SmtpConfigDao
}
