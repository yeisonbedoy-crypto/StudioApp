package com.yeison.studioapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos Room de la app (archivo "studioapp.db" en el almacenamiento interno).
 *
 * - `entities`: las tablas que contiene (solo "sitios" en el MVP).
 * - `version`: si se cambia SitioEntity, hay que subir este número y dar una migración.
 * - `exportSchema = false`: no generamos el JSON del esquema (no usamos migraciones todavía).
 *
 * Es abstracta: KSP genera la clase `AppDatabase_Impl` que la implementa.
 */
@Database(entities = [SitioEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    /** Room implementa este método y devuelve el DAO generado. */
    abstract fun sitioDao(): SitioDao

    companion object {
        private const val NOMBRE_BD = "studioapp.db"

        /**
         * Única instancia de la base de datos (patrón Singleton).
         * `@Volatile`: cualquier hilo ve al momento el último valor escrito en esta variable.
         */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Devuelve la instancia; la crea la primera vez.
         *
         * Doble comprobación: si ya existe, se devuelve sin bloquear. Si no, se entra en
         * `synchronized` (solo un hilo a la vez) y se vuelve a comprobar, por si otro hilo
         * la creó mientras este esperaba. Así nunca hay dos bases de datos abiertas.
         *
         * Se usa `applicationContext` para no retener una Activity en memoria.
         */
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BD
                )
                    .addCallback(DatosEjemplo)   // precarga los sitios de los mockups la primera vez
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
