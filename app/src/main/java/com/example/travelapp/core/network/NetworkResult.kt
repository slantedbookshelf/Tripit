package com.example.travelapp.core.network

import com.example.travelapp.core.common.AppError
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface NetworkResult<out T> {
    data class Success<T>(val value: T) : NetworkResult<T>
    data class Failure(val reason: AppError) : NetworkResult<Nothing>
}

/** Wrap a Retrofit suspend call that returns the decoded body. Coroutine cancellation propagates. */
suspend fun <T> apiCall(request: suspend () -> T): NetworkResult<T> = try {
    NetworkResult.Success(request())
} catch (exception: HttpException) {
    val reason = when (exception.code()) {
        401 -> AppError.AuthenticationRequired
        403 -> AppError.Forbidden
        else -> AppError.Http(exception.code())
    }
    NetworkResult.Failure(reason)
} catch (_: SerializationException) {
    NetworkResult.Failure(AppError.InvalidResponse)
} catch (_: IOException) {
    NetworkResult.Failure(AppError.Network)
}
