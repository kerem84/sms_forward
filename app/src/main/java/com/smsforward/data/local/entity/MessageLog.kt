package com.smsforward.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "message_logs",
    foreignKeys = [
        ForeignKey(
            entity = ForwardingRule::class,
            parentColumns = ["id"],
            childColumns = ["ruleId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("ruleId"), Index("status"), Index("receivedAt")]
)
data class MessageLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val body: String,
    val receivedAt: Long = System.currentTimeMillis(),
    val forwardedAt: Long? = null,
    val ruleId: Long? = null,
    val status: ForwardStatus = ForwardStatus.PENDING,
    val retryCount: Int = 0,
    val errorMessage: String? = null
)
