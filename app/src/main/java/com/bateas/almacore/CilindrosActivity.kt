package com.bateas.almacore

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bateas.almacore.data.model.cilindros.CilindrosDashboardDto
import com.bateas.almacore.data.model.cilindros.EstadoCilindroDto
import com.bateas.almacore.data.model.cilindros.ProductoCilindroDto
import com.bateas.almacore.data.model.cilindros.PropietarioCilindroDto
import com.bateas.almacore.data.model.cilindros.TipoEstadoCilindroDto
import com.bateas.almacore.data.remote.RetrofitClient
import com.bateas.almacore.utils.ApiErrorUtils
import kotlinx.coroutines.launch

import com.bateas.almacore.data.model.cilindros.TransportistaDto
import java.time.LocalDate
import com.bateas.almacore.utils.SessionManager

import com.bateas.almacore.data.model.cilindros.KardexCilindroDto
import com.bateas.almacore.data.model.cilindros.ReporteEntradaSalidaDto
import com.bateas.almacore.data.model.cilindros.ReporteMovimientoDto


class CilindrosActivity : AppCompatActivity() {

    private lateinit var btnTabDashboard: Button
    private lateinit var btnTabEstado: Button
    private lateinit var btnActualizarDashboard: Button
    private lateinit var btnBuscarEstado: Button
    private lateinit var btnLimpiarEstado: Button
    private lateinit var btnVolver: Button

    private lateinit var progress: ProgressBar
    private lateinit var txtMensaje: TextView

    private lateinit var layoutDashboard: LinearLayout
    private lateinit var layoutEstado: LinearLayout
    private lateinit var gridDashboard: GridLayout
    private lateinit var contenedorEstado: LinearLayout

    private lateinit var spinnerProducto: Spinner
    private lateinit var spinnerPropietario: Spinner
    private lateinit var spinnerEstado: Spinner

    private val productos = mutableListOf<ProductoCilindroDto>()
    private val propietarios = mutableListOf<PropietarioCilindroDto>()
    private val estados = mutableListOf<TipoEstadoCilindroDto>()

    private var vistaActual = "DASHBOARD"

    private lateinit var btnTabIngreso: Button
    private lateinit var layoutIngreso: LinearLayout

    private lateinit var btnTipoIngreso: Button
    private lateinit var btnTipoRecarga: Button
    private lateinit var btnVerificarCilindro: Button
    private lateinit var btnGuardarIngreso: Button
    private lateinit var btnLimpiarIngreso: Button

    private lateinit var edtFechaIngreso: EditText
    private lateinit var edtCodigoCilindro: EditText
    private lateinit var edtFechaHidro: EditText
    private lateinit var edtGuia: EditText
    private lateinit var edtDocumento: EditText
    private lateinit var edtObs: EditText

    private lateinit var txtEstadoIngreso: TextView

    private lateinit var spinnerPropietarioIngreso: Spinner
    private lateinit var spinnerProductoIngreso: Spinner
    private lateinit var spinnerTransportistaIngreso: Spinner

    private val transportistas = mutableListOf<TransportistaDto>()

    private var tipoIngresoActual = "M001"
    private var bloquearDatosCilindro = false

    private lateinit var sessionManager: SessionManager

    private lateinit var btnTabKardex: Button
    private lateinit var layoutKardex: LinearLayout

    private lateinit var edtCodigoKardex: EditText
    private lateinit var btnBuscarKardex: Button
    private lateinit var btnLimpiarKardex: Button
    private lateinit var contenedorKardex: LinearLayout

    private var materialDespachoActual = ""
    private var estadoDespachoActual = ""
    private var ubicacionDespachoActual = ""

    private lateinit var btnTabMasivo: Button
    private lateinit var layoutMasivo: LinearLayout

    private lateinit var btnTipoIngresoMasivo: Button
    private lateinit var btnTipoRecargaMasivo: Button
    private lateinit var btnAgregarFilaMasivo: Button
    private lateinit var btnGuardarMasivo: Button
    private lateinit var btnLimpiarMasivo: Button

    private lateinit var edtFechaMasivo: EditText
    private lateinit var edtGuiaMasivo: EditText
    private lateinit var edtDocumentoMasivo: EditText
    private lateinit var edtObsMasivo: EditText

    private lateinit var spinnerTransportistaMasivo: Spinner
    private lateinit var contenedorFilasMasivo: LinearLayout

    private var tipoMasivoActual = "M001"
    private val filasMasivo = mutableListOf<FilaMasivoView>()

    private lateinit var txtTituloMasivo: TextView

    private lateinit var btnModoIngresoMasivo: Button
    private lateinit var btnModoDespachoMasivo: Button

    private lateinit var layoutDespachoMasivo: LinearLayout

    private lateinit var btnTipoDespachoMasivo: Button
    private lateinit var btnTipoDevolucionMasivo: Button
    private lateinit var btnCargarDisponiblesMasivo: Button
    private lateinit var btnAgregarDisponibleMasivo: Button

    private lateinit var edtFechaDespachoMasivo: EditText
    private lateinit var edtAreaDespachoMasivo: EditText
    private lateinit var edtAreaNombreDespachoMasivo: EditText
    private lateinit var edtEncargadoDespachoMasivo: EditText
    private lateinit var edtResponsableDespachoMasivo: EditText
    private lateinit var edtObsDespachoMasivo: EditText

    private lateinit var checkSinCambioMasivo: CheckBox

    private lateinit var spinnerDisponibleDespachoMasivo: Spinner
    private lateinit var spinnerCambioDespachoMasivo: Spinner
    private lateinit var contenedorDespachoMasivo: LinearLayout

    private var modoMasivoActual = "INGRESO"
    private var tipoDespachoMasivoActual = "M002"

    private val disponiblesDespachoMasivo = mutableListOf<EstadoCilindroDto>()
    private val cambiosDespachoMasivo = mutableListOf<EstadoCilindroDto>()
    private val seleccionadosDespachoMasivo = mutableListOf<EstadoCilindroDto>()
    private val cambiosPorCilindroMasivo = mutableMapOf<String, String?>()

    private lateinit var btnTabReportes: Button
    private lateinit var layoutReportes: LinearLayout

    private lateinit var btnReporteIngresos: Button
    private lateinit var btnReporteMovimientos: Button
    private lateinit var btnBuscarReporte: Button
    private lateinit var btnLimpiarReporte: Button

    private lateinit var edtReporteFechaInicio: EditText
    private lateinit var edtReporteFechaFin: EditText
    private lateinit var edtReporteCilindro: EditText
    private lateinit var edtReporteGuiaDocumento: EditText
    private lateinit var edtReporteArea: EditText

    private lateinit var spinnerReporteTipo: Spinner
    private lateinit var spinnerReporteProducto: Spinner
    private lateinit var contenedorReportes: LinearLayout

    private var tipoReporteActual = "INGRESOS"

    private lateinit var btnTabDespacho: Button
    private lateinit var layoutDespacho: LinearLayout

    private lateinit var btnTipoDespacho: Button
    private lateinit var btnTipoDevolucion: Button
    private lateinit var btnVerificarDespacho: Button
    private lateinit var btnGuardarDespacho: Button
    private lateinit var btnLimpiarDespacho: Button

    private lateinit var edtFechaDespacho: EditText
    private lateinit var edtCodigoDespacho: EditText
    private lateinit var edtAreaDespacho: EditText
    private lateinit var edtResponsableDespacho: EditText
    private lateinit var edtEncargadoDespacho: EditText
    private lateinit var edtDocumentoDespacho: EditText
    private lateinit var edtObsDespacho: EditText

    private lateinit var txtEstadoDespacho: TextView

    private var tipoDespachoActual = "M002"

    private lateinit var btnTabMaestros: Button
    private lateinit var layoutMaestros: LinearLayout

    private lateinit var spinnerTablaMaestro: Spinner
    private lateinit var btnCargarMaestro: Button
    private lateinit var btnGuardarMaestro: Button
    private lateinit var btnLimpiarMaestro: Button

    private lateinit var txtTituloFormularioMaestro: TextView
    private lateinit var edtCodigoMaestro: EditText
    private lateinit var edtNombreMaestro: EditText
    private lateinit var edtExtraMaestro: EditText
    private lateinit var contenedorMaestros: LinearLayout

    private var tablaMaestroActual = "productos"
    private var editandoMaestro = false
    private var idMaestroEditando = ""

    private val tablasMaestro = listOf(
        "productos" to "Productos / Materiales",
        "propietarios" to "Propietarios",
        "transportistas" to "Transportistas",
        "ubicaciones" to "Ubicaciones / Áreas"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        setContentView(R.layout.activity_cilindros)

        inicializarVistas()
        configurarEventos()
        cargarInicial()
    }

    private fun inicializarVistas() {
        btnTabDashboard = findViewById(R.id.btnTabDashboardCilindros)
        btnTabEstado = findViewById(R.id.btnTabEstadoCilindros)
        btnActualizarDashboard = findViewById(R.id.btnActualizarDashboardCilindros)
        btnBuscarEstado = findViewById(R.id.btnBuscarEstadoCilindros)
        btnLimpiarEstado = findViewById(R.id.btnLimpiarEstadoCilindros)
        btnVolver = findViewById(R.id.btnVolverCilindros)

        progress = findViewById(R.id.progressCilindros)
        txtMensaje = findViewById(R.id.txtMensajeCilindros)

        layoutDashboard = findViewById(R.id.layoutDashboardCilindros)
        layoutEstado = findViewById(R.id.layoutEstadoCilindros)
        gridDashboard = findViewById(R.id.gridDashboardCilindros)
        contenedorEstado = findViewById(R.id.contenedorEstadoCilindros)

        spinnerProducto = findViewById(R.id.spinnerProductoCilindros)
        spinnerPropietario = findViewById(R.id.spinnerPropietarioCilindros)
        spinnerEstado = findViewById(R.id.spinnerEstadoCilindros)

        btnTabIngreso = findViewById(R.id.btnTabIngresoCilindros)
        layoutIngreso = findViewById(R.id.layoutIngresoCilindros)

        btnTipoIngreso = findViewById(R.id.btnTipoIngresoCilindro)
        btnTipoRecarga = findViewById(R.id.btnTipoRecargaCilindro)
        btnVerificarCilindro = findViewById(R.id.btnVerificarCilindroIngreso)
        btnGuardarIngreso = findViewById(R.id.btnGuardarIngresoCilindro)
        btnLimpiarIngreso = findViewById(R.id.btnLimpiarIngresoCilindro)

        edtFechaIngreso = findViewById(R.id.edtFechaIngresoCilindro)
        edtCodigoCilindro = findViewById(R.id.edtCodigoCilindroIngreso)
        edtFechaHidro = findViewById(R.id.edtFechaHidroIngreso)
        edtGuia = findViewById(R.id.edtGuiaIngreso)
        edtDocumento = findViewById(R.id.edtDocumentoIngreso)
        edtObs = findViewById(R.id.edtObsIngreso)

        txtEstadoIngreso = findViewById(R.id.txtEstadoCilindroIngreso)

        spinnerPropietarioIngreso = findViewById(R.id.spinnerPropietarioIngreso)
        spinnerProductoIngreso = findViewById(R.id.spinnerProductoIngreso)
        spinnerTransportistaIngreso = findViewById(R.id.spinnerTransportistaIngreso)

        btnTabDespacho = findViewById(R.id.btnTabDespachoCilindros)
        layoutDespacho = findViewById(R.id.layoutDespachoCilindros)

        btnTipoDespacho = findViewById(R.id.btnTipoDespachoCilindro)
        btnTipoDevolucion = findViewById(R.id.btnTipoDevolucionCilindro)
        btnVerificarDespacho = findViewById(R.id.btnVerificarCilindroDespacho)
        btnGuardarDespacho = findViewById(R.id.btnGuardarDespachoCilindro)
        btnLimpiarDespacho = findViewById(R.id.btnLimpiarDespachoCilindro)

        edtFechaDespacho = findViewById(R.id.edtFechaDespachoCilindro)
        edtCodigoDespacho = findViewById(R.id.edtCodigoCilindroDespacho)
        edtAreaDespacho = findViewById(R.id.edtAreaDespacho)
        edtResponsableDespacho = findViewById(R.id.edtResponsableDespacho)
        edtEncargadoDespacho = findViewById(R.id.edtEncargadoDespacho)
        edtDocumentoDespacho = findViewById(R.id.edtDocumentoDespacho)
        edtObsDespacho = findViewById(R.id.edtObsDespacho)

        txtEstadoDespacho = findViewById(R.id.txtEstadoCilindroDespacho)

        btnTabKardex = findViewById(R.id.btnTabKardexCilindros)
        layoutKardex = findViewById(R.id.layoutKardexCilindros)

        edtCodigoKardex = findViewById(R.id.edtCodigoKardexCilindro)
        btnBuscarKardex = findViewById(R.id.btnBuscarKardexCilindro)
        btnLimpiarKardex = findViewById(R.id.btnLimpiarKardexCilindro)
        contenedorKardex = findViewById(R.id.contenedorKardexCilindros)

        btnTabMasivo = findViewById(R.id.btnTabMasivoCilindros)
        layoutMasivo = findViewById(R.id.layoutMasivoCilindros)

        btnTipoIngresoMasivo = findViewById(R.id.btnTipoIngresoMasivo)
        btnTipoRecargaMasivo = findViewById(R.id.btnTipoRecargaMasivo)
        btnAgregarFilaMasivo = findViewById(R.id.btnAgregarFilaMasivo)
        btnGuardarMasivo = findViewById(R.id.btnGuardarMasivo)
        btnLimpiarMasivo = findViewById(R.id.btnLimpiarMasivo)

        edtFechaMasivo = findViewById(R.id.edtFechaMasivo)
        edtGuiaMasivo = findViewById(R.id.edtGuiaMasivo)
        edtDocumentoMasivo = findViewById(R.id.edtDocumentoMasivo)
        edtObsMasivo = findViewById(R.id.edtObsMasivo)

        spinnerTransportistaMasivo = findViewById(R.id.spinnerTransportistaMasivo)
        contenedorFilasMasivo = findViewById(R.id.contenedorFilasMasivo)

        txtTituloMasivo = findViewById(R.id.txtTituloMasivo)

        btnModoIngresoMasivo = findViewById(R.id.btnModoIngresoMasivo)
        btnModoDespachoMasivo = findViewById(R.id.btnModoDespachoMasivo)

        layoutDespachoMasivo = findViewById(R.id.layoutDespachoMasivo)

        btnTipoDespachoMasivo = findViewById(R.id.btnTipoDespachoMasivo)
        btnTipoDevolucionMasivo = findViewById(R.id.btnTipoDevolucionMasivo)
        btnCargarDisponiblesMasivo = findViewById(R.id.btnCargarDisponiblesMasivo)
        btnAgregarDisponibleMasivo = findViewById(R.id.btnAgregarDisponibleMasivo)

        edtFechaDespachoMasivo = findViewById(R.id.edtFechaDespachoMasivo)
        edtAreaDespachoMasivo = findViewById(R.id.edtAreaDespachoMasivo)
        edtAreaNombreDespachoMasivo = findViewById(R.id.edtAreaNombreDespachoMasivo)
        edtEncargadoDespachoMasivo = findViewById(R.id.edtEncargadoDespachoMasivo)
        edtResponsableDespachoMasivo = findViewById(R.id.edtResponsableDespachoMasivo)
        edtObsDespachoMasivo = findViewById(R.id.edtObsDespachoMasivo)

        checkSinCambioMasivo = findViewById(R.id.checkSinCambioMasivo)

        spinnerDisponibleDespachoMasivo = findViewById(R.id.spinnerDisponibleDespachoMasivo)
        spinnerCambioDespachoMasivo = findViewById(R.id.spinnerCambioDespachoMasivo)
        contenedorDespachoMasivo = findViewById(R.id.contenedorDespachoMasivo)

        btnTabReportes = findViewById(R.id.btnTabReportesCilindros)
        layoutReportes = findViewById(R.id.layoutReportesCilindros)

        btnReporteIngresos = findViewById(R.id.btnReporteIngresos)
        btnReporteMovimientos = findViewById(R.id.btnReporteMovimientos)
        btnBuscarReporte = findViewById(R.id.btnBuscarReporteCilindros)
        btnLimpiarReporte = findViewById(R.id.btnLimpiarReporteCilindros)

        edtReporteFechaInicio = findViewById(R.id.edtReporteFechaInicio)
        edtReporteFechaFin = findViewById(R.id.edtReporteFechaFin)
        edtReporteCilindro = findViewById(R.id.edtReporteCilindro)
        edtReporteGuiaDocumento = findViewById(R.id.edtReporteGuiaDocumento)
        edtReporteArea = findViewById(R.id.edtReporteArea)

        spinnerReporteTipo = findViewById(R.id.spinnerReporteTipo)
        spinnerReporteProducto = findViewById(R.id.spinnerReporteProducto)
        contenedorReportes = findViewById(R.id.contenedorReportesCilindros)

        btnTabMaestros = findViewById(R.id.btnTabMaestrosCilindros)
        layoutMaestros = findViewById(R.id.layoutMaestrosCilindros)

        spinnerTablaMaestro = findViewById(R.id.spinnerTablaMaestro)
        btnCargarMaestro = findViewById(R.id.btnCargarMaestro)
        btnGuardarMaestro = findViewById(R.id.btnGuardarMaestro)
        btnLimpiarMaestro = findViewById(R.id.btnLimpiarMaestro)

        txtTituloFormularioMaestro = findViewById(R.id.txtTituloFormularioMaestro)
        edtCodigoMaestro = findViewById(R.id.edtCodigoMaestro)
        edtNombreMaestro = findViewById(R.id.edtNombreMaestro)
        edtExtraMaestro = findViewById(R.id.edtExtraMaestro)
        contenedorMaestros = findViewById(R.id.contenedorMaestrosCilindros)
    }

    private fun configurarEventos() {
        btnVolver.setOnClickListener {
            finish()
        }

        btnTabDashboard.setOnClickListener {
            cambiarVista("DASHBOARD")
        }

        btnTabEstado.setOnClickListener {
            cambiarVista("ESTADO")
        }

        btnActualizarDashboard.setOnClickListener {
            cargarDashboard()
        }

        btnBuscarEstado.setOnClickListener {
            cargarEstado()
        }

        btnLimpiarEstado.setOnClickListener {
            spinnerProducto.setSelection(0)
            spinnerPropietario.setSelection(0)
            spinnerEstado.setSelection(0)
            cargarEstado()
        }

        btnTabIngreso.setOnClickListener {
            cambiarVista("INGRESO")
        }

        btnTipoIngreso.setOnClickListener {
            cambiarTipoIngreso("M001")
        }

        btnTipoRecarga.setOnClickListener {
            cambiarTipoIngreso("M004")
        }

        btnVerificarCilindro.setOnClickListener {
            verificarCilindroIngreso()
        }

        btnGuardarIngreso.setOnClickListener {
            guardarIngresoRecarga()
        }

        btnLimpiarIngreso.setOnClickListener {
            limpiarFormularioIngreso()
        }

        btnTabDespacho.setOnClickListener {
            cambiarVista("DESPACHO")
        }

        btnTipoDespacho.setOnClickListener {
            cambiarTipoDespacho("M002")
        }

        btnTipoDevolucion.setOnClickListener {
            cambiarTipoDespacho("M003")
        }

        btnVerificarDespacho.setOnClickListener {
            verificarCilindroDespacho()
        }

        btnGuardarDespacho.setOnClickListener {
            guardarDespachoDevolucion()
        }

        btnLimpiarDespacho.setOnClickListener {
            limpiarFormularioDespacho()
        }

        btnTabKardex.setOnClickListener {
            cambiarVista("KARDEX")
        }

        btnBuscarKardex.setOnClickListener {
            buscarKardex()
        }

        btnLimpiarKardex.setOnClickListener {
            edtCodigoKardex.setText("")
            contenedorKardex.removeAllViews()
            txtMensaje.visibility = View.GONE
        }

        edtCodigoKardex.setOnEditorActionListener { _, _, _ ->
            buscarKardex()
            true
        }
        btnTabMasivo.setOnClickListener {
            cambiarVista("MASIVO")
        }

        btnTipoIngresoMasivo.setOnClickListener {
            cambiarTipoMasivo("M001")
        }

        btnTipoRecargaMasivo.setOnClickListener {
            cambiarTipoMasivo("M004")
        }

        btnAgregarFilaMasivo.setOnClickListener {
            agregarFilaMasivo()
        }

        btnGuardarMasivo.setOnClickListener {
            if (modoMasivoActual == "INGRESO") {
                guardarIngresoRecargaMasivo()
            } else {
                guardarDespachoDevolucionMasivo()
            }
        }

        btnLimpiarMasivo.setOnClickListener {
            limpiarMasivo()
        }

        btnModoIngresoMasivo.setOnClickListener {
            cambiarModoMasivo("INGRESO")
        }

        btnModoDespachoMasivo.setOnClickListener {
            cambiarModoMasivo("DESPACHO")
            if (edtFechaDespachoMasivo.text.isNullOrBlank()) {
                limpiarDespachoMasivo()
            }
        }

        btnTipoDespachoMasivo.setOnClickListener {
            cambiarTipoDespachoMasivo("M002")
        }

        btnTipoDevolucionMasivo.setOnClickListener {
            cambiarTipoDespachoMasivo("M003")
        }

        btnCargarDisponiblesMasivo.setOnClickListener {
            cargarDisponiblesDespachoMasivo()
        }

        btnAgregarDisponibleMasivo.setOnClickListener {
            agregarDisponibleDespachoMasivo()
        }

        checkSinCambioMasivo.setOnCheckedChangeListener { _, _ ->
            actualizarVisibilidadCambioMasivo()
        }

        btnTabReportes.setOnClickListener {
            cambiarVista("REPORTES")
        }

        btnReporteIngresos.setOnClickListener {
            cambiarTipoReporte("INGRESOS")
        }

        btnReporteMovimientos.setOnClickListener {
            cambiarTipoReporte("MOVIMIENTOS")
        }

        btnBuscarReporte.setOnClickListener {
            buscarReporteCilindros()
        }

        btnLimpiarReporte.setOnClickListener {
            limpiarReporteCilindros()
        }

        btnTabMaestros.setOnClickListener {
            cambiarVista("MAESTROS")
        }

        btnCargarMaestro.setOnClickListener {
            cargarMaestroActual()
        }

        btnGuardarMaestro.setOnClickListener {
            guardarMaestro()
        }

        btnLimpiarMaestro.setOnClickListener {
            limpiarFormularioMaestro()
        }

        spinnerTablaMaestro.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                tablaMaestroActual = tablasMaestro.getOrNull(position)?.first ?: "productos"
                configurarFormularioMaestro()
                limpiarFormularioMaestro()
                cargarMaestroActual()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun cargarInicial() {
        setCargando(true)

        lifecycleScope.launch {
            try {
                cargarCatalogos()
                cargarDashboard()
            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudo cargar SCCO")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun cambiarVista(vista: String) {
        vistaActual = vista
        txtMensaje.visibility = View.GONE

        layoutDashboard.visibility = if (vista == "DASHBOARD") View.VISIBLE else View.GONE
        layoutEstado.visibility = if (vista == "ESTADO") View.VISIBLE else View.GONE
        layoutIngreso.visibility = if (vista == "INGRESO") View.VISIBLE else View.GONE
        layoutDespacho.visibility = if (vista == "DESPACHO") View.VISIBLE else View.GONE
        layoutKardex.visibility = if (vista == "KARDEX") View.VISIBLE else View.GONE
        layoutMasivo.visibility = if (vista == "MASIVO") View.VISIBLE else View.GONE
        layoutReportes.visibility = if (vista == "REPORTES") View.VISIBLE else View.GONE
        layoutMaestros.visibility = if (vista == "MAESTROS") View.VISIBLE else View.GONE

        btnTabMaestros.backgroundTintList =
            colorState(if (vista == "MAESTROS") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabMasivo.backgroundTintList =
            colorState(if (vista == "MASIVO") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabDashboard.backgroundTintList =
            colorState(if (vista == "DASHBOARD") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabEstado.backgroundTintList =
            colorState(if (vista == "ESTADO") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabIngreso.backgroundTintList =
            colorState(if (vista == "INGRESO") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabDespacho.backgroundTintList =
            colorState(if (vista == "DESPACHO") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabKardex.backgroundTintList =
            colorState(if (vista == "KARDEX") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTabReportes.backgroundTintList =
            colorState(if (vista == "REPORTES") R.color.module_cilindros else R.color.almacore_text_soft)

        when (vista) {
            "DASHBOARD" -> cargarDashboard()

            "ESTADO" -> cargarEstado()

            "INGRESO" -> {
                if (edtFechaIngreso.text.isNullOrBlank()) {
                    limpiarFormularioIngreso()
                }
            }

            "DESPACHO" -> {
                if (edtFechaDespacho.text.isNullOrBlank()) {
                    limpiarFormularioDespacho()
                }
            }

            "KARDEX" -> {
                txtMensaje.visibility = View.GONE
            }

            "MASIVO" -> {
                if (filasMasivo.isEmpty()) {
                    limpiarMasivo()
                }
            }

            "REPORTES" -> {
                if (spinnerReporteTipo.adapter == null) {
                    prepararSpinnersReporte()
                }
            }

            "MAESTROS" -> {
                if (spinnerTablaMaestro.adapter == null) {
                    prepararSpinnerMaestros()
                }

                configurarFormularioMaestro()
                cargarMaestroActual()
            }
        }
    }

    private suspend fun cargarCatalogos() {
        cargarProductos()
        cargarPropietarios()
        cargarTiposEstado()
        cargarTransportistas()
        prepararSpinnersIngreso()
    }

    private suspend fun cargarProductos() {
        val response = RetrofitClient.apiService.listarProductosCilindros()

        if (response.isSuccessful) {
            productos.clear()
            productos.add(ProductoCilindroDto(null, "Todos los productos", null))
            productos.addAll(response.body().orEmpty())

            val nombres = productos.map {
                if (it.codigo == null) it.nombre ?: "Todos"
                else "${it.codigo} - ${it.nombre ?: ""}"
            }

            val adapter = ArrayAdapter(this, R.layout.item_spinner_almacore, nombres)
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerProducto.adapter = adapter
        } else {
            mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private suspend fun cargarPropietarios() {
        val response = RetrofitClient.apiService.listarPropietariosCilindros()

        if (response.isSuccessful) {
            propietarios.clear()
            propietarios.add(PropietarioCilindroDto(null, "Todos los propietarios"))
            propietarios.addAll(response.body().orEmpty())

            val nombres = propietarios.map {
                if (it.codigo == null) it.nombre ?: "Todos"
                else "${it.codigo} - ${it.nombre ?: ""}"
            }

            val adapter = ArrayAdapter(this, R.layout.item_spinner_almacore, nombres)
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerPropietario.adapter = adapter
        } else {
            mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private suspend fun cargarTiposEstado() {
        val response = RetrofitClient.apiService.listarTiposEstadoCilindros()

        if (response.isSuccessful) {
            estados.clear()
            estados.add(TipoEstadoCilindroDto(null, "Todos los estados"))
            estados.addAll(response.body().orEmpty())

            val nombres = estados.map {
                if (it.id == null) it.nombre ?: "Todos"
                else "${it.id} - ${it.nombre ?: ""}"
            }

            val adapter = ArrayAdapter(this, R.layout.item_spinner_almacore, nombres)
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
            spinnerEstado.adapter = adapter
        } else {
            mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private fun cargarDashboard() {
        setCargando(true)
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerDashboardCilindros()

                if (response.isSuccessful) {
                    val data = response.body()

                    if (data != null) {
                        mostrarDashboard(data)
                    } else {
                        mostrarMensaje("No se recibió información del dashboard")
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar dashboard")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarDashboard(data: CilindrosDashboardDto) {
        gridDashboard.removeAllViews()

        agregarCardDashboard("Total", data.total ?: 0, R.color.module_cilindros)
        agregarCardDashboard("En stock", data.stock ?: 0, R.color.success)
        agregarCardDashboard("Vacíos", data.vacio ?: 0, R.color.warning)
        agregarCardDashboard("En cliente", data.cliente ?: 0, R.color.almacore_primary)
        agregarCardDashboard("En proveedor", data.proveedor ?: 0, R.color.error)
        agregarCardDashboard("BATEAS", data.bateas ?: 0, R.color.module_cilindros)
        agregarCardDashboard("LINDE", data.linde ?: 0, R.color.almacore_primary_dark)
    }

    private fun agregarCardDashboard(titulo: String, valor: Int, color: Int) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 22)
            background = getDrawable(R.drawable.bg_login_card)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(0, 0, 0, 14)
            }

            layoutParams = params
        }

        val txtTitulo = TextView(this).apply {
            text = titulo
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
        }

        val txtValor = TextView(this).apply {
            text = valor.toString()
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(color))
            setPadding(0, 6, 0, 0)
        }

        card.addView(txtTitulo)
        card.addView(txtValor)

        gridDashboard.addView(card)
    }

    private fun cargarEstado() {
        setCargando(true)
        txtMensaje.visibility = View.GONE
        contenedorEstado.removeAllViews()

        lifecycleScope.launch {
            try {
                val producto = productos.getOrNull(spinnerProducto.selectedItemPosition)?.codigo
                val propietario = propietarios.getOrNull(spinnerPropietario.selectedItemPosition)?.codigo
                val estado = estados.getOrNull(spinnerEstado.selectedItemPosition)?.id

                val response = RetrofitClient.apiService.listarEstadoCilindros(
                    producto = producto,
                    propietario = propietario,
                    estado = estado
                )

                if (response.isSuccessful) {
                    val lista = response.body().orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No se encontraron cilindros")
                    } else {
                        mostrarEstado(lista)
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar estado de cilindros")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarEstado(lista: List<EstadoCilindroDto>) {
        val titulo = TextView(this).apply {
            text = "Cilindros encontrados: ${lista.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorEstado.addView(titulo)

        lista.forEach { item ->
            contenedorEstado.addView(crearCardEstado(item))
        }
    }

    private fun crearCardEstado(item: EstadoCilindroDto): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 22)
            background = getDrawable(R.drawable.bg_login_card)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }

        val estadoNombre = obtenerNombreEstado(item.estado)
        val productoNombre = obtenerNombreProducto(item.material)
        val propietarioNombre = obtenerNombrePropietario(item.propietario)

        val titulo = TextView(this).apply {
            text = "Cilindro: ${item.cilindro ?: "-"}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.module_cilindros))
        }

        val estado = TextView(this).apply {
            text = "Estado: $estadoNombre"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(colorEstado(item.estado))
            setPadding(0, 8, 0, 0)
        }

        val producto = TextView(this).apply {
            text = "Material: ${item.material ?: "-"} - $productoNombre"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val propietario = TextView(this).apply {
            text = "Propietario: ${item.propietario ?: "-"} - $propietarioNombre"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val ubicacion = TextView(this).apply {
            text = "Ubicación: ${item.ubicacion ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val fecha = TextView(this).apply {
            text = "Último movimiento: ${item.fechaMov ?: "-"}"
            textSize = 13f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        card.addView(titulo)
        card.addView(estado)
        card.addView(producto)
        card.addView(propietario)
        card.addView(ubicacion)
        card.addView(fecha)

        return card
    }

    private fun obtenerNombreEstado(id: String?): String {
        return estados.find { it.id == id }?.nombre ?: id ?: "-"
    }

    private fun obtenerNombreProducto(codigo: String?): String {
        return productos.find { it.codigo == codigo }?.nombre ?: ""
    }

    private fun obtenerNombrePropietario(codigo: String?): String {
        return propietarios.find { it.codigo == codigo }?.nombre ?: ""
    }

    private fun colorEstado(estado: String?): Int {
        return when (estado) {
            "ST" -> getColor(R.color.success)
            "VA" -> getColor(R.color.warning)
            "US" -> getColor(R.color.almacore_primary)
            "RE" -> getColor(R.color.error)
            else -> getColor(R.color.almacore_text)
        }
    }

    private fun setCargando(cargando: Boolean) {
        progress.visibility = if (cargando) View.VISIBLE else View.GONE

        btnActualizarDashboard.isEnabled = !cargando
        btnBuscarEstado.isEnabled = !cargando
        btnLimpiarEstado.isEnabled = !cargando

        if (::btnGuardarIngreso.isInitialized) {
            btnGuardarIngreso.isEnabled = !cargando
        }

        if (::btnVerificarCilindro.isInitialized) {
            btnVerificarCilindro.isEnabled = !cargando
        }

        if (::btnLimpiarIngreso.isInitialized) {
            btnLimpiarIngreso.isEnabled = !cargando
        }

        if (::btnGuardarDespacho.isInitialized) {
            btnGuardarDespacho.isEnabled = !cargando
        }

        if (::btnVerificarDespacho.isInitialized) {
            btnVerificarDespacho.isEnabled = !cargando
        }

        if (::btnLimpiarDespacho.isInitialized) {
            btnLimpiarDespacho.isEnabled = !cargando
        }

        if (::btnBuscarKardex.isInitialized) {
            btnBuscarKardex.isEnabled = !cargando
        }

        if (::btnLimpiarKardex.isInitialized) {
            btnLimpiarKardex.isEnabled = !cargando
        }

        if (::btnGuardarMasivo.isInitialized) {
            btnGuardarMasivo.isEnabled = !cargando
        }

        if (::btnAgregarFilaMasivo.isInitialized) {
            btnAgregarFilaMasivo.isEnabled = !cargando
        }

        if (::btnLimpiarMasivo.isInitialized) {
            btnLimpiarMasivo.isEnabled = !cargando
        }

        if (::btnCargarDisponiblesMasivo.isInitialized) {
            btnCargarDisponiblesMasivo.isEnabled = !cargando
        }

        if (::btnAgregarDisponibleMasivo.isInitialized) {
            btnAgregarDisponibleMasivo.isEnabled = !cargando
        }

        if (::btnBuscarReporte.isInitialized) {
            btnBuscarReporte.isEnabled = !cargando
        }

        if (::btnLimpiarReporte.isInitialized) {
            btnLimpiarReporte.isEnabled = !cargando
        }

        if (::btnCargarMaestro.isInitialized) {
            btnCargarMaestro.isEnabled = !cargando
        }

        if (::btnGuardarMaestro.isInitialized) {
            btnGuardarMaestro.isEnabled = !cargando
        }

        if (::btnLimpiarMaestro.isInitialized) {
            btnLimpiarMaestro.isEnabled = !cargando
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        txtMensaje.text = mensaje
        txtMensaje.visibility = View.VISIBLE
    }

    private fun colorState(color: Int): ColorStateList {
        return ColorStateList.valueOf(getColor(color))
    }

    private suspend fun cargarTransportistas() {
        val response = RetrofitClient.apiService.listarTransportistasCilindros()

        if (response.isSuccessful) {
            transportistas.clear()
            transportistas.add(TransportistaDto(null, "Seleccione transportista", null))
            transportistas.addAll(response.body().orEmpty())
        } else {
            mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
        }
    }

    private fun prepararSpinnersIngreso() {
        val nombresPropietarios = propietarios.drop(1).map {
            "${it.codigo} - ${it.nombre ?: ""}"
        }

        val adapterProp = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            listOf("Seleccione propietario") + nombresPropietarios
        )
        adapterProp.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerPropietarioIngreso.adapter = adapterProp

        val nombresProductos = productos.drop(1).map {
            "${it.codigo} - ${it.nombre ?: ""}"
        }

        val adapterProd = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            listOf("Seleccione producto") + nombresProductos
        )
        adapterProd.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerProductoIngreso.adapter = adapterProd

        val nombresTransportistas = transportistas.map {
            if (it.codigo == null) it.nombre ?: "Seleccione transportista"
            else "${it.codigo} - ${it.nombre ?: ""}"
        }

        val adapterTrans = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            nombresTransportistas
        )
        adapterTrans.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerTransportistaIngreso.adapter = adapterTrans

        val nombresTransportistasMasivo = transportistas.map {
            if (it.codigo == null) it.nombre ?: "Seleccione transportista"
            else "${it.codigo} - ${it.nombre ?: ""}"
        }

        val adapterTransMasivo = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            nombresTransportistasMasivo
        )
        adapterTransMasivo.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerTransportistaMasivo.adapter = adapterTransMasivo
    }

    private fun hoyTexto(): String {
        val calendario = java.util.Calendar.getInstance()
        val anio = calendario.get(java.util.Calendar.YEAR)
        val mes = calendario.get(java.util.Calendar.MONTH) + 1
        val dia = calendario.get(java.util.Calendar.DAY_OF_MONTH)

        return "%04d-%02d-%02d".format(anio, mes, dia)
    }

    private fun cambiarTipoIngreso(tipo: String) {
        tipoIngresoActual = tipo

        btnTipoIngreso.backgroundTintList =
            colorState(if (tipo == "M001") R.color.success else R.color.almacore_text_soft)

        btnTipoRecarga.backgroundTintList =
            colorState(if (tipo == "M004") R.color.warning else R.color.almacore_text_soft)
    }

    private fun seleccionarPropietario(codigo: String?) {
        if (codigo.isNullOrBlank()) return

        val index = propietarios.drop(1).indexOfFirst { it.codigo == codigo }

        if (index >= 0) {
            spinnerPropietarioIngreso.setSelection(index + 1)
        }
    }

    private fun seleccionarProducto(codigo: String?) {
        if (codigo.isNullOrBlank()) return

        val index = productos.drop(1).indexOfFirst { it.codigo == codigo }

        if (index >= 0) {
            spinnerProductoIngreso.setSelection(index + 1)
        }
    }

    private fun obtenerPropietarioSeleccionado(): String {
        val index = spinnerPropietarioIngreso.selectedItemPosition
        if (index <= 0) return ""
        return propietarios.drop(1).getOrNull(index - 1)?.codigo.orEmpty()
    }

    private fun obtenerProductoSeleccionado(): String {
        val index = spinnerProductoIngreso.selectedItemPosition
        if (index <= 0) return ""
        return productos.drop(1).getOrNull(index - 1)?.codigo.orEmpty()
    }

    private fun obtenerTransportistaSeleccionado(): String {
        val index = spinnerTransportistaIngreso.selectedItemPosition
        if (index <= 0) return ""
        return transportistas.getOrNull(index)?.codigo.orEmpty()
    }

    private fun verificarCilindroIngreso() {
        val codigo = edtCodigoCilindro.text.toString().trim().uppercase()

        if (codigo.isBlank()) {
            mostrarMensaje("Ingrese código de cilindro")
            return
        }

        setCargando(true)

        lifecycleScope.launch {
            try {
                val responseCil = RetrofitClient.apiService.buscarCilindroPorCodigo(codigo)
                val responseEst = RetrofitClient.apiService.obtenerEstadoCilindro(codigo)

                if (responseCil.isSuccessful) {
                    val cil = responseCil.body()

                    if (cil != null) {
                        seleccionarPropietario(cil.propietario)
                        seleccionarProducto(cil.producto)
                        edtFechaHidro.setText(cil.fechaHidrostatica ?: hoyTexto())

                        bloquearDatosCilindro = true
                        spinnerPropietarioIngreso.isEnabled = false
                        spinnerProductoIngreso.isEnabled = false
                        edtFechaHidro.isEnabled = false
                    } else {
                        bloquearDatosCilindro = false
                        spinnerPropietarioIngreso.isEnabled = true
                        spinnerProductoIngreso.isEnabled = true
                        edtFechaHidro.isEnabled = true
                        edtFechaHidro.setText(hoyTexto())
                    }
                }

                if (responseEst.isSuccessful) {
                    val est = responseEst.body()

                    if (est != null) {
                        txtEstadoIngreso.text =
                            "Estado actual: ${obtenerNombreEstado(est.estado)} | Ubicación: ${est.ubicacion ?: "-"}"
                    } else {
                        txtEstadoIngreso.text = "Cilindro sin estado registrado"
                    }

                    txtEstadoIngreso.visibility = View.VISIBLE
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(responseEst))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudo verificar el cilindro")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun guardarIngresoRecarga() {
        val fecha = edtFechaIngreso.text.toString().trim()
        val cilindro = edtCodigoCilindro.text.toString().trim().uppercase()
        val propietario = obtenerPropietarioSeleccionado()
        val producto = obtenerProductoSeleccionado()
        val fechaHidro = edtFechaHidro.text.toString().trim()
        val guia = edtGuia.text.toString().trim().uppercase()
        val documento = edtDocumento.text.toString().trim().uppercase()
        val transportista = obtenerTransportistaSeleccionado()
        val obs = edtObs.text.toString().trim().uppercase()

        if (fecha.isBlank()) {
            mostrarMensaje("Ingrese fecha")
            return
        }

        if (cilindro.isBlank()) {
            mostrarMensaje("Ingrese código de cilindro")
            return
        }

        if (propietario.isBlank()) {
            mostrarMensaje("Seleccione propietario")
            return
        }

        if (producto.isBlank()) {
            mostrarMensaje("Seleccione producto")
            return
        }

        if (fechaHidro.isBlank()) {
            mostrarMensaje("Ingrese fecha hidrostática")
            return
        }

        if (guia.isBlank()) {
            mostrarMensaje("Ingrese número de guía")
            return
        }

        if (documento.isBlank()) {
            mostrarMensaje("Ingrese número de documento")
            return
        }

        if (transportista.isBlank()) {
            mostrarMensaje("Seleccione transportista")
            return
        }

        val payload = mapOf(
            "fecha" to fecha,
            "cilindro" to cilindro,
            "propietario" to propietario,
            "producto" to producto,
            "fecha_hidrostatica" to fechaHidro,
            "nro_guia" to guia,
            "nro_documento" to documento,
            "transportista" to transportista,
            "tipo" to tipoIngresoActual,
            "registrado_por" to sessionManager.obtenerCodigo(),
            "obs" to obs
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.registrarIngresoRecarga(payload)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@CilindrosActivity,
                        body.message ?: "Movimiento registrado correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    limpiarFormularioIngreso()

                    if (vistaActual == "INGRESO") {
                        // queda en formulario limpio
                    }
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al registrar movimiento")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarFormularioIngreso() {
        cambiarTipoIngreso("M001")

        edtFechaIngreso.setText(hoyTexto())
        edtCodigoCilindro.setText("")
        edtFechaHidro.setText(hoyTexto())
        edtGuia.setText("")
        edtDocumento.setText("")
        edtObs.setText("")

        spinnerPropietarioIngreso.setSelection(0)
        spinnerProductoIngreso.setSelection(0)
        spinnerTransportistaIngreso.setSelection(0)

        spinnerPropietarioIngreso.isEnabled = true
        spinnerProductoIngreso.isEnabled = true
        edtFechaHidro.isEnabled = true

        bloquearDatosCilindro = false

        txtEstadoIngreso.text = ""
        txtEstadoIngreso.visibility = View.GONE
        txtMensaje.visibility = View.GONE
    }

    private fun cambiarTipoDespacho(tipo: String) {
        tipoDespachoActual = tipo

        btnTipoDespacho.backgroundTintList =
            colorState(if (tipo == "M002") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTipoDevolucion.backgroundTintList =
            colorState(if (tipo == "M003") R.color.warning else R.color.almacore_text_soft)

        if (tipo == "M002") {
            btnGuardarDespacho.text = "Registrar despacho"
        } else {
            btnGuardarDespacho.text = "Registrar devolución"
        }
    }

    private fun verificarCilindroDespacho() {
        val codigo = edtCodigoDespacho.text.toString().trim().uppercase()

        if (codigo.isBlank()) {
            mostrarMensaje("Ingrese código de cilindro")
            return
        }

        setCargando(true)

        lifecycleScope.launch {
            try {
                val responseEst = RetrofitClient.apiService.obtenerEstadoCilindro(codigo)

                if (responseEst.isSuccessful) {
                    val est = responseEst.body()

                    if (est != null) {
                        materialDespachoActual = est.material.orEmpty()
                        estadoDespachoActual = est.estado.orEmpty()
                        ubicacionDespachoActual = est.ubicacion.orEmpty()

                        txtEstadoDespacho.text =
                            "Estado actual: ${obtenerNombreEstado(est.estado)} | Ubicación: ${est.ubicacion ?: "-"}"

                        txtEstadoDespacho.visibility = View.VISIBLE

                        if (tipoDespachoActual == "M002" && est.estado != "ST") {
                            mostrarMensaje("Para despacho, el cilindro debe estar EN STOCK")
                        }

                        if (tipoDespachoActual == "M003" && est.estado != "US") {
                            mostrarMensaje("Para devolución, el cilindro debe estar EN CLIENTE / USO")
                        }

                        if (tipoDespachoActual == "M003") {
                            edtAreaDespacho.setText(est.ubicacion ?: "")
                        }
                    } else {
                        materialDespachoActual = ""
                        estadoDespachoActual = ""
                        ubicacionDespachoActual = ""

                        txtEstadoDespacho.text = "Cilindro sin estado registrado"
                        txtEstadoDespacho.visibility = View.VISIBLE
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(responseEst))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("No se pudo verificar el cilindro")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun guardarDespachoDevolucion() {
        val fecha = edtFechaDespacho.text.toString().trim()
        val cilindro = edtCodigoDespacho.text.toString().trim().uppercase()
        val area = edtAreaDespacho.text.toString().trim().uppercase()
        val responsableArea = edtResponsableDespacho.text.toString().trim().uppercase()
        val encargadoAlmacen = edtEncargadoDespacho.text.toString().trim().uppercase()
        val obs = edtObsDespacho.text.toString().trim().uppercase()

        if (fecha.isBlank()) {
            mostrarMensaje("Ingrese fecha")
            return
        }

        if (cilindro.isBlank()) {
            mostrarMensaje("Ingrese código de cilindro")
            return
        }

        if (materialDespachoActual.isBlank()) {
            mostrarMensaje("Primero verifique el cilindro para obtener el material")
            return
        }

        if (tipoDespachoActual == "M002" && estadoDespachoActual != "ST") {
            mostrarMensaje("No se puede despachar. El cilindro debe estar EN STOCK")
            return
        }

        if (tipoDespachoActual == "M003" && estadoDespachoActual != "US") {
            mostrarMensaje("No se puede devolver. El cilindro debe estar EN CLIENTE / USO")
            return
        }

        if (area.isBlank()) {
            mostrarMensaje("Ingrese área / ubicación")
            return
        }

        if (responsableArea.isBlank()) {
            mostrarMensaje("Ingrese responsable del área")
            return
        }

        if (encargadoAlmacen.isBlank()) {
            mostrarMensaje("Ingrese encargado de almacén")
            return
        }

        val payload = mapOf(
            "fecha" to fecha,
            "cilindro" to cilindro,
            "material" to materialDespachoActual,
            "area" to area,
            "tipo" to tipoDespachoActual,
            "encargado_almacen" to encargadoAlmacen,
            "responsable_area" to responsableArea,
            "cambio" to "",
            "registrado_por" to sessionManager.obtenerCodigo(),
            "obs" to obs
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.registrarDespachoDevolucion(payload)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@CilindrosActivity,
                        body.message ?: "Movimiento registrado correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    limpiarFormularioDespacho()
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al registrar movimiento")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarFormularioDespacho() {
        cambiarTipoDespacho("M002")

        edtFechaDespacho.setText(hoyTexto())
        edtCodigoDespacho.setText("")
        edtAreaDespacho.setText("")
        edtResponsableDespacho.setText(sessionManager.obtenerNombre())
        edtEncargadoDespacho.setText(sessionManager.obtenerNombre())
        edtDocumentoDespacho.setText("")
        edtObsDespacho.setText("")

        txtEstadoDespacho.text = ""
        txtEstadoDespacho.visibility = View.GONE
        txtMensaje.visibility = View.GONE

        materialDespachoActual = ""
        estadoDespachoActual = ""
        ubicacionDespachoActual = ""
    }

    private fun buscarKardex() {
        val codigo = edtCodigoKardex.text.toString().trim().uppercase()

        if (codigo.isBlank()) {
            mostrarMensaje("Ingrese código de cilindro")
            return
        }

        setCargando(true)
        contenedorKardex.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerKardexCilindro(codigo)

                if (response.isSuccessful) {
                    val lista = response.body().orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No se encontraron movimientos para este cilindro")
                    } else {
                        mostrarKardex(codigo, lista)
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al consultar Kardex")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarKardex(codigo: String, lista: List<KardexCilindroDto>) {
        val titulo = TextView(this).apply {
            text = "Kardex del cilindro $codigo"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 4)
        }

        val subtitulo = TextView(this).apply {
            text = "Movimientos encontrados: ${lista.size}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(4, 0, 4, 16)
        }

        contenedorKardex.addView(titulo)
        contenedorKardex.addView(subtitulo)

        lista.forEachIndexed { index, item ->
            contenedorKardex.addView(crearCardKardex(index + 1, item))
        }
    }

    private fun crearCardKardex(numero: Int, item: KardexCilindroDto): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 22)
            background = getDrawable(R.drawable.bg_login_card)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 0, 0, 16)
            layoutParams = params
        }

        val movimientoTexto = item.movimiento
            ?: item.tipo
            ?: "MOVIMIENTO"

        val titulo = TextView(this).apply {
            text = "$numero. $movimientoTexto"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.module_cilindros))
        }

        val fecha = TextView(this).apply {
            text = "Fecha: ${item.fecha ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text))
            setPadding(0, 8, 0, 0)
        }

        val estado = TextView(this).apply {
            text = "Estado: ${obtenerNombreEstado(item.estado)}"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(colorEstado(item.estado))
            setPadding(0, 6, 0, 0)
        }

        val producto = TextView(this).apply {
            text = "Producto: ${item.producto ?: "-"} - ${obtenerNombreProducto(item.producto)}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val propietario = TextView(this).apply {
            text = "Propietario: ${item.propietario ?: "-"} - ${obtenerNombrePropietario(item.propietario)}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val ubicacion = TextView(this).apply {
            text = "Ubicación: ${item.ubicacion ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val personas = TextView(this).apply {
            text = "Responsable: ${item.responsable ?: "-"} | Encargado: ${item.encargado ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val documentos = TextView(this).apply {
            text = "Guía: ${item.nroGuia ?: "-"} | Documento: ${item.nroDocumento ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val usuario = TextView(this).apply {
            text = "Registrado por: ${item.registradoPor ?: "-"}"
            textSize = 13f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        val obs = TextView(this).apply {
            text = "Obs: ${item.obs ?: "-"}"
            textSize = 13f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 6, 0, 0)
        }

        card.addView(titulo)
        card.addView(fecha)
        card.addView(estado)
        card.addView(producto)
        card.addView(propietario)
        card.addView(ubicacion)
        card.addView(personas)
        card.addView(documentos)
        card.addView(usuario)
        card.addView(obs)

        return card
    }

    data class FilaMasivoView(
        val root: LinearLayout,
        val edtCodigo: EditText,
        val spinnerPropietario: Spinner,
        val spinnerProducto: Spinner,
        val edtFechaHidro: EditText,
        val btnEliminar: Button
    )

    private fun cambiarTipoMasivo(tipo: String) {
        tipoMasivoActual = tipo

        btnTipoIngresoMasivo.backgroundTintList =
            colorState(if (tipo == "M001") R.color.success else R.color.almacore_text_soft)

        btnTipoRecargaMasivo.backgroundTintList =
            colorState(if (tipo == "M004") R.color.warning else R.color.almacore_text_soft)

        btnGuardarMasivo.text =
            if (tipo == "M001") "Registrar ingreso masivo" else "Registrar recarga masiva"
    }

    private fun agregarFilaMasivo() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = getDrawable(R.drawable.bg_module_placeholder)

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 14)
            }
        }

        val edtCodigo = EditText(this).apply {
            hint = "Código de cilindro"
            inputType = android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            setTextColor(getColor(R.color.almacore_text))
            setHintTextColor(getColor(R.color.almacore_text_soft))
            background = getDrawable(R.drawable.bg_input)
            setPadding(16, 0, 16, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52
            )
        }

        val spinnerProp = Spinner(this).apply {
            background = getDrawable(R.drawable.bg_input)
        }

        val spinnerProd = Spinner(this).apply {
            background = getDrawable(R.drawable.bg_input)
        }

        val edtFechaHidro = EditText(this).apply {
            hint = "Fecha hidrostática YYYY-MM-DD"
            setText(hoyTexto())
            inputType = android.text.InputType.TYPE_CLASS_DATETIME
            setTextColor(getColor(R.color.almacore_text))
            setHintTextColor(getColor(R.color.almacore_text_soft))
            background = getDrawable(R.drawable.bg_input)
            setPadding(16, 0, 16, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52
            ).apply {
                setMargins(0, 10, 0, 0)
            }
        }

        val btnEliminar = Button(this).apply {
            text = "Eliminar fila"
            isAllCaps = false
            setTextColor(getColor(R.color.white))
            backgroundTintList = colorState(R.color.error)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52
            ).apply {
                setMargins(0, 10, 0, 0)
            }
        }

        val adapterProp = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            listOf("Seleccione propietario") + propietarios.drop(1).map { "${it.codigo} - ${it.nombre ?: ""}" }
        )
        adapterProp.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerProp.adapter = adapterProp

        val adapterProd = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            listOf("Seleccione producto") + productos.drop(1).map { "${it.codigo} - ${it.nombre ?: ""}" }
        )
        adapterProd.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerProd.adapter = adapterProd

        root.addView(edtCodigo)
        root.addView(spinnerProp)
        root.addView(spinnerProd)
        root.addView(edtFechaHidro)
        root.addView(btnEliminar)

        val fila = FilaMasivoView(
            root = root,
            edtCodigo = edtCodigo,
            spinnerPropietario = spinnerProp,
            spinnerProducto = spinnerProd,
            edtFechaHidro = edtFechaHidro,
            btnEliminar = btnEliminar
        )

        btnEliminar.setOnClickListener {
            contenedorFilasMasivo.removeView(root)
            filasMasivo.remove(fila)
        }

        filasMasivo.add(fila)
        contenedorFilasMasivo.addView(root)
    }

    private fun obtenerTransportistaMasivo(): String {
        val index = spinnerTransportistaMasivo.selectedItemPosition
        if (index <= 0) return ""
        return transportistas.getOrNull(index)?.codigo.orEmpty()
    }

    private fun guardarIngresoRecargaMasivo() {
        val fecha = edtFechaMasivo.text.toString().trim()
        val guia = edtGuiaMasivo.text.toString().trim().uppercase()
        val documento = edtDocumentoMasivo.text.toString().trim().uppercase()
        val transportista = obtenerTransportistaMasivo()
        val obs = edtObsMasivo.text.toString().trim().uppercase()

        if (fecha.isBlank()) {
            mostrarMensaje("Ingrese fecha")
            return
        }

        if (guia.isBlank()) {
            mostrarMensaje("Ingrese número de guía")
            return
        }

        if (documento.isBlank()) {
            mostrarMensaje("Ingrese número de documento")
            return
        }

        if (transportista.isBlank()) {
            mostrarMensaje("Seleccione transportista")
            return
        }

        if (filasMasivo.isEmpty()) {
            mostrarMensaje("Agregue al menos un cilindro")
            return
        }

        val cilindros = mutableListOf<Map<String, String>>()

        filasMasivo.forEachIndexed { index, fila ->
            val codigo = fila.edtCodigo.text.toString().trim().uppercase()

            val propietarioIndex = fila.spinnerPropietario.selectedItemPosition
            val productoIndex = fila.spinnerProducto.selectedItemPosition

            val propietario = if (propietarioIndex > 0) {
                propietarios.drop(1).getOrNull(propietarioIndex - 1)?.codigo.orEmpty()
            } else ""

            val producto = if (productoIndex > 0) {
                productos.drop(1).getOrNull(productoIndex - 1)?.codigo.orEmpty()
            } else ""

            val fechaHidro = fila.edtFechaHidro.text.toString().trim()

            if (codigo.isBlank()) {
                mostrarMensaje("Fila ${index + 1}: ingrese código de cilindro")
                return
            }

            if (propietario.isBlank()) {
                mostrarMensaje("Fila ${index + 1}: seleccione propietario")
                return
            }

            if (producto.isBlank()) {
                mostrarMensaje("Fila ${index + 1}: seleccione producto")
                return
            }

            if (fechaHidro.isBlank()) {
                mostrarMensaje("Fila ${index + 1}: ingrese fecha hidrostática")
                return
            }

            cilindros.add(
                mapOf(
                    "codigo" to codigo,
                    "propietario" to propietario,
                    "producto" to producto,
                    "fecha_hidrostatica" to fechaHidro
                )
            )
        }

        val payload = mapOf<String, Any>(
            "fecha" to fecha,
            "tipo" to tipoMasivoActual,
            "nro_guia" to guia,
            "nro_documento" to documento,
            "transportista" to transportista,
            "registrado_por" to sessionManager.obtenerCodigo(),
            "cilindros" to cilindros,
            "obs" to obs
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.registrarIngresoRecargaMasivo(payload)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val registrados = body.registrados ?: 0
                    val errores = body.errores.orEmpty()

                    val mensaje = buildString {
                        append("Registrados: $registrados")

                        if (errores.isNotEmpty()) {
                            append("\n\nErrores:\n")
                            append(errores.joinToString("\n"))
                        }
                    }

                    Toast.makeText(
                        this@CilindrosActivity,
                        mensaje,
                        Toast.LENGTH_LONG
                    ).show()

                    if (registrados > 0) {
                        limpiarMasivo()
                    }

                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al registrar lote")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarMasivo() {
        cambiarTipoMasivo("M001")

        edtFechaMasivo.setText(hoyTexto())
        edtGuiaMasivo.setText("")
        edtDocumentoMasivo.setText("")
        edtObsMasivo.setText("")

        if (::spinnerTransportistaMasivo.isInitialized && spinnerTransportistaMasivo.adapter != null) {
            spinnerTransportistaMasivo.setSelection(0)
        }

        contenedorFilasMasivo.removeAllViews()
        filasMasivo.clear()

        agregarFilaMasivo()

        txtMensaje.visibility = View.GONE

        cambiarModoMasivo("INGRESO")
    }

    private fun cambiarModoMasivo(modo: String) {
        modoMasivoActual = modo
        txtMensaje.visibility = View.GONE

        val esIngreso = modo == "INGRESO"

        txtTituloMasivo.text = if (esIngreso) {
            "Ingreso / Recarga Masiva"
        } else {
            "Despacho / Devolución Masiva"
        }

        btnModoIngresoMasivo.backgroundTintList =
            colorState(if (esIngreso) R.color.success else R.color.almacore_text_soft)

        btnModoDespachoMasivo.backgroundTintList =
            colorState(if (!esIngreso) R.color.module_cilindros else R.color.almacore_text_soft)

        layoutDespachoMasivo.visibility = if (esIngreso) View.GONE else View.VISIBLE

        // Estos pertenecen al masivo de ingreso/recarga
        edtFechaMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE
        edtGuiaMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE
        edtDocumentoMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE
        spinnerTransportistaMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE
        edtObsMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE
        contenedorFilasMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE
        btnAgregarFilaMasivo.visibility = if (esIngreso) View.VISIBLE else View.GONE

        btnGuardarMasivo.text = if (esIngreso) {
            "Registrar lote"
        } else {
            "Registrar despacho/devolución masiva"
        }
    }

    private fun cambiarTipoDespachoMasivo(tipo: String) {
        tipoDespachoMasivoActual = tipo

        btnTipoDespachoMasivo.backgroundTintList =
            colorState(if (tipo == "M002") R.color.module_cilindros else R.color.almacore_text_soft)

        btnTipoDevolucionMasivo.backgroundTintList =
            colorState(if (tipo == "M003") R.color.warning else R.color.almacore_text_soft)

        limpiarSeleccionDespachoMasivo()
        actualizarVisibilidadCambioMasivo()
    }

    private fun limpiarSeleccionDespachoMasivo() {
        disponiblesDespachoMasivo.clear()
        cambiosDespachoMasivo.clear()
        seleccionadosDespachoMasivo.clear()
        cambiosPorCilindroMasivo.clear()

        contenedorDespachoMasivo.removeAllViews()

        spinnerDisponibleDespachoMasivo.adapter = null
        spinnerCambioDespachoMasivo.adapter = null

        txtMensaje.visibility = View.GONE
    }

    private fun cargarDisponiblesDespachoMasivo() {
        setCargando(true)
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.listarDisponiblesMasivo(tipoDespachoMasivoActual)

                if (response.isSuccessful) {
                    disponiblesDespachoMasivo.clear()
                    disponiblesDespachoMasivo.addAll(response.body().orEmpty())

                    if (disponiblesDespachoMasivo.isEmpty()) {
                        mostrarMensaje("No hay cilindros disponibles para este tipo de movimiento")
                    }

                    cargarSpinnerDisponiblesMasivo()
                    cargarSpinnerCambiosMasivo()

                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar cilindros disponibles")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun cargarSpinnerDisponiblesMasivo() {
        val nombres = listOf("Seleccione cilindro") + disponiblesDespachoMasivo.map {
            "${it.cilindro} - ${obtenerNombreProducto(it.material)} - ${obtenerNombreEstado(it.estado)}"
        }

        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            nombres
        )

        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerDisponibleDespachoMasivo.adapter = adapter
    }

    private fun cargarSpinnerCambiosMasivo() {
        cambiosDespachoMasivo.clear()

        if (tipoDespachoMasivoActual == "M002") {
            cambiosDespachoMasivo.addAll(
                disponiblesDespachoMasivo.filter { it.estado == "VA" }
            )
        }

        val nombres = listOf("Seleccione cambio") + cambiosDespachoMasivo.map {
            "${it.cilindro} - ${obtenerNombreProducto(it.material)}"
        }

        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            nombres
        )

        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerCambioDespachoMasivo.adapter = adapter
    }

    private fun actualizarVisibilidadCambioMasivo() {
        val mostrarCambio = tipoDespachoMasivoActual == "M002" && !checkSinCambioMasivo.isChecked

        spinnerCambioDespachoMasivo.visibility = if (mostrarCambio) View.VISIBLE else View.GONE
    }

    private fun agregarDisponibleDespachoMasivo() {
        val index = spinnerDisponibleDespachoMasivo.selectedItemPosition

        if (index <= 0) {
            mostrarMensaje("Seleccione un cilindro disponible")
            return
        }

        val seleccionado = disponiblesDespachoMasivo.getOrNull(index - 1)

        if (seleccionado == null) {
            mostrarMensaje("No se pudo leer el cilindro seleccionado")
            return
        }

        if (seleccionadosDespachoMasivo.any { it.cilindro == seleccionado.cilindro }) {
            mostrarMensaje("Ese cilindro ya fue agregado")
            return
        }

        var cambio: String? = null

        if (tipoDespachoMasivoActual == "M002" && !checkSinCambioMasivo.isChecked) {
            val indexCambio = spinnerCambioDespachoMasivo.selectedItemPosition

            if (indexCambio <= 0) {
                mostrarMensaje("Seleccione cilindro de cambio o marque sin cambio")
                return
            }

            cambio = cambiosDespachoMasivo.getOrNull(indexCambio - 1)?.cilindro

            if (cambio.isNullOrBlank()) {
                mostrarMensaje("No se pudo leer cilindro de cambio")
                return
            }
        }

        seleccionadosDespachoMasivo.add(seleccionado)
        cambiosPorCilindroMasivo[seleccionado.cilindro.orEmpty()] = cambio

        renderSeleccionDespachoMasivo()
    }

    private fun renderSeleccionDespachoMasivo() {
        contenedorDespachoMasivo.removeAllViews()

        if (seleccionadosDespachoMasivo.isEmpty()) {
            return
        }

        seleccionadosDespachoMasivo.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 18, 18, 18)
                background = getDrawable(R.drawable.bg_module_placeholder)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 12)
                }
            }

            val codigo = item.cilindro.orEmpty()
            val cambio = cambiosPorCilindroMasivo[codigo]

            val titulo = TextView(this).apply {
                text = "Cilindro: $codigo"
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                setTextColor(getColor(R.color.module_cilindros))
            }

            val detalle = TextView(this).apply {
                text = "Material: ${item.material ?: "-"} - ${obtenerNombreProducto(item.material)}\n" +
                        "Estado: ${obtenerNombreEstado(item.estado)}\n" +
                        "Ubicación: ${item.ubicacion ?: "-"}\n" +
                        "Cambio: ${cambio ?: "-"}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text_soft))
                setPadding(0, 8, 0, 0)
            }

            val btnEliminar = Button(this).apply {
                text = "Quitar"
                isAllCaps = false
                setTextColor(getColor(R.color.white))
                backgroundTintList = colorState(R.color.error)
                setOnClickListener {
                    seleccionadosDespachoMasivo.removeAll { it.cilindro == codigo }
                    cambiosPorCilindroMasivo.remove(codigo)
                    renderSeleccionDespachoMasivo()
                }
            }

            card.addView(titulo)
            card.addView(detalle)
            card.addView(btnEliminar)

            contenedorDespachoMasivo.addView(card)
        }
    }

    private fun guardarDespachoDevolucionMasivo() {
        val fecha = edtFechaDespachoMasivo.text.toString().trim()
        val area = edtAreaDespachoMasivo.text.toString().trim().uppercase()
        val areaNombre = edtAreaNombreDespachoMasivo.text.toString().trim().uppercase()
        val encargado = edtEncargadoDespachoMasivo.text.toString().trim().uppercase()
        val responsable = edtResponsableDespachoMasivo.text.toString().trim().uppercase()
        val obs = edtObsDespachoMasivo.text.toString().trim().uppercase()
        val sinCambio = checkSinCambioMasivo.isChecked

        if (fecha.isBlank()) {
            mostrarMensaje("Ingrese fecha")
            return
        }

        if (area.isBlank()) {
            mostrarMensaje("Ingrese área")
            return
        }

        if (encargado.isBlank()) {
            mostrarMensaje("Ingrese encargado de almacén")
            return
        }

        if (responsable.isBlank()) {
            mostrarMensaje("Ingrese responsable del área")
            return
        }

        if (seleccionadosDespachoMasivo.isEmpty()) {
            mostrarMensaje("Agregue al menos un cilindro")
            return
        }

        if (tipoDespachoMasivoActual == "M002" && sinCambio && obs.isBlank()) {
            mostrarMensaje("Debe escribir una observación cuando el despacho es sin cilindro de cambio")
            return
        }

        val cilindros = seleccionadosDespachoMasivo.map { item ->
            val codigo = item.cilindro.orEmpty()

            mapOf(
                "cilindro" to codigo,
                "material" to item.material.orEmpty(),
                "cambio" to (cambiosPorCilindroMasivo[codigo] ?: "")
            )
        }

        val payload = mapOf<String, Any>(
            "fecha" to fecha,
            "tipo" to tipoDespachoMasivoActual,
            "area" to area,
            "area_nombre" to areaNombre,
            "encargado_almacen" to encargado,
            "responsable_area" to responsable,
            "registrado_por" to sessionManager.obtenerCodigo(),
            "cilindros" to cilindros,
            "sin_cambio" to sinCambio,
            "obs" to obs
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.registrarDespachoDevolucionMasivo(payload)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val registrados = body.registrados ?: 0
                    val errores = body.errores.orEmpty()

                    val mensaje = buildString {
                        append("Registrados: $registrados")

                        if (errores.isNotEmpty()) {
                            append("\n\nErrores:\n")
                            append(errores.joinToString("\n"))
                        }
                    }

                    Toast.makeText(
                        this@CilindrosActivity,
                        mensaje,
                        Toast.LENGTH_LONG
                    ).show()

                    if (registrados > 0) {
                        limpiarDespachoMasivo()
                        cargarDisponiblesDespachoMasivo()
                    }

                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al registrar despacho/devolución masiva")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarDespachoMasivo() {
        cambiarTipoDespachoMasivo("M002")

        edtFechaDespachoMasivo.setText(hoyTexto())
        edtAreaDespachoMasivo.setText("")
        edtAreaNombreDespachoMasivo.setText("")
        edtEncargadoDespachoMasivo.setText(sessionManager.obtenerNombre())
        edtResponsableDespachoMasivo.setText("")
        edtObsDespachoMasivo.setText("")

        checkSinCambioMasivo.isChecked = false

        limpiarSeleccionDespachoMasivo()
    }

    private fun prepararSpinnersReporte() {
        val tiposIngreso = listOf(
            "Todos los tipos",
            "M001 - Ingreso",
            "M004 - Recarga"
        )

        val adapterTipo = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            tiposIngreso
        )
        adapterTipo.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerReporteTipo.adapter = adapterTipo

        val productosReporte = listOf("Todos los productos") +
                productos.drop(1).map { "${it.codigo} - ${it.nombre ?: ""}" }

        val adapterProducto = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            productosReporte
        )
        adapterProducto.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerReporteProducto.adapter = adapterProducto
    }

    private fun cambiarTipoReporte(tipo: String) {
        tipoReporteActual = tipo
        contenedorReportes.removeAllViews()
        txtMensaje.visibility = View.GONE

        val esIngresos = tipo == "INGRESOS"

        btnReporteIngresos.backgroundTintList =
            colorState(if (esIngresos) R.color.module_cilindros else R.color.almacore_text_soft)

        btnReporteMovimientos.backgroundTintList =
            colorState(if (!esIngresos) R.color.module_cilindros else R.color.almacore_text_soft)

        edtReporteGuiaDocumento.visibility = if (esIngresos) View.VISIBLE else View.GONE
        spinnerReporteProducto.visibility = if (esIngresos) View.GONE else View.VISIBLE
        edtReporteArea.visibility = if (esIngresos) View.GONE else View.VISIBLE

        prepararTipoSpinnerSegunReporte()
    }

    private fun prepararTipoSpinnerSegunReporte() {
        val tipos = if (tipoReporteActual == "INGRESOS") {
            listOf(
                "Todos los tipos",
                "M001 - Ingreso",
                "M004 - Recarga"
            )
        } else {
            listOf(
                "Todos los tipos",
                "M002 - Despacho",
                "M003 - Devolución"
            )
        }

        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            tipos
        )
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerReporteTipo.adapter = adapter
    }

    private fun obtenerTipoReporteSeleccionado(): String? {
        return when (spinnerReporteTipo.selectedItemPosition) {
            1 -> if (tipoReporteActual == "INGRESOS") "M001" else "M002"
            2 -> if (tipoReporteActual == "INGRESOS") "M004" else "M003"
            else -> null
        }
    }

    private fun obtenerProductoReporteSeleccionado(): String? {
        val index = spinnerReporteProducto.selectedItemPosition
        if (index <= 0) return null
        return productos.drop(1).getOrNull(index - 1)?.codigo
    }

    private fun buscarReporteCilindros() {
        if (tipoReporteActual == "INGRESOS") {
            buscarReporteIngresos()
        } else {
            buscarReporteMovimientos()
        }
    }

    private fun buscarReporteIngresos() {
        val fechaInicio = edtReporteFechaInicio.text.toString().trim().ifBlank { null }
        val fechaFin = edtReporteFechaFin.text.toString().trim().ifBlank { null }
        val cilindro = edtReporteCilindro.text.toString().trim().uppercase().ifBlank { null }
        val guiaDocumento = edtReporteGuiaDocumento.text.toString().trim().uppercase().ifBlank { null }
        val tipo = obtenerTipoReporteSeleccionado()

        setCargando(true)
        contenedorReportes.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.reporteEntradasSalidas(
                    guia = guiaDocumento,
                    documento = guiaDocumento,
                    cilindro = cilindro,
                    tipo = tipo,
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin
                )

                if (response.isSuccessful) {
                    val lista = response.body().orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No se encontraron ingresos/recargas")
                    } else {
                        mostrarReporteIngresos(lista)
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar reporte de ingresos")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarReporteIngresos(lista: List<ReporteEntradaSalidaDto>) {
        val titulo = TextView(this).apply {
            text = "Ingresos / Recargas encontrados: ${lista.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorReportes.addView(titulo)

        lista.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(22, 22, 22, 22)
                background = getDrawable(R.drawable.bg_login_card)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
            }

            val tituloCard = TextView(this).apply {
                text = "${item.tipo ?: "-"} - Cilindro: ${item.cilindro ?: "-"}"
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setTextColor(getColor(R.color.module_cilindros))
            }

            val detalle = TextView(this).apply {
                text =
                    "Fecha: ${item.fecha ?: "-"}\n" +
                            "Producto: ${item.producto ?: "-"} - ${obtenerNombreProducto(item.producto)}\n" +
                            "Propietario: ${item.propietario ?: "-"} - ${obtenerNombrePropietario(item.propietario)}\n" +
                            "Guía: ${item.nroGuia ?: "-"}\n" +
                            "Documento: ${item.nroDocumento ?: "-"}\n" +
                            "Transportista: ${item.transportista ?: "-"}\n" +
                            "Registrado por: ${item.registradoPor ?: "-"}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text_soft))
                setPadding(0, 8, 0, 0)
            }

            card.addView(tituloCard)
            card.addView(detalle)
            contenedorReportes.addView(card)
        }
    }

    private fun buscarReporteMovimientos() {
        val fechaInicio = edtReporteFechaInicio.text.toString().trim().ifBlank { null }
        val fechaFin = edtReporteFechaFin.text.toString().trim().ifBlank { null }
        val cilindro = edtReporteCilindro.text.toString().trim().uppercase().ifBlank { null }
        val area = edtReporteArea.text.toString().trim().uppercase().ifBlank { null }
        val tipo = obtenerTipoReporteSeleccionado()
        val material = obtenerProductoReporteSeleccionado()

        setCargando(true)
        contenedorReportes.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.reporteMovimientos(
                    cilindro = cilindro,
                    material = material,
                    area = area,
                    tipo = tipo,
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin
                )

                if (response.isSuccessful) {
                    val lista = response.body().orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No se encontraron despachos/devoluciones")
                    } else {
                        mostrarReporteMovimientos(lista)
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar reporte de movimientos")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarReporteMovimientos(lista: List<ReporteMovimientoDto>) {
        val titulo = TextView(this).apply {
            text = "Despachos / Devoluciones encontrados: ${lista.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorReportes.addView(titulo)

        lista.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(22, 22, 22, 22)
                background = getDrawable(R.drawable.bg_login_card)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
            }

            val tituloCard = TextView(this).apply {
                text = "${item.tipo ?: "-"} - Cilindro: ${item.cilindro ?: "-"}"
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setTextColor(getColor(R.color.module_cilindros))
            }

            val detalle = TextView(this).apply {
                text =
                    "Fecha: ${item.fecha ?: "-"}\n" +
                            "Material: ${item.material ?: "-"} - ${obtenerNombreProducto(item.material)}\n" +
                            "Área: ${item.area ?: "-"}\n" +
                            "Responsable: ${item.responsableArea ?: "-"}\n" +
                            "Encargado: ${item.encargadoAlmacen ?: "-"}\n" +
                            "Cambio: ${item.cambio ?: "-"}\n" +
                            "Registrado por: ${item.registradoPor ?: "-"}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text_soft))
                setPadding(0, 8, 0, 0)
            }

            card.addView(tituloCard)
            card.addView(detalle)
            contenedorReportes.addView(card)
        }
    }

    private fun limpiarReporteCilindros() {
        edtReporteFechaInicio.setText("")
        edtReporteFechaFin.setText("")
        edtReporteCilindro.setText("")
        edtReporteGuiaDocumento.setText("")
        edtReporteArea.setText("")

        if (::spinnerReporteTipo.isInitialized && spinnerReporteTipo.adapter != null) {
            spinnerReporteTipo.setSelection(0)
        }

        if (::spinnerReporteProducto.isInitialized && spinnerReporteProducto.adapter != null) {
            spinnerReporteProducto.setSelection(0)
        }

        contenedorReportes.removeAllViews()
        txtMensaje.visibility = View.GONE
    }

    private fun prepararSpinnerMaestros() {
        val nombres = tablasMaestro.map { it.second }

        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner_almacore,
            nombres
        )

        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown_almacore)
        spinnerTablaMaestro.adapter = adapter
    }

    private fun configurarFormularioMaestro() {
        when (tablaMaestroActual) {
            "productos" -> {
                edtCodigoMaestro.hint = "Código de producto/material"
                edtNombreMaestro.hint = "Nombre del producto"
                edtExtraMaestro.hint = "Medida"
                edtExtraMaestro.visibility = View.VISIBLE
            }

            "transportistas" -> {
                edtCodigoMaestro.hint = "Código de transportista"
                edtNombreMaestro.hint = "Nombre del transportista"
                edtExtraMaestro.hint = "RUC"
                edtExtraMaestro.visibility = View.VISIBLE
            }

            "propietarios" -> {
                edtCodigoMaestro.hint = "Código de propietario"
                edtNombreMaestro.hint = "Nombre del propietario"
                edtExtraMaestro.visibility = View.GONE
            }

            "ubicaciones" -> {
                edtCodigoMaestro.hint = "Código de ubicación / área"
                edtNombreMaestro.hint = "Nombre de ubicación / área"
                edtExtraMaestro.visibility = View.GONE
            }
        }
    }

    private fun cargarMaestroActual() {
        setCargando(true)
        contenedorMaestros.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.listarMaestro(tablaMaestroActual)

                if (response.isSuccessful) {
                    val lista = response.body().orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No hay registros en ${nombreTablaMaestro()}")
                    } else {
                        mostrarListaMaestro(lista)
                    }
                } else {
                    mostrarMensaje(ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar datos maestros")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun nombreTablaMaestro(): String {
        return tablasMaestro.find { it.first == tablaMaestroActual }?.second ?: tablaMaestroActual
    }

    private fun mostrarListaMaestro(lista: List<Map<String, Any>>) {
        val titulo = TextView(this).apply {
            text = "${nombreTablaMaestro()} encontrados: ${lista.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorMaestros.addView(titulo)

        lista.forEach { item ->
            contenedorMaestros.addView(crearCardMaestro(item))
        }
    }

    private fun crearCardMaestro(item: Map<String, Any>): View {
        val codigo = item["codigo"]?.toString().orEmpty()
        val nombre = item["nombre"]?.toString().orEmpty()

        val extraTexto = when (tablaMaestroActual) {
            "productos" -> "Medida: ${item["medida"] ?: "-"}"
            "transportistas" -> "RUC: ${item["ruc"] ?: "-"}"
            else -> ""
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 22)
            background = getDrawable(R.drawable.bg_login_card)

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }
        }

        val titulo = TextView(this).apply {
            text = "$codigo - $nombre"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.module_cilindros))
        }

        card.addView(titulo)

        if (extraTexto.isNotBlank()) {
            val extra = TextView(this).apply {
                text = extraTexto
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text_soft))
                setPadding(0, 8, 0, 0)
            }

            card.addView(extra)
        }

        if (sessionManager.puedeDatos()) {
            val filaBotones = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 12, 0, 0)
            }

            val btnEditar = Button(this).apply {
                text = "Editar"
                isAllCaps = false
                setTextColor(getColor(R.color.white))
                backgroundTintList = colorState(R.color.module_cilindros)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(0, 0, 8, 0)
                }

                setOnClickListener {
                    cargarMaestroParaEditar(item)
                }
            }

            val btnEliminar = Button(this).apply {
                text = "Eliminar"
                isAllCaps = false
                setTextColor(getColor(R.color.white))
                backgroundTintList = colorState(R.color.error)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(8, 0, 0, 0)
                }

                setOnClickListener {
                    confirmarEliminarMaestro(codigo, nombre)
                }
            }

            filaBotones.addView(btnEditar)
            filaBotones.addView(btnEliminar)
            card.addView(filaBotones)
        }

        return card
    }

    private fun cargarMaestroParaEditar(item: Map<String, Any>) {
        val codigo = item["codigo"]?.toString().orEmpty()
        val nombre = item["nombre"]?.toString().orEmpty()

        editandoMaestro = true
        idMaestroEditando = codigo

        edtCodigoMaestro.setText(codigo)
        edtCodigoMaestro.isEnabled = false

        edtNombreMaestro.setText(nombre)

        when (tablaMaestroActual) {
            "productos" -> {
                edtExtraMaestro.setText(item["medida"]?.toString().orEmpty())
            }

            "transportistas" -> {
                edtExtraMaestro.setText(item["ruc"]?.toString().orEmpty())
            }

            else -> {
                edtExtraMaestro.setText("")
            }
        }

        txtTituloFormularioMaestro.text = "Editando: $codigo"
        btnGuardarMaestro.text = "Actualizar"
    }

    private fun guardarMaestro() {
        if (!sessionManager.puedeDatos()) {
            mostrarMensaje("No tienes permisos para modificar datos")
            return
        }

        val codigo = edtCodigoMaestro.text.toString().trim().uppercase()
        val nombre = edtNombreMaestro.text.toString().trim().uppercase()
        val extra = edtExtraMaestro.text.toString().trim().uppercase()

        if (codigo.isBlank()) {
            mostrarMensaje("Ingrese código")
            return
        }

        if (nombre.isBlank()) {
            mostrarMensaje("Ingrese nombre")
            return
        }

        val payload = mutableMapOf(
            "codigo" to codigo,
            "nombre" to nombre
        )

        when (tablaMaestroActual) {
            "productos" -> {
                payload["medida"] = extra
            }

            "transportistas" -> {
                payload["ruc"] = extra
            }
        }

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = if (editandoMaestro) {
                    RetrofitClient.apiService.actualizarMaestro(
                        codigoUsuario = sessionManager.obtenerCodigo(),
                        nombreUsuario = sessionManager.obtenerNombre(),
                        tabla = tablaMaestroActual,
                        id = idMaestroEditando,
                        body = payload
                    )
                } else {
                    RetrofitClient.apiService.crearMaestro(
                        codigoUsuario = sessionManager.obtenerCodigo(),
                        nombreUsuario = sessionManager.obtenerNombre(),
                        tabla = tablaMaestroActual,
                        body = payload
                    )
                }

                val body = response.body()

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@CilindrosActivity,
                        body?.message ?: "Datos guardados correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    limpiarFormularioMaestro()
                    cargarMaestroActual()
                    recargarCatalogosLocales()
                } else {
                    mostrarMensaje(body?.message ?: body?.error ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al guardar maestro")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun confirmarEliminarMaestro(codigo: String, nombre: String) {
        if (!sessionManager.puedeDatos()) {
            mostrarMensaje("No tienes permisos para eliminar datos")
            return
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar registro")
            .setMessage("¿Seguro que deseas eliminar $codigo - $nombre?")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarMaestro(codigo)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarMaestro(codigo: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.eliminarMaestro(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    tabla = tablaMaestroActual,
                    id = codigo
                )

                val body = response.body()

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@CilindrosActivity,
                        body?.message ?: "Registro eliminado correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    limpiarFormularioMaestro()
                    cargarMaestroActual()
                    recargarCatalogosLocales()
                } else {
                    mostrarMensaje(body?.message ?: body?.error ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al eliminar registro")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarFormularioMaestro() {
        editandoMaestro = false
        idMaestroEditando = ""

        edtCodigoMaestro.setText("")
        edtCodigoMaestro.isEnabled = true

        edtNombreMaestro.setText("")
        edtExtraMaestro.setText("")

        txtTituloFormularioMaestro.text = "Nuevo registro"
        btnGuardarMaestro.text = "Guardar"

        txtMensaje.visibility = View.GONE
    }

    private fun recargarCatalogosLocales() {
        lifecycleScope.launch {
            try {
                cargarCatalogos()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}