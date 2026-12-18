package co.edu.unab.proyecto_final.red

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

// Endpoints de las clases del docente. Retrofit genera la implementación (ver ApiCliente).
interface ClasesApi {

    // GET {BASE_URL}my-teaching-classes
    // Sin "/" al inicio: así Retrofit lo pega después de ".../api/v1/".
    // @Header("Authorization"): la API exige el token del login en esta cabecera,
    //   con el formato "Bearer <access_token>". Quien llama arma ese texto.
    // Devuelve la lista de clases del usuario dueño del token (en 'data').
    @GET("my-teaching-classes")
    suspend fun misClases(
        @Header("Authorization") bearer: String
    ): Response<ApiRespuesta<List<ClaseDocente>>>
}
