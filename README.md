# StudioApp — MVP (UT2 · PGL · 2º DAM)

App Android para freelancers y agencias pequeñas que centraliza el estado de sus sitios web y aplicaciones desplegadas: **disponibilidad, tiempo de respuesta, caducidad del certificado SSL y del dominio, y último despliegue**. Es el MVP de la idea presentada en la UT1 (allí con el nombre provisional *yeiStuido*).

| | |
|---|---|
| **Tecnologías** | Kotlin · Jetpack Compose (Material 3) · MVVM · Room · Navigation Compose · Corrutinas y Flow |
| **SDK** | minSdk 26 (Android 8.0, según el análisis de la UT1) · targetSdk / compileSdk 37 |
| **Repositorio** | https://github.com/yeisonbedoy-crypto/StudioApp |
| **Autor** | Yeison Bedoya · 2º DAM · CIFP Villa de Agüimes |

![Panel: mockup UT1 frente a la app en dos emuladores](docs/capturas/comparativas/final_01_panel.png)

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
3. La primera vez la base de datos se crea con **5 sitios de ejemplo** (los mismos de los mockups) para ver la app con contenido.

Tests:
- **Unitarios** (ViewModels, validación, formatos): clic derecho en `app/src/test` → *Run Tests*.
- **Instrumentados** (Room en el emulador): clic derecho en `app/src/androidTest` → *Run Tests*.

> ⚠️ Si la ruta del proyecto contiene caracteres no ASCII (tildes, `º`), los tests unitarios pueden fallar con `ClassNotFoundException`. Es un problema conocido del entorno, no del código (ver [bitácora, Sprint 2](docs/BITACORA.md)). En una ruta sin tildes pasan todos.

## 2. Qué hace la app
| Función | Dónde |
|---|---|
| Ver todos los sitios con **semáforo** (verde/ámbar/rojo + texto), ms de respuesta y avisos de caducidad | Panel |
| Resumen **"4 OK · 1 caída · 1 aviso SSL"** y "Actualizado hace X min" | Panel |
| **Buscar** por nombre y filtrar **"Solo caídos"** | Panel |
| Marcar **Monitorizado** (Checkbox), **favorito** (sube arriba) y **borrar** con confirmación | Tarjeta del Panel |
| **Comprobar ahora** todos los sitios monitorizados (petición HTTP real, en paralelo) | Botón ↻ del Panel |
| **Detalle** con 6 métricas: estado, uptime, última respuesta, días para caducar SSL y dominio, último deploy | Detalle |
| **Caducidad del SSL automática:** se lee del certificado del sitio al comprobarlo (Sprint 11) | ↻ y Reintentar |
| **Uptime real de 30 días** calculado con el historial de comprobaciones, con la nota "según N comprobaciones" (Sprint 11) | Detalle |
| **Reintentar comprobación** de un sitio | Detalle |
| **Alta y edición** con validación (URL `https://`, fechas `AAAA-MM-DD` o calendario) | Formulario |
| **Modo sin conexión:** banner con la antigüedad de los datos y comprobaciones desactivadas; Room actúa de caché | Panel y Detalle |
| Menú lateral con perfil, y pantalla **Acerca de** | Drawer |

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
| **Caducidad del dominio y último deploy automáticos** | ⏳ Mejora futura | El dominio necesitaría RDAP (el `.es` no lo ofrece) y el deploy, la API de Vercel/Netlify/GitHub con un token guardado cifrado. Hoy se escriben en el formulario. |

## 4. Comparativa Mockup UT1 vs app (dos AVD)
Emuladores planificados en la UT1: **Pixel 4a · API 26** (versión mínima, pantalla estrecha, navegación de 3 botones) y **Pixel 7 · API 33** (perfil estándar).

### 01 · Lista con semáforo
![Panel](docs/capturas/comparativas/final_01_panel.png)

### 02 · Detalle de un sitio caído
![Detalle](docs/capturas/comparativas/final_02_detalle.png)

### 05 · Modo sin conexión
![Sin conexión](docs/capturas/comparativas/final_05_sin_conexion.png)

### Pantallas añadidas en la UT2
![Formulario, Drawer y Acerca de](docs/capturas/comparativas/final_formulario_drawer.png)

### Proyectos reales del autor (Sprint 11)
Primera comprobación en frío (DNS + TLS, "Lento"), segunda en caliente (~0,7 s, OK) y Detalle con la caducidad SSL leída del certificado y el uptime real.

![Proyectos reales](docs/capturas/comparativas/sprint11_datos_reales.png)

### Rotación (horizontal)
| Pixel 4a · API 26 | Pixel 7 · API 33 |
|---|---|
| ![](docs/capturas/final/api26_06_panel_horizontal.png) | ![](docs/capturas/final/api33_06_detalle_horizontal.png) |

Todas las capturas: [`docs/capturas/final/`](docs/capturas/final), y las de cada sprint en [`docs/capturas/app/`](docs/capturas/app).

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
 Datos   Room: SitioEntity · ComprobacionEntity (1-N)  Red: HttpComprobadorSitio · ConectividadAndroid
         SitioDao · ComprobacionDao · AppDatabase v2
```

**Paquetes** (`com.yeison.studioapp`):
```
data/local       → SitioEntity y ComprobacionEntity (@Entity), SitioDao y ComprobacionDao (@Dao), AppDatabase (Singleton, migración 1→2), EstadoSitio, DatosEjemplo
data/network     → ComprobadorSitio (HTTP), Conectividad (estado de la red)
data/repository  → SitioRepository
viewmodel        → SitiosViewModel, DetalleSitioViewModel (+ DetalleUiState), SitioFormViewModel (+ SitioFormState), AppViewModelFactory
navigation       → Ruta (sealed class), AppNavHost (NavHost + ModalNavigationDrawer)
ui/screens       → PanelScreen, DetalleSitioScreen, FormularioSitioScreen, AcercaDeScreen
ui/components    → SitioCard, MetricaCard, AppDrawer, StudioTopBar, EstadoVisual, BannerAviso
ui/theme         → paleta de la maqueta UT1, tema Material 3
util             → Formatos (fechas y horas con java.time)
```

Explicación detallada de cada clase y de los flujos (CRUD, navegación con parámetros, comprobación, sin conexión): **[docs/ARQUITECTURA.md](docs/ARQUITECTURA.md)**.

## 6. Cumplimiento de la rúbrica
| Criterio | Cómo se cumple | Dónde |
|---|---|---|
| **1. Persistencia con Room (25 %)** | `@Entity` `sitios`, `@Dao` con INSERT / `Flow` / UPDATE (Checkbox, favorito, edición) / DELETE, `AppDatabase` Singleton, repositorio. Persistencia comprobada forzando el cierre en los dos AVD y con test instrumentado. **Sprint 11:** segunda tabla `comprobaciones` relacionada (`@ForeignKey` CASCADE + `@Index`), **migración 1→2** sin pérdida de datos (`MigrationTestHelper` y prueba real), transacción `withTransaction`. | `data/local`, `data/repository`, `SitioDaoTest`, `ComprobacionDaoTest`, `MigracionTest` |
| **2. MVVM y Factory (25 %)** | 3 ViewModels con `StateFlow` (`stateIn`) y `mutableStateOf`, `viewModelScope`, `withContext(Dispatchers.IO)`. `AppViewModelFactory` inyecta repositorio, comprobador y conectividad. La UI nunca toca Room. | `viewmodel/`, `ViewModelsTest` |
| **3. Navegación (20 %)** | `sealed class Ruta` con rutas simples y `detalle/{sitioId}` y `editar/{sitioId}` (`navArgument` `IntType`, `crearRuta(id)`). `ModalNavigationDrawer` con hamburguesa y corrutinas. Card → detalle por id; `popBackStack()`. | `navigation/` |
| **4. Compose y fidelidad (20 %)** | `LazyColumn` + `Card` (con `key`), `OutlinedTextField`, `Checkbox`, `Text`, `Scaffold`/`TopAppBar`, `DatePickerDialog`. Paleta y diseño de la maqueta UT1. **0 textos fijos**: todo en `strings.xml` (con plurales). Sin tamaños rígidos: `weight`, scroll y rejilla adaptable. | `ui/`, `res/values/strings.xml` |
| **5. Pruebas y entrega (10 %)** | Pruebas en 2 AVD (API 26 y 33) con capturas, 12 tests instrumentados y 34 unitarios en verde, Lint sin errores, código por paquetes, `.gitignore` sin `build`/`.gradle`, historial de commits progresivo (un sprint por rama). | §7, [bitácora](docs/BITACORA.md) |

## 7. Pruebas
| Tipo | Qué cubre | Resultado |
|---|---|---|
| **Instrumentados** `SitioDaoTest` (7) | CRUD, orden, reactividad del `Flow`, **persistencia** al cerrar y reabrir la BD | ✅ 7/7 en API 26 y ✅ 7/7 en API 33 |
| **Instrumentados** `ComprobacionDaoTest` (4) + `MigracionTest` (1) · Sprint 11 | Conteos del historial, purga de 30 días, borrado en **cascada**, **migración 1→2** conservando los sitios | ✅ 5/5 en API 33 |
| **Unitarios** (34) | ViewModels con DAO falso, Factory, validación del formulario, formatos de fecha, comprobación HTTP, modo sin conexión, **SSL y uptime** | ✅ 34/34 |
| **Manuales en emulador** (protocolo P1–P14) | Arranque, alta, validación, Checkbox, favorito, detalle por id, edición, borrado, persistencia tras forzar el cierre, rotación, Drawer, atrás, comprobación real, sin conexión | ✅ (tabla completa en la [bitácora, Sprint 9](docs/BITACORA.md)) |
| **Android Lint** | Recursos, textos, accesibilidad | ✅ 0 errores |

| Tests API 26 | Tests API 33 | ViewModels |
|---|---|---|
| ![](docs/capturas/tests/sprint9_SitioDaoTest_api26.png) | ![](docs/capturas/tests/sprint1_SitioDaoTest_api33.png) | ![](docs/capturas/tests/sprint2_ViewModelsTest.png) |

## 8. Uso de IA (AI Log)
**Herramienta:** Claude (Anthropic), a través de Claude Code en VS Code.

**Para qué se usó:**
- **Análisis y planificación:** resumir los PDFs de la actividad y de las fases 1-7 en un documento maestro (rúbrica, arquitectura, plan de sprints, preguntas de defensa).
- **Generación de código** por capas, siguiendo el plan: Room, ViewModels, Factory, navegación, pantallas Compose y comprobación HTTP. Todo el código va comentado para poder explicarlo.
- **Tests:** instrumentados del DAO, unitarios con dobles (DAO, comprobador y conectividad falsos).
- **Resolución de errores:** KSP incompatible con el Kotlin integrado de AGP 9, JRE sin `jlink`, ruta con caracteres no ASCII, DNS del emulador (resuelto en el Sprint 11 arrancando el AVD en frío con `-dns-server`), un falso positivo de conectividad en `onLost`, conflicto de versiones de kotlinx-serialization con `room-testing`.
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

| Documento | Contenido |
|---|---|
| [docs/ESTADO.md](docs/ESTADO.md) | Dónde se quedó el trabajo y por dónde seguir (se actualiza cada sesión) |
| [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) | Cómo funciona cada capa y cada flujo, con las clases reales (guía para la defensa) |
| [docs/BITACORA.md](docs/BITACORA.md) | Diario por sprint: qué se hizo, decisiones, problemas, verificación y capturas |
| [docs/AI_LOG.md](docs/AI_LOG.md) | Registro de uso de IA |
| [docs/CONTEXTO_PROYECTO.md](docs/CONTEXTO_PROYECTO.md) | Documento maestro inicial: requisitos, rúbrica, idea UT1, plan y preguntas de defensa |
