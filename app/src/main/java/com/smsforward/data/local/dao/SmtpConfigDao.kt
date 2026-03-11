package com.smsforward.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smsforward.data.local.entity.SmtpConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface SmtpConfigDao {

    @Query("SELECT * FROM smtp_config WHERE id = 1")
    fun observe(): Flow<SmtpConfig?>

    @Query("SELECT * FROM smtp_config WHERE id = 1")
    suspend fun get(): SmtpConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: SmtpConfig)
}
