package co.edu.unab.proyecto_final.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.viewmodel.NavegacionViewModel
import co.edu.unab.proyecto_final.viewmodel.Pantalla

// Composable raíz: muestra la pantalla que indica el NavegacionViewModel.
// Cada pantalla recibe lambdas (onIngresar, onMarcarAsistencia, onVolver)
// y no sabe a dónde lleva cada una: eso se decide solo aquí.
@Composable
fun AppNavegacion(
    navegacionViewModel: NavegacionViewModel = viewModel()
) {
    val estado = navegacionViewModel.uiState

    // Botón "atrás" del teléfono: en Asistencia y en Mis asistencias vuelve a Cursos.
    // En Login y Cursos queda desactivado y Android cierra la app como siempre.
    BackHandler(
        enabled = estado.pantallaActual == Pantalla.ASISTENCIA ||
            estado.pantallaActual == Pantalla.HISTORIAL
    ) {
        navegacionViewModel.volver()
    }

    // 'when' elige qué pantalla dibujar según el estado.
    when (estado.pantallaActual) {
        Pantalla.LOGIN -> LoginScreen(
            onIngresar = { navegacionViewModel.irA(Pantalla.CURSOS) }
        )
        Pantalla.CURSOS -> CursosScreen(
            onMarcarAsistencia = { navegacionViewModel.irA(Pantalla.ASISTENCIA) },
            onVerAsistencias = { navegacionViewModel.irA(Pantalla.HISTORIAL) }
        )
        Pantalla.ASISTENCIA -> AsistenciaScreen(
            onVolver = { navegacionViewModel.volver() },
            onVerAsistencias = { navegacionViewModel.irA(Pantalla.HISTORIAL) }
        )
        Pantalla.HISTORIAL -> HistorialScreen(
            onVolver = { navegacionViewModel.volver() }
        )
    }
}
