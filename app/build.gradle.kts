plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.whitelistcallmanager"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.whitelistcallmanager"
        minSdk = 29
        targetSdk = 35
        versionCode = 4
        versionName = "3.2"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
