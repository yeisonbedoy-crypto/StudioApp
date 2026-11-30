package com.yeison.studioapp.viewmodel

import androidx.annotation.StringRes
import com.yeison.studioapp.R
import com.yeison.studioapp.data.local.ComprobacionEntity
import java.util.concurrent.TimeUnit

/** Periodos del selector del Detalle (Sprint 12, inspirado en el "Hourly · Daily · Monthly" de ref2). */
enum class Periodo(val ventanaMs: Long, @param:StringRes val etiqueta: Int) {
    DIA(TimeUnit.HOURS.toMillis(24), R.string.periodo_24h),
    SEMANA(TimeUnit.DAYS.toMillis(7), R.string.periodo_7d),
    MES(TimeUnit.DAYS.toMillis(30), R.string.periodo_30d)
}

/** Media, mínimo y máximo de los ms de un periodo ("Average · Minimum · Maximum" de ref2). */
data class ResumenTiempos(val mediaMs: Int, val minimoMs: Int, val maximoMs: Int) {
    companion object {
        /** Solo cuentan las comprobaciones que respondieron (con ms). Null si no hay ninguna. */
        fun de(historial: List<ComprobacionEntity>): ResumenTiempos? {
            val ms = historial.mapNotNull { it.tiempoMs }
            if (ms.isEmpty()) return null
            return ResumenTiempos(mediaMs = Math.round(ms.average()).toInt(), minimoMs = ms.min(), maximoMs = ms.max())
        }
    }
}
