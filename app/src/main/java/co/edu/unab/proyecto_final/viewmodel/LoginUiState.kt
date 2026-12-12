package co.edu.unab.proyecto_final.viewmodel

// Estado inmutable de la pantalla de Login.
// Las propiedades son 'val': nadie puede modificarlas directamente.
// El ViewModel crea una copia nueva con copy() cada vez que el usuario escribe,
// así Compose detecta el cambio y vuelve a dibujar los campos.
data class LoginUiState(
    val usuario: String = "",
    val contrasena: String = ""
)
