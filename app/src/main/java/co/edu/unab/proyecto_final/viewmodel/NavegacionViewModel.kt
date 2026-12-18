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

    // Evento: volver atrás. Desde Asistencia o desde Mis asistencias se vuelve a Mis cursos,
    // que es la pantalla principal del docente.
    fun volver() {
        if (uiState.pantallaActual == Pantalla.ASISTENCIA || uiState.pantallaActual == Pantalla.HISTORIAL) {
            irA(Pantalla.CURSOS)
        }
    }
}
