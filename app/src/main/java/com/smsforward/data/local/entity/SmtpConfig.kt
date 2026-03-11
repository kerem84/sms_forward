package com.smsforward.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smtp_config")
data class SmtpConfig(
    @PrimaryKey val id: Int = 1,
    val host: String = "",
    val port: Int = 587,
    val username: String = "",
    val password: String = "",
    val useTls: Boolean = true
)
