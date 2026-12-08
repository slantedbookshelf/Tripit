package com.example.travelapp.core.common

sealed interface AppError {
    data object Network : AppError
    data object AuthenticationRequired : AppError
    data object Forbidden : AppError
    data class Http(val statusCode: Int) : AppError
    data object InvalidResponse : AppError
}
