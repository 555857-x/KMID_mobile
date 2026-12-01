package com.pad24.kmidmobile.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pad24.kmidmobile.ui.components.KmidButton
import com.pad24.kmidmobile.ui.theme.KmidColors
import com.pad24.kmidmobile.ui.viewmodel.AuthEvent
import com.pad24.kmidmobile.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

/*
 * Layar auth (sama dengan web): Masuk, Daftar, Verifikasi OTP, Lupa Kata Sandi, Sandi Baru.
 * Email wajib @mail.ugm.ac.id (dicek backend, rule UgmEmail).
 */

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotClick: () -> Unit,
    vm: AuthViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.events.collect { if (it is AuthEvent.LoggedIn) onLoggedIn() }
    }

    AuthScaffold(
        title = "Masuk ke KMID",
        subtitle = "Gunakan email UGM (@mail.ugm.ac.id) untuk mengakses Portal Pendaftar.",
        error = state.error,
    ) {
        AuthField(email, { email = it }, "Email UGM", state.fieldErrors["email"], KeyboardType.Email)
        AuthField(password, { password = it }, "Kata sandi", state.fieldErrors["password"], KeyboardType.Password, isPassword = true)
        TextButton(onClick = onForgotClick) { Text("Lupa kata sandi?", color = KmidColors.Blue) }
        KmidButton(
            text = if (state.loading) "Memproses..." else "Masuk",
            onClick = { vm.login(email, password) },
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = onRegisterClick, modifier = Modifier.fillMaxWidth()) {
            Text("Belum punya akun? Daftar", color = KmidColors.Blue)
        }
    }
}

@Composable
fun RegisterScreen(
    onOtpSent: (email: String) -> Unit,
    onLoginClick: () -> Unit,
    vm: AuthViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.events.collect { if (it is AuthEvent.OtpSent) onOtpSent(it.email) }
    }

    AuthScaffold(
        title = "Daftar Akun KMID",
        subtitle = "Kode OTP 6 angka akan dikirim ke email UGM kamu. Akun aktif setelah kode benar.",
        error = state.error,
    ) {
        AuthField(name, { name = it }, "Nama lengkap", state.fieldErrors["name"])
        AuthField(email, { email = it }, "Email UGM (@mail.ugm.ac.id)", state.fieldErrors["email"], KeyboardType.Email)
        AuthField(password, { password = it }, "Kata sandi (min. 8 karakter)", state.fieldErrors["password"], KeyboardType.Password, isPassword = true)
        AuthField(confirm, { confirm = it }, "Ulangi kata sandi", null, KeyboardType.Password, isPassword = true)
        KmidButton(
            text = if (state.loading) "Mengirim kode..." else "Daftar & Kirim OTP",
            onClick = { vm.register(name, email, password, confirm) },
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
            Text("Sudah punya akun? Masuk", color = KmidColors.Blue)
        }
    }
}

/** purpose = "register" atau "reset". */
@Composable
fun OtpScreen(
    email: String,
    purpose: String,
    onRegisterVerified: () -> Unit,
    onResetVerified: (resetToken: String) -> Unit,
    vm: AuthViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var code by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.events.collect {
            when (it) {
                AuthEvent.LoggedIn -> onRegisterVerified()
                is AuthEvent.ResetVerified -> onResetVerified(it.resetToken)
                else -> Unit
            }
        }
    }
    // Kode baru saja dikirim: tombol kirim ulang dikunci 60 detik (sama dengan backend).
    LaunchedEffect(Unit) { vm.startCooldown(60) }
    // Hitung mundur tombol kirim ulang.
    LaunchedEffect(state.resendWait) {
        if (state.resendWait > 0) { delay(1000); vm.tickResend() }
    }

    AuthScaffold(
        title = "Verifikasi Email",
        subtitle = "Masukkan 6 angka kode yang dikirim ke $email. Kode berlaku 5 menit.",
        error = state.error,
        info = state.info,
    ) {
        AuthField(
            value = code,
            onChange = { if (it.length <= 6 && it.all(Char::isDigit)) code = it },
            label = "Kode OTP",
            error = state.fieldErrors["code"],
            keyboard = KeyboardType.NumberPassword,
        )
        KmidButton(
            text = if (state.loading) "Memeriksa..." else "Verifikasi",
            onClick = { vm.verifyOtp(email, purpose, code) },
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
            onClick = { vm.resend(email, purpose) },
            enabled = state.resendWait == 0 && !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.resendWait > 0) "Kirim ulang kode (${state.resendWait} dtk)" else "Kirim ulang kode",
                color = if (state.resendWait > 0) KmidColors.Muted else KmidColors.Blue,
            )
        }
    }
}

@Composable
fun LupaSandiScreen(onOtpSent: (email: String) -> Unit, vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.events.collect { if (it is AuthEvent.OtpSent) onOtpSent(it.email) }
    }

    AuthScaffold(
        title = "Lupa Kata Sandi",
        subtitle = "Masukkan email akunmu. Jika terdaftar, kode OTP akan dikirim ke email tersebut.",
        error = state.error,
    ) {
        AuthField(email, { email = it }, "Email UGM", state.fieldErrors["email"], KeyboardType.Email)
        KmidButton(
            text = if (state.loading) "Mengirim..." else "Kirim Kode OTP",
            onClick = { vm.forgot(email) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun SandiBaruScreen(resetToken: String, onDone: () -> Unit, vm: AuthViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.events.collect {
            if (it is AuthEvent.PasswordChanged) {
                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                onDone()
            }
        }
    }

    AuthScaffold(
        title = "Buat Kata Sandi Baru",
        subtitle = "Isi dalam 10 menit. Setelah tersimpan, semua perangkat lain otomatis keluar.",
        error = state.error,
    ) {
        AuthField(password, { password = it }, "Kata sandi baru (min. 8 karakter)", state.fieldErrors["password"], KeyboardType.Password, isPassword = true)
        AuthField(confirm, { confirm = it }, "Ulangi kata sandi baru", null, KeyboardType.Password, isPassword = true)
        KmidButton(
            text = if (state.loading) "Menyimpan..." else "Simpan Kata Sandi",
            onClick = { vm.resetPassword(resetToken, password, confirm) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ---------------------------------------------------------------------------

@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    error: String?,
    info: String? = null,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = KmidColors.Ink, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = KmidColors.Muted)
        Spacer(Modifier.height(8.dp))
        if (error != null) MessageBox(error, KmidColors.Red, Color(0xFFFFEEF1))
        if (info != null && error == null) MessageBox(info, KmidColors.Green, KmidColors.GreenSoft)
        content()
    }
}

@Composable
private fun MessageBox(text: String, fg: Color, bg: Color) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = fg,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(12.dp),
    )
}

@Composable
private fun AuthField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboard: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    )
}
