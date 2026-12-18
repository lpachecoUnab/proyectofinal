package co.edu.unab.proyecto_final.viewmodel

import co.edu.unab.proyecto_final.logica.AsistenciaMostrada

// Estado inmutable de la pantalla "Mis asistencias".
data class HistorialUiState(
    // Asistencias ya convertidas para mostrar (las más recientes que devolvió la API).
    val registros: List<AsistenciaMostrada> = emptyList(),
    // Total que hay en el servidor (de 'meta'); puede ser mayor que registros.size.
    val total: Int = 0,
    // true mientras se espera la respuesta de la API.
    val cargando: Boolean = false,
    // Mensaje si la carga falló; null = sin error.
    val mensajeError: String? = null
)
