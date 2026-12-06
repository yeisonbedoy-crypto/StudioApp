# Estado del proyecto · dónde lo dejamos

> **Leer esto al empezar cada sesión** y actualizarlo al terminarla: "Última sesión" y "Próximos pasos".
> Lo usan Yeison y Claude para retomar el trabajo sin repasar toda la conversación ni la bitácora.

---

## Última sesión

| | |
|---|---|
| **Fecha** | 2026-12-04 |
| **Qué se hizo** | Primera sesión en el **PC nuevo**. **Sprint 14:** la app precarga los **6 dominios propios** en lugar de los sitios de los mockups. **Sprint 15:** **favicon** de cada web en su tarjeta (tabla `favicons` 1-1, migración 3→4, SVG con AndroidSVG) con el semáforo en la esquina, y **logo "S.App"** como icono de la app, en "Acerca de" y en el menú lateral (versión clara en modo oscuro). **Sprint 16:** botón **"Ver arreglo"** en la Salud web, que genera y copia el `vercel.json` con las cabeceras de seguridad que faltan (sin CSP). Se habló de cómo **automatizar el mantenimiento** (PR + preview de Vercel, MCP): queda en "Ideas" |
| **Equipo** | El proyecto está en `D:\2º-año\PGL\…\StudioApp` (antes en `E:`). Git daba *dubious ownership* → arreglado con `safe.directory` global. Gradle necesita `-Dorg.gradle.java.home=…` y, si falla con `jlink`, `./gradlew --stop` antes (ver chuleta) |
| **Rama actual** | `main`, sincronizada con `origin`. Ramas de hoy: `sprint/14-datos-propios`, `sprint/15-favicons-y-logo`, `fix/15-logo-menu`, `sprint/16-copiar-arreglo` (todas fusionadas con `--no-ff` y subidas) |
| **Último commit** | `docs: cierre de la sesión del 04/12` |
| **Emulador** | En este PC **no están** `Pixel_API33` ni `Pixel_Small_API26`; hay `Pixel_10`, `Pixel_9a` y `Small_Phone`. Se usó uno con **API 37**, que **no trae `sqlite3`**. Su BD está en **versión 4** (migrada de verdad desde la 3), con los 6 dominios, su análisis y sus 6 favicons. Quedó **abierto** al cerrar la sesión |
| **Pendiente de respuesta** | ¿Las 6 webs están en GitHub conectadas a Vercel por Git? ¿Alguna clonada en este PC? ¿Fecha de entrega en Moodle? (para planificar la automatización y saber cuándo congelar el código) |

---

## Foto actual

| Indicador | Valor |
|---|---|
| Sprints terminados | 0–16 (cada uno en su rama `sprint/N-nombre`, fusionado con `--no-ff`) |
| Base de datos | Room **versión 4**: `sitios` + `comprobaciones` (1-N) + `analisis` (1-1) + `favicons` (1-1), todas con CASCADE. Esquemas en `app/schemas/` |
| Tests unitarios | ✅ 76/76 (ejecutados en una copia en ruta ASCII) |
| Tests instrumentados | ✅ 19/19 en API 37 (Sprint 15) · 17/17 en API 33 (Sprint 13) · ⚠️ en API 26 solo están pasados los 7 de `SitioDaoTest` (Sprint 9) |
| Librerías añadidas | AndroidSVG 1.4 (Sprint 15, solo para dibujar los favicons SVG) |
| Lint | ✅ 0 errores (avisos de versiones nuevas: decisión de no actualizar) |
| Documentación | README, BITACORA (sprints 0–16), ARQUITECTURA, AI_LOG al día |
| Datos iniciales | `DatosEjemplo` precarga los 6 dominios propios (Sprint 14). Los sitios de los mockups ya no se cargan |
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
| Salud web (stack, SEO, seguridad, accesibilidad) | ✅ Analizada en cada ↻ / Reintentar (Sprint 13) |
| Favicon de cada web | ✅ Descargado en el ↻ / Reintentar si no hay o tiene más de 7 días (Sprint 15) |
| Comprobación periódica | ❌ Solo al pulsar (no hay WorkManager) |

---

## Próximos pasos (por orden)

0. **Yeison arregla sus webs con lo que señala la Salud web:**
   - **Cabeceras de seguridad** en yeistudio, emekicafes, dragocafe, keyroncerrajeros y cerrajeroeficaz24h: Detalle → Salud web → **Ver arreglo** → Copiar → pegar en `vercel.json` → push → **Reintentar** (la seguridad debe subir a 30/35). La CSP, a mano y probándola antes en la preview de Vercel.
   - **SEO completo de dragocafe.es** (nota 25) y **`alt` en las 16 imágenes de emekicafes.com**.
0. **(Sprint 15) Yeison revisa los favicons y el logo** en el emulador. Posible ajuste: favicon también en la cabecera del Detalle. *(El logo del menú lateral ya está hecho: rama `fix/15-logo-menu`.)*
0. **(Sprint 12) Yeison revisa el rediseño** en el emulador (Panel, Detalle, Vista previa, modo oscuro) y dice qué ajustar. Ideas posibles: barras del resumen en escala relativa, un `PullToRefresh`, animación de entrada de las fichas.
1. **Pasar en API 26 los tests instrumentados nuevos** (`ComprobacionDaoTest`, `AnalisisDaoTest` y `MigracionTest` con 5 tests) y **hacer las capturas del rediseño en API 26** (pantalla pequeña: comprobar que la rejilla 2×2 y el título caben). Así la tabla de pruebas queda completa en los 2 AVD. **En el PC nuevo no existen esos AVD: hay que crear uno con API 26 desde el Device Manager.** *(Antes: `adb uninstall com.yeison.studioapp`, ver "Trucos".)*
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
- **Automatizar el mantenimiento** (hablado el 04/12): ciclo detectar → la app abre un **Pull Request** con el arreglo → **preview de Vercel** en la Vista previa → aprobar desde el móvil → Reintentar verifica. Necesita un backend pequeño (no guardar tokens de GitHub en el móvil). Orden propuesto: 1) probar ya los **MCP de GitHub y Vercel** desde Claude Code (sin programar; Vercel está sin autorizar: `/mcp`); 2) un **MCP propio de StudioApp** con `analizar_salud` y `generar_arreglo` (reutiliza `AnalizadorWeb`, `SaludWeb`, `Arreglos`); 3) botón "Arreglar" en la app.
- **Más arreglos para copiar:** SEO de dragocafe.es (`<title>`, `description`, `og:image`), `robots.txt`, `<html lang="es">`; y la **CSP a medida** a partir de los dominios que carga cada web.
- **Crear páginas:** formulario en la app → archivo Markdown/JSON en el repo → PR con preview. Más adelante, webs nuevas desde un repositorio plantilla + API de Vercel.
- Miniatura del hero en el Panel guardando una captura del WebView en disco (evitaría cargar la web cada vez).

---

## Cómo retomar (chuleta)

**Flujo de trabajo de cada cambio:** rama `sprint/N-nombre` → commits pequeños → compilar y probar → bitácora + AI_LOG + capturas → `merge --no-ff` a `main` → push.

**Arrancar el emulador API 33 con DNS que funciona:**
```
%LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe -avd Pixel_API33 -dns-server 8.8.8.8,1.1.1.1 -no-snapshot-load
```
Esperar a que termine de arrancar; justo al encenderse todavía no resuelve. El AVD `Pixel_Small_API26` funciona sin opciones especiales.

**Gradle desde la terminal** (Git Bash, en la raíz del proyecto). En el PC nuevo hace falta también `-Dorg.gradle.java.home=…`: si no, Gradle coge el Java de la extensión de VS Code, que no trae `jlink`, y falla. Si aun así falla con `jlink … does not exist`, es que la extensión de Java de VS Code dejó abierto un proceso de Gradle con su Java: ejecutar antes `./gradlew --stop`:
```
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew "-Dorg.gradle.java.home=C:/Program Files/Android/Android Studio/jbr" -Porg.gradle.java.installations.auto-detect=false -Porg.gradle.java.installations.auto-download=false "-Porg.gradle.java.installations.paths=C:/Program Files/Android/Android Studio/jbr" <tarea>
```
Tareas útiles: `installDebug`, `connectedDebugAndroidTest`, `lintDebug`, `testDebugUnitTest`.

**Trucos y avisos conocidos:**
- **Tests unitarios:** fallan en esta ruta (`ClassNotFoundException`) por `º`/`ó`. Hay que ejecutarlos en una copia del proyecto en una ruta ASCII, o mover el proyecto (decisión pendiente).
- **API 26:** `connectedDebugAndroidTest` da `INSTALL_FAILED_ALREADY_EXISTS` si la app está instalada → `adb uninstall com.yeison.studioapp` antes. No ejecutar `installDebug` y los tests a la vez.
- **`connectedDebugAndroidTest` puede desinstalar la app al terminar** y entonces se pierden los datos del emulador. En el Sprint 12 se conservaron, pero conviene comprobarlo. Para recargarlos: alta desde el formulario, o el SQL de abajo. Con dos emuladores abiertos, exportar antes `ANDROID_SERIAL=emulator-5556` para que Gradle y adb solo usen el API 33.
- **El primer `WebView` tarda en crearse** (inicializa Chromium). Por eso la Vista previa lo crea después del primer frame; no poner `WebView` dentro de listas ni del Detalle.
- **Los ms del emulador no son los reales:** su red tiene 230-330 ms de ping de media (el PC, 28 ms), así que los sitios salen a menudo "Lentos". Para medir de verdad, usar un móvil físico.
- **Peticiones `http://` desde la app:** Android bloquea el *cleartext* en `HttpURLConnection`; la comprobación http→https usa un `Socket` (ver bitácora, Sprint 13).
- **`WebView` dentro de `AndroidView`: siempre con `LayoutParams` `MATCH_PARENT`.** Con el `WRAP_CONTENT` por defecto, `vh`/`dvh` valen 0 y las webs pierden el hero o salen en blanco (arreglo del 30/11).
- **Si el emulador va lento:** la RAM y los núcleos están en `%USERPROFILE%\.android\avd\Pixel_API33.avd\config.ini` (`hw.ramSize`, `hw.cpu.ncore`). La copia anterior está en `config.ini.bak-sprint12`. Cerrar los AVD de API 37 si están abiertos.
- **Ver la BD del emulador:** `adb shell "run-as com.yeison.studioapp sqlite3 databases/studioapp.db 'SELECT * FROM sitios;'"` (en Git Bash anteponer `MSYS_NO_PATHCONV=1`).
- **Desde el Sprint 14 ya no hace falta recargar nada:** en un emulador nuevo, o tras `adb shell pm clear com.yeison.studioapp`, la app crea la BD con los 6 dominios. El SQL de abajo solo sirve para la BD de una instalación antigua que todavía tenga los sitios de los mockups.
- **Emulador sin `sqlite3` (API 37 de este PC):** cerrar la app, copiar la BD al PC con `adb exec-out run-as com.yeison.studioapp cat databases/studioapp.db > studioapp.db` (y también `-wal` y `-shm`), editarla con el `sqlite3` de Python, subirla con `adb push` a `/data/local/tmp/` y copiarla con `run-as … cp` (borrando antes `-wal` y `-shm`).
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
- **El proyecto está en una unidad externa (`E:`).** Si se desconecta, la terminal y las herramientas no pueden abrir el proyecto, y el emulador puede cerrarse. Al reconectarla: `git status` + `git fetch` para comprobar que no hay cambios sin subir antes de seguir. Por eso conviene hacer *push* al final de cada sprint, como hasta ahora.
- **"SDK location not found" al cambiar de ordenador** (06/12): el disco externo viaja entre el portátil (usuario `yeiso`, proyecto en `E:`, con `Pixel_API33` y `Pixel_Small_API26`) y el PC nuevo (usuario `Usuario`). `local.properties` guarda la ruta del SDK del último PC que abrió el proyecto, y en el otro no existe. Arreglo: editar la línea en `local.properties` (no va a Git) con el usuario de ese equipo, `sdk.dir=C\:/Users/<usuario>/AppData/Local/Android/Sdk`, y en Android Studio **File → Sync Project with Gradle Files**. Hay que escapar los dos puntos (`C\:`) o Lint da un error `PropertyEscape`.
- **Tests unitarios en este PC:** copiar el proyecto (sin `build`, `.gradle` ni `.git`) a una ruta ASCII, p. ej. el *scratchpad* temporal, y ejecutar allí `testDebugUnitTest`. Así se hizo en el Sprint 15.
- **Logo:** el original está en `Contexto/logoapp.png`, fuera del repo. Si se cambia, hay que regenerar `mipmap-*/ic_launcher_foreground.png`, `ic_launcher_monochrome.png` y `drawable(-night)-nodpi/logo_studioapp.png`: recortar, quitar el fondo y que el logo ocupe 58 dp de los 108 dp del lienzo.
- **Cambiar el esquema de la BD** = subir `version` en `AppDatabase` + nueva `Migration` + test en `MigracionTest`. Nunca `fallbackToDestructiveMigration`.

---

## Historial de sesiones

| Fecha | Sesión | Resultado |
|---|---|---|
| 2026-11-28 | Análisis de PDFs, documento maestro, Sprints 0–10 | App completa del MVP, README de entrega, pruebas en 2 AVD |
| 2026-11-28 | Sprint 11 · Datos reales | SSL y uptime reales, migración 1→2, DNS resuelto, prueba con proyectos reales, este archivo |
| 2026-11-30 | Sprint 12 · Rediseño visual | Skill UI/UX Pro Max, tema salvia, Panel y Detalle según `ref2`, Vista previa del hero, solo dominios propios, emulador a 4 GB |
| 2026-11-30 | Sprint 13 · Salud web | Tabla `analisis` 1-1 + migración 2→3, analizador y puntuación, tarjeta y ficha; notas reales 25–100 |
| 2026-11-30 | Arreglo de la Vista previa | dragocafe en blanco y yeistudio/emekicafes sin hero: causa `WRAP_CONTENT` del WebView, arreglado con `MATCH_PARENT` |
| 2026-11-30 | Cierre de sesión | Desconexión momentánea de la unidad `E:`; repo verificado tras reconectar (limpio y sincronizado), documentado aquí y en la bitácora |
| 2026-12-04 | Sprint 14 · Precarga de los proyectos propios | Nuevo PC (proyecto en `D:`, `safe.directory`); los 6 dominios se precargan en lugar de los sitios de los mockups |
| 2026-12-04 | Sprint 15 · Favicons y logo | Tabla `favicons` + migración 3→4, AndroidSVG, semáforo en la esquina del favicon, icono adaptativo y logo en "Acerca de"; fallo de `URI.resolve` sin `/` corregido |
| 2026-12-04 | Sprint 16 · Copiar arreglo | Ideas de automatización (PR, MCP) documentadas; botón "Ver arreglo" con `vercel.json` de las cabeceras seguras |
