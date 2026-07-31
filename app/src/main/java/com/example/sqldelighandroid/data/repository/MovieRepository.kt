package com.example.sqldelighandroid.data.repository

import com.example.sqldelighandroid.data.local.MovieLocalDataSource
import com.example.sqldelighandroid.data.remote.ApiResponse
import com.example.sqldelighandroid.data.remote.MovieResponse
import com.example.sqldelighandroid.data.remote.MovieService
import com.example.sqldelighandroid.domain.Movie
import com.example.sqldelighandroid.domain.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(
    private val localDataSource: MovieLocalDataSource,
    private val service: MovieService
) {
    fun loadMovies(selectedPage: Int = 1): Flow<UiState<List<Movie>>> {
        return object : NetworkBoundResource<List<Movie>, MovieResponse>() {
            override suspend fun saveCallResult(response: MovieResponse) {
                localDataSource.replaceMovies(response.movies.map { it.toCachedMovie() })
            }

            override fun shouldFetch(data: List<Movie>?): Boolean = data.isNullOrEmpty()

            override fun loadFromDb(): Flow<List<Movie>> = localDataSource.getMovies()

            override suspend fun createCall(): ApiResponse<MovieResponse> {
                return service.loadMovies(selectedPage).first()
            }
        }.asFlow()
    }

    fun refreshMovies(selectedPage: Int = 1): Flow<UiState<List<Movie>>> {
        localDataSource.clearMovies()
        return loadMovies(selectedPage)
    }

    fun updateMovie(id: Long, checked: Boolean) {
        localDataSource.updateMovieChecked(id, checked)
    }
}
