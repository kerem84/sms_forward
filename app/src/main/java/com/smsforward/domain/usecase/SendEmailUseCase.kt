package com.smsforward.domain.usecase

import android.util.Base64
import com.smsforward.data.local.entity.ForwardingRule
import com.smsforward.data.local.entity.SmtpConfig
import com.smsforward.data.repository.GmailAuthManager
import com.smsforward.data.repository.SmtpConfigRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties
import javax.inject.Inject
import javax.mail.Message
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

class SendEmailUseCase @Inject constructor(
    private val smtpConfigRepository: SmtpConfigRepository,
    private val gmailAuthManager: GmailAuthManager
) {
    suspend operator fun invoke(
        sender: String,
        body: String,
        receivedAt: Long,
        rule: ForwardingRule
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (gmailAuthManager.isSignedIn()) {
            sendViaGmailApi(sender, body, receivedAt, rule)
        } else {
            sendViaSmtp(sender, body, receivedAt, rule)
        }
    }

    private suspend fun sendViaGmailApi(
        sender: String,
        body: String,
        receivedAt: Long,
        rule: ForwardingRule
    ): Result<Unit> = runCatching {
        val token = gmailAuthManager.getAccessToken()
        val fromEmail = gmailAuthManager.getEmail()
            ?: throw IllegalStateException("Gmail email not available")

        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(receivedAt))

        val subject = rule.emailSubjectTemplate
            .replace("{sender}", sender)
            .replace("{date}", dateStr)

        val emailBody = buildString {
            appendLine("Gönderen: $sender")
            appendLine("Tarih: $dateStr")
            appendLine()
            appendLine(body)
        }

        val recipients = rule.recipientEmails
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val rawEmail = buildString {
            appendLine("From: $fromEmail")
            appendLine("To: ${recipients.joinToString(", ")}")
            appendLine("Subject: =?UTF-8?B?${Base64.encodeToString(subject.toByteArray(), Base64.NO_WRAP)}?=")
            appendLine("Content-Type: text/plain; charset=UTF-8")
            appendLine()
            append(emailBody)
        }

        val base64Email = Base64.encodeToString(
            rawEmail.toByteArray(),
            Base64.URL_SAFE or Base64.NO_WRAP
        )

        val url = URL("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Authorization", "Bearer $token")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true
        conn.connectTimeout = 15000
        conn.readTimeout = 15000

        conn.outputStream.use { out ->
            out.write("""{"raw":"$base64Email"}""".toByteArray())
        }

        val code = conn.responseCode
        if (code !in 200..299) {
            val errorBody = conn.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
            throw RuntimeException("Gmail API error ($code): $errorBody")
        }
    }

    private suspend fun sendViaSmtp(
        sender: String,
        body: String,
        receivedAt: Long,
        rule: ForwardingRule
    ): Result<Unit> = runCatching {
        val config = smtpConfigRepository.get()
            ?: throw IllegalStateException("SMTP not configured")

        if (config.host.isBlank() || config.username.isBlank()) {
            throw IllegalStateException("SMTP configuration incomplete")
        }

        val props = buildSmtpProperties(config, 15000)

        val session = Session.getInstance(props, object : javax.mail.Authenticator() {
            override fun getPasswordAuthentication() =
                javax.mail.PasswordAuthentication(config.username, config.password)
        })

        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(receivedAt))

        val subject = rule.emailSubjectTemplate
            .replace("{sender}", sender)
            .replace("{date}", dateStr)

        val emailBody = buildString {
            appendLine("Gönderen: $sender")
            appendLine("Tarih: $dateStr")
            appendLine()
            appendLine(body)
        }

        val recipients = rule.recipientEmails
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(config.username))
            recipients.forEach { addr ->
                addRecipient(Message.RecipientType.TO, InternetAddress(addr))
            }
            setSubject(subject, "UTF-8")
            setText(emailBody, "UTF-8")
        }

        Transport.send(message)
    }

    private fun buildSmtpProperties(config: SmtpConfig, timeout: Int): Properties {
        return Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.host", config.host)
            put("mail.smtp.port", config.port.toString())
            put("mail.smtp.connectiontimeout", timeout.toString())
            put("mail.smtp.timeout", timeout.toString())
            put("mail.smtp.writetimeout", timeout.toString())
            if (config.port == 465) {
                put("mail.smtp.ssl.enable", "true")
                put("mail.smtp.socketFactory.port", "465")
                put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
            } else if (config.useTls) {
                put("mail.smtp.starttls.enable", "true")
            }
        }
    }

    suspend fun testConnection(): Result<Unit> = withContext(Dispatchers.IO) {
        if (gmailAuthManager.isSignedIn()) {
            testGmailApi()
        } else {
            testSmtp()
        }
    }

    private suspend fun testGmailApi(): Result<Unit> = runCatching {
        val token = gmailAuthManager.getAccessToken()
        val url = URL("https://gmail.googleapis.com/gmail/v1/users/me/profile")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.setRequestProperty("Authorization", "Bearer $token")
        conn.connectTimeout = 10000
        conn.readTimeout = 10000

        val code = conn.responseCode
        if (code !in 200..299) {
            val errorBody = conn.errorStream?.bufferedReader()?.readText() ?: "Unknown error"
            throw RuntimeException("Gmail API error ($code): $errorBody")
        }
    }

    private suspend fun testSmtp(): Result<Unit> = runCatching {
        val config = smtpConfigRepository.get()
            ?: throw IllegalStateException("SMTP not configured")

        val props = buildSmtpProperties(config, 10000)

        val session = Session.getInstance(props, object : javax.mail.Authenticator() {
            override fun getPasswordAuthentication() =
                javax.mail.PasswordAuthentication(config.username, config.password)
        })

        val protocol = if (config.port == 465) "smtps" else "smtp"
        val transport = session.getTransport(protocol)
        transport.connect()
        transport.close()
    }
}
