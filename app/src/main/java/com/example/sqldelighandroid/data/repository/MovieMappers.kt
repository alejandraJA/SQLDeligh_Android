package com.example.sqldelighandroid.data.repository

import com.example.sqldelighandroid.data.local.CachedMovie
import com.example.sqldelighandroid.data.remote.MovieModel

fun MovieModel.genreIdsAsText(): String = genreIds.joinToString(separator = ",")

fun MovieModel.toCachedMovie(): CachedMovie {
    return CachedMovie(
        id = id,
        title = title,
        originalTitle = originalTitle,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        popularity = popularity,
        adult = adult,
        video = video,
        originalLanguage = originalLanguage,
        genreIds = genreIdsAsText()
    )
}
