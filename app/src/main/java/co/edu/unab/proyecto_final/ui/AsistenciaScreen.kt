package co.edu.unab.proyecto_final.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.servicios.escanearQr
import co.edu.unab.proyecto_final.servicios.obtenerUbicacion
import co.edu.unab.proyecto_final.servicios.tienePermisoUbicacion
import co.edu.unab.proyecto_final.ui.componentes.MapaUbicacion
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.AsistenciaViewModel

// Pantalla para marcar asistencia:
//   1) Escanear el QR (trae el código de la unidad, p. ej. "0001").
//   2) La ubicación se captura sola al abrir la pantalla y se muestra en un mapa.
//   3) "Registrar asistencia" envía código + posición a la API (lo hace el ViewModel).
// Como el escáner y el GPS necesitan el Context de Android, la pantalla los inicia
// (servicios/) y entrega los resultados al ViewModel como eventos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenciaScreen(
    onVolver: () -> Unit,
    // Navegación: ir a "Mis asistencias" después de registrar. Lo decide AppNavegacion.
    onVerAsistencias: () -> Unit,
    modifier: Modifier = Modifier,
    asistenciaViewModel: AsistenciaViewModel = viewModel()
) {
    val estado = asistenciaViewModel.uiState
    val context = LocalContext.current

    // Pide la posición al GPS (ya con permiso) y avisa cada resultado al ViewModel.
    val capturarUbicacion = {
        asistenciaViewModel.onBuscandoUbicacion()
        obtenerUbicacion(
            context = context,
            onResultado = { lat, lon, precision -> asistenciaViewModel.onUbicacionObtenida(lat, lon, precision) },
            onError = { asistenciaViewModel.onError(it) }
        )
    }

    // Lanzador del diálogo de permisos de Android.
    // Si el usuario concede alguno, captura; si no, muestra el error.
    val pedirPermisoUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuestas ->
        if (respuestas.values.any { it }) capturarUbicacion()
        else asistenciaViewModel.onError("Sin permiso de ubicación no se puede marcar asistencia")
    }

    // Captura directa si ya hay permiso; si no, primero lo pide.
    val solicitarUbicacion = {
        if (tienePermisoUbicacion(context)) capturarUbicacion()
        else pedirPermisoUbicacion.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    // LaunchedEffect(Unit): se ejecuta UNA vez al entrar a la pantalla.
    // Pide la ubicación de inmediato (y el permiso si falta), para que el mapa aparezca
    // sin esperar al QR. Si ya hay ubicación (por ejemplo, al volver a la pantalla), no repite.
    LaunchedEffect(Unit) {
        if (estado.latitud == null && !estado.buscandoUbicacion) solicitarUbicacion()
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
        // Column con scroll: con el mapa, el contenido puede no caber en pantallas pequeñas.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Botón principal: abre Google Code Scanner y entrega el texto al ViewModel.
            //    La ubicación ya no depende del QR: se captura al abrir la pantalla.
            Button(
                onClick = {
                    escanearQr(
                        context = context,
                        onResultado = { asistenciaViewModel.onQrLeido(it) },
                        onError = { asistenciaViewModel.onError(it) }
                    )
                },
                enabled = !estado.enviando && !estado.registrada,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = if (estado.codigoUnidad == null) "Escanear código QR" else "Escanear otro QR")
            }

            // Código leído: solo aparece después de un QR válido.
            estado.codigoUnidad?.let { codigo ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Código unidad de desarrollo", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = codigo,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Ubicación: SIEMPRE hay un espacio de 250 dp para el mapa,
            //    así se ve dónde va aunque la posición todavía no haya llegado.
            when {
                // Esperando al GPS: recuadro gris con indicador de carga.
                estado.buscandoUbicacion -> RecuadroMapa {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Obteniendo ubicación…")
                    }
                }

                estado.latitud != null && estado.longitud != null -> {
                    // Mapa con bordes redondeados (clip) y alto fijo para que no ocupe toda la pantalla.
                    MapaUbicacion(
                        latitud = estado.latitud,
                        longitud = estado.longitud,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = "%.6f, %.6f · ±%.0f m".format(
                            estado.latitud, estado.longitud, estado.precisionMetros ?: 0f
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = { solicitarUbicacion() },
                        enabled = !estado.enviando && !estado.registrada
                    ) {
                        Text(text = "Actualizar ubicación")
                    }
                }

                // Sin ubicación (se negó el permiso o falló el GPS): recuadro y botón para reintentar.
                else -> {
                    RecuadroMapa {
                        Text(text = "Ubicación no disponible")
                    }
                    OutlinedButton(onClick = { solicitarUbicacion() }) {
                        Text(text = "Obtener ubicación")
                    }
                }
            }

            // Mensaje de error (QR inválido, GPS, permiso o respuesta de la API).
            estado.mensajeError?.let { mensaje ->
                Text(text = mensaje, color = MaterialTheme.colorScheme.error)
            }

            // 3. Registrar: indicador mientras se envía; botón activo solo con código y ubicación.
            if (estado.enviando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (!estado.registrada) {
                Button(
                    onClick = { asistenciaViewModel.onRegistrar() },
                    enabled = estado.puedeRegistrar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Registrar asistencia")
                }
            }

            // Resultado: mensaje que devolvió la API y opción de empezar de nuevo.
            estado.mensajeExito?.let { mensaje ->
                Text(
                    text = "✔ $mensaje",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                // Acceso directo al historial para confirmar que quedó guardada.
                // Primero se reinicia el formulario: así, si el docente vuelve a esta
                // pantalla más tarde, no ve el registro anterior.
                Button(
                    onClick = {
                        asistenciaViewModel.onReiniciar()
                        onVerAsistencias()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Ver mis asistencias")
                }
                TextButton(onClick = { asistenciaViewModel.onReiniciar() }) {
                    Text(text = "Marcar otra asistencia")
                }
            }
        }
    }
}

// Recuadro gris del mismo tamaño que el mapa, para cuando aún no hay ubicación.
// 'contenido' es lo que se pone en el centro (texto o indicador de carga).
@Composable
private fun RecuadroMapa(contenido: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        contenido()
    }
}

// Vista previa para Android Studio con el tema aplicado.
// En la vista previa no hay GPS: se ve el recuadro del mapa sin ubicación.
@Preview(showBackground = true)
@Composable
fun AsistenciaScreenPreview() {
    ProyectofinalTheme {
        AsistenciaScreen(onVolver = {}, onVerAsistencias = {})
    }
}
