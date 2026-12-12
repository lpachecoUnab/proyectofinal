package co.edu.unab.proyecto_final.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.servicios.escanearQr
import co.edu.unab.proyecto_final.servicios.obtenerUbicacion
import co.edu.unab.proyecto_final.servicios.tienePermisoUbicacion
import co.edu.unab.proyecto_final.ui.componentes.TarjetaPaso
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.AsistenciaViewModel

// Pantalla para marcar asistencia: 1) escanear el QR, 2) capturar la ubicación, 3) registrar.
// Muestra el estado del ViewModel. Como el escáner y el GPS necesitan el Context de Android,
// la pantalla los inicia (servicios/) y entrega los resultados al ViewModel como eventos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenciaScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    asistenciaViewModel: AsistenciaViewModel = viewModel()
) {
    val estado = asistenciaViewModel.uiState
    val context = LocalContext.current

    // Acción reutilizable: avisa que se está buscando y pide la posición al GPS.
    val capturarUbicacion = {
        asistenciaViewModel.onBuscandoUbicacion()
        obtenerUbicacion(
            context = context,
            onResultado = { lat, lon, precision -> asistenciaViewModel.onUbicacionObtenida(lat, lon, precision) },
            onError = { asistenciaViewModel.onError(it) }
        )
    }

    // Lanzador del diálogo de permisos de Android.
    // Cuando el usuario responde: si concedió alguno, captura; si no, muestra el error.
    val pedirPermisoUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuestas ->
        if (respuestas.values.any { it }) capturarUbicacion()
        else asistenciaViewModel.onError("Sin permiso de ubicación no se puede marcar asistencia")
    }

    // Scaffold con barra superior y flecha para volver a la lista de cursos.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Marcar asistencia") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        // Column con scroll por si el texto del QR es largo o la pantalla es pequeña.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Paso 1: QR. Muestra el texto leído tal cual (la validación vendrá en logica/).
            TarjetaPaso(
                titulo = "1. Código QR",
                valor = estado.textoQr ?: "Sin escanear",
                textoBoton = if (estado.textoQr == null) "Escanear QR" else "Escanear de nuevo",
                onClick = {
                    escanearQr(
                        context = context,
                        onResultado = { asistenciaViewModel.onQrLeido(it) },
                        onError = { asistenciaViewModel.onError(it) }
                    )
                },
                habilitado = !estado.registrada
            )

            // Paso 2: ubicación. Si falta el permiso, primero lo pide.
            TarjetaPaso(
                titulo = "2. Ubicación",
                valor = when {
                    estado.buscandoUbicacion -> "Buscando ubicación..."
                    estado.latitud != null && estado.longitud != null ->
                        "Lat: %.6f\nLon: %.6f\nPrecisión: ±%.0f m".format(
                            estado.latitud, estado.longitud, estado.precisionMetros ?: 0f
                        )
                    else -> "Sin capturar"
                },
                textoBoton = if (estado.latitud == null) "Capturar ubicación" else "Capturar de nuevo",
                onClick = {
                    if (tienePermisoUbicacion(context)) capturarUbicacion()
                    else pedirPermisoUbicacion.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                },
                habilitado = !estado.buscandoUbicacion && !estado.registrada
            )

            // Mensaje de error (solo aparece si el estado trae uno).
            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }

            // Paso 3: registrar. Solo se activa cuando hay QR y ubicación.
            Button(
                onClick = { asistenciaViewModel.onRegistrar() },
                enabled = estado.puedeRegistrar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Registrar asistencia")
            }

            // Resultado: confirmación y opción de empezar de nuevo.
            if (estado.registrada) {
                Text(
                    text = "✔ Asistencia registrada",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { asistenciaViewModel.onReiniciar() }) {
                    Text(text = "Marcar otra asistencia")
                }
            }
        }
    }
}

// Vista previa para Android Studio con el tema aplicado.
@Preview(showBackground = true)
@Composable
fun AsistenciaScreenPreview() {
    ProyectofinalTheme {
        AsistenciaScreen(onVolver = {})
    }
}
