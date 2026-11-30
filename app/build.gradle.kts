import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
    alias(libs.plugins.roborazzi)
}

// The Spoonacular API key never lives in git. It is read from (in order):
//   1. local.properties:  SPOONACULAR_API_KEY=your-key
//   2. the SPOONACULAR_API_KEY environment variable (e.g. a CI secret)
// and defaults to "" so fresh clones and CI build without one. The app then shows a
// "missing API key" message instead of making requests.
val spoonacularApiKey: String = run {
    val localProperties = Properties()
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(localProperties::load)
    localProperties.getProperty("SPOONACULAR_API_KEY")
        ?: providers.environmentVariable("SPOONACULAR_API_KEY").orNull
        ?: ""
}

android {
    namespace = "com.adidimri.foody"
    compileSdk {
        // Compose 1.13 requires the API 37.1+ platform; 37.2 is the latest stable minor release.
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.adidimri.foody"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 2
        versionName = "2.0.0"

        buildConfigField("String", "SPOONACULAR_API_KEY", "\"${spoonacularApiKey.replace("\"", "")}\"")
        buildConfigField("String", "SPOONACULAR_BASE_URL", "\"https://api.spoonacular.com/\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // Signed with the debug key so CI can publish an installable APK without
            // storing a private keystore in the repository. Not intended for Play Store upload.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                // Robolectric downloads Android runtime jars at test time; use the same mirror.
                it.systemProperty(
                    "robolectric.dependency.repo.url",
                    "https://maven-central.storage-download.googleapis.com/maven2/",
                )
                // Screenshot tests write README images here when recording.
                it.systemProperty("foody.docsDir", rootProject.file("docs").absolutePath)
                it.systemProperty("foody.demoFramesDir", layout.buildDirectory.dir("demo-frames").get().asFile.absolutePath)
                it.systemProperty("foody.sampleScreenshotsDir", layout.buildDirectory.dir("screenshots/sample").get().asFile.absolutePath)
                // -PliveScreenshots enables the opt-in tests that render README images from the
                // real Spoonacular API. Normal builds and CI never pass it, so they stay offline.
                val live = project.hasProperty("liveScreenshots")
                it.systemProperty("foody.live", live)
                if (live) it.systemProperty("foody.apiKey", spoonacularApiKey)
                it.maxHeapSize = "3g"
            }
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.browser)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.jsoup)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.compiler)
}
