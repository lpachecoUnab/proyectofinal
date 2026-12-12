package co.edu.unab.proyecto_final.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.ui.componentes.BotonAsistencia
import co.edu.unab.proyecto_final.ui.componentes.TarjetaCurso
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.CursosViewModel

// Pantalla con el listado de cursos del profesor.
// Solo MUESTRA la lista que tiene el ViewModel; no crea ni modifica cursos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursosScreen(
    // Navegación: qué hacer al presionar el botón de GPS. Lo decide AppNavegacion.
    onMarcarAsistencia: () -> Unit,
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
        // LazyColumn: el "ListView" de Compose. Solo dibuja las tarjetas visibles,
        // por eso sirve igual para 5 cursos que para 500.
        LazyColumn(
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

// Vista previa para Android Studio con el tema aplicado.
@Preview(showBackground = true)
@Composable
fun CursosScreenPreview() {
    ProyectofinalTheme {
        CursosScreen(onMarcarAsistencia = {})
    }
}
