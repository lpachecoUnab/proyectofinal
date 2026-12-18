package co.edu.unab.proyecto_final.logica

import kotlin.math.roundToInt

// Función pura: obtiene el código de la unidad de desarrollo a partir del texto del QR.
// El QR trae solo el código, por ejemplo "0001" (Montería).
// - trim(): quita espacios o saltos de línea que algunos generadores de QR agregan.
// - Solo se aceptan dígitos; si el QR trae otra cosa (una URL, texto), devuelve null.
// Se devuelve String (no Int) para conservar los ceros a la izquierda: "0001" != 1.
fun codigoUnidadDesdeQr(texto: String): String? {
    val codigo = texto.trim()
    return if (codigo.isNotEmpty() && codigo.all { it.isDigit() }) codigo else null
}

// Función pura: redondea la precisión del GPS (12.4 m) a entero (12),
// que es el formato del campo "accuracy" en el ejemplo de la API.
fun precisionEntera(precisionMetros: Float): Int {
    return precisionMetros.roundToInt()
}
