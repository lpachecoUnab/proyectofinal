package co.edu.unab.proyecto_final.red

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// Punto único de acceso a la API. Es un 'object' (una sola instancia en toda la app)
// porque crear Retrofit es costoso y basta con uno.
object ApiCliente {

    // Dirección de la API en la red Wi-Fi (IP del PC donde corre FastAPI).
    // - Celular real: IP del PC (el servidor debe arrancar con --host 0.0.0.0).
    // - Emulador: cambiar por "http://10.0.2.2:8000/api/v1/".
    // La barra final "/" es obligatoria: Retrofit le pega "auth/login" detrás.
    private const val BASE_URL = "http://192.168.1.15:8000/api/v1/"

    // Configuración del lector de JSON.
    // ignoreUnknownKeys = true: si la API agrega campos nuevos (por ejemplo "meta"),
    // la app no falla; simplemente los ignora.
    val json = Json { ignoreUnknownKeys = true }

    // Retrofit configurado con la URL base y el convertidor de kotlinx.serialization,
    // que transforma el JSON de las respuestas en nuestras data class @Serializable.
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    // Implementación de AuthApi generada por Retrofit.
    // 'by lazy': se crea la primera vez que se usa, no al abrir la app.
    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }

    // Implementación de ClasesApi (clases del docente), con el mismo Retrofit.
    val clasesApi: ClasesApi by lazy { retrofit.create(ClasesApi::class.java) }

    // Implementación de AsistenciaApi (registrar asistencia), con el mismo Retrofit.
    val asistenciaApi: AsistenciaApi by lazy { retrofit.create(AsistenciaApi::class.java) }
}
