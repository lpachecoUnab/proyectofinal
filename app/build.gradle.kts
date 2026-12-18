plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Genera el código que convierte las data class @Serializable a JSON y viceversa.
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "co.edu.unab.proyecto_final"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "co.edu.unab.proyecto_final"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    // Iconos de Material para Compose (Material 3 ya no los incluye). Se usa para el icono de GPS.
    implementation(libs.androidx.compose.material.icons.core)
    // Google Code Scanner: lector de QR de Google Play Services para la pantalla de asistencia.
    implementation(libs.play.services.code.scanner)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Librería que proporciona integración entre Jetpack Compose y ViewModel (permite usar la función viewModel()).
    // Se declara igual que en StateJetPackCompose: escrita directamente, sin pasar por libs.versions.toml.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    // Red: Retrofit llama a la API (login) y el convertidor lee la respuesta JSON
    // como data class gracias a kotlinx.serialization.
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    // OkHttp declarado aparte para que el compilador vea MediaType (lo usa ApiCliente).
    implementation(libs.okhttp)
    // Mapa de OpenStreetMap (sin clave de API) para mostrar la ubicación al marcar asistencia.
    implementation(libs.osmdroid.android)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}