# CLAUDE.md · proyectofinal

<!-- Importa AGENTS.md: así las reglas de trabajo viven en un solo lugar y no se duplican. -->
@AGENTS.md

## Objetivo de la app
<!-- Qué hace la app y para quién. Se completa cuando esté definido el proyecto final. -->
- Por definir.

## Comandos
<!-- Comandos de Gradle para Windows (PowerShell), ejecutados desde la raíz del proyecto. -->
- Compilar: `.\gradlew.bat assembleDebug`
- Pruebas unitarias (JVM): `.\gradlew.bat test`
- Pruebas en emulador/dispositivo: `.\gradlew.bat connectedAndroidTest`

## Arquitectura (meta)
<!-- El proyecto está recién creado: esto describe cómo DEBE organizarse el código nuevo. -->
- Flujo de datos unidireccional: la UI envía eventos al ViewModel y recibe un estado inmutable.
- `ui/`: composables que solo muestran el estado; componentes reutilizables en `ui/componentes/`.
- `viewmodel/`: un ViewModel por pantalla, con `uiState` en `mutableStateOf` y `private set`.
- Estado de cada pantalla: `data class` con `val`, actualizada solo con `copy()`.
- `logica/`: funciones puras sin dependencias de UI, fáciles de probar con `test`.
- `servicios/`: acceso a hardware que necesita `Context` (Google Code Scanner, GPS con
  `LocationManagerCompat`). La pantalla los llama y pasa los resultados al ViewModel como eventos.
- Navegación sin `navigation-compose`: `ui/AppNavegacion` muestra la pantalla según
  `NavegacionViewModel` (enum `Pantalla`: LOGIN → CURSOS → ASISTENCIA). Las pantallas reciben lambdas.

## Asistencia por QR
- Formato del QR (JSON): `{"v":1,"unidad_de_desarrollo":"PUERTO ESCONDIDO","cod_unidad_de_desarrollo":"0018","sede":"SABALITO"}`.
- `cod_unidad_de_desarrollo` es `String` (conserva ceros) y es la clave para buscar coordenadas.
- Pendiente en `logica/`: leer y validar el JSON, catálogo de unidades con coordenadas y radio,
  distancia GPS ↔ unidad, curso actual por día/hora, y validación del login.

## Datos del proyecto
<!-- Versiones clave para no proponer APIs incompatibles. -->
- Paquete: `co.edu.unab.proyecto_final`
- minSdk 26, targetSdk 37, Java 11, Kotlin 2.2.10, Compose BOM 2026.02.01, Material 3.
- Dependencias en `gradle/libs.versions.toml`, excepto `lifecycle-viewmodel-compose:2.8.7`,
  que está escrita directamente en `app/build.gradle.kts` (igual que en StateJetPackCompose).
- Otras dependencias agregadas: `material-icons-core` (versión del BOM) y
  `play-services-code-scanner:16.1.0`.
- Permisos en el manifest: `ACCESS_FINE_LOCATION` y `ACCESS_COARSE_LOCATION`.
