# Arquitectura de StudioApp · Guía técnica

Explica cómo funciona la app por dentro con las clases tal como han quedado en el código. Sirve para revisar el proyecto y preparar la defensa oral: cada apartado termina con lo que hay que saber contar.

---

## 1. Vista general

```
┌──────────────────────────── UI · Jetpack Compose (ui/) ─────────────────────────────┐
│ PanelScreen   DetalleSitioScreen   FormularioSitioScreen   AcercaDeScreen            │
│ componentes: SitioCard · MetricaCard · AppDrawer · StudioTopBar · EstadoVisual · BannerAviso │
└───────────▲──────────────────────────────────────────────────────┬──────────────────┘
            │ estado (StateFlow / mutableStateOf)                  │ eventos
┌───────────┴──────────────────── ViewModel (viewmodel/) ──────────▼──────────────────┐
│ SitiosViewModel        DetalleSitioViewModel        SitioFormViewModel               │
│        └──────────── creados por AppViewModelFactory ─────────────┘                  │
└───────────┬──────────────────────────────────────────────────────────────────────────┘
            ▼
┌───────── SitioRepository (data/repository) ─────────┐   ┌──── data/network ─────────┐
│ sitios: Flow · obtenerPorId · insertar · actualizar │   │ HttpComprobadorSitio      │
│ borrar · registrarComprobacion                      │   │ ConectividadAndroid       │
└───────────┬─────────────────────────────────────────┘   └───────────────────────────┘
            ▼
┌───────── Room (data/local) ─────────────────────────┐
│ SitioEntity ("sitios") 1──N ComprobacionEntity ("comprobaciones") · SitioDao · ComprobacionDao │
│ AppDatabase v2 (Singleton, MIGRACION_1_2) · archivo studioapp.db                          │
└──────────────────────────────────────────────────────┘
```

**Quién crea las dependencias:** `StudioApplication` (registrada en el Manifest) crea con `by lazy` la base de datos, el repositorio, el comprobador HTTP y el monitor de conectividad. `MainActivity` los pasa a `AppViewModelFactory`. No se usa Hilt ni Koin (prohibidos en la actividad).

---

## 2. Capa de datos (Room)

| Clase | Qué es | Detalle clave |
|---|---|---|
| `EstadoSitio` | enum OK / LENTO / CAIDO / DESCONOCIDO | Room lo guarda como texto, sin `TypeConverter` |
| `SitioEntity` | `@Entity(tableName = "sitios")` | PK autogenerada; fechas de caducidad como `epochDay` (se calculan los días al pintar) |
| `SitioDao` | `@Dao` | `observarTodos(): Flow<List<…>>` (no suspend), `obtenerPorId` (suspend), `@Insert`, `@Update`, `@Delete` |
| `ComprobacionEntity` (Sprint 11) | `@Entity(tableName = "comprobaciones")` | Historial: `sitioId` con `@ForeignKey(onDelete = CASCADE)` e `@Index`, `momento`, `estado`, `tiempoMs` |
| `ComprobacionDao` (Sprint 11) | `@Dao` | `insertar`, `contarDesde`, `contarRespondidasDesde` (OK o LENTO), `borrarAnterioresA` |
| `AnalisisEntity` (Sprint 13) | `@Entity(tableName = "analisis")` | Último análisis de salud web. `sitioId` es **clave primaria y foránea** (relación 1-1, CASCADE). Solo datos medidos: stack, hosting, título, descripción, og:image, schema, robots, sitemap, cabeceras de seguridad, http→https, idioma, viewport, imágenes y sin `alt` |
| `AnalisisDao` (Sprint 13) | `@Dao` | `guardar` (`@Upsert`: inserta o sustituye), `obtener(sitioId)`, `observarTodos(): Flow` |
| `FaviconEntity` / `FaviconDao` (Sprint 15) | `@Entity(tableName = "favicons")` / `@Dao` | Icono de cada web como PNG de 96 px (`png: ByteArray`), `momento` de la descarga. 1-1 con `sitios` (clave primaria y foránea, CASCADE). Es `class` y no `data class` por el `ByteArray`. DAO: `guardar` (`@Upsert`), `momento(sitioId)`, `observarTodos(): Flow` |
| `AppDatabase` | `@Database`, Singleton | `@Volatile` + `synchronized` con doble comprobación, `applicationContext`. **Versión 4**: `MIGRACION_1_2` (Sprint 11, tabla `comprobaciones` e índice), `MIGRACION_2_3` (Sprint 13, tabla `analisis`) y `MIGRACION_3_4` (Sprint 15, tabla `favicons`); esquemas exportados en `app/schemas/` (1 a 4.json) |
| `DatosEjemplo` | `RoomDatabase.Callback` | `onCreate` inserta los 6 dominios propios del autor con `ContentValues`, sin métricas (solo la primera vez). Hasta el Sprint 13 eran los 5 sitios de los mockups |
| `SitioRepository` | Única puerta a los datos | Además del CRUD, `registrarComprobacion(id, resultado)`: en **una transacción** relee el sitio, inserta la comprobación en el historial, purga lo de más de 30 días, recalcula `uptime30d` y guarda la caducidad SSL leída. `contarComprobaciones` para el Detalle. **Sprint 15:** `favicons` (`Flow<Map<Int, ByteArray>>`), `necesitaFavicon` (no tiene o tiene más de 7 días) y `guardarFavicon` (en transacción, no guarda si el sitio se borró) |

**Para la defensa:**
- KSP genera en compilación `SitioDao_Impl` y `AppDatabase_Impl` (se ven en `app/build/generated/ksp`). Room valida el SQL de `@Query` al compilar.
- `Flow` + Room: tras cualquier `INSERT/UPDATE/DELETE` en `sitios`, Room vuelve a ejecutar la consulta y el Flow emite la lista nueva. Por eso nadie recarga a mano.
- Singleton: abrir la BD es caro y dos instancias podrían pisarse.
- **Migración 3→4 (Sprint 15):** solo `CREATE TABLE favicons` (copia del `createSql` de `4.json`). `MigracionTest` prueba 3→4 y la cadena completa 1→2→3→4.
- **Migración 2→3 (Sprint 13):** solo `CREATE TABLE analisis` (copia del `createSql` de `3.json`). No necesita índice: la clave foránea es la clave primaria. `MigracionTest` prueba 2→3 y la cadena 1→2→3 (un usuario que se saltó una versión).
- **Migración (Sprint 11):** al subir `version` de 1 a 2, Room ve que la BD instalada es la 1 y ejecuta `MIGRACION_1_2` una sola vez. Sin ella la app fallaría al abrir la BD; con `fallbackToDestructiveMigration` se perderían los sitios. `MigracionTest` lo comprueba con `MigrationTestHelper` y los JSON de `app/schemas/`.
- **Transacción:** `StudioApplication` pasa al repositorio `{ bloque -> database.withTransaction { bloque() } }`. En los tests unitarios la transacción solo ejecuta el bloque, así el repositorio no depende de `AppDatabase`.

---

## 3. Capa de red

| Clase | Qué hace |
|---|---|
| `ComprobadorSitio` (interfaz) / `HttpComprobadorSitio` | GET con `HttpURLConnection` dentro de `withContext(Dispatchers.IO)`; mide los ms y clasifica: 5xx o sin respuesta → CAÍDO, > 1 s → LENTO, resto → OK. **Sprint 11:** si es `HttpsURLConnection`, lee `serverCertificates[0].notAfter` (caducidad SSL) sin hacer otra petición. **Sprint 13:** `analizar(url)` es otra petición, aparte de la medición: HTML (máx. 1,5 MB) + `robots.txt` + sitemap (el que anuncie `robots.txt` o `/sitemap.xml`) + `HEAD` a `http://` por **`Socket`** (Android bloquea el *cleartext* en `HttpURLConnection` y no se quiere abrir para toda la app) |
| `AnalizadorWeb` / `SaludWeb` (Sprint 13) | Lógica pura (sin Android). `AnalizadorWeb`: cabeceras + HTML → `AnalisisEntity`, con huellas de framework y hosting y expresiones regulares. `SaludWeb`: puntos (SEO 45, Seguridad 35, Accesibilidad 20) y lista de `Problema`; lo no comprobado (`null`) ni suma ni es problema |
| `Favicons` / `RasterizadorIcono` (Sprint 15) | `Favicons` (lógica pura, con tests): lee los `<link rel="icon">` y `apple-touch-icon` del HTML y los ordena (PNG ≥ 96 px → SVG → PNG pequeños → .ico → `/favicon.ico`). `RasterizadorIcono` (Android): convierte el icono a PNG de 96×96 con `BitmapFactory` o, si es SVG, con la librería AndroidSVG. `HttpComprobadorSitio.favicon(url)` prueba hasta 4 candidatos y devuelve el primero válido |
| `Arreglos` (Sprint 16) | Lógica pura (con tests). `cabeceras(analisis)` devuelve un `Arreglo` (formato, código, cabeceras, `faltaCsp`) con las cabeceras seguras que faltan, o null. Formato según `analisis.hosting`: Vercel → `vercel.json`, Netlify → `_headers`, otro → lista. CSP nunca se genera. La pantalla lo muestra en `ArregloDialog` y lo copia con `LocalClipboard` |
| `Conectividad` (interfaz) / `ConectividadAndroid` | `callbackFlow` sobre `ConnectivityManager.registerDefaultNetworkCallback`; emite `true/false` y `awaitClose` da de baja el callback |

Son interfaces para poder usar dobles en los tests (`FakeComprobador`, `FakeConectividad`).

---

## 4. Capa de lógica (ViewModels)

### `SitiosViewModel` — Panel
```kotlin
val uiState: StateFlow<PanelUiState> =
    combine(repository.sitios, busqueda, soloCaidos, hayConexion, comprobando) { … PanelUiState(…) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PanelUiState())
```
- Combina 5 flujos: la lista de Room, los dos filtros, la red y "comprobando".
- Calcula los contadores (`sitiosOk`, `sitiosCaidos`, `avisosCaducidad`), la última comprobación y, desde el Sprint 12, el resumen 2×2: `uptimeMedio`, `respuestaMediaMs`, `tiemposMs` (una barra por sitio) y `sslMasProximoDias`. La pantalla solo los pinta.
- Eventos: `onBusquedaChange`, `onSoloCaidosChange`, `alternarMonitorizado`, `alternarFavorito`, `borrar`, `comprobarTodos`.
- `comprobarTodos()`: si no hay red no hace nada; si la hay, `async` por cada sitio **monitorizado** + `awaitAll()`.

### `DetalleSitioViewModel` — Detalle (patrón de la fase 7)
```kotlin
sealed interface DetalleUiState {
    data object Cargando : DetalleUiState
    data class Exito(
        val sitio: SitioEntity, val comprobando: Boolean = false, val comprobaciones: Int = 0,
        val periodo: Periodo = Periodo.DIA,                          // Sprint 12: 24 h · 7 días · 30 días
        val historial: List<ComprobacionEntity> = emptyList(),       // gráfica
        val resumen: ResumenTiempos? = null                          // media, mín., máx.
    ) : DetalleUiState
    data class Error(@param:StringRes val mensaje: Int) : DetalleUiState
}
```
- `cargarDetalle(id)`: `Cargando` → `withContext(Dispatchers.IO) { repository.obtenerPorId(id) }` → `Exito` o `Error(R.string…)`.
- `reintentarComprobacion()`: `Exito(comprobando = true)` → petición → `registrarComprobacion` → `Exito(actualizado)`.
- El dispatcher entra por el constructor (por defecto `Dispatchers.IO`) para poder probarlo.

### `SitioFormViewModel` + `SitioFormState` — Formulario (fase 2)
- Estado con `mutableStateOf` (la UT2 admite `StateFlow` o `mutableStateOf`; el proyecto usa los dos).
- `SitioFormState.esValido` = nombre no vacío + URL `https://` con dominio + fechas vacías o `AAAA-MM-DD` válidas.
- `guardar()`: INSERT si `id == 0`; UPDATE si es edición, conservando estado, ms, uptime y última comprobación.
- `cargarParaEditar(id)` solo carga una vez, para no perder lo escrito al rotar.

### `AppViewModelFactory`
```kotlin
class AppViewModelFactory(repository, comprobador, conectividad) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(SitiosViewModel::class.java) -> SitiosViewModel(repository, comprobador, conectividad)
        …
        else -> throw IllegalArgumentException("ViewModel desconocido: …")
    } as T
}
```
**Para la defensa:** `viewModel(factory = factory)` busca primero en el `ViewModelStore` del destino de navegación. Si el ViewModel ya existe lo devuelve (así sobrevive a la rotación); si no, llama a `create()`. Hace falta porque los ViewModels tienen parámetros en el constructor.

---

## 5. Navegación

```kotlin
sealed class Ruta(val path: String) {
    data object Panel : Ruta("panel")
    data object NuevoSitio : Ruta("nuevo_sitio")
    data object AcercaDe : Ruta("acerca_de")
    data object Detalle : Ruta("detalle/{sitioId}") { fun crearRuta(sitioId: Int) = "detalle/$sitioId" }
    data object Editar  : Ruta("editar/{sitioId}")  { fun crearRuta(sitioId: Int) = "editar/$sitioId" }
    data object VistaPrevia : Ruta("vista_previa/{sitioId}") { fun crearRuta(sitioId: Int) = "vista_previa/$sitioId" }  // Sprint 12
}
```

**Cómo viaja el `id` (pulsar la tarjeta del sitio 3):**
1. `SitioCard.onClick` → `onSitioClick(3)` → `navController.navigate(Ruta.Detalle.crearRuta(3))` → `"detalle/3"`.
2. `AppNavHost` tiene `composable(Ruta.Detalle.path, arguments = listOf(navArgument("sitioId") { type = NavType.IntType }))`.
3. Navigation encaja el patrón, convierte `"3"` a `Int` y lo guarda en `backStackEntry.arguments`.
4. `getInt("sitioId")` → `DetalleSitioScreen(sitioId = 3, …)` → `LaunchedEffect(3) { viewModel.cargarDetalle(3) }`.

**Drawer:** `ModalNavigationDrawer` + `rememberDrawerState`; `open()` y `close()` son `suspend` y se lanzan con `rememberCoroutineScope()`. Desde el Drawer: `popUpTo(panel)` + `launchSingleTop`. El gesto se desactiva en Detalle y Editar.

---

## 6. Flujos completos

### Marcar "Monitorizado" (UPDATE reactivo)
`Checkbox` → `viewModel.alternarMonitorizado(sitio)` → `viewModelScope.launch { repository.actualizar(sitio.copy(monitorizado = !…)) }` → Room `UPDATE` → `Flow` emite → `stateIn` → `collectAsStateWithLifecycle()` → recomposición.

### Alta de un sitio
FAB o Drawer → `nuevo_sitio` → cada tecla llama a `onNombreChange…` → `formState` cambia → el botón se habilita cuando `esValido` → `guardar()` → `INSERT` → `guardado = true` → `LaunchedEffect(guardado)` → `popBackStack()` → el Panel ya muestra el sitio (el Flow emitió).

### Comprobar ahora (↻)
`comprobarTodos()` → sin red: nada → con red: `comprobando = true` → por cada monitorizado `async { comprobador.comprobar(url) }` (IO, devuelve estado, ms y caducidad SSL) → `registrarComprobacion` (transacción: INSERT en `comprobaciones` + DELETE de lo antiguo + COUNT + UPDATE del sitio con uptime y SSL) → `awaitAll()`. **Fase 2 (Sprint 13):** por cada sitio `async { comprobador.analizar(url) }` → `guardarAnalisis` (transacción + `@Upsert`) → `awaitAll()` → `comprobando = false`. Va después para que la descarga de los HTML no infle los ms. Cada UPDATE repinta su tarjeta y el `Flow` de `analisis` repinta la ficha "Salud web media".

### Sin conexión
`ConnectivityManager` → `onLost` → `trySend(false)` → `hayConexion` → `PanelUiState.hayConexion = false` → banner ámbar y ↻ desactivado. Los datos siguen viéndose porque vienen de Room.

---

## 7. Interfaz y recursos
- **Todos los textos** en `res/values/strings.xml` (`tools:locale="es"`), con parámetros (`%1$s`, `%1$d`) y `plurals` (`one`/`many`/`other`). Los `contentDescription` también.
- **Tema (Sprint 12):** paleta salvia clara y oscura en `ui/theme/Color.kt`, con contrastes WCAG ≥ 4,5:1 calculados. Los colores de estado (OK, lento, caído, sin comprobar) son semánticos y Material 3 no los trae, así que van en un `CompositionLocal` (`LocalColoresEstado`, leído con `StudioTema.estados.ok.texto`) con una versión clara y otra oscura. Formas en `Shapes` (tarjetas de 20 dp). Tipografía Outfit (títulos y cifras) y Work Sans (texto), **fuentes variables** en `res/font` con `FontVariation`. Ningún color ni tamaño de texto fijo fuera del tema.
- **Gráficos (Sprint 12):** `ui/components/Graficos.kt` dibuja con `Canvas`, sin librerías: el arco del uptime, el anillo del SSL, las barras de ms y la gráfica de área del historial. Son decorativos para TalkBack, porque el mismo dato aparece siempre como texto; la gráfica lleva además una `contentDescription` con el número de comprobaciones y el rango de ms.
- **Vista previa del hero (Sprint 12):** `WebHero` envuelve un `WebView` del sistema con `AndroidView`, con JavaScript activado porque las webs son React/Next y solo carga URLs que ha dado de alta el usuario. El `WebView` se crea **después del primer frame**, con `LayoutParams` **`MATCH_PARENT`** (con `WRAP_CONTENT`, `vh`/`dvh` valen 0 y las webs pierden el hero), y se destruye en `onRelease`. Motivo: la primera vez inicializa Chromium en el hilo principal y, como miniatura dentro del Detalle, provocó un ANR (> 5 s) en el emulador.
- **Adaptabilidad:** `weight(1f)`, `verticalScroll`, `imePadding`, cabecera dentro de la `LazyColumn`, rejilla de métricas de 1 o 2 columnas según el ancho (`BoxWithConstraints`, 360 dp).
- **Accesibilidad:** el semáforo siempre lleva texto o `contentDescription` ("Estado: Caída"); filas de Checkbox pulsables enteras (`toggleable`).

---

## 8. Tests

| Archivo | Tipo | Qué demuestra |
|---|---|---|
| `androidTest/…/SitioDaoTest` | Instrumentado (emulador) | CRUD real en Room, orden, reactividad del Flow, persistencia en archivo |
| `androidTest/…/ComprobacionDaoTest` | Instrumentado | Conteos, purga, borrado en cascada, historial por periodo ordenado (Sprint 12) |
| `androidTest/…/MigracionTest` | Instrumentado | Las migraciones 1→2, 2→3, 3→4 y las cadenas 1→2→3 y 1→…→4 conservan los datos y el esquema coincide con `2.json`/`3.json`/`4.json` |
| `androidTest/…/AnalisisDaoTest` (Sprint 13) | Instrumentado | `@Upsert` deja un solo análisis por sitio (1-1); borrado en cascada |
| `test/…/ViewModelsTest` | Unitario | Panel (resumen, filtros, reactividad), Detalle (Éxito/Error), Formulario (validar, insertar, editar), Factory |
| `test/…/ComprobacionTest` | Unitario | Clasificación HTTP, `registrarComprobacion`, solo monitorizados, sin red, caducidad SSL, cálculo y purga del uptime |
| `test/…/SaludWebTest` (Sprint 13) | Unitario | Analizador con HTML como el de las webs reales (stack, SEO, cabeceras, `alt`), validación de robots/sitemap sin engaños de SPA, sitemap desde robots, respuesta HTTP cruda, puntuación y problemas |
| `test/…/ArreglosTest` (Sprint 16) | Unitario | Arreglo de cabeceras con los casos reales (solo HSTS, las seis, solo falta la CSP), formatos Vercel, Netlify y lista, sin repetir las que ya tiene |
| `test/…/FaviconsTest` (Sprint 15) | Unitario | Elección del favicon con las etiquetas reales de las 6 webs del autor, rutas relativas (también sin `/` final), descarte de `mask-icon` y `data:`, detección de SVG |
| `test/…/HistorialTest` (Sprint 12) | Unitario | `ResumenTiempos` (media, mín., máx., sin datos), historial por ventana, `cambiarPeriodo` (y se conserva al recargar), resumen del Panel |
| `test/…/SitioFormStateTest` | Unitario | Reglas de validación y conversión formulario ↔ entidad |
| `test/…/FormatosTest` | Unitario | Días hasta caducidad, umbral de 30 días, formatos de hora |

Dobles de prueba: `FakeSitioDao` (lista en memoria con `MutableStateFlow`), `FakeComprobacionDao`, `FakeAnalisisDao`, `FakeFaviconDao`, `FakeComprobador`, `FakeConectividad`, y `MainDispatcherRule` (sustituye `Dispatchers.Main`).
