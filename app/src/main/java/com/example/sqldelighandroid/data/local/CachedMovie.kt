package com.example.sqldelighandroid.data.local

data class CachedMovie(
    val id: Long,
    val title: String,
    val originalTitle: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String,
    val voteAverage: Double,
    val voteCount: Long,
    val popularity: Double,
    val adult: Boolean,
    val video: Boolean,
    val originalLanguage: String,
    val genreIds: String
)
