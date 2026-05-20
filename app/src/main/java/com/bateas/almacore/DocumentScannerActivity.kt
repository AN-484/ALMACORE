package com.bateas.almacore

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

import com.bateas.almacore.utils.ImageScannerUtils
import android.graphics.Bitmap.CompressFormat

class DocumentScannerActivity : AppCompatActivity() {

    private lateinit var previewDocumento: PreviewView
    private lateinit var txtEstado: TextView
    private lateinit var btnCapturar: Button
    private lateinit var btnGenerarPdf: Button
    private lateinit var btnEliminarUltima: Button
    private lateinit var btnCancelar: Button

    private var imageCapture: ImageCapture? = null
    private val paginas = mutableListOf<Bitmap>()

    private val pedirPermisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            iniciarCamara()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private val reviewPageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val imagePath = result.data?.getStringExtra("image_path").orEmpty()

            if (imagePath.isNotBlank()) {
                agregarPaginaDesdeArchivo(imagePath)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_document_scanner)

        inicializarVistas()
        configurarEventos()
        verificarPermisoCamara()
    }

    private fun inicializarVistas() {
        previewDocumento = findViewById(R.id.previewDocumento)
        txtEstado = findViewById(R.id.txtEstadoScannerDoc)
        btnCapturar = findViewById(R.id.btnCapturarPagina)
        btnGenerarPdf = findViewById(R.id.btnGenerarPdfDocumento)
        btnEliminarUltima = findViewById(R.id.btnEliminarUltimaPagina)
        btnCancelar = findViewById(R.id.btnCancelarDocumento)
    }

    private fun configurarEventos() {
        btnCapturar.setOnClickListener {
            capturarPagina()
        }

        btnGenerarPdf.setOnClickListener {
            generarPdf()
        }

        btnEliminarUltima.setOnClickListener {
            eliminarUltimaPagina()
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun verificarPermisoCamara() {
        val permiso = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        )

        if (permiso == PackageManager.PERMISSION_GRANTED) {
            iniciarCamara()
        } else {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    private fun iniciarCamara() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(previewDocumento.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .build()

            val selectorCamara = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    selectorCamara,
                    preview,
                    imageCapture
                )

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "No se pudo iniciar la cámara", Toast.LENGTH_SHORT).show()
                finish()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun guardarBitmapTemporal(bitmap: Bitmap): String {
        val archivo = File(
            cacheDir,
            "captura_pagina_${System.currentTimeMillis()}.jpg"
        )

        FileOutputStream(archivo).use { output ->
            bitmap.compress(CompressFormat.JPEG, 92, output)
        }

        return archivo.absolutePath
    }

    private fun capturarPagina() {
        val capturador = imageCapture ?: return

        btnCapturar.isEnabled = false
        btnCapturar.text = "Capturando..."

        capturador.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {

                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    try {
                        val bitmap = imageProxyToBitmap(imageProxy)
                        val imagePath = guardarBitmapTemporal(bitmap)

                        if (!bitmap.isRecycled) {
                            bitmap.recycle()
                        }

                        val intent = Intent(this@DocumentScannerActivity, ReviewPageActivity::class.java).apply {
                            putExtra("image_path", imagePath)
                        }

                        reviewPageLauncher.launch(intent)

                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(
                            this@DocumentScannerActivity,
                            "No se pudo procesar la imagen",
                            Toast.LENGTH_SHORT
                        ).show()
                    } finally {
                        imageProxy.close()
                        btnCapturar.isEnabled = true
                        btnCapturar.text = "Capturar página"
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    exception.printStackTrace()

                    Toast.makeText(
                        this@DocumentScannerActivity,
                        "No se pudo capturar la página",
                        Toast.LENGTH_SHORT
                    ).show()

                    btnCapturar.isEnabled = true
                    btnCapturar.text = "Capturar página"
                }
            }
        )
    }

    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
        val buffer = imageProxy.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)

        var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

        val rotationDegrees = imageProxy.imageInfo.rotationDegrees

        if (rotationDegrees != 0) {
            val matrix = Matrix()
            matrix.postRotate(rotationDegrees.toFloat())

            bitmap = Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            )
        }

        return bitmap
    }

    private fun agregarPaginaDesdeArchivo(imagePath: String) {
        try {
            val bitmap = BitmapFactory.decodeFile(imagePath)

            if (bitmap == null) {
                Toast.makeText(this, "No se pudo leer la imagen confirmada", Toast.LENGTH_SHORT).show()
                return
            }

            val bitmapMejorado = ImageScannerUtils.mejorarDocumento(bitmap)
            val bitmapOptimizado = ImageScannerUtils.reducirParaPdf(bitmapMejorado)

            paginas.add(bitmapOptimizado)

            if (bitmap != bitmapMejorado && !bitmap.isRecycled) {
                bitmap.recycle()
            }

            if (bitmapMejorado != bitmapOptimizado && !bitmapMejorado.isRecycled) {
                bitmapMejorado.recycle()
            }

            File(imagePath).delete()

            actualizarEstado()

            Toast.makeText(this, "Página agregada al PDF", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error agregando página", Toast.LENGTH_SHORT).show()
        }
    }

    private fun eliminarUltimaPagina() {
        if (paginas.isEmpty()) {
            Toast.makeText(this, "No hay páginas para eliminar", Toast.LENGTH_SHORT).show()
            return
        }

        val ultima = paginas.removeAt(paginas.size - 1)
        ultima.recycle()

        actualizarEstado()

        Toast.makeText(this, "Última página eliminada", Toast.LENGTH_SHORT).show()
    }

    private fun actualizarEstado() {
        txtEstado.text = "Páginas capturadas: ${paginas.size}"
    }

    private fun generarPdf() {
        if (paginas.isEmpty()) {
            Toast.makeText(this, "Capture al menos una página", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            btnGenerarPdf.isEnabled = false
            btnGenerarPdf.text = "Generando PDF..."

            val pdfDocument = PdfDocument()

            paginas.forEachIndexed { index, bitmap ->
                val pageWidth = 595
                val pageHeight = 842

                val pageInfo = PdfDocument.PageInfo.Builder(
                    pageWidth,
                    pageHeight,
                    index + 1
                ).create()

                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                val escala = minOf(
                    pageWidth.toFloat() / bitmap.width.toFloat(),
                    pageHeight.toFloat() / bitmap.height.toFloat()
                )

                val anchoFinal = bitmap.width * escala
                val altoFinal = bitmap.height * escala

                val left = (pageWidth - anchoFinal) / 2f
                val top = (pageHeight - altoFinal) / 2f

                val dest = android.graphics.RectF(
                    left,
                    top,
                    left + anchoFinal,
                    top + altoFinal
                )

                canvas.drawBitmap(bitmap, null, dest, null)

                pdfDocument.finishPage(page)
            }

            val archivoPdf = File(
                cacheDir,
                "guia_escaneada_${System.currentTimeMillis()}.pdf"
            )

            FileOutputStream(archivoPdf).use { output ->
                pdfDocument.writeTo(output)
            }

            pdfDocument.close()

            val uri = Uri.fromFile(archivoPdf)

            val intent = Intent().apply {
                putExtra("pdf_uri", uri.toString())
                putExtra("pdf_nombre", archivoPdf.name)
            }

            setResult(RESULT_OK, intent)
            finish()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "No se pudo generar el PDF", Toast.LENGTH_SHORT).show()
        } finally {
            btnGenerarPdf.isEnabled = true
            btnGenerarPdf.text = "Generar PDF"
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        paginas.forEach {
            if (!it.isRecycled) {
                it.recycle()
            }
        }

        paginas.clear()
    }
}