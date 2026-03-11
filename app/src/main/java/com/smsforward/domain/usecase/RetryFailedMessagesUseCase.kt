package com.smsforward.domain.usecase

import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.repository.MessageLogRepository
import com.smsforward.data.repository.RuleRepository
import javax.inject.Inject

class RetryFailedMessagesUseCase @Inject constructor(
    private val messageLogRepository: MessageLogRepository,
    private val ruleRepository: RuleRepository,
    private val sendEmailUseCase: SendEmailUseCase
) {
    suspend operator fun invoke(): Int {
        val failed = messageLogRepository.getByStatus(ForwardStatus.FAILED)
        var retried = 0

        for (log in failed) {
            if (log.retryCount >= MAX_RETRIES) continue

            val rule = log.ruleId?.let { ruleRepository.getById(it) } ?: continue

            messageLogRepository.updateStatus(log.id, ForwardStatus.SENDING)
            val result = sendEmailUseCase(log.sender, log.body, log.receivedAt, rule)

            if (result.isSuccess) {
                messageLogRepository.markSent(log.id)
                retried++
            } else {
                messageLogRepository.updateStatus(
                    log.id,
                    ForwardStatus.FAILED,
                    result.exceptionOrNull()?.message
                )
            }
        }

        return retried
    }

    companion object {
        const val MAX_RETRIES = 5
    }
}
