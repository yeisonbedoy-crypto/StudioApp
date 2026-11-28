# Uso de IA (AI Log) · StudioApp

Registro de uso de herramientas de IA, como exige el apartado 4.1 de la actividad UT2. Se rellena **durante** el desarrollo, no al final.

**Herramienta principal:** Claude (Claude Code, extensión de VS Code), modelo Claude Opus.
**Criterio:** la IA propone, explica y escribe código. El autor revisa cada archivo, lo ejecuta en el emulador, decide si se acepta y debe poder explicarlo en la defensa oral.

| Fecha | Sprint | Tarea | Qué aportó la IA | Revisión / decisión del autor |
|---|---|---|---|---|
| 2026-11-28 | — | Análisis de la documentación | Extrajo y resumió los PDFs (actividad UT2, fases 1-7 de DAMFlix, guía técnica) y la idea de la UT1 en `docs/CONTEXTO_PROYECTO.md`: rúbrica, arquitectura, plan de sprints y preguntas de defensa | Contrastado con los PDFs. El autor fijó el nombre StudioApp y que el desarrollo es individual |
| 2026-11-28 | 0 | Creación del proyecto | Generó la configuración de Gradle, el Manifest, el tema con la paleta de los mockups, el icono y la pantalla provisional | Revisado; minSdk 26 tomado de la UT1 |
| 2026-11-28 | 0 | Resolución de errores de compilación | Diagnosticó el escape del regex en `settings.gradle.kts` y la incompatibilidad de KSP 2.2.10-2.0.2 con el Kotlin integrado de AGP 9; propuso KSP 2.3.14 tras consultar Maven Central | Aceptado tras compilar con éxito. Aprendizaje documentado en la bitácora |
| 2026-11-28 | 0 | Prueba en emulador | Arrancó el AVD, instaló la APK y tomó la captura de verificación | Captura revisada |
| 2026-11-28 | 1 | Capa de datos Room | Escribió EstadoSitio, SitioEntity, SitioDao, AppDatabase (Singleton), SitioRepository, StudioApplication y los datos de ejemplo, con comentarios explicativos | Pendiente de revisión línea a línea por el autor (código comentado para facilitarla) |
| 2026-11-28 | 1 | Pruebas del DAO | Escribió 7 pruebas instrumentadas (CRUD, orden, Flow, persistencia) | Ejecutadas en el AVD API 33: 7/7 en verde (con permiso del autor para ejecutarlas mientras estaba ausente) |
| 2026-11-28 | 1 | Entorno de pruebas | Creó a mano los AVD `Pixel_API33` y `Pixel_Small_API26` (no había avdmanager) y generó la captura del informe de tests con Chrome headless | Los AVD quedan disponibles en el Device Manager del autor |
| 2026-11-28 | 2 | ViewModels y Factory | Escribió SitiosViewModel, DetalleSitioViewModel (+ DetalleUiState), SitioFormState, SitioFormViewModel y AppViewModelFactory, comentados para la defensa | Pendiente de revisión por el autor |
| 2026-11-28 | 2 | Tests unitarios | Escribió FakeSitioDao, MainDispatcherRule y 16 tests; los ejecutó (16/16 en verde) | — |
| 2026-11-28 | 2 | Diagnóstico de entorno | Detectó que Gradle usaba un JRE sin jlink y que los tests unitarios fallan por la ruta con caracteres no ASCII; lo demostró con una copia en ruta ASCII | Decisión pendiente del autor: mover el proyecto a una ruta sin tildes |
| 2026-11-28 | 3 | Navegación | Escribió Ruta (sealed class), AppNavHost con ModalNavigationDrawer, AppDrawer, StudioTopBar y AcercaDeScreen; pantallas provisionales para probar el paso de parámetros | Verificado en el emulador API 33 con capturas |
| 2026-11-28 | 3 | Automatización de pruebas | Script con uiautomator + adb para pulsar por texto y capturar pantallas | Script auxiliar fuera del repositorio |
| 2026-11-28 | 4 | Panel (mockup 01) | Renderizó la maqueta HTML de la UT1 para tener mockups nítidos; escribió PanelScreen, SitioCard, EstadoVisual, Formatos y ajustó el tema; generó la comparativa mockup vs app | Verificado en API 33 (CRUD, filtros, persistencia, rotación). Decisión pendiente: BottomBar de la maqueta |
| 2026-11-28 | 5 | Formulario | Escribió FormularioSitioScreen (validación visible, DatePickerDialog, scroll e imePadding) y el botón editar del detalle; probó alta, edición, validaciones, persistencia y rotación en el emulador | Verificado en API 33 con capturas |
| 2026-11-28 | 6 | Detalle (mockup 02) | Escribió DetalleSitioScreen y MetricaCard (rejilla adaptable a 1 o 2 columnas) y generó la comparativa | Verificado en API 33 |
| 2026-11-28 | 7 | Comprobación y sin conexión | Escribió HttpComprobadorSitio, ConectividadAndroid (callbackFlow), comprobarTodos/reintentar en los ViewModels, la interfaz y 7 tests; diagnosticó el fallo de DNS del emulador y corrigió un falso positivo en onLost | Verificado en API 33 con petición real y modo avión |
| 2026-11-28 | 8 | Calidad | Ejecutó Lint y búsquedas de textos y colores fijos, corrigió los avisos, revisó el modo oscuro y repitió todas las pruebas | Decisión documentada: no actualizar dependencias antes de la entrega |
| 2026-11-28 | 9 | Pruebas en 2 AVD | Ejecutó el protocolo de pruebas y SitioDaoTest en Pixel 4a API 26 y Pixel 7 API 33, generó las capturas finales y las comparativas | Evidencias en docs/capturas/final y comparativas |
| 2026-11-28 | 10 | Entrega | Redactó el README final (alcance, comparativas en 2 AVD, rúbrica, pruebas, uso de IA) y la guía docs/ARQUITECTURA.md | Pendiente: revisión del autor, decisiones de BottomBar y ruta del proyecto, ensayo de la defensa |
| 2026-11-28 | 11 | Plan "Datos reales" | Propuso automatizar la caducidad SSL (certificado X509) y el uptime (tabla de historial + migración 1→2); diagnosticó con adb que el DNS funciona en el AVD API 26 y propuso soluciones para API 33 | Plan aprobado por el autor; implementación pendiente |
| 2026-11-28 | 11 | Datos reales | Implementó la lectura del certificado SSL, la tabla comprobaciones con ForeignKey e índice, la migración 1→2 con exportSchema y MigrationTestHelper, el uptime en transacción y la nota del Detalle; diagnosticó el conflicto de kotlinx-serialization; resolvió el DNS del AVD API 33 (arranque en frío con -dns-server); probó con los 9 dominios reales del autor | Verificado en API 33: migración real, 34 unitarios + 12 instrumentados, Lint 0 errores |
