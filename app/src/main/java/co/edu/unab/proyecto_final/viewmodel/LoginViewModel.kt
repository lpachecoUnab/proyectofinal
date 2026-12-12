package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// ViewModel de la pantalla de Login: guarda el estado y recibe los eventos de la UI.
// Sobrevive a la rotación de pantalla, por eso lo escrito no se pierde al girar el teléfono.
class LoginViewModel : ViewModel() {

    // Estado observable de la pantalla.
    // 'private set': la UI puede leerlo, pero solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(LoginUiState())
        private set

    // Evento: el usuario escribió en el campo "Usuario".
    // Se crea una copia del estado con el nuevo texto; la contraseña queda igual.
    fun onUsuarioChange(texto: String) {
        uiState = uiState.copy(usuario = texto)
    }

    // Evento: el usuario escribió en el campo "Contraseña".
    fun onContrasenaChange(texto: String) {
        uiState = uiState.copy(contrasena = texto)
    }

    // Evento: el usuario presionó "Ingresar".
    fun onIngresar() {
        // TODO: validar usuario y contraseña (la regla irá como función pura en logica/).
    }
}
