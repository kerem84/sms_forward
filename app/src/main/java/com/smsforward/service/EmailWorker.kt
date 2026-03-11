package com.smsforward.service

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.repository.MessageLogRepository
import com.smsforward.data.repository.RuleRepository
import com.smsforward.domain.usecase.SendEmailUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class EmailWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val messageLogRepository: MessageLogRepository,
    private val ruleRepository: RuleRepository,
    private val sendEmailUseCase: SendEmailUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val logId = inputData.getLong("logId", -1)
        if (logId == -1L) return Result.failure()

        val log = messageLogRepository.getById(logId) ?: return Result.failure()
        val rule = log.ruleId?.let { ruleRepository.getById(it) } ?: return Result.failure()

        messageLogRepository.updateStatus(logId, ForwardStatus.SENDING)

        val result = sendEmailUseCase(log.sender, log.body, log.receivedAt, rule)

        return if (result.isSuccess) {
            Log.i("EmailWorker", "Email sent successfully for logId=$logId")
            messageLogRepository.markSent(logId)
            Result.success()
        } else {
            val error = result.exceptionOrNull()
            Log.e("EmailWorker", "Email failed for logId=$logId attempt=$runAttemptCount", error)
            messageLogRepository.updateStatus(
                logId,
                ForwardStatus.FAILED,
                error?.message
            )
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }
}
