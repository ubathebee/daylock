plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
}

// This folder lives inside a Google Drive synced folder. On Windows, write build
// output to %LOCALAPPDATA% instead, so Drive does not upload or lock build files.
// Elsewhere (GitHub Actions) the normal build folder is used.
val localAppData: String? = System.getenv("LOCALAPPDATA")
if (localAppData != null) {
    allprojects {
        layout.buildDirectory.set(file("$localAppData/DaylockTools/build/${project.name}"))
    }
}
