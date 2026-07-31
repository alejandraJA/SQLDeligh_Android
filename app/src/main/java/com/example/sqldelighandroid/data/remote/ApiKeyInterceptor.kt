package com.example.sqldelighandroid.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class ApiKeyInterceptor(
    private val apiKey: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (apiKey.isBlank()) {
            throw IOException("Configura TMDB_API_KEY en local.properties")
        }

        val request = chain.request()
        val url = request.url.newBuilder()
            .addQueryParameter("api_key", apiKey)
            .build()

        return chain.proceed(request.newBuilder().url(url).build())
    }
}
