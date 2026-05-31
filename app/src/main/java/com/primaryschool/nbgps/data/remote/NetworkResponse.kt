package com.primaryschool.nbgps.data.remote

/**
 * Generic wrapper for network/data results consumed by ViewModels.
 *
 * Use [Loading] for in-flight states, [Success] for a value, and [Error]
 * with an optional cause for failures.
 */
sealed interface NetworkResponse<out T> {
    data object Loading : NetworkResponse<Nothing>
    data class Success<T>(val data: T) : NetworkResponse<T>
    data class Error(val message: String, val cause: Throwable? = null) : NetworkResponse<Nothing>
}

inline fun <T, R> NetworkResponse<T>.map(transform: (T) -> R): NetworkResponse<R> = when (this) {
    is NetworkResponse.Loading -> NetworkResponse.Loading
    is NetworkResponse.Success -> NetworkResponse.Success(transform(data))
    is NetworkResponse.Error -> this
}
