package co.edu.unab.proyecto_final.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.unab.proyecto_final.R
import co.edu.unab.proyecto_final.ui.componentes.BotonIngresar
import co.edu.unab.proyecto_final.ui.componentes.CampoTexto
import co.edu.unab.proyecto_final.ui.theme.NaranjaOscuro
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme
import co.edu.unab.proyecto_final.viewmodel.LoginViewModel

// Pantalla de Login: solo MUESTRA el estado del ViewModel y le envía los eventos.
// No guarda nada con remember: lo escrito vive en LoginViewModel.uiState.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    // Navegación: qué hacer cuando la API acepta el login. Lo decide AppNavegacion.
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
            // Logo de la universidad: imagen fija de res/drawable/unab.png.
            // No depende del estado, por eso no pasa por el ViewModel.
            // ContentScale.Fit la ajusta dentro de 150 dp sin deformarla, y
            // contentDescription permite que el lector de pantalla la describa.
            Image(
                painter = painterResource(id = R.drawable.unab),
                contentDescription = "Logo Universidad UNAB",
                modifier = Modifier.size(150.dp),
                contentScale = ContentScale.Fit
            )

            // Separación entre el logo y el primer campo.
            Spacer(modifier = Modifier.height(24.dp))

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

            // Mensaje de error (campos vacíos, "Credenciales inválidas", sin conexión...).
            // Solo se dibuja si el ViewModel puso un mensaje; el color 'error' del tema es rojo.
            estado.mensajeError?.let { mensaje ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Mientras se espera a la API se muestra un indicador de carga en lugar del botón,
            // así el usuario sabe que algo está pasando y no puede presionar dos veces.
            if (estado.cargando) {
                CircularProgressIndicator(color = NaranjaOscuro)
            } else {
                // Botón Ingresar: solo avisa al ViewModel. La pantalla NO navega aquí:
                // espera a que el ViewModel diga que el ingreso fue correcto (ver LaunchedEffect).
                BotonIngresar(onIngresar = { loginViewModel.onIngresar() })
            }
        }
    }

    // LaunchedEffect: ejecuta este bloque cuando 'estado.ingresoExitoso' cambia.
    // Navegar es una acción de "una sola vez", por eso no se hace al dibujar la pantalla
    // sino en un efecto. Primero se avisa al ViewModel (reinicia ingresoExitoso)
    // y luego se navega con la lambda que decide AppNavegacion.
    LaunchedEffect(estado.ingresoExitoso) {
        if (estado.ingresoExitoso) {
            loginViewModel.onNavegacionRealizada()
            onIngresar()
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
