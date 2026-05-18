import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val anApiKey: String = localProps.getProperty("AN_API_KEY", "")
val anBaseUrl: String = localProps.getProperty("AN_BASE_URL", "https://api.antinude.com")

android {
    namespace = "com.antinude.demo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.antinude.demo"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "0.2.0"

        buildConfigField("String", "AN_API_KEY", "\"$anApiKey\"")
        buildConfigField("String", "AN_BASE_URL", "\"$anBaseUrl\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation(platform("androidx.compose:compose-bom:2024.09.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // AN SDK via JitPack. `main-SNAPSHOT` follows the SDK's main branch
    // until v0.3 is tagged. Pin to the tag for production demos.
    implementation("com.github.AntiNude:an-sdk-android:main-SNAPSHOT")
}
