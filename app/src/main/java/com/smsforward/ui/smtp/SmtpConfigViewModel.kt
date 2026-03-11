package com.smsforward.ui.smtp

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smsforward.data.local.entity.SmtpConfig
import com.smsforward.data.repository.GmailAuthManager
import com.smsforward.data.repository.SmtpConfigRepository
import com.smsforward.domain.usecase.SendEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SmtpConfigState(
    val host: String = "",
    val port: String = "465",
    val username: String = "",
    val password: String = "",
    val useTls: Boolean = true,
    val useGmailApi: Boolean = false,
    val gmailEmail: String? = null,
    val isTesting: Boolean = false,
    val testResult: String? = null,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SmtpConfigViewModel @Inject constructor(
    private val smtpConfigRepository: SmtpConfigRepository,
    private val sendEmailUseCase: SendEmailUseCase,
    private val gmailAuthManager: GmailAuthManager
) : ViewModel() {

    private val _state = MutableStateFlow(SmtpConfigState())
    val state = _state.asStateFlow()

    init {
        // Check Gmail sign-in state
        val gmailEmail = gmailAuthManager.getEmail()
        if (gmailEmail != null) {
            _state.update { it.copy(useGmailApi = true, gmailEmail = gmailEmail) }
        }

        // Load SMTP config
        viewModelScope.launch {
            smtpConfigRepository.get()?.let { config ->
                _state.update {
                    it.copy(
                        host = config.host,
                        port = config.port.toString(),
                        username = config.username,
                        password = config.password,
                        useTls = config.useTls
                    )
                }
            }
        }
    }

    fun updateHost(value: String) = _state.update { it.copy(host = value) }
    fun updatePort(value: String) = _state.update { it.copy(port = value) }
    fun updateUsername(value: String) = _state.update { it.copy(username = value) }
    fun updatePassword(value: String) = _state.update { it.copy(password = value) }
    fun updateUseTls(value: Boolean) = _state.update { it.copy(useTls = value) }

    fun setUseGmailApi(value: Boolean) = _state.update {
        it.copy(useGmailApi = value, testResult = null, error = null)
    }

    fun getGoogleSignInIntent(): Intent = gmailAuthManager.getSignInIntent()

    fun handleGoogleSignInResult(data: Intent?) {
        val result = gmailAuthManager.handleSignInResult(data)
        if (result.isSuccess) {
            _state.update {
                it.copy(
                    gmailEmail = result.getOrNull(),
                    error = null,
                    testResult = null
                )
            }
        } else {
            _state.update {
                it.copy(error = "Google giriş başarısız: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            gmailAuthManager.signOut()
            _state.update {
                it.copy(gmailEmail = null, useGmailApi = false, testResult = null)
            }
        }
    }

    fun save() {
        val s = _state.value
        viewModelScope.launch {
            smtpConfigRepository.save(
                SmtpConfig(
                    host = s.host.trim(),
                    port = s.port.toIntOrNull() ?: 465,
                    username = s.username.trim(),
                    password = s.password,
                    useTls = s.useTls
                )
            )
            _state.update { it.copy(isSaved = true) }
        }
    }

    fun testConnection() {
        _state.update { it.copy(isTesting = true, testResult = null, error = null) }
        viewModelScope.launch {
            if (!_state.value.useGmailApi) {
                // Save SMTP config first
                val s = _state.value
                smtpConfigRepository.save(
                    SmtpConfig(
                        host = s.host.trim(),
                        port = s.port.toIntOrNull() ?: 465,
                        username = s.username.trim(),
                        password = s.password,
                        useTls = s.useTls
                    )
                )
            }

            val result = sendEmailUseCase.testConnection()
            _state.update {
                val errorMsg = result.exceptionOrNull()?.let { err ->
                    when {
                        err is javax.mail.AuthenticationFailedException ||
                            err.message?.contains("Username and Password not accepted") == true ->
                            "Kimlik doğrulama başarısız. Gmail kullanıyorsanız Gmail API modunu deneyin."
                        err.message?.contains("timeout", ignoreCase = true) == true ->
                            "Bağlantı zaman aşımı. Sunucu adresi ve portu kontrol edin."
                        else -> "Hata: ${err.message}"
                    }
                }
                it.copy(
                    isTesting = false,
                    testResult = if (result.isSuccess) "Bağlantı başarılı!"
                    else errorMsg ?: "Bilinmeyen hata"
                )
            }
        }
    }
}
