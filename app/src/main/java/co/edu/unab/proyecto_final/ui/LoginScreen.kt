package co.edu.unab.proyecto_final.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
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
import co.edu.unab.proyecto_final.ui.componentes.BotonIngresar
import co.edu.unab.proyecto_final.ui.componentes.CampoTexto
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.LoginViewModel

// Pantalla de Login: solo MUESTRA el estado del ViewModel y le envía los eventos.
// No guarda nada con remember: lo escrito vive en LoginViewModel.uiState.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    // Navegación: qué hacer después de presionar "Ingresar". Lo decide AppNavegacion.
    onIngresar: () -> Unit,
    modifier: Modifier = Modifier,
    loginViewModel: LoginViewModel = viewModel()
) {
    // Leemos el estado inmutable actual; si cambia, Compose redibuja esta pantalla.
    val estado = loginViewModel.uiState

    // Scaffold: contenedor principal con la barra superior.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Login") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        // Column centrada con los dos campos y el botón, uno debajo del otro.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Campo Usuario: muestra estado.usuario y envía cada cambio al ViewModel.
            CampoTexto(
                valor = estado.usuario,
                onValorChange = { loginViewModel.onUsuarioChange(it) },
                etiqueta = "Usuario"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo Contraseña: igual que el anterior, pero oculta el texto.
            CampoTexto(
                valor = estado.contrasena,
                onValorChange = { loginViewModel.onContrasenaChange(it) },
                etiqueta = "Contraseña",
                esContrasena = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón Ingresar: avisa al ViewModel; la pantalla no decide nada.
            // Por ahora siempre navega; cuando exista la validación en logica/,
            // solo se navegará si el ViewModel indica que el ingreso fue correcto.
            BotonIngresar(onIngresar = {
                loginViewModel.onIngresar()
                onIngresar()
            })
        }
    }
}

// Vista previa para Android Studio con el tema aplicado.
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    ProyectofinalTheme {
        LoginScreen(onIngresar = {})
    }
}
