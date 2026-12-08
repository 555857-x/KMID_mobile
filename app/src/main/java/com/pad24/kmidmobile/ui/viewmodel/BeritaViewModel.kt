package com.pad24.kmidmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad24.kmidmobile.data.remote.BeritaDetailResponse
import com.pad24.kmidmobile.data.remote.BeritaDto
import com.pad24.kmidmobile.data.remote.KategoriDto
import com.pad24.kmidmobile.data.remote.apiCall
import com.pad24.kmidmobile.data.remote.apiError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BeritaListState(
    val items: List<BeritaDto> = emptyList(),
    val kategoriList: List<KategoriDto> = emptyList(),
    val popularTags: List<String> = emptyList(),
    val kategori: String? = null,
    val tag: String? = null,
    val query: String = "",
    val page: Int = 1,
    val lastPage: Int = 1,
    val loading: Boolean = false,
    val error: String? = null,
)

/** Halaman Berita KMID: filter kategori, tag, cari, muat halaman berikutnya. */
class BeritaViewModel : ViewModel() {
    private val _state = MutableStateFlow(BeritaListState())
    val state: StateFlow<BeritaListState> = _state.asStateFlow()
    private var job: Job? = null

    init { reload() }

    fun setKategori(k: String?) { _state.update { it.copy(kategori = k) }; reload() }
    fun setTag(t: String?) { _state.update { it.copy(tag = t) }; reload() }
    fun setQuery(q: String) = _state.update { it.copy(query = q) }
    fun search() = reload()

    fun reload() = load(page = 1)

    fun loadMore() {
        val s = _state.value
        if (!s.loading && s.page < s.lastPage) load(s.page + 1)
    }

    private fun load(page: Int) {
        job?.cancel()
        job = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val s = _state.value
            apiCall { berita(kategori = s.kategori, tag = s.tag, q = s.query.ifBlank { null }, page = page) }
                .onSuccess { res ->
                    _state.update {
                        it.copy(
                            items = if (page == 1) res.data else it.items + res.data,
                            kategoriList = res.kategori,
                            popularTags = res.popularTags,
                            page = res.meta.currentPage,
                            lastPage = res.meta.lastPage,
                            loading = false,
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.apiError.message) } }
        }
    }
}

/** Detail satu berita + berita terkait. */
class BeritaDetailViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState<BeritaDetailResponse>>(UiState.Loading)
    val state: StateFlow<UiState<BeritaDetailResponse>> = _state.asStateFlow()
    private var loadedSlug: String? = null

    fun load(slug: String, force: Boolean = false) {
        if (slug == loadedSlug && !force) return
        loadedSlug = slug
        viewModelScope.launch {
            _state.value = UiState.Loading
            apiCall { beritaDetail(slug) }
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.apiError.message) }
        }
    }
}
