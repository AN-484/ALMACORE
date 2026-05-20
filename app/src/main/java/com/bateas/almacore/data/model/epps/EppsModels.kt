package com.bateas.almacore.data.model.epps

import com.google.gson.annotations.SerializedName

data class EppsCatalogoResponse(
    val success: Boolean,
    val data: List<EppDto>?,
    val message: String?
)

data class EppResponse(
    val success: Boolean,
    val data: EppDto?,
    val message: String?
)

data class EppDto(
    @SerializedName("id_epp")
    val idEpp: Int?,

    val sap: String?,
    val descripcion: String?,
    val unidad: String?,

    @SerializedName("sap_visual")
    val sapVisual: String?
)

data class SolicitudesEppsResponse(
    val success: Boolean,
    val data: List<SolicitudEppsDto>?,
    val message: String?
)

data class SolicitudEppsResponse(
    val success: Boolean,
    val data: SolicitudEppsDto?,
    val message: String?
)

data class EppsGenericResponse(
    val success: Boolean,
    val message: String?,
    @SerializedName("id_soli")
    val idSoli: String?
)

data class SolicitudEppsDto(
    @SerializedName("id_soli")
    val idSoli: String?,

    val usuario: String?,

    @SerializedName("usuario_nombre")
    val usuarioNombre: String?,

    @SerializedName("fecha_solicitada")
    val fechaSolicitada: String?,

    val aprobado: Int?,

    @SerializedName("obs_aprobada")
    val obsAprobada: String?,

    @SerializedName("adm_aprueba")
    val admAprueba: String?,

    @SerializedName("fecha_aprobado")
    val fechaAprobado: String?,

    val generado: Int?,
    val reserva: String?,

    @SerializedName("adm_genera")
    val admGenera: String?,

    @SerializedName("obs_general")
    val obsGeneral: String?,

    val estado: String?,

    @SerializedName("estado_info")
    val estadoInfo: EstadoSolicitudDto?,

    val items: List<ItemSolicitudEppDto>?
)

data class EstadoSolicitudDto(
    val descripcion: String?
)

data class ItemSolicitudEppDto(
    @SerializedName("id_item")
    val idItem: Int?,

    @SerializedName("id_soli")
    val idSoli: String?,

    @SerializedName("id_epp")
    val idEpp: Int?,

    val cantidad: Int?,

    @SerializedName("cant_aprobada")
    val cantAprobada: Int?,

    @SerializedName("cant_reservada")
    val cantReservada: Int?,

    val aprobado: Int?,
    val epp: EppDto?
)