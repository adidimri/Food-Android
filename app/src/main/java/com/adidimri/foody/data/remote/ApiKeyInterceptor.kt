package com.adidimri.foody.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/** Adds the key as a header rather than a query parameter, so it never shows up in logged URLs. */
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header(HEADER, apiKey).build())

    companion object {
        const val HEADER = "x-api-key"
    }
}
