package com.pad24.kmidmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad24.kmidmobile.data.remote.ActivitiesResponse
import com.pad24.kmidmobile.data.remote.DivisiResponse
import com.pad24.kmidmobile.data.remote.ImpactResponse
import com.pad24.kmidmobile.data.remote.InformationResponse
import com.pad24.kmidmobile.data.remote.KepengurusanResponse
import com.pad24.kmidmobile.data.remote.PengaturanDto
import com.pad24.kmidmobile.data.remote.apiCall
import com.pad24.kmidmobile.data.remote.apiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Konten dinamis halaman publik (sumbernya menu Berita & Kepengurusan di admin web).
 * Tiap layar cukup panggil fungsi load yang dia perlukan.
 */
class KontenViewModel : ViewModel() {
    private val _information = MutableStateFlow<UiState<InformationResponse>>(UiState.Loading)
    val information: StateFlow<UiState<InformationResponse>> = _information.asStateFlow()

    private val _activities = MutableStateFlow<UiState<ActivitiesResponse>>(UiState.Loading)
    val activities: StateFlow<UiState<ActivitiesResponse>> = _activities.asStateFlow()

    private val _impact = MutableStateFlow<UiState<ImpactResponse>>(UiState.Loading)
    val impact: StateFlow<UiState<ImpactResponse>> = _impact.asStateFlow()

    private val _kepengurusan = MutableStateFlow<UiState<KepengurusanResponse>>(UiState.Loading)
    val kepengurusan: StateFlow<UiState<KepengurusanResponse>> = _kepengurusan.asStateFlow()

    private val _pengaturan = MutableStateFlow<PengaturanDto?>(null)
    val pengaturan: StateFlow<PengaturanDto?> = _pengaturan.asStateFlow()

    fun loadInformation() = viewModelScope.launch {
        _information.value = UiState.Loading
        apiCall { information() }
            .onSuccess { _information.value = UiState.Success(it) }
            .onFailure { _information.value = UiState.Error(it.apiError.message) }
    }

    fun loadActivities(page: Int = 1) = viewModelScope.launch {
        _activities.value = UiState.Loading
        apiCall { activities(page) }
            .onSuccess { _activities.value = UiState.Success(it) }
            .onFailure { _activities.value = UiState.Error(it.apiError.message) }
    }

    fun loadImpact(page: Int = 1) = viewModelScope.launch {
        _impact.value = UiState.Loading
        apiCall { impact(page) }
            .onSuccess { _impact.value = UiState.Success(it) }
            .onFailure { _impact.value = UiState.Error(it.apiError.message) }
    }

    fun loadKepengurusan(startYear: Int? = null) = viewModelScope.launch {
        _kepengurusan.value = UiState.Loading
        apiCall { kepengurusan(startYear) }
            .onSuccess { _kepengurusan.value = UiState.Success(it) }
            .onFailure { _kepengurusan.value = UiState.Error(it.apiError.message) }
    }

    private val _divisi = MutableStateFlow<DivisiResponse?>(null)
    val divisi: StateFlow<DivisiResponse?> = _divisi.asStateFlow()

    /** Divisi aktif + persyaratan per divisi + guidebook (menu admin Divisi & Persyaratan). */
    fun loadDivisi() = viewModelScope.launch {
        apiCall { divisi() }.onSuccess { _divisi.value = it }
    }

    fun loadPengaturan() = viewModelScope.launch {
        apiCall { pengaturanPendaftaran() }.onSuccess { _pengaturan.value = it }
    }
}
