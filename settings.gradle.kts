pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
plugins {
    // Auto-provisions the JDK 17 toolchain (we run Gradle on JDK 21).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "Dryft"
include(":app", ":core:domain", ":core:data", ":core:designsystem")
// ponytail: :baselineprofile (com.android.test) is added in Milestone E where it's actually built.
