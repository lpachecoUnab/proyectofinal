package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import co.edu.unab.proyecto_final.logica.clasesDeEjemploAdmin
import co.edu.unab.proyecto_final.logica.clasesDelDia
import co.edu.unab.proyecto_final.logica.nombreDelDia
import java.time.LocalDate

// ViewModel de la pantalla del administrador: guarda el día elegido
// y las clases de ese día con su estado de asistencia.
class AdminViewModel : ViewModel() {

    // Todas las clases de la semana. Es privada: la UI solo ve las del día en uiState.
    // Hoy son datos de ejemplo; después vendrán de una base de datos o servidor.
    private val todasLasClases = clasesDeEjemploAdmin()

    // Estado observable; 'private set': solo este ViewModel lo cambia.
    var uiState by mutableStateOf(AdminUiState())
        private set

    // Al crearse, muestra las clases de HOY.
    // Aquí sí se lee el reloj (LocalDate.now()); la función de logica/ solo traduce la fecha.
    init {
        onDiaSeleccionado(nombreDelDia(LocalDate.now()))
    }

    // Evento: el administrador eligió otro día en el selector.
    // Se guarda el día y se filtran las clases con la función pura de logica/.
    fun onDiaSeleccionado(dia: String) {
        uiState = uiState.copy(
            diaSeleccionado = dia,
            clases = clasesDelDia(todasLasClases, dia)
        )
    }
}
