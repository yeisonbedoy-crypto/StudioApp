package com.yeison.studioapp

import android.app.Application
import androidx.room.withTransaction
import com.yeison.studioapp.data.local.AppDatabase
import com.yeison.studioapp.data.network.ComprobadorSitio
import com.yeison.studioapp.data.network.Conectividad
import com.yeison.studioapp.data.network.ConectividadAndroid
import com.yeison.studioapp.data.network.HttpComprobadorSitio
import com.yeison.studioapp.data.repository.SitioRepository

/**
 * Clase Application: Android la crea una sola vez, antes que cualquier pantalla,
 * y vive mientras viva el proceso de la app.
 *
 * La usamos como "contenedor de dependencias" manual (la actividad prohíbe Hilt/Dagger/Koin):
 * aquí se crean la base de datos y el repositorio, y desde aquí los recibirá la
 * ViewModelProvider.Factory (Sprint 2).
 *
 * `by lazy`: se crean la primera vez que alguien los usa, no al arrancar la app.
 *
 * IMPORTANTE: está registrada en AndroidManifest.xml con android:name=".StudioApplication".
 * Sin eso, `application as StudioApplication` lanzaría ClassCastException al abrir la app.
 */
class StudioApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    /**
     * Sprint 11: el repositorio recibe también el DAO del historial y la forma de abrir una
     * transacción (`withTransaction`, de room-ktx), para guardar comprobación + sitio a la vez.
     */
    val sitioRepository: SitioRepository by lazy {
        SitioRepository(
            sitioDao = database.sitioDao(),
            comprobacionDao = database.comprobacionDao(),
            analisisDao = database.analisisDao(),
            faviconDao = database.faviconDao(),
            transaccion = { bloque -> database.withTransaction { bloque() } }
        )
    }

    /** Comprueba los sitios por HTTP (Sprint 7). */
    val comprobador: ComprobadorSitio by lazy { HttpComprobadorSitio() }

    /** Estado de la red del dispositivo (Sprint 7, modo sin conexión). */
    val conectividad: Conectividad by lazy { ConectividadAndroid(this) }
}
