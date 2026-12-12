package co.edu.unab.proyecto_final.viewmodel

import co.edu.unab.proyecto_final.logica.ClaseAsistencia
import co.edu.unab.proyecto_final.logica.diasDeLaSemana

// Estado inmutable de la pantalla del administrador.
data class AdminUiState(
    // Opciones del selector de día.
    val dias: List<String> = diasDeLaSemana,
    // Día elegido; el ViewModel lo inicia con el día de hoy.
    val diaSeleccionado: String = "",
    // Solo las clases del día seleccionado (ya filtradas por el ViewModel).
    val clases: List<ClaseAsistencia> = emptyList()
) {
    // Propiedad calculada para el resumen "X de Y docentes marcaron".
    // Se deriva de 'clases', así nunca puede quedar desactualizada.
    val totalMarcadas: Int
        get() = clases.count { it.marcoAsistencia }
}
