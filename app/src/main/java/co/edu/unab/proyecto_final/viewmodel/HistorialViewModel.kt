package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.unab.proyecto_final.logica.asistenciaDesdeApi
import co.edu.unab.proyecto_final.red.ApiCliente
import co.edu.unab.proyecto_final.red.ApiRespuesta
import co.edu.unab.proyecto_final.red.RegistroAsistencia
import co.edu.unab.proyecto_final.red.Sesion
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException

// ViewModel de "Mis asistencias": pide a la API las asistencias del docente.
// NO carga en init: la pantalla llama a cargar() cada vez que se abre,
// así aparece la asistencia que se acaba de registrar.
class HistorialViewModel : ViewModel() {

    // Estado observable; 'private set': solo este ViewModel lo cambia.
    var uiState by mutableStateOf(HistorialUiState())
        private set

    // Evento: la pantalla se abrió o el usuario presionó "Reintentar".
    fun cargar() {
        // Si ya hay una petición en curso, no se envía otra.
        if (uiState.cargando) return

        val autorizacion = Sesion.cabeceraAutorizacion
        if (autorizacion == null) {
            uiState = uiState.copy(mensajeError = "No has iniciado sesión. Vuelve a ingresar")
            return
        }

        uiState = uiState.copy(cargando = true, mensajeError = null)

        // Corrutina ligada al ViewModel: la llamada a la red no congela la pantalla.
        viewModelScope.launch {
            uiState = try {
                val respuesta = ApiCliente.asistenciaApi.misAsistencias(autorizacion)
                val cuerpo = respuesta.body()
                val registros = cuerpo?.data

                when {
                    // 200: se convierte cada registro con la función pura de logica/.
                    // Si la API no envía 'meta', el total es la cantidad recibida.
                    respuesta.isSuccessful && registros != null ->
                        uiState.copy(
                            cargando = false,
                            registros = registros.map { asistenciaDesdeApi(it) },
                            total = cuerpo?.meta?.total ?: registros.size
                        )
                    // 401: el token venció (dura 15 minutos) o no es válido.
                    respuesta.code() == 401 ->
                        uiState.copy(cargando = false, mensajeError = "Tu sesión venció, vuelve a ingresar")
                    // Otros errores: se muestra el mensaje que manda la API.
                    else ->
                        uiState.copy(cargando = false, mensajeError = mensajeDeError(respuesta))
                }
            } catch (e: IOException) {
                uiState.copy(cargando = false, mensajeError = "No se pudo conectar con el servidor")
            } catch (e: SerializationException) {
                uiState.copy(cargando = false, mensajeError = "Respuesta inesperada del servidor")
            }
        }
    }

    // Lee el "message" del cuerpo de error (igual que en los otros ViewModels).
    private fun mensajeDeError(respuesta: Response<*>): String {
        val texto = respuesta.errorBody()?.string()
        val error = try {
            texto?.let { ApiCliente.json.decodeFromString<ApiRespuesta<List<RegistroAsistencia>>>(it) }
        } catch (e: IllegalArgumentException) {
            null
        }
        return error?.message ?: "Error del servidor (${respuesta.code()})"
    }
}
