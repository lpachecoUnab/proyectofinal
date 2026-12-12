package co.edu.unab.proyecto_final

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import co.edu.unab.proyecto_final.ui.AppNavegacion
import co.edu.unab.proyecto_final.ui.theme.ProyectofinalTheme

// MainActivity: ventana principal de la app.
// Solo aplica el tema y muestra AppNavegacion, que decide qué pantalla se ve (empieza en Login).
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProyectofinalTheme {
                AppNavegacion()
            }
        }
    }
}
