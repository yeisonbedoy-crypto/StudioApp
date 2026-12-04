package com.yeison.studioapp.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.RoomDatabase

/**
 * Callback de Room que precarga los proyectos reales del autor (sus 6 dominios propios).
 *
 * `onCreate` solo se ejecuta UNA vez: cuando el archivo de la base de datos se crea por
 * primera vez en el dispositivo. Si el usuario borra estos sitios, no vuelven a aparecer
 * (salvo que se desinstale la app o se borren sus datos).
 *
 * Historia (Sprint 14): hasta el Sprint 13 aquí se cargaban los 5 sitios inventados de los
 * mockups de Figma (tienda-ana.es, app-reservas.io...) con métricas de mentira. Desde el
 * Sprint 11 la app obtiene estado, ms, SSL, uptime y salud web reales, así que ahora se precargan
 * solo los datos que el usuario escribiría en el formulario (nombre, URL, cliente) y el estado
 * DESCONOCIDO: las métricas aparecen al pulsar ↻. Así, en cualquier emulador o móvil nuevo la app
 * arranca con los proyectos reales sin cargar nada a mano.
 *
 * Se insertan con ContentValues sobre la base de datos SQLite "en bruto", igual que en la
 * fase 5 (SQLiteOpenHelper), porque aquí todavía no tenemos el DAO disponible.
 * Los nombres de columna coinciden con los nombres de los campos de [SitioEntity].
 *
 * Son datos (no textos de interfaz), por eso no van en strings.xml.
 */
object DatosEjemplo : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val sitios = listOf(
            fila("yeistudio.com", "https://yeistudio.com", "YeiStudio (propio)", favorito = true),
            fila("emekicafes.com", "https://emekicafes.com", "Emeki Cafe"),
            fila("dragocafe.es", "https://dragocafe.es", "Drago Cafe"),
            fila("keyroncerrajeros.es", "https://keyroncerrajeros.es", "Keyron Cerrajeros"),
            fila("cerrajeroeficaz24h.com", "https://cerrajeroeficaz24h.com", "Cerrajero Eficaz 24h"),
            fila("renovaexp.org", "https://renovaexp.org", "RenovaExp")
        )
        sitios.forEach { db.insert("sitios", SQLiteDatabase.CONFLICT_ABORT, it) }
    }

    /** Fila sin métricas: el resto de columnas quedan a NULL hasta la primera comprobación. */
    private fun fila(
        nombre: String,
        url: String,
        cliente: String,
        favorito: Boolean = false
    ) = ContentValues().apply {
        put("nombre", nombre)
        put("url", url)
        put("cliente", cliente)
        put("estado", EstadoSitio.DESCONOCIDO.name)  // Room guarda los enum por su nombre
        put("ultimoDeploy", "")                      // columna NOT NULL (String no nulable)
        put("monitorizado", 1)                       // SQLite no tiene boolean: 1 = true
        put("favorito", if (favorito) 1 else 0)
    }
}
