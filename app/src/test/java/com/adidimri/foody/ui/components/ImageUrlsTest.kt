package com.adidimri.foody.ui.components

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ImageUrlsTest {

    @Test
    fun `spoonacular thumbnails are swapped for the large size`() {
        assertThat(largeRecipeImageUrl("https://img.spoonacular.com/recipes/716429-312x231.jpg"))
            .isEqualTo("https://img.spoonacular.com/recipes/716429-636x393.jpg")
        assertThat(largeRecipeImageUrl("https://img.spoonacular.com/recipes/1-90x90.png"))
            .isEqualTo("https://img.spoonacular.com/recipes/1-636x393.png")
    }

    @Test
    fun `other urls and null are unchanged`() {
        assertThat(largeRecipeImageUrl("https://example.test/photo.jpg")).isEqualTo("https://example.test/photo.jpg")
        assertThat(largeRecipeImageUrl(null)).isNull()
    }
}
