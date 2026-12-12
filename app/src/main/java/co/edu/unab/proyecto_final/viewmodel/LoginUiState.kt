package co.edu.unab.proyecto_final.viewmodel

// Estado inmutable de la pantalla de Login.
// Las propiedades son 'val': nadie puede modificarlas directamente.
// El ViewModel crea una copia nueva con copy() cada vez que algo cambia,
// así Compose detecta el cambio y vuelve a dibujar la pantalla.
data class LoginUiState(
    // Lo que el usuario escribe en los campos.
    val usuario: String = "",
    val contrasena: String = "",
    // true mientras se espera la respuesta de la API: la pantalla muestra un indicador
    // de carga y desactiva el botón para no enviar el login dos veces.
    val cargando: Boolean = false,
    // Mensaje para mostrar debajo de los campos (por ejemplo "Credenciales inválidas").
    // null = no hay error que mostrar.
    val mensajeError: String? = null,
    // true cuando la API aceptó el usuario y la contraseña: la pantalla debe ir a Cursos.
    val ingresoExitoso: Boolean = false
)
