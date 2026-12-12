package co.edu.unab.proyecto_final.logica

import java.time.DayOfWeek
import java.time.LocalDate

// Una clase programada vista por el administrador: qué curso, quién lo dicta,
// cuándo, y si el profesor ya marcó asistencia.
// 'horaMarcada' es null cuando no ha marcado.
data class ClaseAsistencia(
    val asignatura: String,
    val profesor: String,
    val dia: String,
    val horaInicio: String,
    val horaFin: String,
    val marcoAsistencia: Boolean,
    val horaMarcada: String? = null
)

// Días que muestra el selector, en orden. Domingo no tiene clases.
val diasDeLaSemana = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

// Función pura: convierte una fecha en el nombre del día en español.
// Recibe la fecha por parámetro (en vez de leer el reloj aquí) para poder probarla
// con cualquier fecha. Si es domingo, devuelve "Lunes" porque el domingo no está en el selector.
fun nombreDelDia(fecha: LocalDate): String {
    return when (fecha.dayOfWeek) {
        DayOfWeek.MONDAY -> "Lunes"
        DayOfWeek.TUESDAY -> "Martes"
        DayOfWeek.WEDNESDAY -> "Miércoles"
        DayOfWeek.THURSDAY -> "Jueves"
        DayOfWeek.FRIDAY -> "Viernes"
        DayOfWeek.SATURDAY -> "Sábado"
        else -> "Lunes"
    }
}

// Función pura: deja solo las clases del día pedido, ordenadas por hora de inicio.
// Ordenar texto "08:00" funciona porque todas las horas tienen el formato HH:mm.
fun clasesDelDia(clases: List<ClaseAsistencia>, dia: String): List<ClaseAsistencia> {
    return clases.filter { it.dia == dia }.sortedBy { it.horaInicio }
}

// Datos de ejemplo (fijos) mientras no exista una base de datos o servidor.
// Hay clases marcadas y sin marcar en varios días para ver los dos casos.
fun clasesDeEjemploAdmin(): List<ClaseAsistencia> {
    return listOf(
        ClaseAsistencia("Cálculo Diferencial", "Luis Gómez", "Lunes", "08:00", "10:00", true, "07:55"),
        ClaseAsistencia("Física I", "María Ruiz", "Lunes", "10:00", "12:00", false),
        ClaseAsistencia("Programación Móvil", "Ana Pérez", "Martes", "10:00", "12:00", true, "09:58"),
        ClaseAsistencia("Álgebra Lineal", "Carlos Díaz", "Martes", "14:00", "16:00", true, "13:50"),
        ClaseAsistencia("Bases de Datos", "Ana Pérez", "Miércoles", "14:00", "16:00", true, "13:52"),
        ClaseAsistencia("Química General", "Jorge Mora", "Miércoles", "08:00", "10:00", false),
        ClaseAsistencia("Inglés III", "Laura Torres", "Miércoles", "16:00", "18:00", false),
        ClaseAsistencia("Estructuras de Datos", "Luis Gómez", "Jueves", "07:00", "09:00", true, "06:58"),
        ClaseAsistencia("Estadística", "María Ruiz", "Jueves", "09:00", "11:00", false),
        ClaseAsistencia("Ingeniería de Software", "Carlos Díaz", "Viernes", "16:00", "18:00", true, "15:57"),
        ClaseAsistencia("Ética Profesional", "Jorge Mora", "Viernes", "10:00", "12:00", true, "10:05"),
        ClaseAsistencia("Taller de Investigación", "Laura Torres", "Sábado", "08:00", "12:00", false)
    )
}
