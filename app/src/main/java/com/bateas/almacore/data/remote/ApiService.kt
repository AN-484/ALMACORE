package com.bateas.almacore.data.remote

import com.bateas.almacore.data.model.auth.LoginRequest
import com.bateas.almacore.data.model.auth.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

import com.bateas.almacore.data.model.msds.MsdsSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

import com.bateas.almacore.data.model.msds.MsdsGenericResponse
import com.bateas.almacore.data.model.msds.MsdsProductoResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path


import com.bateas.almacore.data.model.guias.DirectoriosGuiasResponse
import com.bateas.almacore.data.model.guias.GuiasListResponse
import com.bateas.almacore.data.model.guias.LinkDocumentoResponse
import com.bateas.almacore.data.model.guias.TiposGuiasResponse

import com.bateas.almacore.data.model.guias.GuiaUploadResponse

import com.bateas.almacore.data.model.guias.GuiaDeleteResponse
import com.bateas.almacore.data.model.guias.GuiaUpdateResponse

import com.bateas.almacore.data.model.cilindros.CilindrosDashboardDto
import com.bateas.almacore.data.model.cilindros.EstadoCilindroDto
import com.bateas.almacore.data.model.cilindros.ProductoCilindroDto
import com.bateas.almacore.data.model.cilindros.PropietarioCilindroDto
import com.bateas.almacore.data.model.cilindros.TipoEstadoCilindroDto

import com.bateas.almacore.data.model.cilindros.CilindroDto
import com.bateas.almacore.data.model.cilindros.TransportistaDto
import com.bateas.almacore.data.model.cilindros.MovimientoCilindroResponse

import com.bateas.almacore.data.model.cilindros.KardexCilindroDto

import com.bateas.almacore.data.model.cilindros.MovimientoMasivoResponse

import com.bateas.almacore.data.model.cilindros.ReporteEntradaSalidaDto
import com.bateas.almacore.data.model.cilindros.ReporteMovimientoDto

import com.bateas.almacore.data.model.cilindros.UbicacionDto
import com.bateas.almacore.data.model.cilindros.MaestroGenericResponse


import com.bateas.almacore.data.model.epps.EppResponse
import com.bateas.almacore.data.model.epps.EppsCatalogoResponse
import com.bateas.almacore.data.model.epps.EppsGenericResponse
import com.bateas.almacore.data.model.epps.SolicitudEppsResponse
import com.bateas.almacore.data.model.epps.SolicitudesEppsResponse

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("api/msds/buscar")
    suspend fun buscarMsds(
        @Query("q") query: String
    ): Response<MsdsSearchResponse>

    @GET("api/msds/{sap}")
    suspend fun obtenerMsdsPorSap(
        @Path("sap") sap: String
    ): Response<MsdsProductoResponse>

    @Multipart
    @POST("api/msds")
    suspend fun agregarMsds(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Part("sap") sap: RequestBody,
        @Part("nombre") nombre: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("modo_archivo") modoArchivo: RequestBody,
        @Part("sap_referencia") sapReferencia: RequestBody,
        @Part archivo: MultipartBody.Part?
    ): Response<MsdsGenericResponse>

    @Multipart
    @PUT("api/msds/{sap}")
    suspend fun actualizarMsds(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("sap") sapPath: String,
        @Part("nombre") nombre: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("modo_archivo") modoArchivo: RequestBody,
        @Part("sap_referencia") sapReferencia: RequestBody,
        @Part archivo: MultipartBody.Part?
    ): Response<MsdsGenericResponse>

    @DELETE("api/msds/{sap}")
    suspend fun eliminarMsds(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("sap") sap: String
    ): Response<MsdsGenericResponse>

    @GET("api/guias/tipos")
    suspend fun listarTiposGuias(): Response<TiposGuiasResponse>

    @GET("api/guias/directorios")
    suspend fun listarDirectoriosGuias(): Response<DirectoriosGuiasResponse>

    @GET("api/guias/documentos")
    suspend fun listarDocumentosGuias(
        @Query("q") query: String? = null,
        @Query("id_tipo") idTipo: String? = null,
        @Query("id_directorio") idDirectorio: String? = null,
        @Query("ruc_proveedor") rucProveedor: String? = null
    ): Response<GuiasListResponse>

    @GET("api/guias/documentos/{id_documento}/link")
    suspend fun generarLinkDocumentoGuia(
        @Path("id_documento") idDocumento: String
    ): Response<LinkDocumentoResponse>

    @Multipart
    @POST("api/guias/documentos")
    suspend fun subirDocumentoGuia(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Part("id_tipo") idTipo: RequestBody,
        @Part("id_directorio") idDirectorio: RequestBody,
        @Part("ruc_proveedor") rucProveedor: RequestBody,
        @Part("nombre_proveedor") nombreProveedor: RequestBody,
        @Part("numero_guia_factura") numeroGuiaFactura: RequestBody,
        @Part("numero_documento") numeroDocumento: RequestBody,
        @Part("orden_compra_servicio") ordenCompraServicio: RequestBody,
        @Part archivo: MultipartBody.Part
    ): Response<GuiaUploadResponse>

    @Multipart
    @PUT("api/guias/documentos/{id_documento}")
    suspend fun actualizarDocumentoGuia(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("id_documento") idDocumento: String,
        @Part("id_tipo") idTipo: RequestBody,
        @Part("id_directorio") idDirectorio: RequestBody,
        @Part("ruc_proveedor") rucProveedor: RequestBody,
        @Part("nombre_proveedor") nombreProveedor: RequestBody,
        @Part("numero_guia_factura") numeroGuiaFactura: RequestBody,
        @Part("numero_documento") numeroDocumento: RequestBody,
        @Part("orden_compra_servicio") ordenCompraServicio: RequestBody
    ): Response<GuiaUpdateResponse>

    @DELETE("api/guias/documentos/{id_documento}")
    suspend fun eliminarDocumentoGuia(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("id_documento") idDocumento: String
    ): Response<GuiaDeleteResponse>

    @GET("api/cilindros/dashboard")
    suspend fun obtenerDashboardCilindros(): Response<CilindrosDashboardDto>

    @GET("api/cilindros/estado")
    suspend fun listarEstadoCilindros(
        @Query("producto") producto: String? = null,
        @Query("propietario") propietario: String? = null,
        @Query("estado") estado: String? = null
    ): Response<List<EstadoCilindroDto>>

    @GET("api/cilindros/productos")
    suspend fun listarProductosCilindros(): Response<List<ProductoCilindroDto>>

    @GET("api/cilindros/propietarios")
    suspend fun listarPropietariosCilindros(): Response<List<PropietarioCilindroDto>>

    @GET("api/cilindros/tipos-estado")
    suspend fun listarTiposEstadoCilindros(): Response<List<TipoEstadoCilindroDto>>

    @GET("api/cilindros/transportistas")
    suspend fun listarTransportistasCilindros(): Response<List<TransportistaDto>>

    @GET("api/cilindros/buscar/{codigo}")
    suspend fun buscarCilindroPorCodigo(
        @Path("codigo") codigo: String
    ): Response<CilindroDto?>

    @GET("api/cilindros/estado/{codigo}")
    suspend fun obtenerEstadoCilindro(
        @Path("codigo") codigo: String
    ): Response<EstadoCilindroDto?>

    @POST("api/cilindros/ingreso-recarga")
    suspend fun registrarIngresoRecarga(
        @Body body: Map<String, String>
    ): Response<MovimientoCilindroResponse>

    @POST("api/cilindros/despacho-devolucion")
    suspend fun registrarDespachoDevolucion(
        @Body body: Map<String, String>
    ): Response<MovimientoCilindroResponse>

    @GET("api/cilindros/kardex/{codigo}")
    suspend fun obtenerKardexCilindro(
        @Path("codigo") codigo: String
    ): Response<List<KardexCilindroDto>>

    @POST("api/cilindros/ingreso-recarga-masivo")
    suspend fun registrarIngresoRecargaMasivo(
        @Body body: Map<String, Any>
    ): Response<MovimientoMasivoResponse>

    @GET("api/cilindros/disponibles-masivo")
    suspend fun listarDisponiblesMasivo(
        @Query("tipo") tipo: String
    ): Response<List<EstadoCilindroDto>>

    @POST("api/cilindros/despacho-devolucion-masivo")
    suspend fun registrarDespachoDevolucionMasivo(
        @Body body: Map<String, Any>
    ): Response<MovimientoMasivoResponse>

    @GET("api/cilindros/reportes/entradas-salidas")
    suspend fun reporteEntradasSalidas(
        @Query("guia") guia: String? = null,
        @Query("documento") documento: String? = null,
        @Query("cilindro") cilindro: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("fecha_inicio") fechaInicio: String? = null,
        @Query("fecha_fin") fechaFin: String? = null
    ): Response<List<ReporteEntradaSalidaDto>>

    @GET("api/cilindros/reportes/movimientos")
    suspend fun reporteMovimientos(
        @Query("cilindro") cilindro: String? = null,
        @Query("material") material: String? = null,
        @Query("area") area: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("fecha_inicio") fechaInicio: String? = null,
        @Query("fecha_fin") fechaFin: String? = null
    ): Response<List<ReporteMovimientoDto>>

    @GET("api/cilindros/ubicaciones")
    suspend fun listarUbicacionesCilindros(): Response<List<UbicacionDto>>

    @GET("api/maestros/{tabla}")
    suspend fun listarMaestro(
        @Path("tabla") tabla: String
    ): Response<List<Map<String, Any>>>

    @POST("api/maestros/{tabla}")
    suspend fun crearMaestro(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("tabla") tabla: String,
        @Body body: Map<String, String>
    ): Response<MaestroGenericResponse>

    @PUT("api/maestros/{tabla}/{id}")
    suspend fun actualizarMaestro(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("tabla") tabla: String,
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<MaestroGenericResponse>

    @DELETE("api/maestros/{tabla}/{id}")
    suspend fun eliminarMaestro(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("tabla") tabla: String,
        @Path("id") id: String
    ): Response<MaestroGenericResponse>

    @GET("api/epps/catalogo")
    suspend fun buscarCatalogoEpps(
        @Query("q") query: String? = null
    ): Response<EppsCatalogoResponse>

    @GET("api/epps/catalogo/sap/{sap}")
    suspend fun buscarEppPorSap(
        @Path("sap") sap: String
    ): Response<EppResponse>

    @GET("api/epps/mis-solicitudes")
    suspend fun listarMisSolicitudesEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String
    ): Response<SolicitudesEppsResponse>

    @GET("api/epps/solicitud/{id_soli}")
    suspend fun obtenerSolicitudEpps(
        @Path("id_soli") idSoli: String
    ): Response<SolicitudEppsResponse>

    @POST("api/epps/solicitud")
    suspend fun crearSolicitudEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Body body: Map<String, Any>
    ): Response<EppsGenericResponse>

    @PUT("api/epps/solicitud/{id_soli}")
    suspend fun actualizarSolicitudEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("id_soli") idSoli: String,
        @Body body: Map<String, Any>
    ): Response<EppsGenericResponse>

    @DELETE("api/epps/solicitud/{id_soli}")
    suspend fun eliminarSolicitudEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("id_soli") idSoli: String
    ): Response<EppsGenericResponse>

    @GET("api/epps/admin/pendientes")
    suspend fun listarPendientesEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String
    ): Response<SolicitudesEppsResponse>

    @GET("api/epps/admin/generar")
    suspend fun listarPorGenerarEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String
    ): Response<SolicitudesEppsResponse>

    @PUT("api/epps/admin/aprobar/{id_soli}")
    suspend fun aprobarSolicitudEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("id_soli") idSoli: String,
        @Body body: Map<String, Any>
    ): Response<EppsGenericResponse>

    @PUT("api/epps/admin/generar/{id_soli}")
    suspend fun generarReservaEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String,
        @Path("id_soli") idSoli: String,
        @Body body: Map<String, Any>
    ): Response<EppsGenericResponse>

    @GET("api/epps/admin/exportar")
    suspend fun exportarSolicitudesEpps(
        @Header("x-user-codigo") codigoUsuario: String,
        @Header("x-user-nombre") nombreUsuario: String
    ): Response<SolicitudesEppsResponse>
}