package com.bateas.almacore.data.model.msds

import com.google.gson.annotations.SerializedName

data class MsdsSearchResponse(
    val success: Boolean,
    val data: List<MsdsProductoDto>?,
    val message: String?
)

data class MsdsProductoDto(
    val sap: String?,
    val nombre: String?,
    val descripcion: String?,
    val activo: Boolean?,

    @SerializedName("archivo_id")
    val archivoId: String?,

    val archivo: MsdsArchivoDto?
)

data class MsdsArchivoDto(
    val id: String?,

    @SerializedName("nombre_archivo")
    val nombreArchivo: String?,

    @SerializedName("storage_path")
    val storagePath: String?,

    @SerializedName("url_archivo")
    val urlArchivo: String?
)