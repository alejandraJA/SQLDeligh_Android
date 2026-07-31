package com.example.sqldelighandroid.data.repository

import com.example.sqldelight.cache.MovieEntity
import com.example.sqldelighandroid.data.remote.MovieModel
import com.example.sqldelighandroid.domain.Movie

fun MovieModel.genreIdsAsText(): String = genreIds.joinToString(separator = ",")

fun MovieEntity.toMovie(): Movie {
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
