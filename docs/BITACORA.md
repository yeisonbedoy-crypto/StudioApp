# Bitácora de desarrollo · StudioApp

Diario técnico del proyecto: qué se hizo en cada sprint, qué decisiones se tomaron y por qué, qué problemas aparecieron y cómo se comprobó que funcionaba.
El plan general está en [CONTEXTO_PROYECTO.md](CONTEXTO_PROYECTO.md) (§15).

**Desarrollo:** Yeison Bedoya (único desarrollador) con Claude (Claude Code) como asistente. Ver [AI_LOG.md](AI_LOG.md).

---

## Sprint 0 · Preparación del proyecto

**Fecha:** 2026-11-28 · **Rama:** `sprint/0-preparacion` · **Criterio de la rúbrica:** 5 (entrega y organización)

### Objetivo
Dejar un proyecto Android con Jetpack Compose que compile, con todas las dependencias de la UT2, los permisos de la UT1 y el control de versiones preparado.

### Qué se hizo
| Paso | Resultado | Commit |
|---|---|---|
| Repositorio Git con `main` + rama de sprint | Historial limpio desde el principio | `chore: inicializar repositorio de StudioApp` |
| Proyecto Compose `com.yeison.studioapp`, minSdk 26, target/compileSdk 37 | Compila (`BUILD SUCCESSFUL`) | `chore: crear proyecto Compose con minSdk 26 y .gitignore` |
| Tema Material 3 con la paleta de los mockups | `ui/theme/Color.kt`, `Theme.kt`, `Type.kt` | (mismo commit) |
| Icono adaptativo propio (lista con semáforo) | `mipmap-anydpi/ic_launcher.xml` | (mismo commit) |
| Navigation Compose, ViewModel Compose, Room + KSP, iconos | Compila | `chore(deps): añadir Navigation Compose, ViewModel y Room con KSP` |
| Permisos `INTERNET` y `ACCESS_NETWORK_STATE` | Manifest coherente con la UT1 | `chore(manifest): declarar permisos INTERNET y ACCESS_NETWORK_STATE` |
| Documentación: README, bitácora, AI Log y documento maestro | `docs/` | `docs: documentar el Sprint 0` |

### Versiones fijadas
| Componente | Versión | Motivo |
|---|---|---|
| Android Gradle Plugin | 9.4.1 | La del Android Studio instalado (igual que los proyectos de clase) |
| Gradle | 9.6.0 | Wrapper de los proyectos de clase |
| Kotlin / plugin Compose | 2.2.10 | La de la plantilla de la fase 1 |
| Compose BOM | 2026.02.01 | La de la plantilla de la fase 1 |
| Navigation Compose | 2.10.2 | Ya estaba en la caché de Gradle del equipo (usada en clase) |
| Lifecycle (ViewModel / runtime-compose) | 2.11.0 | Ídem |
| Room | 2.8.5 | Ídem |
| KSP | **2.3.14** | Ver problema 2 |
| minSdk / targetSdk / compileSdk | 26 / 37 / 37 | UT1: Android 8.0+; target el más reciente instalado |

### Decisiones
- **Nombre definitivo: StudioApp** (en la UT1 era "yeiStuido"). Paquete `com.yeison.studioapp`.
- **Sin "dynamic color":** en Android 12+ Material 3 puede tomar los colores del fondo de pantalla; lo desactivamos para que la app se vea igual que en los mockups en todos los dispositivos.
- **Permisos mínimos:** solo los que el MVP va a usar. `POST_NOTIFICATIONS` queda comentado hasta que se implemente el mockup 03.
- **Una rama por sprint** y fusión en `main` con `--no-ff`, para que el historial muestre cada sprint como un bloque.
- Se dejan las carpetas `data/`, `viewmodel/` y `navigation/` para los sprints que las crean (Git no guarda carpetas vacías).

### Problemas y soluciones
1. **`Unsupported escape sequence` en `settings.gradle.kts`.** Al generar el archivo se perdió una barra del regex (`"com\.android.*"`). En Kotlin hay que escapar la barra: `"com\\.android.*"`.
2. **`Using kotlin.sourceSets DSL … is not allowed with built-in Kotlin`.** AGP 9 trae Kotlin integrado y KSP 2.2.10-2.0.2 todavía usaba la forma antigua de registrar el código generado. **Solución:** KSP 2.3.14, que es independiente de la versión de Kotlin y compatible con AGP 9. *Aprendizaje: KSP es la herramienta que genera el código de Room; si falla, Room no funciona.*
3. **Aviso `android.overridePathCheck=true is experimental`.** La ruta del proyecto tiene caracteres no ASCII (`2º-año`, `Aplicación`). Es solo un aviso; se mantiene la opción porque sin ella AGP no compila en esta ruta.
4. **La instalación por terminal fallaba o se quedaba colgada.** Hubo dos causas: (a) Git Bash convierte las rutas que empiezan por `/` (`/data/local/tmp`) en rutas de Windows; se soluciona con `MSYS_NO_PATHCONV=1`. (b) El emulador API 37 recién arrancado iba saturado por los servicios de Google (carga media ~30) y su `system_server` llegó a reiniciarse. Los logs confirman que **ningún error vino de StudioApp**. Para las pruebas diarias es más cómodo lanzar la app con el botón ▶ de Android Studio.

### Verificación
- [x] `gradlew assembleDebug` → **BUILD SUCCESSFUL** después de cada commit.
- [x] APK instalada y abierta en el emulador `Pixel_9` (API 37) sin cierres → captura `docs/capturas/sprint0_api37_inicio.png`.
- [x] `.gitignore` excluye `build/`, `.gradle/`, `.idea/`, `local.properties`.

### Pendiente para sprints posteriores
- Instalar imágenes de sistema **API 26** y **API 33** desde *Android Studio > SDK Manager > SDK Platforms* y crear los AVD del plan de pruebas (§16 del documento maestro). Ahora solo hay imagen API 37.
- ~~Crear el repositorio remoto~~ ✅ Enlazado a GitHub: https://github.com/yeisonbedoy-crypto/StudioApp (se suben `main` y cada rama de sprint).

### Cómo explicarlo en la defensa
- *¿Por qué minSdk 26?* Por el análisis de la UT1 (Android 8.0+). Además permite usar `java.time` para las fechas de caducidad sin librerías extra.
- *¿Qué es KSP?* Un procesador que, al compilar, lee las anotaciones `@Dao`/`@Database` y genera las clases que las implementan (`SitioDao_Impl`).
- *¿Qué hace el BOM de Compose?* Fija versiones compatibles entre sí para todas las librerías de Compose, así no hay que poner versión a cada una.

---

## Sprint 1 · Capa de datos con Room

**Fecha:** 2026-11-28 · **Rama:** `sprint/1-datos` · **Criterio de la rúbrica:** 1 (Persistencia con Room, 25 %)

### Objetivo
Tener la persistencia local completa (Entity, DAO, Database Singleton y Repositorio) y el contenedor de dependencias, listos para que los ViewModels del Sprint 2 los usen.

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| Modelo de datos | `data/local/EstadoSitio.kt`, `data/local/SitioEntity.kt` | `feat(data): crear SitioEntity y enum EstadoSitio` |
| DAO con CRUD + Flow | `data/local/SitioDao.kt` | `feat(data): crear SitioDao con CRUD y consulta reactiva Flow` |
| Base de datos Singleton + Repositorio | `data/local/AppDatabase.kt`, `data/repository/SitioRepository.kt` | `feat(data): crear AppDatabase Singleton y SitioRepository` |
| Contenedor de dependencias | `StudioApplication.kt` + `android:name` en el Manifest | `feat(app): añadir StudioApplication como contenedor de dependencias` |
| Datos de ejemplo de los mockups | `data/local/DatosEjemplo.kt` | `feat(data): precargar los sitios de ejemplo de los mockups` |
| Pruebas instrumentadas | `androidTest/.../data/SitioDaoTest.kt` | `test(data): añadir pruebas instrumentadas del DAO y de persistencia` |

### Modelo de datos (tabla `sitios`)
| Columna | Tipo | Origen en los mockups |
|---|---|---|
| `id` | INTEGER PK autogenerada | Viajará en la ruta `detalle/{sitioId}` |
| `nombre`, `url`, `cliente` | TEXT | Mockup 01 |
| `estado` | TEXT (enum `OK/LENTO/CAIDO/DESCONOCIDO`) | Semáforo (01), etiqueta "Caída" (02) |
| `tiempoRespuestaMs` | INTEGER nulable | "184 ms" (01) |
| `uptime30d` | REAL nulable | "Uptime 30 días 98.7 %" (02) |
| `sslCaducaEpochDay`, `dominioCaducaEpochDay` | INTEGER nulable | "SSL caduca 9 días", "Dominio caduca 240 días" (02) |
| `ultimoDeploy` | TEXT | "Último deploy v1.4.2" (02) |
| `ultimaComprobacion` | INTEGER nulable (ms) | "Última comprobación 09:25" (05) |
| `monitorizado` | INTEGER 0/1 | **Checkbox** del formulario y la tarjeta |
| `favorito` | INTEGER 0/1 | Icono corazón (fase 3) |

### Decisiones
- **Fechas en vez de "días restantes"**: los días cambian solos cada día; la fecha no. Se calcularán al pintar con `java.time`, disponible porque minSdk = 26.
- **Enum guardado como texto**: Room lo hace automáticamente. No se deben renombrar los valores una vez haya datos.
- **`Flow` sin `suspend`** en `observarTodos()`, y el resto `suspend`: Room ejecuta todo fuera del hilo principal.
- **Repositorio** aunque solo haya una fuente de datos: aísla a los ViewModels de Room y deja preparada una futura API remota.
- **`StudioApplication` con `by lazy`**: inyección de dependencias manual (Hilt y Koin están prohibidos). La BD no se abre hasta que alguien la usa.
- **Datos de ejemplo** con `RoomDatabase.Callback.onCreate` y `ContentValues` (lo mismo que en la fase 5). Se cargan solo al crear la BD, para que la app arranque con los mismos sitios que los mockups y las capturas comparativas coincidan.

### Problemas y soluciones
1. **El emulador API 37 no aguanta las pruebas.** Durante `connectedDebugAndroidTest` el emulador `Medium_Phone` (imagen con Play Store, API 37) se desconectó a mitad. Gradle terminó con "BUILD SUCCESSFUL" pero **sin resultados de tests**, así que la prueba no cuenta como hecha. Decisión: dejar de lanzar emuladores desde la terminal. Los tests y la app se ejecutan desde Android Studio, en los AVD de API 26 y API 33 (imágenes *Google APIs*, más ligeras).
2. **No había AVD de API 26 ni API 33** (solo las imágenes de sistema). Como no está instalado `avdmanager` (cmdline-tools), se crearon a mano copiando la configuración de un AVD existente: `~/.android/avd/Pixel_API33.ini` + `Pixel_API33.avd/config.ini` (Pixel 7, 1080×2400, 420 dpi, imagen `android-33/google_apis/x86_64`) y `Pixel_Small_API26` (Pixel 4a, 1080×2340, 440 dpi, imagen `android-26/google_apis/x86_64`). Aparecen en el Device Manager de Android Studio como cualquier otro.
3. **Con la imagen API 33 *Google APIs* el emulador arranca en ~1 min con carga ~5**, frente a la carga ~30 de la de API 37 con Play Store. Con el permiso del autor, desde ahora las pruebas se lanzan en este AVD.
4. **La terminal se comía las barras invertidas** (`\\` → `\`) incluso dentro de un heredoc. Era la causa del fallo de `settings.gradle.kts` del Sprint 0 y también estropeó los primeros `.ini` de los AVD. Solución: los archivos con rutas de Windows se generan con un script Python guardado en un archivo.

### Verificación
- [x] `compileDebugKotlin` y `assembleDebug` → BUILD SUCCESSFUL en cada commit.
- [x] KSP genera `AppDatabase_Impl.kt` y `SitioDao_Impl.kt` (`app/build/generated/ksp/`): las consultas SQL se validaron al compilar.
- [x] `assembleDebugAndroidTest` → los tests compilan.
- [x] **`SitioDaoTest` en el AVD `Pixel_API33` (Android 13): 7 tests, 0 fallos, 100 %** (`gradlew connectedDebugAndroidTest`).

![Informe de tests del Sprint 1](capturas/tests/sprint1_SitioDaoTest_api33.png)

| Test | Qué demuestra | Resultado |
|---|---|---|
| `insertar_asignaIdYSePuedeLeerPorId` | CREATE + READ por id; valores por defecto | ✅ |
| `obtenerPorId_inexistente_devuelveNull` | Un id que no existe no lanza error | ✅ |
| `observarTodos_ordenaFavoritosPrimeroYLuegoPorNombre` | La consulta `ORDER BY favorito DESC, nombre COLLATE NOCASE` | ✅ |
| `actualizar_cambiaElCheckboxMonitorizado` | UPDATE del Checkbox; el enum se guarda y se recupera | ✅ |
| `borrar_eliminaElSitio` | DELETE | ✅ |
| `flow_emiteListaNuevaTrasCadaEscritura` | Reactividad: el Flow refleja cada escritura | ✅ |
| `persistencia_losDatosSiguenTrasCerrarYReabrirLaBaseDeDatos` | **Persistencia real en archivo** tras cerrar y reabrir | ✅ |

### Cómo explicarlo en la defensa
- *¿Cómo opera tu @Dao?* Es una interfaz con anotaciones. KSP genera en compilación `SitioDao_Impl` con el SQL real. `@Insert/@Update/@Delete` trabajan por clave primaria. `@Query` es SQL que Room valida al compilar. Las funciones `suspend` no bloquean el hilo principal. La que devuelve `Flow` vuelve a emitir cada vez que cambia la tabla.
- *¿Por qué Singleton?* Abrir la BD es caro y dos instancias podrían pisarse. `@Volatile` hace que todos los hilos vean el valor actualizado; `synchronized` con doble comprobación garantiza que solo se cree una.
- *¿Cómo demuestras que persiste?* El test `persistencia_losDatosSiguenTrasCerrarYReabrirLaBaseDeDatos` cierra y reabre la BD en archivo. Además, a mano: cerrar la app desde Recientes y volver a abrirla (Sprint 4 en adelante, cuando haya lista).


---

## Sprint 2 · ViewModels y Factory

**Fecha:** 2026-11-28 · **Rama:** `sprint/2-viewmodels` · **Criterio de la rúbrica:** 2 (Arquitectura MVVM y Factory, 25 %)

### Objetivo
Crear la capa de lógica: un ViewModel por pantalla, con estado observable y corrutinas, y una `ViewModelProvider.Factory` propia que les inyecte el repositorio.

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| ViewModel del Panel | `viewmodel/SitiosViewModel.kt` (+ `PanelUiState`) | `feat(viewmodel): crear SitiosViewModel con stateIn` |
| ViewModel del Detalle | `viewmodel/DetalleSitioViewModel.kt` (+ `DetalleUiState`) | `feat(viewmodel): crear DetalleSitioViewModel y DetalleUiState` |
| ViewModel del Formulario | `viewmodel/SitioFormState.kt`, `viewmodel/SitioFormViewModel.kt` | `feat(viewmodel): crear SitioFormViewModel con validación` |
| Factory | `viewmodel/AppViewModelFactory.kt` | `feat(viewmodel): añadir AppViewModelFactory` |
| Tests unitarios | `test/.../FakeSitioDao.kt`, `MainDispatcherRule.kt`, `SitioFormStateTest.kt`, `ViewModelsTest.kt` | `test(viewmodel): añadir tests unitarios de ViewModels, formulario y Factory` |

### Diseño de cada ViewModel
| ViewModel | Estado que expone | Tipo de estado | Eventos que recibe |
|---|---|---|---|
| `SitiosViewModel` | `PanelUiState` (lista filtrada, búsqueda, "solo caídos", resumen OK/total, última comprobación) | `StateFlow` creado con `combine(...).stateIn(WhileSubscribed(5000))` | `onBusquedaChange`, `onSoloCaidosChange`, `alternarMonitorizado`, `alternarFavorito`, `borrar` |
| `DetalleSitioViewModel` | `DetalleUiState` = `Cargando` / `Exito(sitio)` / `Error(@StringRes)` | `MutableStateFlow` privado + `StateFlow` público | `cargarDetalle(id)` con `withContext(Dispatchers.IO)` |
| `SitioFormViewModel` | `SitioFormState` + `guardado` | `mutableStateOf` (estado de Compose) | `cargarParaEditar(id)`, `on...Change` por campo, `guardar()` |

### Decisiones
- **Las dos formas de estado observable:** `StateFlow` en Panel y Detalle, `mutableStateOf` en el Formulario. La UT2 admite ambas; así el proyecto demuestra las dos y se puede explicar cuándo conviene cada una.
- **Filtro en el ViewModel, no en SQL:** la búsqueda se combina con el Flow de Room (`combine`). Con pocos sitios es más simple y se puede probar sin base de datos.
- **`Error` guarda un `@StringRes Int`** y no un texto, para respetar la prohibición de textos escritos en el código.
- **El dispatcher de IO entra por el constructor** (`ioDispatcher = Dispatchers.IO` por defecto), así los tests lo sustituyen. La Factory usa el valor por defecto.
- **Validación en `SitioFormState`**, no en la pantalla: URL `https://` con dominio, fechas `AAAA-MM-DD` válidas u omitidas, nombre no vacío.
- **Edición sin pisar datos de monitorización:** al guardar una edición se conservan `estado`, `tiempoRespuestaMs`, `uptime30d` y `ultimaComprobacion`.
- **`cargarParaEditar` solo carga una vez**, para que al rotar la pantalla no se pierda lo que el usuario ya había cambiado.
- **Una sola Factory** para los tres ViewModels (con `isAssignableFrom`), en vez de una por ViewModel.

### Problemas y soluciones
1. **Gradle cogió un JRE sin `jlink`.** Tras recargarse el proyecto en el IDE, el daemon de Gradle se lanzó con el JRE de la extensión de Java de VS Code, que no incluye `jlink`, y AGP no pudo preparar el JDK de Android. **Solución:** en la terminal, indicar a Gradle que use solo el JDK de Android Studio (`-Porg.gradle.java.installations.paths=C:/Program Files/Android/Android Studio/jbr` y `auto-detect=false`). No se cambia ningún archivo del proyecto: en Android Studio no pasa porque usa su propio JBR.
2. **Los tests unitarios dan `ClassNotFoundException` en la ruta del proyecto.** Compilan, pero el proceso de pruebas de Java no encuentra las clases porque la ruta tiene caracteres no ASCII (`2º-año`, `Aplicación`). Forzar UTF-8 en la JVM no lo arregló, y un *junction* tampoco (Gradle resuelve la ruta real). **Comprobación:** con una copia del proyecto en una ruta solo ASCII, los 16 tests pasan. **Mientras tanto** se ejecutan en esa copia temporal. **Solución definitiva (decisión del autor):** mover el proyecto a una ruta sin tildes ni `º`, por ejemplo `E:\PGL\StudioApp`. Es el mismo motivo por el que AGP pide `android.overridePathCheck=true`. Los tests instrumentados (Sprint 1) no se ven afectados porque se ejecutan dentro del emulador.

### Verificación
- [x] `compileDebugKotlin` → BUILD SUCCESSFUL en cada commit.
- [x] **16 tests unitarios, 0 fallos** (en copia con ruta ASCII; ver problema 2):

![Resumen de tests unitarios](capturas/tests/sprint2_unit_tests_resumen.png)

![ViewModelsTest](capturas/tests/sprint2_ViewModelsTest.png)

| Test | Qué demuestra |
|---|---|
| `panel_muestraTodosYCalculaElResumen` | `stateIn` emite la lista de Room y el resumen OK/total (OK y LENTO cuentan como "responden") |
| `panel_filtraPorBusquedaYPorSoloCaidos` | `combine` del Flow con los filtros |
| `panel_checkboxFavoritoYBorrar_actualizanLaListaSinRecargar` | Tras escribir, la lista se actualiza sola (reactividad, sin recarga manual) |
| `detalle_idExistente_terminaEnExito` / `detalle_idInexistente_terminaEnErrorConTextoDeStrings` | Estados de `DetalleUiState` |
| `formulario_invalido_noGuarda` / `formulario_nuevo_inserta` / `formulario_edicion_actualizaYConservaElEstado` | Validación, INSERT y UPDATE |
| `factory_creaCadaViewModelConElRepositorio` / `factory_conViewModelDesconocido_lanzaExcepcion` | La Factory construye cada ViewModel y rechaza los desconocidos |
| `SitioFormStateTest` (6) | Reglas de validación y conversión formulario ↔ entidad |

### Cómo explicarlo en la defensa
- *¿Cómo funciona tu Factory?* Recibe el repositorio en el constructor. `viewModel(factory = …)` busca primero en el `ViewModelStore` del destino; si el ViewModel ya existe lo devuelve (por eso sobrevive a la rotación) y si no, llama a `create()`, que compara la clase con `isAssignableFrom` y construye el ViewModel pasándole el repositorio. Hace falta porque nuestros ViewModels tienen parámetros y Android, por defecto, solo sabe crearlos sin parámetros.
- *¿Qué hace `stateIn` y por qué `WhileSubscribed(5000)`?* Convierte el Flow frío de Room en un `StateFlow` con valor inicial dentro de `viewModelScope`. Mantiene la consulta viva 5 s tras dejar de observarla: una rotación no la relanza, pero si la app pasa a segundo plano se para.
- *¿Por qué `_uiState` privado y `uiState` público?* Solo el ViewModel puede cambiar el estado; la pantalla solo lo lee. Así la UI no puede saltarse la lógica.
- *¿Cómo sabes que la lógica funciona sin la interfaz?* Con los tests unitarios y un DAO falso en memoria. Es una de las ventajas de separar capas.


---

## Sprint 3 · Navegación (sealed class, NavHost y Drawer)

**Fecha:** 2026-11-28 · **Rama:** `sprint/3-navegacion` · **Criterio de la rúbrica:** 3 (Navegación y paso de parámetros, 20 %)

### Objetivo
Conectar todas las pantallas con Navigation Compose: rutas en una `sealed class`, `NavHost` con argumentos, menú lateral `ModalNavigationDrawer` y barra superior con hamburguesa.

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| Rutas | `navigation/Ruta.kt` | `feat(navigation): definir rutas con sealed class Ruta` |
| Drawer, barra superior y "Acerca de" | `ui/components/AppDrawer.kt`, `ui/components/StudioTopBar.kt`, `ui/screens/AcercaDeScreen.kt`, `strings.xml` | `feat(ui): añadir Drawer, barra superior común y pantalla Acerca de` |
| Grafo de navegación | `navigation/AppNavHost.kt`, `MainActivity.kt`, pantallas provisionales | `feat(navigation): añadir NavHost con ModalNavigationDrawer` |

### Mapa de navegación
```
                 ┌──────────── Drawer (hamburguesa o gesto) ────────────┐
                 ▼                         ▼                            ▼
          [panel] (inicio)          [nuevo_sitio]                [acerca_de]
              │ pulsar sitio
              ▼
     [detalle/{sitioId}] ──(lápiz, Sprint 6)──▶ [editar/{sitioId}]
              ▲ volver: popBackStack()                │ volver / guardar
              └───────────────────────────────────────┘
```

| Ruta | Tipo | Argumento | Desde dónde se llega |
|---|---|---|---|
| `panel` | Simple (inicio) | — | Arranque, Drawer |
| `nuevo_sitio` | Simple | — | Drawer (y FAB del Panel en el Sprint 4) |
| `acerca_de` | Simple | — | Drawer |
| `detalle/{sitioId}` | Con parámetro | `sitioId: Int` | Pulsar un sitio del Panel |
| `editar/{sitioId}` | Con parámetro | `sitioId: Int` | Botón editar del Detalle (Sprint 6) |

### Decisiones
- **Drawer en vez de BottomBar:** los mockups no tienen barra inferior y así queda toda la altura para la lista. Es además la opción de la fase 6.
- **Gesto del Drawer desactivado en Detalle y Editar** (`gesturesEnabled`): en esas pantallas se vuelve con la flecha, no hay menú.
- **Desde el Drawer:** `popUpTo(panel)` + `launchSingleTop`. El Panel queda siempre como base de la pila (atrás desde cualquier sección vuelve al Panel) y no se apilan pantallas repetidas.
- **Las pantallas no reciben el `NavController`**, solo lambdas (`onSitioClick`, `onVolver`, `onAbrirMenu`). Así no dependen de la navegación y se pueden previsualizar.
- **Una barra superior común** (`StudioTopBar`): hamburguesa en las pantallas principales y flecha de volver en las secundarias.
- **"Acerca de" completa ya en este sprint:** es la maquetación estática de la fase 1 (avatar circular con `clip(CircleShape)` + `border`), con `verticalScroll` para la rotación.
- **Panel, Detalle y Formulario provisionales:** el Panel ya lee los sitios reales de Room a través de `SitiosViewModel`, y el Detalle muestra el `id` recibido y el nombre cargado con `DetalleSitioViewModel`. Así se comprueba la navegación con parámetros antes de diseñar las pantallas finales.

### Problemas y soluciones
1. **`BuildConfig` no existía.** Desde AGP 8 no se genera por defecto. Se activó con `buildFeatures { buildConfig = true }` para mostrar la versión en "Acerca de".
2. **Automatización de las pruebas en el emulador.** Para capturar evidencias sin intervención se preparó un script (`emu.sh`, fuera del repositorio) que pulsa elementos por su texto con `uiautomator dump` + `adb shell input tap` y guarda capturas con `screencap`.

### Verificación (emulador Pixel_API33, Android 13)
- [x] `assembleDebug` → BUILD SUCCESSFUL; `installDebug` correcto.
- [x] Al primer arranque se crea la BD y aparecen los 5 sitios de ejemplo (callback `onCreate` del Sprint 1).
- [x] Pulsar `blog-agencia.com` abre el detalle con **"id = 3"** y el nombre correcto cargado de Room → el argumento viaja y se recibe bien.
- [x] La flecha de volver regresa al Panel (`popBackStack`).
- [x] La hamburguesa abre el Drawer; el ítem de la pantalla actual aparece resaltado.
- [x] Drawer → "Acerca de" y Drawer → "Añadir sitio" funcionan; el botón atrás del sistema vuelve al Panel.

| Panel (provisional) | Detalle con parámetro | Drawer | Acerca de |
|---|---|---|---|
| ![](capturas/app/sprint3_api33_panel_provisional.png) | ![](capturas/app/sprint3_api33_detalle_parametro.png) | ![](capturas/app/sprint3_api33_drawer.png) | ![](capturas/app/sprint3_api33_acerca_de.png) |

**Pendiente de estilo (Sprint 4):** el Drawer usa los tonos lilas por defecto de Material 3 (`surfaceContainerLow`, `secondaryContainer`). Hay que definirlos en el tema con la paleta de los mockups.

### Cómo explicarlo en la defensa
- *¿Cómo viajan los parámetros en tu sealed class?* `Ruta.Detalle.crearRuta(3)` genera `"detalle/3"`. El `NavHost` tiene el patrón `"detalle/{sitioId}"` con `navArgument("sitioId") { type = NavType.IntType }`, así que extrae el 3, lo convierte a `Int` y lo guarda en los argumentos del `NavBackStackEntry`. La pantalla lo lee con `arguments?.getInt("sitioId")` y `LaunchedEffect(sitioId)` lanza la carga en el ViewModel.
- *¿Por qué el Drawer se abre con `scope.launch`?* `drawerState.open()` y `close()` son funciones `suspend` (animan el menú), así que necesitan una corrutina; `rememberCoroutineScope()` da una ligada a la composición.
- *¿Qué pasa con los ViewModels al navegar?* Cada destino tiene su propio `ViewModelStore`: el ViewModel vive mientras el destino esté en la pila y se destruye al hacer `popBackStack()`.


---

## Sprint 4 · Panel "lista con semáforo" (mockup 01)

**Fecha:** 2026-11-28 · **Rama:** `sprint/4-panel` · **Criterios de la rúbrica:** 1 (CRUD y persistencia) y 4 (Interfaz Compose y fidelidad a la UT1)

### Objetivo
Implementar la pantalla principal fiel al mockup 01, con todas las operaciones de la lista: ver (Flow), actualizar con Checkbox y favorito, borrar, y filtrar.

### Referencia visual
Además del PNG de Figma (de poca resolución), la UT1 incluye la maqueta navegable `yeiStuido_maqueta.html`. Se renderizó con Chrome headless a doble resolución y se recortaron sus pantallas en `docs/capturas/mockups/` (`mockup_01_lista.png` … `mockup_07_tableta.png`). La paleta del tema se ajustó a sus variables CSS.

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| Paleta y tema de la maqueta | `ui/theme/Color.kt`, `Theme.kt` | `style(ui): ajustar la paleta y el tema a la maqueta de la UT1` |
| Contadores de los chips | `util/Formatos.kt`, `viewmodel/SitiosViewModel.kt` | `feat(viewmodel): añadir contadores de caídas y avisos de caducidad al Panel` |
| Pantalla y componentes | `ui/screens/PanelScreen.kt`, `ui/components/SitioCard.kt`, `ui/components/EstadoVisual.kt`, `strings.xml`, `AppNavHost.kt` | `feat(ui): implementar PanelScreen con LazyColumn y SitioCard` |
| Tests | `test/.../util/FormatosTest.kt`, `ViewModelsTest.kt` | `test: añadir FormatosTest y comprobar los contadores del Panel` |

### Elementos del mockup 01 y cómo se implementaron
| Mockup | Implementación |
|---|---|
| "Actualizado hace 3 min" | Máximo de `ultimaComprobacion` → `Formatos.minutosDesde` → plural de `strings.xml` |
| Chips "4 OK · 1 caída · 1 aviso SSL" | `PanelUiState.sitiosOk / sitiosCaidos / avisosCaducidad` (aviso = SSL o dominio a ≤ 30 días). Los chips de caídas y avisos solo aparecen si hay alguno |
| Punto verde/ámbar/rojo | `PuntoEstado`: además del color, anuncia "Estado: Caída" a TalkBack (la información no depende solo del color, como se prometió en la UT1) |
| Subtítulo | Prioridad: caído → "Sin respuesta desde 14:02"; SSL/dominio ≤ 30 días → "SSL caduca en 9 días"; normal → "SSL 210 días · deploy v2.3.0" |
| "184 ms" a la derecha | Negro si OK, ámbar si LENTO, "—" rojo si CAÍDO |
| Tarjetas blancas con borde fino | `Card` + `BorderStroke(outlineVariant)` |

### Añadido respecto al mockup (y por qué)
| Elemento | Motivo |
|---|---|
| Fila con **Checkbox "Monitorizado"**, ♥ y 🗑 en cada tarjeta | La rúbrica pide actualizar con Checkbox y borrar desde la lista. Se separa con un divisor para no recargar la parte superior, que sigue al mockup |
| **Buscador** (`OutlinedTextField`) + **"Solo caídos"** (Checkbox) | UT2 §1.4: formularios para "crear, editar o **filtrar**" registros |
| **FAB "+"** | Acceso directo a "Añadir sitio" |
| **Diálogo de confirmación** al borrar | Evita borrados accidentales |

### Decisiones
- **La cabecera va dentro de la `LazyColumn`** (`item {}`): en horizontal o en pantallas pequeñas todo se desplaza junto y nada se corta.
- **Chips con `horizontalScroll`:** si no caben en pantallas estrechas, se desplazan en vez de partirse.
- **`items(key = { it.id })` + `animateItem()`** (fase 3): Compose identifica cada tarjeta y anima los cambios de orden (por ejemplo, al marcar favorito sube arriba).
- **Fila "Solo caídos" con `Modifier.toggleable`:** se puede pulsar en el texto, no solo en la casilla (área táctil mayor y mejor accesibilidad).
- **`Formatos` en un paquete neutro `util`:** lo usan el ViewModel y la UI, y así el ViewModel no depende del paquete `ui`.
- **El diálogo de borrado guarda su estado en el Composable** (`remember`): es estado de interfaz, no de datos.

### Problemas y soluciones
1. **El filtro "Solo caídos" no respondía al pulsar el texto**, solo la casilla. Detectado en la prueba automática del emulador. Solución: `toggleable` en toda la fila.
2. **El Drawer se veía lila** (tonos por defecto de Material 3). Solución: fijar `surfaceContainer*` y `secondaryContainer` en el tema.
3. **Aviso del compilador** en `@StringRes` de `DetalleUiState.Error`. Solución: `@param:StringRes`.

### Verificación (emulador Pixel_API33)
- [x] `installDebug` correcto; 20 tests unitarios en verde (4 nuevos de `FormatosTest` y los contadores del Panel).
- [x] **Checkbox:** desmarcar "Monitorizado" en `blog-agencia.com` se refleja al momento (UPDATE + Flow).
- [x] **Favorito:** ♥ en `portfolio-luis.dev`, que sube al principio de la lista.
- [x] **Persistencia:** `am force-stop` + reabrir → favorito y Checkbox se mantienen.
- [x] **Buscador:** "agencia" deja solo `blog-agencia.com`.
- [x] **Solo caídos:** deja solo `app-reservas.io`.
- [x] **Borrar:** aparece el diálogo con el nombre del sitio; "Cancelar" no borra nada.
- [x] **Rotación:** en horizontal todo es visible y desplazable.

![Comparativa mockup vs app](capturas/comparativas/panel_mockup_vs_api33.png)

| Checkbox + favorito | Tras forzar cierre y reabrir | Búsqueda | Solo caídos | Diálogo borrar |
|---|---|---|---|---|
| ![](capturas/app/sprint4_api33_checkbox_favorito.png) | ![](capturas/app/sprint4_api33_persistencia_tras_cierre.png) | ![](capturas/app/sprint4_api33_busqueda.png) | ![](capturas/app/sprint4_api33_solo_caidos.png) | ![](capturas/app/sprint4_api33_dialogo_borrar.png) |

![Panel en horizontal](capturas/app/sprint4_api33_panel_horizontal.png)

### ⚠️ Decisión pendiente del autor: barra inferior
La maqueta HTML de la UT1 tiene una **barra inferior "Sitios · Avisos · Ajustes"** que no aparece en el PNG de Figma, y la app usa el menú lateral (Drawer) de la fase 6. La UT2 permite combinar ambos. Opciones:
- **A. Mantener solo el Drawer** (lo que hay ahora; cumple la rúbrica). En el README se justificaría el cambio respecto a la maqueta.
- **B. Añadir también la BottomBar** (Sitios = Panel, Avisos = sitios caídos o con caducidad próxima, Ajustes = Acerca de) y dejar el Drawer para el perfil. Más fiel a la maqueta; cuesta aproximadamente un sprint pequeño.

### Cómo explicarlo en la defensa
- *¿Por qué la lista se actualiza sola al marcar el Checkbox?* El Checkbox llama a `viewModel.alternarMonitorizado(sitio)`, que hace `repository.actualizar(sitio.copy(...))` en `viewModelScope`. Room ejecuta el `UPDATE` e invalida la tabla `sitios`, el `Flow` de `observarTodos()` emite la lista nueva, `stateIn` la publica en el `StateFlow` y `collectAsStateWithLifecycle()` recompone la pantalla.
- *¿Para qué sirve `key` en `items()`?* Para que Compose sepa qué tarjeta es cuál aunque cambie el orden: no recompone toda la lista y no mezcla estados entre tarjetas.
- *¿Dónde se calculan los chips?* En el ViewModel (`PanelUiState`). La pantalla solo los pinta; por eso se pueden probar con tests unitarios.


---

## Sprint 5 · Formulario de alta y edición

**Fecha:** 2026-11-28 · **Rama:** `sprint/5-formulario` · **Criterios de la rúbrica:** 1 (INSERT/UPDATE), 3 (ruta `editar/{sitioId}`) y 4 (`OutlinedTextField`, `Checkbox`)

### Objetivo
Pantalla para crear sitios y editarlos, con validación dinámica (fase 2) y el estado en `SitioFormViewModel`.

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| Formulario completo | `ui/screens/FormularioSitioScreen.kt`, `strings.xml` | `feat(ui): implementar formulario de alta y edición de sitios` |
| Botón editar en el detalle | `ui/screens/DetalleSitioScreen.kt`, `navigation/AppNavHost.kt` | `feat(navigation): navegar a editar/{sitioId} desde el detalle` |

### Estructura del formulario
| Sección | Campos | Validación |
|---|---|---|
| Sitio | Nombre *, URL *, Cliente | Nombre no vacío; URL `https://` con dominio (mensaje en rojo si no) |
| Caducidades | SSL, Dominio (texto o calendario) | Vacías o `AAAA-MM-DD` válidas (mensaje en rojo si no) |
| Monitorización | Último despliegue, ☑ Monitorizar este sitio | — |
| — | Botón **Guardar sitio** / **Guardar cambios** | `enabled = formState.esValido` |

### Decisiones
- **Pantalla nueva respecto a los mockups:** la UT1 no tenía formulario, pero sin él no se pueden introducir sitios. Se diseñó con el mismo lenguaje visual (tarjetas blancas con borde, acento azul). Se justificará en el README.
- **Mismo Composable para alta y edición:** `sitioId == null` → alta (título "Nuevo sitio", hamburguesa); con id → edición (título "Editar sitio", flecha atrás, botón "Guardar cambios").
- **Fechas:** se pueden escribir o elegir en un `DatePickerDialog` de Material 3. El `DatePicker` trabaja en milisegundos UTC; se convierte a `LocalDate` con `ZoneOffset.UTC` para que no se desplace un día por la zona horaria.
- **Teclados adecuados:** `KeyboardType.Uri` en la URL, numérico en las fechas, `ImeAction.Next` para avanzar de campo.
- **`imePadding()` + `verticalScroll`:** el teclado no tapa el campo activo, y en horizontal o en el Pixel pequeño se puede llegar al botón Guardar.
- **Cerrar al guardar:** el ViewModel pone `guardado = true` y la pantalla reacciona con `LaunchedEffect(guardado)` llamando a `onTerminado()` (`popBackStack`). La pantalla no decide cuándo se ha guardado: lo dice el ViewModel cuando Room termina.

### Problemas y soluciones
1. **El `DatePicker` aparece en inglés en el emulador.** Usa el idioma del sistema y el AVD está en inglés; en un móvil en español sale en español. Los textos de la app sí están en español (`strings.xml`).
2. **Automatización:** con el teclado numérico abierto, los gestos de scroll caían sobre el teclado y un texto acabó en el campo equivocado. Se aprovechó para documentar el error de fecha (captura de validación) y se corrigió cerrando el teclado antes de desplazar.

### Verificación (emulador Pixel_API33)
| Prueba | Resultado |
|---|---|
| Formulario vacío: botón Guardar deshabilitado | ✅ |
| URL `http://…` → borde rojo y "La URL debe empezar por https://…" | ✅ |
| Fecha `2027-06-30v2.0.1` → "Fecha no válida. Usa AAAA-MM-DD" | ✅ |
| Elegir fecha en el calendario → se escribe `2026-12-20` | ✅ |
| **Alta** de `api-facturas.app` → aparece en el Panel con "SSL caduca en 22 días" y el chip pasa a "2 avisos SSL" | ✅ |
| Detalle de `api-facturas.app` recibe **id = 6** | ✅ |
| **Edición:** el formulario se precarga; cambiar deploy a v2.0.2 y desmarcar "Monitorizar" → guardado | ✅ |
| Tras **forzar cierre** y reabrir, la edición sigue ahí | ✅ |
| **Rotación** con el formulario a medio rellenar: el texto se conserva (estado en el ViewModel) | ✅ |
| Salir sin guardar no crea nada | ✅ |

| Vacío | Error URL | Error fecha | Calendario |
|---|---|---|---|
| ![](capturas/app/sprint5_api33_formulario_vacio.png) | ![](capturas/app/sprint5_api33_validacion_url.png) | ![](capturas/app/sprint5_api33_validacion_fecha.png) | ![](capturas/app/sprint5_api33_calendario.png) |

| Relleno | Panel con el sitio nuevo | Editar (precargado) | Edición tras reiniciar |
|---|---|---|---|
| ![](capturas/app/sprint5_api33_formulario_relleno.png) | ![](capturas/app/sprint5_api33_panel_con_nuevo_sitio.png) | ![](capturas/app/sprint5_api33_editar_precargado.png) | ![](capturas/app/sprint5_api33_edicion_persistida.png) |

![Formulario en horizontal conservando el texto](capturas/app/sprint5_api33_formulario_horizontal.png)

### Cómo explicarlo en la defensa
- *¿Dónde está el estado del formulario y por qué?* En `SitioFormViewModel.formState` (`mutableStateOf`). En la fase 2 estaba en el Composable con `remember`, pero se perdía al rotar; el ViewModel sobrevive al cambio de configuración.
- *¿Cómo funciona la validación dinámica?* `SitioFormState.esValido` es una propiedad calculada. Cada vez que cambia un campo, Compose recompone y el `Button` recibe `enabled = esValido`.
- *¿Cómo se distingue alta de edición?* Por la ruta: `nuevo_sitio` no lleva argumento y `editar/{sitioId}` sí. Con id, `LaunchedEffect(sitioId)` llama a `cargarParaEditar(id)` y `guardar()` hace `UPDATE` en vez de `INSERT`.


---

## Sprint 6 · Detalle del sitio (mockup 02)

**Fecha:** 2026-11-28 · **Rama:** `sprint/6-detalle` · **Criterios de la rúbrica:** 3 (recepción del argumento en la pantalla destino) y 4 (fidelidad a la UT1)

### Objetivo
Completar la pantalla destino de `detalle/{sitioId}` con el diseño del mockup 02 y el patrón de la fase 7 (`DetalleUiState` + `LaunchedEffect` + `CircularProgressIndicator`).

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| Fecha y hora completas | `util/Formatos.kt` + test | `feat(util): añadir formato de fecha y hora para la última comprobación` |
| Pantalla de detalle | `ui/screens/DetalleSitioScreen.kt`, `ui/components/MetricaCard.kt`, `strings.xml` | `feat(ui): implementar DetalleSitioScreen con estados de carga` |

### Elementos del mockup 02 y cómo se implementaron
| Mockup | Implementación |
|---|---|
| Nombre grande + "Detalle · caída activa" | Subtítulo según `EstadoSitio` (operativo / respuesta lenta / caída activa / sin comprobar) |
| Etiqueta "Caída" en rojo suave | `EtiquetaEstado` (componente del Sprint 4) |
| Rejilla 2×3 de métricas | `MetricaCard` con valor en `FontFamily.Monospace` negrita, igual que la maqueta |
| "Sin respuesta" en rojo | Estado CAIDO → rojo; LENTO → "Lenta" en ámbar |
| "9 días" en ámbar | `Formatos.caducaPronto` (≤ 30 días) → ámbar; caducado → "Caducado" en rojo |
| Aviso ámbar "Los datos pueden estar desactualizados…" | Caja con fondo `AmbarSuave` + fecha y hora exactas de la última comprobación |
| Botón "Reintentar comprobación" | **Sprint 7** (necesita la comprobación HTTP real) |

### Decisiones
- **Rejilla adaptable** (`BoxWithConstraints`): 2 columnas desde 360 dp de ancho y 1 columna por debajo. Es lo que se planteó en la UT1: "las métricas se apilan en una columna en pantallas estrechas".
- **Tarjetas de la misma altura por fila** (`IntrinsicSize.Min` + `fillMaxHeight`), aunque un valor ocupe dos líneas ("Sin respuesta").
- **Tarjeta de información** añadida (URL, cliente, monitorización activa o pausada): son datos del formulario que la rejilla no muestra.
- **El lápiz de editar solo aparece en estado `Exito`:** no tiene sentido editar mientras se carga o si el sitio no existe.
- **Recarga al volver de Editar:** al hacer `popBackStack()` desde Editar, el destino Detalle vuelve a la composición y `LaunchedEffect(sitioId)` se ejecuta de nuevo, mostrando los datos actualizados.

### Verificación (emulador Pixel_API33)
- [x] `app-reservas.io` (caído): "Sin respuesta" en rojo, "9 días" en ámbar, "98.7 %", "v1.4.2", etiqueta "Caída".
- [x] `portfolio-luis.dev` (operativo): "Responde", etiqueta verde "Operativo".
- [x] 20 tests unitarios en verde (incluye `fechaHora`).

![Comparativa detalle](capturas/comparativas/detalle_mockup_vs_api33.png)

| Caído | Operativo |
|---|---|
| ![](capturas/app/sprint6_api33_detalle_caido.png) | ![](capturas/app/sprint6_api33_detalle_ok.png) |

### Cómo explicarlo en la defensa
- *¿Cómo llega el id a esta pantalla y qué hace con él?* El NavHost lo extrae de `detalle/{sitioId}` (`NavType.IntType`) y lo pasa como parámetro. `LaunchedEffect(sitioId)` llama a `viewModel.cargarDetalle(id)`, que pone `Cargando`, lee Room con `withContext(Dispatchers.IO)` y publica `Exito(sitio)` o `Error(R.string…)`. La pantalla hace un `when` sobre el estado.
- *¿Por qué `when` sobre una `sealed interface`?* El compilador sabe que solo hay tres estados y obliga a tratarlos todos: si se añade un cuarto, la pantalla no compila hasta pintarlo.


---

## Sprint 7 · Extras: comprobación real de sitios y modo sin conexión

**Fecha:** 2026-11-28 · **Rama:** `sprint/7-extras` · **Criterios de la rúbrica:** 2 (corrutinas en el ViewModel) y 4 (fidelidad a los mockups 01, 02 y 05)

### Objetivo
Dar a la app su función real: comprobar si los sitios responden (botón ↻ del mockup 01 y "Reintentar comprobación" del mockup 02) y avisar cuando el móvil no tiene conexión (mockup 05), con Room como caché.

### Qué se hizo
| Paso | Archivo(s) | Commit |
|---|---|---|
| Red y conectividad | `data/network/ComprobadorSitio.kt`, `data/network/Conectividad.kt`, `SitioRepository.registrarComprobacion`, `StudioApplication` | `feat(data): añadir comprobador HTTP de sitios y monitor de conectividad` |
| ViewModels | `SitiosViewModel.comprobarTodos`, `DetalleSitioViewModel.reintentarComprobacion`, `AppViewModelFactory`, `MainActivity` | `feat(viewmodel): comprobar sitios y exponer el estado de la red` |
| Interfaz | `PanelScreen` (↻ + banner), `DetalleSitioScreen` (botón + aviso), `BannerAviso`, `strings.xml` | `feat(ui): añadir botón comprobar, Reintentar comprobación y banner sin conexión` |
| Tests | `ComprobacionTest`, `FakesRed`, `ViewModelsTest` | `test: probar la comprobación de sitios y el modo sin conexión` |

### Cómo funciona
```
[↻ Panel] ──► SitiosViewModel.comprobarTodos()
                 │  sin red → no hace nada
                 │  sitios con "Monitorizado" ☑ (Checkbox del Sprint 4)
                 ▼
          async { comprobador.comprobar(url) } × N  ──► awaitAll()    (en paralelo, Dispatchers.IO)
                 ▼
          repository.registrarComprobacion(id, resultado)  ──► UPDATE en Room
                 ▼
          Flow de Room emite ──► el Panel se repinta solo (estado, ms, "Actualizado hace…")
```
- **Clasificación** (`HttpComprobadorSitio.clasificar`): 5xx → CAÍDO; sin respuesta (DNS, timeout, conexión rechazada) → CAÍDO; respuesta en más de 1 s → LENTO; resto → OK. Un 4xx cuenta como "responde": el servidor está vivo.
- **Main-safe:** la petición se hace dentro de `withContext(Dispatchers.IO)`. En el hilo principal Android lanzaría `NetworkOnMainThreadException`.
- **Sin conexión:** `ConectividadAndroid` convierte el `NetworkCallback` de `ConnectivityManager` en un `Flow<Boolean>` con `callbackFlow`. Los ViewModels lo exponen y, sin red, no comprueban nada (si no, todos los sitios saldrían "caídos" por culpa del móvil).

### Decisiones
- **El Checkbox "Monitorizado" tiene ahora una función real:** solo se comprueban los sitios marcados.
- **Sin Retrofit ni librerías nuevas:** `HttpURLConnection` de la librería estándar basta para medir el tiempo de respuesta.
- **Interfaces `ComprobadorSitio` y `Conectividad`:** permiten usar dobles en los tests (`FakeComprobador`, `FakeConectividad`), sin depender de internet.
- **`registrarComprobacion` relee el sitio** antes de escribir, para no pisar cambios hechos durante la petición (por ejemplo, marcar favorito).
- **`DetalleUiState.Exito(sitio, comprobando)`:** mientras se comprueba se siguen viendo los datos anteriores y el botón muestra "Comprobando…" (no se vuelve a la pantalla de carga).
- **Pruebas con URL seguras:** en el emulador no se comprobaron los dominios de ejemplo (son inventados, pero podrían pertenecer a alguien). Se usó `https://1.1.1.1` (servicio público de Cloudflare).
- **Pospuestos** (justificar en el README): permiso de notificaciones (mockup 03), biometría (04), widget (06) y comprobación periódica en segundo plano con WorkManager. La comprobación ya está aislada en `ComprobadorSitio`, así que un `Worker` podría reutilizarla.

### Problemas y soluciones
1. **El DNS del emulador no resuelve nombres** (`ping: unknown host example.com`), ni siquiera arrancando con `-dns-server 8.8.8.8`, aunque el ping a IP funciona. Es un problema del entorno (cortafuegos del equipo con el DNS del emulador). La app se comportó correctamente: un dominio que no resuelve sale como caído (captura `sprint7_api33_fallo_dns_emulador.png`). Para probar el caso "responde" se usó una URL HTTPS por IP (`https://1.1.1.1`).
2. **El banner "Sin conexión" no aparecía en el Panel ya abierto** (en el Detalle sí). Causa: en `onLost` se consultaba el estado de la red y en ese instante Android aún daba como activa la red perdida. Solución: con `registerDefaultNetworkCallback`, `onLost` significa "no hay red por defecto", así que se emite `false` directamente; si entra otra red, llega `onAvailable`. Detectado gracias a la prueba en el emulador.
3. **`FakeConectividad` no compilaba:** el inicializador usaba el parámetro del constructor (`Boolean`) en lugar de la propiedad. Se renombró el parámetro.

### Verificación
- [x] **27 tests unitarios en verde** (7 nuevos en `ComprobacionTest`).
- [x] **Petición real:** `https://1.1.1.1` → responde en **1631 ms** → "Lenta" en ámbar (el emulador tarda en el saludo TLS), con la hora de la comprobación.
- [x] **Sin red** (`svc wifi disable` + `svc data disable`): banner "Sin conexión. Mostramos la última copia guardada, de hace 1 min." y botón ↻ desactivado; en el Detalle, aviso específico y botón "Reintentar" desactivado.
- [x] **Al reconectar** el banner desaparece solo.

![Comparativa sin conexión](capturas/comparativas/sin_conexion_mockup_vs_api33.png)

| Reintentar (respuesta real) | Panel con ms reales | Sin conexión (detalle) | Dominio que no resuelve |
|---|---|---|---|
| ![](capturas/app/sprint7_api33_reintentar_ok.png) | ![](capturas/app/sprint7_api33_panel_ms_real.png) | ![](capturas/app/sprint7_api33_sin_conexion_detalle.png) | ![](capturas/app/sprint7_api33_fallo_dns_emulador.png) |

### Cómo explicarlo en la defensa
- *¿Dónde se hace la petición de red y por qué no bloquea la app?* En `HttpComprobadorSitio.comprobar`, dentro de `withContext(Dispatchers.IO)`. El ViewModel la llama desde `viewModelScope.launch`; mientras tanto el hilo principal sigue pintando la interfaz.
- *¿Cómo comprobáis varios sitios a la vez?* Con `async` (una corrutina por sitio) y `awaitAll()`, dentro de `coroutineScope`: si el ViewModel se destruye, se cancelan todas.
- *¿Cómo sabe la app que no hay conexión?* `ConnectivityManager` avisa con un callback; `callbackFlow` lo convierte en un `Flow<Boolean>` y `awaitClose` da de baja el callback cuando nadie lo escucha.


---

## Sprint 8 · Calidad

**Fecha:** 2026-11-28 · **Rama:** `sprint/8-calidad` · **Criterios de la rúbrica:** 4 (recursos externalizados) y 5 (código limpio)

### Objetivo
Revisar el proyecto antes de las pruebas finales: textos y colores fijos, recursos sin usar, avisos de Lint y modo oscuro.

### Revisiones
| Revisión | Cómo | Resultado |
|---|---|---|
| Textos literales en la UI | `grep 'Text("'` y `contentDescription = "` | **0** |
| Colores fijos fuera del tema | `grep 'Color(0x'` fuera de `ui/theme` | 4 → **0** (movidos a `Color.kt`) |
| Android Lint | `gradlew lintDebug` | **0 errores**. Avisos corregidos: 5 recursos sin usar, 2 falsas erratas, 8 plurales incompletos |
| Modo oscuro | `adb shell cmd uimode night yes` | Legible y coherente |
| Tests | Instrumentados + unitarios | **7/7 + 27/27** en verde |

### Qué se hizo
| Cambio | Commit |
|---|---|
| Quitar 4 textos sin usar; `roundIcon` en el Manifest; `tools:locale="es"`; forma `many` en los 8 `plurals` | `chore(res): limpiar recursos y declarar el idioma de los textos` |
| `TextoAviso` y `GrisSuave` al tema | `refactor(ui): mover los colores fijos al tema` |

### Decisiones
- **`tools:locale="es"`** le dice a Lint que los textos están en español: deja de marcar "Autor" como errata de "Author" y aplica las reglas de plurales del español.
- **Plural `many`:** las reglas CLDR actuales del español distinguen `one`, `many` (números muy grandes, p. ej. "1 000 000 de días") y `other`. Se añade con el mismo texto que `other`.
- **No se actualizan dependencias** aunque Lint lo sugiere (AGP 9.5.3, Compose BOM 2026.11.01, Lifecycle 2.11.1, Kotlin 2.4.21). Todo está probado con las versiones actuales y cambiarlas justo antes de la entrega es un riesgo sin beneficio para la rúbrica. Queda anotado como mejora.

### Verificación
- [x] Lint: solo quedan avisos de versiones nuevas (decisión anterior).
- [x] `SitioDaoTest` 7/7 en API 33 y 27/27 tests unitarios.

![Informe de Lint](capturas/tests/sprint8_lint.png)

![Modo oscuro](capturas/app/sprint8_api33_modo_oscuro.png)


---

## Sprint 9 · Pruebas de compatibilidad en dos AVD

**Fecha:** 2026-11-28 · **Rama:** `sprint/9-pruebas` · **Criterio de la rúbrica:** 5 (pruebas en distintos AVD)

### Perfiles probados (planificados en la UT1)
| AVD | Hardware | Android | Pantalla | Objetivo UT1 |
|---|---|---|---|---|
| `Pixel_Small_API26` | Pixel 4a | **8.0 (API 26)**, minSdk | 1080×2340, 440 dpi, navegación de 3 botones | Versión mínima, pantalla más estrecha |
| `Pixel_API33` | Pixel 7 | **13 (API 33)** | 1080×2400, 420 dpi, navegación por gestos | Perfil estándar |

### Protocolo de pruebas (§16 del documento maestro)
| # | Prueba | API 26 | API 33 | Evidencia |
|---|---|---|---|---|
| P1 | Arranque limpio (`pm clear` / instalación nueva) con los 5 sitios de ejemplo | ✅ | ✅ | `final/api26_01_panel.png`, `final/api33_01_panel.png` |
| P2 | Crear sitio | — | ✅ | Sprint 5 |
| P3 | Validación del formulario | — | ✅ | Sprint 5 |
| P4 | Actualizar con Checkbox | ✅ | ✅ | Sprints 4 y 9 |
| P5 | Favorito (sube arriba) | ✅ | ✅ | Sprints 4 y 9 |
| P6 | Detalle con parámetro (id correcto) | ✅ | ✅ | `final/api*_02_detalle.png` |
| P7 | Editar | — | ✅ | Sprint 5 |
| P8 | Borrar con confirmación | — | ✅ | Sprint 4 |
| P9 | **Persistencia tras forzar el cierre** | ✅ | ✅ | `final/api26_07_persistencia.png`, Sprint 4 |
| P10 | Rotación sin perder datos ni cortar contenido | ✅ | ✅ | `final/api26_06_panel_horizontal.png`, `final/api33_06_detalle_horizontal.png` |
| P11 | Drawer: abrir y navegar | ✅ | ✅ | `final/api*_04_drawer.png`, `final/api*_05_acerca_de.png` |
| P12 | Atrás del sistema | ✅ | ✅ | Recorrido automático |
| P13 | Reintentar comprobación (red real) | — | ✅ | Sprint 7 |
| P14 | Sin conexión | — | ✅ | Sprint 7 |
| — | **Tests instrumentados `SitioDaoTest`** | ✅ 7/7 | ✅ 7/7 | `tests/sprint9_SitioDaoTest_api26.png`, `tests/sprint1_SitioDaoTest_api33.png` |

### Comparativas finales (Mockup UT1 vs app en los dos AVD)
![Panel](capturas/comparativas/final_01_panel.png)

![Detalle](capturas/comparativas/final_02_detalle.png)

![Sin conexión](capturas/comparativas/final_05_sin_conexion.png)

![Pantallas añadidas](capturas/comparativas/final_formulario_drawer.png)

![Tests en API 26](capturas/tests/sprint9_SitioDaoTest_api26.png)

### Problemas y observaciones
1. **En API 26, `connectedDebugAndroidTest` falla con `INSTALL_FAILED_ALREADY_EXISTS`** si la app ya está instalada: el instalador de tests de AGP 9 no reemplaza la app en esa versión. Solución: `adb uninstall com.yeison.studioapp` antes de ejecutar los tests. En API 33 no ocurre.
2. **Gradle `installDebug` y `connectedDebugAndroidTest` a la vez chocan** (los dos instalan la APK). Se ejecutan por separado.
3. **Observación API 26:** al abrir la app sin haber tocado la pantalla, el buscador aparece con el foco (borde azul, sin teclado). Es el comportamiento de Android 8 cuando el emulador aún no está en "modo táctil"; en cuanto se toca la pantalla desaparece. Es solo estético y no afecta al uso.
4. **Prueba de API 34 / tableta** (opcional en la UT1): no se hizo por tiempo y recursos del equipo. La interfaz ya se adapta al ancho (rejilla de métricas, `weight`, scroll), así que queda como mejora.


---

## Sprint 10 · Entrega

**Fecha:** 2026-11-28 · **Rama:** `sprint/10-entrega` · **Criterio de la rúbrica:** 5 (entregables)

### Qué se hizo
- **README.md final** con lo que pide la actividad: alcance de los mockups implementado y justificación de lo pospuesto o adaptado, comparativas Mockup UT1 vs app en **2 AVD** (API 26 y API 33), sección **"Uso de IA"**, arquitectura, tabla de cumplimiento de la rúbrica y resultados de las pruebas.
- **docs/ARQUITECTURA.md:** guía técnica con las clases reales y los flujos completos, pensada para la defensa oral.
- Comprobado que todas las imágenes enlazadas en el README y en la bitácora existen.

### Estado final del proyecto
| Indicador | Valor |
|---|---|
| Archivos Kotlin de la app | 32 (por paquetes `data`, `viewmodel`, `navigation`, `ui`, `util`) |
| Tests | 7 instrumentados (API 26 y 33) + 27 unitarios, todos en verde |
| Lint | 0 errores |
| Textos fijos en la UI | 0 |
| Commits | > 55, en 11 ramas de sprint fusionadas con `--no-ff` |

### ⚠️ Pendiente: decisiones del autor
1. **Barra inferior de la maqueta HTML** ("Sitios · Avisos · Ajustes"). Ahora se usa solo el Drawer; el README lo justifica. Opción B: añadir la BottomBar (Avisos = caídos y caducidades próximas). Ver Sprint 4.
2. **Ruta del proyecto con tildes y `º`.** Moverlo a una ruta sin ellos (p. ej. `E:\PGL\StudioApp`) arreglaría los tests unitarios en Android Studio y permitiría quitar `android.overridePathCheck`. Ver Sprint 2.
3. **Revisión del código y ensayo de la defensa:** leer `docs/ARQUITECTURA.md` y las secciones "Cómo explicarlo en la defensa" de cada sprint. Preguntas típicas en `CONTEXTO_PROYECTO.md` §19.
4. **Entrega en Moodle:** enlace al repositorio (opción A) o `File > Export > Export to Zip File…` (opción B). No hacer commits después de la hora de cierre.


---

## Sprint 11 · Datos reales

**Fecha:** 2026-11-28 (plan e implementación) · **Rama:** `sprint/11-datos-reales` · **Criterios de la rúbrica:** 2 (Room: segunda tabla, relación y migración) y 1 (lógica en ViewModel/Repository)

### Por qué
Con la entrega del Sprint 10, la comprobación de estado y los milisegundos ya son reales. Otros tres datos de la tarjeta y del detalle se escribían a mano o venían de los datos de ejemplo: la **caducidad del SSL**, el **uptime de 30 días** y el **último deploy**. Para que el autor use la app con sus proyectos reales, este sprint automatiza los dos primeros. Son los que más valor aportan con menos riesgo.

| Dato | Antes (Sprint 10) | Después (Sprint 11) |
|---|---|---|
| Estado y ms | Real (petición HTTP) | Sin cambios |
| Caducidad SSL | Manual en el formulario | **Automática**: se lee del certificado en la misma petición |
| Uptime 30 días | Número guardado (datos de ejemplo) | **Calculado** a partir del historial de comprobaciones |
| Caducidad del dominio | Manual | Sin cambios (mejora futura: RDAP) |
| Último deploy | Manual | Sin cambios (mejora futura: API de Vercel/Netlify/GitHub con token) |

### Cambio 1 · Caducidad del SSL automática
- **Dónde:** `HttpComprobadorSitio`. Si la conexión es `HttpsURLConnection`, después de leer `responseCode` se obtiene `serverCertificates[0]` como `X509Certificate` y su `notAfter`. La fecha se convierte a `epochDay`, el mismo formato que ya usa `SitioEntity`.
- **Modelo:** `ResultadoComprobacion` gana el campo `sslCaducaEpochDay: Long?`, que vale `null` en sitios `http://` o si falla la petición.
- **Repositorio:** `registrarComprobacion` guarda la fecha leída. Si es `null`, **conserva la que había**, así el valor manual sigue sirviendo de respaldo.
- **Interfaz:** sin pantallas nuevas. El aviso "SSL caduca en N días" del Panel y del Detalle ya funciona con ese campo. En el formulario, el campo SSL pasa a ser opcional, con la ayuda "se rellena solo al comprobar".
- **Tests:** la extracción de la fecha va en una función pura (`X509Certificate → epochDay`) para probarla sin red. Hay tests de `registrarComprobacion` para los casos "con fecha nueva" y "sin fecha, conserva la anterior".

### Cambio 2 · Uptime calculado con historial (segunda tabla de Room)
- **Nueva entidad** `ComprobacionEntity`, tabla `comprobaciones`:

  | Campo | Tipo | Nota |
  |---|---|---|
  | `id` | Int, PK autogenerada | |
  | `sitioId` | Int | `@ForeignKey` → `sitios.id`, `onDelete = CASCADE`, con `@Index` |
  | `momento` | Long | ms desde 1970 |
  | `estado` | `EstadoSitio` | |
  | `tiempoMs` | Int? | |

- **Nuevo DAO** `ComprobacionDao`: `insertar`, `contarDesde(sitioId, desde)`, `contarRespondidasDesde(sitioId, desde)` (estado OK o LENTO) y `borrarAnterioresA(desde)` para no guardar más de 30 días. *(La consulta `observarDeSitio` del plan no se hizo: sin una gráfica que la use sería código muerto.)*
- **Cálculo:** uptime = respondidas / total × 100 en los últimos 30 días. Se guarda en `SitioEntity.uptime30d`, así el Panel, el Detalle y sus ViewModels no cambian. Si un sitio aún no tiene historial, se mantiene el valor que tenía.
- **Repositorio:** `registrarComprobacion` actualiza el sitio, inserta la fila del historial y recalcula el uptime dentro de **una transacción** (`withTransaction`), para que no quede a medias.
- **Base de datos:** `version` 1 → 2 con una **`Migration(1, 2)` escrita a mano** (`CREATE TABLE` + `CREATE INDEX`), para que **no se pierdan los sitios** ya guardados. Se activa `exportSchema = true` con la carpeta `app/schemas/`, y un test con `MigrationTestHelper` comprueba que la migración conserva los datos.
- **Interfaz:** el Detalle muestra bajo el uptime "según N comprobaciones" (texto en `strings.xml` con `plurals`), para no presentar como medido un dato de ejemplo.
- **Tests:** `ComprobacionDaoTest` (instrumentado: insertar, contar, CASCADE al borrar un sitio, purga de más de 30 días), test de migración 1→2 y unitarios del cálculo de uptime con `FakeComprobacionDao`.

### Fuera de alcance (mejoras futuras, se documentarán en el README)
- **Comprobación automática en segundo plano** cada X minutos, con notificación si un sitio cae (WorkManager).
- **Caducidad del dominio** por RDAP. El `.es` no tiene servicio RDAP público, así que no serviría para todos los clientes.
- **Último deploy** desde la API de Vercel, Netlify o GitHub. Necesita un token personal y guardarlo cifrado.

### Entorno de pruebas: DNS del emulador
En el Sprint 7 el emulador **Pixel 7 API 33** no resolvía nombres de dominio y se probó contra `https://1.1.1.1`. En este sprint se necesitan dominios reales con certificado, así que antes de empezar se volvió a diagnosticar:

| Comprobación (28/11) | Resultado |
|---|---|
| `getprop net.eth0.dns1` en **Pixel 4a API 26** | `10.0.2.3` (DNS virtual del emulador) |
| `ping google.com` en API 26 | **Resuelve** (216.58.205.174). El ping no recibe respuesta, porque el emulador no deja pasar ICMP, y es normal |
| HTTP real con `nc` a `www.google.com` y `github.com` en API 26 | **`200 OK` y `301`**: DNS y red funcionan |
| DNS del PC | Ethernet con `192.168.0.1` (router). Hay además un adaptador *VirtualBox Host-Only* y varios Wi-Fi Direct virtuales |

**Conclusión:** el problema no es de la app ni general del PC: el emulador API 26 resuelve bien. Afecta a la imagen API 33, que usa otra pila de red (Wi-Fi virtual). Opciones para las pruebas de este sprint, por orden:
1. **Probar en el Pixel 4a API 26**, que ya funciona. Es además la versión mínima, el caso más exigente.
2. **API 33 con arranque en frío y DNS explícito:** `emulator -avd Pixel_API33 -dns-server 8.8.8.8,1.1.1.1 -no-snapshot-load`. Sin `-no-snapshot-load` el emulador recupera el estado guardado y la opción no se aplica; es la causa probable de que fallara en el Sprint 7, cuando además seguía abierta una instancia anterior.
3. **API 33 con DNS privado:** en *Ajustes → Red e Internet → DNS privado* poner `dns.google`. Usa TCP 853 en vez de UDP 53, que es lo que suele bloquear el cortafuegos.
4. Si nada de lo anterior funciona: **desactivar temporalmente el adaptador VirtualBox Host-Only** (el emulador puede tomar el DNS del primer adaptador que encuentra) o hacer *Wipe Data* del AVD.
5. **Móvil físico por USB** (depuración USB activada): usa la red real y descarta cualquier problema del emulador.

### Plan de commits
1. `docs: plan del Sprint 11 (datos reales) y diagnóstico de DNS` *(este)*
2. `feat(red): leer la caducidad del certificado SSL al comprobar` + tests
3. `feat(datos): tabla comprobaciones, DAO y migración 1→2` + `ComprobacionDaoTest` + test de migración
4. `feat(datos): uptime calculado en registrarComprobacion (transacción)` + tests unitarios
5. `feat(ui): "según N comprobaciones" en el Detalle y ayuda del campo SSL`
6. `docs: verificación con capturas, README (alcance y mejoras futuras), AI log`

### Definition of Done del sprint
- [x] Comprobar un dominio real (p. ej. `https://github.com`) rellena la caducidad del SSL sin escribirla.
- [x] Tras varias comprobaciones, el uptime cambia y el Detalle indica cuántas hay.
- [x] Al actualizar la app desde la versión 1 de la BD, los sitios siguen ahí (migración probada).
- [x] Al borrar un sitio se borra su historial (CASCADE).
- [x] Tests unitarios e instrumentados en verde, Lint sin errores y sin textos fijos.
- [x] Capturas en al menos un AVD con dominio real.

### Qué se hizo (commits)
| Commit | Contenido |
|---|---|
| `docs: plan del Sprint 11…` | Plan de este apartado y diagnóstico de DNS |
| `feat(red): leer la caducidad del certificado SSL…` | `ResultadoComprobacion.sslCaducaEpochDay`, `leerCaducidadSsl` (`HttpsURLConnection.serverCertificates` → `X509Certificate.notAfter`), `aEpochDay` y 3 tests |
| `feat(datos): tabla comprobaciones, DAO y migración 1→2` | `ComprobacionEntity`, `ComprobacionDao`, `AppDatabase` v2 con `MIGRACION_1_2`, plugin de Room con `app/schemas/1.json` y `2.json`, `ComprobacionDaoTest` (4) y `MigracionTest` |
| `feat(datos): uptime calculado en registrarComprobacion` | Transacción `withTransaction` inyectada desde `StudioApplication`; historial, purga de 30 días, uptime; `FakeComprobacionDao` y 4 tests |
| `feat(ui): "según N comprobaciones"…` | `DetalleUiState.Exito.comprobaciones`, nota opcional en `MetricaCard`, ayuda "se rellena sola" en el campo SSL, `plurals` nuevos |

### Decisiones
- **Transacción inyectable.** El repositorio recibe una función `Transaccion`: en la app es `database.withTransaction { … }` y en los tests simplemente ejecuta el bloque. Así el repositorio sigue sin conocer `AppDatabase` y los tests unitarios no necesitan Room.
- **El uptime se guarda en `SitioEntity.uptime30d`** en vez de calcularse cada vez que se pinta. El Panel y sus ViewModels no cambian, y el Flow de Room sigue repintando solo.
- **Migración manual en lugar de `fallbackToDestructiveMigration()`.** La destructiva borraría los sitios del usuario al actualizar la app.
- **`exportSchema = true` con el plugin `androidx.room`.** Los JSON del esquema se suben a Git y documentan cada versión de la BD.
- **kotlinx-serialization fijada a 1.8.1** (ver Problemas).
- **"Lento" cuenta como "responde"** para el uptime, igual que en el chip "N OK" del Panel desde el Sprint 4. El sitio está disponible, aunque vaya lento.

### Verificación
**1. Migración real en el emulador (no solo en el test).** El Pixel 7 API 33 tenía instalada la versión del Sprint 10 (BD versión 1, 5 sitios). Se instaló encima la nueva y se consultó la BD con `run-as … sqlite3`:

| Antes (`PRAGMA user_version`) | Después |
|---|---|
| `1`, 5 sitios | `2`, **5 sitios**, tabla `comprobaciones` e índice `index_comprobaciones_sitioId` creados |

| Antes (BD v1) | Después (BD v2) |
|---|---|
| ![](capturas/app/sprint11_api33_antes_migracion_v1.png) | ![](capturas/app/sprint11_api33_despues_migracion_v2.png) |

**2. Proyectos reales del autor.** Se dio de alta `emekicafes.com` desde el formulario (captura con la nueva ayuda del campo SSL). Los otros 8 dominios del autor se cargaron directamente en la BD del emulador, y en el emulador se quitaron los 5 sitios de ejemplo; el código no cambia. Después se pulsó ↻ dos veces:

| Sitio | 1ª comprobación | 2ª comprobación | SSL leído del certificado |
|---|---|---|---|
| emekicafes.com | Lento · 2470 ms | OK · 660 ms | 2027-02-19 (83 días) |
| dragocafe.es | Lento · 2280 ms | OK · 655 ms | 2027-02-07 |
| keyroncerrajeros.es | Lento · 2272 ms | OK · 660 ms | 2027-02-15 |
| cerrajeroeficaz24h.com | Lento · 2719 ms | OK · 712 ms | 2027-02-04 |
| web-yei / automatiza-nine / cerrademo-1 / exotic-five / renovaexp `.vercel.app` | Lento · 2260–2634 ms | OK · 647–808 ms | 2027-01-29 (62 días, certificado comodín de Vercel) |

- Las caducidades SSL **no se escribieron a mano**: salen de los certificados.
- El historial tiene **18 filas** (9 sitios × 2) y el Detalle muestra "100.0 % · según 2 comprobaciones".
- **¿Por qué la 1ª comprobación sale "Lenta"?** Es una conexión en frío: resolver el DNS y negociar TLS por primera vez, todo en paralelo en un emulador. En la 2ª el DNS ya está en caché y todos bajan a ~0,7 s. La medida es correcta: el tiempo incluye la conexión completa, como lo vería un usuario que entra por primera vez.

![Proyectos reales](capturas/comparativas/sprint11_datos_reales.png)

| Formulario (SSL opcional) | Panel antes de comprobar |
|---|---|
| ![](capturas/app/sprint11_api33_formulario_ssl_opcional.png) | ![](capturas/app/sprint11_api33_reales_antes.png) |

**3. Tests**

| Suite | Resultado |
|---|---|
| Unitarios (`testDebugUnitTest`) | ✅ **34/34** (antes 27; +3 SSL, +4 uptime y aserciones nuevas en el Detalle) |
| Instrumentados en Pixel 7 API 33 | ✅ **12/12**: `SitioDaoTest` 7, `ComprobacionDaoTest` 4, `MigracionTest` 1 |
| Lint | ✅ 0 errores (solo avisos de versiones nuevas de dependencias, decisión del Sprint 8) |

### Problemas encontrados
1. **`MigracionTest` fallaba con `AbstractMethodError` en `kotlinx.serialization`.** `room-testing` lee los JSON del esquema con kotlinx-serialization-json 1.8.1, pero la app traía `serialization-core` 1.7.3 (por Navigation), y Gradle obliga a los tests instrumentados a usar las versiones de la app. Se diagnosticó con `gradlew :app:dependencies --configuration debugAndroidTestRuntimeClasspath` y se resolvió fijando `kotlinx-serialization-core` 1.8.1 en la app (versión menor compatible). Después: 12/12.
2. **DNS del emulador API 33: resuelto.** Se arrancó en frío con `emulator -avd Pixel_API33 -dns-server 8.8.8.8,1.1.1.1 -no-snapshot-load` (opción 1 del plan). Justo tras arrancar todavía no resolvía; una vez `sys.boot_completed = 1` resolvió `google.com` y `emekicafes.com` (`DnsAddresses: [10.0.2.3, 10.0.2.4]`). Todas las pruebas con dominios reales de este sprint se hicieron así. **Para la próxima vez:** arrancar siempre el AVD API 33 con esas opciones (en Android Studio: *Device Manager → Edit → Show advanced settings*, o desde la terminal).

### Cómo explicarlo en la defensa
- **"¿Qué pasa con los datos del usuario si cambias la base de datos?"** Subo `version` de 1 a 2 y doy una `Migration(1, 2)` que solo hace `CREATE TABLE` e índice. Room la ejecuta una vez al abrir la BD antigua. Lo demuestra `MigracionTest` con `MigrationTestHelper` y la prueba real en el emulador.
- **Relación entre tablas:** `@ForeignKey` con `CASCADE`. Al borrar un sitio, SQLite borra su historial (test `borrarSitio_borraSuHistorialEnCascada`). El `@Index` evita recorrer toda la tabla en cada consulta por `sitioId`.
- **¿Por qué una transacción?** Insertar en el historial y actualizar el sitio son dos escrituras: si la segunda fallara, el uptime no cuadraría con el historial. `withTransaction` garantiza todo o nada.
- **SSL sin petición extra:** el certificado ya llega en el *handshake* TLS de la propia comprobación; solo se lee su `notAfter`.


---

## Sprint 12 · Rediseño visual

**Fecha:** 2026-11-30 (plan e implementación) · **Rama:** `sprint/12-diseno-visual` · **Criterios de la rúbrica:** 3 (interfaz Compose y Material 3) y 5 (uso responsable de la IA)

### Por qué
La app funciona y usa datos reales, pero su aspecto sigue siendo el Material 3 por defecto con la paleta azul de la maqueta de la UT1. El autor quiere una presentación visual propia y distinta. Para no improvisar el diseño, este sprint usa una **skill de diseño para Claude Code** y una imagen de referencia.

### Investigación: qué skill usar
Estrellas consultadas el 2026-11-30 en la API de GitHub:

| Skill | ★ | ¿Sirve para Jetpack Compose? | Conclusión |
|---|---|---|---|
| **UI/UX Pro Max** (`nextlevelbuilder/ui-ux-pro-max-skill`, MIT) | 156k | ✅ Guías específicas `--stack jetpack-compose` | **Elegida.** Es la skill independiente con más estrellas, y su buscador local de estilos, paletas, tipografías y reglas de UX funciona sin conexión |
| frontend-design (`anthropics/skills`) | 202k* | ❌ Pensada para web | *Las estrellas son de todo el repositorio de Anthropic, no de esta skill |
| Taste Skill (`Leonxlnx/taste-skill`) | 124k | ❌ React, Vue, Tailwind… | Solo web |
| Impeccable (`pbakaus/impeccable`, Apache-2.0) | 119k | ✅ Con `Platform: android` revisa el código Compose | Posible revisión final del diseño |
| material-3-skill (`hamen`) | 1,6k | ✅ Solo Compose | Muy específica, pero con poca comunidad |

**Instalación:** la skill se copió en `StudioApp/.claude/skills/ui-ux-pro-max/` (a nivel de proyecto y versionada, para que quede trazable), junto con su licencia MIT y sin la carpeta de tests. Antes se revisaron sus scripts: son Python sin dependencias y no se conectan a internet. **No añade ninguna dependencia a la app**: es una herramienta para el desarrollo, no código que se compile.

### Referencia visual
![Referencia 1](capturas/referencias/ref1.jpg)

De la referencia (`ref1`) se toma lo siguiente:
- Fondo gris cálido claro.
- Tarjetas blancas muy redondeadas, sin borde y con una sombra mínima.
- **Acento verde salvia**, con una tarjeta destacada rellena de ese color.
- **Rejilla tipo *bento*** de métricas, con cifras grandes y su etiqueta pequeña encima.
- Mini gráficas (*sparklines*) y un **indicador semicircular** de porcentaje.
- Saludo personal en la cabecera ("Hello, …") y chips pequeños de variación (+2,45 %).

### Qué propuso la skill
1. `--design-system` con la consulta general **no encajó**: proponía un tema oscuro con *glassmorphism* y estructura de landing page. Su propio protocolo dice que, si el resultado no corresponde, se repita la búsqueda por dominio.
2. Búsquedas por dominio:
   - `--domain style`: **Bento Box Grid** (tarjetas modulares de varios tamaños, radio 16–24, fondo neutro, sombras muy suaves) y Soft UI.
   - `--domain color`: perfil **"Sage neutral"** (fondo `#F5F5F0`, tarjeta blanca).
   - `--domain typography`: pareja **Outfit + Work Sans** ("Geometric Modern").
   - `--stack jetpack-compose`: colores siempre desde `colorScheme`, textos desde `MaterialTheme.typography`, tokens centralizados en el tema y nada fijo en los componentes.

### Sistema de diseño propuesto
Contrastes calculados con la fórmula WCAG; todos son ≥ 4,5 : 1.

| Token | Claro | Uso | Contraste |
|---|---|---|---|
| `background` | `#EEEDE8` | Fondo gris cálido | — |
| `surface` | `#FFFFFF` | Tarjetas | — |
| `primary` | `#4E7360` (salvia) | Botones, tarjeta destacada, FAB | 5,32 con blanco |
| `primaryContainer` / `on…` | `#DCE7DF` / `#23402F` | Chips y elemento seleccionado del menú | 8,96 |
| `onBackground` | `#1C1F1D` | Texto principal | 14,18 |
| `onSurfaceVariant` | `#626763` | Texto secundario | 4,92 sobre el fondo |
| OK (texto / fondo) | `#2F6B47` / `#E3EEE6` | Estado y chip | 5,32 |
| Lento | `#8A4B06` / `#F8EBD3` | | 5,77 |
| Caído | `#A3261B` / `#FBE4E1` | | 6,06 |

- **Formas:** tarjetas de 20 dp, botones y chips de 12 dp, sin borde. La separación la dan el fondo y una elevación mínima.
- **Tipografía:** Outfit para títulos y cifras, y Work Sans para el texto, empaquetadas en `res/font` (licencia OFL, sin descargar nada en tiempo de ejecución).
- **Modo oscuro:** la misma familia de colores sobre `#1A1D1B` (salvia claro `#9CC3AA`, contraste 8,74).

### Cambios por pantalla
- **Panel:**
  - Cabecera con saludo ("Hola, Yeison" y "N proyectos monitorizados").
  - Una fila *bento* de resumen: una tarjeta salvia con el **uptime medio** y tarjetas blancas para OK, caídos y avisos SSL, que sustituyen a los chips actuales.
  - Tarjetas de sitio con el nuevo estilo.
- **Detalle:**
  - **Indicador semicircular** con el uptime de 30 días, dibujado con `Canvas`.
  - Métricas en rejilla *bento*.
  - **Mini gráfica** con los ms de las últimas comprobaciones, que ya están en la tabla `comprobaciones`. Haría falta una consulta nueva en el DAO.
- **Formulario y Acerca de:** campos y botones con las nuevas formas y colores. La estructura no cambia.
- **Drawer:** el elemento seleccionado se marca con `primaryContainer` salvia.

### Ampliación del plan (2026-11-30, tras aprobar la propuesta)
El autor aprobó la paleta, las formas y la tipografía, y añadió tres cosas:

**1. Segunda referencia (`ref2`), una interfaz móvil.** El autor la ve "muy simple y muy genérica", así que no se copia tal cual: se toma su **estructura** y se adapta a la paleta salvia ya aprobada.

![Referencia 2](capturas/referencias/ref2.jpg)

| En `ref2` | En StudioApp |
|---|---|
| Título grande en dos líneas y botones redondos en vez de barra superior | Panel: "Tus proyectos", con ☰ y ↻ como botones circulares |
| Tarjeta "Upcoming appointment" | Tarjeta "Última comprobación · hace N min" |
| Rejilla 2×2 de fichas con su mini gráfica (unas rellenas de color, otras neutras) | Resumen con **datos reales**: uptime medio (rellena de salvia, con arco), respuesta media (barras con los ms de cada sitio), sitios caídos y el SSL que caduca antes (anillo). No se dibujan ondas decorativas que no salgan de datos |
| Detalle: cifra enorme y pastilla "Normal" | Detalle: los **ms** de la última comprobación en grande y una pastilla con el estado |
| Gráfica de área con marcador y etiqueta | Gráfica de los ms del **historial real** (tabla `comprobaciones`), con la última comprobación marcada |
| Average · Minimum · Maximum | Media · mínimo · máximo de los ms del periodo |
| Selector Hourly / Daily / Monthly / Yearly | `SegmentedButton` 24 h · 7 días · 30 días (la ventana del uptime) |

**2. Pantalla "Vista previa" (hero de cada web).** Es una pantalla pequeña que carga la web en un `WebView` del sistema, sin librerías nuevas, para ver la parte superior de la página (el *hero*). Se abre desde el Detalle, donde también aparece una miniatura que no reacciona a toques, y tiene un botón "Abrir en el navegador". Se descartan los servicios externos de capturas de pantalla porque necesitan una API key y envían las URL a un tercero.

**3. Solo dominios propios.** En la app se dejan los proyectos publicados en dominio propio (`.com`, `.es`, `.org`) y se quitan los subdominios públicos `*.vercel.app`. Quedan **6 proyectos**: `yeistudio.com` (propio), `emekicafes.com`, `dragocafe.es`, `keyroncerrajeros.es`, `cerrajeroeficaz24h.com` y `renovaexp.org`, que el autor añadió durante la sesión. Se hace en los datos del emulador y en el SQL de recarga de `ESTADO.md`. La validación del formulario no cambia.

### Plan de commits
1. `docs: plan del Sprint 12 e instalación de la skill UI/UX Pro Max` ✅
2. `feat(tema): paleta salvia, formas y tipografía Outfit/Work Sans` ✅
3. `feat(datos): historial por periodo y resumen del Panel` + tests
4. `feat(ui): Panel con cabecera grande y resumen 2×2 (ref2)`
5. `feat(ui): Detalle con gráfica del historial, media/mín./máx. y selector de periodo`
6. `feat(ui): pantalla Vista previa del hero con WebView`
7. `style(ui): Formulario, Drawer y Acerca de con el nuevo tema`
8. `docs: capturas antes/después, README, AI log y ESTADO`

### Definition of Done del sprint
- [x] Ningún color ni tamaño de texto fijo en los componentes: todo sale de `MaterialTheme` o de `StudioTema.estados`.
- [x] Contraste ≥ 4,5 : 1 en claro y en oscuro, y estados siempre con texto, no solo con color.
- [x] Capturas antes y después del Panel, el Detalle y el Formulario en **API 33**. *(API 26: pendiente, ver ESTADO.md.)*
- [x] Tests en verde (**40** unitarios y **13** instrumentados en API 33) y Lint sin errores.

### Qué se hizo (commits)
| Commit | Contenido |
|---|---|
| `docs: plan del Sprint 12 e instalación de la skill UI/UX Pro Max` | Investigación de skills, skill en `.claude/skills/`, referencia `ref1` y propuesta de diseño |
| `feat(tema): paleta salvia, formas y tipografía Outfit/Work Sans` | `Color.kt`, `Theme.kt` (`Shapes`, `LocalColoresEstado`), `Type.kt` con fuentes variables; los componentes dejan de usar constantes de color globales |
| `docs: ampliación del plan…` | `ref2`, vista previa del hero, solo dominios propios |
| `feat(datos): historial por periodo y resumen del Panel` | `ComprobacionDao.historialDesde`, `Periodo`, `ResumenTiempos`, `cambiarPeriodo`, campos nuevos de `PanelUiState`; `HistorialTest` (6) y un test instrumentado |
| `feat(ui): Panel con cabecera grande y resumen 2x2 (ref2)` | `BotonCircular`, `FichaResumen`, `Graficos.kt` (arco, anillo, barras), `FilterChip`, tarjetas sin borde |
| `feat(ui): Detalle con gráfica del historial…` | Cifra grande + pastilla, `GraficaArea`, media/mín./máx., `SegmentedButton` |
| `feat(ui): pantalla Vista previa del hero con WebView` | Ruta `vista_previa/{sitioId}`, `WebHero`, `VistaPreviaScreen`, tarjeta en el Detalle |
| `style(ui): Formulario, Drawer y Acerca de…` | Secciones sin borde y botón tipo píldora |
| `chore: limpiar textos y ChipResumen sin uso…` | 17 textos sin uso fuera (aviso `UnusedResources` de Lint) y comparativas |

### Decisiones
- **La paleta de `ref2` (lima) no se usa;** se adapta su estructura a la paleta salvia ya aprobada. El autor la consideraba "muy simple y muy genérica".
- **Ningún gráfico decorativo sin datos.** `ref2` dibuja ondas de ejemplo. Aquí cada gráfico sale de un dato real del ViewModel: uptime medio, ms por sitio, estado por sitio, días de SSL e historial de `comprobaciones`.
- **Sin librerías nuevas.** Los gráficos se dibujan con `Canvas` y el rayo es un vector propio, para no añadir `material-icons-extended`. La vista previa usa el `WebView` del sistema y no un servicio de capturas, que pediría API key y enviaría las URL a un tercero.
- **`OutlinedTextField` y el Checkbox "Monitorizado" se mantienen** porque los cita la rúbrica. Solo "Solo caídos" pasa a `FilterChip`.
- **El Detalle deja de repetir** estado y última respuesta en la rejilla: ya están arriba, en grande.
- **Colores de estado en un `CompositionLocal`**, porque Material 3 no tiene roles semánticos para ok/lento/caído y antes no cambiaban en modo oscuro.

### Verificación (Pixel 7 API 33, 4 GB de RAM)
![Antes y después](capturas/comparativas/sprint12_antes_despues_panel_detalle.png)

![Vista previa, formulario y modo oscuro](capturas/comparativas/sprint12_nuevo.png)

| Prueba | Resultado |
|---|---|
| Panel con los 6 dominios propios tras dos comprobaciones | ✅ Uptime medio 100 %, respuesta media 220 ms, 6/6 responden, SSL más próximo 42 días |
| Detalle de `emekicafes.com`: gráfica de 24 h y media/mín./máx. | ✅ 975 / 182 / 1768 ms (la 1.ª comprobación es en frío) |
| Selector 24 h · 7 días · 30 días | ✅ Recarga el historial (cubierto también por `HistorialTest`) |
| Vista previa de `keyroncerrajeros.es` | ✅ Hero real cargado, sin ANR; "Abrir en el navegador" |
| Modo oscuro (`cmd uimode night yes`) | ✅ Panel y Detalle legibles con la paleta salvia clara |
| Unitarios | ✅ **40/40** (antes 34) |
| Instrumentados en API 33 | ✅ **13/13** (`ComprobacionDaoTest` 5, `MigracionTest` 1, `SitioDaoTest` 7) |
| Lint | ✅ 0 errores (solo avisos de versiones nuevas, decisión del Sprint 8) |

| Formulario | Drawer | Acerca de | Detalle (parte inferior) |
|---|---|---|---|
| ![](capturas/app/sprint12_api33_formulario.png) | ![](capturas/app/sprint12_api33_drawer.png) | ![](capturas/app/sprint12_api33_acerca_de.png) | ![](capturas/app/sprint12_api33_detalle_inferior.png) |

### Problemas encontrados
1. **ANR al abrir el Detalle con una miniatura `WebView`.** El logcat mostró "Input dispatching timed out… Waited 5004ms": el primer `WebView` de la app inicializa Chromium en el hilo principal. Se quitó la miniatura del Detalle, que ahora tiene una tarjeta que abre la Vista previa, y en la Vista previa el `WebView` se crea después del primer frame. Después: sin ANR.
2. **Título "Tus proyectos" partido en "proyecto / s"** porque la tarjeta de la última comprobación era demasiado ancha. Ahora es más estrecha (`widthIn(max = 150.dp)`), con la hora arriba y el "hace…" debajo.
3. **Emulador lento y "System UI isn't responding".** El AVD tenía 2 GB de RAM y había otro emulador abierto. Por petición del autor se subió a **4 GB de RAM, 4 núcleos y GPU `host`** (`config.ini`, con copia de seguridad `config.ini.bak-sprint12`).
4. `FontVariation` sigue marcada como experimental en Compose: se añadió `@OptIn(ExperimentalTextApi::class)`. Funciona desde API 26.
5. La primera compilación falló al guardar la caché de configuración de Gradle (`JdkImageInput`). Se compiló con `--no-configuration-cache`; el código no tenía nada que ver.

### Cómo explicarlo en la defensa
- **"¿Por qué un `CompositionLocal` para los colores de estado?"** `MaterialTheme.colorScheme` no tiene "ok/lento/caído". Con `staticCompositionLocalOf` el tema da una versión clara o una oscura, y los componentes la leen igual que `MaterialTheme`. Antes eran constantes y en modo oscuro no cambiaban.
- **"¿De dónde salen los gráficos?"** De `Canvas` (`drawArc`, `drawRoundRect`, `Path` con `cubicTo`), y los datos vienen del ViewModel. La pantalla no calcula nada: `PanelUiState` trae `uptimeMedio` y `tiemposMs`, y `DetalleUiState.Exito` trae `historial` y `resumen`.
- **"¿Cómo funciona el selector de periodo?"** `cambiarPeriodo` vuelve a consultar `historialDesde(sitioId, ahora - ventana)` y recalcula `ResumenTiempos`. El periodo se guarda en el ViewModel para no perderlo al volver de Editar.
- **"¿Por qué el `WebView` se crea tarde?"** Por el ANR del problema 1: crear el primer `WebView` bloquea el hilo principal. Se pinta antes la pantalla con un indicador de carga.

### Arreglo posterior: vistas previas en blanco o sin hero (`fix/12-vista-previa`)
**Informe del autor:** "hay alguna vista previa que no carga y la de yeistudio empieza en la segunda sección".

**Reproducción** (las 6 vistas previas en API 33): `dragocafe.es` salía **en blanco**, `yeistudio.com` empezaba en "Resultados reales" (la 2.ª sección) y, al revisarlo, `emekicafes.com` también empezaba en su 2.ª sección ("Encuentra tu café").

**Diagnóstico** (con un registro temporal de la consola y de `evaluateJavascript`):
| Dato medido en el WebView | yeistudio.com | dragocafe.es |
|---|---|---|
| `innerHeight` / `scrollY` | 624 / **0** (no estaba desplazada) | 624 / 0 |
| Primera sección | clase `h-dvh`, altura calculada **0 px** | marco `.dv-frame{height:100dvh}` → página de **0 px** de alto |
| `CSS.supports('height','100dvh')` | true | true |

1. **Primera hipótesis: fallo del WebView 109 con `dvh`.** Se probó un parche JavaScript que cambiaba `dvh` por `vh` en las hojas de estilo. La traza confirmó los cambios (`cambios=2`), pero la sección **seguía midiendo 0**: también `vh` valía 0. Hipótesis descartada y parche retirado.
2. **Causa real (de la app):** `AndroidView` crea el `WebView` con `LayoutParams` **`WRAP_CONTENT`**. Con alto `WRAP_CONTENT`, Chromium ajusta la página a su contenido y calcula las unidades de pantalla (`vh`, `dvh`, `svh`) como **0**. Las webs que dimensionan el hero con `100dvh`/`100vh` se quedan sin él.
3. **Arreglo:** una línea en `WebHero`, `layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)`. Ahora el WebView tiene un alto fijo (el del marco) y las unidades de pantalla funcionan.

![Antes y después del arreglo](capturas/comparativas/sprint12_fix_vista_previa.png)

**Verificación:** las 6 webs (`yeistudio.com`, `dragocafe.es`, `emekicafes.com`, `keyroncerrajeros.es`, `cerrajeroeficaz24h.com`, `renovaexp.org`) muestran su hero en API 33.

**Lección para la defensa:** al meter una `View` clásica en Compose con `AndroidView`, hay que fijar sus `LayoutParams` si la vista depende de su tamaño. Un `WebView` con `WRAP_CONTENT` no tiene alto de pantalla para la página. También: medir antes de parchear, porque la primera hipótesis, que parecía obvia, era falsa.


---

## Sprint 13 · Salud web

**Fecha:** 2026-11-30 (plan e implementación) · **Rama:** `sprint/13-salud-web` · **Criterios de la rúbrica:** 1 (lógica en ViewModel/Repository), 2 (Room: tercera tabla, relación 1-1 y migración 2→3), 3 (interfaz) y 5 (pruebas)

### Por qué
Hasta ahora StudioApp responde a **"¿mi web está viva?"**: estado, ms, SSL y uptime. Un freelance necesita además saber **"¿qué le falta a cada web de mis clientes?"**. En la sesión del 30/11 se analizaron a mano las 6 webs del autor y aparecieron problemas reales que nadie había visto:
- `dragocafe.es` no tiene título, ni descripción, ni imagen para redes, ni idioma. En Google y al compartirla en WhatsApp sale sin nombre ni vista previa.
- `emekicafes.com` tiene 16 imágenes sin texto alternativo (`alt`): un lector de pantalla no puede describirlas.
- 5 de las 6 webs solo envían 1 de las 6 cabeceras de seguridad recomendadas; solo `renovaexp.org` envía las 6.

### Qué aporta
1. **Una revisión automática de cada web en cada comprobación**, sin servicios externos ni claves: sale de la misma petición que ya hacemos más tres peticiones pequeñas (`robots.txt`, `sitemap.xml` y la versión `http://`).
2. **Una lista de tareas concreta**, como "Falta la descripción" o "16 imágenes sin `alt`", en lugar de una nota abstracta.
3. **El stack de cada proyecto** (Next.js, Astro, Tailwind, Vercel…), útil cuando se mantienen muchas webs de clientes.
4. **Para la asignatura:** una tercera tabla de Room con relación 1-1, una migración 2→3 probada y lógica pura cubierta por tests unitarios.

### Qué se mide (y por qué)
| Bloque | Comprobación | Por qué importa | Puntos |
|---|---|---|---|
| **Tecnología** | Framework y librerías por "huellas" en el HTML (`/_next/` → Next.js, `/_astro/` → Astro, `wp-content` → WordPress, `--tw-` → Tailwind…) y hosting por las cabeceras (`x-vercel-id` → Vercel, `cf-ray` → Cloudflare…) | Saber con qué está hecha cada web sin abrir el repositorio | Informativo, no puntúa |
| **SEO** (45) | `<title>` presente | Es el texto azul de Google | 10 |
| | Título de 60 caracteres o menos | Google corta los títulos más largos | 5 |
| | `<meta name="description">` | Texto bajo el título en Google | 10 |
| | `og:image` | Imagen al compartir en WhatsApp o redes | 5 |
| | Datos estructurados (JSON-LD schema.org) | Resultados enriquecidos: horario, valoraciones, FAQ | 5 |
| | `robots.txt` válido | Indica a los buscadores qué indexar | 5 |
| | `sitemap.xml` válido | Lista de páginas para los buscadores | 5 |
| **Seguridad** (35) | 6 cabeceras: `Strict-Transport-Security`, `Content-Security-Policy`, `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy`, `Permissions-Policy` | Protegen frente a degradar a http, inyección de scripts, *clickjacking* y fugas de datos | 5 cada una |
| | `http://` redirige a `https://` | Nadie debería entrar por una conexión sin cifrar | 5 |
| **Accesibilidad** (20) | `<html lang="…">` | El lector de pantalla elige la voz y el idioma correctos | 5 |
| | `<meta name="viewport">` | Sin ella, la web no se adapta al móvil | 5 |
| | Imágenes con `alt` | Proporcional: 10 × (imágenes con `alt` / total) | 10 |

**Límites, dichos en la app y en la defensa:**
- Es un análisis del HTML que envía el servidor, no un Lighthouse completo.
- Una web que pinta todo con JavaScript puede declarar menos cosas en el HTML inicial.
- El **lenguaje del servidor** no se puede saber con fiabilidad desde fuera; se muestra el framework, que sí deja huella.

### Diseño técnico
- **Red:** `HttpComprobadorSitio` mide los ms igual que antes, hasta el código de respuesta. Después lee las cabeceras y el HTML (máximo 1,5 MB) y hace las tres peticiones extra. El análisis va en `ResultadoComprobacion.analisis`; si algo falla es `null` y el estado del sitio no se ve afectado.
- **Lógica pura y testeable, sin Android:**
  - `AnalizadorWeb`: cabeceras + HTML → datos (expresiones regulares, sin librerías nuevas como jsoup).
  - `SaludWeb`: datos → puntuación por bloque y lista de `Problema` (cada uno con su texto en `strings.xml`).
- **Room:** tabla nueva `analisis` (`AnalisisEntity`), con `sitioId` como clave primaria y `@ForeignKey` CASCADE a `sitios`. Es una relación **1-1**: solo se guarda el último análisis de cada sitio. `AnalisisDao` con `@Upsert`. **Migración 2→3** escrita a mano, esquema `3.json` y test con `MigrationTestHelper`.
- **Repositorio:** `registrarComprobacion` guarda el análisis en la **misma transacción** que el resto de la comprobación.
- **Interfaz:**
  - Detalle: nueva tarjeta **"Salud web"** con nota de 0 a 100 (anillo), una barra por bloque, chips del stack, lista de problemas y fecha del análisis.
  - Panel: ficha ancha **"Salud web media"** con una barra por sitio y el número de avisos.

### Plan de commits
1. `docs: plan del Sprint 13 (salud web)` *(este)*
2. `feat(red): AnalizadorWeb y SaludWeb (tecnología, SEO, seguridad, accesibilidad)` + tests unitarios
3. `feat(datos): tabla analisis 1-1, DAO y migración 2→3` + tests instrumentados
4. `feat(red): análisis dentro de la comprobación y guardado en la transacción` + tests
5. `feat(ui): tarjeta Salud web en el Detalle y ficha en el Panel`
6. `docs: verificación con las 6 webs, README, arquitectura, AI log y ESTADO`

### Definition of Done del sprint
- [x] Al pulsar ↻, cada web guarda su análisis, y el Detalle muestra stack, nota y problemas.
- [x] Los problemas detectados en las 6 webs coinciden con la revisión manual de esta sesión.
- [x] La migración 2→3 conserva los sitios y el historial (test y prueba real en el emulador).
- [x] Tests unitarios del analizador y de la puntuación; tests instrumentados del DAO y de la migración; Lint sin errores y sin textos fijos.

### Qué se hizo (commits)
| Commit | Contenido |
|---|---|
| `docs: plan del Sprint 13 (salud web)` | Por qué, qué aporta, tabla de comprobaciones y puntos, diseño y DoD |
| `feat(red): AnalizadorWeb y SaludWeb…` | `AnalisisEntity`, `AnalizadorWeb` (cabeceras + HTML → datos), `SaludWeb` (puntuación y problemas), `SaludWebTest` (9) |
| `feat(datos): tabla analisis 1-1, DAO y migración 2→3` | `AnalisisDao` (`@Upsert`), BD versión 3, `MIGRACION_2_3`, `3.json`, `MigracionTest` (2→3 y 1→2→3), `AnalisisDaoTest`; migración real en el emulador |
| `feat(red): análisis dentro de la comprobación…` | Primera integración: análisis en la misma petición, repositorio, ViewModels, `FakeAnalisisDao` |
| `feat(red): análisis en segunda fase; sitemap desde robots.txt y http→https por Socket` | Correcciones de la verificación real (ver Problemas). *Este commit incluyó también la interfaz (`SaludWebCard`, ficha del Panel y textos), que estaba prevista como commit aparte.* |

### Decisiones
- **Solo se guardan datos medidos, no la nota.** La puntuación la calcula `SaludWeb` al pintar. Si cambian los criterios, no hay que migrar la BD y los análisis guardados siguen valiendo.
- **Relación 1-1 con `sitioId` como clave primaria.** Solo interesa el último análisis y `@Upsert` lo sustituye. El historial ya lo cubre la tabla `comprobaciones`.
- **Medir y analizar en dos fases.** Los ms son el dato principal de la app y no deben mezclarse con nuestro propio tráfico. Primero se miden todos los sitios y se guarda (el semáforo se actualiza enseguida); después se analiza cada web.
- **Lo que no se pudo comprobar (`null`) ni suma ni cuenta como problema.** Así un fallo de red puntual no acusa a una web de no tener `robots.txt`.
- **Sin librerías nuevas.** Se usan expresiones regulares en lugar de jsoup y un `Socket` para http://. Es suficiente para leer el `<head>` y los atributos sencillos; el límite queda dicho en la propia tarjeta.
- **No se abre el tráfico sin cifrar (*cleartext*) a toda la app** (ver Problemas, 1).

### Verificación (Pixel 7 API 33, las 6 webs reales)
| Web | Nota | SEO | Seguridad | Accesibilidad | Stack detectado | Problemas |
|---|---|---|---|---|---|---|
| dragocafe.es | **25** | 0/45 | 10/35 | 15/20 | Google Fonts · Vercel | 8: sin título, descripción, og:image, schema, robots, sitemap, idioma; faltan 5 cabeceras |
| emekicafes.com | **73** | 45/45 | 10/35 | 18/20 | Astro · Vercel | 2: faltan 5 cabeceras; **16 imágenes sin `alt`** |
| yeistudio.com | **75** | 45/45 | 10/35 | 20/20 | Next.js · React · Tailwind · Vercel | 1: faltan 5 cabeceras |
| keyroncerrajeros.es | **75** | 45/45 | 10/35 | 20/20 | Tailwind · Google Fonts · Vercel | 1: faltan 5 cabeceras |
| cerrajeroeficaz24h.com | **75** | 45/45 | 10/35 | 20/20 | Tailwind · Google Fonts · Vercel | 1: faltan 5 cabeceras |
| renovaexp.org | **100** | 45/45 | 35/35 | 20/20 | Vite · Vercel | Ninguno |

**Coincide con la revisión manual del plan:** dragocafe sin SEO, emekicafes con 16 imágenes sin `alt`, y cinco webs que solo envían HSTS. El Panel muestra **"Salud web media 71/100 · 13 avisos"**, que cuadra con la tabla: (25+73+75+75+75+100)/6 = 70,5 → 71, y 8+2+1+1+1 = 13.

![Salud web](capturas/comparativas/sprint13_salud_web.png)

| Prueba | Resultado |
|---|---|
| Migración real 2→3 en el emulador | ✅ `user_version` 2 → 3; 6 sitios y 39 comprobaciones intactos; tabla `analisis` creada |
| Unitarios | ✅ **56/56** (antes 40): `SaludWebTest` 11, más 5 de repositorio y ViewModels en `ComprobacionTest` |
| Instrumentados en API 33 | ✅ **17/17**: `AnalisisDaoTest` 2, `MigracionTest` 3, `ComprobacionDaoTest` 5, `SitioDaoTest` 7 |
| Lint | ✅ 0 errores (solo avisos de versiones nuevas) |

### Problemas encontrados en la verificación real
1. **`redirigeHttps` salía `null` en las 6 webs.** Desde Android 9, `HttpURLConnection` bloquea el tráfico sin cifrar (*cleartext*) y la petición a `http://` fallaba siempre. Se podía permitir con una `network_security_config`, pero eso rebaja la seguridad de **todas** las conexiones de la app (también las del WebView). Se pregunta con un `HEAD` por un `Socket` al puerto 80: una sola línea, sin datos del usuario, y solo se lee el código y la cabecera `Location`. Después: `true` en las 6.
2. **emekicafes.com aparecía sin sitemap.** Astro publica `sitemap-index.xml` y no `sitemap.xml`, y lo anuncia en `robots.txt` (`Sitemap: …`). Ahora se usa esa URL si existe.
3. **Tailwind no se detectaba** en keyron ni en cerrajeroeficaz, que lo enlazan como `dist/tailwind.css`. Se amplió la huella y se añadió un test con el HTML real.
4. **¿El análisis inflaba los ms?** Tras integrarlo, los sitios salían "Lentos" (1-2 s). Primero se separó en dos fases, que es el diseño correcto en cualquier caso, y se volvió a medir: siguió igual. Después se midió la red con `ping` desde el emulador: media de 231-335 ms con picos de 490 ms, frente a 28 ms desde el PC. **La causa es la red del emulador**, no la app; una petición HTTPS necesita varios viajes de ida y vuelta (DNS, TCP, TLS, respuesta).

### Cómo explicarlo en la defensa
- **"¿Por qué una tercera tabla y no columnas en `sitios`?"** Son datos de otra naturaleza (un análisis con su fecha) que pueden no existir. Con una tabla 1-1 y CASCADE, `sitios` no se llena de columnas que casi siempre están vacías, y la migración 2→3 no toca los datos existentes.
- **"¿Cómo sabe la app con qué está hecha una web?"** Por huellas: rutas y variables que deja cada framework en el HTML (`/_next/`, `/_astro/`, `--tw-`…) y cabeceras del servidor (`x-vercel-id`, `cf-ray`). El lenguaje del servidor no se ve desde fuera; el framework, sí.
- **"¿Por qué un Socket para http://?"** Por la política de *cleartext* de Android (problema 1): la alternativa era desactivar una protección para toda la app.
- **"¿Qué pasa si una web tarda o falla en el análisis?"** Cada dato no comprobado queda en `null`, no puntúa ni cuenta como problema, y el estado del sitio no cambia: el análisis va después de medir y por separado.

### Cierre de la sesión del 30/11
- Al terminar, la unidad externa `E:` (donde está el proyecto) se desconectó y el emulador se cerró. Mientras tanto no se pudo abrir el repositorio.
- Tras reconectarla se comprobó con `git status` y `git fetch`: árbol limpio y `main` igual que `origin/main` (`fd2f62b`). No se perdió ningún cambio, porque el Sprint 13 ya estaba fusionado y subido.
- **Lección:** subir (*push*) al cerrar cada sprint protege el trabajo frente a fallos del disco externo. Se añade el aviso a la chuleta de `ESTADO.md`.

---

## Sprint 14 · Precarga de los proyectos propios

**Fecha:** 2026-12-04 · **Rama:** `sprint/14-datos-propios`

### Por qué
Al abrir el proyecto en otro PC con un emulador nuevo, la app mostraba otra vez los 5 sitios inventados de los mockups (`tienda-ana.es`, `app-reservas.io`…). Los 6 dominios propios solo existían en la base de datos del emulador antiguo, cargados a mano con SQL. `DatosEjemplo.onCreate` se ejecuta **solo cuando se crea la BD**, así que en un dispositivo nuevo, o tras desinstalar la app, siempre volvían los genéricos.

### Qué cambia
| Cambio | Archivo | Commit |
|---|---|---|
| La precarga inserta los 6 dominios propios (yeistudio.com como favorito) en estado `DESCONOCIDO` y sin métricas | `data/local/DatosEjemplo.kt` | `feat(data): precargar los 6 dominios propios en lugar de los sitios de los mockups` |

- **Sin métricas inventadas.** Antes se precargaban ms, uptime, SSL, dominio y deploy de mentira para que el Panel se pareciera al mockup. Desde los Sprints 11 y 13 esos datos son reales, así que solo se guarda lo que el usuario escribiría en el formulario. Lo demás aparece al pulsar ↻.
- **No hace falta migración:** el esquema no cambia. Las instalaciones que ya existen conservan sus datos; solo afecta a las BD nuevas.
- **Los tests no cambian:** ninguno usa la precarga (cada test inserta sus propios datos).

### Verificación
| Prueba | Resultado |
|---|---|
| `assembleDebug` + `lintDebug` | ✅ compila, 0 errores |
| Instalar, borrar los datos (`pm clear`) y abrir | ✅ el Panel muestra "6 sitios", todos "Pendiente de la primera comprobación", yeistudio.com como favorito |

### Cómo explicarlo en la defensa
- **"¿Por qué al principio había datos inventados?"** Para comprobar que el Panel reproducía el mockup 01 antes de tener comprobaciones reales. Cuando la app empezó a obtener los datos reales, ya no tenía sentido inventarlos.
- **"¿Por qué no aparecen si ya tengo la app instalada?"** Porque `RoomDatabase.Callback.onCreate` solo se ejecuta al crear el archivo de la BD, no en cada arranque. Para verlos hay que borrar los datos de la app o reinstalarla.

### Cambio de equipo
- El proyecto está ahora en `D:` (antes en la unidad externa `E:`) y lo abre otro usuario de Windows. Git lo rechazaba por *dubious ownership*; se arregló con `git config --global --add safe.directory <ruta>`.
- Este PC no tiene los AVD `Pixel_API33` ni `Pixel_Small_API26`. Se usa un emulador con API 37, que **no trae `sqlite3`**: para tocar la BD a mano hay que copiarla al PC (`adb exec-out run-as … cat`), editarla con Python y volver a subirla.

---

## Sprint 15 · Favicons en las tarjetas y logo de la app

**Fecha:** 2026-12-04 · **Rama:** `sprint/15-favicons-y-logo`

### Por qué
- En el Panel, todas las tarjetas empezaban por el mismo punto de color: para reconocer una web había que leer su nombre. Con el favicon de cada web se distinguen de un vistazo.
- La app seguía con el icono provisional del Sprint 0 (tarjeta azul con semáforo). El autor ha diseñado su logo ("S.App") y se usa como icono de la app y en "Acerca de".

### Qué cambia
| Cambio | Archivos |
|---|---|
| Tabla **`favicons`** (1-1 con `sitios`, CASCADE), `FaviconDao` (`@Upsert`, `momento`, `observarTodos`) y **migración 3→4** | `data/local/FaviconEntity.kt`, `FaviconDao.kt`, `AppDatabase.kt`, `app/schemas/…/4.json` |
| Elección del mejor icono a partir del HTML (lógica pura, con tests) | `data/network/Favicons.kt` |
| Conversión a PNG cuadrado de 96 px: PNG/ICO/JPG/WebP con `BitmapFactory`, SVG con **AndroidSVG** | `data/network/RasterizadorIcono.kt`, `libs.versions.toml` |
| `favicon(url)` en `ComprobadorSitio`: lee el HTML, prueba hasta 4 iconos y devuelve el primero válido | `data/network/ComprobadorSitio.kt` |
| `necesitaFavicon` (no tiene o tiene más de 7 días), `guardarFavicon` (en transacción) y `favicons: Flow<Map<Int, ByteArray>>` | `data/repository/SitioRepository.kt` |
| La fase 2 del ↻ (y "Reintentar" en el Detalle) descarga el favicon si hace falta; el Panel lo recibe en `PanelUiState.favicons` | `SitiosViewModel.kt`, `DetalleSitioViewModel.kt` |
| La tarjeta muestra el favicon con el **punto del semáforo en la esquina**; sin favicon, el círculo de siempre | `ui/components/SitioCard.kt` |
| Icono adaptativo con el logo (fondo crema `#FAF8ED`, capa `monochrome` para los iconos temáticos de Android 13+) | `res/mipmap-*/ic_launcher_foreground.png`, `ic_launcher_monochrome.png`, `mipmap-anydpi/*.xml`, `values/colors.xml` |
| Logo en "Acerca de", con una versión clara para el modo oscuro (`drawable-night-nodpi`) | `res/drawable-nodpi/logo_studioapp.png`, `res/drawable-night-nodpi/logo_studioapp.png`, `AcercaDeScreen.kt` |

### Decisiones
- **El punto del semáforo no desaparece, se mueve.** El punto no era decorativo: indica si la web está OK, lenta o caída (y TalkBack lo lee). Se queda como un punto pequeño en la esquina del favicon, con un borde del color de la tarjeta.
- **Guardar el icono en Room y no en una carpeta:** así se ve sin conexión (mockup 05), se borra solo con el sitio (CASCADE) y llega al Panel por el mismo `Flow` reactivo. Son unos 2-10 KB por web.
- **Tabla aparte y no una columna en `analisis`:** el análisis se sustituye entero en cada ↻ con `@Upsert`; si una vez fallara la descarga del icono, se perdería. En su tabla, solo se escribe cuando hay un icono nuevo.
- **`FaviconEntity` es `class`, no `data class`:** el `equals` de una data class compara un `ByteArray` por referencia, no por contenido (Lint lo avisa con `ArrayInDataClass`).
- **Solo se descarga si no hay icono o tiene más de 7 días:** un favicon casi nunca cambia; así el ↻ no hace peticiones de más.
- **Por qué AndroidSVG:** keyroncerrajeros.es y renovaexp.org solo publican su favicon en SVG, y Android no sabe decodificar SVG. AndroidSVG es pequeña y solo dibuja SVG sobre un `Canvas`. Se descartó Coil (cargador de imágenes completo, con su propia caché) porque aquí basta con convertir el icono una vez y guardarlo. También se descartó el servicio de favicons de Google, para no depender de un tercero ni enviarle los dominios.
- **Orden de preferencia** (ver `Favicons`): PNG de 96 px o más (el más grande) → SVG → PNG pequeños → .ico → `/favicon.ico` por defecto. Para una tarjeta de 44 dp hace falta nitidez; un .ico de 32 px se vería borroso.
- **Logo:** se recortó de la imagen original y se le quitó el fondo calculando la transparencia de cada píxel (mezcla del fondo con la tinta negra o con el verde), sin halos en los bordes. En el icono adaptativo el logo ocupa 58 dp de los 108 dp del lienzo, para caber en el círculo seguro de 66 dp que respetan todas las máscaras de los fabricantes.

### Verificación
| Prueba | Resultado |
|---|---|
| Migración real 3→4 en el emulador (instalar encima) | ✅ `user_version` 3 → 4; 6 sitios, historial y análisis intactos; tabla `favicons` creada |
| ↻ con las 6 webs | ✅ 6 favicons: yeistudio y emekicafes (apple-touch-icon 180 px), dragocafe y cerrajeroeficaz24h (PNG 192 px), keyroncerrajeros y renovaexp (SVG) |
| Segundo ↻ | ✅ no se vuelven a descargar (tienen menos de 7 días) |
| Unitarios | ✅ **69/69** (antes 56): `FaviconsTest` 10, más 3 en `ComprobacionTest` |
| Instrumentados (emulador API 37) | ✅ **19/19**: `MigracionTest` 5 (nuevos 3→4 y 1→4) |
| Lint | ✅ 0 errores (solo los avisos de versiones nuevas de siempre) |
| Icono en el cajón de apps y "Acerca de" en claro y oscuro | ✅ |

| Panel con favicons | Acerca de (claro) | Acerca de (oscuro) | Icono de la app |
|---|---|---|---|
| ![](capturas/app/sprint15_api37_panel_favicons.png) | ![](capturas/app/sprint15_api37_acerca_logo_claro.png) | ![](capturas/app/sprint15_api37_acerca_logo_oscuro.png) | ![](capturas/app/sprint15_api37_icono_launcher.png) |

### Problemas encontrados en la verificación real
1. **keyroncerrajeros.es no traía icono.** Su favicon es relativo (`href="favicon.svg"`) y la página no redirige, así que su URL queda sin `/` final: `https://keyroncerrajeros.es`. La clase `URI` de Java une mal esa combinación y daba `https://keyroncerrajeros.esfavicon.svg`. Se añade la `/` cuando la ruta está vacía, con un test para este caso.
2. **Primera prueba sin iconos:** el toque automático en ↻ cayó fuera del botón porque la lista estaba desplazada, y no se lanzó la comprobación (no era un fallo de la app). Se confirmó con logs temporales, que se quitaron después.

### Ajuste: logo en el menú lateral (rama `fix/15-logo-menu`)
A petición del autor, el avatar circular "YB" de la cabecera del menú lateral se sustituye por el logo (64 dp de alto, con la misma versión clara en modo oscuro). Se borra el texto `drawer_iniciales`, que se había quedado sin usar. Compila, Lint 0 errores, comprobado en claro y oscuro.

![Menú lateral con el logo](capturas/app/sprint15_api37_menu_logo.png)

### Cómo explicarlo en la defensa
- **"¿De dónde saca la app el favicon?"** Del HTML de la web: las etiquetas `<link rel="icon">` y `<link rel="apple-touch-icon">`. Si no hay ninguna, prueba `/favicon.ico`, que es donde lo buscan los navegadores.
- **"¿Por qué una cuarta tabla y una migración?"** Para que el icono se vea sin conexión y se borre con el sitio. Cambiar el esquema obliga a subir la versión y escribir la migración; nunca `fallbackToDestructiveMigration`, que borraría los sitios del usuario.
- **"¿Cómo se ve un SVG si Android no lo entiende?"** AndroidSVG lo dibuja en un `Canvas` sobre un `Bitmap` de 96×96 y se guarda como PNG. A partir de ahí todos los iconos son PNG iguales y la tarjeta no distingue el formato original.
- **"¿Cómo cambia el logo en modo oscuro?"** Hay dos archivos con el mismo nombre en `drawable-nodpi` y `drawable-night-nodpi`; Android elige solo según el modo del sistema, sin código.

---

## Sprint 16 · "Copiar arreglo" de las cabeceras de seguridad

**Fecha:** 2026-12-04 · **Rama:** `sprint/16-copiar-arreglo`

### Por qué
La Salud web (Sprint 13) detecta problemas, pero no dice cómo se arreglan. El más repetido en las webs del autor es **"Faltan 5 de las 6 cabeceras de seguridad"** (yeistudio, emekicafes, dragocafe, keyroncerrajeros y cerrajeroeficaz24h solo envían HSTS). El arreglo es siempre el mismo bloque de configuración, así que la app puede generarlo.

Es también el **primer paso hacia automatizar el mantenimiento**, la evolución que quiere el autor: hoy el usuario copia y pega el arreglo; más adelante, la app (o un asistente con MCP) podría abrir un Pull Request con exactamente este contenido. Ver "Líneas futuras" en el README.

### Qué cambia
| Cambio | Archivos |
|---|---|
| `Arreglos.cabeceras(analisis)`: genera el código con las cabeceras que faltan, en el formato del hosting detectado (Vercel → `vercel.json`, Netlify → `_headers`, otro → lista "Nombre: valor"). Lógica pura | `data/network/Arreglos.kt` |
| Botón **"Ver arreglo"** debajo del problema "Faltan N cabeceras", solo si hay algo que generar | `ui/components/SaludWebCard.kt` |
| Diálogo con instrucciones, el código (monoespaciada, desplazamiento horizontal), aviso de la CSP y botón **Copiar** → "✓ Copiado" | `ui/components/ArregloDialog.kt`, `strings.xml` |
| 7 tests con los casos de las webs del autor | `test/…/data/ArreglosTest.kt` |

### Decisiones
- **Solo las 5 cabeceras con valor universal.** `Content-Security-Policy` es la lista de sitios desde los que la web puede cargar scripts, fuentes e imágenes; la de renovaexp.org permite Google Fonts e `images.higgs.ai` porque las usa. Copiada a otra web, el navegador bloquearía sus recursos y la dejaría rota. Por eso no se genera, y el diálogo explica por qué hay que escribirla a mano. Con las otras 5, la seguridad sube a **30/35** (no a 35).
- **Valores:** los de renovaexp.org, con dos ajustes prudentes. `X-Frame-Options: SAMEORIGIN` en lugar de `DENY`: frena igual el *clickjacking*, pero no rompe los iframes de la propia web. `Strict-Transport-Security: max-age=63072000` sin `includeSubDomains` ni `preload`: esas opciones afectan a todos los subdominios y no se deshacen rápido.
- **Diálogo antes de copiar, y no copia directa:** el usuario ve qué va a pegar en su web antes de hacerlo. Además, el diálogo explica dónde pegarlo, cosa que no cabe en un botón.
- **`LocalClipboard`** (API actual de Compose, `suspend`) en lugar de `LocalClipboardManager`, que está obsoleta. Android 13+ muestra su propia vista previa al copiar; el botón cambia a "Copiado" para todas las versiones y lo anuncia a TalkBack (`liveRegion`).
- **Sin cambios en la BD ni permisos:** el arreglo se calcula con el análisis que ya está guardado.

### Verificación
| Prueba | Resultado |
|---|---|
| Unitarios | ✅ **76/76** (antes 69): `ArreglosTest` 7 |
| Lint | ✅ 0 errores, sin avisos nuevos |
| Emulador API 37, keyroncerrajeros.es (75/100, seguridad 10/35) | ✅ "Ver arreglo" → `vercel.json` con las 4 que faltan (HSTS ya la tiene) y aviso de CSP → Copiar → "✓ Copiado" y vista previa del portapapeles de Android con el JSON |
| renovaexp.org (las 6 cabeceras) | ✅ No muestra el botón (cubierto por test) |

![Copiar arreglo: tarjeta, diálogo y copiado](capturas/app/sprint16_api37_copiar_arreglo.png)

### Problema encontrado
- **Error de compilación por un comentario:** el KDoc de la función de Netlify contenía la ruta `/*` (barra + asterisco), y Kotlin admite comentarios anidados, así que lo interpretó como el inicio de otro comentario ("Unclosed comment"). Se reescribió el comentario sin esa secuencia.

### Cómo explicarlo en la defensa
- **"¿Por qué no se genera la Content-Security-Policy?"** Porque depende de los recursos de cada web; una genérica puede romperla. La app prefiere un arreglo parcial seguro a uno completo que rompa la web.
- **"¿Cómo sabe en qué formato dárselo?"** Por el hosting detectado en el análisis (cabeceras `x-vercel-id`, `x-nf-request-id`…): cada plataforma configura las cabeceras en un archivo distinto.
- **"¿Cómo se comprueba que el arreglo funcionó?"** Tras publicar, "Reintentar" vuelve a analizar la web: el problema desaparece y la nota sube (keyron: de 75 a 95).

---

## Sprint 17 · Entrega: pruebas finales y capturas de la versión entregada

**Fecha:** 2026-12-06 · **Rama:** `sprint/17-entrega` · **Equipo:** portátil (proyecto en `E:`, AVD `Pixel_API33` y `Pixel_Small_API26`)

### Por qué
El código estaba terminado desde el Sprint 16, pero las evidencias de la entrega se habían quedado atrás:
- Las capturas del README eran del **Sprint 9**: diseño inicial y sitios de los mockups. No enseñaban el rediseño, la Salud web, los favicons, el logo ni "Ver arreglo".
- En **API 26** solo se habían pasado los 7 tests de `SitioDaoTest`. Los de `ComprobacionDaoTest`, `AnalisisDaoTest` y `MigracionTest`, y las migraciones 3→4, solo se habían probado en API 33 y API 37.

La rúbrica pide pruebas y capturas **en 2 AVD como mínimo** (criterio 5), así que este sprint cierra ese hueco sin tocar el código de la app.

### Problemas al empezar
| Problema | Causa | Solución |
|---|---|---|
| Android Studio: **"SDK location not found"** | `local.properties` (fuera de Git) apuntaba al SDK del PC nuevo (`C:\Users\Usuario\…`), el último que abrió el proyecto del disco externo | `sdk.dir=C\:/Users/yeiso/AppData/Local/Android/Sdk`. Lint exige escapar los dos puntos (`C\:`); si no, da un error `PropertyEscape`. Apuntado en la chuleta de `ESTADO.md` y en el README §1 |
| Emuladores bloqueados | El **Pixel 9 API 37** de Android Studio ocupaba 5,8 GB de RAM y dejaba ~2 GB libres | El autor lo cerró. Los AVD se arrancaron **de uno en uno** y en frío |
| API 26 se quedaba trabado (0 tests ejecutados) | Poca RAM para el AVD (2 GB) | `Pixel_Small_API26` subido a **3 GB de RAM, 512 MB de heap y GPU del host** (copia en `config.ini.bak-sprint17`). Tras el cambio arranca en frío en 50 s |
| `INSTALL_FAILED_ALREADY_EXISTS` en API 26 | Paquete de test de una pasada anterior | `adb uninstall com.yeison.studioapp.test` y `… studioapp` antes de los tests |

### Verificación
| Prueba | Resultado |
|---|---|
| Compilación + Lint | ✅ `assembleDebug` y `lintDebug`: 0 errores |
| Unitarios (copia en ruta ASCII) | ✅ **76/76** |
| Instrumentados **API 26** (Pixel 4a, Android 8.0) | ✅ **19/19**: `SitioDaoTest` 7, `ComprobacionDaoTest` 5, `MigracionTest` 5 (1→2, 2→3, 3→4, 1→3, 1→4), `AnalisisDaoTest` 2 |
| Instrumentados **API 33** (Pixel 7, Android 13) | ✅ **19/19** |
| Recorrido en los 2 AVD con los 6 dominios reales | ✅ Panel, comprobación ↻, Detalle con gráfica, Salud web, "Ver arreglo", Vista previa, formulario, menú lateral con el logo, Acerca de, horizontal, persistencia tras `force-stop`, icono en el cajón de apps |
| Modo oscuro (API 33) | ✅ Panel, tarjetas, Detalle y menú (logo en versión clara) |
| Sin conexión (API 33, `svc wifi/data disable`) | ✅ Aviso "Sin conexión. Mostramos la última copia guardada…", ↻ y "Reintentar" desactivados, datos desde Room |

![Tests instrumentados en los 2 AVD](capturas/tests/sprint17_instrumentados_api26_api33.png)

![Panel final en los 2 AVD frente al mockup](capturas/comparativas/entrega_01_panel.png)

Comparativas nuevas en `capturas/comparativas/entrega_*.png`, y las capturas sueltas (29) en `capturas/entrega/`. El README §4 enseña ahora las de la versión entregada; las de los Sprints 9-13 quedan en un desplegable como historial.

### Observación
- **Vista previa de yeistudio.com en API 26:** muestra otra sección de la web ("Tu negocio, conectado y medible…", el producto NFC) en lugar del hero del portfolio que sale en API 33. Con `curl` se comprobó que el servidor envía **el mismo HTML** con el *user agent* de Android 8 y con el de Android 13, así que la diferencia la produce el JavaScript de la web al ejecutarse en el WebView antiguo de Android 8. La app y su WebView hacen lo mismo en las dos versiones. Si se quiere que se vea igual, el arreglo va en la web, no en la app.
- **Los ms del emulador no son los reales** (ya documentado): 700-1200 ms en frío y 110-130 ms en caliente.

### Cómo explicarlo en la defensa
- **"¿En qué dispositivos lo has probado?"** En Pixel 4a con API 26, la versión mínima de la app, pantalla estrecha y navegación de 3 botones, y en Pixel 7 con API 33. Los 19 tests instrumentados pasan en los dos, y la tabla de pruebas del README tiene capturas de ambos.
- **"¿Qué prueban los tests instrumentados?"** Que Room funciona en un Android real: CRUD, que el `Flow` emite tras cada cambio, que los datos siguen al cerrar y reabrir la BD, el borrado en cascada y que cada migración conserva los datos (`MigrationTestHelper`).
