package co.edu.unab.proyecto_final.viewmodel

import co.edu.unab.proyecto_final.logica.Curso

// Estado inmutable de la pantalla de Cursos.
// Se usa List (de solo lectura) y no MutableList: la lista no se modifica por dentro,
// se reemplaza por una nueva para que Compose detecte el cambio.
data class CursosUiState(
    // Cursos que llegaron de la API (ya convertidos para mostrar).
    val cursos: List<Curso> = emptyList(),
    // true mientras se espera la respuesta de la API: la pantalla muestra un indicador.
    val cargando: Boolean = false,
    // Mensaje si la carga falló (sin conexión, sesión vencida...); null = sin error.
    val mensajeError: String? = null
)
