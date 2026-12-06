# StudioApp — MVP (UT2 · PGL · 2º DAM)

App Android para freelancers y agencias pequeñas que centraliza el estado de sus sitios web y aplicaciones desplegadas: **disponibilidad, tiempo de respuesta, caducidad del certificado SSL y del dominio, y último despliegue**. Es el MVP de la idea presentada en la UT1 (allí con el nombre provisional *yeiStuido*).

| | |
|---|---|
| **Tecnologías** | Kotlin · Jetpack Compose (Material 3) · MVVM · Room · Navigation Compose · Corrutinas y Flow |
| **SDK** | minSdk 26 (Android 8.0, según el análisis de la UT1) · targetSdk / compileSdk 37 |
| **Repositorio** | https://github.com/yeisonbedoy-crypto/StudioApp |
| **Autor** | Yeison Bedoya · 2º DAM · CIFP Villa de Agüimes |

![Panel: mockup UT1 frente a la app en dos emuladores](docs/capturas/comparativas/entrega_01_panel.png)

---

## Índice
1. [Cómo ejecutar](#1-cómo-ejecutar)
2. [Qué hace la app](#2-qué-hace-la-app)
3. [Alcance de los mockups de la UT1 implementado en el MVP](#3-alcance-de-los-mockups-de-la-ut1-implementado-en-el-mvp)
4. [Comparativa Mockup UT1 vs app (dos AVD)](#4-comparativa-mockup-ut1-vs-app-dos-avd)
5. [Arquitectura](#5-arquitectura)
6. [Cumplimiento de la rúbrica](#6-cumplimiento-de-la-rúbrica)
7. [Pruebas](#7-pruebas)
8. [Uso de IA (AI Log)](#8-uso-de-ia-ai-log)
9. [Metodología y documentación](#9-metodología-y-documentación)

---

## 1. Cómo ejecutar
1. Abrir la carpeta `StudioApp` en Android Studio y esperar a que Gradle sincronice.
2. Ejecutar la configuración **app** (▶) en un emulador o móvil con **Android 8.0 (API 26) o superior**.
3. La primera vez, la base de datos se crea con **los 6 dominios reales del autor** (yeistudio.com, emekicafes.com, dragocafe.es, keyroncerrajeros.es, cerrajeroeficaz24h.com y renovaexp.org). Así la app tiene contenido real desde el principio. Con ↻ se comprueban todos.

> Si Android Studio muestra **"SDK location not found"**, `local.properties` apunta al SDK de otro ordenador (el archivo no está en Git). Hay que corregir la línea `sdk.dir=C\:/Users/<usuario>/AppData/Local/Android/Sdk` y hacer *File → Sync Project with Gradle Files*.

Tests:
- **Unitarios** (ViewModels, validación, formatos): clic derecho en `app/src/test` → *Run Tests*.
- **Instrumentados** (Room en el emulador): clic derecho en `app/src/androidTest` → *Run Tests*.

> ⚠️ Si la ruta del proyecto contiene caracteres no ASCII (tildes, `º`), los tests unitarios pueden fallar con `ClassNotFoundException`. Es un problema conocido del entorno, no del código (ver [bitácora, Sprint 2](docs/BITACORA.md)). En una ruta sin tildes pasan todos.

## 2. Qué hace la app
| Función | Dónde |
|---|---|
| Ver todos los sitios con **semáforo** (verde/ámbar/rojo + texto), ms de respuesta y avisos de caducidad | Panel |
| **Resumen 2×2** con datos reales (Sprint 12): uptime medio, respuesta media, cuántos responden y SSL más próximo, con mini gráficos; tarjeta "Última comprobación" | Panel |
| **Buscar** por nombre y filtrar **"Solo caídos"** (`FilterChip`) | Panel |
| Marcar **Monitorizado** (Checkbox), **favorito** (sube arriba) y **borrar** con confirmación | Tarjeta del Panel |
| **Favicon de cada web** en su tarjeta, con el punto del semáforo en la esquina; se guarda en Room y se ve sin conexión (Sprint 15) | Tarjeta del Panel |
| **Comprobar ahora** todos los sitios monitorizados (petición HTTP real, en paralelo) | Botón ↻ del Panel |
| **Detalle**: ms en grande con pastilla de estado, **gráfica del historial** con media/mínimo/máximo y selector **24 h · 7 días · 30 días** (Sprint 12), y métricas de uptime, SSL, dominio y último deploy | Detalle |
| **Vista previa del hero**: la web real en un `WebView` dentro de un marco de móvil, con "Abrir en el navegador" (Sprint 12) | Detalle → Vista previa |
| **Salud web** (Sprint 13): nota de 0 a 100 (SEO, seguridad y accesibilidad), stack detectado (framework y hosting) y lista de problemas concretos de cada web | Detalle · ficha "Salud web media" del Panel |
| **Copiar arreglo** (Sprint 16): para "Faltan N cabeceras de seguridad", genera el código que las añade en el formato del hosting (`vercel.json`, `_headers` de Netlify o lista) y lo copia al portapapeles | Detalle → Salud web → "Ver arreglo" |
| **Caducidad del SSL automática:** se lee del certificado del sitio al comprobarlo (Sprint 11) | ↻ y Reintentar |
| **Uptime real de 30 días** calculado con el historial de comprobaciones, con la nota "según N comprobaciones" (Sprint 11) | Detalle |
| **Reintentar comprobación** de un sitio | Detalle |
| **Alta y edición** con validación (URL `https://`, fechas `AAAA-MM-DD` o calendario) | Formulario |
| **Modo sin conexión:** banner con la antigüedad de los datos y comprobaciones desactivadas; Room actúa de caché | Panel y Detalle |
| Menú lateral y pantalla **Acerca de**, los dos con el logo de la app (versión clara en modo oscuro) | Drawer |
| **Icono de la app** con el logo propio "S.App" (icono adaptativo + capa monocroma para Android 13+) (Sprint 15) | Escritorio del móvil |

## 3. Alcance de los mockups de la UT1 implementado en el MVP
| Mockup UT1 | Estado | Comentario |
|---|---|---|
| **01 · Lista con semáforo** | ✅ Implementado | Fiel al mockup (chips, punto de estado, subtítulo, ms). Se añadió a cada tarjeta una fila con Checkbox, favorito y borrar, que pide la rúbrica, y el buscador. |
| **02 · Detalle de sitio caído** | ✅ Implementado | Rejilla de métricas en monoespaciada, colores de aviso, etiqueta de estado y botón "Reintentar comprobación" con petición real. Se apila en 1 columna en pantallas estrechas, como se planificó en la UT1. |
| **05 · Sin conexión** | ✅ Implementado | Banner ámbar con los minutos desde la última copia; los datos salen de Room. |
| **Formulario de alta/edición** | ➕ Añadido | No existía en los mockups, pero es imprescindible para introducir sitios. Sigue el mismo estilo visual. |
| **Drawer + Acerca de** | ➕ Añadido | Navegación global de la fase 6 y maquetación estática de la fase 1. |
| **03 · Permiso de notificaciones** | ⏳ Pospuesto | Sin notificaciones en segundo plano no tiene sentido pedirlo. El Manifest no declara `POST_NOTIFICATIONS` para no pedir permisos que no se usan. |
| **04 · Desbloqueo biométrico** | ⏳ Pospuesto | Requiere `androidx.biometric`; no es objetivo de la UT2. |
| **06 · Widget** | ⏳ Pospuesto | Requiere Glance/AppWidget y leer la BD fuera de la app. |
| **Comprobación periódica (WorkManager)** | ⏳ Pospuesto | La comprobación ya está aislada en `ComprobadorSitio`, así que un `Worker` podría reutilizarla. |
| **Variante tableta** | 🟡 Parcial | La interfaz se adapta al ancho (rejilla, `weight`, scroll); no hay diseño lista-detalle de dos paneles. |
| **Barra inferior "Sitios · Avisos · Ajustes"** (maqueta HTML) | 🔄 Sustituida | Se usa `ModalNavigationDrawer` (fase 6), que deja toda la altura para la lista y no se ve en el PNG de Figma. |
| **Datos reales: SSL y uptime** (mockup 02) | ✅ Sprint 11 | La caducidad SSL sale del certificado y el uptime de una segunda tabla de Room (`comprobaciones`). Probado con los 9 proyectos reales del autor. |
| **Salud web: tecnología, SEO, seguridad y accesibilidad** | ✅ Sprint 13 | Revisión del HTML y las cabeceras en cada comprobación, sin servicios externos. Fuera de alcance: notas de PageSpeed/Lighthouse (necesitan la API de Google) y el lenguaje del servidor, que no se puede saber desde fuera. |
| **Diseño visual propio** | ✅ Sprint 12 | La paleta azul de la maqueta UT1 se sustituye por una identidad propia (salvia, Outfit + Work Sans, rejilla 2×2). La información de los mockups se mantiene: semáforo con texto, ms, métricas, avisos y sin conexión. Desde este sprint solo se monitorizan dominios propios (`.com`, `.es`, `.org`). |
| **Copiar arreglo de las cabeceras de seguridad** | ✅ Sprint 16 | Primer paso de la app hacia el mantenimiento: además de detectar, propone el arreglo. Content-Security-Policy no se genera (depende de cada web y una genérica podría romperla). |
| **Automatizar el mantenimiento** (abrir un Pull Request con el arreglo, revisar la preview de Vercel desde la app y aprobar; MCP de GitHub y Vercel o uno propio de StudioApp; crear páginas desde la app) | ⏳ Línea futura | Necesita un pequeño backend para no guardar en el móvil tokens con permiso de escritura en los repositorios. El generador de arreglos del Sprint 16 se reutilizaría tal cual. |
| **Caducidad del dominio y último deploy automáticos** | ⏳ Mejora futura | El dominio necesitaría RDAP (el `.es` no lo ofrece) y el deploy, la API de Vercel/Netlify/GitHub con un token guardado cifrado. Hoy se escriben en el formulario. |

## 4. Comparativa Mockup UT1 vs app (dos AVD)
Emuladores planificados en la UT1: **Pixel 4a · API 26** (versión mínima, pantalla estrecha, navegación de 3 botones) y **Pixel 7 · API 33** (perfil estándar).

> **Capturas de la versión entregada** (06/12/2026, Sprint 17), con los 6 dominios reales: estas son las que valen para la entrega. Debajo se mantienen las de sprints anteriores como historial de la evolución.

### 01 · Lista con semáforo
El semáforo es el punto de color en la esquina del favicon, acompañado del texto del estado para lectores de pantalla. El color de los ms también cambia según el estado.

![Panel](docs/capturas/comparativas/entrega_01_panel.png)

![Resumen del Panel](docs/capturas/comparativas/entrega_01b_resumen.png)

### 02 · Detalle de un sitio
![Detalle](docs/capturas/comparativas/entrega_02_detalle.png)

### 05 · Modo sin conexión
Sin red, el Panel muestra el aviso con la antigüedad de la copia guardada en Room, y los botones de comprobar se desactivan.

![Sin conexión](docs/capturas/comparativas/entrega_05b_sin_conexion.png)

### Salud web y "Ver arreglo"
![Salud web y Ver arreglo](docs/capturas/comparativas/entrega_03_salud_arreglo.png)

### Pantallas añadidas en la UT2 (vista previa, formulario, menú lateral con el logo y Acerca de)
![Pantallas API 26](docs/capturas/comparativas/entrega_04_pantallas_api26.png)

![Pantallas API 33](docs/capturas/comparativas/entrega_04_pantallas_api33.png)

### Modo oscuro
![Modo oscuro](docs/capturas/comparativas/entrega_05_oscuro.png)

### Rotación, persistencia e icono
![Horizontal](docs/capturas/comparativas/entrega_06_horizontal.png)

![Persistencia e icono](docs/capturas/comparativas/entrega_07_persistencia_icono.png)

Todas las capturas sueltas de la entrega: [`docs/capturas/entrega/`](docs/capturas/entrega).

---

#### Historial: capturas de sprints anteriores

<details>
<summary>Ver la evolución (Sprints 9 a 13)</summary>

### 01 · Lista con semáforo (Sprint 9, diseño inicial)
![Panel](docs/capturas/comparativas/final_01_panel.png)

### 02 · Detalle de un sitio caído (Sprint 9)
![Detalle](docs/capturas/comparativas/final_02_detalle.png)

### 05 · Modo sin conexión (Sprint 9)
![Sin conexión](docs/capturas/comparativas/final_05_sin_conexion.png)

### Pantallas añadidas en la UT2 (Sprint 9)
![Formulario, Drawer y Acerca de](docs/capturas/comparativas/final_formulario_drawer.png)

### Salud web (Sprint 13)
En cada comprobación, la app revisa el HTML y las cabeceras de cada web: **tecnología** (framework y hosting), **SEO**, **seguridad** y **accesibilidad**. Muestra una nota de 0 a 100 y la lista de problemas concretos. Con las webs del autor encontró, por ejemplo, que dragocafe.es no tiene título ni descripción, y que emekicafes.com tiene 16 imágenes sin texto alternativo.

![Salud web](docs/capturas/comparativas/sprint13_salud_web.png)

### Rediseño visual (Sprint 12)
Identidad propia con la skill **UI/UX Pro Max** y dos referencias: paleta salvia, tipografía Outfit + Work Sans, rejilla 2×2 y gráficas con `Canvas`. Todos los datos que se dibujan son reales.

![Antes y después](docs/capturas/comparativas/sprint12_antes_despues_panel_detalle.png)

![Vista previa, formulario y modo oscuro](docs/capturas/comparativas/sprint12_nuevo.png)

### Proyectos reales del autor (Sprint 11)
Primera comprobación en frío (DNS + TLS, "Lento"), segunda en caliente (~0,7 s, OK) y Detalle con la caducidad SSL leída del certificado y el uptime real.

![Proyectos reales](docs/capturas/comparativas/sprint11_datos_reales.png)

### Rotación (horizontal, Sprint 9)
| Pixel 4a · API 26 | Pixel 7 · API 33 |
|---|---|
| ![](docs/capturas/final/api26_06_panel_horizontal.png) | ![](docs/capturas/final/api33_06_detalle_horizontal.png) |

Capturas del Sprint 9: [`docs/capturas/final/`](docs/capturas/final), y las de cada sprint en [`docs/capturas/app/`](docs/capturas/app).

</details>

## 5. Arquitectura
**MVVM por capas.** La interfaz solo pinta el estado y avisa de los eventos. Los ViewModels contienen la lógica y el estado. El repositorio es la única puerta a los datos. **Ningún `@Composable` accede al DAO ni a la base de datos.**

```
 UI (Compose)                 PanelScreen · DetalleSitioScreen · FormularioSitioScreen · AcercaDeScreen
   ▲ StateFlow / mutableStateOf          │ eventos (onClick, onValueChange…)
   │ collectAsStateWithLifecycle()       ▼
 ViewModel                    SitiosViewModel · DetalleSitioViewModel · SitioFormViewModel
   │ viewModelScope + corrutinas          ▲ creados por AppViewModelFactory (ViewModelProvider.Factory)
   ▼                                      │ con dependencias de StudioApplication (sin Hilt/Koin)
 Repositorio                  SitioRepository  ──────────────┐
   ▼                                                         ▼
 Datos   Room: SitioEntity · ComprobacionEntity (1-N) · AnalisisEntity (1-1) · FaviconEntity (1-1)   Red: HttpComprobadorSitio · ConectividadAndroid
         SitioDao · ComprobacionDao · AnalisisDao · FaviconDao · AppDatabase v4            Análisis: AnalizadorWeb · SaludWeb · Favicons
```

**Paquetes** (`com.yeison.studioapp`):
```
data/local       → SitioEntity, ComprobacionEntity, AnalisisEntity y FaviconEntity (@Entity), sus 4 DAO (@Dao), AppDatabase (Singleton, migraciones 1→2, 2→3 y 3→4), EstadoSitio, DatosEjemplo
data/network     → ComprobadorSitio (HTTP), Conectividad (estado de la red), AnalizadorWeb y SaludWeb (salud web, lógica pura), Favicons (elección del icono, lógica pura) y RasterizadorIcono (PNG/SVG → PNG)
data/repository  → SitioRepository
viewmodel        → SitiosViewModel, DetalleSitioViewModel (+ DetalleUiState), SitioFormViewModel (+ SitioFormState), Historial (Periodo, ResumenTiempos), AppViewModelFactory
navigation       → Ruta (sealed class), AppNavHost (NavHost + ModalNavigationDrawer)
ui/screens       → PanelScreen, DetalleSitioScreen, VistaPreviaScreen, FormularioSitioScreen, AcercaDeScreen
ui/components    → SitioCard, MetricaCard, Ficha (FichaResumen, BotonCircular), Graficos (Canvas), WebHero, AppDrawer, StudioTopBar, EstadoVisual, BannerAviso
ui/theme         → paleta salvia clara/oscura, colores de estado (LocalColoresEstado), formas, Outfit + Work Sans (Sprint 12)
util             → Formatos (fechas y horas con java.time)
```

Explicación detallada de cada clase y de los flujos (CRUD, navegación con parámetros, comprobación, sin conexión): **[docs/ARQUITECTURA.md](docs/ARQUITECTURA.md)**.

## 6. Cumplimiento de la rúbrica
| Criterio | Cómo se cumple | Dónde |
|---|---|---|
| **1. Persistencia con Room (25 %)** | `@Entity` `sitios`, `@Dao` con INSERT / `Flow` / UPDATE (Checkbox, favorito, edición) / DELETE, `AppDatabase` Singleton, repositorio. Persistencia comprobada forzando el cierre en los dos AVD y con test instrumentado. **Sprint 11:** segunda tabla `comprobaciones` relacionada (`@ForeignKey` CASCADE + `@Index`), **migración 1→2** sin pérdida de datos (`MigrationTestHelper` y prueba real), transacción `withTransaction`. **Sprint 13:** tercera tabla `analisis` con relación **1-1** (`sitioId` como clave primaria y foránea, CASCADE), `@Upsert` y **migración 2→3** (test 2→3 y 1→2→3, más prueba real). **Sprint 15:** cuarta tabla `favicons` (1-1, `BLOB`) y **migración 3→4** (test 3→4 y 1→…→4, más prueba real). | `data/local`, `data/repository`, `SitioDaoTest`, `ComprobacionDaoTest`, `AnalisisDaoTest`, `MigracionTest` |
| **2. MVVM y Factory (25 %)** | 3 ViewModels con `StateFlow` (`stateIn`) y `mutableStateOf`, `viewModelScope`, `withContext(Dispatchers.IO)`. `AppViewModelFactory` inyecta repositorio, comprobador y conectividad. La UI nunca toca Room. | `viewmodel/`, `ViewModelsTest` |
| **3. Navegación (20 %)** | `sealed class Ruta` con rutas simples y `detalle/{sitioId}`, `editar/{sitioId}` y `vista_previa/{sitioId}` (`navArgument` `IntType`, `crearRuta(id)`). `ModalNavigationDrawer` con hamburguesa y corrutinas. Card → detalle por id; `popBackStack()`. | `navigation/` |
| **4. Compose y fidelidad (20 %)** | `LazyColumn` + `Card` (con `key`), `OutlinedTextField`, `Checkbox`, `Text`, `Scaffold`/`TopAppBar`, `DatePickerDialog`, `FilterChip`, `SegmentedButton`, `Canvas`. Diseño propio (Sprint 12) sobre la estructura de la maqueta UT1, con contrastes WCAG ≥ 4,5:1 en claro y oscuro. **0 textos fijos**: todo en `strings.xml` (con plurales). Sin tamaños rígidos: `weight`, scroll y rejilla adaptable. | `ui/`, `res/values/strings.xml` |
| **5. Pruebas y entrega (10 %)** | Pruebas en 2 AVD (API 26 y 33) con capturas de la versión final, **19/19 tests instrumentados en los dos AVD** y 76/76 unitarios (06/12/2026), Lint sin errores, código por paquetes, `.gitignore` sin `build`/`.gradle`, historial de commits progresivo (un sprint por rama). | §7, [bitácora](docs/BITACORA.md) |

## 7. Pruebas
| Tipo | Qué cubre | Resultado |
|---|---|---|
| **Instrumentados** `SitioDaoTest` (7) | CRUD, orden, reactividad del `Flow`, **persistencia** al cerrar y reabrir la BD | ✅ 7/7 en API 26 y ✅ 7/7 en API 33 |
| **Instrumentados** `ComprobacionDaoTest` (5) + `AnalisisDaoTest` (2) + `MigracionTest` (5) · Sprints 11-15 | Conteos del historial, purga de 30 días, borrado en **cascada**, historial por periodo, análisis 1-1 con `@Upsert`, **migraciones 1→2, 2→3, 3→4, 1→2→3 y 1→…→4** conservando los datos | ✅ 12/12 en API 26 y ✅ 12/12 en API 33 |
| **Total instrumentados** (versión entregada, 06/12/2026) | Los 19 tests de las 4 clases | ✅ **19/19 en API 26** y ✅ **19/19 en API 33** |
| **Unitarios** (76) | ViewModels con DAO falso, Factory, validación del formulario, formatos de fecha, comprobación HTTP, modo sin conexión, **SSL y uptime**, historial por periodo, media/mín./máx., resumen del Panel, **analizador y puntuación de salud web**, **elección y renovación del favicon**, **generación del arreglo de cabeceras** | ✅ 76/76 (06/12/2026) |
| **Manuales en emulador** (protocolo P1–P14) | Arranque, alta, validación, Checkbox, favorito, detalle por id, edición, borrado, persistencia tras forzar el cierre, rotación, Drawer, atrás, comprobación real, sin conexión | ✅ (tabla completa en la [bitácora, Sprint 9](docs/BITACORA.md)) |
| **Android Lint** | Recursos, textos, accesibilidad | ✅ 0 errores |

**Versión entregada (Sprint 17):**

![Tests instrumentados en API 26 y API 33](docs/capturas/tests/sprint17_instrumentados_api26_api33.png)

![Tests unitarios](docs/capturas/tests/sprint17_unitarios.png)

Evidencias de sprints anteriores:

| Tests API 26 (Sprint 9) | Tests API 33 (Sprint 1) | ViewModels (Sprint 2) |
|---|---|---|
| ![](docs/capturas/tests/sprint9_SitioDaoTest_api26.png) | ![](docs/capturas/tests/sprint1_SitioDaoTest_api33.png) | ![](docs/capturas/tests/sprint2_ViewModelsTest.png) |

## 8. Uso de IA (AI Log)
**Herramienta:** Claude (Anthropic), a través de Claude Code en VS Code.

**Para qué se usó:**
- **Análisis y planificación:** resumir los PDFs de la actividad y de las fases 1-7 en un documento maestro (rúbrica, arquitectura, plan de sprints, preguntas de defensa).
- **Generación de código** por capas, siguiendo el plan: Room, ViewModels, Factory, navegación, pantallas Compose y comprobación HTTP. Todo el código va comentado para poder explicarlo.
- **Tests:** instrumentados del DAO, unitarios con dobles (DAO, comprobador y conectividad falsos).
- **Resolución de errores:** KSP incompatible con el Kotlin integrado de AGP 9, JRE sin `jlink`, ruta con caracteres no ASCII, DNS del emulador (resuelto en el Sprint 11 arrancando el AVD en frío con `-dns-server`), un falso positivo de conectividad en `onLost`, conflicto de versiones de kotlinx-serialization con `room-testing`.
- **Salud web (Sprint 13):** propuesta de los datos que se podían extraer (probada a mano con las 6 webs), analizador y puntuación con tests, tabla 1-1 y migración 2→3; en la verificación real encontró 3 fallos (*cleartext* de Android, sitemap de Astro, huella de Tailwind) y descartó con `ping` que el análisis inflara los ms.
- **Diseño (Sprint 12):** búsqueda de skills de diseño por estrellas y compatibilidad con Compose; instalación y uso de **UI/UX Pro Max** (MIT, en `.claude/skills/`) para elegir estilo, paleta y tipografía a partir de dos referencias del autor; cálculo de contrastes WCAG; diagnóstico de un ANR del primer `WebView`.
- **Pruebas y evidencias:** crear los AVD, automatizar recorridos en el emulador (uiautomator + adb), capturas y comparativas.
- **Documentación:** bitácora por sprint, este README y la guía de arquitectura.

**Criterio de uso:** la IA propone y escribe; el autor decide el alcance y el diseño, revisa el código y debe poder defender cada parte. Las decisiones que eran del autor (nombre de la app, trabajo individual, ejecución en el emulador, barra inferior, ruta del proyecto) quedaron registradas como tales.

Registro detallado por tarea y sprint: **[docs/AI_LOG.md](docs/AI_LOG.md)**.

## 9. Metodología y documentación
Trabajo **incremental por sprints, de abajo arriba** (datos → lógica → navegación → pantallas → extras → calidad → pruebas → entrega). Cada sprint se hizo en su rama `sprint/N-nombre`, con commits pequeños y descriptivos, compilación y pruebas antes de fusionar en `main` con `--no-ff`.

| Sprint | Contenido | Estado |
|---|---|---|
| 0 | Proyecto, dependencias, Manifest, Git | ✅ |
| 1 | Datos: Entity, DAO, Database, Repository | ✅ 7/7 tests |
| 2 | ViewModels + Factory | ✅ tests unitarios |
| 3 | Navegación: sealed class, NavHost, Drawer | ✅ |
| 4 | Panel (mockup 01) | ✅ |
| 5 | Formulario alta/edición | ✅ |
| 6 | Detalle (mockup 02) | ✅ |
| 7 | Comprobación real y modo sin conexión (mockups 01, 02, 05) | ✅ |
| 8 | Calidad (Lint, recursos, modo oscuro) | ✅ |
| 9 | Pruebas en 2 AVD | ✅ API 26 + API 33 |
| 10 | Entrega: README y guía de arquitectura | ✅ |
| 11 | Datos reales: SSL del certificado, historial + uptime, migración 1→2 | ✅ 34 unitarios + 12 instrumentados |
| 12 | Rediseño visual (skill UI/UX Pro Max), gráfica del historial, vista previa del hero | ✅ 40 unitarios + 13 instrumentados |
| 13 | Salud web: tecnología, SEO, seguridad y accesibilidad; tabla 1-1 y migración 2→3 | ✅ 56 unitarios + 17 instrumentados |
| 14 | Precarga de los 6 dominios propios en lugar de los sitios de los mockups | ✅ |
| 15 | Favicons en las tarjetas (tabla 1-1 y migración 3→4) y logo de la app | ✅ 69 unitarios + 19 instrumentados |
| 16 | "Copiar arreglo" de las cabeceras de seguridad | ✅ 76 unitarios |
| 17 | Entrega: pruebas finales y capturas de la versión entregada en los 2 AVD | ✅ 76/76 unitarios + 19/19 instrumentados en API 26 y API 33 |

| Documento | Contenido |
|---|---|
| [docs/ESTADO.md](docs/ESTADO.md) | Dónde se quedó el trabajo y por dónde seguir (se actualiza cada sesión) |
| [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) | Cómo funciona cada capa y cada flujo, con las clases reales (guía para la defensa) |
| [docs/BITACORA.md](docs/BITACORA.md) | Diario por sprint: qué se hizo, decisiones, problemas, verificación y capturas |
| [docs/AI_LOG.md](docs/AI_LOG.md) | Registro de uso de IA |
| [docs/CONTEXTO_PROYECTO.md](docs/CONTEXTO_PROYECTO.md) | Documento maestro inicial: requisitos, rúbrica, idea UT1, plan y preguntas de defensa |
