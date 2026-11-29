package com.adidimri.foody.core.result

/** Result of a call that can fail in a way the user should be told about. */
sealed interface Outcome<out T> {
    data class Success<T>(val value: T) : Outcome<T>
    data class Failure(val error: DataError) : Outcome<Nothing>
}

/** Every failure the UI knows how to explain. Mapped to a message in `ui.components.ErrorMessages`. */
sealed interface DataError {
    /** No API key was configured at build time (fresh clone, CI). */
    data object MissingApiKey : DataError
    /** HTTP 401/403: the configured key was rejected. */
    data object InvalidApiKey : DataError
    /** HTTP 402/429: the daily Spoonacular quota is used up. */
    data object QuotaExceeded : DataError
    data object NoConnection : DataError
    data object Timeout : DataError
    data class Server(val code: Int) : DataError
    data object Unknown : DataError
}
