# StudioApp — MVP (UT2 · PGL · 2º DAM)

App Android para freelancers y agencias pequeñas que centraliza el estado de sus sitios web: disponibilidad, tiempo de respuesta, caducidad de SSL y dominio, y último despliegue.

**Tecnologías:** Kotlin · Jetpack Compose (Material 3) · MVVM · Room · Navigation Compose · Corrutinas/Flow
**minSdk:** 26 (Android 8.0) · **targetSdk / compileSdk:** 37

> 🚧 **Estado:** Sprint 0 completado (proyecto configurado). Este README se completa al final con el alcance, las capturas comparativas y las pruebas.

**Repositorio:** https://github.com/yeisonbedoy-crypto/StudioApp

## Cómo ejecutar
1. Abrir la carpeta `StudioApp` en Android Studio.
2. Esperar a que Gradle sincronice.
3. Ejecutar la configuración `app` en un emulador con API 26 o superior.

Por terminal (Windows): `gradlew.bat assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`

## Documentación del proyecto
| Documento | Contenido |
|---|---|
| [docs/CONTEXTO_PROYECTO.md](docs/CONTEXTO_PROYECTO.md) | Documento maestro: requisitos de la actividad, rúbrica, idea UT1, arquitectura, plan de sprints, pruebas, defensa |
| [docs/BITACORA.md](docs/BITACORA.md) | Diario de desarrollo por sprint: decisiones, problemas y verificación |
| [docs/AI_LOG.md](docs/AI_LOG.md) | Uso de IA: herramientas, tareas y revisión |

## Progreso
| Sprint | Contenido | Estado |
|---|---|---|
| 0 | Proyecto, dependencias, Manifest, Git | ✅ |
| 1 | Datos: Entity, DAO, Database, Repository | ✅ (7/7 tests) |
| 2 | ViewModels + Factory | ✅ (16/16 tests unitarios) |
| 3 | Navegación: sealed class, NavHost, Drawer | ✅ |
| 4 | Panel (mockup 01) | ✅ |
| 5 | Formulario alta/edición | ✅ |
| 6 | Detalle (mockup 02) | ✅ |
| 7 | Extras: reintentar comprobación, filtro, sin conexión | ✅ |
| 8 | Calidad | ✅ |
| 9 | Pruebas en AVD | ✅ (API 26 + API 33) |
| 10 | Entrega | ⏳ |

## Uso de IA
Ver [docs/AI_LOG.md](docs/AI_LOG.md).

## Autoría
Yeison Bedoya · 2º DAM · CIFP Villa de Agüimes
