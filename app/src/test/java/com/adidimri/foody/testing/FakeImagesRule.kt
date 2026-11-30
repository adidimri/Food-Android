package com.adidimri.foody.testing

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.decode.DataSource
import coil3.intercept.Interceptor
import coil3.request.ImageResult
import coil3.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Serves [FoodArt] illustrations for every image URL, synchronously and without network. */
@OptIn(DelicateCoilApi::class)
class FakeImagesRule : TestWatcher() {

    private class FoodArtInterceptor(private val context: Context) : Interceptor {
        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            val url = chain.request.data.toString()
            val image = BitmapDrawable(context.resources, FoodArt.forUrl(url)).asImage()
            return SuccessResult(image = image, request = chain.request, dataSource = DataSource.MEMORY)
        }
    }

    override fun starting(description: Description) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context)
                .components { add(FoodArtInterceptor(context)) }
                .coroutineContext(Dispatchers.Unconfined)
                .build(),
        )
    }

    override fun finished(description: Description) = SingletonImageLoader.reset()
}
