# Estado del proyecto · dónde lo dejamos

> **Leer esto al empezar cada sesión** y actualizarlo al terminarla: "Última sesión" y "Próximos pasos".
> Lo usan Yeison y Claude para retomar el trabajo sin repasar toda la conversación ni la bitácora.

---

## Última sesión

| | |
|---|---|
| **Fecha** | 2026-11-30 |
| **Qué se hizo** | Sprint 12 "Rediseño visual" completo: skill **UI/UX Pro Max** en `.claude/skills/`, tema salvia claro/oscuro con Outfit + Work Sans, Panel y Detalle con la estructura de `ref2` y datos reales (resumen 2×2, gráfica del historial, media/mín./máx., selector de periodo), pantalla **Vista previa del hero** (WebView) y solo dominios propios |
| **Rama actual** | `main`, sincronizada con `origin` (Sprint 12 fusionado con `--no-ff`) |
| **Último commit** | `merge: arreglo de la vista previa (WebView MATCH_PARENT)` |
| **Emulador** | Pixel 7 API 33, ahora con **4 GB de RAM, 4 núcleos y GPU host**. Su BD tiene los **6 dominios propios** (yeistudio.com, emekicafes.com, dragocafe.es, keyroncerrajeros.es, cerrajeroeficaz24h.com, renovaexp.org) |

---

## Foto actual

| Indicador | Valor |
|---|---|
| Sprints terminados | 0–12 (cada uno en su rama `sprint/N-nombre`, fusionado con `--no-ff`) |
| Base de datos | Room **versión 2**: `sitios` + `comprobaciones` (1-N, CASCADE). Esquemas en `app/schemas/` |
| Tests unitarios | ✅ 40/40 |
| Tests instrumentados | ✅ 13/13 en API 33 · ⚠️ en API 26 solo están pasados los 7 de `SitioDaoTest` (Sprint 9) |
| Lint | ✅ 0 errores (avisos de versiones nuevas: decisión de no actualizar) |
| Documentación | README, BITACORA (sprints 0–12), ARQUITECTURA, AI_LOG al día |
| Diseño | Skill UI/UX Pro Max (`python .claude/skills/ui-ux-pro-max/scripts/search.py "<consulta>" --stack jetpack-compose`); referencias en `docs/capturas/referencias/` |
| Repo | https://github.com/yeisonbedoy-crypto/StudioApp |

**Qué es real en la app y qué no:**

| Dato | Origen |
|---|---|
| Estado y ms | ✅ Petición HTTP real (↻ en el Panel o "Reintentar" en el Detalle) |
| Caducidad SSL | ✅ Del certificado (manual solo como respaldo) |
| Uptime 30 días | ✅ Calculado con el historial |
| Caducidad del dominio | ✍️ Manual |
| Último deploy | ✍️ Manual |
| Comprobación periódica | ❌ Solo al pulsar (no hay WorkManager) |

---

## Próximos pasos (por orden)

**▶ En curso: Sprint 13 · Salud web** (rama `sprint/13-salud-web`). Plan, motivos y puntuación en BITACORA → Sprint 13. Bloques: tecnología, SEO, seguridad y accesibilidad.

0. **Yeison revisa el rediseño** en el emulador (Panel, Detalle, Vista previa, modo oscuro) y dice qué ajustar. Ideas posibles: barras del resumen en escala relativa, un `PullToRefresh`, animación de entrada de las fichas.
1. **Pasar en API 26 los tests instrumentados nuevos** (`ComprobacionDaoTest` con 5 tests y `MigracionTest`) y **hacer las capturas del rediseño en API 26** (pantalla pequeña: comprobar que la rejilla 2×2 y el título caben). Así la tabla de pruebas queda completa en los 2 AVD. *(Antes: `adb uninstall com.yeison.studioapp`, ver "Trucos".)*
2. **Decisiones pendientes de Yeison:**
   - [ ] ¿Añadir la **BottomBar** "Sitios · Avisos · Ajustes" de la maqueta HTML? Ahora solo hay Drawer, justificado en el README.
   - [ ] ¿Mover el proyecto a una **ruta sin tildes ni `º`** (p. ej. `E:\PGL\StudioApp`)? Arreglaría los tests unitarios dentro de Android Studio.
   - [ ] ¿Hacer más mejoras antes de entregar (ver "Ideas") o congelar el código?
3. **Revisar el código y ensayar la defensa:** `docs/ARQUITECTURA.md`, las secciones "Cómo explicarlo en la defensa" de la bitácora (sobre todo Sprints 1, 2, 3 y 11) y las preguntas de `CONTEXTO_PROYECTO.md` §19.
4. **Entrega en Moodle:** enlace al repo o zip limpio (`File > Export > Export to Zip File…`). **Ningún commit después de la hora de cierre.** *(Apuntar aquí la fecha límite cuando se sepa: ________)*

### Ideas para más adelante (no comprometidas)
- Comprobación automática cada X minutos con **WorkManager** + notificación si un sitio cae (abriría el mockup 03, permiso de notificaciones).
- Caducidad del dominio por **RDAP** (no sirve para `.es`).
- Último deploy desde la **API de Vercel** (necesita token guardado cifrado).
- ~~Gráfica del historial en el Detalle~~ ✅ hecha en el Sprint 12.
- Miniatura del hero en el Panel guardando una captura del WebView en disco (evitaría cargar la web cada vez).

---

## Cómo retomar (chuleta)

**Flujo de trabajo de cada cambio:** rama `sprint/N-nombre` → commits pequeños → compilar y probar → bitácora + AI_LOG + capturas → `merge --no-ff` a `main` → push.

**Arrancar el emulador API 33 con DNS que funciona:**
```
%LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe -avd Pixel_API33 -dns-server 8.8.8.8,1.1.1.1 -no-snapshot-load
```
Esperar a que termine de arrancar; justo al encenderse todavía no resuelve. El AVD `Pixel_Small_API26` funciona sin opciones especiales.

**Gradle desde la terminal** (Git Bash, en la raíz del proyecto):
```
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew -Porg.gradle.java.installations.auto-detect=false -Porg.gradle.java.installations.auto-download=false "-Porg.gradle.java.installations.paths=C:/Program Files/Android/Android Studio/jbr" <tarea>
```
Tareas útiles: `installDebug`, `connectedDebugAndroidTest`, `lintDebug`, `testDebugUnitTest`.

**Trucos y avisos conocidos:**
- **Tests unitarios:** fallan en esta ruta (`ClassNotFoundException`) por `º`/`ó`. Hay que ejecutarlos en una copia del proyecto en una ruta ASCII, o mover el proyecto (decisión pendiente).
- **API 26:** `connectedDebugAndroidTest` da `INSTALL_FAILED_ALREADY_EXISTS` si la app está instalada → `adb uninstall com.yeison.studioapp` antes. No ejecutar `installDebug` y los tests a la vez.
- **`connectedDebugAndroidTest` puede desinstalar la app al terminar** y entonces se pierden los datos del emulador. En el Sprint 12 se conservaron, pero conviene comprobarlo. Para recargarlos: alta desde el formulario, o el SQL de abajo. Con dos emuladores abiertos, exportar antes `ANDROID_SERIAL=emulator-5556` para que Gradle y adb solo usen el API 33.
- **El primer `WebView` tarda en crearse** (inicializa Chromium). Por eso la Vista previa lo crea después del primer frame; no poner `WebView` dentro de listas ni del Detalle.
- **`WebView` dentro de `AndroidView`: siempre con `LayoutParams` `MATCH_PARENT`.** Con el `WRAP_CONTENT` por defecto, `vh`/`dvh` valen 0 y las webs pierden el hero o salen en blanco (arreglo del 30/11).
- **Si el emulador va lento:** la RAM y los núcleos están en `%USERPROFILE%\.android\avd\Pixel_API33.avd\config.ini` (`hw.ramSize`, `hw.cpu.ncore`). La copia anterior está en `config.ini.bak-sprint12`. Cerrar los AVD de API 37 si están abiertos.
- **Ver la BD del emulador:** `adb shell "run-as com.yeison.studioapp sqlite3 databases/studioapp.db 'SELECT * FROM sitios;'"` (en Git Bash anteponer `MSYS_NO_PATHCONV=1`).
- **Recargar los proyectos reales en el emulador (desde el Sprint 12, solo dominios propios `.com`/`.es`/`.org`; sin `*.vercel.app`):** guardar esto como `reales.sql`, cerrar la app (`adb shell am force-stop com.yeison.studioapp`), `adb push reales.sql /data/local/tmp/` y `adb shell "run-as com.yeison.studioapp sh -c 'sqlite3 databases/studioapp.db < /data/local/tmp/reales.sql'"`:
  ```sql
  INSERT INTO sitios (nombre,url,cliente,estado,ultimoDeploy,monitorizado,favorito) VALUES
  ('yeistudio.com','https://yeistudio.com','YeiStudio (propio)','DESCONOCIDO','',1,1),
  ('emekicafes.com','https://emekicafes.com','Emeki Cafe','DESCONOCIDO','',1,0),
  ('dragocafe.es','https://dragocafe.es','Drago Cafe','DESCONOCIDO','',1,0),
  ('keyroncerrajeros.es','https://keyroncerrajeros.es','Keyron Cerrajeros','DESCONOCIDO','',1,0),
  ('cerrajeroeficaz24h.com','https://cerrajeroeficaz24h.com','Cerrajero Eficaz 24h','DESCONOCIDO','',1,0),
  ('renovaexp.org','https://renovaexp.org','RenovaExp','DESCONOCIDO','',1,0);
  ```
- **Cambiar el esquema de la BD** = subir `version` en `AppDatabase` + nueva `Migration` + test en `MigracionTest`. Nunca `fallbackToDestructiveMigration`.

---

## Historial de sesiones

| Fecha | Sesión | Resultado |
|---|---|---|
| 2026-11-28 | Análisis de PDFs, documento maestro, Sprints 0–10 | App completa del MVP, README de entrega, pruebas en 2 AVD |
| 2026-11-28 | Sprint 11 · Datos reales | SSL y uptime reales, migración 1→2, DNS resuelto, prueba con proyectos reales, este archivo |
| 2026-11-30 | Sprint 12 · Rediseño visual | Skill UI/UX Pro Max, tema salvia, Panel y Detalle según `ref2`, Vista previa del hero, solo dominios propios, emulador a 4 GB |
| 2026-11-30 | Arreglo de la Vista previa | dragocafe en blanco y yeistudio/emekicafes sin hero: causa `WRAP_CONTENT` del WebView, arreglado con `MATCH_PARENT` |
