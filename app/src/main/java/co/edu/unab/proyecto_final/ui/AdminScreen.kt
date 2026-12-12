package co.edu.unab.proyecto_final.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import co.edu.unab.proyecto_final.ui.componentes.SelectorDia
import co.edu.unab.proyecto_final.ui.componentes.TarjetaClaseAsistencia
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.AdminViewModel

// Pantalla del administrador: clases del día elegido y si cada profesor marcó asistencia.
// Solo MUESTRA el estado; al tocar un día, avisa al ViewModel.
// Todavía no está conectada a la navegación: se revisa con el @Preview.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminViewModel = viewModel()
) {
    val estado = adminViewModel.uiState

    // Scaffold con barra superior, igual que las demás pantallas.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Asistencia de docentes") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Selector de día: el chip marcado es estado.diaSeleccionado (empieza en hoy).
            SelectorDia(
                dias = estado.dias,
                seleccionado = estado.diaSeleccionado,
                onSeleccionar = { adminViewModel.onDiaSeleccionado(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Resumen del día. totalMarcadas es una propiedad calculada del estado.
            Text(
                text = "${estado.diaSeleccionado}: ${estado.totalMarcadas} de ${estado.clases.size} docentes marcaron",
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Si el día no tiene clases se muestra un aviso; si tiene, la lista.
            if (estado.clases.isEmpty()) {
                Text(text = "No hay clases programadas para este día")
            } else {
                // LazyColumn: lista de clases del día, una tarjeta por clase.
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estado.clases) { clase ->
                        TarjetaClaseAsistencia(clase = clase)
                    }
                }
            }
        }
    }
}

// Vista previa para Android Studio con el tema aplicado.
@Preview(showBackground = true)
@Composable
fun AdminScreenPreview() {
    ProyectofinalTheme {
        AdminScreen()
    }
}
