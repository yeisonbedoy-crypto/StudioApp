package com.yeison.studioapp.viewmodel

import com.yeison.studioapp.data.local.AnalisisEntity
import com.yeison.studioapp.data.local.EstadoSitio
import com.yeison.studioapp.data.network.ComprobadorSitio
import com.yeison.studioapp.data.network.Conectividad
import com.yeison.studioapp.data.network.ResultadoComprobacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Conectividad simulada: el test decide si hay red cambiando [conectado]. */
class FakeConectividad(inicial: Boolean = true) : Conectividad {
    val conectado = MutableStateFlow(inicial)
    override val hayConexion: Flow<Boolean> = conectado
}

/**
 * Comprobador simulado: devuelve el resultado configurado para cada URL (OK 100 ms por defecto)
 * y apunta qué URLs se han comprobado.
 */
class FakeComprobador : ComprobadorSitio {
    val resultados = mutableMapOf<String, ResultadoComprobacion>()
    val comprobadas = mutableListOf<String>()

    /** Sprint 13: análisis por URL y orden en que se pidieron las operaciones ("comprobar:url", "analizar:url"). */
    val analisis = mutableMapOf<String, AnalisisEntity>()
    val orden = mutableListOf<String>()

    override suspend fun comprobar(url: String): ResultadoComprobacion {
        comprobadas += url
        orden += "comprobar:$url"
        return resultados[url] ?: ResultadoComprobacion(EstadoSitio.OK, 100)
    }

    override suspend fun analizar(url: String): AnalisisEntity? {
        orden += "analizar:$url"
        return analisis[url]
    }

    /** Sprint 15: favicon (PNG simulado) por URL; se apunta en [orden] como "favicon:url". */
    val favicons = mutableMapOf<String, ByteArray>()

    override suspend fun favicon(url: String): ByteArray? {
        orden += "favicon:$url"
        return favicons[url]
    }
}
