# StudioApp · Documento maestro del proyecto (UT2 · PGL · 2º DAM)

> **Para qué sirve este archivo:** reúne en un solo sitio todo lo que dicen los PDFs de la carpeta `Contexto/`, la idea de la UT1 y los mockups de Figma, y lo convierte en un plan de trabajo con arquitectura, código base, pruebas, entrega y defensa oral.
> **Regla de uso:** antes de abrir un PDF, buscad aquí. Cada apartado indica de qué fuente sale (📄) para poder contrastarlo.

---

## Índice

0. [Mapa rápido: ¿dónde busco qué?](#0-mapa-rápido-dónde-busco-qué)
1. [La actividad UT2: qué piden exactamente](#1-la-actividad-ut2-qué-piden-exactamente)
2. [Rúbrica y checklist de cumplimiento](#2-rúbrica-y-checklist-de-cumplimiento)
3. [Normas que pueden suspender la práctica](#3-normas-que-pueden-suspender-la-práctica)
4. [Resumen de las 7 fases de clase (DAMFlix) y cómo se traducen a StudioApp](#4-resumen-de-las-7-fases-de-clase-damflix-y-cómo-se-traducen-a-studioapp)
5. [Nuestra idea: StudioApp (UT1)](#5-nuestra-idea-studioapp-ut1)
6. [Alcance del MVP: mockups → pantallas](#6-alcance-del-mvp-mockups--pantallas)
7. [Arquitectura MVVM por capas](#7-arquitectura-mvvm-por-capas)
8. [Estructura de paquetes](#8-estructura-de-paquetes)
9. [Configuración del proyecto (Gradle, SDK, Manifest)](#9-configuración-del-proyecto-gradle-sdk-manifest)
10. [Capa de datos: Room](#10-capa-de-datos-room)
11. [Capa de lógica: ViewModels y Factory](#11-capa-de-lógica-viewmodels-y-factory)
12. [Navegación: sealed class, NavHost y Drawer](#12-navegación-sealed-class-navhost-y-drawer)
13. [Interfaz con Jetpack Compose](#13-interfaz-con-jetpack-compose)
14. [Recursos: strings.xml y adaptabilidad](#14-recursos-stringsxml-y-adaptabilidad)
15. [Metodología de trabajo (sprints, Git, Definition of Done)](#15-metodología-de-trabajo-sprints-git-definition-of-done)
16. [Pruebas y evidencias](#16-pruebas-y-evidencias)
17. [Plantilla del README.md de entrega](#17-plantilla-del-readmemd-de-entrega)
18. [Uso de IA (AI Log)](#18-uso-de-ia-ai-log)
19. [Preparación de la defensa oral](#19-preparación-de-la-defensa-oral)
20. [Valor profesional: qué problema resuelve y qué demuestra](#20-valor-profesional-qué-problema-resuelve-y-qué-demuestra)
21. [Errores típicos y cómo evitarlos](#21-errores-típicos-y-cómo-evitarlos)
22. [Glosario](#22-glosario)

---

## 0. Mapa rápido: ¿dónde busco qué?

| Necesito… | Apartado | Fuente original |
|---|---|---|
| Qué hay que entregar y cómo se puntúa | §1, §2 | `Contexto/AI-UT2-Implementación de la App para PGL con Jetpack Compose, MVVM y Room.pdf` |
| Qué te suspende automáticamente | §3 | Mismo PDF, apartado 4 |
| Cómo se hacía cada cosa en clase (DAMFlix) | §4 | `Contexto/1-Fase-…` a `7-Fase-…` |
| Regla de strings.xml y ejemplos | §14 | `Contexto/Guia_Referencia_Actividad_1.pdf` |
| Concepto, dispositivo, compatibilidad, pruebas UT1 | §5 | `Yeison_Bedoya_Actividad_Idea_App/Idea aplicacion.odt`, `Contexto/idea.txt` |
| Mockups | §6 | `capturas/pantallas_figma.png`, `StudioApp_maqueta.html`, Figma (enlace en `imagenes_figma.pdf`) |
| Código de Entity / DAO / Database | §10 | Fases 5, 6 y 7 |
| Código de ViewModel / Factory / UiState | §11 | Fases 5, 6, 7 + UT2 §1.2 |
| Rutas, NavHost, argumentos, Drawer | §12 | Fases 4, 6, 7 + UT2 §1.3 |
| Plan de commits y orden de trabajo | §15 | UT2 §4.4 |
| Cómo probar y qué capturas hacer | §16 | UT2 §1.5 + UT1 apartado 6 |
| Qué responder en la defensa | §19 | UT2 §4.1 |

---

## 1. La actividad UT2: qué piden exactamente

📄 *AI-UT2-Implementación de la App para PGL con Jetpack Compose, MVVM y Room.pdf*

**Objetivo:** convertir el diseño y la planificación de la UT1 en un **MVP (Producto Mínimo Viable) funcional** en Android con **Jetpack Compose**, patrón **MVVM**, **navegación estructurada** y **persistencia local con Room**.

### 1.1 Configuración y compatibilidad (continuidad con la UT1)
- Crear el proyecto en Android Studio con `minSdk` y `targetSdk` **coherentes con el análisis de la UT1** → en nuestro caso **minSdk 26**.
- Permisos y características en `AndroidManifest.xml` coherentes con la UT1 (red, notificaciones…).
- Dependencias: **Compose, Navigation Compose, ViewModel, Room**.

### 1.2 Arquitectura MVVM y persistencia con Room
**Capa de datos (Room):**
- Al menos una `@Entity` acorde a la temática.
- Un `@Dao` con CRUD básico: **inserción**, **consulta reactiva** (`Flow`), **actualización** (p. ej. cambiar un `Checkbox`) y **borrado**.
- Clase `RoomDatabase` con **patrón Singleton** y un **Repositorio** si procede.

**Capa de lógica (ViewModel):**
- Al menos un `ViewModel` que gestione el estado de la UI (`StateFlow` / `mutableStateOf`) y hable con la BD de forma asíncrona (`viewModelScope`).
- Un **`ViewModelProvider.Factory` personalizado** para inyectar DAO o Repositorio.

### 1.3 Navegación estructurada
- Rutas definidas en una **`sealed class`** (rutas simples y **rutas con argumentos**).
- `NavHost` con:
  - Navegación global según los mockups: **`NavigationBar` (BottomBar)** o **`ModalNavigationDrawer`** (o ambos).
  - **Paso de parámetros** entre al menos dos pantallas (pulsar una `Card` → detalle/edición pasando su `id`).

### 1.4 Interfaz con Jetpack Compose
- **Formularios:** `OutlinedTextField`, `Text`, botones y `Checkbox` para **crear, editar o filtrar** registros.
- **Listados:** `LazyColumn` + `Card` mostrando los datos de Room **de forma reactiva**.
- **Adaptabilidad:** textos en `strings.xml` y sin tamaños rígidos que rompan la vista al rotar o cambiar de dispositivo.

### 1.5 Verificación y pruebas en emulador
- Comprobar la **persistencia real**: cerrar la app del todo y volver a abrir.
- En el `README.md`: **comparativa visual Mockup UT1 vs captura real UT2** en **al menos dos AVD distintos** de los planificados en la UT1.

### 1.6 Entregables
1. **Código fuente organizado por paquetes**: `ui`, `viewmodel`, `data` / `model`, `navigation`. Por **Git** (recomendado) o **.zip limpio**.
2. **`README.md` en la raíz** con:
   - Alcance de los mockups implementado en el MVP (y justificación de lo adaptado o pospuesto).
   - Capturas comparativas (Mockup vs app) en los emuladores probados.
   - Apartado **"Uso de IA" (AI Log)**.

---

## 2. Rúbrica y checklist de cumplimiento

| # | Criterio | Peso | Qué mira el profesor |
|---|---|---|---|
| 1 | Persistencia con Room | **25 %** | Entity, DAO y Database bien definidos. CRUD funcionando. Los datos persisten tras cerrar la app. |
| 2 | Arquitectura MVVM y Factory | **25 %** | Separación clara UI / lógica. Estado observable en el ViewModel. Instanciación con `ViewModelProvider.Factory`. |
| 3 | Navegación y parámetros | **20 %** | Rutas con `sealed class`. BottomBar / Drawer fluido. Argumentos recibidos bien en la pantalla destino. |
| 4 | Interfaz Compose y fidelidad a UT1 | **20 %** | `LazyColumn`, `Card`, `OutlinedTextField`, `Checkbox`, `Text`. Coherencia con los mockups. `strings.xml`. |
| 5 | Pruebas y entrega | **10 %** | README con varios AVD, código limpio y organizado por paquetes, normas de entrega. |

### Checklist (marcad al terminar cada punto)

**Room (25 %)**
- [ ] `SitioEntity` con `@Entity(tableName = "sitios")` y `@PrimaryKey(autoGenerate = true)`
- [ ] `SitioDao` con `@Insert`, `@Update`, `@Delete`, `@Query` que devuelve `Flow<List<…>>`
- [ ] `@Query … WHERE id = :id` → `suspend fun obtenerPorId(id: Int): SitioEntity?`
- [ ] `AppDatabase` abstracta, extiende `RoomDatabase`, Singleton con `@Volatile` + `synchronized`
- [ ] `SitioRepository` como única puerta de acceso al DAO
- [ ] Probado: crear, editar, marcar/desmarcar Checkbox, borrar → cerrar app → los datos siguen

**MVVM + Factory (25 %)**
- [ ] Ningún `@Composable` toca el DAO ni la BD (solo recibe estado y lanza eventos)
- [ ] `SitiosViewModel` expone `StateFlow` con `stateIn(...)`
- [ ] `DetalleSitioViewModel` con `sealed interface DetalleUiState { Cargando, Exito, Error }`
- [ ] `SitioFormViewModel` con el estado del formulario y validación
- [ ] `AppViewModelFactory : ViewModelProvider.Factory` crea todos los ViewModels
- [ ] Toda escritura con `viewModelScope.launch`; lecturas puntuales con `withContext(Dispatchers.IO)`

**Navegación (20 %)**
- [ ] `sealed class Ruta` con rutas simples y `detalle/{sitioId}`, `editar/{sitioId}` + `crearRuta(id)`
- [ ] `NavHost` con `navArgument("sitioId") { type = NavType.IntType }`
- [ ] `ModalNavigationDrawer` + `ModalDrawerSheet` + `NavigationDrawerItem` + botón hamburguesa en `TopAppBar`
- [ ] Pulsar una `Card` abre el detalle de ese sitio; botón volver con `popBackStack()`

**UI (20 %)**
- [ ] `LazyColumn` + `Card` (con `key = { it.id }`) en el Panel
- [ ] Formulario con `OutlinedTextField` + `Checkbox` + botón deshabilitado si faltan campos
- [ ] Semáforo con **color + texto** (como decía la UT1)
- [ ] Cero textos "hardcoded": todo en `strings.xml`
- [ ] Sin anchos/altos fijos que rompan la vista; probado en vertical y horizontal

**Entrega (10 %)**
- [ ] README con alcance, tabla Mockup vs captura en ≥ 2 AVD, AI Log
- [ ] `.gitignore` sin `/build` ni `.gradle`; historial de commits progresivo
- [ ] Compila y abre sin crashes en todas las pantallas principales

---

## 3. Normas que pueden suspender la práctica

📄 *UT2, apartado 4*

| Norma | Consecuencia | Cómo lo cumplimos |
|---|---|---|
| **Debe compilar y no cerrarse** al iniciar o navegar por las pantallas principales | Nota máxima **3** | Probar en limpio (`Build > Clean`, luego `Run`) antes de cada entrega; probar en los 2-3 AVD. |
| **Defensa oral**: si no sabes explicar la Factory, cómo viajan los parámetros en la sealed class o cómo funciona el DAO | **Práctica no superada** aunque compile | §19 de este documento. Ensayar en voz alta la explicación de cada capa. |
| **Prohibido** usar DAO o BD desde un `@Composable` | Rompe MVVM (criterio 2) | La UI solo conoce ViewModels. |
| **Prohibido** Hilt, Dagger, Koin o Firebase sin permiso | Fuera de lo pedido | Inyección manual con `Application` + `Factory`. Room como única BD. |
| **Ocultar el uso de IA** o entregar código generado sin revisar | Penalización | AI Log honesto (§18) y revisión línea a línea. |
| **Git:** un solo commit final masivo | No se acepta | Plan de commits del §15. |
| **Commits después de la hora de cierre** | Invalida o penaliza | Último push con margen; no tocar el repo después. |
| **.zip** con `/build` o `.gradle` | Archivo pesado / normas | `File > Export > Export to Zip File…` |

---

## 4. Resumen de las 7 fases de clase (DAMFlix) y cómo se traducen a StudioApp

En clase se construyó **DAMFlix** (app de películas) en 7 fases. La actividad UT2 consiste en aplicar **todo eso junto** a nuestra propia idea. Esta tabla es la "traducción":

| Fase | Qué se hizo en DAMFlix | Requisitos clave | En StudioApp |
|---|---|---|---|
| **1. Maquetación estática** | Pantalla de perfil: avatar redondo, nombre, rol, estadísticas | `Modifier.clip(CircleShape)` + `border`, `Row/Column/Box`, **todo en `strings.xml`** | Cabecera del Drawer con avatar/iniciales y "Freelancer · 5 sitios". Pantalla "Acerca de". |
| **2. Formulario con estado** | Alta de película: Título, Director, Año + Checkbox "vista" | `OutlinedTextField`, `Checkbox`, `remember { mutableStateOf() }`, **botón deshabilitado si título o director vacíos** | Formulario "Nuevo sitio": Nombre, URL, Cliente, fechas SSL/dominio, último deploy + Checkbox **"Monitorizar este sitio"**. Botón deshabilitado si nombre o URL vacíos o URL no válida. |
| **3. Listas eficientes + M3** | Catálogo con `Scaffold` + `TopAppBar` + `LazyColumn`, botón corazón favorito | `Scaffold`, `TopAppBar`, `LazyColumn`, `IconButton` con corazón, `items(key = …)` | Panel "Lista con semáforo": `LazyColumn` de `Card`s, punto verde/ámbar/rojo + texto, ms de respuesta, estrella/corazón de favorito. |
| **4. Navegación** | `NavHost` + `NavController`, rutas en sealed class, **BottomBar** | Grafo centralizado, navegar entre Formulario, Catálogo e Info | Rutas: Panel, Nuevo sitio, Acerca de (+ Detalle y Editar). |
| **5. SQLite nativo + MVVM** | `DAMFlixDbHelper` (SQLiteOpenHelper), Repository con `Cursor`/`ContentValues`, `Dispatchers.IO`, `MutableStateFlow`, `collectAsStateWithLifecycle()` | Persistencia real, operaciones fuera del hilo principal, VM refresca estado tras escribir | Base conceptual. **No lo implementamos** (se sustituye por Room), pero hay que saber explicarlo en la defensa (§19, P10). |
| **6. Room + Drawer** | `PeliculaEntity`, `PeliculaDao` con `Flow`, `AppDatabase` Singleton, `Flow.stateIn()`, **ModalNavigationDrawer** con `DrawerState`, `ModalDrawerSheet`, `NavigationDrawerItem`, hamburguesa en `TopAppBar` abriendo con corrutinas | Migración a Room, sin recarga manual tras escribir | **Núcleo de nuestro proyecto**: `SitioEntity`, `SitioDao`, `AppDatabase`, `SitioRepository`, Drawer. |
| **7. Parámetros + corrutinas** | `obtenerPorId`, `DetalleUiState` (Cargando/Exito/Error), `DetallePeliculaViewModel.cargarDetallePelicula()` con `viewModelScope.launch` + `withContext(Dispatchers.IO)`, ruta `detalle/{peliculaId}` + `crearRuta()`, `navArgument(IntType)`, `LaunchedEffect`, `CircularProgressIndicator`, `popBackStack()` | Patrón Maestro-Detalle | Pantalla "Detalle de sitio" (mockup 02) con exactamente este patrón, y además ruta `editar/{sitioId}`. |

**Regla común a todas las fases:** ningún texto visible puede estar escrito en el código; todo pasa por `strings.xml` + `stringResource()`.

---

## 5. Nuestra idea: StudioApp (UT1)

📄 *Idea aplicacion.odt, idea.txt, imagenes_figma.pdf (enlace a Figma)*

> ✅ **Nombre decidido:** la app se llama **StudioApp** (en la UT1 y en Figma aparecía como "yeiStuido"/"yeiStudio"). Se usa igual en `app_name`, README y capturas. El paquete es `com.yeison.studioapp`.

### 5.1 Concepto
App Android para **freelancers y agencias pequeñas** que tienen varios sitios web y apps desplegados. Centraliza el **estado de cada uno**:
- ¿Está disponible? (uptime)
- ¿Cuánto tarda en responder? (ms)
- ¿Cuándo caduca el **certificado SSL** y el **dominio**?
- ¿Cuál fue el **último despliegue**?

Avisa por **notificación** cuando algo cae y tiene un **widget** con semáforo verde/rojo.

**Problema que resuelve:** hoy esa información está repartida entre paneles de hosting y registradores de dominios. Un profesional con cinco clientes puede enterarse de una caída **por un correo del cliente**. StudioApp lo detecta antes.

### 5.2 Dispositivo
- **Smartphone Android**, `minSdk 26` (Android 8.0), `targetSdk` actual.
- Variante opcional: **tableta** con lista a la izquierda y detalle a la derecha.

| Recurso | Para qué |
|---|---|
| Red | Comprobar disponibilidad y tiempo de respuesta |
| Notificaciones | Avisar de caídas o de SSL por caducar |
| Biometría | Proteger el acceso (datos de clientes) |
| WorkManager | Comprobaciones periódicas en segundo plano |
| Widget | Semáforo sin abrir la app |
| **Room** | Guardar la última copia para usarla sin conexión |

### 5.3 Compatibilidad (lo prometido en la UT1)
| Requisito | Solución |
|---|---|
| Versiones | minSdk 26. `POST_NOTIFICATIONS` solo se pide en tiempo de ejecución desde Android 13 (API 33). |
| Biometría | `BiometricPrompt`; si no hay huella/rostro, PIN del dispositivo. |
| Segundo plano | WorkManager, intervalo mínimo de 15 min; no se prometen comprobaciones en tiempo real. |
| Widgets | Si el lanzador no los soporta, la app funciona igual. |
| Pantallas | Diseño responsive para tamaños y densidades. *(En la UT1 se habló de ConstraintLayout; en Compose lo equivalente es usar `fillMaxWidth`, `weight`, `Modifier.padding` y layouts adaptativos.)* |
| Sin conexión | Caché en Room y aviso de que los datos pueden estar desactualizados. |

### 5.4 Plan de pruebas de la UT1
| Perfil AVD | Configuración | Objetivo |
|---|---|---|
| Pixel pequeño | API 26 | Versión mínima; no se pide el permiso de notificaciones; textos que no se cortan |
| Pixel estándar | API 33 | Permiso `POST_NOTIFICATIONS`, notificaciones, widget |
| Pixel grande / tableta | API 34 | Panel lateral, rotación, pantalla ancha |
| Sin biometría | API 33 sin huella | Que se use el PIN |
| Red lenta / sin conexión | Perfiles de red del emulador | Caché con aviso, sin bloqueos |
| Ahorro de batería | Modo ahorro | WorkManager sigue, con menos frecuencia |
| Dispositivo físico | Android 13+ | Notificaciones reales, batería, pantalla apagada |

> Para la UT2 bastan **al menos 2 AVD**. Recomendado: **Pixel pequeño API 26** + **Pixel estándar API 33** (y tableta API 34 si da tiempo, suma puntos en adaptabilidad).

### 5.5 Los mockups (Figma)
📄 *capturas/pantallas_figma.png*

| # | Mockup | Contenido |
|---|---|---|
| 01 | **Lista con semáforo** | Título "StudioApp", "Actualizado hace 3 min". Tarjetas: punto de color, nombre (`tienda-ana.es`), subtítulo ("SSL 212 días · deploy hace 2 d" / "Sin respuesta desde 14:02"), ms a la derecha. |
| 02 | **Detalle sitio caído** | `app-reservas.io`, etiqueta roja "Caída". Rejilla 2×3: Estado (*Sin respuesta*), Uptime 30 días (*98.7 %*), Última respuesta (*14:02*), SSL caduca (*9 días*, ámbar), Dominio caduca (*240 días*), Último deploy (*v1.4.2*). Aviso ámbar de datos desactualizados. Botón inferior **"Reintentar comprobación"**. |
| 03 | **Permiso notificaciones** | Diálogo propio explicando por qué antes del permiso del sistema ("Ahora no" / "Permitir"). |
| 04 | **Desbloqueo biométrico** | "Confirma tu identidad", huella o rostro, "Usar PIN del dispositivo". |
| 05 | **Sin conexión** | Banner ámbar "Sin conexión. Mostramos la última copia guardada, de hace 47 min." + lista con "Última comprobación 09:25". |
| 06 | **Widget** | "4 / 5", "4 sitios OK · 1 caído", "Actualizado 10:15". |

Estilo visual: fondo gris muy claro, tarjetas blancas con esquinas redondeadas, acento azul (`#3B5BDB` aprox.) en botones, verde/ámbar/rojo para estados, tipografía sans-serif limpia.

---

## 6. Alcance del MVP: mockups → pantallas

La rúbrica premia hacer **bien** lo pedido (Room, MVVM, navegación, Compose), no hacerlo todo. Por eso dividimos en **núcleo obligatorio** y **plus**. Lo que no entre **se justifica en el README** (la actividad lo permite expresamente).

| Mockup / pantalla | Pantalla Compose | Nivel | Requisito de la rúbrica que cubre |
|---|---|---|---|
| 01 Lista con semáforo | `PanelScreen` | 🟢 **Núcleo** | `LazyColumn` + `Card`, Flow reactivo, Checkbox de actualización, borrado |
| 02 Detalle sitio caído | `DetalleSitioScreen` (`detalle/{sitioId}`) | 🟢 **Núcleo** | Navegación con parámetros, `DetalleUiState`, corrutinas |
| *(no hay mockup)* Alta / edición de sitio | `FormularioSitioScreen` (`nuevo_sitio`, `editar/{sitioId}`) | 🟢 **Núcleo** | `OutlinedTextField`, `Checkbox`, insert y update. **Justificar en README:** es una pantalla nueva necesaria para que el usuario introduzca sus sitios; se diseñó con el mismo estilo que los mockups. |
| Acerca de / perfil | `AcercaDeScreen` | 🟢 **Núcleo** | Destino del Drawer (como la "página de información" de la fase 4) |
| Drawer + TopAppBar | `AppDrawer` + `Scaffold` | 🟢 **Núcleo** | `ModalNavigationDrawer` |
| 02 Botón "Reintentar comprobación" | `ComprobadorSitio` (petición HTTP real en `Dispatchers.IO`) | 🟡 **Plus recomendado** | Muestra corrutinas reales y da sentido al permiso `INTERNET`. Actualiza estado y ms en Room. |
| Filtro en el panel | Buscador `OutlinedTextField` + Checkbox "Solo caídos" | 🟡 **Plus** | "filtrar registros" de la rúbrica 1.4 |
| 05 Sin conexión | Banner con `ConnectivityManager` | 🟡 **Plus** | Coherencia con la UT1 (Room como caché) |
| 03 Permiso notificaciones | Diálogo + petición runtime en API 33+ | 🟠 **Opcional** | Coherencia con UT1. Solo si sobra tiempo. |
| 04 Biometría | — | 🔴 **Pospuesto** | Justificación: requiere librería `androidx.biometric` y no es objetivo de la UT2. Se mantiene en la hoja de ruta. |
| 06 Widget | — | 🔴 **Pospuesto** | Justificación: requiere Glance/AppWidget y lectura de la BD fuera de la app; fuera del alcance del MVP. |
| WorkManager (comprobación cada 15 min) | — | 🔴 **Pospuesto** | Justificación: segundo plano no es objetivo de la UT2. El botón "Reintentar" deja preparada la lógica que usará el worker. |
| Variante tableta | Layout que no se rompe en pantalla ancha | 🟡 **Plus** | "Evitar tamaños rígidos" + prueba en AVD tableta |

---

## 7. Arquitectura MVVM por capas

### 7.1 La idea en una frase
**La vista solo pinta lo que el ViewModel le dice y le avisa de lo que hace el usuario. El ViewModel decide qué hacer y le pide los datos al Repositorio. El Repositorio es el único que habla con Room.**

### 7.2 Diagrama de capas y flujo de datos

```
┌─────────────────────────────────────────────────────────────────────┐
│  UI  (paquete ui/)  — @Composable                                   │
│  PanelScreen · DetalleSitioScreen · FormularioSitioScreen · AcercaDe│
│     ▲ estado (StateFlow → collectAsStateWithLifecycle)              │
│     │                                  │ eventos (onClick, onChange)│
└─────┼──────────────────────────────────┼────────────────────────────┘
      │                                  ▼
┌─────┴───────────────────────────────────────────────────────────────┐
│  VIEWMODEL  (paquete viewmodel/)                                    │
│  SitiosViewModel · DetalleSitioViewModel · SitioFormViewModel       │
│  · Guarda el estado de la UI (StateFlow / mutableStateOf)           │
│  · Lanza corrutinas con viewModelScope                              │
│  · Se crea con AppViewModelFactory (le inyecta el Repositorio)      │
└─────┬───────────────────────────────────────────────────────────────┘
      │ llama a funciones suspend / recoge Flow
      ▼
┌─────────────────────────────────────────────────────────────────────┐
│  REPOSITORIO  (paquete data/repository/)                            │
│  SitioRepository  — única puerta a los datos                        │
│  (si mañana hay una API remota, solo cambia esta capa)              │
└─────┬───────────────────────────────────────────────────────────────┘
      ▼
┌─────────────────────────────────────────────────────────────────────┐
│  DATOS  (paquete data/local/)  — Room                               │
│  SitioEntity (tabla "sitios") · SitioDao · AppDatabase (Singleton)  │
│                  ▼                                                  │
│            archivo SQLite "studioapp.db" en el dispositivo          │
└─────────────────────────────────────────────────────────────────────┘
```

### 7.3 Ejemplo de recorrido completo: "marcar un sitio como no monitorizado"
1. El usuario pulsa el `Checkbox` de una `Card` en `PanelScreen`.
2. La `Card` llama a `onMonitorizadoChange(sitio)` → que es `viewModel.alternarMonitorizado(sitio)`.
3. El ViewModel lanza `viewModelScope.launch { repository.actualizar(sitio.copy(monitorizado = !sitio.monitorizado)) }`.
4. El Repositorio llama a `dao.actualizar(...)` → Room ejecuta un `UPDATE` en SQLite.
5. Room detecta el cambio en la tabla `sitios` y **emite una nueva lista** por el `Flow` de `observarTodos()`.
6. El `StateFlow` del ViewModel (creado con `stateIn`) recibe esa lista.
7. `collectAsStateWithLifecycle()` en la pantalla provoca una **recomposición** y el Checkbox aparece cambiado.

**Nadie recarga nada a mano**: esa es la ventaja de Room + Flow frente a la fase 5 (SQLite nativo), donde el ViewModel tenía que volver a consultar tras cada escritura.

### 7.4 "La API interna" de la app (contratos entre capas)
| Capa | Expone hacia arriba | Recibe desde arriba |
|---|---|---|
| `SitioDao` | `Flow<List<SitioEntity>>`, `suspend` CRUD | — |
| `SitioRepository` | `val sitios: Flow<List<SitioEntity>>`, `suspend fun obtenerPorId/insertar/actualizar/borrar` | — |
| `SitiosViewModel` | `val uiState: StateFlow<PanelUiState>` | `alternarMonitorizado()`, `alternarFavorito()`, `borrar()`, `onBusquedaChange()` |
| `DetalleSitioViewModel` | `val uiState: StateFlow<DetalleUiState>` | `cargarDetalle(id)`, `reintentarComprobacion()` |
| `SitioFormViewModel` | `var formState: SitioFormState` | `onNombreChange()`, `onUrlChange()`, …, `guardar()` |

---

## 8. Estructura de paquetes

La rúbrica exige paquetes `ui`, `viewmodel`, `data`/`model`, `navigation`:

```
app/src/main/java/com/yeison/studioapp/
├── StudioApplication.kt                 ← Application: crea BD y Repositorio una sola vez
├── MainActivity.kt                 ← setContent { StudioAppTheme { AppNavHost(...) } }
│
├── data/
│   ├── local/
│   │   ├── EstadoSitio.kt          ← enum OK / LENTO / CAIDO / DESCONOCIDO
│   │   ├── SitioEntity.kt          ← @Entity
│   │   ├── SitioDao.kt             ← @Dao
│   │   └── AppDatabase.kt          ← @Database Singleton
│   ├── network/
│   │   └── ComprobadorSitio.kt     ← (plus) petición HTTP para medir estado/ms
│   └── repository/
│       └── SitioRepository.kt
│
├── viewmodel/
│   ├── AppViewModelFactory.kt
│   ├── SitiosViewModel.kt          ← + PanelUiState
│   ├── DetalleSitioViewModel.kt    ← + DetalleUiState
│   └── SitioFormViewModel.kt       ← + SitioFormState
│
├── navigation/
│   ├── Ruta.kt                     ← sealed class
│   └── AppNavHost.kt               ← NavHost + Drawer + Scaffold
│
└── ui/
    ├── components/
    │   ├── AppDrawer.kt
    │   ├── SitioCard.kt
    │   ├── EstadoIndicador.kt      ← punto de color + texto
    │   └── MetricaCard.kt          ← celdas del detalle
    ├── screens/
    │   ├── PanelScreen.kt
    │   ├── DetalleSitioScreen.kt
    │   ├── FormularioSitioScreen.kt
    │   └── AcercaDeScreen.kt
    └── theme/
        ├── Color.kt · Theme.kt · Type.kt
```

> El `applicationId` (`com.yeison.studioapp`) es un ejemplo: elegid uno y no lo cambiéis después.

---

## 9. Configuración del proyecto (Gradle, SDK, Manifest)

### 9.1 Crear el proyecto
`File > New > New Project > Empty Activity` (la plantilla de Compose). Nombre: *StudioApp*. Lenguaje Kotlin. **Minimum SDK: API 26**. Build configuration language: Kotlin DSL.

### 9.2 Dependencias (`gradle/libs.versions.toml`)
La plantilla ya trae Compose (BOM, material3, activity-compose, lifecycle). Hay que **añadir** Navigation Compose, ViewModel Compose, lifecycle-runtime-compose, Room y el plugin **KSP** (el procesador que genera el código de Room).

> ✅ **Versiones fijadas en el Sprint 0** (compilan juntas; detalle en `docs/BITACORA.md`): AGP 9.4.1 · Gradle 9.6.0 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · Navigation 2.10.2 · Lifecycle 2.11.0 · Room 2.8.5 · **KSP 2.3.14** (las versiones 2.2.x de KSP no funcionan con el Kotlin integrado de AGP 9).
>
> 🔎 **Versiones (regla general):** no copiéis números de internet a ciegas. Usad las que Android Studio sugiera (subrayado amarillo → *Change to x.y.z*) o las últimas estables de developer.android.com/jetpack/androidx/releases. La versión de **KSP debe ser compatible con la de Kotlin** del proyecto.

```toml
[versions]
# … lo que ya trae la plantilla …
navigationCompose = "<última estable>"
lifecycle         = "<la misma que lifecycleRuntimeKtx de la plantilla>"
room              = "<última estable>"
ksp               = "<compatible con la versión de Kotlin>"

[libraries]
androidx-navigation-compose        = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-room-runtime  = { group = "androidx.room", name = "room-runtime",  version.ref = "room" }
androidx-room-ktx      = { group = "androidx.room", name = "room-ktx",      version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
# Si Icons.Default.Menu / Favorite no se resuelven:
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

`build.gradle.kts` (raíz) → `alias(libs.plugins.ksp) apply false`

`app/build.gradle.kts`:
```kotlin
plugins {
    // … los de la plantilla …
    alias(libs.plugins.ksp)
}

android {
    defaultConfig {
        minSdk = 26
        // targetSdk = el que ponga la plantilla (último)
    }
}

dependencies {
    // … los de la plantilla …
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.compose.material.icons.core) // solo si hace falta
}
```

### 9.3 `AndroidManifest.xml`
Coherente con la UT1, pero **declarando solo lo que el MVP usa de verdad** (en la defensa os pueden preguntar por cada permiso):

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Comprobar disponibilidad y tiempo de respuesta de los sitios (UT1: recurso "Red") -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- Saber si hay conexión para mostrar el banner "Sin conexión" (UT1: modo offline) -->
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <!-- Solo si se implementa el mockup 03. Desde API 33 se pide además en tiempo de ejecución -->
    <!-- <uses-permission android:name="android.permission.POST_NOTIFICATIONS" /> -->

    <application
        android:name=".StudioApplication"
        android:label="@string/app_name"
        ... >
        <activity android:name=".MainActivity" android:exported="true"> ... </activity>
    </application>
</manifest>
```

> `android:name=".StudioApplication"` es imprescindible: si falta, `application as StudioApplication` lanza un `ClassCastException` al abrir → crash → nota máxima 3.

---

## 10. Capa de datos: Room

📄 *Fases 6 y 7 + UT2 §1.2*

### 10.1 Modelo de datos

**Tabla `sitios`**

| Campo | Tipo Kotlin | Qué representa | Mockup |
|---|---|---|---|
| `id` | `Int` (PK autogenerada) | Identificador | — (viaja en la ruta) |
| `nombre` | `String` | `tienda-ana.es` | 01, 02 |
| `url` | `String` | `https://tienda-ana.es` | — |
| `cliente` | `String` | Para quién es el sitio | — |
| `estado` | `EstadoSitio` (enum) | OK / LENTO / CAIDO / DESCONOCIDO | Semáforo 01, etiqueta "Caída" 02 |
| `tiempoRespuestaMs` | `Int?` | `184 ms` | 01 |
| `uptime30d` | `Double?` | `98.7 %` | 02 |
| `sslCaducaEpochDay` | `Long?` | Fecha de caducidad SSL (`LocalDate.toEpochDay()`) | "SSL caduca 9 días" |
| `dominioCaducaEpochDay` | `Long?` | Fecha de caducidad dominio | "Dominio caduca 240 días" |
| `ultimoDeploy` | `String` | `v1.4.2` | 02 |
| `ultimaComprobacion` | `Long?` | Epoch millis | "Última comprobación 09:25" |
| `monitorizado` | `Boolean` | **Checkbox** del formulario y de la tarjeta | — |
| `favorito` | `Boolean` | Icono corazón/estrella (fase 3) | — |

> **Por qué guardamos fechas y no "días que faltan":** los días restantes cambian solos cada día; la fecha no. Los días se calculan al pintar: `ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.ofEpochDay(x))`. `java.time` está disponible sin trucos porque **minSdk = 26** (otra decisión coherente con la UT1 que podéis defender).

### 10.2 `EstadoSitio.kt`
```kotlin
package com.yeison.studioapp.data.local

enum class EstadoSitio { OK, LENTO, CAIDO, DESCONOCIDO }
```
Room guarda los `enum` como texto (su `name`) de forma automática, sin `TypeConverter`.

### 10.3 `SitioEntity.kt`
```kotlin
@Entity(tableName = "sitios")
data class SitioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val url: String,
    val cliente: String = "",
    val estado: EstadoSitio = EstadoSitio.DESCONOCIDO,
    val tiempoRespuestaMs: Int? = null,
    val uptime30d: Double? = null,
    val sslCaducaEpochDay: Long? = null,
    val dominioCaducaEpochDay: Long? = null,
    val ultimoDeploy: String = "",
    val ultimaComprobacion: Long? = null,
    val monitorizado: Boolean = true,
    val favorito: Boolean = false
)
```
- `id = 0` + `autoGenerate = true` → al insertar, Room asigna el siguiente id.
- `data class` → nos da `copy()`, que usamos para actualizar sin mutar el objeto.

### 10.4 `SitioDao.kt`
```kotlin
@Dao
interface SitioDao {

    // READ reactivo: Room emite una lista nueva cada vez que cambia la tabla
    @Query("SELECT * FROM sitios ORDER BY favorito DESC, nombre COLLATE NOCASE ASC")
    fun observarTodos(): Flow<List<SitioEntity>>

    // READ puntual (fase 7): para la pantalla de detalle / edición
    @Query("SELECT * FROM sitios WHERE id = :id")
    suspend fun obtenerPorId(id: Int): SitioEntity?

    // CREATE: devuelve el id generado
    @Insert
    suspend fun insertar(sitio: SitioEntity): Long

    // UPDATE: busca por la clave primaria y reemplaza la fila
    @Update
    suspend fun actualizar(sitio: SitioEntity)

    // DELETE
    @Delete
    suspend fun borrar(sitio: SitioEntity)
}
```
- `fun … : Flow` **no** es `suspend`: devolver el Flow es instantáneo; la consulta ocurre al recogerlo.
- Las demás son `suspend`: no pueden llamarse desde el hilo principal sin una corrutina.

### 10.5 `AppDatabase.kt` (Singleton)
```kotlin
@Database(entities = [SitioEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sitioDao(): SitioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "studioapp.db"
                ).build().also { INSTANCE = it }
            }
    }
}
```
**Qué explicar en la defensa:**
- **Singleton:** abrir una BD es caro y dos instancias podrían pisarse. Solo existe una.
- **`@Volatile`:** todos los hilos ven el valor actualizado de `INSTANCE` al momento.
- **`synchronized`:** si dos hilos llegan a la vez, solo uno la crea (doble comprobación).
- **`applicationContext`:** evita retener una `Activity` en memoria (fuga de memoria).
- **`version = 1`:** si cambiamos la entidad después, hay que subir la versión y dar una migración (o, en desarrollo, `.fallbackToDestructiveMigration()` — que **borra los datos**; ojo antes de grabar las capturas).

### 10.6 `SitioRepository.kt`
```kotlin
class SitioRepository(private val dao: SitioDao) {

    val sitios: Flow<List<SitioEntity>> = dao.observarTodos()

    suspend fun obtenerPorId(id: Int): SitioEntity? = dao.obtenerPorId(id)
    suspend fun insertar(sitio: SitioEntity): Long = dao.insertar(sitio)
    suspend fun actualizar(sitio: SitioEntity) = dao.actualizar(sitio)
    suspend fun borrar(sitio: SitioEntity) = dao.borrar(sitio)
}
```
**Por qué existe:** el ViewModel no sabe si los datos vienen de Room, de un servidor o de ambos. Si un día añadimos una API real de monitorización, solo cambia esta clase.

### 10.7 `StudioApplication.kt` (contenedor manual de dependencias)
```kotlin
class StudioApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: SitioRepository by lazy { SitioRepository(database.sitioDao()) }
}
```
Es nuestra "inyección de dependencias" **sin Hilt/Koin** (prohibidos): un único repositorio para toda la app, creado la primera vez que se usa (`lazy`).

### 10.8 (Plus) `ComprobadorSitio.kt` — el botón "Reintentar comprobación"
```kotlin
class ComprobadorSitio {
    /** Hace una petición HEAD a la URL y devuelve (estado, ms). Debe llamarse en Dispatchers.IO. */
    fun comprobar(url: String): Pair<EstadoSitio, Int?> = try {
        val inicio = System.currentTimeMillis()
        val conexion = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "HEAD"
            connectTimeout = 5_000
            readTimeout = 5_000
        }
        val codigo = conexion.responseCode
        val ms = (System.currentTimeMillis() - inicio).toInt()
        conexion.disconnect()
        when {
            codigo >= 400 -> EstadoSitio.CAIDO to ms
            ms > 1_000    -> EstadoSitio.LENTO to ms
            else          -> EstadoSitio.OK to ms
        }
    } catch (e: IOException) {
        EstadoSitio.CAIDO to null
    }
}
```
Usa solo la librería estándar (sin Retrofit). Las URLs deben ser **https** (Android bloquea http en claro por defecto).

---

## 11. Capa de lógica: ViewModels y Factory

📄 *Fases 5, 6, 7 + UT2 §1.2*

### 11.1 `SitiosViewModel.kt` — Panel (mockup 01)
```kotlin
data class PanelUiState(
    val sitios: List<SitioEntity> = emptyList(),
    val busqueda: String = "",
    val soloCaidos: Boolean = false
)

class SitiosViewModel(private val repository: SitioRepository) : ViewModel() {

    private val busqueda = MutableStateFlow("")
    private val soloCaidos = MutableStateFlow(false)

    // Room emite → combinamos con los filtros → StateFlow que la UI observa
    val uiState: StateFlow<PanelUiState> =
        combine(repository.sitios, busqueda, soloCaidos) { lista, texto, caidos ->
            PanelUiState(
                sitios = lista
                    .filter { it.nombre.contains(texto, ignoreCase = true) }
                    .filter { !caidos || it.estado == EstadoSitio.CAIDO },
                busqueda = texto,
                soloCaidos = caidos
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PanelUiState()
        )

    fun onBusquedaChange(texto: String) { busqueda.value = texto }
    fun onSoloCaidosChange(valor: Boolean) { soloCaidos.value = valor }

    fun alternarMonitorizado(sitio: SitioEntity) = viewModelScope.launch {
        repository.actualizar(sitio.copy(monitorizado = !sitio.monitorizado))
    }

    fun alternarFavorito(sitio: SitioEntity) = viewModelScope.launch {
        repository.actualizar(sitio.copy(favorito = !sitio.favorito))
    }

    fun borrar(sitio: SitioEntity) = viewModelScope.launch {
        repository.borrar(sitio)
    }
}
```
- **`stateIn`** (fase 6): convierte el `Flow` frío de Room en un `StateFlow` caliente con valor inicial.
- **`WhileSubscribed(5_000)`**: si la pantalla deja de observar (p. ej. app en segundo plano), espera 5 s antes de cortar la consulta. Así **una rotación** (que dura menos) no relanza la consulta.
- Si no queréis filtro, basta con `repository.sitios.stateIn(...)`.

### 11.2 `DetalleSitioViewModel.kt` — Detalle (mockup 02, patrón de la fase 7)
```kotlin
sealed interface DetalleUiState {
    data object Cargando : DetalleUiState
    data class Exito(val sitio: SitioEntity) : DetalleUiState
    data class Error(@StringRes val mensaje: Int) : DetalleUiState   // id de strings.xml, no texto fijo
}

class DetalleSitioViewModel(
    private val repository: SitioRepository,
    private val comprobador: ComprobadorSitio = ComprobadorSitio()
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    fun cargarDetalle(sitioId: Int) {
        viewModelScope.launch {
            _uiState.value = DetalleUiState.Cargando
            val sitio = withContext(Dispatchers.IO) { repository.obtenerPorId(sitioId) }
            _uiState.value = if (sitio != null) DetalleUiState.Exito(sitio)
                             else DetalleUiState.Error(R.string.error_sitio_no_encontrado)
        }
    }

    // Plus: botón "Reintentar comprobación"
    fun reintentarComprobacion() {
        val actual = (_uiState.value as? DetalleUiState.Exito)?.sitio ?: return
        viewModelScope.launch {
            _uiState.value = DetalleUiState.Cargando
            val (estado, ms) = withContext(Dispatchers.IO) { comprobador.comprobar(actual.url) }
            val actualizado = actual.copy(
                estado = estado,
                tiempoRespuestaMs = ms,
                ultimaComprobacion = System.currentTimeMillis()
            )
            repository.actualizar(actualizado)
            _uiState.value = DetalleUiState.Exito(actualizado)
        }
    }
}
```
- `sealed interface` → el `when` de la UI está **obligado** a tratar los tres estados (el compilador avisa si falta uno).
- `withContext(Dispatchers.IO)`: lo pide la fase 7. Matiz para la defensa: las funciones `suspend` de Room ya son seguras para el hilo principal; aun así se usa IO explícitamente, y **es imprescindible** para la petición HTTP del comprobador.
- `Error` guarda un `@StringRes Int`, no un texto: así respetamos la prohibición de textos fijos.

### 11.3 `SitioFormViewModel.kt` — Alta y edición
```kotlin
data class SitioFormState(
    val id: Int = 0,
    val nombre: String = "",
    val url: String = "",
    val cliente: String = "",
    val sslCaduca: String = "",      // "AAAA-MM-DD"
    val dominioCaduca: String = "",  // "AAAA-MM-DD"
    val ultimoDeploy: String = "",
    val monitorizado: Boolean = true,
    val favorito: Boolean = false
) {
    val urlValida: Boolean get() = url.startsWith("https://") && url.length > 8
    val fechasValidas: Boolean get() = listOf(sslCaduca, dominioCaduca).all { it.isBlank() || it.toLocalDateOrNull() != null }
    val esValido: Boolean get() = nombre.isNotBlank() && urlValida && fechasValidas
}

fun String.toLocalDateOrNull(): LocalDate? = try { LocalDate.parse(this) } catch (e: DateTimeParseException) { null }

class SitioFormViewModel(private val repository: SitioRepository) : ViewModel() {

    var formState by mutableStateOf(SitioFormState())
        private set

    var guardado by mutableStateOf(false)   // la UI navega atrás cuando pasa a true
        private set

    fun cargarParaEditar(sitioId: Int) = viewModelScope.launch {
        repository.obtenerPorId(sitioId)?.let { s ->
            formState = SitioFormState(
                id = s.id, nombre = s.nombre, url = s.url, cliente = s.cliente,
                sslCaduca = s.sslCaducaEpochDay?.let { LocalDate.ofEpochDay(it).toString() } ?: "",
                dominioCaduca = s.dominioCaducaEpochDay?.let { LocalDate.ofEpochDay(it).toString() } ?: "",
                ultimoDeploy = s.ultimoDeploy, monitorizado = s.monitorizado, favorito = s.favorito
            )
        }
    }

    fun onNombreChange(v: String) { formState = formState.copy(nombre = v) }
    fun onUrlChange(v: String) { formState = formState.copy(url = v.trim()) }
    fun onClienteChange(v: String) { formState = formState.copy(cliente = v) }
    fun onSslChange(v: String) { formState = formState.copy(sslCaduca = v) }
    fun onDominioChange(v: String) { formState = formState.copy(dominioCaduca = v) }
    fun onDeployChange(v: String) { formState = formState.copy(ultimoDeploy = v) }
    fun onMonitorizadoChange(v: Boolean) { formState = formState.copy(monitorizado = v) }

    fun guardar() {
        if (!formState.esValido) return
        viewModelScope.launch {
            val f = formState
            if (f.id == 0) {
                repository.insertar(f.toEntity())
            } else {
                // Conservamos estado/ms/uptime que ya tenía el sitio
                val previo = repository.obtenerPorId(f.id) ?: return@launch
                repository.actualizar(f.toEntity().copy(
                    estado = previo.estado, tiempoRespuestaMs = previo.tiempoRespuestaMs,
                    uptime30d = previo.uptime30d, ultimaComprobacion = previo.ultimaComprobacion
                ))
            }
            guardado = true
        }
    }
}

private fun SitioFormState.toEntity() = SitioEntity(
    id = id, nombre = nombre.trim(), url = url, cliente = cliente.trim(),
    sslCaducaEpochDay = sslCaduca.toLocalDateOrNull()?.toEpochDay(),
    dominioCaducaEpochDay = dominioCaduca.toLocalDateOrNull()?.toEpochDay(),
    ultimoDeploy = ultimoDeploy.trim(), monitorizado = monitorizado, favorito = favorito
)
```
- Aquí usamos **`mutableStateOf` en el ViewModel** (la UT2 admite `StateFlow` **o** `mutableStateOf`). Así mostramos ambas formas en el proyecto.
- En la fase 2 el estado vivía en el Composable con `remember`; al moverlo al ViewModel **sobrevive a la rotación** sin perder lo escrito.
- `esValido` replica la "validación dinámica" de la fase 2: el botón Guardar se deshabilita si no se cumple.
- Mejora opcional: sustituir los campos de fecha por un `DatePickerDialog` de Material 3.

### 11.4 `AppViewModelFactory.kt`
```kotlin
class AppViewModelFactory(private val repository: SitioRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(SitiosViewModel::class.java)       -> SitiosViewModel(repository)
        modelClass.isAssignableFrom(DetalleSitioViewModel::class.java) -> DetalleSitioViewModel(repository)
        modelClass.isAssignableFrom(SitioFormViewModel::class.java)    -> SitioFormViewModel(repository)
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
```
**Cómo se usa** (en `MainActivity` / `AppNavHost`):
```kotlin
val repository = (application as StudioApplication).repository
val factory = AppViewModelFactory(repository)
// … dentro de un composable de destino:
val vm: SitiosViewModel = viewModel(factory = factory)
```
**Qué explicar en la defensa:**
- Un ViewModel con parámetros en el constructor **no se puede crear con `SitiosViewModel(repo)` a mano** dentro de la UI: se crearía uno nuevo en cada recomposición y se perdería el estado.
- `viewModel(factory = …)` pide el ViewModel al `ViewModelStore` del destino de navegación. **Si ya existe, lo devuelve** (por eso sobrevive a rotaciones). **Si no existe, llama a `factory.create(...)`**, que es donde nosotros le pasamos el repositorio.
- El `as T` es un cast genérico que no se puede comprobar en tiempo de compilación; por eso `@Suppress("UNCHECKED_CAST")`. Es seguro porque antes comprobamos la clase con `isAssignableFrom`.
- La UI recibe la `factory`, pero **nunca llama al DAO**: solo el ViewModel usa el repositorio.

---

## 12. Navegación: sealed class, NavHost y Drawer

📄 *Fases 4, 6, 7 + UT2 §1.3*

**Decisión:** los mockups no muestran BottomBar; usamos **`ModalNavigationDrawer`** (fase 6) con hamburguesa en la `TopAppBar`. Justificación para el README: deja toda la altura de la pantalla para la lista de sitios y escala si en el futuro se añaden secciones (Ajustes, Alertas…).

### 12.1 `Ruta.kt`
```kotlin
sealed class Ruta(val path: String) {
    data object Panel      : Ruta("panel")
    data object NuevoSitio : Ruta("nuevo_sitio")
    data object AcercaDe   : Ruta("acerca_de")

    data object Detalle : Ruta("detalle/{sitioId}") {
        fun crearRuta(sitioId: Int) = "detalle/$sitioId"
    }
    data object Editar : Ruta("editar/{sitioId}") {
        fun crearRuta(sitioId: Int) = "editar/$sitioId"
    }

    companion object { const val ARG_SITIO_ID = "sitioId" }
}
```
**Cómo viajan los parámetros (pregunta segura en la defensa):**
1. En la lista, al pulsar la tarjeta: `navController.navigate(Ruta.Detalle.crearRuta(sitio.id))` → navega a la cadena `"detalle/7"`.
2. El `NavHost` tiene registrado el patrón `"detalle/{sitioId}"`. Navigation compara, ve que encaja y extrae `7` como el argumento `sitioId`.
3. Como declaramos `NavType.IntType`, lo convierte a `Int` y lo guarda en el `Bundle` del `NavBackStackEntry`.
4. En el destino: `backStackEntry.arguments?.getInt("sitioId")` → `7`.
5. La pantalla de detalle lanza `LaunchedEffect(sitioId) { vm.cargarDetalle(sitioId) }`.

> Navigation Compose moderno permite rutas "type-safe" con `@Serializable`; **no las usamos** porque la rúbrica pide `sealed class` con rutas y argumentos, como en la fase 7.

### 12.2 `AppNavHost.kt` (Drawer + Scaffold + NavHost)
```kotlin
@Composable
fun AppNavHost(factory: AppViewModelFactory) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                rutaActual = rutaActual,
                onDestino = { ruta ->
                    scope.launch { drawerState.close() }
                    navController.navigate(ruta.path) {
                        popUpTo(Ruta.Panel.path) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) {
        NavHost(navController = navController, startDestination = Ruta.Panel.path) {

            composable(Ruta.Panel.path) {
                val vm: SitiosViewModel = viewModel(factory = factory)
                PanelScreen(
                    viewModel = vm,
                    onAbrirMenu = { scope.launch { drawerState.open() } },
                    onSitioClick = { id -> navController.navigate(Ruta.Detalle.crearRuta(id)) },
                    onNuevoSitio = { navController.navigate(Ruta.NuevoSitio.path) }
                )
            }

            composable(
                route = Ruta.Detalle.path,
                arguments = listOf(navArgument(Ruta.ARG_SITIO_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val sitioId = backStackEntry.arguments?.getInt(Ruta.ARG_SITIO_ID) ?: return@composable
                val vm: DetalleSitioViewModel = viewModel(factory = factory)
                DetalleSitioScreen(
                    sitioId = sitioId,
                    viewModel = vm,
                    onVolver = { navController.popBackStack() },
                    onEditar = { navController.navigate(Ruta.Editar.crearRuta(sitioId)) }
                )
            }

            composable(Ruta.NuevoSitio.path) {
                val vm: SitioFormViewModel = viewModel(factory = factory)
                FormularioSitioScreen(sitioId = null, viewModel = vm,
                    onAbrirMenu = { scope.launch { drawerState.open() } },
                    onTerminado = { navController.popBackStack() })
            }

            composable(
                route = Ruta.Editar.path,
                arguments = listOf(navArgument(Ruta.ARG_SITIO_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val sitioId = backStackEntry.arguments?.getInt(Ruta.ARG_SITIO_ID) ?: return@composable
                val vm: SitioFormViewModel = viewModel(factory = factory)
                FormularioSitioScreen(sitioId = sitioId, viewModel = vm,
                    onAbrirMenu = null,
                    onTerminado = { navController.popBackStack() })
            }

            composable(Ruta.AcercaDe.path) {
                AcercaDeScreen(onAbrirMenu = { scope.launch { drawerState.open() } })
            }
        }
    }
}
```
- `drawerState.open()` / `close()` son **funciones suspend** (animación) → por eso van dentro de `scope.launch` (lo pide la fase 6).
- Cada destino tiene su propio `ViewModelStore`: el `SitioFormViewModel` de "nuevo" y el de "editar" son instancias distintas.
- `launchSingleTop` evita apilar la misma pantalla varias veces si se pulsa el mismo ítem del Drawer.

### 12.3 `AppDrawer.kt`
```kotlin
@Composable
fun AppDrawer(rutaActual: String?, onDestino: (Ruta) -> Unit) {
    ModalDrawerSheet {
        // Cabecera (fase 1 + fase 6): avatar circular con borde + nombre + rol
        Column(Modifier.padding(24.dp)) {
            Box(
                Modifier.size(64.dp).clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) { Text(stringResource(R.string.drawer_iniciales), style = MaterialTheme.typography.titleLarge) }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.drawer_rol), style = MaterialTheme.typography.bodyMedium)
        }
        HorizontalDivider()
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.menu_panel)) },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            selected = rutaActual == Ruta.Panel.path,
            onClick = { onDestino(Ruta.Panel) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.menu_nuevo_sitio)) },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            selected = rutaActual == Ruta.NuevoSitio.path,
            onClick = { onDestino(Ruta.NuevoSitio) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.menu_acerca_de)) },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            selected = rutaActual == Ruta.AcercaDe.path,
            onClick = { onDestino(Ruta.AcercaDe) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}
```

---

## 13. Interfaz con Jetpack Compose

📄 *Fases 1, 2, 3, 7 + UT2 §1.4*

### 13.1 Mapa de componentes obligatorios
| Componente | Dónde aparece |
|---|---|
| `LazyColumn` | `PanelScreen` (lista de sitios) |
| `Card` | `SitioCard` (lista), `MetricaCard` (detalle) |
| `OutlinedTextField` | Formulario (nombre, URL, cliente, fechas, deploy) + buscador del panel |
| `Checkbox` | Formulario ("Monitorizar este sitio"), `SitioCard` (actualización rápida), filtro "Solo caídos" |
| `Text` | En todas |
| `Button` / `IconButton` / `FloatingActionButton` | Guardar, Reintentar, favorito, borrar, añadir |
| `Scaffold` + `TopAppBar` | Todas las pantallas |
| `CircularProgressIndicator` | Detalle en estado `Cargando` |

### 13.2 `PanelScreen.kt` (mockup 01)
```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelScreen(
    viewModel: SitiosViewModel,
    onAbrirMenu: () -> Unit,
    onSitioClick: (Int) -> Unit,
    onNuevoSitio: () -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                navigationIcon = {
                    IconButton(onClick = onAbrirMenu) {
                        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.cd_abrir_menu))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevoSitio) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_nuevo_sitio))
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                label = { Text(stringResource(R.string.label_buscar)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                Checkbox(checked = estado.soloCaidos, onCheckedChange = viewModel::onSoloCaidosChange)
                Text(stringResource(R.string.label_solo_caidos))
            }

            if (estado.sitios.isEmpty()) {
                Text(stringResource(R.string.panel_vacio), modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(estado.sitios, key = { it.id }) { sitio ->
                        SitioCard(
                            sitio = sitio,
                            onClick = { onSitioClick(sitio.id) },
                            onMonitorizadoChange = { viewModel.alternarMonitorizado(sitio) },
                            onFavoritoClick = { viewModel.alternarFavorito(sitio) },
                            onBorrar = { viewModel.borrar(sitio) }
                        )
                    }
                }
            }
        }
    }
}
```
- `key = { it.id }` (fase 3): Compose identifica cada fila por su id; al borrar o reordenar no recompone toda la lista ni mezcla estados.
- `collectAsStateWithLifecycle()` (fase 5): deja de recoger el Flow cuando la app no está visible (ahorra batería).

### 13.3 `SitioCard.kt` + `EstadoIndicador.kt`
```kotlin
@Composable
fun EstadoIndicador(estado: EstadoSitio) {
    val (color, texto) = when (estado) {
        EstadoSitio.OK          -> Color(0xFF2F9E44) to R.string.estado_ok
        EstadoSitio.LENTO       -> Color(0xFFF08C00) to R.string.estado_lento
        EstadoSitio.CAIDO       -> Color(0xFFE03131) to R.string.estado_caido
        EstadoSitio.DESCONOCIDO -> Color(0xFF868E96) to R.string.estado_desconocido
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(texto), style = MaterialTheme.typography.labelMedium)  // color + texto (accesibilidad, UT1)
    }
}

@Composable
fun SitioCard(
    sitio: SitioEntity,
    onClick: () -> Unit,
    onMonitorizadoChange: () -> Unit,
    onFavoritoClick: () -> Unit,
    onBorrar: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {                       // weight: ocupa lo que sobre, sin ancho fijo
                Text(sitio.nombre, style = MaterialTheme.typography.titleMedium,
                     maxLines = 1, overflow = TextOverflow.Ellipsis)
                EstadoIndicador(sitio.estado)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sitio.monitorizado, onCheckedChange = { onMonitorizadoChange() })
                    Text(stringResource(R.string.label_monitorizado), style = MaterialTheme.typography.bodySmall)
                }
            }
            sitio.tiempoRespuestaMs?.let {
                Text(stringResource(R.string.formato_ms, it), style = MaterialTheme.typography.titleSmall)
            }
            IconButton(onClick = onFavoritoClick) {
                Icon(
                    if (sitio.favorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorito)
                )
            }
            IconButton(onClick = onBorrar) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_borrar))
            }
        }
    }
}
```
> Los nombres de sitio (`sitio.nombre`) **no son "hardcoded"**: son datos de la BD. Lo prohibido es escribir textos de interfaz literales en el código.
> Si `Icons.Outlined.FavoriteBorder` no aparece en `material-icons-core`, usad `Icons.Default.FavoriteBorder` o un icono de estrella.

### 13.4 `DetalleSitioScreen.kt` (mockup 02, fase 7)
```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSitioScreen(
    sitioId: Int,
    viewModel: DetalleSitioViewModel,
    onVolver: () -> Unit,
    onEditar: () -> Unit
) {
    LaunchedEffect(sitioId) { viewModel.cargarDetalle(sitioId) }   // se lanza al entrar (y si cambia el id)
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_detalle)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_volver))
                    }
                },
                actions = {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_editar))
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = estado) {
                DetalleUiState.Cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is DetalleUiState.Error -> Text(stringResource(s.mensaje), Modifier.align(Alignment.Center))
                is DetalleUiState.Exito -> DetalleContenido(s.sitio, onReintentar = viewModel::reintentarComprobacion)
            }
        }
    }
}
```
`DetalleContenido`: `Column` con `verticalScroll` → cabecera (nombre + `EstadoIndicador`) → rejilla de `MetricaCard` en filas de 2 con `Modifier.weight(1f)` (Estado, Uptime, Última respuesta, SSL caduca, Dominio caduca, Último deploy) → aviso si `ultimaComprobacion` es antigua → `Button(Modifier.fillMaxWidth())` "Reintentar comprobación".

Para los días: `pluralStringResource(R.plurals.dias_restantes, dias, dias)` → "1 día" / "9 días".

### 13.5 `FormularioSitioScreen.kt` (fase 2)
```kotlin
@Composable
fun FormularioSitioScreen(
    sitioId: Int?,
    viewModel: SitioFormViewModel,
    onAbrirMenu: (() -> Unit)?,
    onTerminado: () -> Unit
) {
    LaunchedEffect(sitioId) { if (sitioId != null) viewModel.cargarParaEditar(sitioId) }
    LaunchedEffect(viewModel.guardado) { if (viewModel.guardado) onTerminado() }
    val f = viewModel.formState

    // Scaffold + TopAppBar (título "Nuevo sitio" o "Editar sitio") …
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(f.nombre, viewModel::onNombreChange,
            label = { Text(stringResource(R.string.label_nombre)) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(f.url, viewModel::onUrlChange,
            label = { Text(stringResource(R.string.label_url)) },
            isError = f.url.isNotEmpty() && !f.urlValida,
            supportingText = { if (f.url.isNotEmpty() && !f.urlValida) Text(stringResource(R.string.error_url)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            singleLine = true, modifier = Modifier.fillMaxWidth())
        // … cliente, SSL (AAAA-MM-DD), dominio, último deploy …
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(f.monitorizado, viewModel::onMonitorizadoChange)
            Text(stringResource(R.string.label_monitorizar))
        }
        Button(onClick = viewModel::guardar, enabled = f.esValido, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_guardar))
        }
    }
}
```
- `verticalScroll`: en horizontal o en el Pixel pequeño, el formulario no cabe; sin scroll, el botón Guardar quedaría fuera de la pantalla.
- `enabled = f.esValido`: validación dinámica de la fase 2.

---

## 14. Recursos: strings.xml y adaptabilidad

📄 *Guia_Referencia_Actividad_1.pdf (Sección 1.3)*

### 14.1 Reglas
- **Prohibido** cualquier texto de interfaz literal en un Composable: `Text("Guardar")` ❌ → `Text(stringResource(R.string.btn_guardar))` ✅
- Nombres en **snake_case** con prefijo por tipo: `btn_`, `label_`, `titulo_`, `menu_`, `cd_` (contentDescription), `error_`, `estado_`.
- Apóstrofo: `\'`. Ampersand: `&amp;`.
- Parámetros: `%1$s` (texto), `%1$d` (entero) → `stringResource(R.string.x, valor)`.
- Constantes no traducibles: `translatable="false"`.
- Plurales: `<plurals>` + `pluralStringResource()`.
- Los `contentDescription` de iconos también van en `strings.xml` (accesibilidad).

### 14.2 `res/values/strings.xml` (base)
```xml
<resources>
    <string name="app_name" translatable="false">StudioApp</string>

    <!-- Drawer -->
    <string name="drawer_iniciales" translatable="false">YB</string>
    <string name="drawer_rol">Freelancer · Panel de sitios</string>
    <string name="menu_panel">Panel</string>
    <string name="menu_nuevo_sitio">Añadir sitio</string>
    <string name="menu_acerca_de">Acerca de</string>

    <!-- Panel -->
    <string name="panel_actualizado">Actualizado hace %1$d min</string>
    <string name="panel_vacio">Aún no hay sitios. Pulsa + para añadir el primero.</string>
    <string name="label_buscar">Buscar sitio</string>
    <string name="label_solo_caidos">Solo caídos</string>
    <string name="label_monitorizado">Monitorizado</string>
    <string name="formato_ms">%1$d ms</string>

    <!-- Estados (color + texto) -->
    <string name="estado_ok">Operativo</string>
    <string name="estado_lento">Lento</string>
    <string name="estado_caido">Caída</string>
    <string name="estado_desconocido">Sin comprobar</string>

    <!-- Detalle -->
    <string name="titulo_detalle">Detalle del sitio</string>
    <string name="metrica_estado">Estado</string>
    <string name="metrica_uptime">Uptime 30 días</string>
    <string name="metrica_ultima_respuesta">Última respuesta</string>
    <string name="metrica_ssl">SSL caduca</string>
    <string name="metrica_dominio">Dominio caduca</string>
    <string name="metrica_deploy">Último deploy</string>
    <string name="formato_uptime">%1$.1f %%</string>
    <string name="aviso_desactualizado">Los datos pueden estar desactualizados si el teléfono no tiene conexión.</string>
    <string name="btn_reintentar">Reintentar comprobación</string>
    <string name="error_sitio_no_encontrado">No se ha encontrado el sitio.</string>
    <string name="sin_dato">—</string>

    <!-- Formulario -->
    <string name="titulo_nuevo_sitio">Nuevo sitio</string>
    <string name="titulo_editar_sitio">Editar sitio</string>
    <string name="label_nombre">Nombre del sitio</string>
    <string name="label_url">URL (https://…)</string>
    <string name="label_cliente">Cliente</string>
    <string name="label_ssl">Caducidad SSL (AAAA-MM-DD)</string>
    <string name="label_dominio">Caducidad dominio (AAAA-MM-DD)</string>
    <string name="label_deploy">Último deploy (p. ej. v1.4.2)</string>
    <string name="label_monitorizar">Monitorizar este sitio</string>
    <string name="error_url">La URL debe empezar por https://</string>
    <string name="btn_guardar">Guardar sitio</string>

    <!-- Acerca de -->
    <string name="acerca_descripcion">StudioApp centraliza el estado de tus sitios web: disponibilidad, tiempo de respuesta, caducidad de SSL y dominio, y último despliegue.</string>

    <!-- Accesibilidad -->
    <string name="cd_abrir_menu">Abrir menú</string>
    <string name="cd_nuevo_sitio">Añadir sitio</string>
    <string name="cd_favorito">Marcar como favorito</string>
    <string name="cd_borrar">Borrar sitio</string>
    <string name="cd_volver">Volver</string>
    <string name="cd_editar">Editar sitio</string>

    <plurals name="dias_restantes">
        <item quantity="one">%d día</item>
        <item quantity="other">%d días</item>
    </plurals>
</resources>
```

### 14.3 Adaptabilidad (sin tamaños rígidos)
| Hacer ✅ | Evitar ❌ |
|---|---|
| `Modifier.fillMaxWidth()`, `weight(1f)` | `Modifier.width(360.dp)` en contenedores |
| `verticalScroll` en formularios y detalle | Columnas largas sin scroll |
| `maxLines` + `TextOverflow.Ellipsis` en nombres largos | Textos que empujan iconos fuera de la tarjeta |
| `dp` solo para paddings, iconos y espacios | Alturas fijas para tarjetas con texto |
| Estado en el ViewModel (sobrevive a la rotación) | Estado importante en `remember` (se pierde al rotar) |
| Tipografía de `MaterialTheme.typography` (respeta el tamaño de fuente del sistema) | `fontSize` fijos por todas partes |

Plus para tableta: en `MainActivity` usar `LocalConfiguration.current.screenWidthDp >= 600` para mostrar lista + detalle lado a lado (variante tableta de la UT1).

---

## 15. Metodología de trabajo (sprints, Git, Definition of Done)

### 15.1 Enfoque
Trabajo **incremental por capas, de abajo arriba** (datos → lógica → navegación → UI → pruebas), igual que las fases de DAMFlix, pero aplicado a StudioApp. Cada sprint termina con **la app compilando** y **un commit** (o varios). Así siempre hay una versión entregable y el historial cuenta la evolución, que es lo que pide el profesor.

### 15.2 Sprints

| Sprint | Objetivo | Tareas | Entregable verificable | Criterio de la rúbrica |
|---|---|---|---|---|
| **0. Preparación** | Proyecto base | Crear proyecto (minSdk 26), repo Git + `.gitignore`, dependencias, paquetes vacíos, Manifest, `strings.xml` inicial, tema con colores de los mockups | Compila y muestra "StudioApp" | 5 |
| **1. Datos** | Room funcionando | `EstadoSitio`, `SitioEntity`, `SitioDao`, `AppDatabase`, `SitioRepository`, `StudioApplication` | Insertar un sitio de prueba y verlo en **App Inspection > Database Inspector** | 1 |
| **2. Lógica** | ViewModels + Factory | `SitiosViewModel`, `DetalleSitioViewModel` + `DetalleUiState`, `SitioFormViewModel`, `AppViewModelFactory` | Compila; sin UI aún | 2 |
| **3. Navegación** | Esqueleto navegable | `Ruta`, `AppNavHost`, `AppDrawer`, pantallas vacías con `Scaffold` + `TopAppBar` | Se navega por el Drawer a las 3 pantallas sin crash | 3 |
| **4. Panel** | Mockup 01 | `PanelScreen`, `SitioCard`, `EstadoIndicador`, FAB, Checkbox, favorito, borrar | Lista reactiva; Checkbox/favorito/borrar actualizan al instante | 1, 4 |
| **5. Formulario** | Alta y edición | `FormularioSitioScreen`, validación, ruta `editar/{id}` | Crear y editar sitios; botón deshabilitado si no es válido | 1, 4 |
| **6. Detalle** | Mockup 02 | `DetalleSitioScreen`, `MetricaCard`, `LaunchedEffect`, `CircularProgressIndicator`, volver | Pulsar tarjeta → detalle correcto del id pulsado | 3, 4 |
| **7. Plus** | Valor añadido | `ComprobadorSitio` + Reintentar, filtro, banner sin conexión, (permiso notificaciones) | Reintentar cambia estado y ms reales | 4 |
| **8. Calidad** | Pulido | Revisar textos fijos (buscar `Text("`), limpiar imports, comentarios KDoc breves, rotación | Ningún texto literal en la UI | 4, 5 |
| **9. Pruebas** | Evidencias | Protocolo §16 en ≥ 2 AVD, capturas | Carpeta `docs/capturas/` completa | 5 |
| **10. Entrega** | README + defensa | README (§17), AI Log (§18), ensayo defensa (§19), último push con margen | Repo listo / zip limpio | Todos |

### 15.3 Forma de trabajo: desarrollador único + IA
El proyecto lo desarrolla **una sola persona (Yeison Bedoya)** con **Claude (Claude Code) como asistente**. El reparto es:

| Quién | Hace |
|---|---|
| **Yeison** | Decide el alcance y el diseño, revisa cada archivo, ejecuta y prueba en el emulador, aprueba cada commit y defiende el proyecto. |
| **Claude** | Propone y escribe código siguiendo este documento, compila con Gradle, explica cada pieza y documenta en la bitácora y en el AI Log. |

**Ciclo de cada sprint:**
1. Crear la rama `sprint/N-nombre` desde `main`.
2. Implementar en pasos pequeños, cada uno con su commit.
3. Compilar (`gradlew assembleDebug`) y, si hay UI, ejecutar en el emulador.
4. Revisión humana: Yeison lee el código y pregunta lo que no entienda. Eso sirve de ensayo para la defensa.
5. Documentar en `docs/BITACORA.md` (qué se hizo, decisiones, problemas, verificación) y en `docs/AI_LOG.md`.
6. Fusionar en `main` con `git merge --no-ff` para que en el historial se vea cada sprint como un bloque.

`main` siempre compila. Nunca se usa `push --force`.

### 15.4 Plan de commits (historial progresivo)
Formato: `tipo(ámbito): descripción en presente`. Tipos: `feat`, `fix`, `refactor`, `docs`, `style`, `chore`, `test`.

```
chore: crear proyecto Compose con minSdk 26 y .gitignore
chore(deps): añadir Navigation Compose, ViewModel y Room con KSP
chore(manifest): declarar permisos INTERNET y ACCESS_NETWORK_STATE
feat(data): crear SitioEntity y enum EstadoSitio
feat(data): crear SitioDao con CRUD y consulta reactiva Flow
feat(data): crear AppDatabase Singleton y SitioRepository
feat(app): añadir StudioApplication como contenedor de dependencias
feat(viewmodel): crear SitiosViewModel con stateIn
feat(viewmodel): crear DetalleSitioViewModel y DetalleUiState
feat(viewmodel): crear SitioFormViewModel con validación
feat(viewmodel): añadir AppViewModelFactory
feat(navigation): definir rutas con sealed class Ruta
feat(navigation): añadir NavHost con ModalNavigationDrawer
feat(ui): implementar PanelScreen con LazyColumn y SitioCard
feat(ui): añadir Checkbox monitorizado, favorito y borrado en tarjeta
feat(ui): implementar formulario de alta de sitio
feat(navigation): añadir ruta editar/{sitioId} con argumento
feat(ui): implementar DetalleSitioScreen con estados de carga
feat(data): añadir ComprobadorSitio para reintentar comprobación
feat(ui): añadir buscador y filtro Solo caídos
style(ui): ajustar colores y espaciados a los mockups de Figma
refactor(ui): externalizar textos restantes a strings.xml
fix(ui): añadir scroll al formulario en pantallas pequeñas
docs: añadir README con alcance, capturas y uso de IA
```

### 15.5 `.gitignore` mínimo
```
*.iml
.gradle/
/local.properties
/.idea/
.DS_Store
/build/
/app/build/
/captures/
.externalNativeBuild/
.cxx/
.kotlin/
```
> `local.properties` contiene la ruta de vuestro SDK: no se sube.

### 15.6 Definition of Done (una tarea está "hecha" cuando…)
- [ ] Compila sin errores y sin warnings nuevos importantes.
- [ ] Probada en el emulador (al menos uno).
- [ ] Ningún texto de interfaz literal; todo en `strings.xml`.
- [ ] Ningún Composable toca el DAO/BD.
- [ ] Quien la escribió sabe explicar cada línea (si viene de IA: revisada y anotada en el AI Log).
- [ ] Commit con mensaje descriptivo.

---

## 16. Pruebas y evidencias

### 16.1 AVDs a crear (`Device Manager > Create Virtual Device`)
| AVD | Hardware | Imagen | Uso |
|---|---|---|---|
| `Pixel_Small_API26` | Pixel 4a / pantalla ~5" | **API 26** | Versión mínima, pantalla estrecha |
| `Pixel_API33` | Pixel 7 | **API 33** | Perfil estándar |
| `Tablet_API34` *(plus)* | Pixel Tablet / Medium Tablet | **API 34** | Pantalla ancha, rotación |

### 16.2 Protocolo de pruebas (repetir en cada AVD)
| # | Prueba | Pasos | Resultado esperado | ✅ |
|---|---|---|---|---|
| P1 | Arranque | Instalar y abrir | Panel vacío con mensaje, sin crash | |
| P2 | Crear | FAB → rellenar 3 sitios → Guardar | Aparecen en la lista al instante | |
| P3 | Validación | Dejar nombre vacío o URL sin https | Botón Guardar deshabilitado, error en URL | |
| P4 | Actualizar (Checkbox) | Desmarcar "Monitorizado" en una tarjeta | Cambia al momento | |
| P5 | Favorito | Pulsar corazón | Se marca y el sitio sube arriba | |
| P6 | Detalle con parámetro | Pulsar la 2.ª tarjeta | Se ve el detalle **de ese** sitio (comprobar nombre) | |
| P7 | Editar | Detalle → lápiz → cambiar deploy → Guardar | Detalle/lista muestran el cambio | |
| P8 | Borrar | Papelera en una tarjeta | Desaparece | |
| P9 | **Persistencia** | Cerrar desde *Recientes* (deslizar) **y** *Ajustes > Apps > Forzar detención* → reabrir | Los datos siguen ahí | |
| P10 | Rotación | Girar con el formulario a medio rellenar | No se pierde lo escrito; nada se corta | |
| P11 | Drawer | Abrir con hamburguesa y con gesto; navegar a cada sección | Fluido, ítem seleccionado resaltado | |
| P12 | Atrás | Botón atrás del sistema desde detalle/formulario | Vuelve a la pantalla anterior | |
| P13 *(plus)* | Reintentar | Detalle → Reintentar con una URL real | Cambia estado y ms | |
| P14 *(plus)* | Sin conexión | Modo avión → abrir app | Datos de Room visibles + banner | |

### 16.3 Evidencias para el README
Guardar en `docs/capturas/` con nombres claros:
```
docs/capturas/
├── mockup_01_lista.png       ← recortes de pantallas_figma.png
├── mockup_02_detalle.png
├── api26_panel.png
├── api26_detalle.png
├── api26_formulario.png
├── api33_panel.png
├── api33_detalle.png
├── api33_drawer.png
├── api33_persistencia_antes.png / _despues.png
├── tablet_panel_horizontal.png   (plus)
└── database_inspector.png        ← tabla "sitios" en App Inspection (muy buena prueba de Room)
```
Extra muy recomendable: un GIF corto (o vídeo) del flujo crear → cerrar app → reabrir.

---

## 17. Plantilla del README.md de entrega

```markdown
# StudioApp — MVP (UT2 · PGL)

App Android para freelancers y agencias pequeñas que centraliza el estado de sus sitios web:
disponibilidad, tiempo de respuesta, caducidad de SSL y dominio, y último despliegue.

**Tecnologías:** Kotlin · Jetpack Compose (Material 3) · MVVM · Room · Navigation Compose · Corrutinas/Flow
**minSdk:** 26 (Android 8.0) · **targetSdk:** XX

## 1. Cómo ejecutar
1. Abrir la carpeta en Android Studio.
2. Esperar a la sincronización de Gradle.
3. Ejecutar `app` en un emulador API 26+.

## 2. Arquitectura
(Diagrama de capas UI → ViewModel → Repositorio → Room y estructura de paquetes)

## 3. Alcance implementado respecto a los mockups de la UT1
| Mockup UT1 | Estado en el MVP | Comentario |
|---|---|---|
| 01 Lista con semáforo | ✅ Implementado | LazyColumn + Card, datos reactivos de Room |
| 02 Detalle de sitio | ✅ Implementado | Navegación con id, estados Cargando/Éxito/Error |
| Formulario alta/edición | ✅ Añadido | No estaba en los mockups; necesario para introducir sitios |
| 03 Permiso notificaciones | ⏳ Pospuesto / ✅ | … |
| 04 Biometría | ⏳ Pospuesto | Requiere androidx.biometric; fuera del objetivo de la UT2 |
| 05 Sin conexión | ✅ Parcial | Room actúa de caché; banner de aviso |
| 06 Widget | ⏳ Pospuesto | Requiere Glance/AppWidget |
**Navegación:** se eligió ModalNavigationDrawer porque …

## 4. Comparativa Mockup UT1 vs App (UT2)
| Pantalla | Mockup (Figma) | Pixel API 26 | Pixel API 33 |
|---|---|---|---|
| Panel | ![](docs/capturas/mockup_01_lista.png) | ![](docs/capturas/api26_panel.png) | ![](docs/capturas/api33_panel.png) |
| Detalle | ![](docs/capturas/mockup_02_detalle.png) | ![](docs/capturas/api26_detalle.png) | ![](docs/capturas/api33_detalle.png) |

## 5. Pruebas realizadas
(Tabla del protocolo con resultados por AVD + evidencia de persistencia + Database Inspector)

## 6. Uso de IA (AI Log)
(ver plantilla)

## 7. Próximos pasos
WorkManager cada 15 min, notificaciones de caída, BiometricPrompt, widget con Glance, layout tableta lista-detalle.

## Autoría
Yeison Bedoya · 2º DAM · CIFP Villa de Agüimes
```

---

## 18. Uso de IA (AI Log)

📄 *UT2 §4.1: "No se penaliza usar la IA; se penaliza ocultar su uso o entregar código generado sin revisar."*

**Qué anotar:** herramienta, para qué, qué se generó, qué se revisó/cambió **vosotros**, y qué aprendisteis. Ir rellenándolo **durante** el proyecto, no al final.

```markdown
## Uso de IA

| Fecha | Herramienta | Tarea | Resultado | Revisión humana |
|---|---|---|---|---|
| 2026-11-28 | Claude (Claude Code) | Resumir los PDFs de las fases y la actividad UT2 en un documento de contexto y plan de trabajo | `CONTEXTO_PROYECTO_StudioApp.md` | Contrastado con los PDFs; adaptado el alcance |
| … | Claude | Esqueleto de SitioDao y AppDatabase | Código base | Revisado línea a línea; cambiado el ORDER BY; probado en Database Inspector |
| … | Claude | Error "cannot find implementation for AppDatabase" | Faltaba `ksp(room-compiler)` | Entendido el papel de KSP |
| … | Claude | Datos de prueba (5 sitios realistas) | Lista de URLs/fechas | Sustituidas por dominios propios / de ejemplo |

**Conclusión:** la IA se usó como asistente de documentación, depuración y generación de esqueletos.
Todas las decisiones de arquitectura, el alcance y la revisión final son del autor,
que puede explicar cada parte del código.
```

---

## 19. Preparación de la defensa oral

> Si no sabéis explicar la **Factory**, cómo **viajan los parámetros** o cómo opera el **DAO**, la práctica **no se supera**. Ensayad estas respuestas en voz alta, con el código abierto.

**P1. ¿Qué es MVVM y cómo lo aplicáis?**
Separamos vista (Composables, solo pintan y emiten eventos), ViewModel (estado y lógica, sobrevive a rotaciones) y modelo (Repositorio + Room). La vista observa el estado del ViewModel; nunca accede a la BD.

**P2. ¿Cómo funciona vuestra `ViewModelProvider.Factory`?**
`AppViewModelFactory` recibe el `SitioRepository` en su constructor. Cuando una pantalla pide `viewModel(factory = factory)`, el sistema busca en el `ViewModelStore`; si no hay instancia, llama a `create(modelClass)`, que compara la clase con `isAssignableFrom` y construye el ViewModel correcto pasándole el repositorio. Es necesaria porque nuestros ViewModels tienen parámetros en el constructor y el sistema, por defecto, solo sabe crear ViewModels sin parámetros.

**P3. ¿De dónde sale el repositorio que recibe la Factory?**
De `StudioApplication` (registrada en el Manifest con `android:name`). Crea la BD y el repositorio con `by lazy`, una sola vez para toda la app. Es inyección de dependencias manual, sin Hilt.

**P4. ¿Cómo viaja el `id` al detalle?**
`navigate(Ruta.Detalle.crearRuta(7))` → `"detalle/7"` → el NavHost encaja con `"detalle/{sitioId}"` → `navArgument` con `IntType` lo convierte a Int → `backStackEntry.arguments?.getInt("sitioId")` → `LaunchedEffect(sitioId)` llama a `cargarDetalle(7)`.

**P5. ¿Por qué una `sealed class` para las rutas?**
Centraliza todas las rutas en un tipo cerrado: no hay cadenas sueltas repetidas por el código (menos errores de escritura) y `crearRuta()` construye la ruta con argumentos de forma segura.

**P6. ¿Cómo funciona el DAO?**
Es una interfaz con anotaciones; **KSP genera en compilación** la clase que la implementa (`SitioDao_Impl`) con el SQL real. `@Insert/@Update/@Delete` generan las sentencias a partir de la entidad (por clave primaria). `@Query` ejecuta nuestro SQL, que Room **valida al compilar**. Las funciones `suspend` se ejecutan fuera del hilo principal; la que devuelve `Flow` emite una lista nueva cada vez que cambia la tabla.

**P7. ¿Por qué la lista se actualiza sola al marcar un Checkbox?**
Ver §7.3: Update → Room invalida la tabla → `Flow` emite → `stateIn` actualiza el `StateFlow` → `collectAsStateWithLifecycle` recompone.

**P8. ¿Qué hace `stateIn` y por qué `WhileSubscribed(5000)`?**
Convierte el Flow de Room en un `StateFlow` con valor inicial que vive en `viewModelScope`. Con `WhileSubscribed(5000)` la consulta se mantiene 5 s tras dejar de observar: sobrevive a una rotación sin relanzarse, pero se para si la app pasa a segundo plano.

**P9. ¿Por qué Singleton en la base de datos?**
Crear la BD es costoso y varias instancias podrían provocar inconsistencias. `@Volatile` + `synchronized` + doble comprobación garantizan una única instancia aunque dos hilos la pidan a la vez. Se usa `applicationContext` para no retener la Activity.

**P10. ¿Qué diferencia hay con la fase 5 (SQLite nativo)?**
Allí escribíamos el SQL a mano con `SQLiteOpenHelper`, leíamos con `Cursor`, escribíamos con `ContentValues` y el ViewModel tenía que **volver a consultar** tras cada escritura. Room genera ese código, valida el SQL al compilar y, con `Flow`, avisa solo de los cambios.

**P11. ¿Qué es `viewModelScope` y `Dispatchers.IO`?**
`viewModelScope` es un ámbito de corrutinas que se cancela automáticamente cuando el ViewModel se destruye (no hay fugas). `Dispatchers.IO` es un grupo de hilos pensado para disco y red; lo usamos en la lectura del detalle (fase 7) y en la comprobación HTTP, para no bloquear la interfaz.

**P12. ¿Por qué `LaunchedEffect(sitioId)`?**
Ejecuta la carga una vez al entrar en la pantalla y solo vuelve a ejecutarse si cambia `sitioId`. Si llamáramos a `cargarDetalle` directamente en el cuerpo del Composable, se ejecutaría en **cada recomposición**.

**P13. ¿Qué pasa si cambiáis un campo de la entidad?**
Room detecta que el esquema no coincide: hay que subir `version` y escribir una `Migration`, o en desarrollo usar `fallbackToDestructiveMigration()` (borra datos).

**P14. ¿Cómo evitáis textos fijos y tamaños rígidos?**
Todo en `strings.xml` (incluidos `contentDescription` y plurales). Layouts con `fillMaxWidth`, `weight`, `verticalScroll`, `TextOverflow.Ellipsis`; probado en API 26 (pequeño) y API 33, en vertical y horizontal.

**P15. ¿Por qué minSdk 26 y qué permisos declaráis?**
Viene del análisis de la UT1 (Android 8+, que además nos da `java.time` para las fechas de caducidad). `INTERNET` para comprobar los sitios, `ACCESS_NETWORK_STATE` para el aviso sin conexión. `POST_NOTIFICATIONS` solo se pediría en tiempo de ejecución en API 33+.

**P16. ¿Qué hizo la IA y qué hicisteis vosotros?**
Responder con el AI Log en la mano: ejemplos concretos de qué se pidió, qué se corrigió y qué se aprendió.

---

## 20. Valor profesional: qué problema resuelve y qué demuestra

### 20.1 Para el usuario (ámbito laboral de un freelancer/agencia)
| Antes | Con StudioApp |
|---|---|
| Revisar a mano varios paneles de hosting y registradores | Un panel con el semáforo de todos los sitios |
| Enterarse de una caída por un correo del cliente | Se ve en la app (y, en la siguiente versión, por notificación) |
| Un SSL caducado deja el sitio "No seguro" sin previo aviso | Días restantes de SSL y dominio siempre visibles, en ámbar si quedan pocos |
| No saber qué versión está desplegada | Último deploy registrado por sitio |
| Sin cobertura no se puede consultar nada | Room guarda la última copia: funciona sin conexión |

### 20.2 Qué demuestra el proyecto (competencias)
- **Arquitectura limpia y mantenible:** capas separadas; cambiar Room por una API remota solo afecta al repositorio.
- **Programación reactiva:** Flow → StateFlow → Compose, sin recargas manuales.
- **Concurrencia segura:** corrutinas con ámbito ligado al ciclo de vida.
- **Diseño centrado en el dispositivo:** decisiones de la UT1 (minSdk, permisos, offline, accesibilidad color+texto) llevadas al código.
- **Proceso profesional:** sprints, commits atómicos, Definition of Done, pruebas en varios dispositivos, documentación y uso trazable de la IA.

### 20.3 Hoja de ruta (para mencionar como evolución)
1. `WorkManager` con `PeriodicWorkRequest` (15 min) reutilizando `ComprobadorSitio`.
2. Notificación al detectar `CAIDO` (con permiso en API 33+, mockup 03).
3. `BiometricPrompt` al abrir la app (mockup 04).
4. Widget con Glance leyendo el resumen "4 / 5" (mockup 06).
5. Layout lista-detalle en tableta.
6. Historial de comprobaciones (segunda entidad `ComprobacionEntity` relacionada por `sitioId`) para calcular el uptime real.

---

## 21. Errores típicos y cómo evitarlos

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Using kotlin.sourceSets DSL … not allowed with built-in Kotlin` | KSP 2.2.x con AGP 9 | KSP 2.3.x o superior |
| `cannot find implementation for …AppDatabase` | Falta `ksp(libs.androidx.room.compiler)` o el plugin KSP | Revisar §9.2 y sincronizar Gradle |
| Crash al abrir: `ClassCastException … StudioApplication` | Falta `android:name=".StudioApplication"` en el Manifest | Añadirlo |
| `Cannot access database on the main thread` | Llamar a una función no-`suspend` del DAO fuera de corrutina | Hacerla `suspend` y llamarla en `viewModelScope.launch` |
| Crash al abrir tras cambiar la entidad | Esquema distinto a la versión guardada | Subir `version` + migración, o desinstalar la app del emulador en desarrollo |
| El detalle muestra siempre el mismo sitio / se recarga sin parar | `cargarDetalle` llamado fuera de `LaunchedEffect` | Usar `LaunchedEffect(sitioId)` |
| `IllegalArgumentException: navigation destination … not found` | La ruta navegada no coincide con la registrada | Usar siempre `Ruta.X.path` y `crearRuta()`, nunca cadenas sueltas |
| La lista no se actualiza tras guardar | El DAO devuelve `List` en vez de `Flow`, o no se usa `stateIn` | Devolver `Flow<List<…>>` |
| `Icons.Default.Menu` no se encuentra | Falta `material-icons-core` | Añadir la dependencia |
| Lo escrito en el formulario se pierde al girar | Estado en `remember` | Moverlo al ViewModel (o `rememberSaveable`) |
| `NetworkOnMainThreadException` | Petición HTTP fuera de `Dispatchers.IO` | `withContext(Dispatchers.IO) { … }` |
| `CLEARTEXT communication not permitted` | URL `http://` | Usar `https://` |
| Datos perdidos antes de las capturas | `fallbackToDestructiveMigration()` tras un cambio | Volver a crear los datos de prueba antes de capturar |

---

## 22. Glosario

| Término | Definición breve |
|---|---|
| **MVP** | Producto Mínimo Viable: la versión más pequeña que ya aporta valor y funciona. |
| **MVVM** | Model-View-ViewModel. Separa interfaz, estado/lógica y datos. |
| **Composable** | Función `@Composable` que describe una parte de la UI en Compose. |
| **Recomposición** | Compose vuelve a ejecutar los Composables cuyo estado ha cambiado. |
| **State / `mutableStateOf`** | Valor observable por Compose; al cambiar, recompone a quien lo lee. |
| **`remember` / `rememberSaveable`** | Guarda un valor entre recomposiciones / también tras rotar. |
| **ViewModel** | Clase que guarda el estado de una pantalla y sobrevive a cambios de configuración. |
| **`viewModelScope`** | Ámbito de corrutinas que se cancela al destruirse el ViewModel. |
| **Factory** | Clase que sabe construir ViewModels con parámetros. |
| **Flow** | Flujo asíncrono de valores (frío: empieza al recogerse). |
| **StateFlow** | Flow caliente que siempre tiene un valor actual. |
| **`stateIn`** | Convierte un Flow en StateFlow dentro de un ámbito. |
| **`collectAsStateWithLifecycle`** | Recoge un Flow en Compose respetando el ciclo de vida. |
| **Corrutina** | Tarea asíncrona ligera de Kotlin que puede suspenderse sin bloquear hilos. |
| **`suspend`** | Función que solo puede llamarse desde una corrutina. |
| **`Dispatchers.IO`** | Hilos para operaciones de disco y red. |
| **Room** | ORM de Android sobre SQLite: genera el código de acceso a datos. |
| **`@Entity` / `@Dao` / `@Database`** | Tabla / interfaz de operaciones / base de datos de Room. |
| **KSP** | Kotlin Symbol Processing: genera código en compilación (lo usa Room). |
| **Singleton** | Patrón que garantiza una única instancia de una clase. |
| **Repositorio** | Clase que abstrae el origen de los datos para el ViewModel. |
| **NavHost / NavController** | Contenedor de destinos / objeto que navega entre ellos. |
| **`navArgument`** | Declaración de un argumento de ruta y su tipo. |
| **`LaunchedEffect`** | Efecto que lanza una corrutina al entrar en composición o cambiar su clave. |
| **ModalNavigationDrawer** | Menú lateral desplegable de Material 3. |
| **AVD** | Android Virtual Device: emulador configurado. |
| **Database Inspector** | Herramienta de Android Studio para ver las tablas de Room en vivo. |
| **SSL / TLS** | Certificado que permite `https`; si caduca, el navegador marca el sitio como no seguro. |
| **Uptime** | Porcentaje de tiempo que un sitio ha estado disponible. |
