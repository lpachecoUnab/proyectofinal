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
    val errors: List<ErrorDetalle>? = null,
    // Solo aparece en listas paginadas (por ejemplo attendances/me). Opcional para no
    // afectar a los demás endpoints, que no lo envían.
    val meta: Meta? = null
)

// Datos de paginación: cuántos registros hay en total y cuáles se devolvieron.
@Serializable
data class Meta(
    val total: Int = 0,
    val limit: Int = 0,
    val offset: Int = 0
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

// Una clase que dicta el docente, tal como llega en 'data' de GET my-teaching-classes.
// Se respetan los tipos del JSON: "day" llega como texto ("6"), no como número.
// Las horas llegan con segundos ("09:00:00"); logica/ las recorta para mostrarlas.
@Serializable
data class ClaseDocente(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    val name: String,
    val day: String,
    @SerialName("day_name") val dayName: String,
    @SerialName("time_ini") val timeIni: String,
    @SerialName("time_end") val timeEnd: String
)

// Cuerpo (payload) que se ENVÍA a POST attendances para registrar la asistencia.
// Retrofit lo convierte a JSON con kotlinx.serialization:
//   {"unit_code":"0001","latitude":8.789333,"longitude":-75.858187,"accuracy":12}
@Serializable
data class AsistenciaPeticion(
    // Código de la unidad de desarrollo leído del QR. Texto para conservar los ceros ("0001").
    @SerialName("unit_code") val unitCode: String,
    val latitude: Double,
    val longitude: Double,
    // Precisión del GPS en metros, redondeada a entero como en el ejemplo de la API.
    val accuracy: Int
)

// Una asistencia ya registrada, tal como llega en 'data' de GET attendances/me.
// 'accuracy' y 'distance_m' llegan con decimales (12.5, 230.4), por eso son Double.
// 'distance_m' es opcional por si la API no pudo calcularla.
@Serializable
data class RegistroAsistencia(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    @SerialName("unit_id") val unitId: Int,
    @SerialName("unit_code") val unitCode: String,
    @SerialName("unit_name") val unitName: String,
    // Fecha y hora en formato ISO, por ejemplo "2026-12-16T10:59:37.706380".
    @SerialName("clock_in") val clockIn: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double,
    @SerialName("distance_m") val distanceM: Double? = null,
    // true si el docente estaba dentro del radio permitido de la unidad.
    @SerialName("in_range") val inRange: Boolean
)
