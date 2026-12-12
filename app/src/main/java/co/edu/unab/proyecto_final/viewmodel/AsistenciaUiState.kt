package co.edu.unab.proyecto_final.viewmodel

// Estado inmutable de la pantalla de Asistencia.
// Los campos "?" (nullables) valen null mientras ese paso no se ha hecho.
data class AsistenciaUiState(
    // Texto crudo leído del QR (todavía sin validar; la validación irá en logica/).
    val textoQr: String? = null,
    // Posición capturada y su precisión en metros (radio de error que reporta el teléfono).
    val latitud: Double? = null,
    val longitud: Double? = null,
    val precisionMetros: Float? = null,
    // true mientras se espera la respuesta del GPS, para mostrar "Buscando...".
    val buscandoUbicacion: Boolean = false,
    // Mensaje de error para mostrar en pantalla; null si no hay error.
    val mensajeError: String? = null,
    // true cuando el docente presionó "Registrar asistencia".
    val registrada: Boolean = false
) {
    // Propiedad calculada: el botón Registrar solo se activa con QR y ubicación listos.
    val puedeRegistrar: Boolean
        get() = textoQr != null && latitud != null && longitud != null && !registrada
}
