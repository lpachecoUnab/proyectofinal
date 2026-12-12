package co.edu.unab.proyecto_final.red

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// "Sobre" estándar con el que la API responde SIEMPRE, sea éxito o error:
//   {"code": "...", "message": "...", "status": 200, "data": ..., "errors"?: [...]}
// Es genérica (<T>) porque lo único que cambia entre endpoints es el tipo de 'data'.
// @Serializable: el plugin de serialización genera el código para leerla desde JSON.
@Serializable
data class ApiRespuesta<T>(
    // Código de la API, por ejemplo "AUTH_LOGIN_SUCCESS" o "AUTH_INVALID_CREDENTIALS".
    val code: String,
    // Mensaje listo para mostrar al usuario, por ejemplo "Credenciales inválidas".
    val message: String,
    // Código HTTP repetido dentro del cuerpo (200, 401, 422...).
    val status: Int,
    // Datos de la respuesta. En los errores llega null, por eso es opcional (T?).
    val data: T? = null,
    // Solo aparece en errores de validación (422): qué campo falló y por qué.
    val errors: List<ErrorDetalle>? = null
)

// Un error de validación de un campo concreto (por ejemplo, "password" vacío).
@Serializable
data class ErrorDetalle(
    val field: String? = null,
    val message: String
)

// Contenido de 'data' cuando el login es correcto.
// @SerialName une el nombre del JSON (snake_case) con el nombre en Kotlin (camelCase).
@Serializable
data class TokenData(
    // Token que se envía en la cabecera "Authorization: Bearer ..." en las próximas llamadas.
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String = "bearer",
    // Segundos que dura el access token (900 = 15 minutos).
    @SerialName("expires_in") val expiresIn: Int,
    // Sirve para pedir un access token nuevo cuando vence. Llega porque enviamos "X-Client: mobile".
    @SerialName("refresh_token") val refreshToken: String? = null
)
