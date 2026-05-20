package com.bateas.almacore

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bateas.almacore.data.remote.RetrofitClient
import com.bateas.almacore.utils.FilePartUtils
import com.bateas.almacore.utils.SessionManager
import kotlinx.coroutines.launch

import com.bateas.almacore.utils.ApiErrorUtils

class MsdsAdminActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var btnTabAgregar: Button
    private lateinit var btnTabActualizar: Button
    private lateinit var btnTabEliminar: Button
    private lateinit var btnBuscarActualizar: Button
    private lateinit var btnSeleccionarPdf: Button
    private lateinit var btnAccion: Button
    private lateinit var btnLimpiar: Button
    private lateinit var btnVolver: Button

    private lateinit var txtTitulo: TextView
    private lateinit var txtArchivoSeleccionado: TextView
    private lateinit var txtInfoPdfActual: TextView
    private lateinit var txtMensaje: TextView

    private lateinit var edtSap: EditText
    private lateinit var edtNombre: EditText
    private lateinit var edtDescripcion: EditText
    private lateinit var edtSapReferencia: EditText

    private lateinit var radioModoArchivo: RadioGroup
    private lateinit var radioNuevoPdf: RadioButton
    private lateinit var radioReferenciaPdf: RadioButton
    private lateinit var radioMantenerPdf: RadioButton

    private lateinit var progress: ProgressBar

    private var accionActual = "AGREGAR"
    private var pdfUri: Uri? = null
    private var encontradoActualizar = false

    private val selectorPdf = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pdfUri = uri
            txtArchivoSeleccionado.text = "PDF seleccionado correctamente"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (!sessionManager.haySesionActiva() || !sessionManager.puedeDatos()) {
            Toast.makeText(this, "No tienes permisos para esta sección", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_msds_admin)

        inicializarVistas()
        configurarEventos()
        cambiarAccion("AGREGAR")
    }

    private fun inicializarVistas() {
        btnTabAgregar = findViewById(R.id.btnTabAgregar)
        btnTabActualizar = findViewById(R.id.btnTabActualizar)
        btnTabEliminar = findViewById(R.id.btnTabEliminar)
        btnBuscarActualizar = findViewById(R.id.btnBuscarActualizar)
        btnSeleccionarPdf = findViewById(R.id.btnSeleccionarPdf)
        btnAccion = findViewById(R.id.btnAccionAdminMsds)
        btnLimpiar = findViewById(R.id.btnLimpiarAdminMsds)
        btnVolver = findViewById(R.id.btnVolverAdminMsds)

        txtTitulo = findViewById(R.id.txtTituloAccionMsds)
        txtArchivoSeleccionado = findViewById(R.id.txtArchivoSeleccionado)
        txtInfoPdfActual = findViewById(R.id.txtInfoPdfActual)
        txtMensaje = findViewById(R.id.txtMensajeAdminMsds)

        edtSap = findViewById(R.id.edtSapAdmin)
        edtNombre = findViewById(R.id.edtNombreMsds)
        edtDescripcion = findViewById(R.id.edtDescripcionMsds)
        edtSapReferencia = findViewById(R.id.edtSapReferencia)

        radioModoArchivo = findViewById(R.id.radioModoArchivo)
        radioNuevoPdf = findViewById(R.id.radioNuevoPdf)
        radioReferenciaPdf = findViewById(R.id.radioReferenciaPdf)
        radioMantenerPdf = findViewById(R.id.radioMantenerPdf)

        progress = findViewById(R.id.progressAdminMsds)
    }

    private fun configurarEventos() {
        btnTabAgregar.setOnClickListener { cambiarAccion("AGREGAR") }
        btnTabActualizar.setOnClickListener { cambiarAccion("ACTUALIZAR") }
        btnTabEliminar.setOnClickListener { cambiarAccion("ELIMINAR") }

        btnVolver.setOnClickListener { finish() }

        btnSeleccionarPdf.setOnClickListener {
            selectorPdf.launch("application/pdf")
        }

        btnBuscarActualizar.setOnClickListener {
            buscarParaActualizar()
        }

        btnLimpiar.setOnClickListener {
            limpiarFormulario()
        }

        btnAccion.setOnClickListener {
            when (accionActual) {
                "AGREGAR" -> agregarMsds()
                "ACTUALIZAR" -> actualizarMsds()
                "ELIMINAR" -> confirmarEliminar()
            }
        }

        radioModoArchivo.setOnCheckedChangeListener { _, _ ->
            actualizarVisibilidadModoArchivo()
        }
    }

    private fun cambiarAccion(accion: String) {
        accionActual = accion
        limpiarFormulario()

        when (accion) {
            "AGREGAR" -> {
                txtTitulo.text = "Agregar MSDS"
                btnAccion.text = "Guardar MSDS"
                btnAccion.backgroundTintList = colorState(R.color.module_msds)

                btnBuscarActualizar.visibility = View.GONE
                edtNombre.visibility = View.VISIBLE
                edtDescripcion.visibility = View.VISIBLE
                radioModoArchivo.visibility = View.VISIBLE
                btnSeleccionarPdf.visibility = View.VISIBLE
                txtArchivoSeleccionado.visibility = View.VISIBLE
                radioMantenerPdf.visibility = View.GONE

                radioNuevoPdf.isChecked = true
                encontradoActualizar = false
            }

            "ACTUALIZAR" -> {
                txtTitulo.text = "Actualizar MSDS"
                btnAccion.text = "Actualizar MSDS"
                btnAccion.backgroundTintList = colorState(R.color.module_msds)

                btnBuscarActualizar.visibility = View.VISIBLE
                edtNombre.visibility = View.VISIBLE
                edtDescripcion.visibility = View.VISIBLE
                radioModoArchivo.visibility = View.VISIBLE
                btnSeleccionarPdf.visibility = View.VISIBLE
                txtArchivoSeleccionado.visibility = View.VISIBLE
                radioMantenerPdf.visibility = View.VISIBLE

                radioMantenerPdf.isChecked = true
                encontradoActualizar = false
            }

            "ELIMINAR" -> {
                txtTitulo.text = "Eliminar MSDS"
                btnAccion.text = "Eliminar MSDS"
                btnAccion.backgroundTintList = colorState(R.color.error)

                btnBuscarActualizar.visibility = View.GONE
                edtNombre.visibility = View.GONE
                edtDescripcion.visibility = View.GONE
                radioModoArchivo.visibility = View.GONE
                btnSeleccionarPdf.visibility = View.GONE
                txtArchivoSeleccionado.visibility = View.GONE
                edtSapReferencia.visibility = View.GONE
                txtInfoPdfActual.visibility = View.GONE

                encontradoActualizar = false
            }
        }

        actualizarTabs()
        actualizarVisibilidadModoArchivo()
    }

    private fun actualizarTabs() {
        btnTabAgregar.backgroundTintList =
            colorState(if (accionActual == "AGREGAR") R.color.module_msds else R.color.almacore_text_soft)

        btnTabActualizar.backgroundTintList =
            colorState(if (accionActual == "ACTUALIZAR") R.color.module_msds else R.color.almacore_text_soft)

        btnTabEliminar.backgroundTintList =
            colorState(if (accionActual == "ELIMINAR") R.color.error else R.color.almacore_text_soft)
    }

    private fun actualizarVisibilidadModoArchivo() {
        val esReferencia = radioReferenciaPdf.isChecked
        val esNuevo = radioNuevoPdf.isChecked

        edtSapReferencia.visibility = if (esReferencia) View.VISIBLE else View.GONE

        btnSeleccionarPdf.visibility =
            if (accionActual != "ELIMINAR" && esNuevo) View.VISIBLE else View.GONE

        txtArchivoSeleccionado.visibility =
            if (accionActual != "ELIMINAR" && esNuevo) View.VISIBLE else View.GONE
    }

    private fun agregarMsds() {
        val sap = limpiarSap(edtSap.text.toString())
        val nombre = edtNombre.text.toString().trim().uppercase()
        val descripcion = edtDescripcion.text.toString().trim().uppercase()
        val modoArchivo = obtenerModoArchivo()
        val sapReferencia = limpiarSap(edtSapReferencia.text.toString())

        if (!validarFormularioBase(sap, nombre, modoArchivo, sapReferencia, esActualizar = false)) return

        setCargando(true)

        lifecycleScope.launch {
            try {
                val archivoPart = if (modoArchivo == "NUEVO") {
                    FilePartUtils.crearPdfPart(this@MsdsAdminActivity, pdfUri)
                } else null

                val response = RetrofitClient.apiService.agregarMsds(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    sap = FilePartUtils.texto(sap),
                    nombre = FilePartUtils.texto(nombre),
                    descripcion = FilePartUtils.texto(descripcion),
                    modoArchivo = FilePartUtils.texto(modoArchivo),
                    sapReferencia = FilePartUtils.texto(sapReferencia),
                    archivo = archivoPart
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@MsdsAdminActivity,
                        body.message ?: "MSDS registrado correctamente",
                        Toast.LENGTH_LONG
                    ).show()
                    limpiarFormulario()
                } else {
                    val mensaje = body?.message ?: ApiErrorUtils.obtenerMensaje(response)
                    mostrarMensaje(mensaje)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al registrar MSDS")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun buscarParaActualizar() {
        val sap = limpiarSap(edtSap.text.toString())

        if (sap.length != 10) {
            mostrarMensaje("El SAP debe tener exactamente 10 dígitos")
            return
        }

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerMsdsPorSap(sap)
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.producto != null) {
                    val p = body.producto

                    edtNombre.setText(p.nombre.orEmpty())
                    edtDescripcion.setText(p.descripcion.orEmpty())
                    txtInfoPdfActual.text =
                        "PDF actual: ${p.nombreArchivo ?: "PDF MSDS"}\nReferencias del archivo: ${p.referenciasArchivo ?: 0}"
                    txtInfoPdfActual.visibility = View.VISIBLE

                    radioMantenerPdf.isChecked = true
                    encontradoActualizar = true

                    mostrarMensajeOk("MSDS encontrado")
                } else {
                    encontradoActualizar = false
                    val mensaje = body?.message ?: ApiErrorUtils.obtenerMensaje(response)
                    mostrarMensaje(mensaje)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                encontradoActualizar = false
                mostrarMensaje("Error buscando MSDS")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun actualizarMsds() {
        val sap = limpiarSap(edtSap.text.toString())
        val nombre = edtNombre.text.toString().trim().uppercase()
        val descripcion = edtDescripcion.text.toString().trim().uppercase()
        val modoArchivo = obtenerModoArchivo()
        val sapReferencia = limpiarSap(edtSapReferencia.text.toString())

        if (!encontradoActualizar) {
            mostrarMensaje("Primero busque el SAP que desea actualizar")
            return
        }

        if (!validarFormularioBase(sap, nombre, modoArchivo, sapReferencia, esActualizar = true)) return

        setCargando(true)

        lifecycleScope.launch {
            try {
                val archivoPart = if (modoArchivo == "NUEVO") {
                    FilePartUtils.crearPdfPart(this@MsdsAdminActivity, pdfUri)
                } else null

                val response = RetrofitClient.apiService.actualizarMsds(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    sapPath = sap,
                    nombre = FilePartUtils.texto(nombre),
                    descripcion = FilePartUtils.texto(descripcion),
                    modoArchivo = FilePartUtils.texto(modoArchivo),
                    sapReferencia = FilePartUtils.texto(sapReferencia),
                    archivo = archivoPart
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@MsdsAdminActivity,
                        body.message ?: "MSDS actualizado correctamente",
                        Toast.LENGTH_LONG
                    ).show()
                    limpiarFormulario()
                } else {
                    val mensaje = body?.message ?: ApiErrorUtils.obtenerMensaje(response)
                    mostrarMensaje(mensaje)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al actualizar MSDS")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun confirmarEliminar() {
        val sap = limpiarSap(edtSap.text.toString())

        if (sap.length != 10) {
            mostrarMensaje("El SAP debe tener exactamente 10 dígitos")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Eliminar MSDS")
            .setMessage("¿Seguro que desea eliminar el MSDS con SAP $sap?\n\nSi el PDF está compartido por otros SAP, se conservará.")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarMsds(sap)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarMsds(sap: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.eliminarMsds(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    sap = sap
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@MsdsAdminActivity,
                        body.message ?: "MSDS eliminado correctamente",
                        Toast.LENGTH_LONG
                    ).show()
                    limpiarFormulario()
                } else {
                    val mensaje = body?.message ?: ApiErrorUtils.obtenerMensaje(response)
                    mostrarMensaje(mensaje)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al eliminar MSDS")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun validarFormularioBase(
        sap: String,
        nombre: String,
        modoArchivo: String,
        sapReferencia: String,
        esActualizar: Boolean
    ): Boolean {
        if (sap.length != 10) {
            mostrarMensaje("El SAP debe tener exactamente 10 dígitos")
            return false
        }

        if (nombre.isBlank()) {
            mostrarMensaje("Ingrese nombre visible")
            return false
        }

        if (modoArchivo == "NUEVO" && pdfUri == null) {
            mostrarMensaje("Seleccione un archivo PDF")
            return false
        }

        if (modoArchivo == "REFERENCIA" && sapReferencia.length != 10) {
            mostrarMensaje("Ingrese SAP de referencia de 10 dígitos")
            return false
        }

        if (modoArchivo == "REFERENCIA" && sapReferencia == sap) {
            mostrarMensaje("No puede referenciarse a sí mismo")
            return false
        }

        if (!esActualizar && modoArchivo == "MANTENER") {
            mostrarMensaje("Agregar no permite mantener PDF")
            return false
        }

        return true
    }

    private fun obtenerModoArchivo(): String {
        return when {
            radioReferenciaPdf.isChecked -> "REFERENCIA"
            radioMantenerPdf.isChecked -> "MANTENER"
            else -> "NUEVO"
        }
    }

    private fun limpiarFormulario() {
        edtSap.setText("")
        edtNombre.setText("")
        edtDescripcion.setText("")
        edtSapReferencia.setText("")

        pdfUri = null
        txtArchivoSeleccionado.text = "Ningún PDF seleccionado"

        txtMensaje.visibility = View.GONE
        txtInfoPdfActual.visibility = View.GONE

        encontradoActualizar = false

        when (accionActual) {
            "AGREGAR" -> radioNuevoPdf.isChecked = true
            "ACTUALIZAR" -> radioMantenerPdf.isChecked = true
        }
    }

    private fun setCargando(cargando: Boolean) {
        progress.visibility = if (cargando) View.VISIBLE else View.GONE

        btnAccion.isEnabled = !cargando
        btnLimpiar.isEnabled = !cargando
        btnBuscarActualizar.isEnabled = !cargando
        btnSeleccionarPdf.isEnabled = !cargando
    }

    private fun mostrarMensaje(mensaje: String) {
        txtMensaje.setTextColor(getColor(R.color.error))
        txtMensaje.text = mensaje
        txtMensaje.visibility = View.VISIBLE
    }

    private fun mostrarMensajeOk(mensaje: String) {
        txtMensaje.setTextColor(getColor(R.color.success))
        txtMensaje.text = mensaje
        txtMensaje.visibility = View.VISIBLE
    }

    private fun limpiarSap(valor: String): String {
        return valor.replace(Regex("\\D"), "").take(10)
    }

    private fun colorState(color: Int) =
        android.content.res.ColorStateList.valueOf(getColor(color))
}