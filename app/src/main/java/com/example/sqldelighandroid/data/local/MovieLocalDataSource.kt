package com.example.sqldelighandroid.data.local

import com.example.sqldelighandroid.domain.Movie
import kotlinx.coroutines.flow.Flow

interface MovieLocalDataSource {
    fun getMovies(): Flow<List<Movie>>

    suspend fun replaceMovies(movies: List<CachedMovie>)

    fun clearMovies()

    fun updateMovieChecked(id: Long, checked: Boolean)
}
