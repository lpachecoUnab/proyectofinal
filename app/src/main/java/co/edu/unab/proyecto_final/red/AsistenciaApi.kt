package co.edu.unab.proyecto_final.red

import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// Endpoints de asistencia. Retrofit genera la implementación (ver ApiCliente).
interface AsistenciaApi {

    // POST {BASE_URL}attendances  (en plural, como lo define la API)
    // @Header("Authorization"): token del login, "Bearer <access_token>".
    // @Body: el objeto se envía como JSON en el cuerpo (a diferencia del login, que es formulario).
    // JsonElement en 'data': todavía no sabemos qué devuelve la API en 'data',
    //   así que lo aceptamos sea lo que sea y solo usamos 'message'.
    @POST("attendances")
    suspend fun registrar(
        @Header("Authorization") bearer: String,
        @Body peticion: AsistenciaPeticion
    ): Response<ApiRespuesta<JsonElement>>

    // GET {BASE_URL}attendances/me
    // Asistencias registradas por el usuario dueño del token (las más recientes).
    // La API pagina: en 'meta' dice cuántas hay en total (por defecto devuelve 10).
    @GET("attendances/me")
    suspend fun misAsistencias(
        @Header("Authorization") bearer: String
    ): Response<ApiRespuesta<List<RegistroAsistencia>>>
}
