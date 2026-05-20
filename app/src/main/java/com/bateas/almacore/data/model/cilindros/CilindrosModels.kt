package com.bateas.almacore.data.model.cilindros

import com.google.gson.annotations.SerializedName

data class CilindrosDashboardDto(
    val total: Int?,
    val stock: Int?,
    val vacio: Int?,
    val cliente: Int?,
    val proveedor: Int?,
    val bateas: Int?,
    val linde: Int?
)

data class EstadoCilindroDto(
    val cilindro: String?,
    val propietario: String?,
    val material: String?,
    val estado: String?,

    @SerializedName("fecha_mov")
    val fechaMov: String?,

    val ubicacion: String?,

    @SerializedName("obs_id")
    val obsId: String?
)

data class ProductoCilindroDto(
    val codigo: String?,
    val nombre: String?,
    val medida: String?
)

data class PropietarioCilindroDto(
    val codigo: String?,
    val nombre: String?
)

data class TipoEstadoCilindroDto(
    val id: String?,
    val nombre: String?
)

data class CilindroDto(
    val codigo: String?,
    val propietario: String?,
    val producto: String?,

    @SerializedName("fecha_hidrostatica")
    val fechaHidrostatica: String?,

    val nuevo: String?
)

data class TransportistaDto(
    val codigo: String?,
    val nombre: String?,
    val ruc: String?
)

data class MovimientoCilindroResponse(
    val success: Boolean?,
    val message: String?,
    val detail: String?
)

data class KardexCilindroDto(
    val fecha: String?,

    val cilindro: String?,

    val tipo: String?,

    val movimiento: String?,

    val propietario: String?,

    val producto: String?,

    val estado: String?,

    val ubicacion: String?,

    val responsable: String?,

    val encargado: String?,

    val transportista: String?,

    @SerializedName("nro_guia")
    val nroGuia: String?,

    @SerializedName("nro_documento")
    val nroDocumento: String?,

    @SerializedName("registrado_por")
    val registradoPor: String?,

    val obs: String?
)

data class MovimientoMasivoResponse(
    val success: Boolean?,
    val registrados: Int?,
    val errores: List<String>?,
    val message: String?,
    val detail: String?
)

data class ReporteEntradaSalidaDto(
    val fecha: String?,
    val cilindro: String?,
    val propietario: String?,
    val producto: String?,

    @SerializedName("fecha_hidrostatica")
    val fechaHidrostatica: String?,

    @SerializedName("nro_guia")
    val nroGuia: String?,

    @SerializedName("nro_documento")
    val nroDocumento: String?,

    val transportista: String?,
    val tipo: String?,

    @SerializedName("registrado_por")
    val registradoPor: String?,

    @SerializedName("obs_id")
    val obsId: String?
)

data class ReporteMovimientoDto(
    val fecha: String?,
    val cilindro: String?,
    val propietario: String?,
    val material: String?,
    val area: String?,
    val tipo: String?,

    @SerializedName("responsable_area")
    val responsableArea: String?,

    @SerializedName("encargado_almacen")
    val encargadoAlmacen: String?,

    val cambio: String?,

    @SerializedName("registrado_por")
    val registradoPor: String?,

    @SerializedName("obs_id")
    val obsId: String?
)

data class UbicacionDto(
    val codigo: String?,
    val nombre: String?
)

data class MaestroGenericResponse(
    val success: Boolean?,
    val message: String?,
    val error: String?,
    val data: List<Map<String, Any>>?
)