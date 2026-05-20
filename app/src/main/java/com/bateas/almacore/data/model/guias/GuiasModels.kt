package com.bateas.almacore.data.model.guias

import com.google.gson.annotations.SerializedName

data class GuiasListResponse(
    val success: Boolean,
    val data: List<DocumentoGuiaDto>?,
    val message: String?
)

data class DocumentoGuiaDto(
    @SerializedName("id_documento")
    val idDocumento: String?,

    @SerializedName("id_tipo")
    val idTipo: String?,

    @SerializedName("id_directorio")
    val idDirectorio: String?,

    @SerializedName("ruc_proveedor")
    val rucProveedor: String?,

    @SerializedName("numero_guia_factura")
    val numeroGuiaFactura: String?,

    @SerializedName("numero_documento")
    val numeroDocumento: String?,

    @SerializedName("orden_compra_servicio")
    val ordenCompraServicio: String?,

    @SerializedName("nombre_archivo")
    val nombreArchivo: String?,

    @SerializedName("r2_key")
    val r2Key: String?,

    @SerializedName("mime_type")
    val mimeType: String?,

    @SerializedName("usuario_registra")
    val usuarioRegistra: String?,

    @SerializedName("fecha_registro")
    val fechaRegistro: String?,

    val activo: Boolean?,

    val tipo: TipoGuiaDto?,
    val directorio: DirectorioGuiaDto?,
    val proveedor: ProveedorGuiaDto?
)

data class TipoGuiaDto(
    @SerializedName("id_tipo")
    val idTipo: String?,

    val descripcion: String?
)

data class DirectorioGuiaDto(
    @SerializedName("id_directorio")
    val idDirectorio: String?,

    val nombre: String?
)

data class ProveedorGuiaDto(
    val ruc: String?,
    val nombre: String?
)

data class TiposGuiasResponse(
    val success: Boolean,
    val data: List<TipoGuiaDto>?,
    val message: String?
)

data class DirectoriosGuiasResponse(
    val success: Boolean,
    val data: List<DirectorioGuiaDto>?,
    val message: String?
)

data class LinkDocumentoResponse(
    val success: Boolean,
    val data: LinkDocumentoDto?,
    val message: String?
)

data class LinkDocumentoDto(
    @SerializedName("id_documento")
    val idDocumento: String?,

    val urlTemporal: String?,

    @SerializedName("expira_en_segundos")
    val expiraEnSegundos: Int?
)

data class GuiaUploadResponse(
    val success: Boolean,
    val message: String?,
    val data: DocumentoGuiaDto?
)
data class GuiaUpdateResponse(
    val success: Boolean,
    val message: String?,
    val data: DocumentoGuiaDto?
)

data class GuiaDeleteResponse(
    val success: Boolean,
    val message: String?
)
