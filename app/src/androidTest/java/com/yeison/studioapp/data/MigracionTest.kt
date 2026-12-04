package com.yeison.studioapp.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yeison.studioapp.data.local.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Sprint 11: comprueba que actualizar la app de la BD versión 1 a la 2 NO borra los sitios.
 * Sprint 13: igual de la 2 a la 3 (tabla "analisis"), y la cadena completa 1 → 2 → 3.
 * Sprint 15: de la 3 a la 4 (tabla "favicons") y la cadena 1 → 2 → 3 → 4.
 *
 * MigrationTestHelper crea una BD con el esquema exacto de app/schemas/1.json, le metemos
 * un sitio con SQL, ejecutamos MIGRACION_1_2 y Room valida que el resultado coincide con 2.json.
 */
@RunWith(AndroidJUnit4::class)
class MigracionTest {

    private val nombreBd = "migracion-test.db"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrar1a2_conservaLosSitiosYCreaElHistorial() {
        helper.createDatabase(nombreBd, 1).apply {
            execSQL(
                "INSERT INTO sitios (nombre, url, cliente, estado, ultimoDeploy, monitorizado, favorito) " +
                    "VALUES ('tienda-ana.es', 'https://tienda-ana.es', 'Ana', 'OK', 'v1', 1, 0)"
            )
            close()
        }

        // Ejecuta la migración y valida el esquema resultante contra 2.json (true = también claves foráneas)
        val db = helper.runMigrationsAndValidate(nombreBd, 2, true, AppDatabase.MIGRACION_1_2)

        db.query("SELECT nombre FROM sitios").use { c ->
            assertEquals(1, c.count)
            c.moveToFirst()
            assertEquals("tienda-ana.es", c.getString(0))
        }
        db.query("SELECT COUNT(*) FROM comprobaciones").use { c ->
            c.moveToFirst()
            assertEquals(0, c.getInt(0))
        }
        db.close()
    }

    @Test
    fun migrar2a3_conservaSitiosEHistorialYCreaAnalisis() {
        helper.createDatabase(nombreBd, 2).apply {
            execSQL(
                "INSERT INTO sitios (id, nombre, url, cliente, estado, ultimoDeploy, monitorizado, favorito) " +
                    "VALUES (7, 'dragocafe.es', 'https://dragocafe.es', 'Drago', 'OK', '', 1, 0)"
            )
            execSQL("INSERT INTO comprobaciones (sitioId, momento, estado, tiempoMs) VALUES (7, 1000, 'OK', 180)")
            close()
        }

        val db = helper.runMigrationsAndValidate(nombreBd, 3, true, AppDatabase.MIGRACION_2_3)

        db.query("SELECT COUNT(*) FROM sitios").use { c -> c.moveToFirst(); assertEquals(1, c.getInt(0)) }
        db.query("SELECT tiempoMs FROM comprobaciones").use { c -> c.moveToFirst(); assertEquals(180, c.getInt(0)) }
        db.query("SELECT COUNT(*) FROM analisis").use { c -> c.moveToFirst(); assertEquals(0, c.getInt(0)) }
        db.close()
    }

    @Test
    fun migrar1a3_encadenaLasDosMigraciones() {
        helper.createDatabase(nombreBd, 1).apply {
            execSQL(
                "INSERT INTO sitios (nombre, url, cliente, estado, ultimoDeploy, monitorizado, favorito) " +
                    "VALUES ('emekicafes.com', 'https://emekicafes.com', 'Emeki', 'OK', '', 1, 0)"
            )
            close()
        }

        // Un usuario que se saltó la versión 2: Room aplica 1→2 y después 2→3.
        val db = helper.runMigrationsAndValidate(
            nombreBd, 3, true, AppDatabase.MIGRACION_1_2, AppDatabase.MIGRACION_2_3
        )
        db.query("SELECT nombre FROM sitios").use { c ->
            c.moveToFirst()
            assertEquals("emekicafes.com", c.getString(0))
        }
        db.close()
    }

    /** Sprint 15: de la 3 a la 4 (tabla "favicons") sin perder sitios, historial ni análisis. */
    @Test
    fun migrar3a4_conservaTodoYCreaFavicons() {
        helper.createDatabase(nombreBd, 3).apply {
            execSQL(
                "INSERT INTO sitios (id, nombre, url, cliente, estado, ultimoDeploy, monitorizado, favorito) " +
                    "VALUES (3, 'renovaexp.org', 'https://renovaexp.org', 'RenovaExp', 'OK', '', 1, 0)"
            )
            execSQL("INSERT INTO comprobaciones (sitioId, momento, estado, tiempoMs) VALUES (3, 1000, 'OK', 210)")
            execSQL(
                "INSERT INTO analisis (sitioId, momento, tecnologias, tieneDescripcion, tieneOgImagen, tiposSchema, " +
                    "cabecerasSeguridad, tieneViewport, imagenes, imagenesSinAlt) " +
                    "VALUES (3, 1000, 'Vite', 1, 1, '', '', 1, 0, 0)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(nombreBd, 4, true, AppDatabase.MIGRACION_3_4)

        db.query("SELECT COUNT(*) FROM sitios").use { c -> c.moveToFirst(); assertEquals(1, c.getInt(0)) }
        db.query("SELECT tiempoMs FROM comprobaciones").use { c -> c.moveToFirst(); assertEquals(210, c.getInt(0)) }
        db.query("SELECT tecnologias FROM analisis").use { c -> c.moveToFirst(); assertEquals("Vite", c.getString(0)) }
        db.query("SELECT COUNT(*) FROM favicons").use { c -> c.moveToFirst(); assertEquals(0, c.getInt(0)) }
        db.close()
    }

    @Test
    fun migrar1a4_encadenaLasTresMigraciones() {
        helper.createDatabase(nombreBd, 1).apply {
            execSQL(
                "INSERT INTO sitios (nombre, url, cliente, estado, ultimoDeploy, monitorizado, favorito) " +
                    "VALUES ('yeistudio.com', 'https://yeistudio.com', 'YeiStudio', 'OK', '', 1, 1)"
            )
            close()
        }
        val db = helper.runMigrationsAndValidate(
            nombreBd, 4, true, AppDatabase.MIGRACION_1_2, AppDatabase.MIGRACION_2_3, AppDatabase.MIGRACION_3_4
        )
        db.query("SELECT nombre FROM sitios").use { c ->
            c.moveToFirst()
            assertEquals("yeistudio.com", c.getString(0))
        }
        db.close()
    }
}
