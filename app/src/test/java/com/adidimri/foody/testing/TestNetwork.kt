package com.adidimri.foody.testing

import com.adidimri.foody.data.remote.ApiKeyInterceptor
import com.adidimri.foody.data.remote.SpoonacularApi
import com.adidimri.foody.di.NetworkModule
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient

/** Builds the real Retrofit stack (same Json + converter as production) against a MockWebServer. */
fun MockWebServer.spoonacularApi(apiKey: String = "test-key"): SpoonacularApi {
    val config = com.adidimri.foody.data.remote.ApiConfig(baseUrl = url("/").toString(), apiKey = apiKey)
    val client = OkHttpClient.Builder().addInterceptor(ApiKeyInterceptor(apiKey)).build()
    return NetworkModule.provideSpoonacularApi(config, client, NetworkModule.provideJson())
}
