plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.roshni.recorder"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.roshni.recorder"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}
