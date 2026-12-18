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
import androidx.compose.material.icons.filled.DateRange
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.ui.componentes.BotonAsistencia
import co.edu.unab.proyecto_final.ui.componentes.TarjetaCurso
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.CursosViewModel

// Pantalla con el listado de cursos del profesor (vienen de la API: my-teaching-classes).
// Solo MUESTRA el estado del ViewModel; nunca llama a la API directamente.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursosScreen(
    // Navegación: qué hacer al presionar el botón de GPS. Lo decide AppNavegacion.
    onMarcarAsistencia: () -> Unit,
    // Navegación: qué hacer al presionar el icono de calendario (Mis asistencias).
    onVerAsistencias: () -> Unit,
    modifier: Modifier = Modifier,
    cursosViewModel: CursosViewModel = viewModel()
) {
    // Leemos el estado inmutable actual (la lista de cursos).
    val estado = cursosViewModel.uiState

    // Scaffold: contenedor principal con la barra superior, igual que LoginScreen.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Mis cursos") },
                // actions: iconos a la derecha de la barra. Aquí, el acceso a "Mis asistencias".
                actions = {
                    IconButton(onClick = onVerAsistencias) {
                        Icon(imageVector = Icons.Filled.DateRange, contentDescription = "Mis asistencias")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        // Botón flotante: el Scaffold lo ubica por defecto abajo a la derecha.
        // Al presionarlo llama a onMarcarAsistencia; la pantalla no sabe a dónde lleva.
        floatingActionButton = {
            BotonAsistencia(onClick = onMarcarAsistencia)
        }
    ) { innerPadding ->
        // Se dibuja UNA de cuatro cosas según el estado: carga, error, lista vacía o lista.
        when {
            // 1. Esperando a la API: indicador de carga en el centro.
            estado.cargando -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            // 2. Falló la carga: mensaje en rojo y botón para intentarlo otra vez.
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
                Button(onClick = { cursosViewModel.onReintentar() }) {
                    Text(text = "Reintentar")
                }
            }

            // 3. La API respondió bien, pero sin clases.
            estado.cursos.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No tienes clases asignadas")
            }

            // 4. LazyColumn: el "ListView" de Compose. Solo dibuja las tarjetas visibles,
            //    por eso sirve igual para 5 cursos que para 500.
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // items(): crea una TarjetaCurso por cada curso de la lista del estado.
                items(estado.cursos) { curso ->
                    TarjetaCurso(curso = curso)
                }
            }
        }
    }
}

// Vista previa para Android Studio con el tema aplicado.
// En la vista previa no hay sesión, así que mostrará "No has iniciado sesión".
@Preview(showBackground = true)
@Composable
fun CursosScreenPreview() {
    ProyectofinalTheme {
        CursosScreen(onMarcarAsistencia = {}, onVerAsistencias = {})
    }
}
