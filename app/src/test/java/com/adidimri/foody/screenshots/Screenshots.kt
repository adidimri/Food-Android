package com.adidimri.foody.screenshots

import java.io.File

/** Where recorded images go. Paths come from system properties set in app/build.gradle.kts. */
object Screenshots {
    private val docsDir = File(System.getProperty("foody.docsDir") ?: "build/docs")
    private val framesDir = File(System.getProperty("foody.demoFramesDir") ?: "build/demo-frames")
    private val sampleDir = File(System.getProperty("foody.sampleScreenshotsDir") ?: "build/screenshots/sample")

    /** README images, rendered from live Spoonacular data by [LiveScreenshotTest]. */
    fun readme(name: String): String = File(docsDir, "screenshots/$name.png").absolutePath

    /** Sample-data renders from [ScreenshotTest], kept out of the README. */
    fun sample(name: String): String = File(sampleDir, "$name.png").absolutePath

    fun demoFrame(index: Int): String = File(framesDir, "frame_%02d.png".format(index)).absolutePath

    /** Screen size used for all README images (a 411x891dp phone at 2x). */
    const val QUALIFIERS = "w411dp-h891dp-xhdpi"
}
