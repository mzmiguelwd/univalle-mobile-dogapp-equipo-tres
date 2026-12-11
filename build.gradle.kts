// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidx.navigation.safeargs) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.google.services) apply false
    // No se aplica (AGP 9 ya trae Kotlin integrado): solo sube la versión de Kotlin,
    // porque Firebase BoM 35 está compilado con Kotlin 2.4 y AGP 9.4 trae Kotlin 2.2
    alias(libs.plugins.kotlin.android) apply false
}