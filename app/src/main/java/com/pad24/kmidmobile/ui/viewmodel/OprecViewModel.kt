package com.pad24.kmidmobile.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pad24.kmidmobile.data.remote.JadwalRequest
import com.pad24.kmidmobile.data.remote.OprecResponse
import com.pad24.kmidmobile.data.remote.apiCall
import com.pad24.kmidmobile.data.remote.apiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Isi form Oprec di HP. Nama field mengikuti request Laravel. */
data class OprecForm(
    val namaLengkap: String = "",
    val nim: String = "",
    val asalProdi: String = "",
    val divisi: String = "Media Creative",
    val alasan: String = "",
    val divisi2: String = "",
    val alasan2: String = "",
    val noWhatsapp: String = "",
    val cvUri: Uri? = null,
    val portoUri: Uri? = null,
)

data class OprecUiState(
    val loading: Boolean = true,
    val sending: Boolean = false,
    val data: OprecResponse? = null,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
)

class OprecViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(OprecUiState())
    val state: StateFlow<OprecUiState> = _state.asStateFlow()

    /** Pesan sukses/gagal untuk Toast. */
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun load() = viewModelScope.launch {
        _state.update { it.copy(loading = true, error = null) }
        apiCall { oprec() }
            .onSuccess { res -> _state.update { it.copy(loading = false, data = res) } }
            .onFailure { e -> _state.update { it.copy(loading = false, error = e.apiError.message) } }
    }

    fun submit(form: OprecForm) = send {
        val fields = mapOf(
            "nama_lengkap" to form.namaLengkap,
            "nim" to form.nim,
            "asal_prodi" to form.asalProdi,
            "divisi_pertama" to form.divisi,
            "alasan_divisi_pertama" to form.alasan,
            "divisi_kedua" to form.divisi2,
            "alasan_divisi_2" to form.alasan2,
            "no_whatsapp" to form.noWhatsapp,
        ).filterValues { it.isNotBlank() }.mapValues { it.value.trim().toRequestBody(TEXT) }

        val cv = form.cvUri?.let { filePart("file_cv", it) }
        val porto = form.portoUri?.let { filePart("file_porto", it) }
        apiCall { kirimOprec(fields, cv, porto) }
    }

    fun batal() = send { apiCall { batalOprec() } }

    fun pilihJadwal(slotId: Long) = send { apiCall { pilihJadwal(JadwalRequest(slotId)) } }

    /** Unggah surat komitmen (PDF/JPG/PNG, maks 10 MB) setelah lolos wawancara. */
    fun uploadSuratKomitmen(uri: Uri) = send {
        val part = filePart("surat_komitmen", uri)
        apiCall { uploadSuratKomitmen(part) }
    }

    private fun send(block: suspend () -> Result<OprecResponse>) {
        if (_state.value.sending) return
        viewModelScope.launch {
            _state.update { it.copy(sending = true, fieldErrors = emptyMap()) }
            block()
                .onSuccess { res ->
                    _state.update { it.copy(sending = false, data = res) }
                    res.message?.let { _messages.send(it) }
                }
                .onFailure { e ->
                    val err = e.apiError
                    _state.update { it.copy(sending = false, fieldErrors = err.fields) }
                    _messages.send(err.message)
                }
        }
    }

    /** Baca file dari Uri (hasil file picker) jadi bagian multipart. */
    private suspend fun filePart(field: String, uri: Uri): MultipartBody.Part = withContext(Dispatchers.IO) {
        val resolver = getApplication<Application>().contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        MultipartBody.Part.createFormData(field, displayName(uri), bytes.toRequestBody(mime.toMediaTypeOrNull()))
    }

    fun displayName(uri: Uri): String {
        val resolver = getApplication<Application>().contentResolver
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) return c.getString(0)
        }
        return uri.lastPathSegment ?: "berkas"
    }

    private companion object {
        val TEXT = "text/plain".toMediaTypeOrNull()
    }
}

