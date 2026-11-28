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
