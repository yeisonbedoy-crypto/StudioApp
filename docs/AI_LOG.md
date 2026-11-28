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
