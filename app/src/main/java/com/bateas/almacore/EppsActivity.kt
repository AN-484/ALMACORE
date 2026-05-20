package com.bateas.almacore

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bateas.almacore.data.model.epps.EppDto
import com.bateas.almacore.data.model.epps.ItemSolicitudEppDto
import com.bateas.almacore.data.model.epps.SolicitudEppsDto
import com.bateas.almacore.data.remote.RetrofitClient
import com.bateas.almacore.utils.ApiErrorUtils
import com.bateas.almacore.utils.SessionManager
import kotlinx.coroutines.launch

class EppsActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var btnTabMis: Button
    private lateinit var btnTabNueva: Button
    private lateinit var btnTabAdmin: Button
    private lateinit var btnVolver: Button

    private lateinit var progress: ProgressBar
    private lateinit var txtMensaje: TextView

    private lateinit var layoutMis: LinearLayout
    private lateinit var layoutNueva: LinearLayout
    private lateinit var layoutAdmin: LinearLayout

    private lateinit var btnActualizarMis: Button
    private lateinit var contenedorMis: LinearLayout

    private lateinit var txtTituloNueva: TextView
    private lateinit var edtBuscarEpp: EditText
    private lateinit var btnBuscarEpp: Button
    private lateinit var btnQrEpp: Button
    private lateinit var contenedorCatalogo: LinearLayout
    private lateinit var contenedorItemsSolicitud: LinearLayout
    private lateinit var btnGuardarSolicitud: Button
    private lateinit var btnLimpiarSolicitud: Button

    private lateinit var btnAdminPendientes: Button
    private lateinit var btnAdminGenerar: Button
    private lateinit var btnAdminExportar: Button
    private lateinit var contenedorAdmin: LinearLayout

    private var vistaActual = "MIS"
    private var vistaAdminActual = "PENDIENTES"

    private var modoEdicion = false
    private var idSolicitudEditando = ""

    private val itemsSolicitud = mutableListOf<ItemSeleccionadoEpp>()

    data class ItemSeleccionadoEpp(
        val epp: EppDto,
        var cantidad: Int
    )

    data class RowAprobacion(
        val idItem: Int,
        val descripcion: String,
        val cantidadSolicitada: Int,
        val edtCantidad: EditText,
        val checkAprobado: CheckBox
    )

    data class RowReserva(
        val idItem: Int,
        val descripcion: String,
        val cantidadAprobada: Int,
        val edtReservada: EditText
    )

    private val rowsAprobacion = mutableListOf<RowAprobacion>()
    private val rowsReserva = mutableListOf<RowReserva>()

    private val qrEppLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val sap = result.data?.getStringExtra("sap").orEmpty()

            if (sap.length == 10) {
                buscarEppPorSap(sap)
            } else {
                mostrarMensaje("El QR no contiene SAP válido")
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

        setContentView(R.layout.activity_epps)

        inicializarVistas()
        configurarEventos()

        btnTabAdmin.visibility = if (sessionManager.puedeDatos()) View.VISIBLE else View.GONE

        cambiarVista("MIS")
    }

    private fun inicializarVistas() {
        btnTabMis = findViewById(R.id.btnTabMisEpps)
        btnTabNueva = findViewById(R.id.btnTabNuevaEpps)
        btnTabAdmin = findViewById(R.id.btnTabAdminEpps)
        btnVolver = findViewById(R.id.btnVolverEpps)

        progress = findViewById(R.id.progressEpps)
        txtMensaje = findViewById(R.id.txtMensajeEpps)

        layoutMis = findViewById(R.id.layoutMisSolicitudesEpps)
        layoutNueva = findViewById(R.id.layoutNuevaSolicitudEpps)
        layoutAdmin = findViewById(R.id.layoutAdminEpps)

        btnActualizarMis = findViewById(R.id.btnActualizarMisEpps)
        contenedorMis = findViewById(R.id.contenedorMisEpps)

        txtTituloNueva = findViewById(R.id.txtTituloNuevaEpps)
        edtBuscarEpp = findViewById(R.id.edtBuscarEpp)
        btnBuscarEpp = findViewById(R.id.btnBuscarEpp)
        btnQrEpp = findViewById(R.id.btnQrEpp)
        contenedorCatalogo = findViewById(R.id.contenedorCatalogoEpps)
        contenedorItemsSolicitud = findViewById(R.id.contenedorItemsSolicitudEpps)
        btnGuardarSolicitud = findViewById(R.id.btnGuardarSolicitudEpps)
        btnLimpiarSolicitud = findViewById(R.id.btnLimpiarSolicitudEpps)

        btnAdminPendientes = findViewById(R.id.btnAdminPendientesEpps)
        btnAdminGenerar = findViewById(R.id.btnAdminGenerarEpps)
        btnAdminExportar = findViewById(R.id.btnAdminExportarEpps)
        contenedorAdmin = findViewById(R.id.contenedorAdminEpps)
    }

    private fun configurarEventos() {
        btnVolver.setOnClickListener { finish() }

        btnTabMis.setOnClickListener { cambiarVista("MIS") }
        btnTabNueva.setOnClickListener { cambiarVista("NUEVA") }
        btnTabAdmin.setOnClickListener { cambiarVista("ADMIN") }

        btnActualizarMis.setOnClickListener { cargarMisSolicitudes() }

        btnBuscarEpp.setOnClickListener {
            buscarCatalogo()
        }

        edtBuscarEpp.setOnEditorActionListener { _, _, _ ->
            buscarCatalogo()
            true
        }

        btnQrEpp.setOnClickListener {
            val intent = Intent(this, QrScannerActivity::class.java)
            qrEppLauncher.launch(intent)
        }

        btnGuardarSolicitud.setOnClickListener {
            guardarSolicitud()
        }

        btnLimpiarSolicitud.setOnClickListener {
            limpiarFormularioSolicitud()
        }

        btnAdminPendientes.setOnClickListener {
            cambiarVistaAdmin("PENDIENTES")
        }

        btnAdminGenerar.setOnClickListener {
            cambiarVistaAdmin("GENERAR")
        }

        btnAdminExportar.setOnClickListener {
            cambiarVistaAdmin("EXPORTAR")
        }
    }

    private fun cambiarVista(vista: String) {
        vistaActual = vista
        txtMensaje.visibility = View.GONE

        layoutMis.visibility = if (vista == "MIS") View.VISIBLE else View.GONE
        layoutNueva.visibility = if (vista == "NUEVA") View.VISIBLE else View.GONE
        layoutAdmin.visibility = if (vista == "ADMIN") View.VISIBLE else View.GONE

        btnTabMis.backgroundTintList =
            colorState(if (vista == "MIS") R.color.module_epps else R.color.almacore_text_soft)

        btnTabNueva.backgroundTintList =
            colorState(if (vista == "NUEVA") R.color.module_epps else R.color.almacore_text_soft)

        btnTabAdmin.backgroundTintList =
            colorState(if (vista == "ADMIN") R.color.module_epps else R.color.almacore_text_soft)

        when (vista) {
            "MIS" -> cargarMisSolicitudes()
            "NUEVA" -> {
                if (!modoEdicion) {
                    txtTituloNueva.text = "Nueva solicitud EPPS"
                    btnGuardarSolicitud.text = "Guardar solicitud"
                }
            }
            "ADMIN" -> {
                if (!sessionManager.puedeDatos()) {
                    mostrarMensaje("No tienes permiso para administración EPPS")
                    cambiarVista("MIS")
                } else {
                    cambiarVistaAdmin(vistaAdminActual)
                }
            }
        }
    }

    private fun cambiarVistaAdmin(vista: String) {
        vistaAdminActual = vista
        contenedorAdmin.removeAllViews()
        txtMensaje.visibility = View.GONE

        btnAdminPendientes.backgroundTintList =
            colorState(if (vista == "PENDIENTES") R.color.module_epps else R.color.almacore_text_soft)

        btnAdminGenerar.backgroundTintList =
            colorState(if (vista == "GENERAR") R.color.module_epps else R.color.almacore_text_soft)

        btnAdminExportar.backgroundTintList =
            colorState(if (vista == "EXPORTAR") R.color.module_epps else R.color.almacore_text_soft)

        when (vista) {
            "PENDIENTES" -> cargarPendientesAdmin()
            "GENERAR" -> cargarPorGenerarAdmin()
            "EXPORTAR" -> cargarExportarAdmin()
        }
    }

    private fun cargarMisSolicitudes() {
        setCargando(true)
        contenedorMis.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.listarMisSolicitudesEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre()
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val lista = body.data.orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No tienes solicitudes EPPS registradas")
                    } else {
                        mostrarSolicitudesUsuario(lista)
                    }
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar solicitudes")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarSolicitudesUsuario(lista: List<SolicitudEppsDto>) {
        val titulo = TextView(this).apply {
            text = "Mis solicitudes: ${lista.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorMis.addView(titulo)

        lista.forEach { solicitud ->
            contenedorMis.addView(crearCardSolicitudUsuario(solicitud))
        }
    }

    private fun crearCardSolicitudUsuario(solicitud: SolicitudEppsDto): View {
        val card = crearCardBase()

        val titulo = TextView(this).apply {
            text = "Solicitud: ${solicitud.idSoli ?: "-"}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.module_epps))
        }

        val detalle = TextView(this).apply {
            text =
                "Estado: ${solicitud.estado ?: "-"} - ${solicitud.estadoInfo?.descripcion ?: "-"}\n" +
                        "Fecha: ${solicitud.fechaSolicitada ?: "-"}\n" +
                        "Aprobado: ${siNo(solicitud.aprobado)} | Reserva: ${solicitud.reserva ?: "-"}\n" +
                        "Obs: ${solicitud.obsGeneral ?: solicitud.obsAprobada ?: "-"}"
            textSize = 14f
            setTextColor(getColor(R.color.almacore_text_soft))
            setPadding(0, 8, 0, 0)
        }

        val btnDetalle = crearBoton("Ver detalle", R.color.module_epps)
        btnDetalle.setOnClickListener {
            cargarDetalleDialog(solicitud.idSoli.orEmpty())
        }

        card.addView(titulo)
        card.addView(detalle)
        card.addView(btnDetalle)

        if (solicitud.estado == "S1") {
            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 0)
            }

            val btnEditar = crearBoton("Editar", R.color.warning).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnEliminar = crearBoton("Eliminar", R.color.error).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            btnEditar.setOnClickListener {
                cargarSolicitudParaEditar(solicitud.idSoli.orEmpty())
            }

            btnEliminar.setOnClickListener {
                confirmarEliminarSolicitud(solicitud.idSoli.orEmpty())
            }

            fila.addView(btnEditar)
            fila.addView(btnEliminar)
            card.addView(fila)
        }

        return card
    }

    private fun buscarCatalogo() {
        val q = edtBuscarEpp.text.toString().trim()

        if (q.isBlank()) {
            mostrarMensaje("Ingrese SAP o descripción")
            return
        }

        setCargando(true)
        contenedorCatalogo.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.buscarCatalogoEpps(q)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val lista = body.data.orEmpty()

                    if (lista.isEmpty()) {
                        mostrarMensaje("No se encontraron EPPS")
                    } else {
                        mostrarCatalogo(lista)
                    }
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error buscando EPPS")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun buscarEppPorSap(sap: String) {
        setCargando(true)
        contenedorCatalogo.removeAllViews()
        txtMensaje.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.buscarEppPorSap(sap)
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    agregarItemSolicitud(body.data)
                    edtBuscarEpp.setText("")
                } else {
                    mostrarMensaje(body?.message ?: "No se encontró EPP con SAP $sap")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error buscando EPP por SAP")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarCatalogo(lista: List<EppDto>) {
        val titulo = TextView(this).apply {
            text = "Resultados: ${lista.size}"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
        }

        contenedorCatalogo.addView(titulo)

        lista.forEach { epp ->
            val card = crearCardBase()

            val txt = TextView(this).apply {
                text =
                    "${epp.descripcion ?: "-"}\n" +
                            "SAP: ${epp.sapVisual ?: epp.sap ?: "-"} | Unidad: ${epp.unidad ?: "-"}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text))
            }

            val btn = crearBoton("Agregar", R.color.module_epps)
            btn.setOnClickListener {
                agregarItemSolicitud(epp)
            }

            card.addView(txt)
            card.addView(btn)
            contenedorCatalogo.addView(card)
        }
    }

    private fun agregarItemSolicitud(epp: EppDto) {
        val id = epp.idEpp

        if (id == null) {
            mostrarMensaje("EPP sin ID")
            return
        }

        if (itemsSolicitud.any { it.epp.idEpp == id }) {
            mostrarMensaje("Este EPP ya fue agregado")
            return
        }

        itemsSolicitud.add(ItemSeleccionadoEpp(epp, 1))
        renderItemsSolicitud()
        contenedorCatalogo.removeAllViews()
        edtBuscarEpp.setText("")
    }

    private fun renderItemsSolicitud() {
        contenedorItemsSolicitud.removeAllViews()

        if (itemsSolicitud.isEmpty()) {
            val txt = TextView(this).apply {
                text = "No hay items agregados"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text_soft))
            }
            contenedorItemsSolicitud.addView(txt)
            return
        }

        itemsSolicitud.forEach { item ->
            val card = crearCardBase()

            val txt = TextView(this).apply {
                text =
                    "${item.epp.descripcion ?: "-"}\n" +
                            "SAP: ${item.epp.sapVisual ?: item.epp.sap ?: "-"} | Unidad: ${item.epp.unidad ?: "-"}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text))
            }

            val edtCantidad = EditText(this).apply {
                setText(item.cantidad.toString())
                hint = "Cantidad"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
                background = getDrawable(R.drawable.bg_input)
                setTextColor(getColor(R.color.almacore_text))
                setHintTextColor(getColor(R.color.almacore_text_soft))
                setPadding(16, 0, 16, 0)
            }

            val btnQuitar = crearBoton("Quitar", R.color.error)

            edtCantidad.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    item.cantidad = edtCantidad.text.toString().toIntOrNull() ?: 1
                }
            }

            btnQuitar.setOnClickListener {
                itemsSolicitud.remove(item)
                renderItemsSolicitud()
            }

            card.addView(txt)
            card.addView(edtCantidad)
            card.addView(btnQuitar)

            contenedorItemsSolicitud.addView(card)
        }
    }

    private fun guardarSolicitud() {
        if (itemsSolicitud.isEmpty()) {
            mostrarMensaje("Agregue al menos un EPP")
            return
        }

        val items = itemsSolicitud.mapIndexed { index, item ->
            val cantidad = item.cantidad

            if (cantidad <= 0) {
                mostrarMensaje("Item ${index + 1}: cantidad inválida")
                return
            }

            mapOf(
                "id_epp" to (item.epp.idEpp ?: 0),
                "cantidad" to cantidad
            )
        }

        val payload = mapOf<String, Any>(
            "items" to items
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = if (modoEdicion) {
                    RetrofitClient.apiService.actualizarSolicitudEpps(
                        codigoUsuario = sessionManager.obtenerCodigo(),
                        nombreUsuario = sessionManager.obtenerNombre(),
                        idSoli = idSolicitudEditando,
                        body = payload
                    )
                } else {
                    RetrofitClient.apiService.crearSolicitudEpps(
                        codigoUsuario = sessionManager.obtenerCodigo(),
                        nombreUsuario = sessionManager.obtenerNombre(),
                        body = payload
                    )
                }

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@EppsActivity,
                        body.message ?: "Solicitud guardada correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    limpiarFormularioSolicitud()
                    cambiarVista("MIS")
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al guardar solicitud")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun cargarSolicitudParaEditar(idSoli: String) {
        if (idSoli.isBlank()) return

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerSolicitudEpps(idSoli)
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    val sol = body.data

                    if (sol.estado != "S1") {
                        mostrarMensaje("Solo se puede editar una solicitud pendiente")
                        return@launch
                    }

                    modoEdicion = true
                    idSolicitudEditando = idSoli
                    itemsSolicitud.clear()

                    sol.items.orEmpty().forEach { item ->
                        val epp = item.epp
                        if (epp != null) {
                            itemsSolicitud.add(
                                ItemSeleccionadoEpp(
                                    epp = epp,
                                    cantidad = item.cantidad ?: 1
                                )
                            )
                        }
                    }

                    txtTituloNueva.text = "Editando solicitud $idSoli"
                    btnGuardarSolicitud.text = "Actualizar solicitud"
                    renderItemsSolicitud()
                    cambiarVista("NUEVA")
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar solicitud")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun confirmarEliminarSolicitud(idSoli: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar solicitud")
            .setMessage("¿Seguro que desea eliminar la solicitud $idSoli?")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarSolicitud(idSoli)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarSolicitud(idSoli: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.eliminarSolicitudEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    idSoli = idSoli
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(
                        this@EppsActivity,
                        body.message ?: "Solicitud eliminada",
                        Toast.LENGTH_LONG
                    ).show()

                    cargarMisSolicitudes()
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al eliminar solicitud")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun cargarDetalleDialog(idSoli: String) {
        if (idSoli.isBlank()) return

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerSolicitudEpps(idSoli)
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    mostrarDialogDetalle(body.data)
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar detalle")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarDialogDetalle(sol: SolicitudEppsDto) {
        val scroll = ScrollView(this)
        val cont = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 18, 28, 18)
        }

        val cabecera = TextView(this).apply {
            text =
                "Solicitud: ${sol.idSoli}\n" +
                        "Usuario: ${sol.usuarioNombre ?: sol.usuario ?: "-"}\n" +
                        "Estado: ${sol.estado} - ${sol.estadoInfo?.descripcion ?: "-"}\n" +
                        "Fecha: ${sol.fechaSolicitada ?: "-"}\n" +
                        "Reserva: ${sol.reserva ?: "-"}"
            textSize = 15f
            setTextColor(getColor(R.color.almacore_text))
        }

        cont.addView(cabecera)

        sol.items.orEmpty().forEach { item ->
            val txt = TextView(this).apply {
                text =
                    "\n• ${item.epp?.descripcion ?: "-"}\n" +
                            "SAP: ${item.epp?.sap ?: "-"} | Unidad: ${item.epp?.unidad ?: "-"}\n" +
                            "Solicitado: ${item.cantidad ?: 0} | Aprobado: ${item.cantAprobada ?: 0} | Reservado: ${item.cantReservada ?: 0}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text_soft))
            }
            cont.addView(txt)
        }

        scroll.addView(cont)

        android.app.AlertDialog.Builder(this)
            .setTitle("Detalle EPPS")
            .setView(scroll)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun cargarPendientesAdmin() {
        setCargando(true)
        contenedorAdmin.removeAllViews()

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.listarPendientesEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre()
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    mostrarListaAdmin(body.data.orEmpty(), "PENDIENTES")
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar pendientes")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun cargarPorGenerarAdmin() {
        setCargando(true)
        contenedorAdmin.removeAllViews()

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.listarPorGenerarEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre()
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    mostrarListaAdmin(body.data.orEmpty(), "GENERAR")
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar reservas pendientes")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun cargarExportarAdmin() {
        setCargando(true)
        contenedorAdmin.removeAllViews()

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.exportarSolicitudesEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre()
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    mostrarListaAdmin(body.data.orEmpty(), "EXPORTAR")
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar exportación")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarListaAdmin(lista: List<SolicitudEppsDto>, modo: String) {
        contenedorAdmin.removeAllViews()

        val titulo = TextView(this).apply {
            text = "$modo: ${lista.size}"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(getColor(R.color.almacore_text))
            setPadding(4, 4, 4, 14)
        }

        contenedorAdmin.addView(titulo)

        if (lista.isEmpty()) {
            val vacio = TextView(this).apply {
                text = "No hay registros"
                setTextColor(getColor(R.color.almacore_text_soft))
            }
            contenedorAdmin.addView(vacio)
            return
        }

        lista.forEach { sol ->
            val card = crearCardBase()

            val txt = TextView(this).apply {
                text =
                    "Solicitud: ${sol.idSoli ?: "-"}\n" +
                            "Usuario: ${sol.usuarioNombre ?: sol.usuario ?: "-"}\n" +
                            "Estado: ${sol.estado ?: "-"} - ${sol.estadoInfo?.descripcion ?: "-"}\n" +
                            "Fecha: ${sol.fechaSolicitada ?: "-"}\n" +
                            "Reserva: ${sol.reserva ?: "-"}"
                textSize = 14f
                setTextColor(getColor(R.color.almacore_text))
            }

            val btn = crearBoton(
                when (modo) {
                    "PENDIENTES" -> "Aprobar / Desaprobar"
                    "GENERAR" -> "Generar reserva"
                    else -> "Ver detalle"
                },
                R.color.module_epps
            )

            btn.setOnClickListener {
                when (modo) {
                    "PENDIENTES" -> abrirDialogAprobacion(sol.idSoli.orEmpty())
                    "GENERAR" -> abrirDialogReserva(sol.idSoli.orEmpty())
                    else -> cargarDetalleDialog(sol.idSoli.orEmpty())
                }
            }

            card.addView(txt)
            card.addView(btn)
            contenedorAdmin.addView(card)
        }
    }

    private fun abrirDialogAprobacion(idSoli: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerSolicitudEpps(idSoli)
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    mostrarDialogAprobacion(body.data)
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar aprobación")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarDialogAprobacion(sol: SolicitudEppsDto) {
        rowsAprobacion.clear()

        val scroll = ScrollView(this)
        val cont = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
        }

        val titulo = TextView(this).apply {
            text = "Solicitud ${sol.idSoli}\nUsuario: ${sol.usuarioNombre ?: sol.usuario ?: "-"}"
            setTextColor(getColor(R.color.almacore_text))
            textSize = 15f
        }
        cont.addView(titulo)

        sol.items.orEmpty().forEach { item ->
            val idItem = item.idItem ?: return@forEach
            val cantidad = item.cantidad ?: 0

            val box = CheckBox(this).apply {
                text = "${item.epp?.descripcion ?: "-"}\nSolicitado: $cantidad ${item.epp?.unidad ?: ""}"
                isChecked = true
                setTextColor(getColor(R.color.almacore_text))
            }

            val edt = EditText(this).apply {
                setText(cantidad.toString())
                hint = "Cantidad aprobada"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
                background = getDrawable(R.drawable.bg_input)
                setTextColor(getColor(R.color.almacore_text))
                setHintTextColor(getColor(R.color.almacore_text_soft))
                setPadding(16, 0, 16, 0)
            }

            cont.addView(box)
            cont.addView(edt)

            rowsAprobacion.add(
                RowAprobacion(
                    idItem = idItem,
                    descripcion = item.epp?.descripcion ?: "-",
                    cantidadSolicitada = cantidad,
                    edtCantidad = edt,
                    checkAprobado = box
                )
            )
        }

        val edtObs = EditText(this).apply {
            hint = "Observación de aprobación"
            background = getDrawable(R.drawable.bg_input)
            setTextColor(getColor(R.color.almacore_text))
            setHintTextColor(getColor(R.color.almacore_text_soft))
            setPadding(16, 0, 16, 0)
        }

        cont.addView(edtObs)
        scroll.addView(cont)

        android.app.AlertDialog.Builder(this)
            .setTitle("Aprobar EPPS")
            .setView(scroll)
            .setPositiveButton("Aprobar") { _, _ ->
                aprobarSolicitudAdmin(sol.idSoli.orEmpty(), true, edtObs.text.toString())
            }
            .setNegativeButton("Desaprobar") { _, _ ->
                aprobarSolicitudAdmin(sol.idSoli.orEmpty(), false, edtObs.text.toString())
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }

    private fun aprobarSolicitudAdmin(idSoli: String, aprobar: Boolean, obs: String) {
        val items = rowsAprobacion.map { row ->
            mapOf(
                "id_item" to row.idItem,
                "aprobado" to if (row.checkAprobado.isChecked) 1 else 0,
                "cant_aprobada" to (row.edtCantidad.text.toString().toIntOrNull() ?: 0)
            )
        }

        val payload = mapOf<String, Any>(
            "aprobar" to aprobar,
            "obs_aprobada" to obs.uppercase(),
            "items" to items
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.aprobarSolicitudEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    idSoli = idSoli,
                    body = payload
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(this@EppsActivity, body.message ?: "Solicitud procesada", Toast.LENGTH_LONG).show()
                    cargarPendientesAdmin()
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al aprobar solicitud")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun abrirDialogReserva(idSoli: String) {
        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerSolicitudEpps(idSoli)
                val body = response.body()

                if (response.isSuccessful && body?.success == true && body.data != null) {
                    mostrarDialogReserva(body.data)
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al cargar reserva")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun mostrarDialogReserva(sol: SolicitudEppsDto) {
        rowsReserva.clear()

        val scroll = ScrollView(this)
        val cont = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
        }

        val edtReserva = EditText(this).apply {
            hint = "Número de reserva de 10 dígitos"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            background = getDrawable(R.drawable.bg_input)
            setTextColor(getColor(R.color.almacore_text))
            setHintTextColor(getColor(R.color.almacore_text_soft))
            setPadding(16, 0, 16, 0)
        }

        cont.addView(edtReserva)

        sol.items.orEmpty()
            .filter { it.aprobado == 1 && (it.cantAprobada ?: 0) > 0 }
            .forEach { item ->
                val idItem = item.idItem ?: return@forEach
                val aprobada = item.cantAprobada ?: 0

                val txt = TextView(this).apply {
                    text =
                        "\n${item.epp?.descripcion ?: "-"}\n" +
                                "SAP: ${item.epp?.sap ?: "-"} | Aprobado: $aprobada"
                    setTextColor(getColor(R.color.almacore_text))
                    textSize = 14f
                }

                val edt = EditText(this).apply {
                    setText(aprobada.toString())
                    hint = "Cantidad reservada"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER
                    background = getDrawable(R.drawable.bg_input)
                    setTextColor(getColor(R.color.almacore_text))
                    setHintTextColor(getColor(R.color.almacore_text_soft))
                    setPadding(16, 0, 16, 0)
                }

                cont.addView(txt)
                cont.addView(edt)

                rowsReserva.add(
                    RowReserva(
                        idItem = idItem,
                        descripcion = item.epp?.descripcion ?: "-",
                        cantidadAprobada = aprobada,
                        edtReservada = edt
                    )
                )
            }

        val edtObs = EditText(this).apply {
            hint = "Observación general"
            background = getDrawable(R.drawable.bg_input)
            setTextColor(getColor(R.color.almacore_text))
            setHintTextColor(getColor(R.color.almacore_text_soft))
            setPadding(16, 0, 16, 0)
        }

        cont.addView(edtObs)
        scroll.addView(cont)

        android.app.AlertDialog.Builder(this)
            .setTitle("Generar reserva EPPS")
            .setView(scroll)
            .setPositiveButton("Generar") { _, _ ->
                generarReservaAdmin(
                    idSoli = sol.idSoli.orEmpty(),
                    reserva = edtReserva.text.toString(),
                    obs = edtObs.text.toString()
                )
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun generarReservaAdmin(idSoli: String, reserva: String, obs: String) {
        val reservaLimpia = reserva.replace(Regex("\\D"), "")

        if (reservaLimpia.length != 10) {
            mostrarMensaje("La reserva debe tener 10 dígitos")
            return
        }

        val items = rowsReserva.map { row ->
            mapOf(
                "id_item" to row.idItem,
                "cant_reservada" to (row.edtReservada.text.toString().toIntOrNull() ?: 0)
            )
        }

        val payload = mapOf<String, Any>(
            "reserva" to reservaLimpia,
            "items" to items,
            "obs_general" to obs.uppercase()
        )

        setCargando(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.generarReservaEpps(
                    codigoUsuario = sessionManager.obtenerCodigo(),
                    nombreUsuario = sessionManager.obtenerNombre(),
                    idSoli = idSoli,
                    body = payload
                )

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    Toast.makeText(this@EppsActivity, body.message ?: "Reserva generada", Toast.LENGTH_LONG).show()
                    cargarPorGenerarAdmin()
                } else {
                    mostrarMensaje(body?.message ?: ApiErrorUtils.obtenerMensaje(response))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                mostrarMensaje("Error al generar reserva")
            } finally {
                setCargando(false)
            }
        }
    }

    private fun limpiarFormularioSolicitud() {
        modoEdicion = false
        idSolicitudEditando = ""
        txtTituloNueva.text = "Nueva solicitud EPPS"
        btnGuardarSolicitud.text = "Guardar solicitud"
        edtBuscarEpp.setText("")
        contenedorCatalogo.removeAllViews()
        itemsSolicitud.clear()
        renderItemsSolicitud()
        txtMensaje.visibility = View.GONE
    }

    private fun crearCardBase(): LinearLayout {
        return LinearLayout(this).apply {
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
    }

    private fun crearBoton(texto: String, color: Int): Button {
        return Button(this).apply {
            text = texto
            isAllCaps = false
            setTextColor(getColor(R.color.white))
            backgroundTintList = colorState(color)
        }
    }

    private fun siNo(valor: Int?): String {
        return if (valor == 1) "Sí" else "No"
    }

    private fun setCargando(cargando: Boolean) {
        progress.visibility = if (cargando) View.VISIBLE else View.GONE

        btnActualizarMis.isEnabled = !cargando
        btnBuscarEpp.isEnabled = !cargando
        btnQrEpp.isEnabled = !cargando
        btnGuardarSolicitud.isEnabled = !cargando
        btnLimpiarSolicitud.isEnabled = !cargando
        btnAdminPendientes.isEnabled = !cargando
        btnAdminGenerar.isEnabled = !cargando
        btnAdminExportar.isEnabled = !cargando
    }

    private fun mostrarMensaje(mensaje: String) {
        txtMensaje.text = mensaje
        txtMensaje.visibility = View.VISIBLE
    }

    private fun colorState(color: Int): ColorStateList {
        return ColorStateList.valueOf(getColor(color))
    }

    private fun volverLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}