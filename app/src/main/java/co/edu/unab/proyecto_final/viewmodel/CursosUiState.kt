package co.edu.unab.proyecto_final.viewmodel

import co.edu.unab.proyecto_final.logica.Curso

// Estado inmutable de la pantalla de Cursos.
// 'cursos' empieza vacío; el ViewModel lo llena con copy() al crearse.
// Se usa List (de solo lectura) y no MutableList: la lista no se modifica por dentro,
// se reemplaza por una nueva para que Compose detecte el cambio.
data class CursosUiState(
    val cursos: List<Curso> = emptyList()
)
