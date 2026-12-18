package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.unab.proyecto_final.logica.codigoUnidadDesdeQr
import co.edu.unab.proyecto_final.logica.precisionEntera
import co.edu.unab.proyecto_final.red.ApiCliente
import co.edu.unab.proyecto_final.red.ApiRespuesta
import co.edu.unab.proyecto_final.red.AsistenciaPeticion
import co.edu.unab.proyecto_final.red.Sesion
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import java.io.IOException

// ViewModel de la pantalla de Asistencia.
// La pantalla usa el escáner y el GPS (servicios/) y le avisa aquí los resultados como eventos.
// Este ViewModel guarda esos datos y los envía a la API (POST attendances).
class AsistenciaViewModel : ViewModel() {

    // Estado observable; 'private set': solo este ViewModel lo cambia.
    var uiState by mutableStateOf(AsistenciaUiState())
        private set

    // Evento: se leyó un QR. Si trae un código válido se guarda; si no, se muestra
    // el texto leído (recortado a 40 letras) para saber qué contenía realmente el QR.
    fun onQrLeido(texto: String) {
        val codigo = codigoUnidadDesdeQr(texto)
        uiState = if (codigo != null) {
            uiState.copy(codigoUnidad = codigo, mensajeError = null)
        } else {
            uiState.copy(
                mensajeError = "QR no válido: debe contener solo el código de la unidad (ej. 0001). " +
                    "Se leyó «${texto.trim().take(40)}»"
            )
        }
    }

    // Evento: se empezó a pedir la ubicación (para mostrar "Buscando...").
    fun onBuscandoUbicacion() {
        uiState = uiState.copy(buscandoUbicacion = true, mensajeError = null)
    }

    // Evento: el GPS entregó una posición.
    fun onUbicacionObtenida(latitud: Double, longitud: Double, precisionMetros: Float) {
        uiState = uiState.copy(
            latitud = latitud,
            longitud = longitud,
            precisionMetros = precisionMetros,
            buscandoUbicacion = false
        )
    }

    // Evento: algo falló (escáner, permiso o GPS). Se muestra el mensaje.
    fun onError(mensaje: String) {
        uiState = uiState.copy(mensajeError = mensaje, buscandoUbicacion = false)
    }

    // Evento: el docente presionó "Registrar asistencia".
    // Arma el payload con el código del QR y la posición, y lo envía con el token.
    fun onRegistrar() {
        val estado = uiState
        // Datos obligatorios: si falta alguno, no se envía (el botón ya debería estar desactivado).
        val codigo = estado.codigoUnidad ?: return
        val latitud = estado.latitud ?: return
        val longitud = estado.longitud ?: return
        if (!estado.puedeRegistrar) return

        val autorizacion = Sesion.cabeceraAutorizacion
        if (autorizacion == null) {
            uiState = estado.copy(mensajeError = "No has iniciado sesión. Vuelve a ingresar")
            return
        }

        val peticion = AsistenciaPeticion(
            unitCode = codigo,
            latitude = latitud,
            longitude = longitud,
            accuracy = precisionEntera(estado.precisionMetros ?: 0f)
        )

        uiState = estado.copy(enviando = true, mensajeError = null)

        // Corrutina ligada al ViewModel: la llamada a la red no congela la pantalla.
        viewModelScope.launch {
            uiState = try {
                val respuesta = ApiCliente.asistenciaApi.registrar(autorizacion, peticion)
                when {
                    // 2xx: la API registró la asistencia; mostramos su mensaje.
                    respuesta.isSuccessful ->
                        uiState.copy(
                            enviando = false,
                            mensajeExito = respuesta.body()?.message ?: "Asistencia registrada"
                        )
                    // 401: el token venció (dura 15 minutos) o no es válido.
                    respuesta.code() == 401 ->
                        uiState.copy(enviando = false, mensajeError = "Tu sesión venció, vuelve a ingresar")
                    // Otros errores (fuera de rango, ya marcó, datos inválidos...): mensaje de la API.
                    else ->
                        uiState.copy(enviando = false, mensajeError = mensajeDeError(respuesta))
                }
            } catch (e: IOException) {
                uiState.copy(enviando = false, mensajeError = "No se pudo conectar con el servidor")
            } catch (e: SerializationException) {
                uiState.copy(enviando = false, mensajeError = "Respuesta inesperada del servidor")
            }
        }
    }

    // Evento: empezar de nuevo (borra código, ubicación y resultado).
    fun onReiniciar() {
        uiState = AsistenciaUiState()
    }

    // Lee el "message" del cuerpo de error (igual que en Login y Cursos).
    private fun mensajeDeError(respuesta: Response<*>): String {
        val texto = respuesta.errorBody()?.string()
        val error = try {
            texto?.let { ApiCliente.json.decodeFromString<ApiRespuesta<JsonElement>>(it) }
        } catch (e: IllegalArgumentException) {
            null
        }
        return error?.message ?: "Error del servidor (${respuesta.code()})"
    }
}
