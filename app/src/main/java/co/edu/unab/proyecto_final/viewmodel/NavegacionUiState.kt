package co.edu.unab.proyecto_final.viewmodel

// Pantallas que existen en la app. Un enum evita errores de escritura
// (no se puede navegar a una pantalla que no está en esta lista).
// HISTORIAL = "Mis asistencias" (lista de asistencias registradas por el docente).
enum class Pantalla { LOGIN, CURSOS, ASISTENCIA, HISTORIAL }

// Estado inmutable de la navegación: cuál pantalla se muestra ahora.
data class NavegacionUiState(
    val pantallaActual: Pantalla = Pantalla.LOGIN
)
