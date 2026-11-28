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
}
