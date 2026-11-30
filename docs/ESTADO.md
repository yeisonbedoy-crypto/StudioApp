# Estado del proyecto · dónde lo dejamos

> **Leer esto al empezar cada sesión** y actualizarlo al terminarla: "Última sesión" y "Próximos pasos".
> Lo usan Yeison y Claude para retomar el trabajo sin repasar toda la conversación ni la bitácora.

---

## Última sesión

| | |
|---|---|
| **Fecha** | 2026-11-30 |
| **Qué se hizo** | Sprint 12 "Rediseño visual" (en curso): investigación de skills de diseño, instalación de **UI/UX Pro Max** en `.claude/skills/`, referencia `ref1` y propuesta de diseño (paleta salvia, rejilla bento, Outfit + Work Sans) documentada en la bitácora |
| **Rama actual** | `sprint/12-diseno-visual` (sin fusionar todavía) |
| **Último commit** | `docs: plan del Sprint 12 e instalación de la skill UI/UX Pro Max` |
| **Emulador** | Pixel 7 API 33 con los 9 dominios reales cargados en su BD (los 5 de ejemplo se borraron solo en ese emulador) |

---

## Foto actual

| Indicador | Valor |
|---|---|
| Sprints terminados | 0–11 (cada uno en su rama `sprint/N-nombre`, fusionado con `--no-ff`) |
| Base de datos | Room **versión 2**: `sitios` + `comprobaciones` (1-N, CASCADE). Esquemas en `app/schemas/` |
| Tests unitarios | ✅ 34/34 |
| Tests instrumentados | ✅ 12/12 en API 33 · ⚠️ en API 26 solo están pasados los 7 de `SitioDaoTest` (Sprint 9) |
| Lint | ✅ 0 errores (avisos de versiones nuevas: decisión de no actualizar) |
| Documentación | README, BITACORA (sprints 0–11), ARQUITECTURA, AI_LOG, CONTEXTO_PROYECTO al día |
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

0. **Sprint 12 · Rediseño visual:** Yeison aprueba la propuesta de diseño (BITACORA → Sprint 12) y se implementa según su plan de commits. Para consultar la skill: `python .claude/skills/ui-ux-pro-max/scripts/search.py "<consulta>" --stack jetpack-compose`.
1. **Pasar los tests instrumentados nuevos en API 26** (`ComprobacionDaoTest` + `MigracionTest`) y añadir la captura a la bitácora. Así la tabla de pruebas queda completa en los 2 AVD. *(Antes: `adb uninstall com.yeison.studioapp`, ver "Trucos".)*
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
- Gráfica del historial en el Detalle (los datos ya están en `comprobaciones`).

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
- **`connectedDebugAndroidTest` desinstala la app al terminar**, así que se pierden los datos del emulador (incluidos los 9 dominios reales). Para recargarlos: alta desde el formulario, o el SQL de abajo.
- **Ver la BD del emulador:** `adb shell "run-as com.yeison.studioapp sqlite3 databases/studioapp.db 'SELECT * FROM sitios;'"` (en Git Bash anteponer `MSYS_NO_PATHCONV=1`).
- **Recargar los proyectos reales en el emulador:** guardar esto como `reales.sql`, cerrar la app (`adb shell am force-stop com.yeison.studioapp`), `adb push reales.sql /data/local/tmp/` y `adb shell "run-as com.yeison.studioapp sh -c 'sqlite3 databases/studioapp.db < /data/local/tmp/reales.sql'"`:
  ```sql
  INSERT INTO sitios (nombre,url,cliente,estado,ultimoDeploy,monitorizado,favorito) VALUES
  ('emekicafes.com','https://emekicafes.com','Emeki Cafe','DESCONOCIDO','',1,0),
  ('dragocafe.es','https://dragocafe.es','Drago Cafe','DESCONOCIDO','',1,0),
  ('keyroncerrajeros.es','https://keyroncerrajeros.es','Keyron Cerrajeros','DESCONOCIDO','',1,0),
  ('cerrajeroeficaz24h.com','https://cerrajeroeficaz24h.com','Cerrajero Eficaz 24h','DESCONOCIDO','',1,0),
  ('web-yei.vercel.app','https://web-yei.vercel.app','Portfolio propio','DESCONOCIDO','',1,1),
  ('automatiza-nine.vercel.app','https://automatiza-nine.vercel.app','Automatiza','DESCONOCIDO','',1,0),
  ('cerrademo-1.vercel.app','https://cerrademo-1.vercel.app','Cerrademo','DESCONOCIDO','',1,0),
  ('exotic-five.vercel.app','https://exotic-five.vercel.app','Exotic','DESCONOCIDO','',1,0),
  ('renovaexp.vercel.app','https://renovaexp.vercel.app','RenovaExp','DESCONOCIDO','',1,0);
  ```
- **Cambiar el esquema de la BD** = subir `version` en `AppDatabase` + nueva `Migration` + test en `MigracionTest`. Nunca `fallbackToDestructiveMigration`.

---

## Historial de sesiones

| Fecha | Sesión | Resultado |
|---|---|---|
| 2026-11-28 | Análisis de PDFs, documento maestro, Sprints 0–10 | App completa del MVP, README de entrega, pruebas en 2 AVD |
| 2026-11-28 | Sprint 11 · Datos reales | SSL y uptime reales, migración 1→2, DNS resuelto, prueba con proyectos reales, este archivo |
| 2026-11-30 | Sprint 12 · Rediseño visual (plan) | Skill UI/UX Pro Max elegida e instalada, propuesta de diseño a partir de `ref1` |
