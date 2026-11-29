package com.adidimri.foody.testing

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.decode.DataSource
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.ImageResult
import coil3.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

/**
 * Downloads real recipe photos synchronously, so they are on screen before a screenshot is
 * taken. Only used by the opt-in live screenshot tests.
 */
@OptIn(DelicateCoilApi::class)
class LiveImagesRule : TestWatcher() {

    private class DownloadingInterceptor(private val context: Context) : Interceptor {
        private val client = OkHttpClient()

        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            val url = chain.request.data.toString()
            val bitmap = cache.getOrPut(url) {
                client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    val bytes = response.body.bytes()
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        ?: return ErrorResult(null, chain.request, IOException("Could not decode $url"))
                }
            }
            return SuccessResult(BitmapDrawable(context.resources, bitmap).asImage(), chain.request, DataSource.NETWORK)
        }
    }

    override fun starting(description: Description) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context)
                .components { add(DownloadingInterceptor(context)) }
                .coroutineContext(Dispatchers.Unconfined)
                .build(),
        )
    }

    override fun finished(description: Description) = SingletonImageLoader.reset()

    private companion object {
        val cache = mutableMapOf<String, android.graphics.Bitmap>()
    }
}
