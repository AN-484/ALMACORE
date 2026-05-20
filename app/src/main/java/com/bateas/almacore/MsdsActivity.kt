package com.bateas.almacore

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bateas.almacore.data.model.msds.MsdsProductoDto
import com.bateas.almacore.data.remote.RetrofitClient
import com.bateas.almacore.utils.SessionManager
import kotlinx.coroutines.launch

import androidx.activity.result.contract.ActivityResultContracts

class MsdsActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var edtBuscarMsds: EditText
    private lateinit var btnBuscarMsds: Button
    private lateinit var btnEscanearQr: Button
    private lateinit var btnVolverMsds: Button
    private lateinit var progressMsds: ProgressBar
    private lateinit var txtMensajeMsds: TextView
    private lateinit var contenedorResultados: LinearLayout
    private lateinit var btnFuncionesMsds: Button

    private val qrScannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val sap = result.data?.getStringExtra("sap").orEmpty()

            if (sap.length == 10) {
                edtBuscarMsds.setText(sap)
                buscarMsds()
            } else {
                mostrarMensaje("El QR no contiene un SAP válido")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (!sessionManager.haySesionActiva()) {
            volverLogin()
            return
        }

        setContentView(R.layout.activity_msds)

        inicializarVistas()
        configurarEventos()
    }

    private fun inicializarVistas() {
        edtBuscarMsds = findViewById(R.id.edtBuscarMsds)
        btnBuscarMsds = findViewById(R.id.btnBuscarMsds)
        btnEscanearQr = findViewById(R.id.btnEscanearQr)
        btnVolverMsds = findViewById(R.id.btnVolverMsds)
        progressMsds = findViewById(R.id.progressMsds)
        txtMensajeMsds = findViewById(R.id.txtMensajeMsds)
        contenedorResultados = findViewById(R.id.contenedorResultadosMsds)
        btnFuncionesMsds = findViewById(R.id.btnFuncionesMsds)

        btnFuncionesMsds.visibility =
            if (sessionManager.puedeDatos()) View.VISIBLE else View.GONE
    }

    private fun configurarEventos() {
        btnBuscarMsds.setOnClickListener {
            buscarMsds()
        }

        edtBuscarMsds.setOnEditorActionListener { _, _, _ ->
            buscarMsds()
            true
        }

        btnEscanearQr.setOnClickListener {
            val intent = Intent(this, QrScannerActivity::class.java)
            qrScannerLauncher.launch(intent)
        }

        btnVolverMsds.setOnClickListener {
            finish()
        }

        btnFuncionesMsds.setOnClickListener {
            val intent = Intent(this, MsdsAdminActivity::class.java)
            startActivity(intent)
        }
    }

    private fun buscarMsds() {
        val query = edtBuscarMsds.text.toString().trim()

        if (query.isBlank()) {
            mostrarMensaje("Ingrese un SAP o nombre para buscar")
            return
        }

        limpiarResultados()
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.buscarMsds(query)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {
                        val resultados = body.data.orEmpty()

                        if (resultados.isEmpty()) {
                            mostrarMensaje("No se encontraron hojas MSDS")
                        } else {
                            mostrarResultados(resultados)
                        }
                    } else {
                        mostrarMensaje(body?.message ?: "No se pudo buscar MSDS")
                    }
                } else {
                    mostrarMensaje("Error del servidor: ${response.code()}")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudo conectar con el servidor")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarResultados(resultados: List<MsdsProductoDto>) {
        txtMensajeMsds.visibility = View.GONE

        val titulo = TextView(this).apply {
            text = "Resultados encontrados: ${resultados.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorResultados.addView(titulo)

        resultados.forEach { item ->
            contenedorResultados.addView(crearCardResultado(item))
        }
    }

    private fun crearCardResultado(item: MsdsProductoDto): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 22)
            background = getDrawable(R.drawable.bg_login_card)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 0, 0, 18)
            layoutParams = params
        }

        val nombre = TextView(this).apply {
            text = item.nombre ?: "MSDS sin nombre"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
        }

        val sap = TextView(this).apply {
            text = "SAP: ${item.sap ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 8, 0, 0)
        }

        val descripcion = TextView(this).apply {
            text = "Descripción: ${item.descripcion ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val archivo = TextView(this).apply {
            text = "Archivo: ${item.archivo?.nombreArchivo ?: "PDF MSDS"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 12)
        }

        val btnAbrir = Button(this).apply {
            text = "Abrir PDF"
            isAllCaps = false
            setTextColor(getColor(R.color.white))
            backgroundTintList = android.content.res.ColorStateList.valueOf(
                getColor(R.color.module_msds)
            )

            setOnClickListener {
                val url = item.archivo?.urlArchivo

                if (url.isNullOrBlank()) {
                    Toast.makeText(
                        this@MsdsActivity,
                        "Este registro no tiene PDF asociado",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    abrirPdf(url)
                }
            }
        }

        card.addView(nombre)
        card.addView(sap)
        card.addView(descripcion)
        card.addView(archivo)
        card.addView(btnAbrir)

        return card
    }

    private fun abrirPdf(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "No se pudo abrir el PDF",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun limpiarResultados() {
        contenedorResultados.removeAllViews()
        txtMensajeMsds.visibility = View.GONE
    }

    private fun setCargando(cargando: Boolean) {
        progressMsds.visibility = if (cargando) View.VISIBLE else View.GONE
        btnBuscarMsds.isEnabled = !cargando
        edtBuscarMsds.isEnabled = !cargando
    }

    private fun mostrarMensaje(mensaje: String) {
        txtMensajeMsds.text = mensaje
        txtMensajeMsds.visibility = View.VISIBLE
    }

    private fun volverLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}