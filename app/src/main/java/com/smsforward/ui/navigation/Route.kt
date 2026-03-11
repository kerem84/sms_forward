package com.smsforward.ui.navigation

object Route {
    const val DASHBOARD = "dashboard"
    const val RULES = "rules"
    const val RULE_EDITOR = "rule_editor/{ruleId}"
    const val SMTP_CONFIG = "smtp_config"
    const val LOGS = "logs"
    const val LOG_DETAIL = "log_detail/{logId}"
    const val SETTINGS = "settings"

    fun ruleEditor(ruleId: Long = 0) = "rule_editor/$ruleId"
    fun logDetail(logId: Long) = "log_detail/$logId"
}
