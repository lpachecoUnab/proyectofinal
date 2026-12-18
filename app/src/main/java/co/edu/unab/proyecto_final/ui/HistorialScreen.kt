package co.edu.unab.proyecto_final.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.ui.componentes.TarjetaRegistroAsistencia
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.HistorialViewModel

// Pantalla "Mis asistencias": lista de las asistencias que registró el docente.
// Solo MUESTRA el estado del ViewModel; nunca llama a la API directamente.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    // Navegación: qué hacer con la flecha "volver". Lo decide AppNavegacion.
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    historialViewModel: HistorialViewModel = viewModel()
) {
    val estado = historialViewModel.uiState

    // LaunchedEffect(Unit): se ejecuta cada vez que la pantalla ENTRA a la composición,
    // es decir, cada vez que se abre. Así la lista siempre está al día
    // (incluye la asistencia que se acaba de registrar).
    LaunchedEffect(Unit) {
        historialViewModel.cargar()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Mis asistencias") },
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
        // Se dibuja UNA de cuatro cosas según el estado: carga, error, vacío o lista.
        when {
            // 1. Esperando a la API (solo si aún no hay nada que mostrar).
            estado.cargando && estado.registros.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            // 2. Falló la carga: mensaje y botón para intentarlo otra vez.
            estado.mensajeError != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = estado.mensajeError, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { historialViewModel.cargar() }) {
                    Text(text = "Reintentar")
                }
            }

            // 3. La API respondió bien, pero el docente aún no tiene asistencias.
            estado.registros.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Aún no has registrado asistencias")
            }

            // 4. Lista: resumen "Mostrando X de Y" y una tarjeta por asistencia.
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Mostrando ${estado.registros.size} de ${estado.total}",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                // key = id: ayuda a Compose a reconocer cada tarjeta si la lista cambia.
                items(estado.registros, key = { it.id }) { asistencia ->
                    TarjetaRegistroAsistencia(asistencia = asistencia)
                }
            }
        }
    }
}

// Vista previa para Android Studio con el tema aplicado.
// En la vista previa no hay sesión, así que mostrará "No has iniciado sesión".
@Preview(showBackground = true)
@Composable
fun HistorialScreenPreview() {
    ProyectofinalTheme {
        HistorialScreen(onVolver = {})
    }
}
