package co.edu.unab.proyecto_final.viewmodel

// Estado inmutable de la pantalla de Asistencia.
// Los campos "?" (nullables) valen null mientras ese paso no se ha hecho.
data class AsistenciaUiState(
    // Código de la unidad de desarrollo leído del QR, por ejemplo "0001".
    val codigoUnidad: String? = null,
    // Posición capturada y su precisión en metros (radio de error que reporta el teléfono).
    val latitud: Double? = null,
    val longitud: Double? = null,
    val precisionMetros: Float? = null,
    // true mientras se espera la respuesta del GPS, para mostrar "Buscando...".
    val buscandoUbicacion: Boolean = false,
    // true mientras se envía la asistencia a la API (POST attendances).
    val enviando: Boolean = false,
    // Mensaje de error para mostrar en rojo; null si no hay error.
    val mensajeError: String? = null,
    // Mensaje de la API cuando la asistencia se registró; null si aún no.
    val mensajeExito: String? = null
) {
    // true cuando la API confirmó el registro.
    val registrada: Boolean
        get() = mensajeExito != null

    // El botón Registrar solo se activa con código y ubicación listos,
    // y si no se está enviando ni se registró ya.
    val puedeRegistrar: Boolean
        get() = codigoUnidad != null && latitud != null && longitud != null &&
            !buscandoUbicacion && !enviando && !registrada
}
