package co.edu.unab.proyecto_final.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// ViewModel de la pantalla de Asistencia.
// La pantalla usa el escáner y el GPS (servicios/) y le avisa aquí los resultados como eventos.
// Este ViewModel solo guarda esos resultados en el estado; todavía no valida nada.
class AsistenciaViewModel : ViewModel() {

    // Estado observable; 'private set': solo este ViewModel lo cambia.
    var uiState by mutableStateOf(AsistenciaUiState())
        private set

    // Evento: se leyó un QR. Se guarda el texto y se borra cualquier error anterior.
    fun onQrLeido(texto: String) {
        uiState = uiState.copy(textoQr = texto, mensajeError = null)
        // TODO (logica/): leer el JSON y validar v, unidad, código y sede.
    }

    // Evento: se empezó a pedir la ubicación (para mostrar "Buscando...").
    fun onBuscandoUbicacion() {
        uiState = uiState.copy(buscandoUbicacion = true, mensajeError = null)
    }

    // Evento: el GPS entregó una posición.
    fun onUbicacionObtenida(latitud: Double, longitud: Double, precisionMetros: Float) {
        uiState = uiState.copy(
            latitud = latitud,
            longitud = longitud,
            precisionMetros = precisionMetros,
            buscandoUbicacion = false
        )
        // TODO (logica/): calcular la distancia a la unidad de desarrollo del QR.
    }

    // Evento: algo falló (escáner, permiso o GPS). Se muestra el mensaje.
    fun onError(mensaje: String) {
        uiState = uiState.copy(mensajeError = mensaje, buscandoUbicacion = false)
    }

    // Evento: el docente presionó "Registrar asistencia".
    fun onRegistrar() {
        uiState = uiState.copy(registrada = true)
        // TODO: guardar o enviar el registro (fecha, QR y posición).
    }

    // Evento: empezar de nuevo (borra QR, ubicación y resultado).
    fun onReiniciar() {
        uiState = AsistenciaUiState()
    }
}
