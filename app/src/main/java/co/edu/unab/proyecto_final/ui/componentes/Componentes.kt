package co.edu.unab.proyecto_final.ui.componentes

// Carpeta ui/componentes/: composables pequeños y reutilizables (botones, tarjetas, textos).
// Reciben datos y funciones por parámetro, así se pueden usar en varias pantallas
// y no dependen de ningún ViewModel.

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import co.edu.unab.proyecto_final.logica.Curso

// Campo de texto sin estado (Stateless).
// No guarda lo que se escribe: muestra 'valor' y avisa cada cambio con 'onValorChange'
// para que el ViewModel actualice el estado (State Hoisting).
// Si 'esContrasena' es true, el texto se muestra como puntos.
@Composable
fun CampoTexto(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    esContrasena: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(text = etiqueta) },
        singleLine = true,
        visualTransformation = if (esContrasena) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = modifier.fillMaxWidth()
    )
}

// Botón sin estado para iniciar sesión.
// Recibe el evento 'onIngresar' desde la pantalla, que a su vez lo envía al ViewModel.
@Composable
fun BotonIngresar(
    onIngresar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onIngresar,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(text = "Ingresar")
    }
}

// Tarjeta sin estado que muestra un curso: nombre de la asignatura en negrita
// y debajo el día con la hora de inicio y fin.
// Recibe el 'curso' por parámetro; no sabe de dónde viene la lista.
@Composable
fun TarjetaCurso(
    curso: Curso,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = curso.asignatura,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${curso.dia} · ${curso.horaInicio} – ${curso.horaFin}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Botón flotante sin estado con el icono de ubicación (GPS).
// No decide qué hacer: recibe 'onClick' desde la pantalla, que lo envía al ViewModel.
// 'contentDescription' lo lee el lector de pantalla (accesibilidad), ya que el botón no tiene texto.
@Composable
fun BotonAsistencia(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Marcar asistencia"
        )
    }
}

// Tarjeta sin estado para un paso de la asistencia (QR o ubicación).
// Muestra un título, el valor actual del paso y un botón de acción.
// 'habilitado' permite desactivar el botón (por ejemplo, mientras se busca el GPS).
@Composable
fun TarjetaPaso(
    titulo: String,
    valor: String,
    textoBoton: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = valor, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onClick, enabled = habilitado) {
                Text(text = textoBoton)
            }
        }
    }
}
