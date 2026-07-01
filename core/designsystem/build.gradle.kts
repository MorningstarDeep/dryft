plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.dryft.core.designsystem"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        aidl = false
        buildConfig = false
        shaders = false
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.animation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.lifecycle.runtime.compose) // lifecycle-aware ambient ticker (pause when unseen)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.haze)

    // JVM unit tests — pure engines (circadian color, WCAG contrast, odometer math) need no Android.
    testImplementation(libs.junit)
    testImplementation(kotlin("test"))
}
