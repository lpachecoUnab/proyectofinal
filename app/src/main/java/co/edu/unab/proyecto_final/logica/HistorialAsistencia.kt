package co.edu.unab.proyecto_final.logica

import co.edu.unab.proyecto_final.red.RegistroAsistencia
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.format.DateTimeParseException
import kotlin.math.roundToInt

// Una asistencia registrada, tal como la MUESTRA la pantalla (textos ya formateados).
// Es distinta de RegistroAsistencia (red/), que es como la ENVÍA la API.
data class AsistenciaMostrada(
    val id: Int,
    val unidad: String,          // "MONTERIA (0001)"
    val fechaHora: String,       // "Mié 16/12/2026 · 10:59"
    val dentroDeRango: Boolean,
    val distancia: String?       // "230 m", "1,2 km" o null si la API no la envió
)

// Función pura: convierte un registro de la API en lo que muestra la pantalla.
fun asistenciaDesdeApi(registro: RegistroAsistencia): AsistenciaMostrada {
    return AsistenciaMostrada(
        id = registro.id,
        unidad = "${registro.unitName} (${registro.unitCode})",
        fechaHora = fechaHoraLegible(registro.clockIn),
        dentroDeRango = registro.inRange,
        distancia = registro.distanceM?.let { distanciaLegible(it) }
    )
}

// Función pura: "2026-12-16T10:59:37.706380" -> "Mié 16/12/2026 · 10:59".
// LocalDateTime.parse entiende el formato ISO (con o sin microsegundos).
// La hora se muestra tal cual llega: la API no indica zona horaria.
// Si el texto no tiene el formato esperado, se devuelve sin cambios para no perder el dato.
fun fechaHoraLegible(iso: String): String {
    return try {
        val fecha = LocalDateTime.parse(iso)
        val dia = diaCorto(fecha.dayOfWeek)
        "%s %02d/%02d/%d · %02d:%02d".format(
            dia, fecha.dayOfMonth, fecha.monthValue, fecha.year, fecha.hour, fecha.minute
        )
    } catch (e: DateTimeParseException) {
        iso
    }
}

// Función pura: abreviatura del día en español.
fun diaCorto(dia: DayOfWeek): String {
    return when (dia) {
        DayOfWeek.MONDAY -> "Lun"
        DayOfWeek.TUESDAY -> "Mar"
        DayOfWeek.WEDNESDAY -> "Mié"
        DayOfWeek.THURSDAY -> "Jue"
        DayOfWeek.FRIDAY -> "Vie"
        DayOfWeek.SATURDAY -> "Sáb"
        DayOfWeek.SUNDAY -> "Dom"
    }
}

// Función pura: 230.4 -> "230 m"; 1234.0 -> "1,2 km" (coma decimal, como se escribe en español).
fun distanciaLegible(metros: Double): String {
    return if (metros < 1000) {
        "${metros.roundToInt()} m"
    } else {
        // Una cifra decimal: 1234 m -> 12.34 -> redondeo 12 -> 1,2 km.
        val decimas = (metros / 100).roundToInt()
        "${decimas / 10},${decimas % 10} km"
    }
}
