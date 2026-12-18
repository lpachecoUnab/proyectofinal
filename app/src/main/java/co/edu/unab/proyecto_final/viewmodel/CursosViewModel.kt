package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.unab.proyecto_final.logica.cursoDesdeApi
import co.edu.unab.proyecto_final.red.ApiCliente
import co.edu.unab.proyecto_final.red.ApiRespuesta
import co.edu.unab.proyecto_final.red.ClaseDocente
import co.edu.unab.proyecto_final.red.Sesion
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException

// ViewModel de la pantalla de Cursos: pide a la API las clases del docente
// y guarda la lista que la UI muestra.
class CursosViewModel : ViewModel() {

    // Estado observable de la pantalla.
    // 'private set': la UI puede leerlo, pero solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(CursosUiState())
        private set

    // init se ejecuta una sola vez, cuando se crea el ViewModel: carga los cursos.
    // Como el ViewModel sobrevive a la rotación, al girar no se vuelve a llamar a la API.
    init {
        cargarCursos()
    }

    // Evento: el usuario presionó "Reintentar" después de un error.
    fun onReintentar() {
        cargarCursos()
    }

    // Pide la lista a GET my-teaching-classes enviando el token como "Bearer ...".
    private fun cargarCursos() {
        // Si ya hay una petición en curso, no se envía otra.
        if (uiState.cargando) return

        // Sin token no tiene sentido llamar: la API respondería 401.
        val autorizacion = Sesion.cabeceraAutorizacion
        if (autorizacion == null) {
            uiState = uiState.copy(mensajeError = "No has iniciado sesión. Vuelve a ingresar")
            return
        }

        uiState = uiState.copy(cargando = true, mensajeError = null)

        // viewModelScope.launch: corrutina ligada al ViewModel, para llamar a la
        // función suspend de Retrofit sin congelar la pantalla.
        viewModelScope.launch {
            uiState = try {
                val respuesta = ApiCliente.clasesApi.misClases(autorizacion)
                val clases = respuesta.body()?.data

                when {
                    // 200: se convierte cada ClaseDocente en Curso con la función pura de logica/.
                    respuesta.isSuccessful && clases != null ->
                        uiState.copy(cargando = false, cursos = clases.map { cursoDesdeApi(it) })
                    // 401: el token venció (dura 15 minutos) o no es válido.
                    respuesta.code() == 401 ->
                        uiState.copy(cargando = false, mensajeError = "Tu sesión venció, vuelve a ingresar")
                    // Otros errores: se muestra el mensaje que manda la API.
                    else ->
                        uiState.copy(cargando = false, mensajeError = mensajeDeError(respuesta))
                }
            } catch (e: IOException) {
                // Sin conexión: Wi-Fi apagado, IP equivocada o servidor detenido.
                uiState.copy(cargando = false, mensajeError = "No se pudo conectar con el servidor")
            } catch (e: SerializationException) {
                // La API respondió algo que no tiene el formato esperado.
                uiState.copy(cargando = false, mensajeError = "Respuesta inesperada del servidor")
            }
        }
    }

    // Lee el "message" del cuerpo de error (igual que en LoginViewModel).
    // En los errores Retrofit deja body() en null y el JSON queda en errorBody().
    private fun mensajeDeError(respuesta: Response<*>): String {
        val texto = respuesta.errorBody()?.string()
        val error = try {
            texto?.let { ApiCliente.json.decodeFromString<ApiRespuesta<List<ClaseDocente>>>(it) }
        } catch (e: IllegalArgumentException) {
            // El cuerpo no era el JSON de la API (por ejemplo, una página HTML).
            null
        }
        return error?.message ?: "Error del servidor (${respuesta.code()})"
    }
}
