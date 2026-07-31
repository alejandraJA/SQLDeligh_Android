package com.example.sqldelighandroid.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.sqldelight.cache.MovieEntity
import com.example.sqldelight.cache.MovieQueries
import com.example.sqldelighandroid.domain.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SqlDelightMovieLocalDataSource @Inject constructor(
    private val movieQueries: MovieQueries
) : MovieLocalDataSource {
    override fun getMovies(): Flow<List<Movie>> {
        return movieQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map { it.toMovie() } }
    }

    override suspend fun replaceMovies(movies: List<CachedMovie>) {
        movieQueries.transaction {
            movieQueries.deleteAll()
            movies.forEach { movie ->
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
                    genreIds = movie.genreIds,
                    id_ = movie.id
                )
            }
        }
    }

    override fun clearMovies() {
        movieQueries.deleteAll()
    }

    override fun updateMovieChecked(id: Long, checked: Boolean) {
        movieQueries.updateChecked(checked = checked.asLong(), id = id)
    }
}

private fun MovieEntity.toMovie(): Movie {
    return Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        checked = checked == 1L
    )
}

private fun Boolean.asLong(): Long = if (this) 1L else 0L
