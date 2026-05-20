package com.bateas.almacore

import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bateas.almacore.views.CropOverlayView
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

class ReviewPageActivity : AppCompatActivity() {

    private lateinit var imgPagina: ImageView
    private lateinit var cropOverlay: CropOverlayView
    private lateinit var frameRecorte: FrameLayout
    private lateinit var btnConfirmar: Button
    private lateinit var btnRepetir: Button

    private var imagePath: String = ""
    private var bitmapOriginal: Bitmap? = null

    private var imagenMostradaWidth = 0f
    private var imagenMostradaHeight = 0f
    private var imagenOffsetX = 0f
    private var imagenOffsetY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review_page)

        imgPagina = findViewById(R.id.imgPaginaCapturada)
        cropOverlay = findViewById(R.id.cropOverlay)
        frameRecorte = findViewById(R.id.frameRecorte)
        btnConfirmar = findViewById(R.id.btnConfirmarPagina)
        btnRepetir = findViewById(R.id.btnRepetirPagina)

        imagePath = intent.getStringExtra("image_path").orEmpty()

        if (imagePath.isBlank()) {
            Toast.makeText(this, "No se recibió imagen", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        mostrarImagen(imagePath)

        btnConfirmar.setOnClickListener {
            confirmarRecorte()
        }

        btnRepetir.setOnClickListener {
            File(imagePath).delete()
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    private fun mostrarImagen(path: String) {
        val file = File(path)

        if (!file.exists()) {
            Toast.makeText(this, "Imagen no encontrada", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bitmapOriginal = BitmapFactory.decodeFile(file.absolutePath)

        if (bitmapOriginal == null) {
            Toast.makeText(this, "No se pudo leer imagen", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        imgPagina.setImageBitmap(bitmapOriginal)

        frameRecorte.post {
            calcularDimensionesImagenMostrada()
        }
    }

    private fun calcularDimensionesImagenMostrada() {
        val bitmap = bitmapOriginal ?: return

        val frameW = frameRecorte.width.toFloat()
        val frameH = frameRecorte.height.toFloat()

        val bitmapW = bitmap.width.toFloat()
        val bitmapH = bitmap.height.toFloat()

        val escala = min(frameW / bitmapW, frameH / bitmapH)

        imagenMostradaWidth = bitmapW * escala
        imagenMostradaHeight = bitmapH * escala

        imagenOffsetX = (frameW - imagenMostradaWidth) / 2f
        imagenOffsetY = (frameH - imagenMostradaHeight) / 2f
    }

    private fun confirmarRecorte() {
        val bitmap = bitmapOriginal

        if (bitmap == null) {
            Toast.makeText(this, "Imagen no disponible", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val puntosVista = cropOverlay.obtenerPuntos()

            val puntosImagen = puntosVista.map { p ->
                convertirPuntoVistaAImagen(p, bitmap)
            }

            val recortado = recortarRectangular(bitmap, puntosImagen)

            val archivoRecortado = File(
                cacheDir,
                "pagina_recortada_${System.currentTimeMillis()}.jpg"
            )

            FileOutputStream(archivoRecortado).use { output ->
                recortado.compress(Bitmap.CompressFormat.JPEG, 94, output)
            }

            recortado.recycle()

            File(imagePath).delete()

            val intent = Intent().apply {
                putExtra("image_path", archivoRecortado.absolutePath)
            }

            setResult(RESULT_OK, intent)
            finish()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "No se pudo recortar la imagen", Toast.LENGTH_SHORT).show()
        }
    }

    private fun convertirPuntoVistaAImagen(puntoVista: PointF, bitmap: Bitmap): PointF {
        val xEnImagenMostrada = puntoVista.x - imagenOffsetX
        val yEnImagenMostrada = puntoVista.y - imagenOffsetY

        val escalaX = bitmap.width.toFloat() / imagenMostradaWidth
        val escalaY = bitmap.height.toFloat() / imagenMostradaHeight

        val x = (xEnImagenMostrada * escalaX).coerceIn(0f, bitmap.width.toFloat())
        val y = (yEnImagenMostrada * escalaY).coerceIn(0f, bitmap.height.toFloat())

        return PointF(x, y)
    }

    private fun recortarRectangular(bitmap: Bitmap, puntos: List<PointF>): Bitmap {
        if (puntos.size != 4) return bitmap

        val minX = puntos.minOf { it.x }.toInt().coerceIn(0, bitmap.width - 1)
        val maxX = puntos.maxOf { it.x }.toInt().coerceIn(1, bitmap.width)
        val minY = puntos.minOf { it.y }.toInt().coerceIn(0, bitmap.height - 1)
        val maxY = puntos.maxOf { it.y }.toInt().coerceIn(1, bitmap.height)

        val ancho = max(1, maxX - minX)
        val alto = max(1, maxY - minY)

        return Bitmap.createBitmap(bitmap, minX, minY, ancho, alto)
    }

    override fun onDestroy() {
        super.onDestroy()

        bitmapOriginal?.let {
            if (!it.isRecycled) {
                it.recycle()
            }
        }

        bitmapOriginal = null
    }
}