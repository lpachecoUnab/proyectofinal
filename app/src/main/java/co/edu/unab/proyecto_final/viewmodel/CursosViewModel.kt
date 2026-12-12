package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import co.edu.unab.proyecto_final.logica.cursosDeEjemplo

// ViewModel de la pantalla de Cursos: guarda la lista que la UI muestra.
class CursosViewModel : ViewModel() {

    // Estado observable de la pantalla.
    // 'private set': la UI puede leerlo, pero solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(CursosUiState())
        private set

    // init se ejecuta una sola vez, cuando Android crea el ViewModel.
    // Carga los cursos de ejemplo desde logica/ y crea un estado nuevo con copy().
    // Como el ViewModel sobrevive a la rotación, la lista no se vuelve a cargar al girar.
    init {
        uiState = uiState.copy(cursos = cursosDeEjemplo())
    }}
