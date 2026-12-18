package co.edu.unab.proyecto_final.ui.componentes

// Carpeta ui/componentes/: composables pequeños y reutilizables (botones, tarjetas, textos).
// Reciben datos y funciones por parámetro, así se pueden usar en varias pantallas
// y no dependen de ningún ViewModel.

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import co.edu.unab.proyecto_final.logica.AsistenciaMostrada
import co.edu.unab.proyecto_final.logica.ClaseAsistencia
import co.edu.unab.proyecto_final.logica.Curso
import co.edu.unab.proyecto_final.ui.theme.NaranjaOscuro
import co.edu.unab.proyecto_final.ui.theme.NaranjaUnab
import co.edu.unab.proyecto_final.ui.theme.TextoSobreNaranja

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
        // Colores de la UNAB: borde naranja del logo cuando el campo está quieto;
        // al tocarlo (foco), borde, etiqueta y cursor pasan al naranja oscuro
        // para que la etiqueta se lea bien sobre el fondo blanco.
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = NaranjaUnab,
            focusedBorderColor = NaranjaOscuro,
            focusedLabelColor = NaranjaOscuro,
            cursorColor = NaranjaOscuro
        ),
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
        // Fondo con el naranja del logo y texto oscuro encima:
        // el blanco sobre este naranja tan claro casi no se leería.
        colors = ButtonDefaults.buttonColors(
            containerColor = NaranjaUnab,
            contentColor = TextoSobreNaranja
        ),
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

// Selector de día sin estado: una fila de chips (Lun, Mar, Mié...).
// Marca el chip de 'seleccionado' y avisa con 'onSeleccionar' cuando se toca otro.
// horizontalScroll: si la pantalla es angosta, la fila se desliza en vez de cortarse.
@Composable
fun SelectorDia(
    dias: List<String>,
    seleccionado: String,
    onSeleccionar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        dias.forEach { dia ->
            FilterChip(
                selected = dia == seleccionado,
                onClick = { onSeleccionar(dia) },
                // take(3): muestra "Lun", "Mar", "Mié"... para que quepan todos.
                label = { Text(text = dia.take(3)) }
            )
        }
    }
}

// Color verde fijo para "marcó asistencia": Material 3 no trae un color de "éxito".
private val VerdeMarcada = Color(0xFF2E7D32)

// Tarjeta sin estado con una clase del día y si el profesor marcó asistencia.
// Icono y texto cambian según 'marcoAsistencia': ✔ verde con la hora, o ✖ rojo "Sin marcar".
@Composable
fun TarjetaClaseAsistencia(
    clase: ClaseAsistencia,
    modifier: Modifier = Modifier
) {
    val colorEstado = if (clase.marcoAsistencia) VerdeMarcada else MaterialTheme.colorScheme.error

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (clase.marcoAsistencia) Icons.Filled.CheckCircle else Icons.Filled.Close,
                contentDescription = if (clase.marcoAsistencia) "Marcó asistencia" else "No marcó asistencia",
                tint = colorEstado
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = clase.asignatura,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${clase.profesor} · ${clase.horaInicio} – ${clase.horaFin}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (clase.marcoAsistencia) "Marcó a las ${clase.horaMarcada}" else "Sin marcar",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorEstado
                )
            }
        }
    }
}

// Tarjeta sin estado con una asistencia ya registrada (pantalla "Mis asistencias").
// Icono y color según 'dentroDeRango': ✔ verde "Dentro del rango" o ⚠ rojo "Fuera de rango".
// La distancia a la unidad se agrega si la API la envió.
@Composable
fun TarjetaRegistroAsistencia(
    asistencia: AsistenciaMostrada,
    modifier: Modifier = Modifier
) {
    val colorEstado = if (asistencia.dentroDeRango) VerdeMarcada else MaterialTheme.colorScheme.error
    val textoEstado = if (asistencia.dentroDeRango) "Dentro del rango" else "Fuera de rango"

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (asistencia.dentroDeRango) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = textoEstado,
                tint = colorEstado
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = asistencia.unidad,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = asistencia.fechaHora, style = MaterialTheme.typography.bodyMedium)
                Text(
                    // Ejemplo: "Fuera de rango · a 230 m"
                    text = textoEstado + (asistencia.distancia?.let { " · a $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorEstado
                )
            }
        }
    }
}
