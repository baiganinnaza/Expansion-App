object Dependencies {
    // Android Core
    object AndroidX {
        const val core = "androidx.core:core-ktx:${Versions.androidxCore}"
        const val lifecycle = "androidx.lifecycle:lifecycle-runtime-ktx:${Versions.androidxLifecycle}"
        const val lifecycleViewModel = "androidx.lifecycle:lifecycle-viewmodel-compose:${Versions.androidxLifecycle}"
        const val activity = "androidx.activity:activity-compose:${Versions.androidxActivity}"
        const val documentFile = "androidx.documentfile:documentfile:1.0.1"
    }

    // Compose
    object Compose {
        const val bom = "androidx.compose:compose-bom:${Versions.composeBom}"
        const val ui = "androidx.compose.ui:ui"
        const val uiGraphics = "androidx.compose.ui:ui-graphics"
        const val uiToolingPreview = "androidx.compose.ui:ui-tooling-preview"
        const val material3 = "androidx.compose.material3:material3"
        const val materialIcons = "androidx.compose.material:material-icons-extended"
        const val uiTooling = "androidx.compose.ui:ui-tooling"
        const val uiTestManifest = "androidx.compose.ui:ui-test-manifest"
        const val uiTestJunit4 = "androidx.compose.ui:ui-test-junit4"
    }

    // Navigation
    object Navigation {
        const val compose = "androidx.navigation:navigation-compose:${Versions.navigation}"
        const val hilt = "androidx.hilt:hilt-navigation-compose:${Versions.hiltNavigation}"
    }

    // Dependency Injection
    object Hilt {
        const val android = "com.google.dagger:hilt-android:${Versions.hilt}"
        const val compiler = "com.google.dagger:hilt-compiler:${Versions.hilt}"
    }

    // Coroutines
    object Coroutines {
        const val android = "org.jetbrains.kotlinx:kotlinx-coroutines-android:${Versions.coroutines}"
        const val core = "org.jetbrains.kotlinx:kotlinx-coroutines-core:${Versions.coroutines}"
    }

    // Database
    object Room {
        const val runtime = "androidx.room:room-runtime:${Versions.room}"
        const val ktx = "androidx.room:room-ktx:${Versions.room}"
        const val compiler = "androidx.room:room-compiler:${Versions.room}"
    }

    // Data Storage
    object DataStore {
        const val preferences = "androidx.datastore:datastore-preferences:${Versions.dataStore}"
    }

    // JSON Serialization
    object Json {
        const val gson = "com.google.code.gson:gson:${Versions.gson}"
        const val kotlinxSerialization = "org.jetbrains.kotlinx:kotlinx-serialization-json:${Versions.kotlinxSerialization}"
    }

    // Camera
    object CameraX {
        const val camera2 = "androidx.camera:camera-camera2:${Versions.cameraX}"
        const val lifecycle = "androidx.camera:camera-lifecycle:${Versions.cameraX}"
        const val view = "androidx.camera:camera-view:${Versions.cameraX}"
    }

    // Permissions
    object Accompanist {
        const val permissions = "com.google.accompanist:accompanist-permissions:${Versions.accompanist}"
    }

    // Media
    object Media3 {
        const val exoplayer = "androidx.media3:media3-exoplayer:${Versions.media3}"
        const val ui = "androidx.media3:media3-ui:${Versions.media3}"
    }

    // Network
    object Network {
        const val okhttp = "com.squareup.okhttp3:okhttp:${Versions.okhttp}"
        const val okhttpLogging = "com.squareup.okhttp3:logging-interceptor:${Versions.okhttp}"
        const val retrofit = "com.squareup.retrofit2:retrofit:${Versions.retrofit}"
        const val retrofitGson = "com.squareup.retrofit2:converter-gson:${Versions.retrofit}"
    }

    // Google Play Services
    object PlayServices {
        const val mlKit = "com.google.android.gms:play-services-mlkit-speech-recognition:${Versions.playServicesMlKit}"
        const val location = "com.google.android.gms:play-services-location:${Versions.playServicesLocation}"
    }

    // Image Loading
    object Coil {
        const val compose = "io.coil-kt:coil-compose:${Versions.coil}"
    }

    // Testing
    object Testing {
        const val junit = "junit:junit:${Versions.junit}"
        const val androidxJunit = "androidx.test.ext:junit:${Versions.androidxJunit}"
        const val espresso = "androidx.test.espresso:espresso-core:${Versions.espresso}"
        const val composeBom = "androidx.compose:compose-bom:${Versions.composeBom}"
    }

    // Build Tools
    object BuildTools {
        const val androidGradlePlugin = "com.android.tools.build:gradle:${Versions.androidGradlePlugin}"
        const val kotlinGradlePlugin = "org.jetbrains.kotlin:kotlin-gradle-plugin:${Versions.kotlin}"
        const val hiltGradlePlugin = "com.google.dagger:hilt-android-gradle-plugin:${Versions.hilt}"
    }
}