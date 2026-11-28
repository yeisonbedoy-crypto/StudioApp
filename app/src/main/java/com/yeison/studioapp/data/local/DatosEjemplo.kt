package com.yeison.studioapp.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.RoomDatabase
import java.time.LocalDate

/**
 * Callback de Room que precarga los sitios que aparecen en los mockups de Figma (UT1).
 *
 * `onCreate` solo se ejecuta UNA vez: cuando el archivo de la base de datos se crea por
 * primera vez en el dispositivo. Si el usuario borra estos sitios, no vuelven a aparecer
 * (salvo que se desinstale la app o se borren sus datos).
 *
 * Se insertan con ContentValues sobre la base de datos SQLite "en bruto", igual que en la
 * fase 5 (SQLiteOpenHelper), porque aquí todavía no tenemos el DAO disponible.
 * Los nombres de columna coinciden con los nombres de los campos de [SitioEntity].
 *
 * Son datos de prueba (no textos de interfaz), por eso no van en strings.xml.
 */
object DatosEjemplo : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val hoy = LocalDate.now()
        val ahora = System.currentTimeMillis()
        val minuto = 60_000L

        val sitios = listOf(
            fila("tienda-ana.es", "https://tienda-ana.es", "Ana Pérez", EstadoSitio.OK, 184, 99.9,
                hoy.plusDays(212), hoy.plusDays(305), "v2.3.0", ahora - 3 * minuto),
            fila("app-reservas.io", "https://app-reservas.io", "Reservas Sur", EstadoSitio.CAIDO, null, 98.7,
                hoy.plusDays(9), hoy.plusDays(240), "v1.4.2", ahora - 47 * minuto),
            fila("blog-agencia.com", "https://blog-agencia.com", "Agencia propia", EstadoSitio.LENTO, 412, 99.5,
                hoy.plusDays(88), hoy.plusDays(150), "v0.9.1", ahora - 3 * minuto),
            fila("portfolio-luis.dev", "https://portfolio-luis.dev", "Luis Medina", EstadoSitio.OK, 96, 100.0,
                hoy.plusDays(61), hoy.plusDays(400), "v1.0.0", ahora - 3 * minuto),
            fila("clinica-norte.com", "https://clinica-norte.com", "Clínica Norte", EstadoSitio.OK, 231, 99.8,
                hoy.plusDays(140), hoy.plusDays(33), "v3.1.4", ahora - 3 * minuto)
        )
        sitios.forEach { db.insert("sitios", SQLiteDatabase.CONFLICT_ABORT, it) }
    }

    private fun fila(
        nombre: String,
        url: String,
        cliente: String,
        estado: EstadoSitio,
        ms: Int?,
        uptime: Double,
        ssl: LocalDate,
        dominio: LocalDate,
        deploy: String,
        ultimaComprobacion: Long
    ) = ContentValues().apply {
        put("nombre", nombre)
        put("url", url)
        put("cliente", cliente)
        put("estado", estado.name)              // Room guarda los enum por su nombre
        put("tiempoRespuestaMs", ms)
        put("uptime30d", uptime)
        put("sslCaducaEpochDay", ssl.toEpochDay())
        put("dominioCaducaEpochDay", dominio.toEpochDay())
        put("ultimoDeploy", deploy)
        put("ultimaComprobacion", ultimaComprobacion)
        put("monitorizado", 1)                  // SQLite no tiene boolean: 1 = true
        put("favorito", 0)
    }
}
