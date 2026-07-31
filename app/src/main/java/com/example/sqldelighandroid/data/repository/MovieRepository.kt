package com.example.sqldelighandroid.data.repository

import com.example.sqldelight.cache.MovieEntity
import com.example.sqldelight.cache.MovieQueries
import com.example.sqldelighandroid.BuildConfig
import com.example.sqldelighandroid.data.remote.ApiResponse
import com.example.sqldelighandroid.data.remote.MovieResponse
import com.example.sqldelighandroid.data.remote.MovieService
import com.example.sqldelighandroid.domain.Movie
import com.example.sqldelighandroid.domain.UiState
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(
    private val movieQueries: MovieQueries,
    private val service: MovieService
) {
    fun loadMovies(selectedPage: Int = 1): Flow<UiState<List<Movie>>> {
        return object : NetworkBoundResource<List<MovieEntity>, MovieResponse>() {
            override suspend fun saveCallResult(response: MovieResponse) {
                movieQueries.transaction {
                    movieQueries.deleteAll()
                    response.movies.forEach { movie ->
                        movieQueries.insertMovie(
                            id = movie.id,
                            title = movie.title,
                            originalTitle = movie.originalTitle,
                            overview = movie.overview,
                            posterPath = movie.posterPath,
                            backdropPath = movie.backdropPath,
                            releaseDate = movie.releaseDate,
                            voteAverage = movie.voteAverage,
                            voteCount = movie.voteCount,
                            popularity = movie.popularity,
                            adult = movie.adult.asLong(),
                            video = movie.video.asLong(),
                            originalLanguage = movie.originalLanguage,
                            genreIds = movie.genreIdsAsText(),
                            id_ = movie.id
                        )
                    }
                }
            }

            override fun shouldFetch(data: List<MovieEntity>?): Boolean = data.isNullOrEmpty()

            override fun loadFromDb(): Flow<List<MovieEntity>> {
                return movieQueries.selectAll()
                    .asFlow()
                    .mapToList(Dispatchers.IO)
            }

            override suspend fun createCall(): ApiResponse<MovieResponse> {
                val apiKey = BuildConfig.TMDB_API_KEY
                if (apiKey.isBlank()) {
                    return ApiResponse.ApiErrorResponse("Configura TMDB_API_KEY en gradle.properties")
                }
                return service.loadMovies(apiKey, selectedPage).first()
            }
        }.asFlow().map { state ->
            when (state) {
                is UiState.Loading -> UiState.Loading(state.data?.map { it.toMovie() })
                is UiState.Success -> UiState.Success(state.data.map { it.toMovie() })
                is UiState.Error -> UiState.Error(state.message, state.data?.map { it.toMovie() })
            }
        }
    }

    fun refreshMovies(selectedPage: Int = 1): Flow<UiState<List<Movie>>> {
        movieQueries.deleteAll()
        return loadMovies(selectedPage)
    }

    fun updateMovie(id: Long, checked: Boolean) {
        movieQueries.updateChecked(checked = checked.asLong(), id = id)
    }
}

private fun Boolean.asLong(): Long = if (this) 1L else 0L
