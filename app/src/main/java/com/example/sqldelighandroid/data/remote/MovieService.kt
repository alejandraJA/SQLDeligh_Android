package com.example.sqldelighandroid.data.remote

import kotlinx.coroutines.flow.Flow
import retrofit2.http.GET
import retrofit2.http.Query

interface MovieService {
    @GET("discover/movie")
    fun loadMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1
    ): Flow<ApiResponse<MovieResponse>>
}
