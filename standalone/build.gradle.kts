plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.kail.location"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.kail.location"
        minSdk = 27
        targetSdk = 36
        versionCode = 47
        versionName = "1.7.2-free.1"
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        // Unsigned: only the independent distributor can supply the matching release key.
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
    sourceSets.named("main") {
        // Only these two source-only directories are shared. Never import upstream resources,
        // manifests, assets, libraries, app initializers or generated native payloads.
        val shared = rootProject.file("app/src/main/java/com/kail/location")
        java.srcDirs(shared.resolve("geo"), shared.resolve("views/theme"))
    }
}

kotlin {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
