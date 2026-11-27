package com.example.movierecap.nasa.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import com.example.movierecap.nasa.data.NasaPhotoRepository
import com.example.movierecap.nasa.domain.*
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class ExplorerState(
    val query: PhotoQuery = PhotoQuery(),
    val photos: List<MarsPhoto> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = false,
    val page: Int = -1,
    val total: Int = 0
)

class ExplorerViewModel(
    private val repository: PhotoRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {
    private val gson = Gson()
    private val _state = MutableStateFlow(ExplorerState())
    val state = _state.asStateFlow()
    private val _selected = MutableStateFlow(
        savedState.get<String>("photo")?.let {
            runCatching { gson.fromJson(it, MarsPhoto::class.java) }.getOrNull()?.takeIf { photo -> photo.id > 0 }
        }
    )
    val selected = _selected.asStateFlow()
    private val _detailLoading = MutableStateFlow(false)
    val detailLoading = _detailLoading.asStateFlow()
    private val _detailError = MutableStateFlow<String?>(null)
    val detailError = _detailError.asStateFlow()
    private var requestedPage = 0
    private var job: Job? = null
    private var detailJob: Job? = null

    init {
        _selected.value?.let { refreshPhoto(it.id) }
    }

    fun search(query: PhotoQuery) {
        job?.cancel()
        _state.value = ExplorerState(query = query)
        val problem = query.validationError()
        if (problem != null) {
            _state.update { it.copy(error = problem) }
            return
        }
        load(0)
    }

    fun retry() = load(requestedPage)

    fun nextPage() {
        val current = _state.value
        if (current.page >= 0 && current.hasMore && !current.loading) load(current.page + 1)
    }

    fun previousPage() {
        val current = _state.value
        if (current.page > 0 && !current.loading) load(current.page - 1)
    }

    private fun load(page: Int) {
        if (page < 0 || _state.value.loading) return
        requestedPage = page
        _state.update { it.copy(loading = true, error = null) }
        val query = _state.value.query
        job = viewModelScope.launch {
            try {
                val result = withTimeout(20_000) { repository.photos(query, page).first() }
                _state.update {
                    it.copy(
                        photos = result.photos.distinctBy { p -> p.id },
                        page = page, loading = false, hasMore = result.hasMore, total = result.total
                    )
                }
            } catch (error: TimeoutCancellationException) {
                _state.update { it.copy(loading = false, error = errorMessage(error)) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _state.update { it.copy(loading = false, error = errorMessage(error)) }
            }
        }
    }

    fun select(photo: MarsPhoto) {
        detailJob?.cancel()
        _detailLoading.value = false
        _detailError.value = null
        savePhoto(photo)
        refreshPhoto(photo.id)
    }

    fun retryDetail() {
        _selected.value?.let { refreshPhoto(it.id) }
    }

    private fun refreshPhoto(id: Int) {
        detailJob?.cancel()
        _detailLoading.value = true
        _detailError.value = null
        detailJob = viewModelScope.launch {
            try {
                val photo = withTimeout(20_000) { repository.photo(id).first() }
                if (photo == null) _detailError.value = "Cette photo n’est plus disponible sur le service NASA."
                else savePhoto(photo)
                _detailLoading.value = false
            } catch (error: TimeoutCancellationException) {
                _detailError.value = errorMessage(error)
                _detailLoading.value = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _detailError.value = errorMessage(error)
                _detailLoading.value = false
            }
        }
    }

    private fun savePhoto(photo: MarsPhoto) {
        _selected.value = photo
        savedState["photo"] = gson.toJson(photo)
    }

    private fun errorMessage(error: Exception): String = when (error) {
        is TimeoutCancellationException -> "La NASA ne répond pas dans le délai de 20 secondes. Réessayez."
        is HttpException -> when (error.code()) {
            401, 403 -> "Accès au service NASA refusé. Réessayez plus tard."
            429 -> "Trop de requêtes. Réessayez plus tard."
            404, 410 -> "Cette ressource NASA est indisponible."
            else -> "Le service NASA ne répond pas (HTTP ${error.code()})."
        }
        is IOException -> "Connexion à la NASA impossible. Vérifiez le réseau ou réessayez."
        else -> "La réponse NASA ne peut pas être lue."
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ExplorerViewModel(NasaPhotoRepository.create(), createSavedStateHandle()) }
        }
    }
}
