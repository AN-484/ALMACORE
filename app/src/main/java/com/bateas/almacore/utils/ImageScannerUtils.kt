package com.bateas.almacore.utils

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
import kotlin.math.min

object ImageScannerUtils {

    fun mejorarDocumento(bitmapOriginal: Bitmap): Bitmap {
        val bitmap = bitmapOriginal.copy(Bitmap.Config.ARGB_8888, true)

        val width = bitmap.width
        val height = bitmap.height

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        for (i in pixels.indices) {
            val color = pixels[i]

            val alpha = Color.alpha(color)
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)

            val gris = (0.299 * r + 0.587 * g + 0.114 * b).toInt()

            val nuevoGris = ajustarContrasteDocumento(gris)

            pixels[i] = Color.argb(
                alpha,
                nuevoGris,
                nuevoGris,
                nuevoGris
            )
        }

        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)

        return bitmap
    }

    private fun ajustarContrasteDocumento(valor: Int): Int {
        var v = valor

        v = when {
            v > 210 -> 255
            v > 170 -> min(255, v + 45)
            v < 80 -> max(0, v - 35)
            else -> {
                val contraste = 1.35
                val ajustado = ((v - 128) * contraste + 128).toInt()
                ajustado.coerceIn(0, 255)
            }
        }

        return v.coerceIn(0, 255)
    }

    fun reducirParaPdf(bitmap: Bitmap): Bitmap {
        val maxAncho = 1240
        val maxAlto = 1754

        val ratio = minOf(
            maxAncho.toFloat() / bitmap.width.toFloat(),
            maxAlto.toFloat() / bitmap.height.toFloat()
        )

        if (ratio >= 1f) return bitmap

        val nuevoAncho = (bitmap.width * ratio).toInt()
        val nuevoAlto = (bitmap.height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, nuevoAncho, nuevoAlto, true)
    }
}