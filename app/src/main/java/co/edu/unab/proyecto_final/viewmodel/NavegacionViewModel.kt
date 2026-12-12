package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// ViewModel de navegación simple (sin la librería navigation-compose).
// Guarda cuál pantalla se ve; al girar el teléfono no se vuelve al Login.
class NavegacionViewModel : ViewModel() {

    var uiState by mutableStateOf(NavegacionUiState())
        private set

    // Evento: ir a una pantalla concreta.
    fun irA(pantalla: Pantalla) {
        uiState = uiState.copy(pantallaActual = pantalla)
    }

    // Evento: volver atrás desde Asistencia a la lista de cursos.
    fun volver() {
        if (uiState.pantallaActual == Pantalla.ASISTENCIA) irA(Pantalla.CURSOS)
    }
}
