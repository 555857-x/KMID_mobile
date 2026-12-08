package com.pad24.kmidmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad24.kmidmobile.data.remote.ApiClient
import com.pad24.kmidmobile.data.remote.EmailRequest
import com.pad24.kmidmobile.data.remote.LoginRequest
import com.pad24.kmidmobile.data.remote.OtpVerifyRequest
import com.pad24.kmidmobile.data.remote.RegisterRequest
import com.pad24.kmidmobile.data.remote.ResendRequest
import com.pad24.kmidmobile.data.remote.ResetPasswordRequest
import com.pad24.kmidmobile.data.remote.apiCall
import com.pad24.kmidmobile.data.remote.apiError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val info: String? = null,
    val resendWait: Int = 0,
)

/** Kejadian sekali jalan untuk navigasi. */
sealed interface AuthEvent {
    data object LoggedIn : AuthEvent
    data class OtpSent(val email: String, val purpose: String) : AuthEvent
    data class ResetVerified(val resetToken: String) : AuthEvent
    data class PasswordChanged(val message: String) : AuthEvent
    data object LoggedOut : AuthEvent
}

/** Login, register + OTP, lupa sandi. Alur sama dengan web (OtpAuthController). */
class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun clearMessages() = _state.update { it.copy(error = null, fieldErrors = emptyMap(), info = null) }

    fun login(email: String, password: String) = launchAction {
        apiCall { login(LoginRequest(email.trim(), password)) }
            .onSuccess { ApiClient.onLogin(it); _events.send(AuthEvent.LoggedIn) }
    }

    fun register(name: String, email: String, password: String, confirm: String) = launchAction {
        apiCall { register(RegisterRequest(name.trim(), email.trim(), password, confirm)) }
            .onSuccess {
                _state.update { s -> s.copy(info = it.message, resendWait = it.resendWait) }
                _events.send(AuthEvent.OtpSent(it.email, PURPOSE_REGISTER))
            }
    }

    fun forgot(email: String) = launchAction {
        apiCall { forgot(EmailRequest(email.trim())) }
            .onSuccess {
                _state.update { s -> s.copy(info = it.message, resendWait = it.resendWait) }
                _events.send(AuthEvent.OtpSent(it.email, PURPOSE_RESET))
            }
    }

    fun verifyOtp(email: String, purpose: String, code: String) = launchAction {
        if (purpose == PURPOSE_REGISTER) {
            apiCall { verifyRegister(OtpVerifyRequest(email, code)) }
                .onSuccess { ApiClient.onLogin(it); _events.send(AuthEvent.LoggedIn) }
        } else {
            apiCall { verifyForgot(OtpVerifyRequest(email, code)) }
                .onSuccess { _events.send(AuthEvent.ResetVerified(it.resetToken)) }
        }
    }

    fun resend(email: String, purpose: String) = launchAction {
        apiCall { resendOtp(ResendRequest(email, purpose)) }
            .onSuccess { _state.update { s -> s.copy(info = it.message, resendWait = it.resendWait ?: 60) } }
    }

    fun resetPassword(token: String, password: String, confirm: String) = launchAction {
        apiCall { resetPassword(ResetPasswordRequest(token, password, confirm)) }
            .onSuccess { _events.send(AuthEvent.PasswordChanged(it.message ?: "Kata sandi berhasil diubah.")) }
    }

    fun logout() = viewModelScope.launch {
        apiCall { logout() } // hasil diabaikan: token lokal tetap dihapus
        ApiClient.onLogout()
        _events.send(AuthEvent.LoggedOut)
    }

    fun startCooldown(seconds: Int) = _state.update { it.copy(resendWait = seconds) }

    fun tickResend() = _state.update { it.copy(resendWait = (it.resendWait - 1).coerceAtLeast(0)) }

    /** Bungkus loading + error untuk semua aksi. */
    private fun launchAction(block: suspend () -> Result<*>) {
        if (_state.value.loading) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, fieldErrors = emptyMap(), info = null) }
            val result = block()
            val err = result.exceptionOrNull()?.apiError
            _state.update { it.copy(loading = false, error = err?.message, fieldErrors = err?.fields ?: emptyMap()) }
        }
    }

    companion object {
        const val PURPOSE_REGISTER = "register"
        const val PURPOSE_RESET = "reset"
    }
}
