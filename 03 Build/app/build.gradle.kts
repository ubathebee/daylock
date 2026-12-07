plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.daylock"
    compileSdk = 34

    defaultConfig {
        applicationId = "app.daylock"
        minSdk = 29
        targetSdk = 34
        // A release passes its version in (-PdaylockVersion=0.1.1, taken from the tag).
        // The version code is worked out from it, so every new version is higher
        // than the last and Android accepts it as an update: 0.1.1 -> 101, 1.2.3 -> 10203.
        val version = (project.findProperty("daylockVersion") as String?) ?: "0.1.0"
        val (major, minor, patch) = version.split(".").map { it.toInt() }
        versionName = version
        versionCode = major * 10_000 + minor * 100 + patch
    }

    // One permanent key for every published release. Android only installs an update
    // signed with the same key as the copy already on the phone, so this key must never
    // change or be lost. It is not in this repository: the build reads it from
    // environment variables, which GitHub fills from the repository's secrets.
    val keystorePath = System.getenv("DAYLOCK_KEYSTORE")
    val releaseSigning = if (keystorePath != null) {
        signingConfigs.create("release") {
            storeFile = file(keystorePath)
            storePassword = System.getenv("DAYLOCK_KEYSTORE_PASSWORD")
            keyAlias = "daylock"
            keyPassword = System.getenv("DAYLOCK_KEYSTORE_PASSWORD")
        }
    } else null

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = releaseSigning
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
