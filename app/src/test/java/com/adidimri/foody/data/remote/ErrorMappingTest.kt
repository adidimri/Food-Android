package com.adidimri.foody.data.remote

import com.adidimri.foody.core.result.DataError
import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMappingTest {

    private fun http(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

    @Test
    fun `http status codes map to user facing errors`() {
        assertThat(http(401).toDataError()).isEqualTo(DataError.InvalidApiKey)
        assertThat(http(403).toDataError()).isEqualTo(DataError.InvalidApiKey)
        assertThat(http(402).toDataError()).isEqualTo(DataError.QuotaExceeded)
        assertThat(http(429).toDataError()).isEqualTo(DataError.QuotaExceeded)
        assertThat(http(500).toDataError()).isEqualTo(DataError.Server(500))
    }

    @Test
    fun `network failures map to connection and timeout errors`() {
        assertThat(UnknownHostException().toDataError()).isEqualTo(DataError.NoConnection)
        assertThat(IOException().toDataError()).isEqualTo(DataError.NoConnection)
        assertThat(SocketTimeoutException().toDataError()).isEqualTo(DataError.Timeout)
    }

    @Test
    fun `anything else is unknown`() {
        assertThat(SerializationException("bad json").toDataError()).isEqualTo(DataError.Unknown)
        assertThat(IllegalStateException().toDataError()).isEqualTo(DataError.Unknown)
    }
}
