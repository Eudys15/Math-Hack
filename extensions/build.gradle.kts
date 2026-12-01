plugins {
    id("com.android.library") // Sin versión, Morphe la inyecta automáticamente
    kotlin("android")         // Sin versión, Morphe la inyecta automáticamente
}

android {
    namespace = "app.morphe.extension.mathhacker"
    compileSdk = 34

    defaultConfig {
        minSdk = 21
        targetSdk = 34
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
