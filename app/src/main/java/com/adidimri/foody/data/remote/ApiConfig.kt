package com.adidimri.foody.data.remote

/** Build-time API configuration, injected so tests can point at a fake server. */
data class ApiConfig(val baseUrl: String, val apiKey: String) {
    val hasApiKey: Boolean get() = apiKey.isNotBlank()
}
