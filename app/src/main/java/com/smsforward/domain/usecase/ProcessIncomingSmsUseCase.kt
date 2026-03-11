package com.smsforward.domain.usecase

import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.data.local.entity.ForwardingRule
import com.smsforward.data.local.entity.MessageLog
import com.smsforward.data.repository.MessageLogRepository
import com.smsforward.data.repository.RuleRepository
import javax.inject.Inject

class ProcessIncomingSmsUseCase @Inject constructor(
    private val ruleRepository: RuleRepository,
    private val messageLogRepository: MessageLogRepository
) {
    suspend operator fun invoke(sender: String, body: String): List<Long> {
        val rules = ruleRepository.getEnabled()
        val matchedRules = rules.filter { matches(it, sender, body) }

        if (matchedRules.isEmpty()) return emptyList()

        return matchedRules.map { rule ->
            messageLogRepository.insert(
                MessageLog(
                    sender = sender,
                    body = body,
                    ruleId = rule.id,
                    status = ForwardStatus.PENDING
                )
            )
        }
    }

    private fun matches(rule: ForwardingRule, sender: String, body: String): Boolean {
        if (rule.senderFilter != "*") {
            val pattern = rule.senderFilter
                .replace("*", ".*")
                .replace("+", "\\+")
            if (!sender.matches(Regex(pattern, RegexOption.IGNORE_CASE))) return false
        }

        val contentFilter = rule.contentFilter
        if (!contentFilter.isNullOrBlank()) {
            if (!body.contains(contentFilter, ignoreCase = true)) return false
        }

        return true
    }
}
