package co.edu.unab.proyecto_final.ui.componentes

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Mapa de OpenStreetMap con un marcador en (latitud, longitud). Sin estado propio:
// recibe la posición por parámetro y se mueve cuando cambia.
// osmdroid es una vista clásica de Android (MapView), no un composable,
// por eso se inserta en Compose con AndroidView (todo en Kotlin, sin XML).
@Composable
fun MapaUbicacion(
    latitud: Double,
    longitud: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // remember: el MapView se crea UNA vez y se reutiliza en cada recomposición.
    // Si se creara en cada recomposición, el mapa parpadearía y volvería a descargar teselas.
    val mapa = remember { crearMapa(context) }

    // Marcador rojo de la posición, agregado una sola vez como capa (overlay) del mapa.
    val marcador = remember {
        Marker(mapa).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM) // la punta del pin en el punto exacto
            title = "Ubicación capturada"
            mapa.overlays.add(this)
        }
    }

    // El MapView necesita saber cuándo la app pasa a segundo plano (pausa descargas)
    // y cuándo se destruye (libera memoria). DisposableEffect lo conecta al ciclo de vida.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        // onDispose: se ejecuta cuando el mapa sale de la pantalla.
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            mapa.onDetach()
        }
    }

    // AndroidView dibuja el MapView. 'update' corre cada vez que cambian latitud/longitud:
    // mueve el marcador y centra el mapa en la nueva posición.
    AndroidView(
        factory = { mapa },
        modifier = modifier,
        update = { vista ->
            val punto = GeoPoint(latitud, longitud)
            marcador.position = punto
            vista.controller.setCenter(punto)
            vista.invalidate() // pide redibujar el mapa con el marcador movido
        }
    )
}

// Crea y configura el MapView de osmdroid.
private fun crearMapa(context: Context): MapView {
    // Configuración obligatoria de osmdroid: carga sus preferencias y se identifica
    // ante los servidores de OpenStreetMap con el paquete de la app (lo exige su política de uso).
    Configuration.getInstance().apply {
        load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        userAgentValue = context.packageName
        // Caché de teselas en la carpeta PRIVADA de la app (cacheDir).
        // Si no se indica, osmdroid puede intentar usar /sdcard/osmdroid, que en Android 10+
        // la app no puede escribir, y el mapa queda gris. cacheDir no necesita permisos.
        val carpeta = java.io.File(context.cacheDir, "osmdroid")
        osmdroidBasePath = carpeta
        osmdroidTileCache = java.io.File(carpeta, "tiles")
    }

    return MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK) // estilo estándar de OpenStreetMap
        setMultiTouchControls(true)             // permite acercar con dos dedos
        controller.setZoom(17.0)                // nivel de calle (aprox. una manzana)
    }
}
