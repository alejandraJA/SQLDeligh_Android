package com.example.sqldelighandroid.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqldelighandroid.data.repository.MovieRepository
import com.example.sqldelighandroid.domain.Movie
import com.example.sqldelighandroid.domain.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {
    private val refreshRequests = MutableStateFlow(0)

    val uiState = refreshRequests
        .flatMapLatest { request ->
            if (request == 0) {
                repository.loadMovies()
            } else {
                repository.refreshMovies()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading<List<Movie>>()
        )

    fun refresh() {
        refreshRequests.value += 1
    }

    fun updateMovieChecked(movie: Movie, checked: Boolean) {
        viewModelScope.launch {
            repository.updateMovie(movie.id, checked)
        }
    }
}
