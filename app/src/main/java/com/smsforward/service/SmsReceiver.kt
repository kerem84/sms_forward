package com.smsforward.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.smsforward.domain.usecase.ProcessIncomingSmsUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var processIncomingSms: ProcessIncomingSmsUseCase

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val grouped = messages.groupBy { it.originatingAddress ?: "unknown" }

        val pendingResult = goAsync()

        scope.launch {
            try {
                for ((sender, parts) in grouped) {
                    val body = parts.joinToString("") { it.messageBody ?: "" }
                    val logIds = processIncomingSms(sender, body)

                    for (logId in logIds) {
                        val workRequest = OneTimeWorkRequestBuilder<EmailWorker>()
                            .setInputData(Data.Builder().putLong("logId", logId).build())
                            .build()

                        WorkManager.getInstance(context).enqueueUniqueWork(
                            "email_$logId",
                            ExistingWorkPolicy.KEEP,
                            workRequest
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
