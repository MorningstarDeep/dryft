plugins {
    alias(libs.plugins.android.test)
    alias(libs.plugins.baselineprofile) // benchmark 1.5.0-alpha06 supports AGP 9.1+
}

android {
    namespace = "com.dryft.baselineprofile"
    compileSdk = 37

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = 28 // Macrobenchmark; profile generation is root-free on API 33+ (our device is 36)
        targetSdk = 37
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    targetProjectPath = ":app"
}

kotlin {
    jvmToolchain(17)
}

// The plugin owns the profiling variants + self-instrumenting; generate/measure on the connected device.
baselineProfile {
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.uiautomator)
    implementation(libs.benchmark.macro.junit4)
}
