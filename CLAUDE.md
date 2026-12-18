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
  `NavegacionViewModel` (enum `Pantalla`: LOGIN → CURSOS → ASISTENCIA / HISTORIAL). Las pantallas
  reciben lambdas. A HISTORIAL ("Mis asistencias") se llega con el icono `DateRange` de la barra de
  `CursosScreen` o con "Ver mis asistencias" tras registrar; "atrás" vuelve a CURSOS.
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
- Al ingresar, `LoginViewModel` también llama a `Sesion.guardar(...)` (`red/Sesion.kt`, `object` en
  memoria). Otros ViewModels leen `Sesion.cabeceraAutorizacion` ("Bearer <access_token>").
- `GET my-teaching-classes` (`red/ClasesApi.kt`, token por `@Header("Authorization")`) →
  `List<ClaseDocente>`. `CursosViewModel` lo llama en `init` y lo convierte a `Curso` con
  `logica/Cursos.kt` (`horaCorta` "09:00:00"→"09:00", `diaLegible` "SABADO"→"Sábado").
  Un 401 muestra "Tu sesión venció" (no vuelve solo al login).
- Pendiente: guardar el token de forma persistente, renovarlo con el refresh token cuando venza
  (`expires_in` = 900 s), quizá con un interceptor de OkHttp, y volver al login ante un 401.

## Asistencia por QR
- El QR contiene SOLO el código de la unidad de desarrollo, p. ej. `0001` (Montería).
  `logica/Asistencia.kt` → `codigoUnidadDesdeQr` (solo dígitos, `String` para conservar ceros).
  Reemplaza el formato JSON anterior.
- Flujo en `AsistenciaScreen`: al ABRIR la pantalla se pide el GPS (`LaunchedEffect(Unit)`) y se
  muestra el mapa OpenStreetMap (`ui/componentes/MapaUbicacion.kt`, osmdroid en `AndroidView`);
  antes de tener ubicación se ve un recuadro gris de 250 dp. El QR es independiente: solo llena el código.
  Si el QR no es válido, el error muestra el texto leído. Luego → Registrar.
- osmdroid guarda su caché en `cacheDir/osmdroid` (no en `/sdcard/osmdroid`, que Android 10+ no deja escribir).
- `POST attendances` (plural; `red/AsistenciaApi.kt`, Bearer + `@Body` JSON `AsistenciaPeticion`):
  `{"unit_code":"0001","latitude":8.789333,"longitude":-75.858187,"accuracy":12}`.
  `accuracy` se envía redondeado a entero. De la respuesta solo se usa `message` (`data` como `JsonElement`).
- `GET attendances/me` (`AsistenciaApi.misAsistencias`, Bearer) → `List<RegistroAsistencia>`
  (unit_code/name, clock_in ISO sin zona, accuracy, distance_m, in_range) + `meta {total, limit, offset}`
  (campo opcional `meta` en `ApiRespuesta`). La API devuelve 10 por defecto: se muestra "Mostrando X de Y".
  `HistorialViewModel.cargar()` se llama con `LaunchedEffect(Unit)` cada vez que se abre `HistorialScreen`.
  `logica/HistorialAsistencia.kt` formatea fecha ("Mié 16/12/2026 · 10:59") y distancia ("230 m", "1,2 km").
- Pendiente: curso actual por día/hora y "Cargar más" (paginación con `offset`) en Mis asistencias.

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
  `osmdroid-android:6.1.20` (mapa OpenStreetMap, sin clave de API).
- Permisos en el manifest: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `INTERNET` y
  `ACCESS_NETWORK_STATE` (osmdroid);
  además `android:usesCleartextTraffic="true"` (API en `http`, solo para desarrollo).
- Compilar desde la terminal: Java no está en el PATH; usar el JDK de Android Studio
  (`$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`).
