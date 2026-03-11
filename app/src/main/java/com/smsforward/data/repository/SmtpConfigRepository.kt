package com.smsforward.data.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.smsforward.data.local.dao.SmtpConfigDao
import com.smsforward.data.local.entity.SmtpConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmtpConfigRepository @Inject constructor(
    private val dao: SmtpConfigDao,
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs = EncryptedSharedPreferences.create(
        context,
        "smtp_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun observe(): Flow<SmtpConfig?> = dao.observe().map { config ->
        config?.copy(password = encryptedPrefs.getString("smtp_password", "") ?: "")
    }

    suspend fun get(): SmtpConfig? {
        val config = dao.get() ?: return null
        return config.copy(password = encryptedPrefs.getString("smtp_password", "") ?: "")
    }

    suspend fun save(config: SmtpConfig) {
        encryptedPrefs.edit().putString("smtp_password", config.password).apply()
        dao.upsert(config.copy(password = ""))
    }
}
