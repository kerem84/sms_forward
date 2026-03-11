package com.smsforward.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "forwarding_rules")
data class ForwardingRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val senderFilter: String = "*",
    val contentFilter: String? = null,
    val recipientEmails: String,
    val emailSubjectTemplate: String = "SMS from {sender}",
    val isEnabled: Boolean = true
)
