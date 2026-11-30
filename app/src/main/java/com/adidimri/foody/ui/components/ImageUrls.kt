package com.adidimri.foody.ui.components

/**
 * Spoonacular serves each recipe photo in several sizes (`…/716429-312x231.jpg`). Search results
 * point at the 312x231 thumbnail, which looks soft on the full-width details image, so the
 * details screen asks for the 636x393 version. Other URLs are returned unchanged.
 */
fun largeRecipeImageUrl(url: String?): String? =
    url?.replace(SIZE_SUFFIX, "-$LARGE_SIZE.")

private val SIZE_SUFFIX = Regex("-\\d{2,4}x\\d{2,4}\\.(?=[a-zA-Z]{3,4}$)")
private const val LARGE_SIZE = "636x393"
