plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt.android.plugin) apply false
    alias(libs.plugins.google.services) apply false
    id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false
}
