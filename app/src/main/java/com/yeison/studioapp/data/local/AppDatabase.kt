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
 *   Versión 3 (Sprint 13): + "analisis" (salud web, 1-1 con "sitios").
 *   Versión 4 (Sprint 15): + "favicons" (icono de cada web, 1-1 con "sitios").
 * - `exportSchema = true`: el esquema de cada versión se guarda en app/schemas/ (1.json, 2.json)
 *   y se sube a Git; el test de migración los usa para crear la BD antigua.
 *
 * Es abstracta: KSP genera la clase `AppDatabase_Impl` que la implementa.
 */
@Database(
    entities = [SitioEntity::class, ComprobacionEntity::class, AnalisisEntity::class, FaviconEntity::class],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    /** Room implementa este método y devuelve el DAO generado. */
    abstract fun sitioDao(): SitioDao

    /** Historial de comprobaciones (Sprint 11). */
    abstract fun comprobacionDao(): ComprobacionDao

    /** Último análisis de salud web de cada sitio (Sprint 13). */
    abstract fun analisisDao(): AnalisisDao

    /** Icono de cada web (Sprint 15). */
    abstract fun faviconDao(): FaviconDao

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
         * Migración 2 → 3 (Sprint 13): crea la tabla "analisis" sin tocar "sitios" ni "comprobaciones".
         * Copia exacta del `createSql` de app/schemas/3.json. No lleva índice aparte: la clave foránea
         * es también la clave primaria, que ya está indexada.
         */
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `analisis` (" +
                        "`sitioId` INTEGER NOT NULL, `momento` INTEGER NOT NULL, " +
                        "`tecnologias` TEXT NOT NULL, `hosting` TEXT, `titulo` TEXT, " +
                        "`tieneDescripcion` INTEGER NOT NULL, `tieneOgImagen` INTEGER NOT NULL, " +
                        "`tiposSchema` TEXT NOT NULL, `tieneRobots` INTEGER, `tieneSitemap` INTEGER, " +
                        "`cabecerasSeguridad` TEXT NOT NULL, `redirigeHttps` INTEGER, `idioma` TEXT, " +
                        "`tieneViewport` INTEGER NOT NULL, `imagenes` INTEGER NOT NULL, " +
                        "`imagenesSinAlt` INTEGER NOT NULL, PRIMARY KEY(`sitioId`), " +
                        "FOREIGN KEY(`sitioId`) REFERENCES `sitios`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
            }
        }

        /**
         * Migración 3 → 4 (Sprint 15): crea la tabla "favicons" sin tocar las demás.
         * Copia exacta del `createSql` de app/schemas/4.json. Igual que "analisis", la clave foránea
         * es la clave primaria y no necesita índice aparte.
         */
        val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favicons` (" +
                        "`sitioId` INTEGER NOT NULL, `momento` INTEGER NOT NULL, `png` BLOB NOT NULL, " +
                        "PRIMARY KEY(`sitioId`), " +
                        "FOREIGN KEY(`sitioId`) REFERENCES `sitios`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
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
                    .addCallback(DatosEjemplo)   // precarga los 6 dominios propios la primera vez
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4) // conserva los datos al actualizar
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
