package com.bateas.almacore

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bateas.almacore.data.model.guias.DirectorioGuiaDto
import com.bateas.almacore.data.model.guias.DocumentoGuiaDto
import com.bateas.almacore.data.model.guias.TipoGuiaDto
import com.bateas.almacore.data.remote.RetrofitClient
import com.bateas.almacore.utils.ApiErrorUtils
import kotlinx.coroutines.launch

import android.content.res.ColorStateList
import androidx.activity.result.contract.ActivityResultContracts
import com.bateas.almacore.utils.FilePartUtils
import com.bateas.almacore.utils.SessionManager

import com.bateas.almacore.utils.GuiaQrParser

class GuiasActivity : AppCompatActivity() {

    private lateinit var edtBuscar: EditText
    private lateinit var spinnerTipo: Spinner
    private lateinit var spinnerDirectorio: Spinner
    private lateinit var btnBuscar: Button
    private lateinit var btnLimpiar: Button
    private lateinit var btnVolver: Button
    private lateinit var progress: ProgressBar
    private lateinit var txtMensaje: TextView
    private lateinit var contenedor: LinearLayout

    private val tipos = mutableListOf<TipoGuiaDto>()
    private val directorios = mutableListOf<DirectorioGuiaDto>()

    private lateinit var sessionManager: SessionManager

    private lateinit var btnTabHistorial: Button
    private lateinit var btnTabSubir: Button
    private lateinit var layoutHistorial: LinearLayout
    private lateinit var layoutSubir: LinearLayout

    private lateinit var spinnerTipoSubida: Spinner
    private lateinit var spinnerDirectorioSubida: Spinner
    private lateinit var edtRucProveedor: EditText
    private lateinit var edtNombreProveedor: EditText
    private lateinit var edtNumeroGuiaFactura: EditText
    private lateinit var edtNumeroDocumento: EditText
    private lateinit var edtOcOs: EditText
    private lateinit var btnSeleccionarPdfGuia: Button
    private lateinit var btnGuardarGuia: Button
    private lateinit var btnLimpiarSubida: Button
    private lateinit var txtPdfSeleccionado: TextView

    private var pdfGuiaUri: Uri? = null
    private var vistaActual = "HISTORIAL"

    private lateinit var btnEscanearQrGuia: Button

    private lateinit var btnEscanearOcrGuia: Button

    private lateinit var btnEscanearDocumentoGuia: Button

    private var modoEdicion = false
    private var documentoEditando: DocumentoGuiaDto? = null

    private val selectorPdfGuia = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pdfGuiaUri = uri
            txtPdfSeleccionado.text = "PDF seleccionado correctamente"
        }
    }

    private val qrGuiaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val textoQr = result.data?.getStringExtra("texto_qr").orEmpty()

            if (textoQr.isBlank()) {
                mostrarMensaje("No se pudo leer el QR")
                return@registerForActivityResult
            }

            val datos = GuiaQrParser.parsear(textoQr)

            if (!datos.ruc.isNullOrBlank()) {
                edtRucProveedor.setText(datos.ruc)
            }

            if (!datos.numeroCompleto.isNullOrBlank()) {
                edtNumeroGuiaFactura.setText(datos.numeroCompleto)
            }

            if (datos.ruc.isNullOrBlank() && datos.numeroCompleto.isNullOrBlank()) {
                mostrarMensaje("El QR fue leído, pero no se reconoció RUC ni número de documento")
            } else {
                Toast.makeText(
                    this,
                    "Datos del QR cargados",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private val ocrGuiaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val ruc = result.data?.getStringExtra("ruc").orEmpty()
            val numeroCompleto = result.data?.getStringExtra("numero_completo").orEmpty()

            if (ruc.isNotBlank()) {
                edtRucProveedor.setText(ruc)
            }

            if (numeroCompleto.isNotBlank()) {
                edtNumeroGuiaFactura.setText(numeroCompleto)
            }

            if (ruc.isBlank() && numeroCompleto.isBlank()) {
                mostrarMensaje("OCR leído, pero no se reconoció RUC ni número")
            } else {
                Toast.makeText(this, "Datos OCR cargados", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val scannerDocumentoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val uriTexto = result.data?.getStringExtra("pdf_uri").orEmpty()
            val nombre = result.data?.getStringExtra("pdf_nombre").orEmpty()

            if (uriTexto.isNotBlank()) {
                pdfGuiaUri = Uri.parse(uriTexto)
                txtPdfSeleccionado.text =
                    if (nombre.isNotBlank()) "PDF generado: $nombre" else "PDF generado desde escáner"
            } else {
                mostrarMensaje("No se recibió el PDF generado")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        setContentView(R.layout.activity_guias)

        inicializarVistas()
        configurarEventos()
        cargarCatalogosYDocumentos()
    }

    private fun inicializarVistas() {
        edtBuscar = findViewById(R.id.edtBuscarGuias)
        spinnerTipo = findViewById(R.id.spinnerTipoGuia)
        spinnerDirectorio = findViewById(R.id.spinnerDirectorioGuia)
        btnBuscar = findViewById(R.id.btnBuscarGuias)
        btnLimpiar = findViewById(R.id.btnLimpiarGuias)
        btnVolver = findViewById(R.id.btnVolverGuias)
        progress = findViewById(R.id.progressGuias)
        txtMensaje = findViewById(R.id.txtMensajeGuias)
        contenedor = findViewById(R.id.contenedorDocumentosGuias)

        btnTabHistorial = findViewById(R.id.btnTabHistorialGuias)
        btnTabSubir = findViewById(R.id.btnTabSubirGuia)

        layoutHistorial = findViewById(R.id.layoutHistorialGuias)
        layoutSubir = findViewById(R.id.layoutSubirGuia)

        spinnerTipoSubida = findViewById(R.id.spinnerTipoSubidaGuia)
        spinnerDirectorioSubida = findViewById(R.id.spinnerDirectorioSubidaGuia)

        edtRucProveedor = findViewById(R.id.edtRucProveedorGuia)
        edtNombreProveedor = findViewById(R.id.edtNombreProveedorGuia)
        edtNumeroGuiaFactura = findViewById(R.id.edtNumeroGuiaFactura)
        edtNumeroDocumento = findViewById(R.id.edtNumeroDocumentoGuia)
        edtOcOs = findViewById(R.id.edtOcOsGuia)

        btnSeleccionarPdfGuia = findViewById(R.id.btnSeleccionarPdfGuia)
        btnGuardarGuia = findViewById(R.id.btnGuardarGuia)
        btnLimpiarSubida = findViewById(R.id.btnLimpiarSubidaGuia)
        txtPdfSeleccionado = findViewById(R.id.txtPdfGuiaSeleccionado)
        btnEscanearQrGuia = findViewById(R.id.btnEscanearQrGuia)

        btnEscanearOcrGuia = findViewById(R.id.btnEscanearOcrGuia)

        btnEscanearDocumentoGuia = findViewById(R.id.btnEscanearDocumentoGuia)
    }

    private fun configurarEventos() {
        btnVolver.setOnClickListener {
            finish()
        }

        btnBuscar.setOnClickListener {
            cargarDocumentos()
        }

        btnLimpiar.setOnClickListener {
            edtBuscar.setText("")
            spinnerTipo.setSelection(0)
            spinnerDirectorio.setSelection(0)
            cargarDocumentos()
        }

        edtBuscar.setOnEditorActionListener { _, _, _ ->
            cargarDocumentos()
            true
        }

        btnTabHistorial.setOnClickListener {
            cambiarVista("HISTORIAL")
        }

        btnTabSubir.setOnClickListener {
            cambiarVista("SUBIR")
        }

        btnSeleccionarPdfGuia.setOnClickListener {
            selectorPdfGuia.launch("application/pdf")
        }

        btnGuardarGuia.setOnClickListener {
            guardarDocumentoGuia()
        }

        btnLimpiarSubida.setOnClickListener {
            limpiarFormularioSubida()
        }

        btnEscanearQrGuia.setOnClickListener {
            val intent = Intent(this, QrScannerActivity::class.java).apply {
                putExtra("modo", "GUIA")
            }

            qrGuiaLauncher.launch(intent)
        }
        btnEscanearOcrGuia.setOnClickListener {
            val intent = Intent(this, OcrGuiaActivity::class.java)
            ocrGuiaLauncher.launch(intent)
        }
        btnEscanearDocumentoGuia.setOnClickListener {
            val intent = Intent(this, DocumentScannerActivity::class.java)
            scannerDocumentoLauncher.launch(intent)
        }
    }

    private fun cambiarVista(vista: String) {
        vistaActual = vista
        txtMensaje.visibility = View.GONE

        if (vista == "HISTORIAL") {
            layoutHistorial.visibility = View.VISIBLE
            contenedor.visibility = View.VISIBLE
            layoutSubir.visibility = View.GONE

            btnTabHistorial.backgroundTintList = colorState(R.color.module_guias)
            btnTabSubir.backgroundTintList = colorState(R.color.almacore_text_soft)

            cargarDocumentos()
        } else {
            layoutHistorial.visibility = View.GONE
            contenedor.visibility = View.GONE
            layoutSubir.visibility = View.VISIBLE

            btnTabHistorial.backgroundTintList = colorState(R.color.almacore_text_soft)
            btnTabSubir.backgroundTintList = colorState(R.color.module_guias)
            if (!modoEdicion) {
                btnGuardarGuia.text = "Guardar documento"
            }
        }
    }

    private fun colorState(color: Int): ColorStateList {
        return ColorStateList.valueOf(getColor(color))
    }

    private fun cargarCatalogosYDocumentos() {
        setCargando(true)

        lifecycleScope.launch {
            try {
                cargarTipos()
                cargarDirectorios()
                cargarDocumentos()
            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudieron cargar los datos de guías")
            } finally {
                setCargando(false)
            }
        }
    }

    private suspend fun cargarTipos() {
        val response = RetrofitClient.apiService.listarTiposGuias()

        if (response.isSuccessful && response.body()?.success == true) {
            tipos.clear()
            tipos.add(TipoGuiaDto(null, "Todos los tipos"))
            tipos.addAll(response.body()?.data.orEmpty())

            val nombres = tipos.map { it.descripcion ?: "Sin descripción" }

            val adapter = ArrayAdapter(
                this,
                R.layout.item_spinner_almacore,
                nombres
            )

            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerTipo.adapter = adapter
            val adapterSubida = ArrayAdapter(
                this,
                R.layout.item_spinner_almacore,
                tipos.drop(1).map { it.descripcion ?: "Sin descripción" }
            )
            adapterSubida.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerTipoSubida.adapter = adapterSubida
        } else {
            mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private suspend fun cargarDirectorios() {
        val response = RetrofitClient.apiService.listarDirectoriosGuias()

        if (response.isSuccessful && response.body()?.success == true) {
            directorios.clear()
            directorios.add(DirectorioGuiaDto(null, "Todos los directorios"))
            directorios.addAll(response.body()?.data.orEmpty())

            val nombres = directorios.map { it.nombre ?: "Sin nombre" }

            val adapter = ArrayAdapter(
                this,
                R.layout.item_spinner_almacore,
                nombres
            )

            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerDirectorio.adapter = adapter
            val adapterSubida = ArrayAdapter(
                this,
                R.layout.item_spinner_almacore,
                directorios.drop(1).map { it.nombre ?: "Sin nombre" }
            )
            adapterSubida.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerDirectorioSubida.adapter = adapterSubida
        } else {
            mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private fun cargarDocumentos() {
        limpiarResultados()
        setCargando(true)

        lifecycleScope.launch {
            try {
                val q = edtBuscar.text.toString().trim().ifBlank { null }

                val tipoSeleccionado = tipos.getOrNull(spinnerTipo.selectedItemPosition)
                val directorioSeleccionado = directorios.getOrNull(spinnerDirectorio.selectedItemPosition)

                val idTipo = tipoSeleccionado?.idTipo
                val idDirectorio = directorioSeleccionado?.idDirectorio

                val response = RetrofitClient.apiService.listarDocumentosGuias(
                    query = q,
                    idTipo = idTipo,
                    idDirectorio = idDirectorio,
                    rucProveedor = null
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val documentos = body.data.orEmpty()

                    if (documentos.isEmpty()) {
                        mostrarMensaje("No se encontraron documentos")
                    } else {
                        mostrarDocumentos(documentos)
                    }
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar documentos")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarDocumentos(documentos: List<DocumentoGuiaDto>) {
        txtMensaje.visibility = View.GONE

        val titulo = TextView(this).apply {
            text = "Documentos encontrados: ${documentos.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedor.addView(titulo)

        documentos.forEach { doc ->
            contenedor.addView(crearCardDocumento(doc))
        }
    }

    private fun crearCardDocumento(doc: DocumentoGuiaDto): View {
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

        val titulo = TextView(this).apply {
            text = "${doc.tipo?.descripcion ?: "DOCUMENTO"}: ${doc.numeroGuiaFactura ?: "-"}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.module_guias))
        }

        val proveedor = TextView(this).apply {
            text = "Proveedor: ${doc.proveedor?.nombre ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text))
            setPadding(0, 8, 0, 0)
        }

        val ruc = TextView(this).apply {
            text = "RUC: ${doc.rucProveedor ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val datos = TextView(this).apply {
            text = "Documento: ${doc.numeroDocumento ?: "-"} | OC/OS: ${doc.ordenCompraServicio ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val directorio = TextView(this).apply {
            text = "Directorio: ${doc.directorio?.nombre ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val archivo = TextView(this).apply {
            text = "Archivo: ${doc.nombreArchivo ?: "PDF"}"
            textSize = 13f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 12)
        }

        val btnAbrir = Button(this).apply {
            text = "Abrir PDF"
            isAllCaps = false
            setTextColor(getColor(R.color.white))
            backgroundTintList = android.content.res.ColorStateList.valueOf(
                getColor(R.color.module_guias)
            )

            setOnClickListener {
                val id = doc.idDocumento

                if (id.isNullOrBlank()) {
                    Toast.makeText(
                        this@GuiasActivity,
                        "Documento sin ID",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    abrirDocumento(id)
                }
            }
        }

        card.addView(titulo)
        card.addView(proveedor)
        card.addView(ruc)
        card.addView(datos)
        card.addView(directorio)
        card.addView(archivo)
        card.addView(btnAbrir)

        val usuarioActual = sessionManager.obtenerCodigo()
        val puedeGestionar = doc.usuarioRegistra == usuarioActual

        if (puedeGestionar) {
            val filaAcciones = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 0)
            }

            val btnEditar = Button(this).apply {
                text = "Editar"
                isAllCaps = false
                setTextColor(getColor(R.color.white))
                backgroundTintList = android.content.res.ColorStateList.valueOf(
                    getColor(R.color.module_guias)
                )

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(0, 0, 8, 0)
                }

                setOnClickListener {
                    cargarDocumentoParaEditar(doc)
                }
            }

            val btnEliminar = Button(this).apply {
                text = "Eliminar"
                isAllCaps = false
                setTextColor(getColor(R.color.white))
                backgroundTintList = android.content.res.ColorStateList.valueOf(
                    getColor(R.color.error)
                )

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(8, 0, 0, 0)
                }

                setOnClickListener {
                    confirmarEliminarDocumento(doc)
                }
            }

            filaAcciones.addView(btnEditar)
            filaAcciones.addView(btnEliminar)

            card.addView(filaAcciones)
        }

        return card
    }

    private fun abrirDocumento(idDocumento: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.generarLinkDocumentoGuia(idDocumento)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val url = body.data?.urlTemporal

                    if (url.isNullOrBlank()) {
                        mostrarMensaje("No se generó link temporal")
                    } else {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        startActivity(intent)
                    }
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudo abrir el documento")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarResultados() {
        contenedor.removeAllViews()
        txtMensaje.visibility = View.GONE
    }

    private fun setCargando(cargando: Boolean) {
        progress.visibility = if (cargando) View.VISIBLE else View.GONE

        btnBuscar.isEnabled = !cargando
        btnLimpiar.isEnabled = !cargando

        if (::btnGuardarGuia.isInitialized) {
            btnGuardarGuia.isEnabled = !cargando
        }

        if (::btnSeleccionarPdfGuia.isInitialized) {
            btnSeleccionarPdfGuia.isEnabled = !cargando
        }
        if (::btnEscanearDocumentoGuia.isInitialized) {
            btnEscanearDocumentoGuia.isEnabled = !cargando
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        txtMensaje.text = mensaje
        txtMensaje.visibility = View.VISIBLE
    }

    private fun guardarDocumentoGuia() {
        val tipoRealIndex = spinnerTipoSubida.selectedItemPosition + 1
        val directorioRealIndex = spinnerDirectorioSubida.selectedItemPosition + 1

        val tipo = tipos.getOrNull(tipoRealIndex)
        val directorio = directorios.getOrNull(directorioRealIndex)

        val idTipo = tipo?.idTipo.orEmpty()
        val idDirectorio = directorio?.idDirectorio.orEmpty()

        val ruc = edtRucProveedor.text.toString().replace(Regex("\\D"), "").take(11)
        val nombreProveedor = edtNombreProveedor.text.toString().trim().uppercase()
        val numeroGuiaFactura = edtNumeroGuiaFactura.text.toString().trim().uppercase()
        val numeroDocumento = edtNumeroDocumento.text.toString().replace(Regex("\\D"), "").take(10)
        val ocOs = edtOcOs.text.toString().replace(Regex("\\D"), "").take(10)

        if (idTipo.isBlank()) {
            mostrarMensaje("Seleccione tipo de documento")
            return
        }

        if (idDirectorio.isBlank()) {
            mostrarMensaje("Seleccione directorio")
            return
        }

        if (ruc.length != 11) {
            mostrarMensaje("El RUC debe tener 11 dígitos")
            return
        }

        if (nombreProveedor.isBlank()) {
            mostrarMensaje("Ingrese nombre del proveedor")
            return
        }

        if (numeroGuiaFactura.isBlank()) {
            mostrarMensaje("Ingrese N° de guía o factura")
            return
        }

        if (numeroDocumento.isNotBlank() && numeroDocumento.length != 10) {
            mostrarMensaje("El N° documento debe tener 10 dígitos")
            return
        }

        if (ocOs.isNotBlank() && ocOs.length != 10) {
            mostrarMensaje("La OC/OS debe tener 10 dígitos")
            return
        }

        if (!modoEdicion && pdfGuiaUri == null) {
            mostrarMensaje("Seleccione un PDF")
            return
        }

        setCargando(true)

        lifecycleScope.launch {
            try {
                if (modoEdicion) {
                    actualizarDocumentoGuia(
                        idTipo = idTipo,
                        idDirectorio = idDirectorio,
                        ruc = ruc,
                        nombreProveedor = nombreProveedor,
                        numeroGuiaFactura = numeroGuiaFactura,
                        numeroDocumento = numeroDocumento,
                        ocOs = ocOs
                    )
                } else {
                    subirDocumentoNuevoGuia(
                        idTipo = idTipo,
                        idDirectorio = idDirectorio,
                        ruc = ruc,
                        nombreProveedor = nombreProveedor,
                        numeroGuiaFactura = numeroGuiaFactura,
                        numeroDocumento = numeroDocumento,
                        ocOs = ocOs
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al guardar documento")
            } finally {
                setCargando(false)
            }
        }
    }

    private suspend fun subirDocumentoNuevoGuia(
        idTipo: String,
        idDirectorio: String,
        ruc: String,
        nombreProveedor: String,
        numeroGuiaFactura: String,
        numeroDocumento: String,
        ocOs: String
    ) {
        val archivoPart = FilePartUtils.crearPdfPart(
            this@GuiasActivity,
            pdfGuiaUri,
            "archivo"
        )

        if (archivoPart == null) {
            mostrarMensaje("No se pudo leer el PDF seleccionado")
            return
        }

        val response = RetrofitClient.apiService.subirDocumentoGuia(
            codigoUsuario = sessionManager.obtenerCodigo(),
            nombreUsuario = sessionManager.obtenerNombre(),
            idTipo = FilePartUtils.texto(idTipo),
            idDirectorio = FilePartUtils.texto(idDirectorio),
            rucProveedor = FilePartUtils.texto(ruc),
            nombreProveedor = FilePartUtils.texto(nombreProveedor),
            numeroGuiaFactura = FilePartUtils.texto(numeroGuiaFactura),
            numeroDocumento = FilePartUtils.texto(numeroDocumento),
            ordenCompraServicio = FilePartUtils.texto(ocOs),
            archivo = archivoPart
        )

        val body = response.body()

        if (response.isSuccessful && body?.success == true) {
            Toast.makeText(
                this@GuiasActivity,
                body.message ?: "Documento registrado correctamente",
                Toast.LENGTH_LONG
            ).show()

            limpiarFormularioSubida()
            cambiarVista("HISTORIAL")
        } else {
            mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private suspend fun actualizarDocumentoGuia(
        idTipo: String,
        idDirectorio: String,
        ruc: String,
        nombreProveedor: String,
        numeroGuiaFactura: String,
        numeroDocumento: String,
        ocOs: String
    ) {
        val idDocumento = documentoEditando?.idDocumento.orEmpty()

        if (idDocumento.isBlank()) {
            mostrarMensaje("No se encontró ID del documento a editar")
            return
        }

        val response = RetrofitClient.apiService.actualizarDocumentoGuia(
            codigoUsuario = sessionManager.obtenerCodigo(),
            nombreUsuario = sessionManager.obtenerNombre(),
            idDocumento = idDocumento,
            idTipo = FilePartUtils.texto(idTipo),
            idDirectorio = FilePartUtils.texto(idDirectorio),
            rucProveedor = FilePartUtils.texto(ruc),
            nombreProveedor = FilePartUtils.texto(nombreProveedor),
            numeroGuiaFactura = FilePartUtils.texto(numeroGuiaFactura),
            numeroDocumento = FilePartUtils.texto(numeroDocumento),
            ordenCompraServicio = FilePartUtils.texto(ocOs)
        )

        val body = response.body()

        if (response.isSuccessful && body?.success == true) {
            Toast.makeText(
                this@GuiasActivity,
                body.message ?: "Documento actualizado correctamente",
                Toast.LENGTH_LONG
            ).show()

            salirModoEdicion()
            cambiarVista("HISTORIAL")
        } else {
            mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
        }
    }
    private fun limpiarFormularioSubida() {
        modoEdicion = false
        documentoEditando = null
        btnGuardarGuia.text = "Guardar documento"

        if (::spinnerTipoSubida.isInitialized && spinnerTipoSubida.adapter != null) {
            spinnerTipoSubida.setSelection(0)
        }

        if (::spinnerDirectorioSubida.isInitialized && spinnerDirectorioSubida.adapter != null) {
            spinnerDirectorioSubida.setSelection(0)
        }

        edtRucProveedor.setText("")
        edtNombreProveedor.setText("")
        edtNumeroGuiaFactura.setText("")
        edtNumeroDocumento.setText("")
        edtOcOs.setText("")

        pdfGuiaUri = null
        txtPdfSeleccionado.text = "Ningún PDF seleccionado"
        txtMensaje.visibility = View.GONE
    }

    private fun cargarDocumentoParaEditar(doc: DocumentoGuiaDto) {
        modoEdicion = true
        documentoEditando = doc

        cambiarVista("SUBIR")

        seleccionarSpinnerTipo(doc.idTipo)
        seleccionarSpinnerDirectorio(doc.idDirectorio)

        edtRucProveedor.setText(doc.rucProveedor.orEmpty())
        edtNombreProveedor.setText(doc.proveedor?.nombre.orEmpty())
        edtNumeroGuiaFactura.setText(doc.numeroGuiaFactura.orEmpty())
        edtNumeroDocumento.setText(doc.numeroDocumento.orEmpty())
        edtOcOs.setText(doc.ordenCompraServicio.orEmpty())

        pdfGuiaUri = null
        txtPdfSeleccionado.text = "Edición de metadata. El PDF actual se mantiene."

        btnGuardarGuia.text = "Actualizar documento"

        Toast.makeText(this, "Editando documento", Toast.LENGTH_SHORT).show()
    }

    private fun seleccionarSpinnerTipo(idTipo: String?) {
        if (idTipo.isNullOrBlank()) return

        val indexReal = tipos.drop(1).indexOfFirst { it.idTipo == idTipo }

        if (indexReal >= 0) {
            spinnerTipoSubida.setSelection(indexReal)
        }
    }

    private fun seleccionarSpinnerDirectorio(idDirectorio: String?) {
        if (idDirectorio.isNullOrBlank()) return

        val indexReal = directorios.drop(1).indexOfFirst { it.idDirectorio == idDirectorio }

        if (indexReal >= 0) {
            spinnerDirectorioSubida.setSelection(indexReal)
        }
    }

    private fun confirmarEliminarDocumento(doc: DocumentoGuiaDto) {
        val id = doc.idDocumento.orEmpty()

        if (id.isBlank()) {
            mostrarMensaje("Documento sin ID")
            return
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar documento")
            .setMessage(
                "¿Seguro que desea eliminar el documento ${doc.numeroGuiaFactura ?: id}?\n\n" +
                        "El archivo físico no se borra de R2; se hará eliminación lógica."
            )
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarDocumento(id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarDocumento(idDocumento: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.eliminarDocumentoGuia(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    idDocumento = idDocumento
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@GuiasActivity,
                        body.message ?: "Documento eliminado correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    cargarDocumentos()
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al eliminar documento")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun salirModoEdicion() {
        modoEdicion = false
        documentoEditando = null
        btnGuardarGuia.text = "Guardar documento"
        limpiarFormularioSubida()
    }
}