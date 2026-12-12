// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Se declara aquí (sin aplicarlo) para que todos los módulos usen la misma versión del plugin.
    alias(libs.plugins.kotlin.serialization) apply false
}