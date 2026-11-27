package com.example.movierecap.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movierecap.data.model.Movie
import com.example.movierecap.data.remote.MovieClient
import com.example.movierecap.data.repository.MovieRepositoryImpl
import com.example.movierecap.domain.repository.MovieRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {

    private val movieApiService = MovieClient.create()
    private val movieRepository: MovieRepository = MovieRepositoryImpl(movieApiService)

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies

    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _listError = MutableStateFlow(false)
    val listError: StateFlow<Boolean> = _listError

    private val _detailError = MutableStateFlow(false)
    val detailError: StateFlow<Boolean> = _detailError

    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var selectedMovieId: Int? = null

    init {
        loadMovies()
    }

    fun loadMovies() {
        if (listJob?.isActive == true) return
        _isLoading.value = true
        _listError.value = false
        listJob = viewModelScope.launch {
            movieRepository.getAllMovies()
                .catch { error ->
                    Log.e("MovieViewModel", "Unable to load movies", error)
                    _listError.value = true
                }
                .onCompletion { _isLoading.value = false }
                .collect { _movies.value = it }
        }
    }

    fun selectMovie(movieId: Int) {
        if (_selectedMovie.value?.id == movieId) return
        detailJob?.cancel()
        selectedMovieId = movieId
        _selectedMovie.value = null
        _detailError.value = false
        detailJob = viewModelScope.launch {
            movieRepository.getMovieById(movieId)
                .catch { error ->
                    Log.e("MovieViewModel", "Unable to load movie $movieId", error)
                    _detailError.value = true
                }
                .collect { movie ->
                    _selectedMovie.value = movie
                    _detailError.value = movie == null
                }
        }
    }

    fun retrySelectedMovie() {
        selectedMovieId?.let { selectMovie(it) }
    }

    fun sortData(sortMode: SortMode) {
        _movies.value = when (sortMode) {
            SortMode.TITLE -> _movies.value.sortedBy { it.title }
            SortMode.AUTHOR -> _movies.value.sortedBy { it.author }
            SortMode.RATE -> _movies.value.sortedBy { it.rate }
        }
    }

    enum class SortMode(val display: String) {
        TITLE("Titre"),
        AUTHOR("Réal"),
        RATE("Note")
    }
}
