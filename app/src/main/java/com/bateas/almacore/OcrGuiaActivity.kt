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
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.bateas.almacore.utils.GuiaOcrParser
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class OcrGuiaActivity : AppCompatActivity() {

    private lateinit var previewOcr: PreviewView
    private lateinit var btnCapturar: Button
    private lateinit var btnCancelar: Button

    private var imageCapture: ImageCapture? = null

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
        setContentView(R.layout.activity_ocr_guia)

        previewOcr = findViewById(R.id.previewOcrGuia)
        btnCapturar = findViewById(R.id.btnCapturarOcrGuia)
        btnCancelar = findViewById(R.id.btnCancelarOcrGuia)

        btnCapturar.setOnClickListener {
            capturarYProcesar()
        }

        btnCancelar.setOnClickListener {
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
                    it.setSurfaceProvider(previewOcr.surfaceProvider)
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

    private fun capturarYProcesar() {
        val capturador = imageCapture ?: return

        btnCapturar.isEnabled = false
        btnCapturar.text = "Procesando..."

        capturador.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {

                @OptIn(ExperimentalGetImage::class)
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    procesarImagen(imageProxy)
                }

                override fun onError(exception: ImageCaptureException) {
                    exception.printStackTrace()
                    btnCapturar.isEnabled = true
                    btnCapturar.text = "Capturar texto"
                    Toast.makeText(
                        this@OcrGuiaActivity,
                        "No se pudo capturar imagen",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    @OptIn(ExperimentalGetImage::class)
    private fun procesarImagen(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            restaurarBoton()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { result ->
                val texto = result.text
                val datos = GuiaOcrParser.parsear(texto)

                if (datos.ruc.isNullOrBlank() && datos.numeroCompleto.isNullOrBlank()) {
                    Toast.makeText(
                        this,
                        "No se reconoció RUC ni número de documento",
                        Toast.LENGTH_LONG
                    ).show()
                    restaurarBoton()
                } else {
                    val intent = Intent().apply {
                        putExtra("ruc", datos.ruc.orEmpty())
                        putExtra("numero_completo", datos.numeroCompleto.orEmpty())
                        putExtra("texto_ocr", texto)
                    }

                    setResult(RESULT_OK, intent)
                    finish()
                }
            }
            .addOnFailureListener {
                it.printStackTrace()
                Toast.makeText(this, "Error procesando OCR", Toast.LENGTH_SHORT).show()
                restaurarBoton()
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun restaurarBoton() {
        runOnUiThread {
            btnCapturar.isEnabled = true
            btnCapturar.text = "Capturar texto"
        }
    }
}