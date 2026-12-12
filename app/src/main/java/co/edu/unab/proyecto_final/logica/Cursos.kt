package co.edu.unab.proyecto_final.logica

// Modelo de un curso del profesor.
// Es una data class con 'val': cada curso es un dato fijo que la UI solo muestra.
// Las horas se guardan como texto ("08:00") para mantenerlo simple.
data class Curso(
    val asignatura: String,
    val dia: String,
    val horaInicio: String,
    val horaFin: String
)

// Función pura que devuelve 5 cursos de ejemplo.
// No usa Android ni Compose: siempre devuelve la misma lista, por eso es fácil de probar.
// Más adelante se puede reemplazar por datos reales (por ejemplo, de una base de datos).
fun cursosDeEjemplo(): List<Curso> {
    return listOf(
        Curso(asignatura = "Cálculo Diferencial", dia = "Lunes", horaInicio = "08:00", horaFin = "10:00"),
        Curso(asignatura = "Programación Móvil", dia = "Martes", horaInicio = "10:00", horaFin = "12:00"),
        Curso(asignatura = "Bases de Datos", dia = "Miércoles", horaInicio = "14:00", horaFin = "16:00"),
        Curso(asignatura = "Estructuras de Datos", dia = "Jueves", horaInicio = "07:00", horaFin = "09:00"),
        Curso(asignatura = "Ingeniería de Software", dia = "Viernes", horaInicio = "16:00", horaFin = "18:00")
    )
}
