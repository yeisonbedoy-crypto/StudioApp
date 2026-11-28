package com.yeison.studioapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos Room de la app (archivo "studioapp.db" en el almacenamiento interno).
 *
 * - `entities`: las tablas que contiene: "sitios" y, desde el Sprint 11, "comprobaciones".
 * - `version`: sube cada vez que cambia el esquema y cada salto necesita una migración.
 *   Versión 1 (Sprints 1-10): solo "sitios". Versión 2 (Sprint 11): + "comprobaciones".
 * - `exportSchema = true`: el esquema de cada versión se guarda en app/schemas/ (1.json, 2.json)
 *   y se sube a Git; el test de migración los usa para crear la BD antigua.
 *
 * Es abstracta: KSP genera la clase `AppDatabase_Impl` que la implementa.
 */
@Database(
    entities = [SitioEntity::class, ComprobacionEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    /** Room implementa este método y devuelve el DAO generado. */
    abstract fun sitioDao(): SitioDao

    /** Historial de comprobaciones (Sprint 11). */
    abstract fun comprobacionDao(): ComprobacionDao

    companion object {
        private const val NOMBRE_BD = "studioapp.db"

        /**
         * Migración 1 → 2 (Sprint 11): crea la tabla del historial SIN tocar "sitios".
         *
         * Sin migración, Room no sabría pasar de la versión instalada a la nueva y la app fallaría
         * al abrir la BD (o, con fallbackToDestructiveMigration, borraría los sitios del usuario).
         * El SQL es exactamente el que Room espera para ComprobacionEntity (ver app/schemas/2.json);
         * si no coincidiera, Room lo detecta al abrir la BD y el test de migración falla.
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `comprobaciones` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`sitioId` INTEGER NOT NULL, " +
                        "`momento` INTEGER NOT NULL, " +
                        "`estado` TEXT NOT NULL, " +
                        "`tiempoMs` INTEGER, " +
                        "FOREIGN KEY(`sitioId`) REFERENCES `sitios`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_comprobaciones_sitioId` " +
                        "ON `comprobaciones` (`sitioId`)"
                )
            }
        }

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
                    .addMigrations(MIGRACION_1_2) // conserva los sitios al actualizar desde la versión 1
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
