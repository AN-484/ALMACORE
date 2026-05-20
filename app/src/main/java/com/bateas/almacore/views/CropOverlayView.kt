package com.bateas.almacore.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot

class CropOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val puntos = mutableListOf<PointF>()
    private var puntoActivo = -1

    private val paintLinea = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00A6B2")
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }

    private val paintPunto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00A6B2")
        style = Paint.Style.FILL
    }

    private val paintFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66000000")
        style = Paint.Style.FILL
    }

    private val radioPunto = 28f
    private val distanciaToque = 80f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (puntos.isEmpty()) {
            val margenX = w * 0.12f
            val margenY = h * 0.12f

            puntos.add(PointF(margenX, margenY))
            puntos.add(PointF(w - margenX, margenY))
            puntos.add(PointF(w - margenX, h - margenY))
            puntos.add(PointF(margenX, h - margenY))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (puntos.size != 4) return

        val path = Path().apply {
            moveTo(puntos[0].x, puntos[0].y)
            lineTo(puntos[1].x, puntos[1].y)
            lineTo(puntos[2].x, puntos[2].y)
            lineTo(puntos[3].x, puntos[3].y)
            close()
        }

        val pantalla = Path().apply {
            addRect(0f, 0f, width.toFloat(), height.toFloat(), Path.Direction.CW)
        }

        pantalla.op(path, Path.Op.DIFFERENCE)
        canvas.drawPath(pantalla, paintFondo)

        canvas.drawPath(path, paintLinea)

        puntos.forEachIndexed { index, p ->
            canvas.drawCircle(p.x, p.y, radioPunto, paintPunto)

            val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 24f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }

            canvas.drawText("${index + 1}", p.x, p.y + 8f, paintTexto)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                puntoActivo = encontrarPuntoCercano(event.x, event.y)
                return puntoActivo != -1
            }

            MotionEvent.ACTION_MOVE -> {
                if (puntoActivo != -1) {
                    puntos[puntoActivo].x = event.x.coerceIn(0f, width.toFloat())
                    puntos[puntoActivo].y = event.y.coerceIn(0f, height.toFloat())
                    invalidate()
                    return true
                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                puntoActivo = -1
                return true
            }
        }

        return true
    }

    private fun encontrarPuntoCercano(x: Float, y: Float): Int {
        puntos.forEachIndexed { index, p ->
            val distancia = hypot((x - p.x), (y - p.y))

            if (distancia <= distanciaToque) {
                return index
            }
        }

        return -1
    }

    fun obtenerPuntos(): List<PointF> {
        return puntos.map { PointF(it.x, it.y) }
    }
}