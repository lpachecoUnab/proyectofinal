package co.edu.unab.proyecto_final.logica

import co.edu.unab.proyecto_final.red.ClaseDocente

// Modelo de un curso del profesor, tal como lo MUESTRA la app.
// Es distinto de ClaseDocente (red/), que es como lo ENVÍA la API:
// así, si la API cambia un nombre de campo, solo se ajusta la conversión de abajo.
data class Curso(
    val asignatura: String,
    val dia: String,
    val horaInicio: String,
    val horaFin: String
)

// Función pura: convierte una clase de la API en un Curso para la pantalla.
fun cursoDesdeApi(clase: ClaseDocente): Curso {
    return Curso(
        asignatura = clase.name,
        dia = diaLegible(clase.dayName),
        horaInicio = horaCorta(clase.timeIni),
        horaFin = horaCorta(clase.timeEnd)
    )
}

// Función pura: quita los segundos de una hora. "09:00:00" -> "09:00".
// Si la hora ya viene corta ("09:00"), la deja igual.
fun horaCorta(hora: String): String {
    return hora.take(5)
}

// Función pura: pasa el día de la API ("SABADO") a como se muestra ("Sábado").
// La API lo envía en mayúsculas y sin tildes, por eso se usa una tabla.
// Si llega un valor desconocido, solo deja la primera letra en mayúscula.
fun diaLegible(diaApi: String): String {
    return when (diaApi.trim().uppercase()) {
        "LUNES" -> "Lunes"
        "MARTES" -> "Martes"
        "MIERCOLES", "MIÉRCOLES" -> "Miércoles"
        "JUEVES" -> "Jueves"
        "VIERNES" -> "Viernes"
        "SABADO", "SÁBADO" -> "Sábado"
        "DOMINGO" -> "Domingo"
        else -> diaApi.lowercase().replaceFirstChar { it.uppercase() }
    }
}
