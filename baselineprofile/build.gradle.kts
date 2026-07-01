plugins {
    alias(libs.plugins.android.test)
    // baselineprofile Gradle plugin dropped (AGP 9.2 incompatible) — this stays a plain com.android.test
    // Macrobenchmark module. Run gates via connected<Variant>AndroidTest; BaselineProfileRule still works.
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
    // Macrobenchmark must be self-instrumenting (run in its own process, launch the app separately).
    // AGP 9.2 otherwise sets the instrumentation targetPackage to the app -> NOT-SELF-INSTRUMENTING.
    experimentalProperties["android.experimental.self-instrumenting"] = true

    // Must mirror the app's non-debuggable `benchmark` build type so variant matching resolves
    // (official Macrobenchmark multi-module setup). This is the only variant we run.
    buildTypes {
        create("benchmark") {
            signingConfig = signingConfigs.getByName("debug") // sign the test APK so it installs
            matchingFallbacks += listOf("release")
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.uiautomator)
    implementation(libs.benchmark.macro.junit4)
}
