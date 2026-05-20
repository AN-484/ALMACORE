package com.bateas.almacore

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class QrScannerActivity : AppCompatActivity() {

    private lateinit var previewQr: PreviewView
    private lateinit var btnCerrarQr: Button

    private lateinit var cameraExecutor: ExecutorService
    private var yaEscaneado = false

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_scanner)

        previewQr = findViewById(R.id.previewQr)
        btnCerrarQr = findViewById(R.id.btnCerrarQr)

        cameraExecutor = Executors.newSingleThreadExecutor()

        btnCerrarQr.setOnClickListener {
            finish()
        }

        verificarPermisoCamara()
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
                    it.setSurfaceProvider(previewQr.surfaceProvider)
                }

            val analisis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        analizarImagen(imageProxy)
                    }
                }

            val selectorCamara = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    selectorCamara,
                    preview,
                    analisis
                )

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "No se pudo iniciar la cámara", Toast.LENGTH_SHORT).show()
                finish()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun analizarImagen(imageProxy: ImageProxy) {
        if (yaEscaneado) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        val opciones = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        val scanner = BarcodeScanning.getClient(opciones)

        scanner.process(image)
            .addOnSuccessListener { codigos ->
                for (codigo in codigos) {
                    val texto = codigo.rawValue ?: continue
                    val modo = intent.getStringExtra("modo") ?: "MSDS"

                    if (modo == "GUIA") {
                        yaEscaneado = true
                        devolverResultadoTexto(texto)
                        break
                    } else {
                        val sap = limpiarCodigoQr(texto)

                        if (sap.length == 10) {
                            yaEscaneado = true
                            devolverResultadoSap(sap)
                            break
                        }
                    }
                }
            }
            .addOnFailureListener {
                // No mostramos error por cada frame porque sería una metralleta de Toasts.
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun limpiarCodigoQr(textoQr: String): String {
        var codigo = textoQr.trim()

        if (codigo.contains("SAP:", ignoreCase = true)) {
            codigo = codigo.replace("SAP:", "", ignoreCase = true)
        }

        if (codigo.contains("/smds/", ignoreCase = true)) {
            codigo = codigo.substringAfterLast("/smds/")
        }

        return codigo.replace(Regex("\\D"), "").take(10)
    }

    private fun devolverResultadoSap(sap: String) {
        runOnUiThread {
            val intent = Intent().apply {
                putExtra("sap", sap)
            }

            setResult(RESULT_OK, intent)
            finish()
        }
    }

    private fun devolverResultadoTexto(textoQr: String) {
        runOnUiThread {
            val intent = Intent().apply {
                putExtra("texto_qr", textoQr)
            }

            setResult(RESULT_OK, intent)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}