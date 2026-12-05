plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.e79.helpermenu"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.e79.helpermenu"
        minSdk = 29
        targetSdk = 32
        versionCode = 1
        versionName = "1.0"
    }
}
