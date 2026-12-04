package com.yeison.studioapp.data.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import com.caverock.androidsvg.RenderOptions
import com.caverock.androidsvg.SVG
import java.io.ByteArrayOutputStream

/**
 * Sprint 15: convierte el icono descargado (PNG, ICO, JPG, WebP o SVG) en un PNG cuadrado de
 * [Favicons.LADO_PX] px, que es lo que se guarda en la tabla "favicons".
 *
 * - Mapas de bits: `BitmapFactory` (de Android) entiende PNG, JPG, WebP, GIF y también ICO.
 * - SVG: Android no lo decodifica, así que se dibuja con la librería AndroidSVG sobre un Canvas.
 * - Si el icono no es cuadrado, se centra sin deformarlo y el resto queda transparente.
 *
 * Devuelve null si los bytes no son una imagen válida (p. ej. una página de error HTML).
 */
object RasterizadorIcono {

    fun aPng(bytes: ByteArray, svg: Boolean, lado: Int = Favicons.LADO_PX): ByteArray? = try {
        val bitmap = if (svg) dibujarSvg(String(bytes, Charsets.UTF_8), lado) else ajustar(bytes, lado)
        bitmap?.let { b ->
            ByteArrayOutputStream().use { salida ->
                b.compress(Bitmap.CompressFormat.PNG, 100, salida)
                b.recycle()
                salida.toByteArray()
            }
        }
    } catch (e: Exception) {
        null   // SVG mal formado, memoria insuficiente…: el sitio se queda con el punto de siempre.
    }

    private fun dibujarSvg(texto: String, lado: Int): Bitmap? {
        val svg = SVG.getFromString(texto)
        // Sin viewBox, AndroidSVG no sabe escalarlo: se usa el ancho y alto del propio SVG.
        if (svg.documentViewBox == null && svg.documentWidth > 0 && svg.documentHeight > 0) {
            svg.setDocumentViewBox(0f, 0f, svg.documentWidth, svg.documentHeight)
        }
        val bitmap = createBitmap(lado, lado)   // core-ktx: ARGB_8888 por defecto
        svg.renderToCanvas(Canvas(bitmap), RenderOptions().viewPort(0f, 0f, lado.toFloat(), lado.toFloat()))
        return bitmap
    }

    private fun ajustar(bytes: ByteArray, lado: Int): Bitmap? {
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        if (original.width <= 0 || original.height <= 0) return null
        val escala = lado.toFloat() / maxOf(original.width, original.height)
        val ancho = original.width * escala
        val alto = original.height * escala
        val destino = RectF((lado - ancho) / 2, (lado - alto) / 2, (lado + ancho) / 2, (lado + alto) / 2)
        val bitmap = createBitmap(lado, lado)   // core-ktx: ARGB_8888 por defecto
        // filterBitmap: suaviza al reducir (sin él, un PNG de 192 px a 96 px se vería con dientes de sierra).
        Canvas(bitmap).drawBitmap(original, Rect(0, 0, original.width, original.height), destino, Paint(Paint.FILTER_BITMAP_FLAG))
        original.recycle()
        return bitmap
    }
}
