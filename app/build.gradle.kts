import java.text.SimpleDateFormat
import java.util.Date

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
    alias(libs.plugins.daggerHiltApp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.ksp)
}

val dateFormat: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())

android {
    namespace = "org.riezki.record"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.riezki.record"
        minSdk = 26
        targetSdk = 36
        versionCode = Versioning.MAJOR * 100 + Versioning.MINOR * 10 + Versioning.PATCH
        versionName = "${Versioning.MAJOR}.${Versioning.MINOR}.${Versioning.PATCH}"

        setProperty("archivesBaseName", "Record" + "_v" + versionName + "_" + dateFormat)

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)


    implementation(libs.drawbox)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.accompanist.permissions)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.livedata.ktx)

    //Gson
    implementation(libs.google.gson)

    // Camerax implementation
    implementation (libs.androidx.camera.core)
    implementation (libs.androidx.camera.camera2)
    implementation (libs.androidx.camera.view)
    implementation (libs.androidx.camera.lifecycle)

    //recorder
    implementation(libs.hbrecorder)
    implementation(libs.nanohttpd)

    //QRCode
    implementation(libs.zxing.core)
    implementation(libs.zxing.android.embedded)

    implementation(libs.coil.compose)
    implementation(libs.coil.gif)

    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.lottie.compose)
    implementation(libs.hilt)
    ksp(libs.compiler.hilt)

    //datastore
    implementation(libs.datastore)

    //exoplayer
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.dash)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.rtmp)
    implementation(libs.androidx.media3.rtsp)

    implementation(libs.haze)
    implementation(libs.haze.materials)

    implementation(libs.kotlinx.serialization.json)


    implementation(libs.compose.webview)
    implementation(libs.lottie.compose)
    implementation(libs.androidx.compose.animation)

    //Room
    implementation(libs.androidx.room.runtime)
    annotationProcessor(libs.androidx.room.compiler)
    // To use Kotlin annotation processing tool (ksp)
    ksp(libs.androidx.room.compiler)
    // optional - Kotlin Extensions and Coroutines support for Room
    implementation(libs.androidx.room.ktx)

    //floating service
    implementation(libs.floating.bubble.view)
    implementation(libs.floating.window)

    //view pager compose
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.constraintlayout.compose)

    //rtmp
    implementation(libs.root.encoder)
//    implementation(libs.rtplibrary)
    //Optional, allow use BitmapSource, CameraXSource and CameraUvcSource
//    implementation(libs.extra.sources)
    //VideoSDK
    implementation(libs.rtc.android.sdk)
    // library to perform Network call to generate a meeting id
    implementation(libs.android.networking)

    //work manager
    implementation(libs.androidx.work.runtime.ktx)
    // Hilt
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
}

object Versioning {
    const val MAJOR = 1
    const val MINOR = 0
    const val PATCH = 0
}