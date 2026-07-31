package com.example.sqldelighandroid.data.remote

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class FlowCallAdapterFactory : CallAdapter.Factory() {
    override fun get(
        returnType: Type,
        annotations: Array<Annotation>,
        retrofit: Retrofit
    ): CallAdapter<out Any, out Any>? {
        if (getRawType(returnType) != Flow::class.java) return null

        val flowType = getParameterUpperBound(0, returnType as ParameterizedType)
        if (getRawType(flowType) != ApiResponse::class.java) {
            throw IllegalArgumentException("Flow return type must be Flow<ApiResponse<T>>")
        }
        require(flowType is ParameterizedType) { "ApiResponse must be parameterized" }

        val bodyType = getParameterUpperBound(0, flowType)
        return FlowCallAdapter<Any>(bodyType)
    }
}

class FlowCallAdapter<R>(private val responseType: Type) : CallAdapter<R, Flow<ApiResponse<R>>> {
    override fun responseType(): Type = responseType

    override fun adapt(call: Call<R>): Flow<ApiResponse<R>> = callbackFlow {
        call.enqueue(object : Callback<R> {
            override fun onResponse(call: Call<R>, response: Response<R>) {
                trySend(ApiResponse.create(response))
                close()
            }

            override fun onFailure(call: Call<R>, throwable: Throwable) {
                trySend(ApiResponse.create(throwable))
                close()
            }
        })

        awaitClose { call.cancel() }
    }
}
