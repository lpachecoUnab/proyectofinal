package co.edu.unab.proyecto_final.red

// Sesión del usuario: guarda los tokens del login para que otros ViewModels
// (por ejemplo CursosViewModel) puedan enviarlos a la API.
// Es un 'object' (una sola instancia en toda la app), así todos ven el mismo token.
// Por ahora vive en memoria: al cerrar la app se pierde y hay que volver a ingresar.
object Sesion {

    // Tokens del último login correcto; null si nadie ha ingresado.
    // 'private set': solo se cambia con guardar() o cerrar().
    var token: TokenData? = null
        private set

    // Texto listo para la cabecera Authorization: "Bearer eyJ...".
    // Devuelve null si no hay sesión, para que quien llama lo detecte.
    val cabeceraAutorizacion: String?
        get() = token?.let { "Bearer ${it.accessToken}" }

    // Se llama cuando el login es correcto.
    fun guardar(nuevoToken: TokenData) {
        token = nuevoToken
    }

    // Borra la sesión (para un futuro botón "Cerrar sesión" o cuando el token venza).
    fun cerrar() {
        token = null
    }
}
