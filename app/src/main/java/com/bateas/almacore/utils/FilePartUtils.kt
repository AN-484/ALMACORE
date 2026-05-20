package com.bateas.almacore.utils

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

object FilePartUtils {

    fun texto(valor: String) =
        valor.toRequestBody("text/plain".toMediaTypeOrNull())

    fun crearPdfPart(
        context: Context,
        uri: Uri?,
        partName: String = "archivo"
    ): MultipartBody.Part? {
        if (uri == null) return null

        val bytes = try {
            when (uri.scheme) {
                "file" -> {
                    java.io.File(uri.path ?: return null).readBytes()
                }
                else -> {
                    context.contentResolver.openInputStream(uri)?.use {
                        it.readBytes()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } ?: return null

        val nombreArchivo = obtenerNombreArchivoSeguro(context, uri)

        val requestBody = bytes.toRequestBody("application/pdf".toMediaTypeOrNull())

        return MultipartBody.Part.createFormData(
            partName,
            nombreArchivo,
            requestBody
        )
    }

    private fun obtenerNombreArchivoSeguro(context: Context, uri: Uri): String {
        if (uri.scheme == "file") {
            return java.io.File(uri.path ?: "").name.ifBlank {
                "documento_escaneado.pdf"
            }
        }

        return obtenerNombreArchivo(context, uri)
    }

    private fun obtenerNombreArchivo(context: Context, uri: Uri): String {
        var nombre = "documento_msds.pdf"

        val cursor: Cursor? = context.contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            if (index >= 0 && it.moveToFirst()) {
                nombre = it.getString(index) ?: nombre
            }
        }

        if (!nombre.lowercase().endsWith(".pdf")) {
            nombre += ".pdf"
        }

        return nombre
    }
}