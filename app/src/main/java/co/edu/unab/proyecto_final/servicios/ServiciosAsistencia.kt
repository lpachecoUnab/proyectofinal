package co.edu.unab.proyecto_final.servicios

// Carpeta servicios/: acceso al hardware del teléfono (escáner de QR y GPS).
// No es lógica pura (necesita Context de Android), por eso NO va en logica/.
// Estas funciones no guardan estado: entregan el resultado por callbacks
// y la pantalla se lo pasa al ViewModel como evento.

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

// Abre la pantalla de Google Code Scanner, limitada a códigos QR.
// - onResultado: recibe el texto crudo del QR (todavía sin validar; eso irá en logica/).
// - onError: recibe un mensaje para mostrar. Si el usuario cancela, no se llama a ninguno.
fun escanearQr(
    context: Context,
    onResultado: (String) -> Unit,
    onError: (String) -> Unit
) {
    val opciones = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()

    GmsBarcodeScanning.getClient(context, opciones)
        .startScan()
        .addOnSuccessListener { codigo ->
            val texto = codigo.rawValue
            if (texto.isNullOrBlank()) onError("El QR está vacío") else onResultado(texto)
        }
        .addOnFailureListener { error ->
            onError("No se pudo escanear: ${error.message}")
        }
}

// Indica si el usuario ya concedió algún permiso de ubicación (preciso o aproximado).
fun tienePermisoUbicacion(context: Context): Boolean {
    return listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        .any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
}

// Pide UNA posición actual al sistema (no se queda escuchando).
// Usa LocationManager de Android, así no hace falta otra dependencia.
// Prefiere GPS; si está apagado, usa la red. Si ambos están apagados, avisa con onError.
fun obtenerUbicacion(
    context: Context,
    onResultado: (latitud: Double, longitud: Double, precisionMetros: Float) -> Unit,
    onError: (String) -> Unit
) {
    // Seguridad: sin permiso, Android lanzaría una excepción; mejor avisar.
    if (!tienePermisoUbicacion(context)) {
        onError("Se necesita permiso de ubicación")
        return
    }

    val gestor = context.getSystemService(LocationManager::class.java)
    val proveedor = when {
        gestor.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        gestor.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> {
            onError("Activa la ubicación del teléfono")
            return
        }
    }

    // getCurrentLocation entrega la posición en el hilo principal (getMainExecutor),
    // que es donde Compose puede actualizar el estado sin problemas.
    try {
        LocationManagerCompat.getCurrentLocation(
            gestor,
            proveedor,
            CancellationSignal(),
            ContextCompat.getMainExecutor(context)
        ) { ubicacion ->
            if (ubicacion != null) {
                onResultado(ubicacion.latitude, ubicacion.longitude, ubicacion.accuracy)
            } else {
                onError("No se pudo obtener la ubicación. Intenta de nuevo")
            }
        }
    } catch (e: SecurityException) {
        // Por si el permiso se quita justo entre la revisión y la llamada.
        onError("Se necesita permiso de ubicación")
    }
}
