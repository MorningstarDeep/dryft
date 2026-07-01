plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    // NOTE: androidx.baselineprofile Gradle plugin 1.4.1 rejects AGP 9.2 ("not a supported android
    // module"). FIX (verified via release notes): bump `benchmark` 1.4.1 -> 1.5.0-alpha06, which adds
    // AGP/R8 9.1+ support, then re-add `alias(libs.plugins.baselineprofile)` here +
    // `baselineProfile(project(":baselineprofile"))` in dependencies for automated profile gen/merge.
    // Until then, macrobenchmarks still run via the :baselineprofile com.android.test module;
    // profileinstaller consumes app/src/main/baseline-prof.txt when present.
}

android {
    namespace = "com.dryft"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.dryft"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed with the debug key (no release keystore yet) so benchmark builds install & run.
            signingConfig = signingConfigs.getByName("debug")
        }
        // Non-debuggable, release-like build the Macrobenchmark module runs against (representative perf).
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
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
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

kotlin {
    jvmToolchain(17)
}

composeCompiler {
    // Strong skipping is on by default; this marks our cross-module immutable value types stable.
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("compose_stability.conf"))
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))

    implementation(libs.core.ktx)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.animation) // SharedTransitionLayout / AnimatedContent for the shell
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.navigation.compose) // NavHost + predictive back (P2 shell)
    implementation(libs.hilt.navigation.compose) // hiltViewModel() in nav destinations
    implementation(libs.haze)               // glass bottom nav / surfaces
    implementation(libs.metrics.performance) // JankStats — live jank overlay in the Design Gallery
    implementation(libs.profileinstaller)    // applies the Baseline Profile at runtime (Milestone E)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.work.runtime)
    implementation(libs.hilt.work) // HiltWorkerFactory used by DryftApplication
    implementation(libs.errorprone.annotations) // Dagger's generated component references @CanIgnoreReturnValue
}
