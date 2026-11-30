package com.adidimri.foody.data.remote

import com.adidimri.foody.core.result.DataError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException

/** Translates whatever Retrofit/OkHttp threw into a [DataError] the UI can explain. */
fun Throwable.toDataError(): DataError = when (this) {
    is HttpException -> when (code()) {
        401, 403 -> DataError.InvalidApiKey
        402, 429 -> DataError.QuotaExceeded
        else -> DataError.Server(code())
    }
    // SocketTimeoutException extends InterruptedIOException.
    is InterruptedIOException -> DataError.Timeout
    is IOException -> DataError.NoConnection
    is SerializationException -> DataError.Unknown
    else -> DataError.Unknown
}
