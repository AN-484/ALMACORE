package com.bateas.almacore.data.model.msds

import com.google.gson.annotations.SerializedName

data class MsdsProductoResponse(
    val success: Boolean,
    val producto: MsdsProductoDetalleDto?,
    val message: String?,
    val detail: String?
)

data class MsdsProductoDetalleDto(
    val sap: String?,
    val nombre: String?,
    val descripcion: String?,

    @SerializedName("archivo_id")
    val archivoId: String?,

    @SerializedName("nombre_archivo")
    val nombreArchivo: String?,

    @SerializedName("storage_path")
    val storagePath: String?,

    @SerializedName("pdf_url")
    val pdfUrl: String?,

    @SerializedName("referencias_archivo")
    val referenciasArchivo: Int?
)

data class MsdsGenericResponse(
    val success: Boolean,
    val message: String?,
    val detail: String?,

    @SerializedName("archivo_eliminado")
    val archivoEliminado: Boolean?,

    @SerializedName("referencias_antes")
    val referenciasAntes: Int?
)