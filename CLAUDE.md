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
- `red/`: acceso a la API con Retrofit. `ApiRespuesta.kt` (modelos `@Serializable`),
  `AuthApi.kt` (endpoints) y `ApiCliente.kt` (único Retrofit + `Json { ignoreUnknownKeys = true }`).
  Los ViewModels llaman a la API dentro de `viewModelScope.launch`; las pantallas nunca la llaman.
- Navegación sin `navigation-compose`: `ui/AppNavegacion` muestra la pantalla según
  `NavegacionViewModel` (enum `Pantalla`: LOGIN → CURSOS → ASISTENCIA). Las pantallas reciben lambdas.
- `ui/AdminScreen` (clases del día y si cada profesor marcó) aún NO está en la navegación:
  cómo se llega se definirá después; se revisa con su `@Preview`. Usa datos fijos de
  `logica/ClasesAdmin.kt`, no ve las asistencias marcadas en `AsistenciaScreen`.

## API (backend FastAPI `api-core`)
<!-- El login ya no se valida en logica/: lo valida la API. -->
- URL base en `red/ApiCliente.kt`: `http://192.168.1.21:8000/api/v1/` (celular real en la misma Wi-Fi;
  el servidor debe correr con `--host 0.0.0.0`). En el emulador sería `http://10.0.2.2:8000/api/v1/`.
- Todas las respuestas usan el sobre `{code, message, status, data, errors?}` → `ApiRespuesta<T>`.
  En errores `data` es `null` y el JSON viene en `errorBody()`; se muestra su `message`.
- `POST auth/login`: formulario (`@FormUrlEncoded`, campos `username` y `password`), NO JSON;
  con cabecera `X-Client: mobile` para recibir también el `refresh_token` en el cuerpo.
  OK 200 `AUTH_LOGIN_SUCCESS` → `TokenData`; 401 `AUTH_INVALID_CREDENTIALS`; 422 validación; 429 límite.
- La API limita 10 peticiones/min por IP en `/auth` y bloquea al usuario tras 5 fallos seguidos.
- Login: `LoginViewModel` guarda los tokens en memoria (`token`, se pierden al cerrar la app) y pone
  `ingresoExitoso = true`; `LoginScreen` navega con `LaunchedEffect` y avisa `onNavegacionRealizada()`.
- Pendiente: guardar el token de forma persistente, enviarlo como `Authorization: Bearer ...`
  y renovarlo con el refresh token cuando venza (`expires_in` = 900 s).

## Asistencia por QR
- Formato del QR (JSON): `{"v":1,"unidad_de_desarrollo":"PUERTO ESCONDIDO","cod_unidad_de_desarrollo":"0018","sede":"SABALITO"}`.
- `cod_unidad_de_desarrollo` es `String` (conserva ceros) y es la clave para buscar coordenadas.
- Pendiente en `logica/`: leer y validar el JSON, catálogo de unidades con coordenadas y radio,
  distancia GPS ↔ unidad y curso actual por día/hora.

## Datos del proyecto
<!-- Versiones clave para no proponer APIs incompatibles. -->
- Paquete: `co.edu.unab.proyecto_final`
- minSdk 26, targetSdk 37, Java 11, Kotlin 2.2.10, Compose BOM 2026.02.01, Material 3.
- Dependencias en `gradle/libs.versions.toml`, excepto `lifecycle-viewmodel-compose:2.8.7`,
  que está escrita directamente en `app/build.gradle.kts` (igual que en StateJetPackCompose).
- Otras dependencias agregadas: `material-icons-core` (versión del BOM),
  `play-services-code-scanner:16.1.0`, `retrofit` y `converter-kotlinx-serialization` 2.11.0,
  `kotlinx-serialization-json:1.7.3` y `okhttp:4.12.0` (declarado aparte porque Retrofit no lo expone
  al compilar y `ApiCliente` usa `MediaType`). Plugin `kotlin.plugin.serialization` (versión de Kotlin).
- Permisos en el manifest: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` e `INTERNET`;
  además `android:usesCleartextTraffic="true"` (API en `http`, solo para desarrollo).
- Compilar desde la terminal: Java no está en el PATH; usar el JDK de Android Studio
  (`$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`).
