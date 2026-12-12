package co.edu.unab.proyecto_final.red

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.POST

// Endpoints de autenticación de la API, escritos como funciones de una interfaz.
// No se implementa a mano: Retrofit crea el código que hace la petición HTTP (ver ApiCliente).
interface AuthApi {

    // POST {BASE_URL}auth/login
    // @FormUrlEncoded: la API (FastAPI con OAuth2PasswordRequestForm) espera un FORMULARIO,
    //   no JSON. El cuerpo viaja como: username=...&password=...
    // @Headers("X-Client: mobile"): la API detecta que es una app móvil y devuelve
    //   el refresh_token en el cuerpo (a un navegador se lo daría en una cookie).
    // suspend: la llamada tarda (va por la red), así que se ejecuta en una corrutina
    //   sin congelar la pantalla.
    // Response<...>: en lugar de lanzar una excepción con 401, nos deja revisar el código
    //   HTTP y leer el cuerpo del error ("Credenciales inválidas").
    @FormUrlEncoded
    @Headers("X-Client: mobile")
    @POST("auth/login")
    suspend fun login(
        @Field("username") usuario: String,
        @Field("password") contrasena: String
    ): Response<ApiRespuesta<TokenData>>
}
