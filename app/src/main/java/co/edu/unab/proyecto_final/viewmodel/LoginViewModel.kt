package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.unab.proyecto_final.red.ApiCliente
import co.edu.unab.proyecto_final.red.ApiRespuesta
import co.edu.unab.proyecto_final.red.Sesion
import co.edu.unab.proyecto_final.red.TokenData
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException

// ViewModel de la pantalla de Login: guarda el estado y recibe los eventos de la UI.
// Sobrevive a la rotación de pantalla, por eso lo escrito no se pierde al girar el teléfono.
class LoginViewModel : ViewModel() {

    // Estado observable de la pantalla.
    // 'private set': la UI puede leerlo, pero solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(LoginUiState())
        private set

    // Tokens recibidos de la API al iniciar sesión.
    // No van en LoginUiState porque la pantalla no los muestra.
    // Por ahora viven en memoria: se pierden al cerrar la app.
    var token: TokenData? = null
        private set

    // Evento: el usuario escribió en el campo "Usuario".
    // Se crea una copia del estado con el nuevo texto y se borra el error anterior,
    // porque el usuario ya está corrigiendo los datos.
    fun onUsuarioChange(texto: String) {
        uiState = uiState.copy(usuario = texto, mensajeError = null)
    }

    // Evento: el usuario escribió en el campo "Contraseña".
    fun onContrasenaChange(texto: String) {
        uiState = uiState.copy(contrasena = texto, mensajeError = null)
    }

    // Evento: el usuario presionó "Ingresar".
    fun onIngresar() {
        // Si ya hay una petición en curso, no se envía otra.
        if (uiState.cargando) return

        // trim() quita espacios al inicio y al final del usuario (errores comunes al escribir).
        // La contraseña se envía tal cual: los espacios pueden ser parte de ella.
        val usuario = uiState.usuario.trim()
        val contrasena = uiState.contrasena

        // Validación local: si falta un dato, no vale la pena llamar a la API.
        if (usuario.isEmpty() || contrasena.isEmpty()) {
            uiState = uiState.copy(mensajeError = "Escribe el usuario y la contraseña")
            return
        }

        // Se marca "cargando" antes de llamar a la API para que la pantalla lo muestre.
        uiState = uiState.copy(cargando = true, mensajeError = null)

        // viewModelScope.launch: inicia una corrutina ligada al ViewModel.
        // Permite llamar a la función suspend de Retrofit sin congelar la pantalla,
        // y se cancela sola si el ViewModel se destruye.
        viewModelScope.launch {
            uiState = try {
                val respuesta = ApiCliente.authApi.login(usuario, contrasena)
                val datos = respuesta.body()?.data

                if (respuesta.isSuccessful && datos != null) {
                    // 200: la API aceptó las credenciales. Guardamos los tokens y avisamos a la UI.
                    token = datos
                    // También se guarda en Sesion para que CursosViewModel pueda
                    // enviarlo como "Authorization: Bearer ..." a la API.
                    Sesion.guardar(datos)
                    uiState.copy(cargando = false, ingresoExitoso = true)
                } else {
                    // 401, 422, 429...: mostramos el mensaje que manda la API.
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

    // Evento: la pantalla ya navegó a Cursos.
    // Se reinicia ingresoExitoso para que, si se vuelve al Login, no navegue otra vez sola.
    // También se borra la contraseña escrita: ya no se necesita.
    fun onNavegacionRealizada() {
        uiState = uiState.copy(ingresoExitoso = false, contrasena = "")
    }

    // Lee el cuerpo de una respuesta de error y devuelve su "message".
    // En los errores, Retrofit deja body() en null y guarda el JSON en errorBody(),
    // así que hay que convertirlo a mano con el mismo Json de ApiCliente.
    // (Retrofit ya tiene el cuerpo del error en memoria, por eso leerlo aquí no bloquea).
    private fun mensajeDeError(respuesta: Response<*>): String {
        val texto = respuesta.errorBody()?.string()
        val error = try {
            texto?.let { ApiCliente.json.decodeFromString<ApiRespuesta<TokenData>>(it) }
        } catch (e: IllegalArgumentException) {
            // El cuerpo no era el JSON de la API (por ejemplo, una página de error HTML).
            null
        }
        return error?.message ?: "Error del servidor (${respuesta.code()})"
    }
}
